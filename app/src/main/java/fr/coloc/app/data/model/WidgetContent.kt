package fr.coloc.app.data.model

import kotlinx.serialization.Serializable

@Serializable
internal data class WidgetEntry(val title: String)

@Serializable
internal data class WidgetContent(val value: String = "", val rows: List<WidgetEntry> = emptyList(), val note: String = "")

internal enum class WidgetKind { NEARBY }
