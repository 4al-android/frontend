package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.Notification
import fr.coloc.app.data.repository.NotificationRepository
import kotlinx.coroutines.flow.StateFlow

internal class ObserveNotificationsUseCase(private val repository: NotificationRepository) {
    val notifications: StateFlow<List<Notification>> get() = repository.notifications
    val unreadCount: StateFlow<Int> get() = repository.unreadCount
}

internal class RefreshNotificationsUseCase(private val repository: NotificationRepository) {
    suspend operator fun invoke() {
        repository.load()
    }
}

internal class MarkNotificationReadUseCase(private val repository: NotificationRepository) {
    suspend operator fun invoke(id: String) = repository.markAsRead(id)
}

internal class MarkAllNotificationsReadUseCase(private val repository: NotificationRepository) {
    suspend operator fun invoke() = repository.markAllAsRead()
}
