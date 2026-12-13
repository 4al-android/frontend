package fr.coloc.app.testing

import fr.coloc.app.data.remote.api.ChatApi
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.dto.ActiveColocationDto
import fr.coloc.app.data.remote.dto.ColocationDetailDto
import fr.coloc.app.data.remote.dto.JoinInput
import fr.coloc.app.data.remote.dto.MeDto
import fr.coloc.app.data.remote.dto.MemberDto
import fr.coloc.app.data.remote.dto.MessageDto
import fr.coloc.app.data.remote.dto.MessageInput
import fr.coloc.app.data.remote.dto.MessagePageDto
import fr.coloc.app.data.remote.dto.NewColocationInput
import fr.coloc.app.data.remote.dto.ReadInput
import fr.coloc.app.data.remote.dto.RoomInput
import fr.coloc.app.data.remote.dto.SettingsInput
import fr.coloc.app.data.remote.dto.TypingInput
import fr.coloc.app.data.remote.dto.UnreadMessagesDto
import fr.coloc.app.data.remote.dto.UserRefDto

/** `/me` d'un membre (u1, Rémy) de la coloc c1 « Coloc Voltaire ». */
internal class FakeChatMe(var colocation: ActiveColocationDto? = ActiveColocationDto("c1", "Coloc Voltaire")) : MeApi {
    override suspend fun getMe() = MeDto(colocation, UserRefDto("u1", "Rémy"))
    override suspend fun updateSettings(body: SettingsInput) = Unit
    override suspend fun uploadAvatar(file: okhttp3.MultipartBody.Part) = throw UnsupportedOperationException()
}

internal class FakeChatColocations : ColocationApi {
    override suspend fun get(colocationId: String) = ColocationDetailDto(colocationId, "Coloc Voltaire")
    override suspend fun members(colocationId: String) = listOf(MemberDto("u1", "Rémy"), MemberDto("u2", "Léa"))
    override suspend fun create(body: NewColocationInput) = throw UnsupportedOperationException()
    override suspend fun join(code: String, body: JoinInput) = throw UnsupportedOperationException()
    override suspend fun updateRoom(colocationId: String, body: RoomInput) = Unit
}

internal class FakeChatApi : ChatApi {
    var page = emptyList<MessageDto>()
    var sendFailure: Exception? = null
    val sent = mutableListOf<MessageInput>()
    val typing = mutableListOf<Boolean>()
    val reads = mutableListOf<String>()

    override suspend fun list(colocationId: String, limit: Int, before: String?, after: String?) =
        MessagePageDto(page)

    override suspend fun send(colocationId: String, body: MessageInput): MessageDto {
        sent += body
        sendFailure?.let { throw it }
        return MessageDto("sent", "text", "x", UserRefDto("u1", "Rémy"), body.content)
    }

    override suspend fun typing(colocationId: String, body: TypingInput) {
        typing += body.typing
    }

    override suspend fun markRead(colocationId: String, body: ReadInput): UnreadMessagesDto {
        reads += body.lastReadMessageId
        return UnreadMessagesDto(0)
    }
}
