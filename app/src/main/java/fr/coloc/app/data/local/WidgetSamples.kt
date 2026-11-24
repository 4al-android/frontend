package fr.coloc.app.data.local

import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetEntry
import fr.coloc.app.data.model.WidgetKind

internal fun widgetSample(kind: WidgetKind) = when (kind) {
    WidgetKind.SHOPPING -> WidgetContent("5", listOf("Liquide vaisselle", "Riz basmati", "Bananes", "Café moulu", "Sacs poubelle", "Lait").map { WidgetEntry(it, checked = it == "Lait") })
    WidgetKind.FRIDGE -> WidgetContent("24", listOf(WidgetEntry("Lait demi-écrémé","Commun","Demain"), WidgetEntry("Yaourts nature","Léa","2 j"), WidgetEntry("Blancs de poulet","Commun","3 j")))
    WidgetKind.CHAT -> WidgetContent("2", listOf(WidgetEntry("Erwan","Liquide vaisselle et sacs poubelle stp","18:05", initials = "EL"), WidgetEntry("Léa","Je prends le pain en rentrant","18:11", initials = "LM")), heading = "Coloc Voltaire")
    WidgetKind.PRESENCE -> WidgetContent("2", listOf(WidgetEntry("Rémy", "home", "RT"), WidgetEntry("Racim", "home", "RA"), WidgetEntry("Erwan", "work", "EL"), WidgetEntry("Léa", "away", "LM")), "Erwan au travail · Léa absente")
    WidgetKind.EXPENSES -> WidgetContent("186,40 €", listOf(WidgetEntry("Novembre")), "Ton solde +5,60 €")
    WidgetKind.NEXT -> WidgetContent("Ce soir", listOf(WidgetEntry("Sortir les poubelles", badge = "20:00")))
    WidgetKind.TASKS -> WidgetContent("3", listOf(WidgetEntry("Poubelles","ce soir"),WidgetEntry("Salle de bain","jeu.")))
}
