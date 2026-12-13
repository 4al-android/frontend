package fr.coloc.app.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.local.demoMessages
import fr.coloc.app.data.model.MessageType
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.theme.ColocTheme
import java.time.LocalDate
import java.time.ZoneOffset


@Composable
internal fun ChatMessageList(
    items: List<ChatItem>,
    typing: String?,
    typingInitials: String?,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val last = items.lastOrNull()
    val lastId = when (last) {
        is ChatItem.Group -> last.messages.last().id
        else -> last?.key
    }
    LaunchedEffect(lastId, typing != null) {
        val mine = (last as? ChatItem.Group)?.mine == true
        if (mine || listState.firstVisibleItemIndex <= 2) listState.animateScrollToItem(0)
    }
    LazyColumn(
        modifier,
        state = listState,
        reverseLayout = true,
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        if (typing != null && typingInitials != null) {
            item(key = "typing") { TypingIndicator(typingInitials, typing, Modifier.animateItem()) }
        }
        items(items.asReversed(), key = { it.key }) { item ->
            when (item) {
                is ChatItem.Day -> DayDivider(item.label, Modifier.animateItem())
                is ChatItem.System -> SystemEvent(item.text, Modifier.animateItem())
                is ChatItem.Group -> MessageGroup(
                    mine = item.mine,
                    time = item.time,
                    senderName = item.senderName,
                    initials = item.initials,
                    photo = item.photo,
                    read = item.read,
                    modifier = Modifier.animateItem(),
                ) {
                    item.messages.forEachIndexed { index, message ->
                        MessageBubble(
                            message.content,
                            item.mine,
                            deleted = message.deleted,
                            tail = index == item.messages.lastIndex,
                            shared = if (message.type == MessageType.SHARED_ENTITY && !message.deleted) {
                                { SharedEntityCard(stringResource(R.string.chat_shopping_list), message.sharedSummary) }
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
