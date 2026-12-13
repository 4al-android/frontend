package fr.coloc.app.ui.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.coloc.app.R
import fr.coloc.app.data.model.TaskItem
import fr.coloc.app.data.model.TaskMember
import fr.coloc.app.data.model.TaskStatus
import fr.coloc.app.data.model.TaskWeekInfo
import fr.coloc.app.data.model.TaskWeekStats
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Heading
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LocalOfflineReadOnly
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.Section
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColumnScope.TasksScreen(viewModel: TasksViewModel, onLogin: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    TasksContent(
        state = state,
        onSelectTab = viewModel::selectTab,
        onCycleSort = viewModel::cycleSort,
        onRefresh = viewModel::refresh,
        onComplete = viewModel::complete,
        onUndo = viewModel::undo,
        onLoadMoreHistory = viewModel::loadMoreHistory,
        onCreate = viewModel::create,
        onLogin = onLogin,
    )
}

@Composable
private fun ColumnScope.TasksContent(
    state: TasksUiState,
    onSelectTab: (TaskTab) -> Unit,
    onCycleSort: () -> Unit,
    onRefresh: () -> Unit,
    onComplete: (String) -> Unit,
    onUndo: (String) -> Unit,
    onLoadMoreHistory: () -> Unit,
    onCreate: (String, String, String, Int?, () -> Unit) -> Unit,
    onLogin: () -> Unit,
) {
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    val readOnly = LocalOfflineReadOnly.current
    LaunchedEffect(readOnly) { if (readOnly) showCreateDialog = false }

    Heading(stringResource(R.string.tasks_title), formatWeekEyebrow(state.week)) {
        if (!readOnly) {
            Box(
                Modifier.size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.accent)
                    .clickable(enabled = state.loaded && !state.busy, role = Role.Button) {
                        showCreateDialog = true
                    },
                contentAlignment = Alignment.Center,
            ) {
                Glyph(R.drawable.fig_add, 22.dp, Color.White, stringResource(R.string.tasks_add))
            }
        }
    }

    Row(
        Modifier.fillMaxWidth()
            .background(colors.card, CircleShape)
            .border(1.dp, colors.border, CircleShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TaskTab.entries.forEach { tab ->
            val active = state.tab == tab
            Box(
                Modifier.weight(1f)
                    .height(38.dp)
                    .clip(CircleShape)
                    .background(if (active) colors.accent else Color.Transparent)
                    .semantics { selected = active }
                    .clickable(role = Role.Tab) { onSelectTab(tab) },
                contentAlignment = Alignment.Center,
            ) {
                Label(
                    stringResource(tab.label),
                    13,
                    if (active) 700 else 600,
                    if (active) Color.White else colors.muted,
                )
            }
        }
    }

    if (state.busy && !state.loaded) {
        Label(stringResource(R.string.tasks_loading), 14, 600, colors.muted)
    }

    state.error?.let { error ->
        Panel(Modifier.fillMaxWidth(), 20.dp) {
            Column(Modifier.padding(16.dp)) {
                Label(error, 14, 600)
                TextButton(enabled = !state.busy, onClick = if (state.sessionExpired) onLogin else onRefresh) {
                    Text(stringResource(if (state.sessionExpired) R.string.reconnect else R.string.retry))
                }
            }
        }
    }

    if (!state.loaded) return

    if (state.tab == TaskTab.HISTORY) {
        Section(stringResource(R.string.tasks_history), stringResource(if (state.busy) R.string.tasks_syncing else R.string.tasks_refresh), onClick = if (state.busy) null else onRefresh)
        if (state.history.isEmpty()) {
            EmptyTasksPanel(stringResource(R.string.tasks_history_empty))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.history.forEachIndexed { index, task ->
                    TaskItemCard(
                        task = task,
                        index = index,
                        showAssignee = true,
                        busy = state.busy,
                        onUndo = if (!readOnly && task.canUndo) { { onUndo(task.id) } } else null,
                    )
                }
            }
            if (state.historyNextCursor != null) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    TextButton(enabled = !state.busy, onClick = onLoadMoreHistory) {
                        Text(stringResource(R.string.load_more))
                    }
                }
            }
        }
    } else {
        TaskStatsCard(
            stats = state.stats,
            nextTask = state.nextTask,
            showAllHighlight = state.tab == TaskTab.ALL,
        )
        TaskStreakBanner(state.streakWeeks)

        val todo = state.sortedTodo
        val sortAction = if (state.sort == TaskSort.DUE_DATE) stringResource(R.string.sort) else stringResource(R.string.sort_with, stringResource(state.sort.label))
        Section(stringResource(R.string.tasks_todo, todo.size), sortAction, onClick = onCycleSort)

        if (todo.isEmpty()) {
            EmptyTasksPanel(stringResource(R.string.tasks_all_done))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                todo.forEachIndexed { index, task ->
                    TaskItemCard(
                        task = task,
                        index = index,
                        showAssignee = state.tab == TaskTab.ALL,
                        busy = state.busy,
                        onComplete = if (readOnly) null else { { onComplete(task.id) } },
                    )
                }
            }
        }

        if (state.done.isNotEmpty()) {
            Section(stringResource(R.string.tasks_done, state.done.size), "")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.done.forEachIndexed { index, task ->
                    TaskItemCard(
                        task = task,
                        index = index,
                        showAssignee = state.tab == TaskTab.ALL,
                        busy = state.busy,
                        onUndo = if (!readOnly && task.canUndo) { { onUndo(task.id) } } else null,
                    )
                }
            }
        }
    }

    if (showCreateDialog && !readOnly) {
        CreateTaskDialog(
            members = state.members,
            defaultAssigneeId = state.currentUserId ?: state.members.firstOrNull()?.id,
            busy = state.busy,
            onDismiss = { showCreateDialog = false },
            onCreate = { title, assignedTo, dueAtIso, minutes ->
                onCreate(title, assignedTo, dueAtIso, minutes) {
                    showCreateDialog = false
                }
            },
        )
    }
}

