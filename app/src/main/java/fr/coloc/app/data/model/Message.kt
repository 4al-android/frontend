package fr.coloc.app.data.model

import fr.coloc.app.data.remote.dto.MessageDto
import fr.coloc.app.data.repository.mediaUrl

enum class MessageType { TEXT, IMAGE, AUDIO, SYSTEM, SHARED_ENTITY }

data class Message(
    val id: String,
    val type: MessageType,
    val senderId: String?,
    val senderName: String?,
    val content: String?,
    val createdAt: String,
    val attachmentUrl: String? = null,
    val sharedSummary: String? = null,
    val replyExcerpt: String? = null,
    val edited: Boolean = false,
    val deleted: Boolean = false,
    val readBy: List<String> = emptyList(),
    val senderPhoto: String? = null,
)

internal fun messageFromDto(dto: MessageDto) = Message(
    id = dto.id,
    type = MessageType.entries.firstOrNull { it.name.equals(dto.type, ignoreCase = true) } ?: MessageType.TEXT,
    senderId = dto.sender?.id,
    senderName = dto.sender?.firstName,
    senderPhoto = dto.sender?.avatarUrl?.let(::mediaUrl),
    content = dto.content,
    createdAt = dto.createdAt,
    attachmentUrl = dto.attachmentUrl,
    sharedSummary = dto.sharedEntity?.summary,
    replyExcerpt = dto.replyTo?.excerpt,
    edited = dto.editedAt != null,
    deleted = dto.deleted,
    readBy = dto.readBy,
)
