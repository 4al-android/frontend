package fr.coloc.app.data.model

internal enum class NotificationType {
    Groceries,
    Expiry,
    Task,
    Message,
    LowStock,
    Welcome,
}

internal data class Notification(
    val id: Int,
    val type: NotificationType,
    val title: String,
    val body: String,
    val timeAgo: String,
    val author: Owner? = null,
    val read: Boolean = false,
)
