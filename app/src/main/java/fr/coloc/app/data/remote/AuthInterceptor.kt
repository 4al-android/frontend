package fr.coloc.app.data.remote

import fr.coloc.app.data.local.TokenStore
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

internal class AuthInterceptor(private val tokens: TokenStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokens.current?.access ?: return chain.proceed(chain.request())
        return chain.proceed(chain.request().withBearer(token))
    }
}

internal fun Request.withBearer(token: String): Request =
    newBuilder().header(AUTHORIZATION, "$BEARER$token").build()

internal const val AUTHORIZATION = "Authorization"
internal const val BEARER = "Bearer "
