package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.AvatarUrlDto
import fr.coloc.app.data.remote.dto.MeDto
import fr.coloc.app.data.remote.dto.SettingsInput
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PUT
import retrofit2.http.Part

internal interface MeApi {
    @GET("me")
    suspend fun getMe(): MeDto

    @PUT("me/settings")
    suspend fun updateSettings(@Body body: SettingsInput)

    @Multipart
    @PUT("me/avatar")
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): AvatarUrlDto
}
