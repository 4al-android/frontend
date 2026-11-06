package fr.coloc.app.data.model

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

internal data class Contribution(val member: Owner, val done: Int, val total: Int)

internal data class Activity(
    val author: Owner,
    val timeAgo: String,
    val place: String,
    val items: List<String>,
    val articles: Int,
    val totalCents: Int,
    val inFridge: Int,
    val thanks: Int,
    val thankedBy: List<Owner>,
    val thanked: Boolean = false,
)
