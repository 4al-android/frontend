package fr.coloc.app.data.repository

import fr.coloc.app.data.remote.ApiClient
import java.io.IOException
import org.json.JSONException

internal class AuthRepository(private val api: ApiClient) {
    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            api.login(email, password)
            Result.success(Unit)
        } catch (error: IOException) {
            Result.failure(error)
        } catch (error: JSONException) {
            Result.failure(IOException("Réponse du serveur invalide.", error))
        }
    }
}