@Composable
private fun EmptyTasksPanel(message: String) {
    Panel(Modifier.fillMaxWidth(), radius = 22.dp) {
        Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
            Label(message, 14, 600, colors.muted)
        }
    }
}

private val previewTasks = listOf(
    TaskItem(
        id = "1",
        title = "Sortir les poubelles",
        dueAt = "2026-11-03T20:00:00Z",
        dueLabel = "Ce soir · 20:00",
        status = TaskStatus.TODO,
        assigneeId = "u1",
        assigneeName = "Rémy",
        recurrenceLabel = "rotation hebdo",
    ),
    TaskItem(
        id = "2",
        title = "Ménage salle de bain",
        dueAt = "2026-11-06T18:00:00Z",
        dueLabel = "Jeu. 6 nov.",
        status = TaskStatus.TODO,
        assigneeId = "u1",
        assigneeName = "Rémy",
        estimatedMinutes = 45,
    ),
    TaskItem(
        id = "3",
        title = "Courses communes",
        dueAt = "2026-11-08T10:00:00Z",
        dueLabel = "Sam. 8 nov.",
        status = TaskStatus.TODO,
        assigneeId = "u2",
        assigneeName = "Racim",
        estimatedMinutes = 30,
    ),
)

private val previewState = TasksUiState(
    tab = TaskTab.MINE,
    week = TaskWeekInfo("2026-W45", 45, "2026-11-03", "2026-11-09"),
    stats = TaskWeekStats(myDone = 3, myTotal = 4, myPercent = 75, allDone = 7, allTotal = 10),
    nextTask = previewTasks.first(),
    streakWeeks = 4,
    todo = previewTasks,
    members = listOf(TaskMember("u1", "Rémy"), TaskMember("u2", "Racim")),
    currentUserId = "u1",
    loaded = true,
)

@PagePreviews
@Composable
private fun TasksMinePreview() = PreviewPage {
    TasksContent(previewState, {}, {}, {}, {}, {}, {}, { _, _, _, _, _ -> }, {})
}

@PagePreviews
@Composable
private fun TasksEmptyPreview() = PreviewPage {
    TasksContent(
        previewState.copy(
            tab = TaskTab.ALL,
            todo = emptyList(),
            nextTask = null,
            stats = TaskWeekStats(4, 4, 100, 10, 10),
        ),
        {}, {}, {}, {}, {}, {}, { _, _, _, _, _ -> }, {},
    )
}

@PagePreviews
@Composable
private fun TasksHistoryPreview() = PreviewPage {
    TasksContent(
        previewState.copy(
            tab = TaskTab.HISTORY,
            history = listOf(
                TaskItem(
                    id = "h1",
                    title = "Sortir les poubelles",
                    dueAt = "2026-11-02T20:00:00Z",
                    dueLabel = "Hier · 20:00",
                    status = TaskStatus.DONE,
                    completedAt = "2026-11-02T20:10:00Z",
                    assigneeId = "u1",
                    assigneeName = "Rémy",
                    recurrenceLabel = "rotation hebdo",
                    canUndo = true,
                ),
                TaskItem(
                    id = "h2",
                    title = "Nettoyer la cuisine",
                    dueAt = "2026-10-30T18:00:00Z",
                    dueLabel = "Ven. 30 oct.",
                    status = TaskStatus.DONE,
                    completedAt = "2026-10-30T19:00:00Z",
                    assigneeId = "u2",
                    assigneeName = "Racim",
                    estimatedMinutes = 30,
                    canUndo = false,
                ),
                TaskItem(
                    id = "h3",
                    title = "Arroser les plantes",
                    dueAt = "2026-10-28T09:00:00Z",
                    dueLabel = "Mer. 28 oct.",
                    status = TaskStatus.DONE,
                    completedAt = "2026-10-28T09:30:00Z",
                    assigneeId = "u1",
                    assigneeName = "Rémy",
                    estimatedMinutes = 10,
                    canUndo = false,
                ),
            ),
            historyNextCursor = "next",
        ),
        {}, {}, {}, {}, {}, {}, { _, _, _, _, _ -> }, {},
    )
}
