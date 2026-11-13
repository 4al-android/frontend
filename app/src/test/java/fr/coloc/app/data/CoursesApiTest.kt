package fr.coloc.app.data

import com.sun.net.httpserver.HttpServer
import fr.coloc.app.data.remote.ApiClient
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.data.repository.CoursesRepository
import java.io.IOException
import java.net.InetSocketAddress
import java.util.concurrent.LinkedBlockingQueue
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.*
import org.junit.Test

class CoursesApiTest {
    private data class Reply(val status: Int, val body: String)
    private data class Request(val path: String, val method: String, val body: String, val authorization: String?)

    private val replies = LinkedBlockingQueue<Reply>()
    private val requests = LinkedBlockingQueue<Request>()
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/") { exchange ->
            requests.add(Request(
                exchange.requestURI.toString(), exchange.requestMethod,
                exchange.requestBody.bufferedReader().use { it.readText() },
                exchange.requestHeaders.getFirst("Authorization"),
            ))
            val reply = replies.poll() ?: Reply(500, "{}")
            val bytes = reply.body.toByteArray(Charsets.UTF_8)
            exchange.sendResponseHeaders(reply.status, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
            exchange.close()
        }
        start()
    }
    private val api = ApiClient("http://127.0.0.1:${server.address.port}/")
    private val repository = CoursesRepository(api)

    @After
    fun stopServer() = server.stop(0)

    @Test
    fun loadsEveryPageAndKeepsServerIdentityAndStatus() = runBlocking {
        login()
        reply("""{"colocation":{"id":"coloc-1"}}""")
        reply("""{"items":[${item("a")},${item("cancelled", "cancelled")}],"next_cursor":"next+/="}""")
        reply("""{"items":[${item("b", "bought")}],"next_cursor":null}""")

        val articles = repository.load()

        assertEquals(listOf("a", "b"), articles.map { it.id })
        assertEquals("Lait", articles.first().name)
        assertEquals("1.5 l", articles.first().detail)
        assertEquals("Frais", articles.first().category)
        assertEquals("Camille", articles.first().addedBy)
        assertFalse(articles.first().checked)
        assertTrue(articles.last().checked)
        val calls = requests.toList()
        assertEquals("/api/v1/colocations/coloc-1/shopping/items?limit=100&cursor=next%2B%2F%3D", calls.last().path)
        assertEquals("Bearer access", calls.last().authorization)
    }

    @Test
    fun addsAndChecksAndUnchecksUsingServerResponses() = runBlocking {
        loadOne()
        reply(item("a"))
        val added = repository.add("  Lait  ")
        val addRequest = requests.last()
        val body = JSONObject(addRequest.body)
        assertEquals("POST", addRequest.method)
        assertEquals("Lait", body.getString("name"))
        assertEquals("1", body.getString("quantity"))
        assertEquals("piece", body.getString("unit"))

        reply(item("a", "bought"))
        val checked = repository.toggle(added)
        assertTrue(checked.checked)
        assertTrue(requests.last().path.endsWith("/a/check"))
        assertEquals("{}", requests.last().body)

        reply(item("a"))
        assertFalse(repository.toggle(checked).checked)
        assertTrue(requests.last().path.endsWith("/a/uncheck"))
    }

    @Test
    fun refreshesExpiredTokenAndRetriesOnce() = runBlocking {
        login()
        replies.add(Reply(401, "{}"))
        reply("""{"access_token":"renewed","refresh_token":"rotated"}""")
        reply("""{"colocation":null}""")

        api.request("GET", "me")

        val calls = requests.toList()
        assertEquals("/api/v1/auth/refresh", calls[2].path)
        assertEquals("refresh", JSONObject(calls[2].body).getString("refresh_token"))
        assertEquals("Bearer renewed", calls.last().authorization)
        assertEquals(4, calls.size)
    }

    @Test
    fun rejectedRefreshExpiresSessionWithoutRepeatedRequests() = runBlocking {
        login()
        replies.add(Reply(401, "{}"))
        replies.add(Reply(400, "{}"))
        repeat(2) {
            try {
                api.request("GET", "me")
                fail("La session doit expirer")
            } catch (error: ApiException) {
                assertEquals(401, error.status)
            }
        }
        assertEquals(3, requests.size)
    }

    @Test
    fun repeatedCursorFailsInsteadOfLooping() = runBlocking {
        login()
        reply("""{"colocation":{"id":"coloc-1"}}""")
        repeat(2) { reply("""{"items":[],"next_cursor":"same"}""") }
        try {
            repository.load()
            fail("Le curseur répété doit être refusé")
        } catch (error: IOException) {
            assertTrue(error.message.orEmpty().contains("Pagination"))
        }
        assertEquals(4, requests.size)
    }

    @Test
    fun rejectsMissingColocationWithoutLoadingShopping() = runBlocking {
        login()
        reply("""{"colocation":null}""")
        try {
            repository.load()
            fail("Une colocation est obligatoire")
        } catch (error: IOException) {
            assertTrue(error.message.orEmpty().contains("Rejoignez"))
        }
        assertEquals(2, requests.size)
    }

    @Test
    fun reportsFailedMutationWithoutRetryingIt() = runBlocking {
        val article = loadOne()
        replies.add(Reply(409, "{}"))
        try {
            repository.toggle(article)
            fail("Le conflit doit être signalé")
        } catch (error: ApiException) {
            assertEquals(409, error.status)
        }
        assertEquals(4, requests.size)
        assertFalse(article.checked)
    }

    private suspend fun login() {
        reply("""{"access_token":"access","refresh_token":"refresh"}""")
        api.login("test@example.com", "test-password")
    }

    private suspend fun loadOne(): fr.coloc.app.data.model.ShoppingArticle {
        login()
        reply("""{"colocation":{"id":"coloc-1"}}""")
        reply("""{"items":[${item("a")}],"next_cursor":null}""")
        return repository.load().single()
    }

    private fun reply(body: String) = replies.add(Reply(200, body))

    private fun item(id: String, status: String = "to_buy") = """
        {"id":"$id","product":{"name":"Lait","category":"frais"},"quantity":"1.5",
        "unit":"l","added_by":{"id":"user-1","first_name":"Camille"},"status":"$status"}
    """.trimIndent()
}
