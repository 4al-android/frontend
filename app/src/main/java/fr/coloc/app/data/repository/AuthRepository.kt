package fr.coloc.app.data.repository

import fr.coloc.app.BuildConfig
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.model.PickedFile
import fr.coloc.app.data.model.UserProfile
import fr.coloc.app.data.remote.api.AuthApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.LoginRequest
import fr.coloc.app.data.remote.dto.LogoutRequest
import fr.coloc.app.data.remote.dto.RegisterRequest
import fr.coloc.app.data.remote.dto.SettingsInput
import fr.coloc.app.data.remote.dto.toTokens
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

internal class AuthRepository(
    private val api: AuthApi,
    private val me: MeApi,
    private val tokens: TokenStore,
    private val deviceName: String,
    /** Identifiant de l'abonnement push OneSignal, `null` tant qu'il n'existe pas. */
    private val pushId: () -> String? = { null },
    private val readFile: suspend (String) -> PickedFile? = { null },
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

    suspend fun profile(): Result<UserProfile> = apiCall { me.getMe() }.map { dto ->
        val user = dto.user
        UserProfile(
            user?.firstName.orEmpty(), user?.lastName.orEmpty(), user?.email.orEmpty(),
            user?.avatarUrl?.let(::mediaUrl),
        )
    }

    suspend fun uploadAvatar(uri: String): Result<String> {
        val file = runCatching { readFile(uri) }.getOrNull()
            ?: return Result.failure(IllegalArgumentException(UNREADABLE_PHOTO))
        val name = "avatar." + file.mimeType.substringAfter('/', "jpg")
        val part = MultipartBody.Part.createFormData("file", name, file.bytes.toRequestBody(file.mimeType.toMediaType()))
        return apiCall { me.uploadAvatar(part) }.map { mediaUrl(it.avatarUrl) }
    }

    private companion object {
        const val UNREADABLE_PHOTO = "Impossible de lire cette photo."
    }
}

internal fun mediaUrl(path: String): String =
    if (path.startsWith("http://") || path.startsWith("https://")) path
    else BuildConfig.API_BASE_URL + path.removePrefix("/")
