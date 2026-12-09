package fr.coloc.app.data.repository

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.TaskBoard
import fr.coloc.app.data.model.TaskHistoryPage
import fr.coloc.app.data.model.TaskItem
import fr.coloc.app.data.model.TaskMember
import fr.coloc.app.data.model.TaskScope
import fr.coloc.app.data.model.taskBoard
import fr.coloc.app.data.model.taskItem
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.api.TasksApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.TaskCreateInputDto
import java.io.IOException

internal class TasksRepository(
    private val api: TasksApi,
    private val me: MeApi,
    private val colocationApi: ColocationApi,
) {
    private var colocationId: String? = null
    var currentUserId: String? = null
        private set

    private suspend fun ensureColocationId(): String {
        colocationId?.let { return it }
        val meData = apiCall { me.getMe() }.getOrThrow()
        currentUserId = meData.user?.id
        val cid = meData.colocation?.id
            ?: throw IOException(AppText.get(R.string.join_for_tasks))
        colocationId = cid
        return cid
    }

    suspend fun loadBoard(scope: TaskScope, forceRefreshSession: Boolean = false): TaskBoard {
        if (forceRefreshSession) colocationId = null
        val cid = ensureColocationId()
        val response = apiCall { api.list(cid, scope = scope.apiValue) }.getOrThrow()
        return taskBoard(response)
    }

    suspend fun loadMembers(): List<TaskMember> {
        val cid = ensureColocationId()
        return apiCall { colocationApi.members(cid) }.getOrThrow().map {
            TaskMember(id = it.userId, firstName = it.firstName)
        }
    }

    suspend fun loadHistory(cursor: String? = null): TaskHistoryPage {
        val cid = ensureColocationId()
        val page = apiCall { api.history(cid, cursor = cursor) }.getOrThrow()
        return TaskHistoryPage(
            items = page.items.map { taskItem(it) },
            nextCursor = page.nextCursor?.takeIf { it.isNotBlank() },
        )
    }

    suspend fun create(
        title: String,
        assignedTo: String,
        dueAt: String,
        estimatedMinutes: Int? = null,
    ): TaskItem {
        require(title.isNotBlank())
        val cid = ensureColocationId()
        val created = apiCall {
            api.create(
                cid,
                TaskCreateInputDto(
                    title = title.trim(),
                    assignedTo = assignedTo,
                    dueAt = dueAt,
                    estimatedMinutes = estimatedMinutes,
                ),
            )
        }.getOrThrow()
        return taskItem(created)
    }

    suspend fun complete(id: String): Pair<TaskItem, Int> {
        val cid = ensureColocationId()
        val result = apiCall { api.complete(cid, id) }.getOrThrow()
        return taskItem(result.toTaskViewDto()) to result.streakWeeks
    }

    suspend fun undo(id: String): TaskItem {
        val cid = ensureColocationId()
        return taskItem(apiCall { api.undo(cid, id) }.getOrThrow())
    }

    suspend fun delete(id: String) {
        val cid = ensureColocationId()
        apiCall { api.delete(cid, id) }.getOrThrow()
    }
}
