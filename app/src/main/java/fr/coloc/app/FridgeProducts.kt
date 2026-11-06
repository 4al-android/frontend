package fr.coloc.app

import androidx.compose.runtime.saveable.listSaver

internal enum class Category(val label: String) {
    Fresh("Frais"), Pantry("Épicerie"), Frozen("Surgelés"),
}

internal enum class Owner(val label: String, val initials: String) {
    Remy("Rémy", "RT"), Lea("Léa", "LM"), Racim("Racim", "RA"), Erwan("Erwan", "EL"),
}

internal data class Product(
    val id: Int,
    val name: String,
    val category: Category,
    val quantity: Int = 1,
    val owner: Owner? = null,
    val expiresIn: Int? = null,
    val unit: String? = null,
    val amountPerUnit: Int = 1,
    val lowStockThreshold: Int = 0,
    val initial: String = name.take(name.offsetByCodePoints(0, 1)).uppercase(),
) {
    val active get() = quantity > 0
    val lowStock get() = active && quantity <= lowStockThreshold
    val amount get() = when {
        unit != null -> "${quantity * amountPerUnit} $unit"
        lowStock -> if (quantity == 1) "1 restant" else "$quantity restants"
        else -> "×$quantity"
    }
}

internal val demoProducts = listOf(
    Product(1, "Œufs", Category.Fresh, quantity = 2, lowStockThreshold = 2),
    Product(2, "Beurre doux", Category.Fresh, unit = "g", amountPerUnit = 250),
    Product(3, "Pesto basilic", Category.Pantry, owner = Owner.Racim, unit = "pot", lowStockThreshold = 1),
    Product(4, "Tomates grappe", Category.Fresh, quantity = 6, owner = Owner.Erwan),
    Product(5, "Lait demi-écrémé", Category.Fresh, expiresIn = 1, unit = "L"),
    Product(6, "Yaourts nature", Category.Fresh, quantity = 4, owner = Owner.Lea, expiresIn = 2),
    Product(7, "Blancs de poulet", Category.Fresh, expiresIn = 3, unit = "g", amountPerUnit = 400, initial = "P"),
    Product(8, "Carottes", Category.Fresh, quantity = 5),
    Product(9, "Courgettes", Category.Fresh, quantity = 3),
    Product(10, "Pommes", Category.Fresh, quantity = 5, owner = Owner.Remy),
    Product(11, "Fromage frais", Category.Fresh, owner = Owner.Remy),
    Product(12, "Salade verte", Category.Fresh),
    Product(13, "Riz basmati", Category.Pantry),
    Product(14, "Pâtes", Category.Pantry, quantity = 2),
    Product(15, "Farine", Category.Pantry),
    Product(16, "Lentilles corail", Category.Pantry),
    Product(17, "Pois chiches", Category.Pantry, quantity = 2),
    Product(18, "Sauce tomate", Category.Pantry, quantity = 2),
    Product(19, "Huile d’olive", Category.Pantry),
    Product(20, "Petits pois", Category.Frozen),
    Product(21, "Épinards", Category.Frozen),
    Product(22, "Myrtilles", Category.Frozen, owner = Owner.Remy),
    Product(23, "Frites", Category.Frozen),
    Product(24, "Filets de cabillaud", Category.Frozen),
)

internal val FridgeProductsSaver = listSaver<List<Product>, Any>(
    save = { products ->
        products.flatMap { listOf(it.id, it.name, it.quantity) }
    },
    restore = { saved ->
        saved.chunked(3).map { (id, name, quantity) ->
            val product = demoProducts.firstOrNull { it.id == id }
                ?: Product(id as Int, name as String, Category.Pantry)
            product.copy(quantity = quantity as Int)
        }
    },
)
