package fr.coloc.app.ui.tasks

import fr.coloc.app.data.model.TaskBoard
import fr.coloc.app.data.model.TaskHistoryPage
import fr.coloc.app.data.model.TaskItem
import fr.coloc.app.data.model.TaskMember
import fr.coloc.app.data.model.TaskScope
import fr.coloc.app.data.model.TaskStatus
import fr.coloc.app.data.model.TaskWeekInfo
import fr.coloc.app.data.model.TaskWeekStats
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.data.repository.TasksRepository
import fr.coloc.app.domain.usecase.CompleteTaskUseCase
import fr.coloc.app.domain.usecase.CreateTaskUseCase
import fr.coloc.app.domain.usecase.DeleteTaskUseCase
import fr.coloc.app.domain.usecase.LoadTaskHistoryUseCase
import fr.coloc.app.domain.usecase.LoadTaskMembersUseCase
import fr.coloc.app.domain.usecase.LoadTasksBoardUseCase
import fr.coloc.app.domain.usecase.UndoTaskUseCase
import fr.coloc.app.testing.MainDispatcherRule
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.wheneverBlocking

class TasksViewModelTest {
    @get:Rule
    val main = MainDispatcherRule()

    private fun task(id: String, title: String = id, assignee: String = "Rémy", due: String = "2026-11-0${id.length}") =
        TaskItem(id, title, dueAt = due, dueLabel = "Demain", status = TaskStatus.TODO, assigneeId = "u1", assigneeName = assignee)

    private fun board(vararg todo: TaskItem) = TaskBoard(
        week = TaskWeekInfo("Semaine 45", 45, "2026-11-02", "2026-11-08"),
        stats = TaskWeekStats(1, 3, 33, 2, 6),
        nextTask = todo.firstOrNull(),
        streakWeeks = 2,
        todo = todo.toList(),
        done = emptyList(),
    )

    private val members = listOf(TaskMember("u1", "Rémy"), TaskMember("u2", "Léa"))
    private var widgetRefreshes = 0
    private val repository = mock<TasksRepository> {
        onBlocking { loadBoard(any(), any()) } doReturn board(task("t1", "Poubelles"))
        onBlocking { loadMembers() } doReturn members
        onBlocking { loadHistory(anyOrNull()) } doReturn TaskHistoryPage(listOf(task("h1")), "next")
        on { currentUserId } doReturn "u1"
    }

    private fun viewModel() = TasksViewModel(
        LoadTasksBoardUseCase(repository),
        LoadTaskMembersUseCase(repository),
        LoadTaskHistoryUseCase(repository),
        CreateTaskUseCase(repository),
        CompleteTaskUseCase(repository),
        UndoTaskUseCase(repository),
        DeleteTaskUseCase(repository),
        onWidgetsChanged = { widgetRefreshes++ },
    )

    @Test
    fun `charge le tableau de mes tâches et les membres`() {
        val state = viewModel().uiState.value
        assertTrue(state.loaded)
        assertFalse(state.busy)
        assertEquals(listOf("Poubelles"), state.todo.map { it.title })
        assertEquals(45, state.week!!.number)
        assertEquals(2, state.streakWeeks)
        assertEquals(members, state.members)
        assertEquals("u1", state.currentUserId)
        verifyBlocking(repository) { loadBoard(TaskScope.MINE, true) }
    }

    @Test
    fun `changer d'onglet recharge le bon périmètre`() {
        val vm = viewModel()
        vm.selectTab(TaskTab.ALL)
        assertEquals(TaskTab.ALL, vm.uiState.value.tab)
        verifyBlocking(repository) { loadBoard(TaskScope.ALL, false) }
        vm.selectTab(TaskTab.ALL)
        verifyBlocking(repository, times(1)) { loadBoard(TaskScope.ALL, false) }
        vm.selectTab(TaskTab.HISTORY)
        assertEquals(listOf("h1"), vm.uiState.value.history.map { it.id })
        assertEquals("next", vm.uiState.value.historyNextCursor)
    }

