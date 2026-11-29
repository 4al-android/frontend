package fr.coloc.app.data

import com.sun.net.httpserver.HttpServer
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.model.GeoPoint
import fr.coloc.app.data.model.MapArea
import fr.coloc.app.data.model.MapFilter
import fr.coloc.app.data.remote.createRetrofit
import fr.coloc.app.data.repository.MapRepository
import java.net.InetSocketAddress
import java.net.URLDecoder
import java.util.concurrent.LinkedBlockingQueue
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.create

class MapRepositoryTest {
    private data class Request(val method: String, val target: String, val body: String)

    private val replies = LinkedBlockingQueue<Pair<Int, String>>()
    private val requests = LinkedBlockingQueue<Request>()
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/") { exchange ->
            requests.add(
                Request(
                    exchange.requestMethod,
                    URLDecoder.decode(exchange.requestURI.toString(), Charsets.UTF_8),
                    exchange.requestBody.bufferedReader().use { it.readText() },
                ),
            )
            val (status, body) = replies.poll() ?: (500 to "{}")
            val bytes = body.toByteArray()
            exchange.sendResponseHeaders(status, if (status == 204) -1 else bytes.size.toLong())
            if (status != 204) exchange.responseBody.use { it.write(bytes) }
            exchange.close()
        }
        start()
    }
    private val retrofit = createRetrofit("http://127.0.0.1:${server.address.port}/api/v1/", TokenStore())
    private val repository = MapRepository(retrofit.create(), retrofit.create())

    @After
    fun stop() = server.stop(0)

    @Test
    fun `la recherche envoie la zone, les filtres et ma position`() = runBlocking {
        replies.add(
            200 to """
            {"clusters":[{"lat":48.87,"lng":2.38,"count":7}],
             "items":[{"id":"c1","name":"Coloc des Lilas","city":"Paris","members_count":5,"rooms_available":1,
                       "public_location":{"latitude":48.872,"longitude":2.387}}]}
            """,
        )

        val result = repository.search(
            MapArea(2.3, 48.8, 2.4, 48.9, 14),
            setOf(MapFilter.ROOMS_AVAILABLE, MapFilter.SMALL_COLOC, MapFilter.BUDGET),
            GeoPoint(48.86, 2.35),
        ).getOrThrow()

        val target = requests.take().target
        assertTrue(target, target.startsWith("/api/v1/map/colocations?bbox=2.3,48.8,2.4,48.9&zoom=14&lat=48.86&lng=2.35"))
        assertTrue(target, target.endsWith("&rooms_available=true&members_min=2&members_max=4&rent_max_cents=70000"))
        assertEquals("Coloc des Lilas", result.colocs.single().name)
        assertEquals(GeoPoint(48.872, 2.387), result.colocs.single().position)
        assertEquals(7, result.clusters.single().count)
    }

    @Test
    fun `sans filtre la recherche n'envoie que la zone`() = runBlocking {
        replies.add(200 to """{"clusters":[],"items":[]}""")
        repository.search(MapArea(2.3, 48.8, 2.4, 48.9, 12), emptySet(), null).getOrThrow()
        assertEquals("/api/v1/map/colocations?bbox=2.3,48.8,2.4,48.9&zoom=12", requests.take().target)
    }

    @Test
    fun `la fiche convertit les membres et le statut de demande`() = runBlocking {
        replies.add(
            200 to """
            {"id":"c1","name":"Coloc des Lilas","city":"Paris 20e","neighborhood":"Belleville","members_count":5,
             "max_members":6,"rooms_available":1,"rent_estimate_cents":62000,"distance_m":1200.0,
             "public_location":{"latitude":48.872,"longitude":2.387},"is_favorite":true,
             "my_join_request_status":"pending","members":[{"first_name":"Clara"},{"first_name":"Malik"}]}
            """,
        )

        val detail = repository.detail("c1", GeoPoint(48.86, 2.35)).getOrThrow()

        assertEquals("/api/v1/map/colocations/c1?lat=48.86&lng=2.35", requests.take().target)
        assertEquals(listOf("Clara", "Malik"), detail.memberNames)
        assertEquals(62000, detail.rentCents)
        assertEquals("pending", detail.joinStatus)
        assertTrue(detail.isFavorite)
    }

    @Test
    fun `favori et demande d'adhésion appellent les bons endpoints`() = runBlocking {
        replies.add(204 to "")
        replies.add(204 to "")
        replies.add(201 to """{"id":"r1","status":"pending"}""")

        repository.setFavorite("c1", true).getOrThrow()
        repository.setFavorite("c1", false).getOrThrow()
        repository.requestJoin("c1", "Bonjour !").getOrThrow()

        assertEquals("PUT /api/v1/me/favorites/c1", requests.take().let { "${it.method} ${it.target}" })
        assertEquals("DELETE /api/v1/me/favorites/c1", requests.take().let { "${it.method} ${it.target}" })
        val join = requests.take()
        assertEquals("POST /api/v1/map/colocations/c1/join-requests", "${join.method} ${join.target}")
        assertEquals("""{"message":"Bonjour !"}""", join.body)
    }

    @Test
    fun `ma maison préfère la position précise`() = runBlocking {
        replies.add(200 to """{"colocation":{"id":"mine"}}""")
        replies.add(
            200 to """{"location":{"latitude":48.1,"longitude":2.1},"public_location":{"latitude":48.2,"longitude":2.2}}""",
        )
        assertEquals(GeoPoint(48.1, 2.1), repository.myHome().getOrThrow())
        requests.take()
        assertEquals("/api/v1/colocations/mine", requests.take().target)
    }

    @Test
    fun `sans coloc il n'y a pas de maison`() = runBlocking {
        replies.add(200 to """{}""")
        assertNull(repository.myHome().getOrThrow())
    }
}
