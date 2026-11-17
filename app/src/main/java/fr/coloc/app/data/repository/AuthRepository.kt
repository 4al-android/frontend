package fr.coloc.app.data.repository

import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.remote.api.AuthApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.LoginRequest
import fr.coloc.app.data.remote.dto.LogoutRequest
import fr.coloc.app.data.remote.dto.RegisterRequest
import fr.coloc.app.data.remote.dto.SettingsInput
import fr.coloc.app.data.remote.dto.toTokens

internal class AuthRepository(
    private val api: AuthApi,
    private val me: MeApi,
    private val tokens: TokenStore,
    private val deviceName: String,
    /** Identifiant de l'abonnement push OneSignal, `null` tant qu'il n'existe pas. */
    private val pushId: () -> String? = { null },
) {
    val isLoggedIn: Boolean get() = tokens.isLoggedIn

    suspend fun login(email: String, password: String, remember: Boolean): Result<Unit> =
        apiCall { api.login(LoginRequest(email, password, deviceName, pushId())) }
            .map { tokens.save(it.toTokens(), persist = remember) }

    suspend fun register(firstName: String, lastName: String, email: String, password: String): Result<Unit> =
        apiCall { api.register(RegisterRequest(email, password, firstName, lastName, deviceName, pushId())) }
            .map { tokens.save(it.toTokens(), persist = true) }

    suspend fun logout() {
        tokens.current?.let { apiCall { api.logout(LogoutRequest(it.refresh, pushId())) } }
        tokens.clear()
    }

    suspend fun updateNotifications(tasks: Boolean, messages: Boolean, fridge: Boolean): Result<Unit> =
        apiCall { me.updateSettings(SettingsInput(tasks, messages, fridge)) }
}