    @Test
    fun `charger plus d'historique fusionne sans doublon`() {
        val vm = viewModel()
        vm.selectTab(TaskTab.HISTORY)
        wheneverBlocking { repository.loadHistory("next") } doReturn TaskHistoryPage(listOf(task("h1"), task("h2")), null)
        vm.loadMoreHistory()
        assertEquals(listOf("h1", "h2"), vm.uiState.value.history.map { it.id })
        assertNull(vm.uiState.value.historyNextCursor)
        vm.loadMoreHistory()
        verifyBlocking(repository, times(1)) { loadHistory("next") }
    }

    @Test
    fun `le tri tourne entre échéance, nom et personne`() {
        wheneverBlocking { repository.loadBoard(any(), any()) } doReturn
            board(task("a", "Vaisselle", "Léa", "2026-11-01"), task("bb", "Aspirateur", "Rémy", "2026-11-03"))
        val vm = viewModel()
        assertEquals(listOf("Vaisselle", "Aspirateur"), vm.uiState.value.sortedTodo.map { it.title })
        vm.cycleSort()
        assertEquals(TaskSort.TITLE, vm.uiState.value.sort)
        assertEquals(listOf("Aspirateur", "Vaisselle"), vm.uiState.value.sortedTodo.map { it.title })
        vm.cycleSort()
        assertEquals(listOf("Léa", "Rémy"), vm.uiState.value.sortedTodo.map { it.assigneeName })
        vm.cycleSort()
        assertEquals(TaskSort.DUE_DATE, vm.uiState.value.sort)
    }

    @Test
    fun `valider, annuler et supprimer rechargent et rafraîchissent les widgets`() {
        val vm = viewModel()
        wheneverBlocking { repository.complete("t1") } doReturn (task("t1") to 1)
        wheneverBlocking { repository.undo("t1") } doReturn task("t1")
        vm.complete("t1")
        vm.undo("t1")
        vm.delete("t1")
        verifyBlocking(repository) { complete("t1") }
        verifyBlocking(repository) { undo("t1") }
        verifyBlocking(repository) { delete("t1") }
        verifyBlocking(repository, times(3)) { loadBoard(TaskScope.MINE, false) }
        assertEquals(3, widgetRefreshes)
    }

    @Test
    fun `créer une tâche appelle le callback et ignore un titre vide`() {
        val vm = viewModel()
        wheneverBlocking { repository.create(any(), any(), any(), anyOrNull()) } doReturn task("new")
        var created = 0
        vm.create(" ", "u1", "2026-11-05T20:00:00Z", null) { created++ }
        verifyBlocking(repository, never()) { create(any(), any(), any(), anyOrNull()) }
        vm.create("Courses", "u2", "2026-11-05T20:00:00Z", 30) { created++ }
        verifyBlocking(repository) { create("Courses", "u2", "2026-11-05T20:00:00Z", 30) }
        assertEquals(1, created)
        assertEquals(1, widgetRefreshes)
    }

    @Test
    fun `une session expirée est signalée`() {
        wheneverBlocking { repository.loadBoard(any(), any()) } doThrow ApiException(401, "unauthorized", "Session expirée")
        val state = viewModel().uiState.value
        assertEquals("Session expirée", state.error)
        assertTrue(state.sessionExpired)
        assertFalse(state.busy)
    }

    @Test
    fun `une erreur réseau sans message affiche le message par défaut`() {
        wheneverBlocking { repository.loadBoard(any(), any()) } doThrow IOException()
        val state = viewModel().uiState.value
        assertEquals("Connexion impossible. Réessayez.", state.error)
        assertFalse(state.sessionExpired)
    }

    @Test
    fun `l'historique recharge après une action depuis cet onglet`() {
        val vm = viewModel()
        vm.selectTab(TaskTab.HISTORY)
        wheneverBlocking { repository.undo("h1") } doReturn task("h1")
        vm.undo("h1")
        verifyBlocking(repository, times(2)) { loadHistory(null) }
        vm.refresh()
        verifyBlocking(repository, times(3)) { loadHistory(null) }
    }
}
