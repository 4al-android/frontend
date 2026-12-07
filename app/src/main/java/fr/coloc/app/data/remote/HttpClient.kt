package fr.coloc.app.data.remote

import fr.coloc.app.BuildConfig
import fr.coloc.app.data.local.ApiResponseCacheRepository
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.remote.api.AuthApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import java.util.concurrent.TimeUnit

internal const val API_BASE_URL = BuildConfig.API_BASE_URL + "api/v1/"

internal val apiJson = Json {
    ignoreUnknownKeys = true
    explicitNulls = false
    namingStrategy = JsonNamingStrategy.SnakeCase
}

internal fun createRetrofit(baseUrl: String, tokens: TokenStore): Retrofit =
    createRetrofit(baseUrl, createHttpClient(baseUrl, tokens))

/** Client authentifié (token + refresh sur 401), partagé par Retrofit et le WebSocket. */
internal fun createHttpClient(
    baseUrl: String,
    tokens: TokenStore,
    responseCache: ApiResponseCacheRepository? = null,
    availability: NetworkAvailability? = null,
): OkHttpClient {
    val base = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    val refresher = createRetrofit(baseUrl, base).create<AuthApi>()
    val builder = base.newBuilder().addInterceptor(AuthInterceptor(tokens))
    if (responseCache != null && availability != null) {
        builder.addInterceptor(CachedApiResponseInterceptor(baseUrl, tokens, responseCache, availability))
    }
    return builder.authenticator(TokenAuthenticator(tokens, refresher)).build()
}

internal fun createRetrofit(baseUrl: String, client: OkHttpClient): Retrofit = Retrofit.Builder()
    .baseUrl(baseUrl)
    .client(client)
    .addConverterFactory(apiJson.asConverterFactory("application/json".toMediaType()))
    .build()
