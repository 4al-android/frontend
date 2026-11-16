package fr.coloc.app.ui.notifications

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Caption
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LoadingIndicator
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.components.Section
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColumnScope.NotificationsScreen(
    onBack: () -> Unit,
    viewModel: NotificationsViewModel = viewModel(factory = NotificationsViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NotificationsContent(
        state = state,
        onBack = onBack,
        onNotificationClick = viewModel::onNotificationClick,
        onMarkAllRead = viewModel::onMarkAllRead,
        onRetry = viewModel::refresh,
    )
}

@Composable
private fun ColumnScope.NotificationsContent(
    state: NotificationsUiState,
    onBack: () -> Unit,
    onNotificationClick: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onRetry: () -> Unit,
) {
    /* Header */
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.clip(CircleShape).clickable(role = Role.Button, onClickLabel = "Retour", onClick = onBack),
        ) {
            RoundIcon(R.drawable.fig_arrow_back, "Retour")
        }
        Spacer(Modifier.width(14.dp))
        Label("Notifications", 24, 800, modifier = Modifier.weight(1f), line = 33, tracking = -0.48)
        if (state.hasUnread) {
            Label(
                "Tout lire", 13, 700, colors.accentText,
                Modifier.clickable(role = Role.Button, onClick = onMarkAllRead).padding(vertical = 5.dp),
            )
        }
    }

    /* Message d'erreur éventuel */
    if (state.error != null) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Label(state.error, 13, 600, colors.warning, modifier = Modifier.weight(1f))
            TextButton(onClick = onRetry) {
                Label("Réessayer", 13, 700, colors.accentText)
            }
        }
    }

    /* Chargement initial */
    if (state.loading && state.notifications.isEmpty()) {
        Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
            LoadingIndicator("Chargement des notifications…")
        }
        return
    }

    /* Nouvelles */
    if (state.newNotifications.isNotEmpty()) {
        Section("Nouvelles", "${state.unreadCount}")
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            state.newNotifications.forEach { notif ->
                NotificationItem(notif, { onNotificationClick(notif.id) })
            }
        }
    }

    /* Lues */
    if (state.readNotifications.isNotEmpty()) {
        Section("Plus anciennes", "")
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            state.readNotifications.forEach { notif ->
                NotificationItem(notif, { onNotificationClick(notif.id) })
            }
        }
    }

    /* Vide */
    if (state.notifications.isEmpty() && !state.loading) {
        Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Label("🔔", 40)
                Label("Aucune notification", 16, 700)
                Caption("Tu es à jour !")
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
