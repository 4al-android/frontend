package fr.coloc.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.R
import fr.coloc.app.data.local.demoActivity
import fr.coloc.app.data.local.demoContributions
import fr.coloc.app.data.model.Owner
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Heading
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.components.Section
import fr.coloc.app.ui.theme.colors
import java.time.LocalDate

@Composable
internal fun ColumnScope.HomeScreen(
    onColocProfile: () -> Unit,
    onExpenses: () -> Unit,
    onProfile: () -> Unit,
    onNotifications: () -> Unit,
    onChat: () -> Unit,
    onMap: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleStartEffect(viewModel) {
        viewModel.refresh()
        onStopOrDispose {}
    }
    HomeContent(
        state = state,
        onColocProfile = onColocProfile,
        onExpenses = onExpenses,
        onProfile = onProfile,
        onNotifications = onNotifications,
        onChat = onChat,
        onMap = onMap,
        onOpenFullFeed = viewModel::onOpenFullFeed,
        onThanks = viewModel::onThanks,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.HomeContent(
    state: HomeUiState,
    onColocProfile: () -> Unit,
    onExpenses: () -> Unit,
    onProfile: () -> Unit,
    onNotifications: () -> Unit,
    onChat: () -> Unit,
    onMap: () -> Unit,
    onOpenFullFeed: () -> Unit,
    onThanks: (String?) -> Unit,
) {
    var showActivity by rememberSaveable { mutableStateOf(false) }
    val greetingTitle = if (state.userName.isNotBlank()) stringResource(R.string.home_greeting, state.userName) else stringResource(R.string.home_greeting_anonymous)

    Heading(greetingTitle, state.dateLabel) {
        RoundIcon(R.drawable.fig_message, stringResource(R.string.home_messages), onChat, badgeCount = state.unreadMessages)
        RoundIcon(R.drawable.fig_bell, stringResource(R.string.home_notifications), onNotifications, badgeCount = state.unreadNotifications)
        Box(Modifier.clip(CircleShape).clickable(role = Role.Button, onClickLabel = stringResource(R.string.profile_title), onClick = onProfile)) {
            Initials(state.userInitials.ifBlank { "?" }, colors.accent, 46.dp, 17, state.userPhoto)
        }
    }
    WeeklyTasks(state)
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Shortcut(stringResource(R.string.home_map), R.drawable.fig_pin, primary = true, onClick = onMap)
        Shortcut(stringResource(R.string.home_my_coloc), R.drawable.fig_members, onClick = onColocProfile)
        Shortcut(stringResource(R.string.home_expenses), R.drawable.fig_euro, onClick = onExpenses)
    }

    val latestActivity = state.activity?.takeIf { it.title.isNotBlank() }
    if (latestActivity != null) {
        Section(stringResource(R.string.home_feed), stringResource(R.string.see_all)) {
            onOpenFullFeed()
            showActivity = true
        }
        ActivityCard(latestActivity) { onThanks(latestActivity.id.ifBlank { null }) }
    } else {
        Section(stringResource(R.string.home_feed), "")
        Panel(Modifier.fillMaxWidth()) {
            Label(stringResource(R.string.home_feed_empty), 14, 600, colors.muted, Modifier.padding(18.dp))
        }
    }

    if (showActivity && state.feed.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = { showActivity = false },
            title = { Label(stringResource(R.string.home_feed), 21, 800) },
            text = {
                Column(
                    Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    state.feed.filter { it.title.isNotBlank() }.forEach { item ->
                        ActivityCard(item) { onThanks(item.id.ifBlank { null }) }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showActivity = false }) { Label(stringResource(R.string.close), 14, 700) } },
        )
    }
}

@PagePreviews
@Composable
private fun HomePreview() = PreviewPage {
    HomeContent(
        homeUiState(Owner.Remy, demoContributions, demoActivity, LocalDate.of(2026, 11, 1)),
        {}, {}, {}, {}, {}, {}, {}, {},
    )
}
