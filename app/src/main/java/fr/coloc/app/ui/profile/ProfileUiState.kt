package fr.coloc.app.ui.profile

import fr.coloc.app.data.model.AppLanguage
import fr.coloc.app.data.model.ThemeMode
import fr.coloc.app.data.model.UserProfile

internal data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.FR,
    val uploadingAvatar: Boolean = false,
    val error: String? = null,
    val loggingOut: Boolean = false,
    val loggedOut: Boolean = false,
) {
    val fullName: String get() = listOf(profile.firstName, profile.lastName).filter { it.isNotBlank() }.joinToString(" ")
}
