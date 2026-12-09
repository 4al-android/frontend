package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.Activity
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.data.repository.ColocRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.StateFlow

internal class ObserveHomeUseCase(private val coloc: ColocRepository) {
    val userName: StateFlow<String> get() = coloc.userName
    val userInitials: StateFlow<String> get() = coloc.userInitials
    val userPhoto: StateFlow<String?> get() = coloc.userPhoto
    val greetingDate: StateFlow<LocalDate?> get() = coloc.greetingDate
    val weekStartDate: StateFlow<LocalDate?> get() = coloc.weekStartDate
    val tasksSummary: StateFlow<Pair<Int, Int>?> get() = coloc.tasksSummary
    val unreadMessages: StateFlow<Int> get() = coloc.unreadMessages
    val unreadNotifications: StateFlow<Int> get() = coloc.unreadNotifications
    val contributions: StateFlow<List<Contribution>> get() = coloc.contributions
    val feed: StateFlow<List<Activity>> get() = coloc.feed
}

internal class RefreshHomeUseCase(private val coloc: ColocRepository) {
    suspend operator fun invoke() {
        try {
            coloc.load()
        } catch (_: Exception) {}
    }
}

internal class LoadHomeFeedUseCase(private val coloc: ColocRepository) {
    suspend operator fun invoke() {
        try {
            coloc.loadFeed()
        } catch (_: Exception) {}
    }
}

internal class ToggleThanksUseCase(private val coloc: ColocRepository) {
    suspend operator fun invoke(eventId: String? = null) = coloc.toggleThanks(eventId)
}
