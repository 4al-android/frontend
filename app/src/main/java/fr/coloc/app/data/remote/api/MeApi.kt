package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.MeDto
import fr.coloc.app.data.remote.dto.SettingsInput
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

internal interface MeApi {
    @GET("me")
    suspend fun getMe(): MeDto

    @PUT("me/settings")
    suspend fun updateSettings(@Body body: SettingsInput)
}