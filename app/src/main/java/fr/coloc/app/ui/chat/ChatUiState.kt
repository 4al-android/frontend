package fr.coloc.app.ui.chat

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.Message
import fr.coloc.app.data.model.MessageType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

internal sealed interface ChatItem {
    val key: String

    data class Day(val label: String) : ChatItem {
        override val key get() = "day-$label"
    }

    data class System(val id: String, val text: String) : ChatItem {
        override val key get() = id
    }

    data class Group(
        val mine: Boolean,
        val senderName: String?,
        val initials: String,
        val time: String,
        val read: Boolean,
        val messages: List<Message>,
        val photo: String? = null,
    ) : ChatItem {
        override val key get() = "group-${messages.first().id}"
    }
}

internal data class ChatUiState(
    val title: String = "",
    val subtitle: String = "",
    val typing: String? = null,
    val typingInitials: String? = null,
    val items: List<ChatItem> = emptyList(),
    val draft: String = "",
    val loading: Boolean = false,
    val sending: Boolean = false,
    val error: String? = null,
)

internal fun chatUiState(
    title: String,
    memberCount: Int,
    userId: String?,
    messages: List<Message>,
    typingNames: List<String>,
    today: LocalDate,
    zone: ZoneId,
) = ChatUiState(
    title = title.ifBlank { AppText.get(R.string.chat_title) },
    subtitle = if (memberCount > 0) AppText.get(if (memberCount > 1) R.string.chat_members_many else R.string.chat_members_one, memberCount) else "",
    typing = typingLabel(typingNames),
    typingInitials = typingNames.firstOrNull()?.let(::initials),
    items = chatItems(messages, userId, today, zone),
)

internal fun typingLabel(names: List<String>): String? = when (names.size) {
    0 -> null
    1 -> AppText.get(R.string.chat_typing_one, names[0])
    2 -> AppText.get(R.string.chat_typing_two, names[0], names[1])
    else -> AppText.get(R.string.chat_typing_many)
}

internal fun initials(name: String) = name.trim().take(2).uppercase(AppText.locale)

internal fun chatItems(messages: List<Message>, userId: String?, today: LocalDate, zone: ZoneId): List<ChatItem> {
    val items = mutableListOf<ChatItem>()
    var day: LocalDate? = null
    var group = mutableListOf<Message>()

    fun flush() {
        val first = group.firstOrNull() ?: return
        val last = group.last()
        val mine = first.senderId != null && first.senderId == userId
        items += ChatItem.Group(
            mine = mine,
            senderName = first.senderName,
            initials = initials(first.senderName.orEmpty()),
            time = last.instant()?.atZone(zone)?.format(TIME).orEmpty(),
            read = mine && last.readBy.any { it != userId },
            messages = group,
            photo = first.senderPhoto,
        )
        group = mutableListOf()
    }

    for (message in messages) {
        val date = message.instant()?.atZone(zone)?.toLocalDate()
        if (date != null && date != day) {
            flush()
            day = date
            items += ChatItem.Day(dayLabel(date, today))
        }
        if (message.type == MessageType.SYSTEM || message.senderId == null) {
            flush()
            items += ChatItem.System(message.id, message.content.orEmpty())
            continue
        }
        if (group.isNotEmpty() && group.first().senderId != message.senderId) flush()
        group += message
    }
    flush()
    return items
}

private fun dayLabel(date: LocalDate, today: LocalDate) = when (date) {
    today -> AppText.get(R.string.today)
    today.minusDays(1) -> AppText.get(R.string.yesterday)
    else -> date.format(DateTimeFormatter.ofPattern("EEE d MMM", AppText.locale))
}

private fun Message.instant(): Instant? = try {
    Instant.parse(createdAt)
} catch (_: DateTimeParseException) {
    null
}

private val TIME = DateTimeFormatter.ofPattern("HH:mm")
