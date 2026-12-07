package fr.coloc.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import fr.coloc.app.data.local.ApiResponseCacheRepository
import fr.coloc.app.data.local.ColocDatabase
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.Tokens
import fr.coloc.app.data.model.Category
import fr.coloc.app.data.remote.NetworkAvailability
import fr.coloc.app.data.remote.api.FridgeApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.createHttpClient
import fr.coloc.app.data.remote.createRetrofit
import fr.coloc.app.data.repository.FridgeRepository
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.create

@RunWith(AndroidJUnit4::class)
class OfflineRoomInstrumentedTest {
    private lateinit var context: Context
    private lateinit var database: ColocDatabase
    private lateinit var server: MockWebServer
    private lateinit var tokens: TokenStore
    private lateinit var cacheRepository: ApiResponseCacheRepository
    private lateinit var availability: NetworkAvailability

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, ColocDatabase::class.java).build()
        cacheRepository = ApiResponseCacheRepository(database.cachedApiResponseDao())
        tokens = TokenStore()
        availability = NetworkAvailability(context)
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown() {
        server.close()
        database.close()
    }

    @Test
    fun cachesFakeApiDataInRoomAndReadsItOffline() = runBlocking {
        tokens.save(Tokens("fake-access-token", "fake-refresh-token"), persist = false)
        val sessionId = tokens.session.value!!
        val baseUrl = server.url("/api/v1/").toString()

        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .addHeader("Content-Type", "application/json")
                .body("""{"colocation":{"id":"coloc-emu-1"}}""")
                .build(),
        )
        server.enqueue(
            MockResponse.Builder()
                .code(200)
                .addHeader("Content-Type", "application/json")
                .body(
                    """
                    {
                        "items": [
                            {
                                "id": "item-1",
                                "product": {"name": "Lait d'avoine", "category": "frais"},
                                "quantity": "2",
                                "unit": "l",
                                "days_left": 4,
                                "low_stock": false
                            },
                            {
                                "id": "item-2",
                                "product": {"name": "Oeufs bio", "category": "frais"},
                                "quantity": "6",
                                "unit": "piece",
                                "days_left": 10,
                                "low_stock": false
                            }
                        ],
                        "next_cursor": null
                    }
                    """.trimIndent(),
                )
                .build(),
        )

        val httpClient = createHttpClient(baseUrl, tokens, cacheRepository, availability)
        val retrofit = createRetrofit(baseUrl, httpClient)
        val onlineRepository = FridgeRepository(retrofit.create<FridgeApi>(), retrofit.create<MeApi>(), tokens)

        val onlineProducts = onlineRepository.load()
        assertEquals(2, onlineProducts.size)
        assertEquals("Lait d'avoine", onlineProducts[0].name)
        assertEquals(Category.Fresh, onlineProducts[0].category)
        assertEquals("Oeufs bio", onlineProducts[1].name)

        // Vérifie la présence réelle des réponses dans Room
        val cachedMe = cacheRepository.find(sessionId, "${baseUrl}me")
        assertNotNull(cachedMe)
        assertTrue(cachedMe!!.body.decodeToString().contains("coloc-emu-1"))

        // Passage en mode hors connexion et arrêt du serveur HTTP
        tokens.enterOfflineSession()
        server.close()

        val offlineRepository = FridgeRepository(retrofit.create<FridgeApi>(), retrofit.create<MeApi>(), tokens)
        val offlineProducts = offlineRepository.load()

        assertEquals(2, offlineProducts.size)
        assertEquals("Lait d'avoine", offlineProducts[0].name)
        assertEquals(2, offlineProducts[0].quantity)
        assertEquals("Oeufs bio", offlineProducts[1].name)
        assertEquals(6, offlineProducts[1].quantity)

        // Les mutations sont bloquées hors connexion
        offlineRepository.add("Beurre", Category.Fresh)
        assertEquals(2, offlineRepository.products.value.size)

        // Le nettoyage de session purge Room
        cacheRepository.clearSession(sessionId)
        assertNull(cacheRepository.find(sessionId, "${baseUrl}me"))
    }
}
