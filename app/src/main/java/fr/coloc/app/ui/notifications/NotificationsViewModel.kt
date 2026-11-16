package fr.coloc.app.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.repository.NotificationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

internal class NotificationsViewModel(
    private val repository: NotificationRepository,
) : ViewModel() {

    val uiState: StateFlow<NotificationsUiState> =
        repository.notifications.map { list ->
            NotificationsUiState(
                notifications = list,
                unreadCount = list.count { !it.read },
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            NotificationsUiState(repository.notifications.value, repository.unreadCount),
        )

    fun onNotificationClick(id: Int) = repository.markAsRead(id)

    fun onMarkAllRead() = repository.markAllAsRead()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                NotificationsViewModel(app.notificationRepository)
            }
        }
    }
}
