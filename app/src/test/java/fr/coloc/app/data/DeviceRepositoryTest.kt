package fr.coloc.app.data

import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.Tokens
import fr.coloc.app.data.remote.api.DevicesApi
import fr.coloc.app.data.remote.dto.DeviceInput
import fr.coloc.app.data.repository.DeviceRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DeviceRepositoryTest {
    private val sent = mutableListOf<DeviceInput>()
    private val api = object : DevicesApi {
        override suspend fun register(body: DeviceInput) {
            sent += body
        }
    }
    private val tokens = TokenStore()
    private val repository = DeviceRepository(api, tokens, "0.1.0")

    @Test
    fun `l'appareil est enregistré pour l'utilisateur connecté`() = runTest {
        tokens.save(Tokens("access", "refresh"), persist = false)

        repository.register("push-1")

        assertEquals(listOf(DeviceInput("push-1", "android", "0.1.0")), sent)
    }

    @Test
    fun `rien n'est envoyé sans session ni identifiant`() = runTest {
        repository.register("push-1")
        tokens.save(Tokens("access", "refresh"), persist = false)
        repository.register("")

        assertTrue(sent.isEmpty())
    }
}
