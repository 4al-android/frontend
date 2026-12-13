package fr.coloc.app.ui

import fr.coloc.app.data.local.Tokens
import fr.coloc.app.data.model.AppLanguage
import fr.coloc.app.data.model.ThemeMode
import fr.coloc.app.data.remote.dto.MeDto
import fr.coloc.app.data.repository.SettingsRepository
import fr.coloc.app.data.remote.dto.UserRefDto
import fr.coloc.app.domain.usecase.LoadMyProfileUseCase
import fr.coloc.app.domain.usecase.LogoutUseCase
import fr.coloc.app.domain.usecase.ObserveLanguageUseCase
import fr.coloc.app.domain.usecase.ObserveThemeUseCase
import fr.coloc.app.domain.usecase.SetLanguageUseCase
import fr.coloc.app.domain.usecase.SetThemeUseCase
import fr.coloc.app.domain.usecase.UploadAvatarUseCase
import fr.coloc.app.testing.FakeBackend
import fr.coloc.app.testing.MainDispatcherRule
import fr.coloc.app.testing.httpError
import fr.coloc.app.ui.profile.ProfileViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val backend = FakeBackend().apply {
        tokens.save(Tokens("access", "refresh"), persist = true)
        me.meDto = MeDto(user = UserRefDto("u1", "Rémy", "/media/old.jpg", "Thibaut", "remy@coloc.fr"))
    }
    private val appliedThemes = mutableListOf<ThemeMode>()
    private val appliedLanguages = mutableListOf<AppLanguage>()
    private val settings = SettingsRepository(
        applyTheme = { appliedThemes += it },
        applyLanguage = { appliedLanguages += it },
        currentLanguage = { AppLanguage.FR },
    )
    private val vm by lazy {
        ProfileViewModel(
            LogoutUseCase(backend.authRepository),
            LoadMyProfileUseCase(backend.authRepository),
            UploadAvatarUseCase(backend.authRepository),
            ObserveThemeUseCase(settings),
            SetThemeUseCase(settings),
            ObserveLanguageUseCase(settings),
            SetLanguageUseCase(settings),
        )
    }

    @Test
    fun `charge le profil et rend l’URL de l’avatar absolue`() {
        val state = vm.uiState.value
        assertEquals("Rémy Thibaut", state.fullName)
        assertEquals("remy@coloc.fr", state.profile.email)
        assertTrue(state.profile.avatarUrl!!.startsWith("https://"))
        assertTrue(state.profile.avatarUrl!!.endsWith("media/old.jpg"))
    }

    @Test
    fun `changer la photo envoie le fichier et garde l’URL du serveur`() {
        vm.onAvatarPicked("content://photo/1")
        val part = backend.me.avatars.single()
        assertEquals("image/png", part.body.contentType().toString())
        assertTrue(part.headers.toString().contains("filename=\"avatar.png\""))
        assertEquals("https://cdn.coloc.fr/avatar.jpg", vm.uiState.value.profile.avatarUrl)
        assertFalse(vm.uiState.value.uploadingAvatar)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `un échec d’envoi restaure l’ancienne photo et affiche l’erreur`() {
        val before = vm.uiState.value.profile.avatarUrl
        backend.me.avatarFailure = httpError(400, message = "Image invalide")
        vm.onAvatarPicked("content://photo/1")
        assertEquals(before, vm.uiState.value.profile.avatarUrl)
        assertEquals("Image invalide", vm.uiState.value.error)
    }

    @Test
    fun `une photo illisible n’appelle pas le serveur`() {
        backend.pickedFile = null
        vm.onAvatarPicked("content://photo/1")
        assertTrue(backend.me.avatars.isEmpty())
        assertFalse(vm.uiState.value.error.isNullOrEmpty())
    }

    @Test
    fun `le thème suit le téléphone par défaut puis applique le choix`() {
        assertEquals(ThemeMode.SYSTEM, vm.uiState.value.theme)
        vm.onTheme(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, vm.uiState.value.theme)
        assertEquals(listOf(ThemeMode.DARK), appliedThemes)
        settings.restore()
        assertEquals(ThemeMode.DARK, appliedThemes.last())
    }

    @Test
    fun `changer de langue applique la locale une seule fois`() {
        assertEquals(AppLanguage.FR, vm.uiState.value.language)
        vm.onLanguage(AppLanguage.EN)
        vm.onLanguage(AppLanguage.EN)
        assertEquals(AppLanguage.EN, vm.uiState.value.language)
        assertEquals(listOf(AppLanguage.EN), appliedLanguages)
    }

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
