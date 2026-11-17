package fr.coloc.app.data.remote.dto

import fr.coloc.app.data.local.Tokens
import kotlinx.serialization.Serializable

@Serializable
internal data class LoginRequest(
    val email: String,
    val password: String,
    val deviceName: String,
    /** Abonnement push OneSignal de l'appareil : le serveur l'enregistre. */
    val onesignalId: String? = null,
)

@Serializable
internal data class RegisterRequest(
    val email: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val deviceName: String,
    val onesignalId: String? = null,
)

@Serializable
internal data class RefreshRequest(val refreshToken: String)

@Serializable
internal data class LogoutRequest(val refreshToken: String, val onesignalId: String? = null)

@Serializable
internal data class TokenPair(val accessToken: String, val refreshToken: String)

@Serializable
internal data class AuthSession(val accessToken: String, val refreshToken: String, val user: UserDto)

@Serializable
internal data class UserDto(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val avatarUrl: String? = null,
)

internal fun TokenPair.toTokens() = Tokens(accessToken, refreshToken)

internal fun AuthSession.toTokens() = Tokens(accessToken, refreshToken)
