package fr.coloc.app.data.model

internal data class WidgetEntry(val title: String, val detail: String = "", val badge: String = "", val checked: Boolean = false, val initials: String = "")

internal data class WidgetContent(val value: String = "", val rows: List<WidgetEntry> = emptyList(), val note: String = "", val heading: String = "")

internal enum class WidgetKind { TASKS, NEXT, PRESENCE, SHOPPING, CHAT, FRIDGE, EXPENSES }
