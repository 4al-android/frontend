package fr.coloc.app.ui.tasks

import androidx.annotation.StringRes
import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.TaskItem
import fr.coloc.app.data.model.TaskMember
import fr.coloc.app.data.model.TaskWeekInfo
import fr.coloc.app.data.model.TaskWeekStats
import java.time.LocalDate
import java.time.format.TextStyle

internal enum class TaskTab(@StringRes val label: Int) {
    MINE(R.string.tasks_tab_mine),
    ALL(R.string.tasks_tab_all),
    HISTORY(R.string.tasks_history),
}

internal enum class TaskSort(@StringRes val label: Int) {
    DUE_DATE(R.string.tasks_sort_due),
    TITLE(R.string.tasks_sort_name),
    ASSIGNEE(R.string.tasks_sort_assignee),
}

internal data class TasksUiState(
    val tab: TaskTab = TaskTab.MINE,
    val sort: TaskSort = TaskSort.DUE_DATE,
    val week: TaskWeekInfo? = null,
    val stats: TaskWeekStats = TaskWeekStats(0, 0, 0, 0, 0),
    val nextTask: TaskItem? = null,
    val streakWeeks: Int = 0,
    val todo: List<TaskItem> = emptyList(),
    val done: List<TaskItem> = emptyList(),
    val history: List<TaskItem> = emptyList(),
    val historyNextCursor: String? = null,
    val members: List<TaskMember> = emptyList(),
    val currentUserId: String? = null,
    val busy: Boolean = false,
    val loaded: Boolean = false,
    val error: String? = null,
    val sessionExpired: Boolean = false,
) {
    val sortedTodo: List<TaskItem> get() = sortedTasks(todo, sort)
}

internal fun sortedTasks(tasks: List<TaskItem>, sort: TaskSort): List<TaskItem> = when (sort) {
    TaskSort.DUE_DATE -> tasks.sortedBy { it.dueAt }
    TaskSort.TITLE -> tasks.sortedBy { it.title.lowercase(AppText.locale) }
    TaskSort.ASSIGNEE -> tasks.sortedBy { it.assigneeName.lowercase(AppText.locale) }
}

internal fun formatWeekEyebrow(week: TaskWeekInfo?): String {
    if (week == null) return AppText.get(R.string.tasks_week_default)
    val range = runCatching {
        val start = LocalDate.parse(week.start)
        val end = LocalDate.parse(week.end)
        val endMonth = end.month.getDisplayName(TextStyle.SHORT, AppText.locale).uppercase(AppText.locale)
        if (start.month == end.month) {
            "${start.dayOfMonth} – ${end.dayOfMonth} $endMonth"
        } else {
            val startMonth = start.month.getDisplayName(TextStyle.SHORT, AppText.locale).uppercase(AppText.locale)
            "${start.dayOfMonth} $startMonth – ${end.dayOfMonth} $endMonth"
        }
    }.getOrNull()
    return if (range != null) AppText.get(R.string.tasks_week_range, week.number, range) else AppText.get(R.string.tasks_week, week.number)
}
