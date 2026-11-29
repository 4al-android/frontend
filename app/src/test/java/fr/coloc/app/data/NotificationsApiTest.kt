package fr.coloc.app.data

import com.sun.net.httpserver.HttpServer
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.Tokens
import fr.coloc.app.data.model.NotificationType
import fr.coloc.app.data.model.formatRelativeTime
import fr.coloc.app.data.remote.api.NotificationsApi
import fr.coloc.app.data.remote.createRetrofit
import fr.coloc.app.data.repository.NotificationRepository
import java.net.InetSocketAddress
import java.time.Instant
import java.util.concurrent.LinkedBlockingQueue
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.create

class NotificationsApiTest {
    private data class Reply(val status: Int, val body: String)
    private data class Request(val path: String, val method: String, val body: String, val authorization: String?)

    private val replies = LinkedBlockingQueue<Reply>()
    private val requests = LinkedBlockingQueue<Request>()
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/") { exchange ->
            requests.add(
                Request(
                    exchange.requestURI.toString(),
                    exchange.requestMethod,
                    exchange.requestBody.bufferedReader().use { it.readText() },
                    exchange.requestHeaders.getFirst("Authorization"),
                ),
            )
            val reply = replies.poll() ?: Reply(500, "{}")
            val bytes = reply.body.toByteArray(Charsets.UTF_8)
            exchange.sendResponseHeaders(reply.status, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
            exchange.close()
        }
        start()
    }
    private val tokens = TokenStore()
    private val retrofit = createRetrofit("http://127.0.0.1:${server.address.port}/api/v1/", tokens)
    private val api = retrofit.create<NotificationsApi>()
    private val repository = NotificationRepository(api, tokens)

    @After
    fun stopServer() = server.stop(0)

    @Test
    fun loadsNotificationsFromApiWhenLoggedIn() = runBlocking {
        tokens.save(Tokens("access-token-123", "refresh-token"), persist = false)

        val json = """
            {
                "items": [
                    {
                        "id": "e2f1b4a0-7612-4299-b1d5-e32087612345",
                        "type": "shopping_done",
                        "title": "Courses terminées",
                        "body": "5 articles ajoutés",
                        "created_at": "${Instant.now()}",
                        "read_at": null
                    },
                    {
                        "id": "c1a2b3c4-1234-5678-9abc-def012345678",
                        "type": "fridge_expiring",
                        "title": "Produit à surveiller",
                        "body": "Lait expire bientôt",
                        "created_at": "${Instant.now().minusSeconds(3600)}",
                        "read_at": "${Instant.now()}"
                    }
                ],
                "next_cursor": null,
                "unread_count": 1
            }
        """.trimIndent()

        replies.add(Reply(200, json))

        val list = repository.load()

        assertEquals(2, list.size)
        assertEquals("e2f1b4a0-7612-4299-b1d5-e32087612345", list[0].id)
        assertEquals(NotificationType.ShoppingDone, list[0].type)
        assertFalse(list[0].read)
        assertEquals(NotificationType.FridgeExpiring, list[1].type)
        assertTrue(list[1].read)
        assertEquals(1, repository.unreadCount.value)

        val req = requests.poll()
        assertEquals("/api/v1/me/notifications?limit=50", req?.path)
        assertEquals("Bearer access-token-123", req?.authorization)
    }

    @Test
    fun fetchesUnreadCountFromApi() = runBlocking {
        tokens.save(Tokens("access-token-123", "refresh-token"), persist = false)

        replies.add(Reply(200, """{"count": 4}"""))

        val count = repository.fetchUnreadCount()

        assertEquals(4, count)
        assertEquals(4, repository.unreadCount.value)

        val req = requests.poll()
        assertEquals("/api/v1/me/notifications/unread-count", req?.path)
        assertEquals("Bearer access-token-123", req?.authorization)
    }

    @Test
    fun marksNotificationAsReadOnApi() = runBlocking {
        tokens.save(Tokens("access-token-123", "refresh-token"), persist = false)

        replies.add(Reply(204, ""))

        repository.markAsRead("e2f1b4a0-7612-4299-b1d5-e32087612345")

        val req = requests.poll()
        assertEquals("/api/v1/me/notifications/e2f1b4a0-7612-4299-b1d5-e32087612345/read", req?.path)
        assertEquals("POST", req?.method)
        assertEquals("Bearer access-token-123", req?.authorization)
    }

    @Test
    fun marksAllAsReadOnApi() = runBlocking {
        tokens.save(Tokens("access-token-123", "refresh-token"), persist = false)

        replies.add(Reply(204, ""))

        repository.markAllAsRead()

        val req = requests.poll()
        assertEquals("/api/v1/me/notifications/read-all", req?.path)
        assertEquals("POST", req?.method)
        assertEquals("Bearer access-token-123", req?.authorization)
        assertEquals(0, repository.unreadCount.value)
    }

    @Test
    fun staysEmptyWithoutCallingApiWhenNotLoggedIn() = runBlocking {
        tokens.clear()

        val list = repository.load()

        assertTrue(list.isEmpty())
        assertEquals(0, requests.size)
    }

    @Test
    fun formatsRelativeTimeCorrectly() {
        val now = Instant.now()
        assertEquals("À l'instant", formatRelativeTime(now.toString()))
        assertEquals("Il y a 5 min", formatRelativeTime(now.minusSeconds(300).toString()))
        assertEquals("Il y a 2 h", formatRelativeTime(now.minusSeconds(7200).toString()))
        assertEquals("Hier", formatRelativeTime(now.minusSeconds(86400).toString()))
    }
}
