package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.AppLanguage
import fr.coloc.app.data.model.ThemeMode
import fr.coloc.app.data.model.UserProfile
import fr.coloc.app.data.repository.AuthRepository
import fr.coloc.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.StateFlow

internal class LogoutUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke() = auth.logout()
}

internal class LoadMyProfileUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(): Result<UserProfile> = auth.profile()
}

internal class UploadAvatarUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(uri: String): Result<String> = auth.uploadAvatar(uri)
}

internal class ObserveThemeUseCase(private val settings: SettingsRepository) {
    operator fun invoke(): StateFlow<ThemeMode> = settings.theme
}

internal class SetThemeUseCase(private val settings: SettingsRepository) {
    operator fun invoke(mode: ThemeMode) = settings.setTheme(mode)
}

internal class ObserveLanguageUseCase(private val settings: SettingsRepository) {
    operator fun invoke(): StateFlow<AppLanguage> = settings.language
}

internal class SetLanguageUseCase(private val settings: SettingsRepository) {
    operator fun invoke(language: AppLanguage) = settings.setLanguage(language)
}
