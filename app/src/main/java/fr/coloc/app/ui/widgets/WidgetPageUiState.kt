package fr.coloc.app.ui.widgets

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetKind

internal data class WidgetPageUiState(val title: String, val rows: List<String>)

internal fun widgetPageUiState(kind: WidgetKind, card: WidgetContent): WidgetPageUiState {
    val title = when (kind) {
        WidgetKind.TASKS -> AppText.get(R.string.widget_tasks)
        WidgetKind.NEXT -> AppText.get(R.string.widget_next)
        WidgetKind.PRESENCE -> AppText.get(R.string.widget_presence_page)
        else -> error("Page non prise en charge")
    }
    val rows = buildList {
        if (card.value.isNotEmpty() && kind != WidgetKind.PRESENCE)
            add(if (kind == WidgetKind.TASKS) AppText.get(R.string.widget_to_do, card.value) else card.value)
        card.rows.forEach {
            val detail = when {
                kind != WidgetKind.PRESENCE -> it.detail
                it.detail == "home" -> AppText.get(R.string.at_home)
                it.detail == "work" -> AppText.get(R.string.at_work)
                else -> AppText.get(R.string.away)
            }
            add(listOf(it.title, detail).filter(String::isNotBlank).joinToString(" · "))
        }
        if (card.note.isNotEmpty() && (kind != WidgetKind.PRESENCE || card.rows.isEmpty())) add(card.note)
    }
    return WidgetPageUiState(title, rows)
}
