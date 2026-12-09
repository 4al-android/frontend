package fr.coloc.app.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.R
import fr.coloc.app.data.local.demoNotifications
import fr.coloc.app.data.model.Notification
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Caption
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LoadingIndicator
import fr.coloc.app.ui.components.LocalOfflineReadOnly
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColumnScope.NotificationsScreen(
    onBack: () -> Unit,
    onOpenDestination: (String) -> Unit = {},
    viewModel: NotificationsViewModel = viewModel(factory = NotificationsViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NotificationsContent(
        state = state,
        onBack = onBack,
        onNotificationSelect = { notif ->
            viewModel.onNotificationClick(notif.id)
            notif.type.destination?.let(onOpenDestination)
        },
        onMarkAllRead = viewModel::onMarkAllRead,
        onRetry = viewModel::refresh,
    )
}

@Composable
private fun ColumnScope.NotificationsContent(
    state: NotificationsUiState,
    onBack: () -> Unit,
    onNotificationSelect: (Notification) -> Unit,
    onMarkAllRead: () -> Unit,
    onRetry: () -> Unit,
) {
    val readOnly = LocalOfflineReadOnly.current

    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RoundIcon(R.drawable.fig_arrow_back, "Retour", onBack)
        Column(Modifier.weight(1f).padding(start = 14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Caption(
                if (state.hasUnread) {
                    "${state.unreadCount} NON LUE${if (state.unreadCount > 1) "S" else ""}"
                } else {
                    "CENTRE D'ACTIVITÉ"
                },
            )
            Label("Notifications", 26, 800, line = 34, tracking = -0.5)
        }
        if (state.hasUnread && !readOnly) {
            Label(
                "Tout lire",
                13,
                700,
                colors.accentText,
                Modifier.clip(RoundedCornerShape(50))
                    .background(colors.greenBg)
                    .clickable(role = Role.Button, onClick = onMarkAllRead)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }

    if (state.error != null) {
        Panel(Modifier.fillMaxWidth(), radius = 18.dp) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Label(state.error, 13, 600, colors.warning, modifier = Modifier.weight(1f))
                TextButton(onClick = onRetry) {
                    Label("Réessayer", 13, 700, colors.accentText)
                }
            }
        }
    }

    if (state.loading && state.notifications.isEmpty()) {
        Box(Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) {
            LoadingIndicator("Chargement des notifications…")
        }
        return
    }

    if (state.newNotifications.isNotEmpty()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Label("Nouvelles", 19, 800, tracking = -0.3)
            Label(
                "${state.unreadCount}",
                12,
                800,
                colors.accentText,
                Modifier.clip(CircleShape).background(colors.greenBg).padding(horizontal = 9.dp, vertical = 3.dp),
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.newNotifications.forEach { notif ->
                val canAct = !readOnly || notif.type.destination != null
                NotificationItem(notif, if (canAct) { { onNotificationSelect(notif) } } else null)
            }
        }
    }

    if (state.readNotifications.isNotEmpty()) {
        Label("Plus anciennes", 19, 800, tracking = -0.3)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.readNotifications.forEach { notif ->
                val hasTarget = notif.type.destination != null
                NotificationItem(notif, if (hasTarget) { { onNotificationSelect(notif) } } else null)
            }
        }
    }

    if (state.notifications.isEmpty() && !state.loading) {
        Panel(Modifier.fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth().padding(vertical = 36.dp, horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    Modifier.size(56.dp).background(colors.greenBg, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Glyph(R.drawable.fig_bell, 26.dp, colors.accentText)
                }
                Label("Aucune notification", 17, 800)
                Label("Tu es complètement à jour dans ta coloc.", 13, 500, colors.muted)
            }
        }
    }
}

@PagePreviews
@Composable
private fun NotificationsPreview() = PreviewPage {
    NotificationsContent(
        NotificationsUiState(demoNotifications, demoNotifications.count { !it.read }),
        {}, {}, {}, {},
    )
}
