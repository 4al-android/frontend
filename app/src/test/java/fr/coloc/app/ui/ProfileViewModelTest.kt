package fr.coloc.app.ui

import fr.coloc.app.data.local.Tokens
import fr.coloc.app.domain.usecase.LogoutUseCase
import fr.coloc.app.testing.FakeBackend
import fr.coloc.app.testing.MainDispatcherRule
import fr.coloc.app.testing.httpError
import fr.coloc.app.ui.profile.ProfileViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val backend = FakeBackend().apply { tokens.save(Tokens("access", "refresh"), persist = true) }
    private val vm = ProfileViewModel(LogoutUseCase(backend.authRepository))

    @Test
    fun `déconnexion révoque le refresh token et vide la session`() {
        vm.onLogout()
        assertEquals("refresh", backend.auth.logouts.single().refreshToken)
        assertEquals("push-1", backend.auth.logouts.single().onesignalId)
        assertFalse(backend.tokens.isLoggedIn)
        assertTrue(vm.uiState.value.loggedOut)
        assertFalse(vm.uiState.value.loggingOut)
    }

    @Test
    fun `déconnexion locale même si le serveur échoue`() {
        backend.auth.logoutFailure = httpError(401)
        vm.onLogout()
        assertFalse(backend.tokens.isLoggedIn)
        assertTrue(vm.uiState.value.loggedOut)
    }
}
