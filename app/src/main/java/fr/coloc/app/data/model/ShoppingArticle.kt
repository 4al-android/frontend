package fr.coloc.app.data.model

import org.json.JSONObject

internal data class ShoppingArticle(
    val id: String,
    val name: String,
    val detail: String,
    val category: String,
    val addedBy: String,
    val checked: Boolean = false,
)

internal fun shoppingArticle(json: JSONObject): ShoppingArticle {
    val product = json.getJSONObject("product")
    val category = product.getString("category")
    val unit = when (val value = json.getString("unit")) {
        "piece" -> "pièce(s)"
        "pack" -> "paquet(s)"
        else -> value
    }
    return ShoppingArticle(
        id = json.getString("id"),
        name = product.getString("name"),
        detail = "${json.getString("quantity")} $unit",
        category = when (category) {
            "frais" -> "Frais"
            "epicerie" -> "Épicerie"
            "fruits_legumes" -> "Fruits et légumes"
            "surgeles" -> "Surgelés"
            "maison" -> "Maison"
            else -> category.replace('_', ' ').replaceFirstChar { it.uppercase() }
        },
        addedBy = json.getJSONObject("added_by").getString("first_name"),
        checked = json.getString("status") == "bought",
    )
}
