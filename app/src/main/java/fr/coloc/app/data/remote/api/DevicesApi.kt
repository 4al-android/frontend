package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.DeviceInput
import retrofit2.http.Body
import retrofit2.http.PUT

internal interface DevicesApi {
    /** Upsert sur `onesignal_id` : rattache l'appareil à l'utilisateur connecté. */
    @PUT("me/devices")
    suspend fun register(@Body body: DeviceInput)
}
