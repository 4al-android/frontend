package fr.coloc.app.data.remote

import fr.coloc.app.data.remote.dto.ErrorResponse
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

internal class ApiException(
    val status: Int,
    val code: String,
    override val message: String
) : Exception(message)

internal suspend fun <T> apiCall(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: HttpException) {
    Result.failure(e.toApiException())
} catch (_: IOException) {
    Result.failure(ApiException(0, NETWORK_ERROR, "Connexion impossible. Vérifiez votre réseau."))
} catch (_: SerializationException) {
    Result.failure(ApiException(0, INVALID_RESPONSE, "Réponse inattendue du serveur."))
}

private fun HttpException.toApiException(): ApiException {
    val error = response()?.errorBody()?.string()?.let { body ->
        runCatching { apiJson.decodeFromString<ErrorResponse>(body).error }.getOrNull()
    }
    return ApiException(code(), error?.code ?: "http_${code()}", error?.message ?: "Erreur serveur (${code()}).")
}

internal const val NETWORK_ERROR = "network_error"
internal const val INVALID_RESPONSE = "invalid_response"
