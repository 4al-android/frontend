package fr.coloc.app.data.repository

import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.remote.api.AuthApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.LoginRequest
import fr.coloc.app.data.remote.dto.toTokens

internal class AuthRepository(
    private val api: AuthApi,
    private val tokens: TokenStore,
    private val deviceName: String,
) {
    val isLoggedIn: Boolean get() = tokens.isLoggedIn

    suspend fun login(email: String, password: String, remember: Boolean): Result<Unit> =
        apiCall { api.login(LoginRequest(email, password, deviceName)) }
            .map { tokens.save(it.toTokens(), persist = remember) }
}
