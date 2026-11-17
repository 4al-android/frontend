package fr.coloc.app.data.model

import fr.coloc.app.data.remote.dto.MessageDto

enum class MessageType { TEXT, IMAGE, AUDIO, SYSTEM, SHARED_ENTITY }

data class Message(
    val id: String,
    val type: MessageType,
    /** `null` pour un message système. */
    val senderId: String?,
    val senderName: String?,
    val content: String?,
    val createdAt: String,
    val attachmentUrl: String? = null,
    /** Résumé d'une entité partagée (« 5 articles · ~13,64 € »). */
    val sharedSummary: String? = null,
    val replyExcerpt: String? = null,
    val edited: Boolean = false,
    val deleted: Boolean = false,
    val readBy: List<String> = emptyList(),
)

internal fun messageFromDto(dto: MessageDto) = Message(
    id = dto.id,
    type = MessageType.entries.firstOrNull { it.name.equals(dto.type, ignoreCase = true) } ?: MessageType.TEXT,
    senderId = dto.sender?.id,
    senderName = dto.sender?.firstName,
    content = dto.content,
    createdAt = dto.createdAt,
    attachmentUrl = dto.attachmentUrl,
    sharedSummary = dto.sharedEntity?.summary,
    replyExcerpt = dto.replyTo?.excerpt,
    edited = dto.editedAt != null,
    deleted = dto.deleted,
    readBy = dto.readBy,
)
