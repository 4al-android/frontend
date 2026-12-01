package fr.coloc.app.data.model

import fr.coloc.app.data.remote.dto.TaskViewDto
import fr.coloc.app.data.remote.dto.TasksResponseDto
import java.time.Duration
import java.time.Instant

internal enum class TaskStatus {
    TODO,
    DONE,
    SKIPPED,
    OVERDUE,
}

internal enum class TaskScope(val apiValue: String) {
    MINE("mine"),
    ALL("all"),
}

internal data class TaskMember(
    val id: String,
    val firstName: String,
)

internal data class TaskItem(
    val id: String,
    val title: String,
    val icon: String? = null,
    val dueAt: String,
    val dueLabel: String,
    val status: TaskStatus,
    val completedAt: String? = null,
    val assigneeId: String,
    val assigneeName: String,
    val estimatedMinutes: Int? = null,
    val recurrenceLabel: String? = null,
    val canUndo: Boolean = false,
)

internal data class TaskWeekInfo(
    val label: String,
    val number: Int,
    val start: String,
    val end: String,
)

internal data class TaskWeekStats(
    val myDone: Int,
    val myTotal: Int,
    val myPercent: Int,
    val allDone: Int,
    val allTotal: Int,
) {
    val allPercent: Int
        get() = if (allTotal == 0) 0 else ((allDone * 100f) / allTotal).toInt().coerceIn(0, 100)
}

internal data class TaskBoard(
    val week: TaskWeekInfo,
    val stats: TaskWeekStats,
    val nextTask: TaskItem?,
    val streakWeeks: Int,
    val todo: List<TaskItem>,
    val done: List<TaskItem>,
)

internal data class TaskHistoryPage(
    val items: List<TaskItem>,
    val nextCursor: String?,
)

internal fun taskStatusFromApi(raw: String): TaskStatus = when (raw.lowercase()) {
    "done" -> TaskStatus.DONE
    "skipped" -> TaskStatus.SKIPPED
    "overdue" -> TaskStatus.OVERDUE
    else -> TaskStatus.TODO
}

internal fun taskItem(dto: TaskViewDto, now: Instant = Instant.now()): TaskItem {
    val status = taskStatusFromApi(dto.status)
    val canUndo = status == TaskStatus.DONE && dto.completedAt?.let { stamp ->
        runCatching {
            val completed = Instant.parse(stamp)
            Duration.between(completed, now) < Duration.ofHours(24)
        }.getOrDefault(false)
    } ?: false
    return TaskItem(
        id = dto.id,
        title = dto.title,
        icon = dto.icon,
        dueAt = dto.dueAt,
        dueLabel = dto.dueLabel,
        status = status,
        completedAt = dto.completedAt,
        assigneeId = dto.assignedTo.id,
        assigneeName = dto.assignedTo.firstName,
        estimatedMinutes = dto.estimatedMinutes,
        recurrenceLabel = dto.recurrenceLabel,
        canUndo = canUndo,
    )
}

internal fun taskBoard(dto: TasksResponseDto, now: Instant = Instant.now()): TaskBoard = TaskBoard(
    week = TaskWeekInfo(
        label = dto.week.label,
        number = dto.week.number,
        start = dto.week.start,
        end = dto.week.end,
    ),
    stats = TaskWeekStats(
        myDone = dto.stats.mine.done.toInt(),
        myTotal = dto.stats.mine.total.toInt(),
        myPercent = dto.stats.mine.percent.coerceIn(0, 100),
        allDone = dto.stats.all.done.toInt(),
        allTotal = dto.stats.all.total.toInt(),
    ),
    nextTask = dto.nextTask?.let { taskItem(it, now) },
    streakWeeks = dto.streakWeeks,
    todo = dto.todo.map { taskItem(it, now) },
    done = dto.done.map { taskItem(it, now) },
)
