package fr.coloc.app.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import fr.coloc.app.AppText
import fr.coloc.app.ColocApplication
import fr.coloc.app.R
import fr.coloc.app.data.model.TaskScope
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.domain.usecase.CompleteTaskUseCase
import fr.coloc.app.domain.usecase.CreateTaskUseCase
import fr.coloc.app.domain.usecase.DeleteTaskUseCase
import fr.coloc.app.domain.usecase.LoadTaskHistoryUseCase
import fr.coloc.app.domain.usecase.LoadTaskMembersUseCase
import fr.coloc.app.domain.usecase.LoadTasksBoardUseCase
import fr.coloc.app.domain.usecase.UndoTaskUseCase
import fr.coloc.app.widget.WidgetRefreshService
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal class TasksViewModel(
    private val loadBoard: LoadTasksBoardUseCase,
    private val loadMembers: LoadTaskMembersUseCase,
    private val loadHistory: LoadTaskHistoryUseCase,
    private val createTask: CreateTaskUseCase,
    private val completeTask: CompleteTaskUseCase,
    private val undoTask: UndoTaskUseCase,
    private val deleteTask: DeleteTaskUseCase,
    private val onWidgetsChanged: () -> Unit = {},
) : ViewModel() {
    private val state = MutableStateFlow(TasksUiState())
    val uiState = state.asStateFlow()

    init {
        refresh()
    }

    fun selectTab(tab: TaskTab) {
        if (state.value.tab == tab) return
        state.update { it.copy(tab = tab, error = null) }
        when (tab) {
            TaskTab.MINE -> loadCurrentBoard(TaskScope.MINE)
            TaskTab.ALL -> loadCurrentBoard(TaskScope.ALL)
            TaskTab.HISTORY -> loadHistoryPage(reset = true)
        }
    }

    fun cycleSort() {
        val entries = TaskSort.entries
        val next = entries[(state.value.sort.ordinal + 1) % entries.size]
        state.update { it.copy(sort = next) }
    }

    fun refresh() {
        when (state.value.tab) {
            TaskTab.MINE -> loadCurrentBoard(TaskScope.MINE, forceSession = true)
            TaskTab.ALL -> loadCurrentBoard(TaskScope.ALL, forceSession = true)
            TaskTab.HISTORY -> loadHistoryPage(reset = true)
        }
    }

    fun loadMoreHistory() {
        val cursor = state.value.historyNextCursor ?: return
        loadHistoryPage(reset = false, cursor = cursor)
    }

    fun complete(taskId: String) {
        perform {
            completeTask(taskId)
            reloadActiveTab()
            onWidgetsChanged()
        }
    }

    fun undo(taskId: String) {
        perform {
            undoTask(taskId)
            reloadActiveTab()
            onWidgetsChanged()
        }
    }

    fun delete(taskId: String) {
        perform {
            deleteTask(taskId)
            reloadActiveTab()
            onWidgetsChanged()
        }
    }

    fun create(
        title: String,
        assignedTo: String,
        dueAtIso: String,
        estimatedMinutes: Int?,
        onCreated: () -> Unit,
    ) {
        if (title.isBlank() || assignedTo.isBlank()) return
        perform {
            createTask(title, assignedTo, dueAtIso, estimatedMinutes)
            onCreated()
            reloadActiveTab()
            onWidgetsChanged()
        }
    }

    private fun loadCurrentBoard(scope: TaskScope, forceSession: Boolean = false) {
        perform {
            val board = loadBoard(scope, forceRefreshSession = forceSession)
            val members = if (state.value.members.isEmpty()) loadMembers() else state.value.members
            state.update {
                it.copy(
                    week = board.week,
                    stats = board.stats,
                    nextTask = board.nextTask,
                    streakWeeks = board.streakWeeks,
                    todo = board.todo,
                    done = board.done,
                    members = members,
                    currentUserId = loadMembers.currentUserId() ?: it.currentUserId,
                    loaded = true,
                )
            }
        }
    }

    private fun loadHistoryPage(reset: Boolean, cursor: String? = null) {
        perform {
            val page = loadHistory(cursor)
            state.update { current ->
                val merged = if (reset) page.items else (current.history + page.items).distinctBy { it.id }
                current.copy(
                    history = merged,
                    historyNextCursor = page.nextCursor,
                    loaded = true,
                )
            }
        }
    }

    private suspend fun reloadActiveTab() {
        when (state.value.tab) {
            TaskTab.MINE -> {
                val board = loadBoard(TaskScope.MINE)
                state.update {
                    it.copy(
                        week = board.week,
                        stats = board.stats,
                        nextTask = board.nextTask,
                        streakWeeks = board.streakWeeks,
                        todo = board.todo,
                        done = board.done,
                        loaded = true,
                    )
                }
            }
            TaskTab.ALL -> {
                val board = loadBoard(TaskScope.ALL)
                state.update {
                    it.copy(
                        week = board.week,
                        stats = board.stats,
                        nextTask = board.nextTask,
                        streakWeeks = board.streakWeeks,
                        todo = board.todo,
                        done = board.done,
                        loaded = true,
                    )
                }
            }
            TaskTab.HISTORY -> {
                val page = loadHistory(null)
                state.update {
                    it.copy(
                        history = page.items,
                        historyNextCursor = page.nextCursor,
                        loaded = true,
                    )
                }
            }
        }
    }

    private fun perform(action: suspend () -> Unit) {
        if (state.value.busy) return
        state.update { it.copy(busy = true, error = null, sessionExpired = false) }
        viewModelScope.launch {
            try {
                action()
            } catch (error: CancellationException) {
                throw error
            } catch (error: ApiException) {
                state.update {
                    it.copy(
                        error = error.message,
                        sessionExpired = error.status == 401,
                    )
                }
            } catch (error: IOException) {
                state.update { it.copy(error = error.message ?: AppText.get(R.string.error_connection_retry)) }
            } finally {
                state.update { it.copy(busy = false) }
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as ColocApplication
                TasksViewModel(
                    app.loadTasksBoardUseCase,
                    app.loadTaskMembersUseCase,
                    app.loadTaskHistoryUseCase,
                    app.createTaskUseCase,
                    app.completeTaskUseCase,
                    app.undoTaskUseCase,
                    app.deleteTaskUseCase,
                    onWidgetsChanged = { WidgetRefreshService.refreshInstalled(app) },
                )
            }
        }
    }
}
