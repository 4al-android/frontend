package fr.coloc.app.domain.usecase

import fr.coloc.app.data.model.TaskBoard
import fr.coloc.app.data.model.TaskHistoryPage
import fr.coloc.app.data.model.TaskItem
import fr.coloc.app.data.model.TaskMember
import fr.coloc.app.data.model.TaskScope
import fr.coloc.app.data.repository.TasksRepository

internal class LoadTasksBoardUseCase(private val tasks: TasksRepository) {
    suspend operator fun invoke(scope: TaskScope, forceRefreshSession: Boolean = false): TaskBoard =
        tasks.loadBoard(scope, forceRefreshSession)
}

internal class LoadTaskMembersUseCase(private val tasks: TasksRepository) {
    suspend operator fun invoke(): List<TaskMember> = tasks.loadMembers()
    fun currentUserId(): String? = tasks.currentUserId
}

internal class LoadTaskHistoryUseCase(private val tasks: TasksRepository) {
    suspend operator fun invoke(cursor: String? = null): TaskHistoryPage = tasks.loadHistory(cursor)
}

internal class CreateTaskUseCase(private val tasks: TasksRepository) {
    suspend operator fun invoke(
        title: String,
        assignedTo: String,
        dueAt: String,
        estimatedMinutes: Int? = null,
    ): TaskItem = tasks.create(title, assignedTo, dueAt, estimatedMinutes)
}

internal class CompleteTaskUseCase(private val tasks: TasksRepository) {
    suspend operator fun invoke(id: String): Pair<TaskItem, Int> = tasks.complete(id)
}

internal class UndoTaskUseCase(private val tasks: TasksRepository) {
    suspend operator fun invoke(id: String): TaskItem = tasks.undo(id)
}

internal class DeleteTaskUseCase(private val tasks: TasksRepository) {
    suspend operator fun invoke(id: String) = tasks.delete(id)
}
