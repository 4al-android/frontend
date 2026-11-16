package fr.coloc.app.data.repository

import fr.coloc.app.data.local.demoNotifications
import fr.coloc.app.data.model.Notification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Gestion des notifications : lecture, marquage lu / tout lu. */
internal class NotificationRepository(
    initial: List<Notification> = demoNotifications,
) {
    private val _notifications = MutableStateFlow(initial)
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    val unreadCount get() = _notifications.value.count { !it.read }

    fun markAsRead(id: Int) = _notifications.update { list ->
        list.map { if (it.id == id) it.copy(read = true) else it }
    }

    fun markAllAsRead() = _notifications.update { list ->
        list.map { it.copy(read = true) }
    }
}
