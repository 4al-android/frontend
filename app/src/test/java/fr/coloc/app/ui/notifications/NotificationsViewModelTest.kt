package fr.coloc.app.ui.notifications

import fr.coloc.app.data.model.Notification
import fr.coloc.app.data.model.NotificationType
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.data.repository.NotificationRepository
import fr.coloc.app.domain.usecase.MarkAllNotificationsReadUseCase
import fr.coloc.app.domain.usecase.MarkNotificationReadUseCase
import fr.coloc.app.domain.usecase.ObserveNotificationsUseCase
import fr.coloc.app.domain.usecase.RefreshNotificationsUseCase
import fr.coloc.app.testing.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.wheneverBlocking

class NotificationsViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val notifications = MutableStateFlow(
        listOf(Notification("n1", NotificationType.TaskAssigned, "Nouvelle tâche", "Poubelles", "2 min")),
    )
    private val unread = MutableStateFlow(1)
    private val repository = mock<NotificationRepository> {
        on { this.notifications } doReturn notifications
        on { unreadCount } doReturn unread
        onBlocking { load() } doReturn emptyList()
    }

    private fun viewModel() = NotificationsViewModel(
        ObserveNotificationsUseCase(repository),
        RefreshNotificationsUseCase(repository),
        MarkNotificationReadUseCase(repository),
        MarkAllNotificationsReadUseCase(repository),
    )

    @Test
    fun `affiche les notifications du dépôt et les recharge`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(listOf("n1"), vm.uiState.value.notifications.map { it.id })
        assertEquals(1, vm.uiState.value.unreadCount)
        assertFalse(vm.uiState.value.loading)
        assertNull(vm.uiState.value.error)
        unread.value = 0
        assertEquals(0, vm.uiState.value.unreadCount)
        verifyBlocking(repository) { load() }
    }

    @Test
    fun `une session expirée est signalée`() = runTest {
        wheneverBlocking { repository.load() } doThrow ApiException(401, "unauthorized", "Session expirée")
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals("Session expirée", vm.uiState.value.error)
        assertTrue(vm.uiState.value.sessionExpired)
    }

    @Test
    fun `une erreur réseau sans message affiche le message par défaut`() = runTest {
        wheneverBlocking { repository.load() } doThrow IOException()
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals("Connexion impossible.", vm.uiState.value.error)
        assertFalse(vm.uiState.value.sessionExpired)
    }

    @Test
    fun `marquer comme lu ignore les erreurs de synchro`() {
        wheneverBlocking { repository.markAllAsRead() } doThrow IOException()
        val vm = viewModel()
        vm.onNotificationClick("n1")
        vm.onMarkAllRead()
        verifyBlocking(repository) { markAsRead("n1") }
        verifyBlocking(repository) { markAllAsRead() }
    }
}
