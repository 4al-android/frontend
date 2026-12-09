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
    val expenseId: String? = null,
)

@Serializable
internal data class ShoppingProductDto(val name: String, val category: String)

@Serializable
internal data class ShoppingUserDto(val firstName: String, val avatarUrl: String? = null)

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
    val itemIds: List<String>,
    val totalCents: Int,
    val toFridgeItemIds: List<String>? = null,
    val split: CustomSplitDto? = null,
)

@Serializable
internal data class CustomSplitDto(val custom: List<ShareDto>)

@Serializable
internal data class ShareDto(val userId: String, val shareCents: Int)

@Serializable
internal data class ToFridgeInput(val ownerId: String? = null)

@Serializable
internal data class ShoppingCheckoutResult(val expense: CheckoutExpenseDto, val items: List<ShoppingItemDto>)

@Serializable
internal data class CheckoutExpenseDto(val id: String, val amountCents: Int)

@Serializable
internal data class MeDto(val colocation: ActiveColocationDto? = null, val user: UserRefDto? = null)

@Serializable
internal data class ActiveColocationDto(val id: String, val name: String = "")
