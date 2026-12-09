package fr.coloc.app.ui.chat

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.R
import fr.coloc.app.data.local.demoMessages
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LoadingIndicator
import fr.coloc.app.ui.components.LocalOfflineReadOnly
import fr.coloc.app.ui.theme.colors
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
internal fun ChatScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel = viewModel(factory = ChatViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val readOnly = LocalOfflineReadOnly.current
    LifecycleStartEffect(viewModel, readOnly) {
        viewModel.onStart(readOnly)
        onStopOrDispose { viewModel.onStop() }
    }
    ChatContent(
        state,
        onBack,
        viewModel::onDraftChange,
        viewModel::onSend,
        onRetry = { viewModel.onStart(readOnly) },
        readOnly = readOnly,
        modifier = modifier,
    )
}

@Composable
private fun ChatContent(
    state: ChatUiState,
    onBack: () -> Unit,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onRetry: () -> Unit,
    readOnly: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val focus = LocalFocusManager.current
    val gutter = Modifier.padding(horizontal = 16.dp)
    Column(
        modifier.fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            .pointerInput(Unit) { detectTapGestures { focus.clearFocus() } },
    ) {
        ChatHeader(state.title, state.subtitle, onBack, Modifier.padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 12.dp))
        HorizontalDivider(color = colors.border)
        if (state.error != null) {
            Row(gutter.padding(top = 8.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Label(state.error, 14, 600, colors.warning, Modifier.weight(1f))
                Label(
                    stringResource(R.string.retry), 14, 700, colors.accentText,
                    Modifier.clickable(role = Role.Button, onClick = onRetry).padding(8.dp),
                )
            }
        }
        val body = Modifier.weight(1f).fillMaxWidth().then(gutter)
        when {
            state.loading && state.items.isEmpty() -> LoadingIndicator(stringResource(R.string.chat_loading), body)
            state.items.isEmpty() && state.typing == null -> Box(body, contentAlignment = Alignment.Center) {
                Label(stringResource(R.string.chat_empty), 16, 600, colors.muted)
            }
            else -> ChatMessageList(state.items, state.typing, state.typingInitials, body)
        }
        if (!readOnly) {
            MessageInputBar(state.draft, onDraftChange, onSend, gutter.padding(top = 4.dp, bottom = 12.dp), sending = state.sending)
        }
    }
}

@PagePreviews
@Composable
private fun ChatPreview() = PreviewPage {
    val state = chatUiState("Coloc Voltaire", 4, "me", demoMessages, listOf("Racim"), LocalDate.of(2026, 11, 17), ZoneOffset.UTC)
    ChatContent(state, {}, {}, {}, {})
}

@PagePreviews
@Composable
private fun ChatEmptyPreview() = PreviewPage {
    ChatContent(ChatUiState(title = "Coloc Voltaire", subtitle = "4 membres"), {}, {}, {}, {})
}

@PagePreviews
@Composable
private fun ChatErrorPreview() = PreviewPage {
    ChatContent(ChatUiState(error = "Connexion impossible. Vérifiez votre réseau."), {}, {}, {}, {})
}
