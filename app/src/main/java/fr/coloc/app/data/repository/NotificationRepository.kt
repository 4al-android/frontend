package fr.coloc.app.data.repository

import fr.coloc.app.data.local.ColocDatabase
import fr.coloc.app.data.local.NotificationEntity
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.model.Notification
import fr.coloc.app.data.model.NotificationType
import fr.coloc.app.data.model.formatRelativeTime
import fr.coloc.app.data.remote.api.NotificationsApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.NotificationDto
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Gestion des notifications connectée à l'API backend (/me/notifications)
 */
internal class NotificationRepository(
    private val api: NotificationsApi? = null,
    private val tokens: TokenStore? = null,
    initial: List<Notification> = emptyList(),
    private val db: ColocDatabase? = null,
    private val now: () -> Instant = Instant::now,
) {
    private val _notifications = MutableStateFlow(initial)
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    private val _unreadCount = MutableStateFlow(initial.count { !it.read })
    val unreadCount: StateFlow<Int> = _unreadCount.asStateFlow()

    suspend fun load(): List<Notification> {
        if (tokens?.hasOfflineSession == true && api != null) {
            val (entities, unread) = withLocalFallback(local = { db?.notifications()?.all()?.let { it to it.count { n -> n.readAt == null } } }) {
                val page = apiCall { api.list(limit = PAGE_SIZE) }.getOrThrow()
                val entities = page.items.map { it.toEntity() }
                db?.notifications()?.replaceAll(entities)
                entities to page.unreadCount.toInt()
            }
            val list = entities.map { it.toNotification() }
            _notifications.value = list
            _unreadCount.value = unread
            return list
        }
        return _notifications.value
    }

    suspend fun fetchUnreadCount(): Int {
        if (tokens?.hasOfflineSession == true && api != null) {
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
        if (tokens?.isOfflineOnly == true) return
        val wasUnread = _notifications.value.find { it.id == id }?.read == false
        _notifications.update { list ->
            list.map { if (it.id == id) it.copy(read = true) else it }
        }
        if (wasUnread) {
            _unreadCount.update { maxOf(0, it - 1) }
        }
        if (tokens?.isLoggedIn == true && api != null) {
            apiCall { api.markRead(id) }.onSuccess { db?.notifications()?.markRead(id, now().toString()) }
        }
    }

    suspend fun markAllAsRead() {
        if (tokens?.isOfflineOnly == true) return
        _notifications.update { list ->
            list.map { it.copy(read = true) }
        }
        _unreadCount.value = 0
        if (tokens?.isLoggedIn == true && api != null) {
            apiCall { api.markAllRead() }.onSuccess { db?.notifications()?.markAllRead(now().toString()) }
        }
    }

    private companion object {
        const val PAGE_SIZE = 50
    }
}

private fun NotificationDto.toEntity() = NotificationEntity(id, type, title, body, createdAt, readAt)

private fun NotificationEntity.toNotification() = Notification(
    id = id,
    type = NotificationType.fromBackend(type),
    title = title,
    body = body,
    timeAgo = formatRelativeTime(createdAt),
    read = readAt != null,
)
