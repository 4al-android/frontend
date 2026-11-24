package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.NotificationPageDto
import fr.coloc.app.data.remote.dto.UnreadCountDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

internal interface NotificationsApi {
    @GET("me/notifications")
    suspend fun list(
        @Query("unread_only") unreadOnly: Boolean? = null,
        @Query("limit") limit: Int? = null,
        @Query("cursor") cursor: String? = null,
    ): NotificationPageDto

    @GET("me/notifications/unread-count")
    suspend fun unreadCount(): UnreadCountDto

    @POST("me/notifications/{id}/read")
    suspend fun markRead(@Path("id") id: String): Response<Unit>

    @POST("me/notifications/read-all")
    suspend fun markAllRead(@Query("type") type: String? = null): Response<Unit>
}
