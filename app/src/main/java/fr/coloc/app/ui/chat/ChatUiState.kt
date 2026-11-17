package fr.coloc.app.ui.chat

import fr.coloc.app.data.model.Message
import fr.coloc.app.data.model.MessageType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/** Élément affiché dans le fil, du plus ancien au plus récent. */
internal sealed interface ChatItem {
    val key: String

    data class Day(val label: String) : ChatItem {
        override val key get() = "day-$label"
    }

    data class System(val id: String, val text: String) : ChatItem {
        override val key get() = id
    }

    /** Messages consécutifs d'une même personne le même jour. */
    data class Group(
        val mine: Boolean,
        val senderName: String?,
        val initials: String,
        val time: String,
        val read: Boolean,
        val messages: List<Message>,
    ) : ChatItem {
        override val key get() = "group-${messages.first().id}"
    }
}

internal data class ChatUiState(
    val title: String = "Messagerie",
    val subtitle: String = "",
    /** « Racim écrit… », `null` si personne n'écrit. */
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
    title = title.ifBlank { "Messagerie" },
    subtitle = if (memberCount > 0) "$memberCount membre${if (memberCount > 1) "s" else ""}" else "",
    typing = typingLabel(typingNames),
    typingInitials = typingNames.firstOrNull()?.let(::initials),
    items = chatItems(messages, userId, today, zone),
)

internal fun typingLabel(names: List<String>): String? = when (names.size) {
    0 -> null
    1 -> "${names[0]} écrit…"
    2 -> "${names[0]} et ${names[1]} écrivent…"
    else -> "Plusieurs colocs écrivent…"
}

internal fun initials(name: String) = name.trim().take(2).uppercase(Locale.FRENCH)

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
    today -> "Aujourd'hui"
    today.minusDays(1) -> "Hier"
    else -> date.format(DAY)
}

private fun Message.instant(): Instant? = try {
    Instant.parse(createdAt)
} catch (_: DateTimeParseException) {
    null
}

private val TIME = DateTimeFormatter.ofPattern("HH:mm")
private val DAY = DateTimeFormatter.ofPattern("EEE d MMM", Locale.FRENCH)
