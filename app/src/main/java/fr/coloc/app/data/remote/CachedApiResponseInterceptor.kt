package fr.coloc.app.data.remote

import android.util.Log
import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.local.ApiResponseCacheRepository
import fr.coloc.app.data.local.CachedApiResponse
import fr.coloc.app.data.local.TokenStore
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

internal class CachedApiResponseInterceptor(
    baseUrl: String,
    private val tokens: TokenStore,
    private val cache: ApiResponseCacheRepository,
    private val availability: NetworkAvailability,
) : Interceptor {
    private val baseUrl = baseUrl.toHttpUrl()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (!request.isApiRequest()) return chain.proceed(request)

        if (request.method != "GET") {
            if (tokens.isOfflineOnly || !availability.isOnline.value) {
                throw IOException(AppText.get(R.string.offline_no_edit))
            }
            return try {
                chain.proceed(request).also { response ->
                    if (response.isSuccessful) availability.markApiOnline()
                    else if (response.code in 500..599) availability.markApiOffline()
                }
            } catch (error: IOException) {
                availability.markApiOffline()
                throw error
            }
        }

        val sessionId = tokens.session.value
        val canStore = sessionId != null && !request.header(AUTHORIZATION).isNullOrBlank()
        val url = request.url.toString()

        if (tokens.isOfflineOnly) {
            return cachedResponseOrThrow(sessionId, url, request)
        }

        if (!availability.hasNetwork.value) {
            availability.markApiOffline()
            return cachedResponseOrThrow(sessionId, url, request)
        }

        if (tokens.current == null && tokens.hasOfflineSession) {
            return cachedResponseOrThrow(sessionId, url, request)
        }

        val response = try {
            chain.proceed(request)
        } catch (error: IOException) {
            availability.markApiOffline()
            val cached = sessionId?.let { readCached(it, url) }
            return cached?.toResponse(request) ?: throw error
        }

        if (response.code in 500..599) {
            availability.markApiOffline()
            val cached = sessionId?.let { readCached(it, url) }
            if (cached != null) {
                response.close()
                return cached.toResponse(request)
            }
            return response
        }

        if (response.isSuccessful) {
            availability.markApiOnline()
            if (canStore) return response.cacheForOffline(sessionId, url)
        }
        return response
    }

    private fun okhttp3.Request.isApiRequest(): Boolean =
        url.scheme == baseUrl.scheme && url.host == baseUrl.host && url.port == baseUrl.port &&
            url.encodedPath.startsWith(baseUrl.encodedPath)

    private fun cachedResponseOrThrow(sessionId: String?, url: String, request: okhttp3.Request): Response =
        sessionId?.let { readCached(it, url) }?.toResponse(request)
            ?: throw IOException(AppText.get(R.string.offline_no_data))

    private fun readCached(sessionId: String, url: String): CachedApiResponse? = try {
        runBlocking { cache.find(sessionId, url) }
    } catch (error: CancellationException) {
        throw error
    } catch (error: RuntimeException) {
        Log.w(TAG, "Lecture du cache hors connexion impossible.", error)
        null
    }

    private fun Response.cacheForOffline(sessionId: String, url: String): Response {
        val responseBody = body
        if (responseBody.contentLength() > MAX_CACHED_BODY_BYTES) return this
        val contentType = responseBody.contentType()
        val bytes = responseBody.bytes()
        if (bytes.size <= MAX_CACHED_BODY_BYTES) {
            try {
                runBlocking { cache.save(sessionId, url, contentType?.toString(), bytes) }
            } catch (error: CancellationException) {
                throw error
            } catch (error: RuntimeException) {
                Log.w(TAG, "Écriture du cache hors connexion impossible.", error)
            }
        }
        return newBuilder().body(bytes.toResponseBody(contentType)).build()
    }

    private fun CachedApiResponse.toResponse(request: okhttp3.Request): Response {
        val type = contentType?.toMediaTypeOrNull() ?: "application/json".toMediaType()
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("Offline cache")
            .header("Content-Type", type.toString())
            .body(body.toResponseBody(type))
            .build()
    }

    private companion object {
        const val TAG = "ColocApiCache"
        const val MAX_CACHED_BODY_BYTES = 2 * 1024 * 1024
    }
}
