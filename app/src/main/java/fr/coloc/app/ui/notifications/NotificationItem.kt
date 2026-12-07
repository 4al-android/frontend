package fr.coloc.app.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.Notification
import fr.coloc.app.data.model.NotificationType
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.colors
import fr.coloc.app.ui.theme.memberColor

private data class NotifStyle(
    val icon: Int,
    val iconTint: @Composable () -> Color,
    val bg: @Composable () -> Color,
)

@Composable
private fun notifStyle(type: NotificationType): NotifStyle = when (type) {
    NotificationType.ShoppingDone ->
        NotifStyle(R.drawable.fig_basket, { colors.accentText }, { colors.greenBg })
    NotificationType.FridgeExpiring ->
        NotifStyle(R.drawable.fig_warning, { colors.warning }, { colors.warningBg })
    NotificationType.FridgeLowStock ->
        NotifStyle(R.drawable.fig_package, { colors.third }, { colors.greenBg })
    NotificationType.TaskAssigned,
    NotificationType.TaskReminder,
    NotificationType.TaskCompleted,
    NotificationType.TaskSwapRequest ->
        NotifStyle(R.drawable.fig_tasks, { colors.accentText }, { colors.greenBg })
    NotificationType.NewMessage ->
        NotifStyle(R.drawable.fig_message, { colors.accent }, { colors.greenBg })
    NotificationType.ExpenseAdded,
    NotificationType.SettlementReceived ->
        NotifStyle(R.drawable.fig_euro, { colors.accentText }, { colors.greenBg })
    NotificationType.JoinRequest,
    NotificationType.JoinRequestAnswered,
    NotificationType.MemberJoined,
    NotificationType.MemberRemoved ->
        NotifStyle(R.drawable.fig_members, { colors.second }, { colors.greenBg })
    NotificationType.ActivityThanks,
    NotificationType.Welcome ->
        NotifStyle(R.drawable.fig_heart, { colors.accent }, { colors.greenBg })
    NotificationType.InviteExpiring,
    NotificationType.Other ->
        NotifStyle(R.drawable.fig_clock, { colors.muted }, { colors.raised })
}

@Composable
internal fun NotificationItem(
    notification: Notification,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val style = notifStyle(notification.type)
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (!notification.read) colors.card else colors.background, shape)
            .then(if (onClick == null) Modifier else Modifier.clickable(role = Role.Button) { onClick() })
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        if (notification.author != null) {
            Initials(notification.author.initials, memberColor(notification.author), 42.dp, 15)
        } else {
            Box(
                Modifier.size(42.dp).background(style.bg(), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Glyph(style.icon, 20.dp, style.iconTint())
            }
        }

        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Label(
                    notification.title, 14,
                    weight = if (notification.read) 600 else 700,
                    modifier = Modifier.weight(1f, fill = false),
                    line = 19,
                )
                Spacer(Modifier.width(8.dp))
                Label(notification.timeAgo, 11, 600, colors.muted, line = 15)
            }
            Label(notification.body, 13, 500, colors.muted, line = 18)
        }

        if (!notification.read) {
            Box(
                Modifier.padding(top = 6.dp).size(8.dp).background(colors.accent, CircleShape),
            )
        }
    }
}
