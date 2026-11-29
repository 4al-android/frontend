package fr.coloc.app.data.remote.api

import fr.coloc.app.data.remote.dto.MessageDto
import fr.coloc.app.data.remote.dto.MessageInput
import fr.coloc.app.data.remote.dto.MessagePageDto
import fr.coloc.app.data.remote.dto.ReadInput
import fr.coloc.app.data.remote.dto.TypingInput
import fr.coloc.app.data.remote.dto.UnreadMessagesDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

internal interface ChatApi {

    @GET("colocations/{cid}/messages")
    suspend fun list(
        @Path("cid") colocationId: String,
        @Query("limit") limit: Int = 50,
        @Query("before") before: String? = null,
        @Query("after") after: String? = null,
    ): MessagePageDto

    @POST("colocations/{cid}/messages")
    suspend fun send(@Path("cid") colocationId: String, @Body body: MessageInput): MessageDto

    @POST("colocations/{cid}/messages/typing")
    suspend fun typing(@Path("cid") colocationId: String, @Body body: TypingInput)

    @POST("colocations/{cid}/messages/read")
    suspend fun markRead(@Path("cid") colocationId: String, @Body body: ReadInput): UnreadMessagesDto
}
