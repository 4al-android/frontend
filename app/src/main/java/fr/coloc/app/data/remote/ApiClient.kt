package fr.coloc.app.data.remote

import fr.coloc.app.BuildConfig
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.json.JSONException

internal class ApiException(val status: Int) : IOException(
    when (status) {
        401 -> "Votre session a expiré. Reconnectez-vous."
        403 -> "Vous n’avez pas accès à cette colocation."
        404 -> "Cet élément n’existe plus. Actualisez la liste."
        409 -> "La liste a changé. Actualisez-la avant de réessayer."
        429 -> "Trop de demandes. Réessayez dans un instant."
        in 500..599 -> "Le serveur est indisponible. Réessayez plus tard."
        else -> "La demande a été refusée. Vérifiez les informations saisies."
    },
)

internal class ApiClient(private val baseUrl: String = BuildConfig.API_BASE_URL) {
    private val mutex = Mutex()
    private var accessToken: String? = null
    private var refreshToken: String? = null

    suspend fun login(email: String, password: String) = withContext(Dispatchers.IO) {
        mutex.withLock {
            accessToken = null
            refreshToken = null
            val session = exchange("POST", "auth/login", JSONObject()
                .put("email", email).put("password", password).put("device_name", "Android"))
            setTokens(session)
        }
    }

    suspend fun request(method: String, path: String, body: JSONObject? = null): JSONObject =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val token = accessToken ?: throw ApiException(401)
                try {
                    exchange(method, path, body, token)
                } catch (error: ApiException) {
                    if (error.status != 401) throw error
                    val refresh = refreshToken ?: throw error
                    try {
                        setTokens(exchange("POST", "auth/refresh", JSONObject().put("refresh_token", refresh)))
                    } catch (refreshError: ApiException) {
                        if (refreshError.status in 400..403) {
                            accessToken = null
                            refreshToken = null
                            throw ApiException(401)
                        }
                        throw refreshError
                    }
                    exchange(method, path, body, accessToken)
                }
            }
        }

    private fun setTokens(json: JSONObject) {
        val access = json.getString("access_token")
        val refresh = json.getString("refresh_token")
        if (access.isBlank() || refresh.isBlank()) throw JSONException("Tokens absents")
        accessToken = access
        refreshToken = refresh
    }

    private fun exchange(method: String, path: String, body: JSONObject?, token: String? = null): JSONObject {
        val connection = URI("${baseUrl.trimEnd('/')}/api/v1/$path").toURL().openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            token?.let { connection.setRequestProperty("Authorization", "Bearer $it") }
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            if (status !in 200..299) throw ApiException(status)
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                val text = reader.readText()
                if (text.isBlank()) JSONObject() else JSONObject(text)
            }
        } catch (error: IOException) {
            if (error is ApiException) throw error
            throw IOException("Connexion impossible. Vérifiez votre connexion et réessayez.", error)
        } finally {
            connection.disconnect()
        }
    }
}
