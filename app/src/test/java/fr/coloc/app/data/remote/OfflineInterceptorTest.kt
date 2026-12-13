package fr.coloc.app.data.remote

import androidx.test.core.app.ApplicationProvider
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.Tokens
import fr.coloc.app.data.remote.api.FridgeApi
import fr.coloc.app.data.remote.dto.AdjustInputDto
import kotlinx.coroutines.runBlocking
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import retrofit2.create

@RunWith(RobolectricTestRunner::class)
class OfflineInterceptorTest {
    private val server = MockWebServer().apply { start() }

    @After
    fun stop() = server.close()

    @Test
    fun `une session hors connexion ne contacte jamais le serveur`() = runBlocking {
        val tokens = TokenStore().apply {
            save(Tokens("access", "refresh"), persist = false)
            enterOfflineSession()
        }
        val baseUrl = server.url("/api/v1/").toString()
        val availability = NetworkAvailability(ApplicationProvider.getApplicationContext())
        val api = createRetrofit(baseUrl, createHttpClient(baseUrl, tokens, availability)).create<FridgeApi>()

        val write = apiCall { api.adjust("c1", "f1", AdjustInputDto(1)) }
        val read = apiCall { api.items("c1") }

        assertEquals(NETWORK_ERROR, (write.exceptionOrNull() as ApiException).code)
        assertEquals(NETWORK_ERROR, (read.exceptionOrNull() as ApiException).code)
        assertTrue(read.exceptionOrNull()?.message.orEmpty().isNotBlank())
        assertEquals(0, server.requestCount)
    }
}
