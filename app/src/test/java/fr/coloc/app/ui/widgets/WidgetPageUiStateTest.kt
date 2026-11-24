package fr.coloc.app.ui.widgets

import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetEntry
import fr.coloc.app.data.model.WidgetKind
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetPageUiStateTest {
    @Test fun taskCountIsIndependentOfTheTwoUpcomingTasks() {
        val state = widgetPageUiState(WidgetKind.TASKS, WidgetContent("5", listOf(
            WidgetEntry("Ranger", "Demain"), WidgetEntry("Arroser"))))
        assertEquals(listOf("5 à faire", "Ranger · Demain", "Arroser"), state.rows)
    }

    @Test fun presenceListsEachMemberOnce() {
        val state = widgetPageUiState(WidgetKind.PRESENCE, WidgetContent("1", listOf(
            WidgetEntry("Léa", "home"), WidgetEntry("Rémy", "away")), "Léa à la maison"))
        assertEquals(listOf("Léa · À la maison", "Rémy · Absent"), state.rows)
    }
}
