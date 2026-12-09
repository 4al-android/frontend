package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.UserProfile
import fr.coloc.app.data.repository.AuthRepository

internal class LogoutUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke() = auth.logout()
}

internal class LoadMyProfileUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(): Result<UserProfile> = auth.profile()
}

internal class UploadAvatarUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(uri: String): Result<String> = auth.uploadAvatar(uri)
}
