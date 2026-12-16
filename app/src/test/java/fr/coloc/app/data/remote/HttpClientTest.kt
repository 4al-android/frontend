package fr.coloc.app.data.remote

import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.Tokens
import fr.coloc.app.data.remote.api.AuthApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.dto.LoginRequest
import fr.coloc.app.data.remote.dto.SettingsInput
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.create

class HttpClientTest {
    private val server = MockWebServer()
    private val tokens = TokenStore()
    private lateinit var auth: AuthApi
    private lateinit var me: MeApi

    @Before
    fun setUp() {
        server.start()
        val retrofit = createRetrofit(server.url("/api/v1/").toString(), tokens)
        auth = retrofit.create()
        me = retrofit.create()
    }

    @After
    fun tearDown() = server.close()

    private fun respond(code: Int, body: String = "") =
        server.enqueue(MockResponse.Builder().code(code).body(body).build())

    @Test
    fun `le corps est envoyé en snake_case et la session est lue`() = runTest {
        respond(200, """{"access_token":"a","refresh_token":"r","token_type":"Bearer","expires_in":900,"user":{"id":"u","email":"e","first_name":"R","last_name":"T","created_at":"x"}}""")
        val session = apiCall { auth.login(LoginRequest("e", "p", "Pixel")) }.getOrThrow()
        assertEquals("a", session.accessToken)
        assertEquals("R", session.user.firstName)
        val request = server.takeRequest()
        assertEquals("/api/v1/auth/login", request.url.encodedPath)
        assertTrue(request.body!!.utf8().contains("\"device_name\":\"Pixel\""))
        assertNull(request.headers["Authorization"])
    }

    @Test
    fun `une erreur API devient une ApiException lisible`() = runTest {
        respond(409, """{"error":{"code":"email_taken","message":"E-mail déjà utilisé."}}""")
        val error = apiCall { auth.login(LoginRequest("e", "p", "d")) }.exceptionOrNull() as ApiException
        assertEquals(409, error.status)
        assertEquals("email_taken", error.code)
        assertEquals("E-mail déjà utilisé.", error.message)
    }

    @Test
    fun `une erreur sans corps garde un message générique`() = runTest {
        respond(500)
        val error = apiCall { auth.login(LoginRequest("e", "p", "d")) }.exceptionOrNull() as ApiException
        assertEquals("http_500", error.code)
    }

    @Test
    fun `serveur injoignable donne une erreur réseau`() = runTest {
        server.close()
        val error = apiCall { auth.login(LoginRequest("e", "p", "d")) }.exceptionOrNull() as ApiException
        assertEquals(NETWORK_ERROR, error.code)
    }

    @Test
    fun `le token est ajouté puis rafraîchi sur 401`() = runTest {
        tokens.save(Tokens("old", "refresh1"), persist = false)
        respond(401)
        respond(200, """{"access_token":"new","refresh_token":"refresh2","token_type":"Bearer","expires_in":900}""")
        respond(200, "{}")

        assertTrue(apiCall { me.updateSettings(SettingsInput(notifyTasks = true)) }.isSuccess)

        assertEquals("Bearer old", server.takeRequest().headers["Authorization"])
        val refresh = server.takeRequest()
        assertEquals("/api/v1/auth/refresh", refresh.url.encodedPath)
        assertTrue(refresh.body!!.utf8().contains("\"refresh_token\":\"refresh1\""))
        assertEquals("Bearer new", server.takeRequest().headers["Authorization"])
        assertEquals(Tokens("new", "refresh2"), tokens.current)
    }

    @Test
    fun `seules les modifications réussies signalent un changement`() = runTest {
        var changes = 0
        val baseUrl = server.url("/api/v1/").toString()
        val retrofit = createRetrofit(baseUrl, createHttpClient(baseUrl, tokens) { changes++ })
        val api = retrofit.create<MeApi>()
        respond(200, "{}")
        apiCall { api.getMe() }
        respond(500)
        apiCall { api.updateSettings(SettingsInput()) }
        respond(200, "{}")
        apiCall { retrofit.create<AuthApi>().login(LoginRequest("e", "p", "d")) }
        assertEquals(0, changes)
        respond(200, "{}")
        apiCall { api.updateSettings(SettingsInput()) }
        assertEquals(1, changes)
    }

    @Test
    fun `un refresh refusé déconnecte`() = runTest {
        tokens.save(Tokens("old", "bad"), persist = false)
        respond(401)
        respond(400, """{"error":{"code":"invalid_token","message":"Session expirée."}}""")

        val error = apiCall { me.updateSettings(SettingsInput()) }.exceptionOrNull() as ApiException

        assertEquals(401, error.status)
        assertNull(tokens.current)
    }
}
