package fr.coloc.app.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.data.repository.NotificationRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class NotificationsViewModel(
    private val repository: NotificationRepository,
) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _sessionExpired = MutableStateFlow(false)

    val uiState: StateFlow<NotificationsUiState> =
        combine(
            repository.notifications,
            repository.unreadCount,
            _loading,
            _error,
            _sessionExpired,
        ) { notifs, unread, loading, error, sessionExpired ->
            NotificationsUiState(
                notifications = notifs,
                unreadCount = unread,
                loading = loading,
                error = error,
                sessionExpired = sessionExpired,
            )
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            NotificationsUiState(
                notifications = repository.notifications.value,
                unreadCount = repository.unreadCount.value,
            ),
        )

    init {
        refresh()
    }

    fun refresh() {
        if (_loading.value) return
        _loading.value = true
        _error.value = null
        _sessionExpired.value = false
        viewModelScope.launch {
            try {
                repository.load()
            } catch (e: ApiException) {
                _error.value = e.message
                _sessionExpired.value = e.status == 401
            } catch (e: IOException) {
                _error.value = e.message ?: "Connexion impossible."
            } finally {
                _loading.value = false
            }
        }
    }

    fun onNotificationClick(id: String) {
        viewModelScope.launch {
            try {
                repository.markAsRead(id)
            } catch (_: Exception) {
                // Sync error ignored
            }
        }
    }

    fun onMarkAllRead() {
        viewModelScope.launch {
            try {
                repository.markAllAsRead()
            } catch (_: Exception) {
                // Sync error ignored
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                NotificationsViewModel(app.notificationRepository)
            }
        }
    }
}
