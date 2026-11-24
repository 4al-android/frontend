package fr.coloc.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class FridgePageDto(
    val items: List<FridgeItemDto>,
    val nextCursor: String? = null,
)

@Serializable
internal data class FridgeItemDto(
    val id: String,
    val product: FridgeProductDto,
    val quantity: String,
    val unit: String,
    val owner: FridgeUserRefDto? = null,
    val expiresOn: String? = null,
    val daysLeft: Int? = null,
    val lowStock: Boolean = false,
    val consumedAt: String? = null,
    val version: Int = 1,
)

@Serializable
internal data class FridgeProductDto(
    val id: String? = null,
    val name: String,
    val category: String,
    val barcode: String? = null,
)

@Serializable
internal data class FridgeUserRefDto(
    val id: String,
    val firstName: String,
    val avatarUrl: String? = null,
)

@Serializable
internal data class FridgeSummaryDto(
    val productsCount: Long = 0,
    val expiringCount: Long = 0,
    val toRebuyCount: Long = 0,
    val alertsCount: Long = 0,
    val byCategory: List<FridgeCategoryCountDto> = emptyList(),
)

@Serializable
internal data class FridgeCategoryCountDto(
    val category: String,
    val count: Long = 0,
)

@Serializable
internal data class FridgeCreateInputDto(
    val productId: String? = null,
    val product: NewProductInputDto? = null,
    val quantity: String,
    val unit: String,
    val ownerId: String? = null,
    val expiresOn: String? = null,
    val lowStockThreshold: String? = null,
)

@Serializable
internal data class NewProductInputDto(
    val name: String,
    val category: String,
    val barcode: String? = null,
)

@Serializable
internal data class AdjustInputDto(
    val delta: Int,
)

@Serializable
internal data class FridgePatchInputDto(
    val quantity: String? = null,
    val unit: String? = null,
    val ownerId: String? = null,
    val expiresOn: String? = null,
    val lowStockThreshold: String? = null,
    val version: Int,
)
