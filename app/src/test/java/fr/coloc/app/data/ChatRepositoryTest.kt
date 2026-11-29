package fr.coloc.app.data

import fr.coloc.app.data.remote.RealtimeEvent
import fr.coloc.app.data.remote.apiJson
import fr.coloc.app.data.remote.dto.MessageDto
import fr.coloc.app.data.remote.dto.RealtimeEnvelope
import fr.coloc.app.data.remote.dto.UserRefDto
import fr.coloc.app.data.repository.ChatRepository
import fr.coloc.app.testing.FakeChatApi
import fr.coloc.app.testing.FakeChatColocations
import fr.coloc.app.testing.FakeChatMe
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
    private val repository = ChatRepository(api, FakeChatMe(), FakeChatColocations(), { socket.receiveAsFlow() }, { clock })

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
    fun `ouvrir puis recevoir des messages marque la conversation comme lue`() = runTest {
        api.page = listOf(
            MessageDto("recent", "text", "2026-11-17T18:05:00Z", UserRefDto("u2", "Léa"), "Dernier"),
            message("ancien"),
        )
        repository.load()
        assertEquals(listOf("recent"), api.reads)

        val listening = launch { repository.listen() }
        socket.send(event("message.created", """{"message":{"id":"m3","type":"text","created_at":"2026-11-17T18:10:00Z","content":"Re","sender":{"id":"u2","first_name":"Léa"}}}"""))
        runCurrent()
        assertEquals(listOf("recent", "m3"), api.reads)
        listening.cancel()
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
}
