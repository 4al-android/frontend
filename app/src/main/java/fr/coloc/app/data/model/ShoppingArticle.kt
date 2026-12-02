package fr.coloc.app.data.model

import fr.coloc.app.data.remote.dto.ShoppingItemDto

internal data class ShoppingArticle(
    val id: String,
    val name: String,
    val detail: String,
    val category: String,
    val addedBy: String,
    val checked: Boolean = false,
    val estimatedPriceCents: Int? = null,
)

internal fun shoppingArticle(item: ShoppingItemDto): ShoppingArticle {
    val category = item.product.category
    val unit = when (val value = item.unit) {
        "piece" -> "pièce(s)"
        "pack" -> "paquet(s)"
        else -> value
    }
    return ShoppingArticle(
        id = item.id,
        name = item.product.name,
        detail = "${item.quantity} $unit",
        category = when (category) {
            "frais" -> "Frais"
            "epicerie" -> "Épicerie"
            "fruits_legumes" -> "Fruits et légumes"
            "surgeles" -> "Surgelés"
            "maison" -> "Maison"
            else -> category.replace('_', ' ').replaceFirstChar { it.uppercase() }
        },
        addedBy = item.addedBy.firstName,
        checked = item.status == "bought",
        estimatedPriceCents = item.estimatedPriceCents,
    )
}
