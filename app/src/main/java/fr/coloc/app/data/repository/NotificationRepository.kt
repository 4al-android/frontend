package fr.coloc.app.data.repository

import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.demoNotifications
import fr.coloc.app.data.model.Notification
import fr.coloc.app.data.model.notificationFromDto
import fr.coloc.app.data.remote.api.NotificationsApi
import fr.coloc.app.data.remote.apiCall
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Gestion des notifications connectée à l'API backend (/me/notifications)
 * avec bascule automatique sur les données de démonstration hors connexion.
 */
internal class NotificationRepository(
    private val api: NotificationsApi? = null,
    private val tokens: TokenStore? = null,
    initial: List<Notification> = demoNotifications,
) {
    private val _notifications = MutableStateFlow(initial)
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    private val _unreadCount = MutableStateFlow(initial.count { !it.read })
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    suspend fun load(): List<Notification> {
        if (tokens?.isLoggedIn == true && api != null) {
            val page = apiCall { api.list(limit = 100) }.getOrThrow()
            val list = page.items.map(::notificationFromDto)
            _notifications.value = list
            _unreadCount.value = page.unreadCount.toInt()
            return list
        }
        return _notifications.value
    }

    suspend fun fetchUnreadCount(): Int {
        if (tokens?.isLoggedIn == true && api != null) {
            val countDto = apiCall { api.unreadCount() }.getOrThrow()
            val count = countDto.count.toInt()
            _unreadCount.value = count
            return count
        }
        val count = _notifications.value.count { !it.read }
        _unreadCount.value = count
        return count
    }

    suspend fun markAsRead(id: String) {
        val wasUnread = _notifications.value.find { it.id == id }?.read == false
        _notifications.update { list ->
            list.map { if (it.id == id) it.copy(read = true) else it }
        }
        if (wasUnread) {
            _unreadCount.update { maxOf(0, it - 1) }
        }
        if (tokens?.isLoggedIn == true && api != null) {
            apiCall { api.markRead(id) }
        }
    }

    suspend fun markAllAsRead() {
        _notifications.update { list ->
            list.map { it.copy(read = true) }
        }
        _unreadCount.value = 0
        if (tokens?.isLoggedIn == true && api != null) {
            apiCall { api.markAllRead() }
        }
    }
}
