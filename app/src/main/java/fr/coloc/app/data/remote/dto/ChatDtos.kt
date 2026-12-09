package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

// Schémas OpenAPI : MessagePage, MessageView, MessageInput, TypingInput
// et charges utiles des évènements WebSocket `message.*` / `typing`.

@Serializable
internal data class MessagePageDto(val items: List<MessageDto>, val hasMore: Boolean = false)

@Serializable
internal data class MessageDto(
    val id: String,
    val type: String,
    val createdAt: String,
    val sender: UserRefDto? = null,
    val content: String? = null,
    val attachmentUrl: String? = null,
    val sharedEntity: SharedEntityDto? = null,
    val replyTo: ReplyRefDto? = null,
    val editedAt: String? = null,
    val deleted: Boolean = false,
    val readBy: List<String> = emptyList(),
)

@Serializable
internal data class UserRefDto(
    val id: String,
    val firstName: String,
    val avatarUrl: String? = null,
    val lastName: String = "",
    val email: String = "",
)

@Serializable
internal data class SharedEntityDto(val type: String, val id: String, val summary: String? = null)

@Serializable
internal data class ReplyRefDto(val id: String, val excerpt: String? = null)

@Serializable
internal data class MessageInput(
    val type: String,
    val clientId: String,
    val content: String? = null,
    val replyToId: String? = null,
)

@Serializable
internal data class TypingInput(val typing: Boolean)

@Serializable
internal data class ReadInput(val lastReadMessageId: String)

@Serializable
internal data class UnreadMessagesDto(val unreadCount: Long = 0)

/** `data` de `message.created` / `message.updated`. */
@Serializable
internal data class MessageEventDto(val message: MessageDto)

/** `data` de `message.deleted`. */
@Serializable
internal data class MessageDeletedDto(val id: String)

/** `data` de `typing`. */
@Serializable
internal data class TypingEventDto(val userId: String, val firstName: String, val typing: Boolean)
