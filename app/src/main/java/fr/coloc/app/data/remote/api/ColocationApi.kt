package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.ColocationDetailDto
import fr.coloc.app.data.remote.dto.CreatedColocation
import fr.coloc.app.data.remote.dto.JoinInput
import fr.coloc.app.data.remote.dto.JoinedColocation
import fr.coloc.app.data.remote.dto.MemberDto
import fr.coloc.app.data.remote.dto.NewColocationInput
import fr.coloc.app.data.remote.dto.RoomInput
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

internal interface ColocationApi {
    @POST("colocations")
    suspend fun create(@Body body: NewColocationInput): CreatedColocation

    @POST("invites/{code}/join")
    suspend fun join(@Path("code") code: String, @Body body: JoinInput): JoinedColocation

    @GET("colocations/{cid}")
    suspend fun get(@Path("cid") colocationId: String): ColocationDetailDto

    @GET("colocations/{cid}/members")
    suspend fun members(@Path("cid") colocationId: String): List<MemberDto>

    @PUT("colocations/{cid}/members/me/room")
    suspend fun updateRoom(@Path("cid") colocationId: String, @Body body: RoomInput)
}
