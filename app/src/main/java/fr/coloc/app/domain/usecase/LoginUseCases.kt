package fr.coloc.app.domain.usecase

import fr.coloc.app.data.repository.AuthRepository

internal class IsLoggedInUseCase(private val auth: AuthRepository) {
    operator fun invoke(): Boolean = auth.isLoggedIn
}

internal class LoginUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(email: String, password: String, remember: Boolean): Result<Unit> =
        auth.login(email.trim(), password, remember)
}
