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

internal fun shoppingArticle(item: ShoppingItemDto): ShoppingArticle {
    val category = item.product.category
    val unit = when (val value = item.unit) {
        "piece" -> AppText.get(R.string.unit_piece)
        "pack" -> AppText.get(R.string.unit_pack)
        else -> value
    }
    return ShoppingArticle(
        id = item.id,
        name = item.product.name,
        detail = "${item.quantity} $unit",
        category = when (category) {
            "frais" -> AppText.get(R.string.shopping_category_fresh)
            "epicerie" -> AppText.get(R.string.shopping_category_pantry)
            "fruits_legumes" -> AppText.get(R.string.shopping_category_produce)
            "surgeles" -> AppText.get(R.string.shopping_category_frozen)
            "maison" -> AppText.get(R.string.shopping_category_home)
            else -> category.replace('_', ' ').replaceFirstChar { it.uppercase() }
        },
        addedBy = item.addedBy.firstName,
        checked = item.status == "bought",
        estimatedPriceCents = item.estimatedPriceCents,
        addedByPhoto = item.addedBy.avatarUrl?.let(::mediaUrl),
    )
}
