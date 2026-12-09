package fr.coloc.app.data.local

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetEntry
import fr.coloc.app.data.model.WidgetKind

internal fun widgetSample(kind: WidgetKind) = when (kind) {
    WidgetKind.SHOPPING -> WidgetContent("5", listOf("Liquide vaisselle", "Riz basmati", "Bananes", "Café moulu", "Sacs poubelle", "Lait").map { WidgetEntry(it, checked = it == "Lait") })
    WidgetKind.FRIDGE -> WidgetContent("24", listOf(WidgetEntry("Lait demi-écrémé", AppText.get(R.string.fridge_shared), AppText.get(R.string.tomorrow)), WidgetEntry("Yaourts nature", "Léa", AppText.get(R.string.days_short, 2)), WidgetEntry("Blancs de poulet", AppText.get(R.string.fridge_shared), AppText.get(R.string.days_short, 3))))
    WidgetKind.CHAT -> WidgetContent("2", listOf(WidgetEntry("Erwan","Liquide vaisselle et sacs poubelle stp","18:05", initials = "EL"), WidgetEntry("Léa","Je prends le pain en rentrant","18:11", initials = "LM")), heading = "Coloc Voltaire")
    WidgetKind.PRESENCE -> WidgetContent("2", listOf(WidgetEntry("Rémy", "home", "RT"), WidgetEntry("Racim", "home", "RA"), WidgetEntry("Erwan", "work", "EL"), WidgetEntry("Léa", "away", "LM")), "Erwan au travail · Léa absente")
    WidgetKind.EXPENSES -> WidgetContent("186,40 €", listOf(WidgetEntry("Novembre")), AppText.get(R.string.widget_balance, "+5,60 €"))
    WidgetKind.NEXT -> WidgetContent(AppText.get(R.string.task_due_tonight), listOf(WidgetEntry("Sortir les poubelles", badge = "20:00")))
    WidgetKind.TASKS -> WidgetContent("3", listOf(WidgetEntry("Poubelles","ce soir"),WidgetEntry("Salle de bain","jeu.")))
}
