package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class ShoppingListDto(val items: List<ShoppingItemDto>, val nextCursor: String? = null)

@Serializable
internal data class ShoppingItemDto(
    val id: String,
    val product: ShoppingProductDto,
    val quantity: String,
    val unit: String,
    val addedBy: ShoppingUserDto,
    val status: String,
    val estimatedPriceCents: Int? = null,
)

@Serializable
internal data class ShoppingProductDto(val name: String, val category: String)

@Serializable
internal data class ShoppingUserDto(val firstName: String)

@Serializable
internal data class ShoppingCreateInput(
    val name: String?,
    val quantity: String,
    val unit: String,
    val productId: String? = null,
)

@Serializable
internal data class ProductDto(val id: String, val name: String, val defaultUnit: String)

@Serializable
internal data class ShoppingCheckoutInput(
    val store: String? = null,
    val totalCents: Long = 0,
    val itemIds: List<String> = emptyList(),
)

@Serializable
internal data class ShoppingCheckoutResult(
    val expenseId: String? = null,
    val fridgeItemsCount: Int = 0,
)

@Serializable
internal data class MeDto(val colocation: ActiveColocationDto? = null, val user: UserRefDto? = null)

@Serializable
internal data class ActiveColocationDto(val id: String, val name: String = "")
