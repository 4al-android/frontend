package fr.coloc.app.ui.notifications

import fr.coloc.app.data.model.Notification

internal data class NotificationsUiState(
    val notifications: List<Notification> = emptyList(),
    val unreadCount: Int = 0,
    val loading: Boolean = false,
    val error: String? = null,
    val sessionExpired: Boolean = false,
) {
    val hasUnread get() = unreadCount > 0
    val newNotifications get() = notifications.filter { !it.read }
    val readNotifications get() = notifications.filter { it.read }
}
