package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.TaskScope
import fr.coloc.app.data.repository.ChatRepository
import fr.coloc.app.data.repository.ColocRepository
import fr.coloc.app.data.repository.ColocationRepository
import fr.coloc.app.data.repository.CoursesRepository
import fr.coloc.app.data.repository.FridgeRepository
import fr.coloc.app.data.repository.NotificationRepository
import fr.coloc.app.data.repository.TasksRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

internal class SyncOfflineDataUseCase(
    private val home: ColocRepository,
    private val fridge: FridgeRepository,
    private val courses: CoursesRepository,
    private val tasks: TasksRepository,
    private val colocation: ColocationRepository,
    private val chat: ChatRepository,
    private val notifications: NotificationRepository,
) {
    suspend operator fun invoke() = supervisorScope {
        val steps: List<suspend () -> Unit> = listOf(
            { home.load() },
            { fridge.load() },
            { courses.load() },
            { tasks.loadBoard(TaskScope.ALL) },
            { tasks.loadMembers() },
            { tasks.loadHistory() },
            { colocation.loadProfile() },
            { chat.sync() },
            { notifications.load() },
        )
        steps.forEach { step -> launch { runCatching { step() } } }
    }
}
