package fr.coloc.app.ui.home

import fr.coloc.app.data.model.Activity
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.data.repository.ColocRepository
import fr.coloc.app.domain.usecase.LoadHomeFeedUseCase
import fr.coloc.app.domain.usecase.ObserveHomeUseCase
import fr.coloc.app.domain.usecase.RefreshHomeUseCase
import fr.coloc.app.domain.usecase.ToggleThanksUseCase
import fr.coloc.app.testing.MainDispatcherRule
import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.verifyBlocking

class HomeViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private val userName = MutableStateFlow("Rémy")
    private val summary = MutableStateFlow<Pair<Int, Int>?>(2 to 8)
    private val unreadMessages = MutableStateFlow(3)
    private val repository = mock<ColocRepository> {
        on { this.userName } doReturn userName
        on { userInitials } doReturn MutableStateFlow("RT")
        on { userPhoto } doReturn MutableStateFlow<String?>("https://cdn.coloc.fr/remy.jpg")
        on { greetingDate } doReturn MutableStateFlow(LocalDate.of(2026, 11, 4))
        on { weekStartDate } doReturn MutableStateFlow<LocalDate?>(null)
        on { tasksSummary } doReturn summary
        on { this.unreadMessages } doReturn unreadMessages
        on { unreadNotifications } doReturn MutableStateFlow(1)
        on { contributions } doReturn MutableStateFlow(emptyList<Contribution>())
        on { feed } doReturn MutableStateFlow(emptyList<Activity>())
        onBlocking { load() } doReturn true
        onBlocking { loadFeed() } doThrow IOException()
    }

    private fun viewModel() = HomeViewModel(
        ObserveHomeUseCase(repository),
        RefreshHomeUseCase(repository),
        LoadHomeFeedUseCase(repository),
        ToggleThanksUseCase(repository),
    )

    @Test
    fun `construit l'accueil depuis le dépôt et suit ses mises à jour`() = runTest {
        val vm = viewModel()
        val initial = vm.uiState.value
        assertEquals("Rémy", initial.userName)
        assertEquals("RT", initial.userInitials)
        assertEquals("https://cdn.coloc.fr/remy.jpg", initial.userPhoto)
        assertEquals(2, initial.tasksDone)
        assertEquals(8, initial.tasksTotal)
        assertEquals(0.25f, initial.progress)
        assertEquals(3, initial.unreadMessages)
        assertEquals(1, initial.unreadNotifications)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        userName.value = "Léa"
        summary.value = 8 to 8
        unreadMessages.value = 0
        assertEquals("Léa", vm.uiState.value.userName)
        assertEquals(1f, vm.uiState.value.progress)
        assertEquals(0, vm.uiState.value.unreadMessages)
        vm.refresh()
        verifyBlocking(repository) { load() }
    }

    @Test
    fun `fil complet et remerciements passent par le dépôt, erreurs ignorées`() {
        val vm = viewModel()
        vm.onOpenFullFeed()
        vm.onThanks("e1")
        vm.refresh()
        verifyBlocking(repository) { loadFeed() }
        verifyBlocking(repository) { toggleThanks("e1") }
    }
}
