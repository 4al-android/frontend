package fr.coloc.app.data.repository

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.local.ColocDatabase
import fr.coloc.app.data.local.MessageEntity
import fr.coloc.app.data.local.MessageReadEntity
import fr.coloc.app.data.model.Message
import fr.coloc.app.data.model.MessageType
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
import fr.coloc.app.data.remote.dto.ReadInput
import fr.coloc.app.data.remote.dto.RealtimeEnvelope
import fr.coloc.app.data.remote.dto.TypingEventDto
import fr.coloc.app.data.remote.dto.TypingInput
import java.io.IOException
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.decodeFromJsonElement

internal class ChatRepository(
    private val api: ChatApi,
    private val me: MeApi,
    private val colocations: ColocationApi,
    private val events: (colocationId: String) -> Flow<RealtimeEvent>,
    private val now: () -> Long = System::currentTimeMillis,
    private val db: ColocDatabase? = null,
) {
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _typingUsers = MutableStateFlow<Map<String, String>>(emptyMap())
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
        sync()
        markRead(checkNotNull(colocationId))
    }

    suspend fun sync() {
        val colocation = me.activeColocation(db?.colocations())
            ?: throw IOException(AppText.get(R.string.join_for_chat))
        colocationId = colocation.id
        colocationName = colocation.name
        userId = colocation.myUserId
        memberCount = apiCall { colocations.members(colocation.id) }
            .onSuccess { members -> db?.colocations()?.replaceMembers(colocation.id, members.map { it.toEntity(colocation.id) }) }
            .getOrNull()?.size ?: db?.colocations()?.members(colocation.id)?.size ?: 0
        _messages.value = withLocalFallback(local = { localMessages(colocation.id) }) {
            apiCall { api.list(colocation.id) }.getOrThrow().items.map(::messageFromDto).also { store(it) }
        }
    }

    suspend fun send(text: String) {
        require(text.isNotBlank())
        val id = checkNotNull(colocationId)
        val input = MessageInput("text", UUID.randomUUID().toString(), text.trim())
        val sent = messageFromDto(apiCall { api.send(id, input) }.getOrThrow())
        upsert(sent)
        store(listOf(sent))
        markRead(id)
        if (typingSentAt != 0L) {
            typingSentAt = 0L
            apiCall { api.typing(id, TypingInput(false)) }
        }
    }

    /* Toutes les 3 secondes */
    suspend fun onTyping() {
        val id = colocationId ?: return
        if (now() - typingSentAt < TYPING_THROTTLE_MS) return
        typingSentAt = now()
        apiCall { api.typing(id, TypingInput(true)) }
    }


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

    private suspend fun catchUp(colocationId: String) {
        val page = apiCall { api.list(colocationId) }.getOrNull() ?: return
        val messages = page.items.map(::messageFromDto)
        messages.forEach(::upsert)
        store(messages)
    }

    private fun CoroutineScope.handle(envelope: RealtimeEnvelope, typingTimeouts: MutableMap<String, Job>) {
        val data = envelope.data ?: return
        try {
            when (envelope.type) {
                "message.created", "message.updated" -> {
                    val message = messageFromDto(apiJson.decodeFromJsonElement<MessageEventDto>(data).message)
                    upsert(message)
                    launch { store(listOf(message)) }
                    message.senderId?.let { stopTyping(it, typingTimeouts) }
                    if (message.senderId != userId) colocationId?.let { launch { markRead(it) } }
                }
                "message.deleted" -> {
                    val deletedId = apiJson.decodeFromJsonElement<MessageDeletedDto>(data).id
                    _messages.update { list ->
                        list.map { if (it.id == deletedId) it.copy(deleted = true, content = null) else it }
                    }
                    launch { db?.messages()?.markDeleted(deletedId) }
                }
                "typing" -> {
                    val typing = apiJson.decodeFromJsonElement<TypingEventDto>(data)
                    if (typing.userId == userId) return
                    stopTyping(typing.userId, typingTimeouts)
                    if (typing.typing) {
                        _typingUsers.update { it + (typing.userId to typing.firstName) }
                        typingTimeouts[typing.userId] = launch {
                            delay(TYPING_TIMEOUT_MS.milliseconds)
                            _typingUsers.update { it - typing.userId }
                        }
                    }
                }
            }
        } catch (_: SerializationException) {
        } catch (_: IllegalArgumentException) {
        }
    }

    private suspend fun markRead(colocationId: String) {
        val last = _messages.value.maxByOrNull { it.createdAt } ?: return
        apiCall { api.markRead(colocationId, ReadInput(last.id)) }
    }

    private fun stopTyping(userId: String, typingTimeouts: MutableMap<String, Job>) {
        typingTimeouts.remove(userId)?.cancel()
        _typingUsers.update { it - userId }
    }

    private suspend fun store(messages: List<Message>) {
        val cid = colocationId ?: return
        db?.messages()?.save(
            messages.map { it.toEntity(cid) },
            messages.flatMap { message -> message.readBy.map { MessageReadEntity(message.id, it) } },
        )
    }

    private suspend fun localMessages(colocationId: String): List<Message>? {
        val dao = db?.messages() ?: return null
        val readers = dao.reads(colocationId).groupBy({ it.messageId }, { it.userId })
        return dao.messages(colocationId).map { it.toMessage(readers[it.id].orEmpty()) }
    }

    private fun upsert(message: Message) = _messages.update { list ->
        if (list.any { it.id == message.id }) list.map { if (it.id == message.id) message else it }
        else list + message
    }

    private companion object {
        const val TYPING_THROTTLE_MS = 3_000L
        const val TYPING_TIMEOUT_MS = 5_000L
    }
}

private fun Message.toEntity(colocationId: String) = MessageEntity(
    id = id,
    colocationId = colocationId,
    type = type.name.lowercase(),
    senderId = senderId,
    senderName = senderName,
    senderAvatarUrl = senderPhoto,
    content = content,
    createdAt = createdAt,
    attachmentUrl = attachmentUrl,
    sharedSummary = sharedSummary,
    replyExcerpt = replyExcerpt,
    edited = edited,
    deleted = deleted,
)

private fun MessageEntity.toMessage(readBy: List<String>) = Message(
    id = id,
    type = MessageType.entries.firstOrNull { it.name.equals(type, ignoreCase = true) } ?: MessageType.TEXT,
    senderId = senderId,
    senderName = senderName,
    senderPhoto = senderAvatarUrl?.let(::mediaUrl),
    content = content,
    createdAt = createdAt,
    attachmentUrl = attachmentUrl,
    sharedSummary = sharedSummary,
    replyExcerpt = replyExcerpt,
    edited = edited,
    deleted = deleted,
    readBy = readBy,
)
