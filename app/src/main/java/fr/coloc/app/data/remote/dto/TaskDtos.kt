package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class WeekInfoDto(
    val label: String,
    val number: Int,
    val start: String,
    val end: String,
)

@Serializable
internal data class DoneTotalDto(
    val done: Long = 0,
    val total: Long = 0,
)

@Serializable
internal data class MineStatsDto(
    val done: Long = 0,
    val total: Long = 0,
    val percent: Int = 0,
)

@Serializable
internal data class WeekStatsDto(
    val mine: MineStatsDto,
    val all: DoneTotalDto,
)

@Serializable
internal data class TaskViewDto(
    val id: String,
    val title: String,
    val icon: String? = null,
    val dueAt: String,
    val dueLabel: String = "",
    val status: String,
    val completedAt: String? = null,
    val assignedTo: UserRefDto,
    val estimatedMinutes: Int? = null,
    val templateId: String? = null,
    val recurrence: String? = null,
    val dayOfWeek: Int? = null,
    val recurrenceLabel: String? = null,
    val thanksCount: Long = 0,
    val acknowledgedAt: String? = null,
    val version: Int = 1,
    val updatedAt: String = "",
)

@Serializable
internal data class TasksResponseDto(
    val week: WeekInfoDto,
    val stats: WeekStatsDto,
    val nextTask: TaskViewDto? = null,
    val streakWeeks: Int = 0,
    val todo: List<TaskViewDto> = emptyList(),
    val done: List<TaskViewDto> = emptyList(),
)

@Serializable
internal data class TaskHistoryPageDto(
    val items: List<TaskViewDto> = emptyList(),
    val nextCursor: String? = null,
)

@Serializable
internal data class TaskCreateInputDto(
    val title: String,
    val icon: String? = null,
    val assignedTo: String,
    val dueAt: String,
    val estimatedMinutes: Int? = null,
)

@Serializable
internal data class CompletedTaskDto(
    val id: String,
    val title: String,
    val icon: String? = null,
    val dueAt: String,
    val dueLabel: String = "",
    val status: String,
    val completedAt: String? = null,
    val assignedTo: UserRefDto,
    val estimatedMinutes: Int? = null,
    val templateId: String? = null,
    val recurrence: String? = null,
    val dayOfWeek: Int? = null,
    val recurrenceLabel: String? = null,
    val thanksCount: Long = 0,
    val acknowledgedAt: String? = null,
    val version: Int = 1,
    val updatedAt: String = "",
    val streakWeeks: Int = 0,
) {
    fun toTaskViewDto() = TaskViewDto(
        id = id,
        title = title,
        icon = icon,
        dueAt = dueAt,
        dueLabel = dueLabel,
        status = status,
        completedAt = completedAt,
        assignedTo = assignedTo,
        estimatedMinutes = estimatedMinutes,
        templateId = templateId,
        recurrence = recurrence,
        dayOfWeek = dayOfWeek,
        recurrenceLabel = recurrenceLabel,
        thanksCount = thanksCount,
        acknowledgedAt = acknowledgedAt,
        version = version,
        updatedAt = updatedAt,
    )
}
