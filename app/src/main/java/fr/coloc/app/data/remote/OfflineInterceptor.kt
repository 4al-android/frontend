package fr.coloc.app.data.remote

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.local.TokenStore
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.io.IOException

internal class OfflineInterceptor(
    baseUrl: String,
    private val tokens: TokenStore,
    private val availability: NetworkAvailability,
) : Interceptor {
    private val baseUrl = baseUrl.toHttpUrl()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!request.isApiRequest()) return chain.proceed(request)

        if (request.method != "GET") {
            if (tokens.isOfflineOnly || !availability.isOnline.value) throw IOException(AppText.get(R.string.offline_no_edit))
        } else {
            if (!availability.hasNetwork.value) availability.markApiOffline()
            if (tokens.isOfflineOnly || !availability.hasNetwork.value || (tokens.current == null && tokens.hasOfflineSession)) {
                throw IOException(AppText.get(R.string.offline_no_data))
            }
        }

        val response = try {
            chain.proceed(request)
        } catch (error: IOException) {
            availability.markApiOffline()
            throw error
        }
        when {
            response.isSuccessful -> availability.markApiOnline()
            response.code in 500..599 -> availability.markApiOffline()
        }
        return response
    }

    private fun Request.isApiRequest(): Boolean =
        url.scheme == baseUrl.scheme && url.host == baseUrl.host && url.port == baseUrl.port &&
            url.encodedPath.startsWith(baseUrl.encodedPath)
}
