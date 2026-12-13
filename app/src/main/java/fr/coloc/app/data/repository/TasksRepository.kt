package fr.coloc.app.data.repository

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.local.ColocDatabase
import fr.coloc.app.data.local.TaskEntity
import fr.coloc.app.data.model.TaskBoard
import fr.coloc.app.data.model.TaskHistoryPage
import fr.coloc.app.data.model.TaskItem
import fr.coloc.app.data.model.TaskMember
import fr.coloc.app.data.model.TaskScope
import fr.coloc.app.data.model.TaskStatus
import fr.coloc.app.data.model.TaskWeekInfo
import fr.coloc.app.data.model.TaskWeekStats
import fr.coloc.app.data.model.taskBoard
import fr.coloc.app.data.model.taskItem
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.api.TasksApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.TaskCreateInputDto
import fr.coloc.app.data.remote.dto.TaskViewDto
import fr.coloc.app.data.remote.dto.UserRefDto
import java.io.IOException
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.IsoFields
import java.time.temporal.TemporalAdjusters

internal class TasksRepository(
    private val api: TasksApi,
    private val me: MeApi,
    private val colocationApi: ColocationApi,
    private val db: ColocDatabase? = null,
    private val today: () -> LocalDate = LocalDate::now,
) {
    private var colocationId: String? = null
    var currentUserId: String? = null
        private set

    private suspend fun ensureColocationId(): String {
        colocationId?.let { return it }
        val colocation = me.activeColocation(db?.colocations())
            ?: throw IOException(AppText.get(R.string.join_for_tasks))
        currentUserId = colocation.myUserId
        colocationId = colocation.id
        return colocation.id
    }

    suspend fun loadBoard(scope: TaskScope, forceRefreshSession: Boolean = false): TaskBoard {
        if (forceRefreshSession) colocationId = null
        val cid = ensureColocationId()
        return withLocalFallback(local = { db?.let { offlineBoard(cid, scope) } }) {
            val response = apiCall { api.list(cid, scope = scope.apiValue) }.getOrThrow()
            val entities = (response.todo + response.done + listOfNotNull(response.nextTask))
                .distinctBy { it.id }.map { it.toEntity(cid) }
            val end = runCatching { LocalDate.parse(response.week.end).plusDays(1).toString() }.getOrNull()
            if (scope == TaskScope.ALL && end != null) {
                db?.tasks()?.replaceBetween(cid, response.week.start, end, entities)
            } else {
                db?.tasks()?.upsert(entities)
            }
            taskBoard(response)
        }
    }

    suspend fun loadMembers(): List<TaskMember> {
        val cid = ensureColocationId()
        val members = withLocalFallback(local = { db?.colocations()?.members(cid)?.takeIf { it.isNotEmpty() } }) {
            apiCall { colocationApi.members(cid) }.getOrThrow()
                .map { it.toEntity(cid) }
                .also { db?.colocations()?.replaceMembers(cid, it) }
        }
        return members.map { TaskMember(id = it.userId, firstName = it.firstName) }
    }

    suspend fun loadHistory(cursor: String? = null): TaskHistoryPage {
        val cid = ensureColocationId()
        return withLocalFallback(local = { if (cursor == null) localHistory(cid) else null }) {
            val page = apiCall { api.history(cid, cursor = cursor) }.getOrThrow()
            db?.tasks()?.upsert(page.items.map { it.toEntity(cid) })
            TaskHistoryPage(
                items = page.items.map { taskItem(it) },
                nextCursor = page.nextCursor?.takeIf { it.isNotBlank() },
            )
        }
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
        return save(cid, created)
    }

    suspend fun complete(id: String): Pair<TaskItem, Int> {
        val cid = ensureColocationId()
        val result = apiCall { api.complete(cid, id) }.getOrThrow()
        return save(cid, result.toTaskViewDto()) to result.streakWeeks
    }

    suspend fun undo(id: String): TaskItem {
        val cid = ensureColocationId()
        return save(cid, apiCall { api.undo(cid, id) }.getOrThrow())
    }

    suspend fun delete(id: String) {
        val cid = ensureColocationId()
        apiCall { api.delete(cid, id) }.getOrThrow()
        db?.tasks()?.delete(id)
    }

    private suspend fun save(colocationId: String, task: TaskViewDto): TaskItem {
        db?.tasks()?.upsert(listOf(task.toEntity(colocationId)))
        return taskItem(task)
    }

    private suspend fun localHistory(colocationId: String): TaskHistoryPage? =
        db?.tasks()?.history(colocationId)?.let { tasks -> TaskHistoryPage(tasks.map { taskItem(it.toDto()) }, null) }

    private suspend fun offlineBoard(colocationId: String, scope: TaskScope): TaskBoard {
        val monday = today().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val sunday = monday.plusDays(6)
        val entities = db?.tasks()?.between(colocationId, monday.toString(), monday.plusDays(7).toString()).orEmpty()
        val all = entities.map { taskItem(it.toDto()) }
        val mine = all.filter { it.assigneeId == currentUserId }
        val shown = if (scope == TaskScope.MINE) mine else all
        val todo = shown.filter { it.status == TaskStatus.TODO || it.status == TaskStatus.OVERDUE }
        val myDone = mine.count { it.status == TaskStatus.DONE }
        return TaskBoard(
            week = TaskWeekInfo(
                label = "",
                number = monday.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR),
                start = monday.toString(),
                end = sunday.toString(),
            ),
            stats = TaskWeekStats(
                myDone = myDone,
                myTotal = mine.size,
                myPercent = if (mine.isEmpty()) 0 else myDone * 100 / mine.size,
                allDone = all.count { it.status == TaskStatus.DONE },
                allTotal = all.size,
            ),
            nextTask = todo.firstOrNull(),
            streakWeeks = 0,
            todo = todo,
            done = shown.filter { it.status == TaskStatus.DONE || it.status == TaskStatus.SKIPPED },
        )
    }
}

private fun TaskViewDto.toEntity(colocationId: String) = TaskEntity(
    id = id,
    colocationId = colocationId,
    title = title,
    icon = icon,
    dueAt = dueAt,
    dueLabel = dueLabel,
    status = status,
    completedAt = completedAt,
    assigneeId = assignedTo.id,
    assigneeName = assignedTo.firstName,
    estimatedMinutes = estimatedMinutes,
    recurrenceLabel = recurrenceLabel,
)

private fun TaskEntity.toDto() = TaskViewDto(
    id = id,
    title = title,
    icon = icon,
    dueAt = dueAt,
    dueLabel = dueLabel,
    status = status,
    completedAt = completedAt,
    assignedTo = UserRefDto(assigneeId, assigneeName),
    estimatedMinutes = estimatedMinutes,
    recurrenceLabel = recurrenceLabel,
)
