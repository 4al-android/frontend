package fr.coloc.app.data

import fr.coloc.app.data.remote.RealtimeEvent
import fr.coloc.app.data.remote.api.ChatApi
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.dto.JoinInput
import fr.coloc.app.data.remote.dto.MemberDto
import fr.coloc.app.data.remote.dto.NewColocationInput
import fr.coloc.app.data.remote.dto.RoomInput
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiJson
import fr.coloc.app.data.remote.dto.ActiveColocationDto
import fr.coloc.app.data.remote.dto.MeDto
import fr.coloc.app.data.remote.dto.MessageDto
import fr.coloc.app.data.remote.dto.MessageInput
import fr.coloc.app.data.remote.dto.MessagePageDto
import fr.coloc.app.data.remote.dto.RealtimeEnvelope
import fr.coloc.app.data.remote.dto.SettingsInput
import fr.coloc.app.data.remote.dto.TypingInput
import fr.coloc.app.data.remote.dto.UserRefDto
import fr.coloc.app.data.repository.ChatRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatRepositoryTest {
    private val api = FakeChatApi()
    private val socket = Channel<RealtimeEvent>(Channel.UNLIMITED)
    private var clock = 0L
    private val repository = ChatRepository(api, FakeMe(), FakeColocations(), { socket.receiveAsFlow() }, { clock })

    private fun message(id: String, sender: String = "u2", content: String = "Salut") =
        MessageDto(id, "text", "2026-11-17T18:00:00Z", UserRefDto(sender, "Léa"), content)

    private fun event(type: String, data: String) =
        RealtimeEvent.Received(RealtimeEnvelope(type, 1, apiJson.parseToJsonElement(data).jsonObject))

    @Test
    fun `load lit la coloc active et les derniers messages`() = runTest {
        api.page = listOf(message("m1"))

        repository.load()

        assertEquals("Coloc Voltaire", repository.colocationName)
        assertEquals("u1", repository.userId)
        assertEquals(2, repository.memberCount)
        assertEquals(listOf("m1"), repository.messages.value.map { it.id })
        assertEquals("Léa", repository.messages.value.single().senderName)
    }

    @Test
    fun `send ajoute le message une seule fois même si le WebSocket le renvoie`() = runTest {
        repository.load()
        val listening = launch { repository.listen() }

        repository.send("  Coucou ")
        socket.send(event("message.created", """{"message":{"id":"sent","type":"text","created_at":"x","content":"Coucou"}}"""))
        runCurrent()

        assertEquals("Coucou", api.sent.single().content)
        assertEquals(listOf("sent"), repository.messages.value.map { it.id })
        listening.cancel()
    }

    @Test
    fun `les évènements mettent à jour et suppriment les messages`() = runTest {
        api.page = listOf(message("m1"))
        repository.load()
        val listening = launch { repository.listen() }

        socket.send(event("message.updated", """{"message":{"id":"m1","type":"text","created_at":"x","content":"Modifié","edited_at":"y"}}"""))
        runCurrent()
        assertEquals("Modifié", repository.messages.value.single().content)
        assertTrue(repository.messages.value.single().edited)

        socket.send(event("message.deleted", """{"id":"m1"}"""))
        runCurrent()
        assertTrue(repository.messages.value.single().deleted)
        listening.cancel()
    }

    @Test
    fun `typing affiche le prénom puis l'efface après 5 s, sauf le sien`() = runTest {
        repository.load()
        val listening = launch { repository.listen() }

        socket.send(event("typing", """{"user_id":"u1","first_name":"Moi","typing":true}"""))
        socket.send(event("typing", """{"user_id":"u3","first_name":"Racim","typing":true}"""))
        runCurrent()
        assertEquals(mapOf("u3" to "Racim"), repository.typingUsers.value)

        advanceTimeBy(5_001)
        assertEquals(emptyMap<String, String>(), repository.typingUsers.value)
        listening.cancel()
    }

    @Test
    fun `resync fusionne la dernière page et Kicked arrête l'écoute`() = runTest {
        api.page = listOf(message("m1"))
        repository.load()
        api.page = listOf(message("m1"), message("m2"))

        socket.send(RealtimeEvent.Resync)
        socket.send(RealtimeEvent.Kicked)
        repository.listen()

        assertEquals(listOf("m1", "m2"), repository.messages.value.map { it.id })
    }

    @Test
    fun `onTyping est limité à un envoi toutes les 3 s et send le coupe`() = runTest {
        repository.load()
        clock = 10_000

        repository.onTyping()
        clock += 1_000
        repository.onTyping()
        repository.send("ok")

        assertEquals(listOf(true, false), api.typing)
    }

    private class FakeMe : MeApi {
        override suspend fun getMe() = MeDto(ActiveColocationDto("c1", "Coloc Voltaire"), UserRefDto("u1", "Rémy"))
        override suspend fun updateSettings(body: SettingsInput) = Unit
    }

    private class FakeColocations : ColocationApi {
        override suspend fun members(colocationId: String) = listOf(MemberDto("u1", "Rémy"), MemberDto("u2", "Léa"))
        override suspend fun create(body: NewColocationInput) = throw UnsupportedOperationException()
        override suspend fun join(code: String, body: JoinInput) = throw UnsupportedOperationException()
        override suspend fun updateRoom(colocationId: String, body: RoomInput) = Unit
    }

    private class FakeChatApi : ChatApi {
        var page = emptyList<MessageDto>()
        val sent = mutableListOf<MessageInput>()
        val typing = mutableListOf<Boolean>()

        override suspend fun list(colocationId: String, limit: Int, before: String?, after: String?) =
            MessagePageDto(page)

        override suspend fun send(colocationId: String, body: MessageInput): MessageDto {
            sent += body
            return MessageDto("sent", "text", "x", UserRefDto("u1", "Rémy"), body.content)
        }

        override suspend fun typing(colocationId: String, body: TypingInput) {
            typing += body.typing
        }
    }
}
