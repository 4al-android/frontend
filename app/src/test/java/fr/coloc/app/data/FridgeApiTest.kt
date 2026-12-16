package fr.coloc.app.data

import com.sun.net.httpserver.HttpServer
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.Tokens
import fr.coloc.app.data.model.Category
import fr.coloc.app.data.remote.api.FridgeApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.createRetrofit
import fr.coloc.app.data.repository.FridgeRepository
import java.net.InetSocketAddress
import java.util.concurrent.LinkedBlockingQueue
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.create

class FridgeApiTest {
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
    private val fridgeApi = retrofit.create<FridgeApi>()
    private val meApi = retrofit.create<MeApi>()
    private val repository = FridgeRepository(fridgeApi, meApi, tokens)

    @After
    fun stopServer() = server.stop(0)

    @Test
    fun loadsFridgeItemsFromApiWhenLoggedIn() = runBlocking {
        login()
        reply("""{"colocation":{"id":"coloc-fridge-1"}}""")
        reply("""
            {
                "items": [
                    {
                        "id": "f1",
                        "product": {"name": "Lait", "category": "frais"},
                        "quantity": "2",
                        "unit": "l",
                        "days_left": 2,
                        "low_stock": false
                    },
                    {
                        "id": "f2",
                        "product": {"name": "Pâtes", "category": "epicerie"},
                        "quantity": "1",
                        "unit": "pack",
                        "days_left": null,
                        "low_stock": true
                    }
                ],
                "next_cursor": null
            }
        """.trimIndent())

        val products = repository.load()

        assertEquals(2, products.size)
        assertEquals("f1", products[0].id)
        assertEquals("Lait", products[0].name)
        assertEquals(Category.Fresh, products[0].category)
        assertEquals(2, products[0].quantity)
        assertEquals(2, products[0].expiresIn)

        assertEquals("f2", products[1].id)
        assertEquals("Pâtes", products[1].name)
        assertEquals(Category.Pantry, products[1].category)
        assertTrue(products[1].lowStock)

        val calls = requests.toList()
        assertTrue(calls.any { it.path.contains("/colocations/coloc-fridge-1/fridge/items") })
    }

    @Test
    fun addsProductAndAdjustsQuantityViaApi() = runBlocking {
        login()
        reply("""{"colocation":{"id":"coloc-fridge-1"}}""")
        reply("""{"items":[],"next_cursor":null}""")
        repository.load()

        reply("""
            {
                "id": "f-new",
                "product": {"name": "Beurre", "category": "frais"},
                "quantity": "1",
                "unit": "piece",
                "days_left": 5,
                "low_stock": false
            }
        """.trimIndent())

        repository.add("Beurre", Category.Fresh)

        val addReq = requests.last()
        assertEquals("POST", addReq.method)
        assertTrue(addReq.path.endsWith("/fridge/items"))
        val addBody = JSONObject(addReq.body)
        assertEquals("Beurre", addBody.getJSONObject("product").getString("name"))

        val added = repository.products.value.first()
        assertEquals("f-new", added.id)
        assertEquals("Beurre", added.name)

        reply("""
            {
                "id": "f-new",
                "product": {"name": "Beurre", "category": "frais"},
                "quantity": "3",
                "unit": "piece"
            }
        """.trimIndent())

        repository.setQuantity("f-new", 3)
        val adjustReq = requests.last()
        assertEquals("POST", adjustReq.method)
        assertTrue(adjustReq.path.endsWith("/f-new/adjust"))
        val adjustBody = JSONObject(adjustReq.body)
        assertEquals(2, adjustBody.getInt("delta"))
    }

    @Test
    fun neverShowsDemoProductsWithLiveBackend() = runBlocking {
        assertTrue(repository.products.value.isEmpty())
        assertTrue(repository.load().isEmpty())
        assertTrue(requests.isEmpty())
    }

    private fun login() {
        tokens.save(Tokens("access-fridge", "refresh-fridge"), persist = false)
    }

    private fun reply(body: String) = replies.add(Reply(200, body))
}
