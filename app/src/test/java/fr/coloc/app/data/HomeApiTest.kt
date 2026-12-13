package fr.coloc.app.data

import com.sun.net.httpserver.HttpServer
import fr.coloc.app.BuildConfig
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.Tokens
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.HomeApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.createRetrofit
import fr.coloc.app.data.repository.ColocRepository
import java.net.InetSocketAddress
import java.util.concurrent.LinkedBlockingQueue
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.create

class HomeApiTest {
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
    private val homeApi = retrofit.create<HomeApi>()
    private val meApi = retrofit.create<MeApi>()
    private val colocationApi = retrofit.create<ColocationApi>()
    private val repository = ColocRepository(homeApi, meApi, colocationApi, tokens)

    @After
    fun stopServer() = server.stop(0)

    @Test
    fun loadsHomeAggregateAndTogglesThanks() = runBlocking {
        login()
        reply("""{"colocation":{"id":"coloc-home-1"}}""")
        reply("""
            {
                "greeting": {
                    "first_name": "Léa",
                    "date": "2026-11-19"
                },
                "badges": {
                    "unread_messages": 2,
                    "unread_notifications": 1
                },
                "tasks_week": {
                    "done": 4,
                    "total": 6,
                    "percent": 67,
                    "by_member": [
                        {"user_id": "u-lea", "done": 2, "total": 3},
                        {"user_id": "u-remy", "done": 2, "total": 3}
                    ]
                },
                "fridge_watch": [],
                "feed": [
                    {
                        "id": "ev-1",
                        "type": "shopping_done",
                        "actor": {"id": "u-racim", "first_name": "Racim"},
                        "payload": {
                            "store": "Monoprix Voltaire",
                            "items": ["Pains", "Chocolat"],
                            "total_cents": 1250,
                            "to_fridge_count": 2
                        },
                        "created_at": "2026-11-19T10:00:00Z",
                        "thanks_count": 2,
                        "thanked_by_me": false,
                        "thanks_users": ["Erwan", "Rémy"]
                    }
                ]
            }
        """.trimIndent())
        reply("""[{"user_id": "u-lea", "first_name": "Léa"}, {"user_id": "u-remy", "first_name": "Rémy"}]""")

        val loaded = repository.load()
        assertTrue(loaded)
        assertEquals(Owner.Lea, repository.currentUser)

        val activity = repository.activity.value
        assertEquals("Monoprix Voltaire", activity.place)
        assertEquals(1250, activity.totalCents)
        assertEquals(2, activity.thanks)
        assertEquals(false, activity.thanked)

        reply("""{"thanks_count": 3}""")
        repository.toggleThanks()

        val calls = requests.toList()
        val reactCall = calls.last()
        assertEquals("POST", reactCall.method)
        assertTrue(reactCall.path.endsWith("/reactions"))
        assertTrue(repository.activity.value.thanked)
        assertEquals(3, repository.activity.value.thanks)
    }

    @Test
    fun `les photos des colocs remontent jusqu'à l'accueil, la mienne par défaut quand je suis cité`() = runBlocking {
        login()
        reply("""{"colocation":{"id":"c1"},"user":{"id":"u-lea","first_name":"Léa","avatar_url":"/media/lea.jpg"}}""")
        reply("""
            {
                "greeting": {"first_name": "Léa", "date": "2026-11-19"},
                "badges": {},
                "tasks_week": {
                    "done": 1, "total": 2,
                    "by_member": [
                        {"user_id": "u-lea", "done": 1, "total": 1},
                        {"user_id": "u-remy", "done": 0, "total": 1},
                        {"user_id": "u-erwan", "done": 0, "total": 0, "avatar_url": "https://cdn.coloc.fr/erwan.jpg"}
                    ]
                },
                "feed": [{
                    "id": "ev-1", "type": "task_completed",
                    "actor": {"id": "u-lea", "first_name": "Léa"},
                    "created_at": "2026-11-19T10:00:00Z",
                    "thanks_users": ["Rémy", "Racim"]
                }]
            }
        """.trimIndent())
        reply("""[
            {"user_id": "u-lea", "first_name": "Léa"},
            {"user_id": "u-remy", "first_name": "Rémy", "avatar_url": "https://cdn.coloc.fr/remy.jpg"},
            {"user_id": "u-erwan", "first_name": "Erwan"}
        ]""")

        assertTrue(repository.load())
        val mine = BuildConfig.API_BASE_URL + "media/lea.jpg"
        assertEquals(mine, repository.userPhoto.value)
        assertEquals(
            listOf(mine, "https://cdn.coloc.fr/remy.jpg", "https://cdn.coloc.fr/erwan.jpg"),
            repository.contributions.value.map { it.photo },
        )
        val activity = repository.feed.value.single()
        assertEquals(mine, activity.authorPhoto)
        assertEquals(listOf("https://cdn.coloc.fr/remy.jpg", null), activity.thankedByPhotos)
    }

    private fun login() {
        tokens.save(Tokens("access-home", "refresh-home"), persist = false)
    }

    private fun reply(body: String) = replies.add(Reply(200, body))
}
