package fr.coloc.app.ui.widgets

import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetKind

internal data class WidgetPageUiState(val title: String, val rows: List<String>)

internal fun widgetPageUiState(kind: WidgetKind, card: WidgetContent): WidgetPageUiState {
    val title = when (kind) {
        WidgetKind.TASKS -> "Tâches"
        WidgetKind.NEXT -> "Prochaine tâche"
        WidgetKind.PRESENCE -> "Présence dans la coloc"
        else -> error("Page non prise en charge")
    }
    val rows = buildList {
        if (card.value.isNotEmpty() && kind != WidgetKind.PRESENCE)
            add(if (kind == WidgetKind.TASKS) "${card.value} à faire" else card.value)
        card.rows.forEach {
            val detail = when {
                kind != WidgetKind.PRESENCE -> it.detail
                it.detail == "home" -> "À la maison"
                it.detail == "work" -> "Au travail"
                else -> "Absent"
            }
            add(listOf(it.title, detail).filter(String::isNotBlank).joinToString(" · "))
        }
        if (card.note.isNotEmpty() && (kind != WidgetKind.PRESENCE || card.rows.isEmpty())) add(card.note)
    }
    return WidgetPageUiState(title, rows)
}
