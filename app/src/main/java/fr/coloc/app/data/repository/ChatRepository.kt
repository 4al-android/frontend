package fr.coloc.app.data.repository

import fr.coloc.app.data.model.Message
import fr.coloc.app.data.model.messageFromDto
import fr.coloc.app.data.remote.RealtimeEvent
import fr.coloc.app.data.remote.api.ChatApi
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.apiJson
import fr.coloc.app.data.remote.dto.MessageDeletedDto
import fr.coloc.app.data.remote.dto.MessageEventDto
import fr.coloc.app.data.remote.dto.MessageInput
import fr.coloc.app.data.remote.dto.RealtimeEnvelope
import fr.coloc.app.data.remote.dto.TypingEventDto
import fr.coloc.app.data.remote.dto.TypingInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.io.IOException
import java.util.UUID

/** Messagerie de la coloc active : écritures en REST, lecture REST + temps réel. */
internal class ChatRepository(
    private val api: ChatApi,
    private val me: MeApi,
    private val colocations: ColocationApi,
    private val events: (colocationId: String) -> Flow<RealtimeEvent>,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _typingUsers = MutableStateFlow<Map<String, String>>(emptyMap())
    /** Colocs en train d'écrire : id → prénom (sans l'utilisateur courant). */
    val typingUsers: StateFlow<Map<String, String>> = _typingUsers.asStateFlow()

    var userId: String? = null
        private set
    var colocationName: String = ""
        private set
    var memberCount: Int = 0
        private set
    private var colocationId: String? = null
    private var typingSentAt = 0L

    suspend fun load() {
        val profile = apiCall { me.getMe() }.getOrThrow()
        val colocation = profile.colocation
            ?: throw IOException("Rejoignez une colocation pour accéder à la messagerie.")
        colocationId = colocation.id
        colocationName = colocation.name
        userId = profile.user?.id
        memberCount = apiCall { colocations.members(colocation.id) }.getOrNull()?.size ?: 0
        _messages.value = apiCall { api.list(colocation.id) }.getOrThrow().items.map(::messageFromDto)
    }

    suspend fun send(text: String) {
        require(text.isNotBlank())
        val id = checkNotNull(colocationId)
        val input = MessageInput("text", UUID.randomUUID().toString(), text.trim())
        upsert(messageFromDto(apiCall { api.send(id, input) }.getOrThrow()))
        if (typingSentAt != 0L) {
            typingSentAt = 0L
            apiCall { api.typing(id, TypingInput(false)) }
        }
    }

    /** À appeler à chaque frappe : n'envoie `typing: true` qu'une fois toutes les 3 s. */
    suspend fun onTyping() {
        val id = colocationId ?: return
        if (now() - typingSentAt < TYPING_THROTTLE_MS) return
        typingSentAt = now()
        apiCall { api.typing(id, TypingInput(true)) }
    }

    /**
     * Écoute le WebSocket de la coloc tant que l'appelant n'est pas annulé.
     * Rend la main uniquement si l'utilisateur ne fait plus partie de la coloc.
     */
    suspend fun listen() = coroutineScope {
        val id = checkNotNull(colocationId)
        val typingTimeouts = mutableMapOf<String, Job>()
        events(id).takeWhile { it != RealtimeEvent.Kicked }.collect { event ->
            when (event) {
                RealtimeEvent.Resync -> catchUp(id)
                is RealtimeEvent.Received -> handle(event.envelope, typingTimeouts)
                RealtimeEvent.Kicked -> Unit
            }
        }
    }

    /** Rattrapage après (re)connexion : on fusionne la dernière page sans perdre l'historique chargé. */
    private suspend fun catchUp(colocationId: String) {
        val page = apiCall { api.list(colocationId) }.getOrNull() ?: return
        page.items.forEach { upsert(messageFromDto(it)) }
    }

    private fun CoroutineScope.handle(envelope: RealtimeEnvelope, typingTimeouts: MutableMap<String, Job>) {
        val data = envelope.data ?: return
        try {
            when (envelope.type) {
                "message.created", "message.updated" -> {
                    val message = messageFromDto(apiJson.decodeFromJsonElement<MessageEventDto>(data).message)
                    upsert(message)
                    message.senderId?.let { stopTyping(it, typingTimeouts) }
                }
                "message.deleted" -> {
                    val deletedId = apiJson.decodeFromJsonElement<MessageDeletedDto>(data).id
                    _messages.update { list ->
                        list.map { if (it.id == deletedId) it.copy(deleted = true, content = null) else it }
                    }
                }
                "typing" -> {
                    val typing = apiJson.decodeFromJsonElement<TypingEventDto>(data)
                    if (typing.userId == userId) return
                    stopTyping(typing.userId, typingTimeouts)
                    if (typing.typing) {
                        _typingUsers.update { it + (typing.userId to typing.firstName) }
                        // Le serveur n'envoie pas toujours `typing: false` : on efface après 5 s.
                        typingTimeouts[typing.userId] = launch {
                            delay(TYPING_TIMEOUT_MS)
                            _typingUsers.update { it - typing.userId }
                        }
                    }
                }
            }
        } catch (_: SerializationException) {
        } catch (_: IllegalArgumentException) {
        }
    }

    private fun stopTyping(userId: String, typingTimeouts: MutableMap<String, Job>) {
        typingTimeouts.remove(userId)?.cancel()
        _typingUsers.update { it - userId }
    }

    /** Remplace le message de même id (réponse REST et évènement portent le même) ou l'ajoute à la fin. */
    private fun upsert(message: Message) = _messages.update { list ->
        if (list.any { it.id == message.id }) list.map { if (it.id == message.id) message else it }
        else list + message
    }

    private companion object {
        const val TYPING_THROTTLE_MS = 3_000L
        const val TYPING_TIMEOUT_MS = 5_000L
    }
}
