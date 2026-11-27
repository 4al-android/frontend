package fr.coloc.app.domain.usecase

import fr.coloc.app.data.repository.AuthRepository

internal class LogoutUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke() = auth.logout()
}
