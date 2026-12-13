package fr.coloc.app.ui.home

import fr.coloc.app.AppText
import fr.coloc.app.data.model.Activity
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.data.model.Owner
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.IsoFields

internal data class HomeUiState(
    val userName: String,
    val userInitials: String,
    val dateLabel: String,
    val weekNumber: Int,
    val unreadMessages: Int = 0,
    val unreadNotifications: Int = 0,
    val contributions: List<Contribution>,
    val tasksDone: Int,
    val tasksTotal: Int,
    val activity: Activity?,
    val feed: List<Activity> = listOfNotNull(activity),
    val userPhoto: String? = null,
) {
    val progress get() = if (tasksTotal <= 0) 0f else (tasksDone.toFloat() / tasksTotal).coerceIn(0f, 1f)
}

internal fun homeUiState(
    userName: String,
    userInitials: String,
    contributions: List<Contribution>,
    feed: List<Activity>,
    today: LocalDate,
    weekDate: LocalDate = today,
    tasksSummary: Pair<Int, Int>? = null,
    unreadMessages: Int = 0,
    unreadNotifications: Int = 0,
    userPhoto: String? = null,
) = HomeUiState(
    userPhoto = userPhoto,
    userName = userName,
    userInitials = userInitials,
    dateLabel = today.format(DateTimeFormatter.ofPattern("EEE d MMMM", AppText.locale)).uppercase(AppText.locale),
    weekNumber = weekDate.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR),
    unreadMessages = unreadMessages,
    unreadNotifications = unreadNotifications,
    contributions = contributions,
    tasksDone = tasksSummary?.first ?: contributions.sumOf { it.done },
    tasksTotal = tasksSummary?.second ?: contributions.sumOf { it.total },
    activity = feed.firstOrNull(),
    feed = feed,
)

internal fun homeUiState(
    user: Owner,
    contributions: List<Contribution>,
    activity: Activity,
    today: LocalDate,
) = homeUiState(
    userName = user.label,
    userInitials = user.initials,
    contributions = contributions,
    feed = listOf(activity),
    today = today,
)
