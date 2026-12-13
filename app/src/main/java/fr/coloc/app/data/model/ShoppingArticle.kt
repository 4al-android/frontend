package fr.coloc.app.data.model

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.remote.dto.ShoppingItemDto
import fr.coloc.app.data.repository.mediaUrl

internal data class ShoppingArticle(
    val id: String,
    val name: String,
    val detail: String,
    val category: String,
    val addedBy: String,
    val checked: Boolean = false,
    val estimatedPriceCents: Int? = null,
    val addedByPhoto: String? = null,
)

internal fun shoppingArticle(item: ShoppingItemDto): ShoppingArticle = shoppingArticle(
    id = item.id,
    name = item.product.name,
    quantity = item.quantity,
    unit = item.unit,
    category = item.product.category,
    addedBy = item.addedBy.firstName,
    status = item.status,
    estimatedPriceCents = item.estimatedPriceCents,
    addedByAvatarUrl = item.addedBy.avatarUrl,
)

internal fun shoppingArticle(
    id: String,
    name: String,
    quantity: String,
    unit: String,
    category: String,
    addedBy: String,
    status: String,
    estimatedPriceCents: Int?,
    addedByAvatarUrl: String?,
): ShoppingArticle {
    val unitLabel = when (val value = unit) {
        "piece" -> AppText.get(R.string.unit_piece)
        "pack" -> AppText.get(R.string.unit_pack)
        else -> value
    }
    return ShoppingArticle(
        id = id,
        name = name,
        detail = "$quantity $unitLabel",
        category = when (category) {
            "frais" -> AppText.get(R.string.shopping_category_fresh)
            "epicerie" -> AppText.get(R.string.shopping_category_pantry)
            "fruits_legumes" -> AppText.get(R.string.shopping_category_produce)
            "surgeles" -> AppText.get(R.string.shopping_category_frozen)
            "maison" -> AppText.get(R.string.shopping_category_home)
            else -> category.replace('_', ' ').replaceFirstChar { it.uppercase() }
        },
        addedBy = addedBy,
        checked = status == "bought",
        estimatedPriceCents = estimatedPriceCents,
        addedByPhoto = addedByAvatarUrl?.let(::mediaUrl),
    )
}
