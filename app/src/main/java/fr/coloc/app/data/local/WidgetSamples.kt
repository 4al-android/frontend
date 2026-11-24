package fr.coloc.app.data.local

import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetEntry
import fr.coloc.app.data.model.WidgetKind

internal fun widgetSample(kind: WidgetKind) = when (kind) {
    WidgetKind.NEARBY -> WidgetContent("3 colocs", listOf(WidgetEntry("4"), WidgetEntry("3"), WidgetEntry("5")), note = "1 chambre libre")
}
