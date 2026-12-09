package fr.coloc.app.ui.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
        NotifStyle(R.drawable.fig_message, { colors.accentText }, { colors.greenBg })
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
        NotifStyle(R.drawable.fig_heart, { colors.accentText }, { colors.greenBg })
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
    val unread = !notification.read
    val shape = RoundedCornerShape(22.dp)
    val cardBg = if (unread) colors.card else colors.card.copy(alpha = 0.72f)
    val borderColor = if (unread) colors.accent.copy(alpha = 0.35f) else colors.border
    val iconShape = RoundedCornerShape(14.dp)

    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cardBg, shape)
            .border(1.dp, borderColor, shape)
            .then(if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (notification.author != null) {
            Box(Modifier.size(46.dp)) {
                Initials(notification.author.initials, memberColor(notification.author), 44.dp, 15)
                Box(
                    Modifier.align(Alignment.BottomEnd).size(20.dp)
                        .background(style.bg(), CircleShape)
                        .border(1.5.dp, colors.card, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Glyph(style.icon, 11.dp, style.iconTint())
                }
            }
        } else {
            Box(
                Modifier.size(46.dp).background(style.bg(), iconShape),
                contentAlignment = Alignment.Center,
            ) {
                Glyph(style.icon, 21.dp, style.iconTint())
            }
        }

        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Label(
                    notification.type.categoryLabel,
                    11,
                    700,
                    style.iconTint(),
                    Modifier.clip(CircleShape).background(style.bg()).padding(horizontal = 9.dp, vertical = 3.dp),
                    line = 14,
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Label(notification.timeAgo, 11, 600, colors.muted, line = 15)
                    if (unread) {
                        Box(Modifier.size(8.dp).background(colors.accent, CircleShape))
                    }
                }
            }
            Label(
                notification.title,
                15,
                weight = if (unread) 800 else 700,
                line = 20,
            )
            if (notification.body.isNotBlank()) {
                Label(notification.body, 13, 500, colors.muted, line = 18)
            }
        }

        if (notification.type.destination != null && onClick != null) {
            Label("›", 20, 700, colors.muted)
        }
    }
}
