package fr.coloc.app.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.coloc.app.data.local.demoMessages
import fr.coloc.app.data.model.MessageType
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.theme.ColocTheme
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * Fil de la conversation. La liste est inversée : elle démarre en bas
 * et y reste quand un nouveau message arrive.
 */
@Composable
internal fun ChatMessageList(
    items: List<ChatItem>,
    typing: String?,
    typingInitials: String?,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier,
        reverseLayout = true,
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        if (typing != null && typingInitials != null) {
            item(key = "typing") { TypingIndicator(typingInitials, typing) }
        }
        items(items.asReversed(), key = { it.key }) { item ->
            when (item) {
                is ChatItem.Day -> DayDivider(item.label)
                is ChatItem.System -> SystemEvent(item.text)
                is ChatItem.Group -> MessageGroup(
                    mine = item.mine,
                    time = item.time,
                    senderName = item.senderName,
                    initials = item.initials,
                    read = item.read,
                ) {
                    item.messages.forEachIndexed { index, message ->
                        MessageBubble(
                            message.content,
                            item.mine,
                            deleted = message.deleted,
                            tail = index == item.messages.lastIndex,
                            shared = if (message.type == MessageType.SHARED_ENTITY && !message.deleted) {
                                { SharedEntityCard("Liste de courses", message.sharedSummary) }
                            } else null,
                        )
                    }
                }
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun ChatMessageListPreview() = ColocTheme {
    val state = chatUiState("Coloc Voltaire", 4, "me", demoMessages, listOf("Racim"), LocalDate.of(2026, 11, 17), ZoneOffset.UTC)
    ChatMessageList(state.items, state.typing, state.typingInitials, Modifier.padding(horizontal = 16.dp))
}
