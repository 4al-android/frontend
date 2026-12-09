package fr.coloc.app.data.model

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.remote.dto.NotificationDto
import fr.coloc.app.navigation.Destination
import java.time.Duration
import java.time.Instant

internal enum class NotificationType {
    TaskAssigned,
    TaskReminder,
    TaskSwapRequest,
    TaskCompleted,
    NewMessage,
    FridgeExpiring,
    FridgeLowStock,
    ShoppingDone,
    ExpenseAdded,
    SettlementReceived,
    JoinRequest,
    JoinRequestAnswered,
    MemberJoined,
    MemberRemoved,
    ActivityThanks,
    InviteExpiring,
    Welcome,
    Other;

    val destination: String?
        get() = when (this) {
            NewMessage -> Destination.CHAT
            ExpenseAdded, SettlementReceived -> Destination.EXPENSES
            TaskAssigned, TaskReminder, TaskSwapRequest, TaskCompleted -> Destination.TASKS
            FridgeExpiring, FridgeLowStock -> Destination.FRIGO
            ShoppingDone -> Destination.COURSE
            JoinRequest, JoinRequestAnswered, MemberJoined, MemberRemoved, InviteExpiring -> Destination.COLOC_PROFILE
            ActivityThanks, Welcome -> Destination.HOME
            Other -> null
        }

    val categoryLabel: String
        get() = when (this) {
            NewMessage -> AppText.get(R.string.notification_category_messages)
            ExpenseAdded, SettlementReceived -> AppText.get(R.string.notification_category_expenses)
            TaskAssigned, TaskReminder, TaskSwapRequest, TaskCompleted -> AppText.get(R.string.notification_category_tasks)
            FridgeExpiring, FridgeLowStock -> AppText.get(R.string.notification_category_fridge)
            ShoppingDone -> AppText.get(R.string.notification_category_shopping)
            JoinRequest, JoinRequestAnswered, MemberJoined, MemberRemoved, InviteExpiring -> AppText.get(R.string.notification_category_coloc)
            ActivityThanks, Welcome -> AppText.get(R.string.notification_category_home)
            Other -> AppText.get(R.string.notification_category_other)
        }

    companion object {
        fun fromBackend(type: String): NotificationType = when (type.lowercase()) {
            "task_assigned" -> TaskAssigned
            "task_reminder" -> TaskReminder
            "task_swap_request" -> TaskSwapRequest
            "task_completed" -> TaskCompleted
            "new_message" -> NewMessage
            "fridge_expiring" -> FridgeExpiring
            "fridge_low_stock" -> FridgeLowStock
            "shopping_done" -> ShoppingDone
            "expense_added" -> ExpenseAdded
            "settlement_received" -> SettlementReceived
            "join_request" -> JoinRequest
            "join_request_answered" -> JoinRequestAnswered
            "member_joined" -> MemberJoined
            "member_removed" -> MemberRemoved
            "activity_thanks" -> ActivityThanks
            "invite_expiring" -> InviteExpiring
            "welcome" -> Welcome
            else -> Other
        }
    }
}

internal data class Notification(
    val id: String,
    val type: NotificationType,
    val title: String,
    val body: String,
    val timeAgo: String,
    val author: Owner? = null,
    val read: Boolean = false,
)

internal fun notificationFromDto(dto: NotificationDto): Notification = Notification(
    id = dto.id,
    type = NotificationType.fromBackend(dto.type),
    title = dto.title,
    body = dto.body,
    timeAgo = formatRelativeTime(dto.createdAt),
    read = dto.readAt != null,
)

internal fun formatRelativeTime(isoString: String): String {
    return try {
        val time = Instant.parse(isoString)
        val now = Instant.now()
        val duration = Duration.between(time, now)
        val minutes = duration.toMinutes()
        val hours = duration.toHours()
        val days = duration.toDays()

        when {
            duration.isNegative -> AppText.get(R.string.time_now)
            minutes < 1 -> AppText.get(R.string.time_now)
            minutes < 60 -> AppText.get(R.string.time_minutes, minutes)
            hours < 24 -> AppText.get(R.string.time_hours, hours)
            days == 1L -> AppText.get(R.string.yesterday)
            days < 7L -> AppText.get(R.string.time_days, days)
            else -> AppText.get(R.string.time_weeks, days / 7)
        }
    } catch (_: Exception) {
        AppText.get(R.string.time_recently)
    }
}
