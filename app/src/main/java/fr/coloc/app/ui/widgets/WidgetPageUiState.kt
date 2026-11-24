package fr.coloc.app.ui.widgets

import fr.coloc.app.data.model.WidgetContent

internal data class WidgetPageUiState(val summary: String, val detail: String)

internal fun nearbyUiState(card: WidgetContent) = WidgetPageUiState(card.value, card.note)
