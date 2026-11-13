package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.SettingsInput
import fr.coloc.app.data.remote.dto.MeDto
import retrofit2.http.Body
import retrofit2.http.PUT
import retrofit2.http.GET

internal interface MeApi {
    @GET("me")
    suspend fun getMe(): MeDto

    @PUT("me/settings")
    suspend fun updateSettings(@Body body: SettingsInput)
}
