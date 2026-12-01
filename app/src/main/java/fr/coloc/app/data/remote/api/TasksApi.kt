package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.CompletedTaskDto
import fr.coloc.app.data.remote.dto.TaskCreateInputDto
import fr.coloc.app.data.remote.dto.TaskHistoryPageDto
import fr.coloc.app.data.remote.dto.TaskViewDto
import fr.coloc.app.data.remote.dto.TasksResponseDto
import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

internal interface TasksApi {
    @GET("colocations/{cid}/tasks")
    suspend fun list(
        @Path("cid") colocationId: String,
        @Query("week") week: String? = null,
        @Query("scope") scope: String? = null,
        @Query("status") status: String? = null,
    ): TasksResponseDto

    @GET("colocations/{cid}/tasks/history")
    suspend fun history(
        @Path("cid") colocationId: String,
        @Query("limit") limit: Int = 30,
        @Query("cursor") cursor: String? = null,
    ): TaskHistoryPageDto

    @POST("colocations/{cid}/tasks")
    suspend fun create(
        @Path("cid") colocationId: String,
        @Body body: TaskCreateInputDto,
    ): TaskViewDto

    @POST("colocations/{cid}/tasks/{id}/complete")
    suspend fun complete(
        @Path("cid") colocationId: String,
        @Path("id") id: String,
        @Body body: JsonObject = JsonObject(emptyMap()),
    ): CompletedTaskDto

    @POST("colocations/{cid}/tasks/{id}/undo")
    suspend fun undo(
        @Path("cid") colocationId: String,
        @Path("id") id: String,
    ): TaskViewDto

    @DELETE("colocations/{cid}/tasks/{id}")
    suspend fun delete(
        @Path("cid") colocationId: String,
        @Path("id") id: String,
    ): Response<Unit>
}
