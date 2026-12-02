package fr.coloc.app.data

import com.sun.net.httpserver.HttpServer
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.Tokens
import fr.coloc.app.data.remote.api.CoursesApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.createRetrofit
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
import retrofit2.create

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
    private val tokens = TokenStore()
    private val retrofit = createRetrofit("http://127.0.0.1:${server.address.port}/api/v1/", tokens)
    private val api = retrofit.create<CoursesApi>()
    private val me = retrofit.create<MeApi>()
    private val repository = CoursesRepository(api, me)

    @After
    fun stopServer() = server.stop(0)

    @Test
    fun loadsEveryPageAndKeepsOnlyItemsToBuy() = runBlocking {
        login()
        reply("""{"colocation":{"id":"coloc-1"}}""")
        reply("""{"items":[${item("a")},${item("cancelled", "cancelled")},${item("paid", "bought", "e-1")},${item("bought", "bought")}],"next_cursor":"next+/="}""")
        reply("""{"items":[${item("b")}],"next_cursor":null}""")

        val articles = repository.load()

        assertEquals(listOf("a", "b"), articles.map { it.id })
        assertEquals("Lait", articles.first().name)
        assertEquals("1.5 l", articles.first().detail)
        assertEquals("Frais", articles.first().category)
        assertEquals("Camille", articles.first().addedBy)
        assertEquals(249, articles.first().estimatedPriceCents)
        assertFalse(articles.first().checked)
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
    fun addsScannedProductByCatalogId() = runBlocking {
        loadOne()
        reply("""{"id":"p-1","name":"Lait","category_id":2,"default_unit":"l","barcode":"3017620422003"}""")
        reply(item("b"))

        val added = repository.addByBarcode("3017620422003")

        assertEquals("b", added.id)
        val calls = requests.toList()
        assertEquals("/api/v1/products/barcode/3017620422003", calls[2].path)
        val body = JSONObject(calls[3].body)
        assertEquals("p-1", body.getString("product_id"))
        assertEquals("l", body.getString("unit"))
        assertFalse(body.has("name"))
    }

    @Test
    fun unknownBarcodeIsReportedWithoutAddingAnything() = runBlocking {
        loadOne()
        replies.add(Reply(404, "{}"))
        try {
            repository.addByBarcode("0000000000000")
            fail("Le code inconnu doit être signalé")
        } catch (error: ApiException) {
            assertEquals("unknown_barcode", error.code)
            assertTrue(error.message.contains("0000000000000"))
        }
        assertEquals(3, requests.size)
    }

    @Test
    fun checksOutBoughtItemsAsOneExpense() = runBlocking {
        loadOne()
        reply("""{"expense":{"id":"e-1","amount_cents":1250},"items":[${item("a", "bought")}],"feed_event":{}}""")

        val paid = repository.checkout(listOf("a"), 1250, toFridgeIds = listOf("a"))

        assertEquals(listOf("a"), paid)
        val request = requests.last()
        assertEquals("/api/v1/colocations/coloc-1/shopping/checkout", request.path)
        val body = JSONObject(request.body)
        assertEquals("a", body.getJSONArray("item_ids").getString(0))
        assertEquals(1250, body.getInt("total_cents"))
        assertEquals("a", body.getJSONArray("to_fridge_item_ids").getString(0))
        assertFalse(body.has("store"))
        assertFalse(body.has("split"))
    }

    @Test
    fun personalCheckoutChargesOnlyMeAndStoresItemsInMyName() = runBlocking {
        login()
        reply("""{"colocation":{"id":"coloc-1"},"user":{"id":"me-1","first_name":"Rémy"}}""")
        reply("""{"items":[${item("a")}],"next_cursor":null}""")
        repository.load()
        reply("""{"expense":{"id":"e-1","amount_cents":500},"items":[${item("a", "bought")}],"feed_event":{}}""")
        reply("""{"id":"f-1","product":{"name":"Lait","category":"frais"},"quantity":"1","unit":"piece"}""")

        repository.checkout(listOf("a"), 500, toFridgeIds = listOf("a"), personal = true)

        val sent = requests.toList()
        val checkout = JSONObject(sent[sent.size - 2].body)
        assertFalse(checkout.has("to_fridge_item_ids"))
        val share = checkout.getJSONObject("split").getJSONArray("custom").getJSONObject(0)
        assertEquals("me-1", share.getString("user_id"))
        assertEquals(500, share.getInt("share_cents"))
        val toFridge = sent.last()
        assertEquals("/api/v1/colocations/coloc-1/shopping/items/a/to-fridge", toFridge.path)
        assertEquals("me-1", JSONObject(toFridge.body).getString("owner_id"))
    }

    @Test
    fun refreshesExpiredTokenAndRetriesOnce() = runBlocking {
        login()
        replies.add(Reply(401, "{}"))
        reply("""{"access_token":"renewed","refresh_token":"rotated"}""")
        reply("""{"colocation":null}""")

        apiCall { me.getMe() }.getOrThrow()

        val calls = requests.toList()
        assertEquals("/api/v1/auth/refresh", calls[1].path)
        assertEquals("refresh", JSONObject(calls[1].body).getString("refresh_token"))
        assertEquals("Bearer renewed", calls.last().authorization)
        assertEquals(3, calls.size)
    }

    @Test
    fun rejectedRefreshExpiresSharedSession() = runBlocking {
        login()
        replies.add(Reply(401, "{}"))
        replies.add(Reply(400, "{}"))
        val error = apiCall { me.getMe() }.exceptionOrNull() as ApiException
        assertEquals(401, error.status)
        assertNull(tokens.current)
        assertEquals(2, requests.size)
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
        assertEquals(3, requests.size)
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
        assertEquals(1, requests.size)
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
        assertEquals(3, requests.size)
        assertFalse(article.checked)
    }

    private fun login() {
        tokens.save(Tokens("access", "refresh"), persist = false)
    }

    private suspend fun loadOne(): fr.coloc.app.data.model.ShoppingArticle {
        login()
        reply("""{"colocation":{"id":"coloc-1"}}""")
        reply("""{"items":[${item("a")}],"next_cursor":null}""")
        return repository.load().single()
    }

    private fun reply(body: String) = replies.add(Reply(200, body))

    private fun item(id: String, status: String = "to_buy", expenseId: String? = null) = """
        {"id":"$id","product":{"name":"Lait","category":"frais"},"quantity":"1.5",
        "unit":"l","added_by":{"id":"user-1","first_name":"Camille"},"status":"$status",
        "estimated_price_cents":249,"expense_id":${expenseId?.let { "\"$it\"" } ?: "null"}}
    """.trimIndent()
}
