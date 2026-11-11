package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.AuthSession
import fr.coloc.app.data.remote.dto.LoginRequest
import fr.coloc.app.data.remote.dto.LogoutRequest
import fr.coloc.app.data.remote.dto.RefreshRequest
import fr.coloc.app.data.remote.dto.RegisterRequest
import fr.coloc.app.data.remote.dto.TokenPair
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

internal interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): AuthSession

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): AuthSession

    @POST("auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<TokenPair>

    @POST("auth/logout")
    suspend fun logout(@Body body: LogoutRequest)
}
