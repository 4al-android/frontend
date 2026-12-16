package fr.coloc.app.data.model

import androidx.annotation.StringRes
import fr.coloc.app.AppText
import fr.coloc.app.R
import java.util.Locale

internal enum class Category(@StringRes val label: Int) {
    Fresh(R.string.category_fresh), Pantry(R.string.category_pantry), Frozen(R.string.category_frozen),
}

internal enum class Owner(val label: String, val initials: String) {
    Remy("Rémy", "RT"), Lea("Léa", "LM"), Racim("Racim", "RA"), Erwan("Erwan", "EL"),
}

internal fun initialsForName(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return "?"
    Owner.entries.find { it.label.equals(trimmed, ignoreCase = true) }?.let { return it.initials }
    val parts = trimmed.split(" ").filter { it.isNotBlank() }
    return if (parts.size >= 2) {
        "${parts[0].first()}${parts[1].first()}".uppercase(Locale.FRANCE)
    } else {
        trimmed.take(2).uppercase(Locale.FRANCE)
    }
}

private fun productInitial(name: String): String =
    if (name.isEmpty()) "?" else name.take(name.offsetByCodePoints(0, 1)).uppercase()

internal data class Product(
    val id: String,
    val name: String,
    val category: Category,
    val quantity: Int = 1,
    val owner: String? = null,
    val mine: Boolean = false,
    val expiresIn: Int? = null,
    val unit: String? = null,
    val amountPerUnit: Int = 1,
    val lowStockThreshold: Int = 0,
    val initial: String = productInitial(name),
) {
    constructor(
        id: Int,
        name: String,
        category: Category,
        quantity: Int = 1,
        owner: String? = null,
        mine: Boolean = false,
        expiresIn: Int? = null,
        unit: String? = null,
        amountPerUnit: Int = 1,
        lowStockThreshold: Int = 0,
        initial: String = productInitial(name),
    ) : this(id.toString(), name, category, quantity, owner, mine, expiresIn, unit, amountPerUnit, lowStockThreshold, initial)

    val active get() = quantity > 0
    val lowStock get() = active && quantity <= lowStockThreshold
    val amount get() = when {
        unit != null -> "${quantity * amountPerUnit} $unit"
        lowStock -> if (quantity == 1) AppText.get(R.string.product_left_one) else AppText.get(R.string.product_left_many, quantity)
        else -> "×$quantity"
    }
}

internal data class Contribution(
    val name: String,
    val initials: String,
    val done: Int,
    val total: Int,
    val member: Owner? = Owner.entries.find { it.label.equals(name, ignoreCase = true) },
    val photo: String? = null,
) {
    constructor(member: Owner, done: Int, total: Int) : this(member.label, member.initials, done, total, member)
}

internal data class Activity(
    val id: String = "",
    val type: String = "shopping_done",
    val authorName: String,
    val authorInitials: String,
    val title: String,
    val timeAgo: String,
    val place: String,
    val items: List<String>,
    val articles: Int,
    val totalCents: Int,
    val inFridge: Int,
    val thanks: Int,
    val thankedByInitials: List<String>,
    val thanked: Boolean = false,
    val author: Owner? = Owner.entries.find { it.label.equals(authorName, ignoreCase = true) },
    val authorPhoto: String? = null,
    val thankedByPhotos: List<String?> = emptyList(),
) {
    constructor(
        author: Owner,
        timeAgo: String,
        place: String,
        items: List<String>,
        articles: Int,
        totalCents: Int,
        inFridge: Int,
        thanks: Int,
        thankedBy: List<Owner>,
        thanked: Boolean = false,
    ) : this(
        id = "demo",
        type = "shopping_done",
        authorName = author.label,
        authorInitials = author.initials,
        title = AppText.get(R.string.activity_shopping_title, author.label),
        timeAgo = timeAgo,
        place = place,
        items = items,
        articles = articles,
        totalCents = totalCents,
        inFridge = inFridge,
        thanks = thanks,
        thankedByInitials = thankedBy.map { it.initials },
        thanked = thanked,
        author = author,
    )
}
