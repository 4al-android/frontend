package fr.coloc.app.data.remote

import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.Tokens
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class RealtimeClientTest {
    private val server = MockWebServer()
    private val tokens = TokenStore().apply { save(Tokens("access", "refresh"), persist = false) }
    private lateinit var client: RealtimeClient

    @Before
    fun setUp() {
        server.start()
        val baseUrl = server.url("/api/v1/").toString()
        client = RealtimeClient(createHttpClient(baseUrl, tokens), baseUrl)
    }

    @After
    fun tearDown() = server.close()

    /** Le serveur envoie [frames] dès l'ouverture puis ferme avec [closeCode] (ou reste ouvert). */
    private fun upgrade(vararg frames: String, closeCode: Int? = null) = server.enqueue(
        MockResponse.Builder().webSocketUpgrade(object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                frames.forEach(webSocket::send)
                closeCode?.let { webSocket.close(it, null) }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(code, null)
            }
        }).build(),
    )

    private fun events(count: Int) = runBlocking {
        withTimeout(10_000) { client.events("c1").take(count).toList() }
    }

    @Test
    fun `la connexion est authentifiée puis transmet les évènements`() {
        upgrade("""{"id":1,"type":"message.created","data":{"message":{}},"at":"x"}""", "pas du json")

        val events = events(2)

        assertEquals(RealtimeEvent.Resync, events[0])
        val received = (events[1] as RealtimeEvent.Received).envelope
        assertEquals(1L, received.id)
        assertEquals("message.created", received.type)
        val request = server.takeRequest()
        assertEquals("/api/v1/colocations/c1/ws", request.url.encodedPath)
        assertEquals("Bearer access", request.headers["Authorization"])
    }

    @Test
    fun `la reconnexion reprend depuis le dernier id`() {
        upgrade("""{"id":7,"type":"typing"}""", closeCode = 4401)
        upgrade()

        val events = events(3)

        assertEquals(RealtimeEvent.Resync, events[2])
        server.takeRequest()
        assertEquals("since=7", server.takeRequest().url.encodedQuery)
    }

    @Test
    fun `resync et id en recul demandent un rechargement`() {
        upgrade("""{"id":5,"type":"a"}""", """{"type":"resync"}""", """{"id":2,"type":"b"}""")

        val events = events(5)

        assertEquals(RealtimeEvent.Resync, events[2])
        assertEquals(RealtimeEvent.Resync, events[3])
        assertEquals(2L, (events[4] as RealtimeEvent.Received).envelope.id)
    }

    @Test
    fun `un membre retiré n'est pas reconnecté`() {
        upgrade(closeCode = 4403)

        val events = runBlocking { withTimeout(10_000) { client.events("c1").toList() } }

        assertEquals(listOf(RealtimeEvent.Resync, RealtimeEvent.Kicked), events)
        assertEquals(1, server.requestCount)
    }
}
