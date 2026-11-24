package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable internal data class TasksWidgetDto(val todoCount: Int = 0, val next: List<WidgetTaskDto> = emptyList())
@Serializable internal data class WidgetTaskDto(val id: String, val title: String, val dueLabel: String)
@Serializable internal data class PresenceWidgetDto(val home: List<PresenceMemberDto> = emptyList(), val away: List<PresenceMemberDto> = emptyList(), val summaryLabel: String = "")
@Serializable internal data class PresenceMemberDto(val userId: String, val firstName: String, val presence: String)
@Serializable internal data class ShoppingWidgetDto(val toBuyCount: Int = 0, val items: List<WidgetShoppingItemDto> = emptyList())
@Serializable internal data class WidgetShoppingItemDto(val id: String, val name: String, val status: String)
@Serializable internal data class MessagesWidgetDto(val unreadCount: Int = 0, val last: List<WidgetMessageDto> = emptyList())
@Serializable internal data class WidgetMessageDto(val id: String, val sender: WidgetSenderDto? = null, val excerpt: String, val createdAt: String? = null)
@Serializable internal data class WidgetSenderDto(val firstName: String)
@Serializable internal data class FridgeWidgetDto(val productsCount: Int = 0, val expiring: List<WidgetFridgeItemDto> = emptyList())
@Serializable internal data class WidgetFridgeItemDto(val id: String, val name: String, val ownerLabel: String, val daysLeft: Int? = null)
@Serializable internal data class ExpensesWidgetDto(val month: String, val totalCents: Long, val myBalanceCents: Long, val currency: String)

@Serializable internal data class NextTaskWidgetDto(val task: WidgetTaskDto? = null)
@Serializable internal data class WidgetMapDetail(val publicLocation: WidgetPosition? = null, val location: WidgetPosition? = null)
@Serializable internal data class WidgetPosition(val latitude: Double, val longitude: Double)
@Serializable internal data class NearbyWidgetDto(val colocationsCount: Int, val roomsAvailableCount: Int)
