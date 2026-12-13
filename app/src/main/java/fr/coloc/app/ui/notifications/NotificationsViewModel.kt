package fr.coloc.app.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.AppText
import fr.coloc.app.ColocApplication
import fr.coloc.app.R
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.domain.usecase.MarkAllNotificationsReadUseCase
import fr.coloc.app.domain.usecase.MarkNotificationReadUseCase
import fr.coloc.app.domain.usecase.ObserveNotificationsUseCase
import fr.coloc.app.domain.usecase.RefreshNotificationsUseCase
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal class NotificationsViewModel(
    observeNotifications: ObserveNotificationsUseCase,
    private val refreshNotifications: RefreshNotificationsUseCase,
    private val markRead: MarkNotificationReadUseCase,
    private val markAllRead: MarkAllNotificationsReadUseCase,
) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)
    private val _sessionExpired = MutableStateFlow(false)

    val uiState: StateFlow<NotificationsUiState> =
        combine(
            observeNotifications.notifications,
            observeNotifications.unreadCount,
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
                notifications = observeNotifications.notifications.value,
                unreadCount = observeNotifications.unreadCount.value,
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
                refreshNotifications()
            } catch (e: ApiException) {
                _error.value = e.message
                _sessionExpired.value = e.status == 401
            } catch (e: IOException) {
                _error.value = e.message ?: AppText.get(R.string.error_connection)
            } finally {
                _loading.value = false
            }
        }
    }

    fun onNotificationClick(id: String) {
        viewModelScope.launch {
            try {
                markRead(id)
            } catch (_: Exception) {
                // Sync error ignored
            }
        }
    }

    fun onMarkAllRead() {
        viewModelScope.launch {
            try {
                markAllRead()
            } catch (_: Exception) {
                // Sync error ignored
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                NotificationsViewModel(
                    app.observeNotificationsUseCase,
                    app.refreshNotificationsUseCase,
                    app.markNotificationReadUseCase,
                    app.markAllNotificationsReadUseCase,
                )
            }
        }
    }
}
