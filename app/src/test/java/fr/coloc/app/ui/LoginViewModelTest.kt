package fr.coloc.app.ui

import fr.coloc.app.domain.usecase.LoginUseCase
import fr.coloc.app.testing.FakeBackend
import fr.coloc.app.testing.MainDispatcherRule
import fr.coloc.app.testing.httpError
import fr.coloc.app.ui.auth.login.LoginViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val backend = FakeBackend()
    private val vm = LoginViewModel(LoginUseCase(backend.authRepository)).apply {
        onEmail(" remy@coloc.fr ")
        onPassword("secret")
    }

    @Test
    fun `connexion réussie enregistre la session`() {
        vm.onLogin()
        assertTrue(vm.uiState.value.loggedIn)
        assertFalse(vm.uiState.value.loading)
        assertEquals("remy@coloc.fr", backend.auth.logins.single().email)
        assertEquals("Pixel", backend.auth.logins.single().deviceName)
        assertEquals("push-1", backend.auth.logins.single().onesignalId)
        assertTrue(backend.tokens.isLoggedIn)
    }

    @Test
    fun `échec affiche le message du serveur`() {
        backend.auth.failure = httpError(400, "invalid_credentials", "Identifiants invalides.")
        vm.onLogin()
        assertFalse(vm.uiState.value.loggedIn)
        assertEquals("Identifiants invalides.", vm.uiState.value.error)
        assertFalse(backend.tokens.isLoggedIn)
    }

    @Test
    fun `saisie invalide ne contacte pas le serveur`() {
        vm.onEmail("remy")
        vm.onLogin()
        assertTrue(backend.auth.logins.isEmpty())
    }
}
