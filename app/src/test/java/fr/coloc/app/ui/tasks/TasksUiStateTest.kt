package fr.coloc.app.ui.tasks

import fr.coloc.app.data.model.TaskItem
import fr.coloc.app.data.model.TaskStatus
import fr.coloc.app.data.model.TaskWeekInfo
import fr.coloc.app.data.model.TaskWeekStats
import org.junit.Assert.assertEquals
import org.junit.Test

class TasksUiStateTest {
    @Test
    fun formatWeekEyebrowFormatsSameMonthAndCrossMonth() {
        assertEquals(
            "SEMAINE 45 · 3 – 9 NOV.",
            formatWeekEyebrow(TaskWeekInfo("2026-W45", 45, "2026-11-03", "2026-11-09")),
        )
        assertEquals(
            "SEMAINE 49 · 30 NOV. – 6 DÉC.",
            formatWeekEyebrow(TaskWeekInfo("2026-W49", 49, "2026-11-30", "2026-12-06")),
        )
        assertEquals("TÂCHES DE LA SEMAINE", formatWeekEyebrow(null))
    }

    @Test
    fun sortedTasksOrdersByDueDateTitleAndAssignee() {
        val tasks = listOf(
            TaskItem("1", "Vaisselle", dueAt = "2026-11-05T20:00:00Z", dueLabel = "Jeu.", status = TaskStatus.TODO, assigneeId = "u2", assigneeName = "Rémy"),
            TaskItem("2", "Aspirateur", dueAt = "2026-11-03T20:00:00Z", dueLabel = "Mar.", status = TaskStatus.TODO, assigneeId = "u1", assigneeName = "Alice"),
            TaskItem("3", "Poubelles", dueAt = "2026-11-04T20:00:00Z", dueLabel = "Mer.", status = TaskStatus.TODO, assigneeId = "u3", assigneeName = "Racim"),
        )
        assertEquals(listOf("2", "3", "1"), sortedTasks(tasks, TaskSort.DUE_DATE).map { it.id })
        assertEquals(listOf("2", "3", "1"), sortedTasks(tasks, TaskSort.TITLE).map { it.id })
        assertEquals(listOf("2", "3", "1"), sortedTasks(tasks, TaskSort.ASSIGNEE).map { it.id })
    }

    @Test
    fun allPercentComputesSafely() {
        assertEquals(0, TaskWeekStats(0, 0, 0, 0, 0).allPercent)
        assertEquals(70, TaskWeekStats(3, 4, 75, 7, 10).allPercent)
    }
}
