package fr.coloc.app.data.repository

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.local.ColocDatabase
import fr.coloc.app.data.local.ShoppingItemEntity
import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.data.model.shoppingArticle
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.data.remote.api.CoursesApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.CustomSplitDto
import fr.coloc.app.data.remote.dto.ShareDto
import fr.coloc.app.data.remote.dto.ShoppingCheckoutInput
import fr.coloc.app.data.remote.dto.ShoppingCreateInput
import fr.coloc.app.data.remote.dto.ShoppingItemDto
import fr.coloc.app.data.remote.dto.ToFridgeInput
import java.io.IOException

internal class CoursesRepository(
    private val api: CoursesApi,
    private val me: MeApi,
    private val db: ColocDatabase? = null,
) {
    private var colocationId: String? = null
    private var myId: String? = null

    suspend fun load(): List<ShoppingArticle> {
        colocationId = null
        val colocation = me.activeColocation(db?.colocations())
            ?: throw IOException(AppText.get(R.string.join_for_shopping))
        myId = colocation.myUserId
        colocationId = colocation.id
        val entities = withLocalFallback(local = { db?.shopping()?.toBuy(colocation.id) }) {
            val items = mutableListOf<ShoppingItemDto>()
            val cursors = mutableSetOf<String>()
            var cursor: String? = null
            do {
                val page = apiCall { api.list(colocation.id, cursor = cursor) }.getOrThrow()
                items += page.items
                cursor = page.nextCursor?.takeIf { it.isNotBlank() }
                if (cursor != null && !cursors.add(cursor)) throw IOException(AppText.get(R.string.error_pagination))
            } while (cursor != null)
            items.distinctBy { it.id }.map { it.toEntity(colocation.id) }
                .also { db?.shopping()?.replaceAll(colocation.id, it) }
        }
        return entities.filter { it.status == TO_BUY }.map { it.toArticle() }
    }

    suspend fun add(name: String): ShoppingArticle {
        require(name.isNotBlank())
        return save(apiCall {
            api.add(checkNotNull(colocationId), ShoppingCreateInput(name.trim(), "1", "piece"))
        }.getOrThrow())
    }

    suspend fun addByBarcode(ean: String): ShoppingArticle {
        val product = apiCall { api.byBarcode(ean) }.getOrElse { error ->
            if (error is ApiException && error.status == 404) {
                throw ApiException(404, "unknown_barcode", AppText.get(R.string.error_unknown_barcode, ean))
            }
            throw error
        }
        return save(apiCall {
            api.add(checkNotNull(colocationId), ShoppingCreateInput(null, "1", product.defaultUnit, product.id))
        }.getOrThrow())
    }

    suspend fun toggle(article: ShoppingArticle): ShoppingArticle = save(apiCall {
        val id = checkNotNull(colocationId)
        if (article.checked) api.uncheck(id, article.id) else api.check(id, article.id)
    }.getOrThrow())

    suspend fun delete(id: String) {
        apiCall { api.delete(checkNotNull(colocationId), id) }.getOrThrow()
        db?.shopping()?.delete(listOf(id))
    }

    suspend fun toFridge(id: String) {
        apiCall { api.toFridge(checkNotNull(colocationId), id) }.getOrThrow()
        db?.shopping()?.delete(listOf(id))
    }

    suspend fun checkout(
        itemIds: List<String>,
        totalCents: Int,
        toFridgeIds: List<String> = emptyList(),
        personal: Boolean = false,
    ): List<String> {
        val cid = checkNotNull(colocationId)
        val owner = if (personal) myId ?: throw IOException(AppText.get(R.string.error_profile_missing)) else null
        val input = ShoppingCheckoutInput(
            itemIds, totalCents,
            toFridgeItemIds = toFridgeIds.takeIf { owner == null }?.ifEmpty { null },
            split = owner?.let { CustomSplitDto(listOf(ShareDto(it, totalCents))) },
        )
        val paid = apiCall { api.checkout(cid, input) }.getOrThrow().items.map { it.id }
        db?.shopping()?.delete(paid)
        if (owner != null) {
            for (id in toFridgeIds) apiCall { api.toFridge(cid, id, ToFridgeInput(owner)) }.getOrThrow()
        }
        return paid
    }

    private suspend fun save(item: ShoppingItemDto): ShoppingArticle {
        val entity = item.toEntity(checkNotNull(colocationId))
        db?.shopping()?.upsert(listOf(entity))
        return entity.toArticle()
    }

    private companion object {
        const val TO_BUY = "to_buy"
    }
}

private fun ShoppingItemDto.toEntity(colocationId: String) = ShoppingItemEntity(
    id = id,
    colocationId = colocationId,
    name = product.name,
    category = product.category,
    quantity = quantity,
    unit = unit,
    status = status,
    estimatedPriceCents = estimatedPriceCents,
    addedByName = addedBy.firstName,
    addedByAvatarUrl = addedBy.avatarUrl,
)

private fun ShoppingItemEntity.toArticle() =
    shoppingArticle(id, name, quantity, unit, category, addedByName, status, estimatedPriceCents, addedByAvatarUrl)
