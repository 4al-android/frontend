package fr.coloc.app.data.repository

import fr.coloc.app.AppText
import fr.coloc.app.R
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
import fr.coloc.app.data.remote.dto.ToFridgeInput
import java.io.IOException

internal class CoursesRepository(private val api: CoursesApi, private val me: MeApi) {
    private var colocationId: String? = null
    private var myId: String? = null

    suspend fun load(): List<ShoppingArticle> {
        colocationId = null
        val profile = apiCall { me.getMe() }.getOrThrow()
        myId = profile.user?.id
        val colocation = profile.colocation
            ?: throw IOException(AppText.get(R.string.join_for_shopping))
        colocationId = colocation.id
        val articles = mutableListOf<ShoppingArticle>()
        val cursors = mutableSetOf<String>()
        var cursor: String? = null
        do {
            val page = apiCall { api.list(checkNotNull(colocationId), cursor = cursor) }.getOrThrow()
            for (item in page.items) {
                if (item.status == "to_buy") articles += shoppingArticle(item)
            }
            cursor = page.nextCursor?.takeIf { it.isNotBlank() }
            if (cursor != null && !cursors.add(cursor)) throw IOException(AppText.get(R.string.error_pagination))
        } while (cursor != null)
        return articles.distinctBy { it.id }
    }

    suspend fun add(name: String): ShoppingArticle {
        require(name.isNotBlank())
        return shoppingArticle(apiCall {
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
        return shoppingArticle(apiCall {
            api.add(checkNotNull(colocationId), ShoppingCreateInput(null, "1", product.defaultUnit, product.id))
        }.getOrThrow())
    }

    suspend fun toggle(article: ShoppingArticle): ShoppingArticle = shoppingArticle(apiCall {
        val id = checkNotNull(colocationId)
        if (article.checked) api.uncheck(id, article.id) else api.check(id, article.id)
    }.getOrThrow())

    suspend fun delete(id: String) {
        apiCall { api.delete(checkNotNull(colocationId), id) }.getOrThrow()
    }

    suspend fun toFridge(id: String) {
        apiCall { api.toFridge(checkNotNull(colocationId), id) }.getOrThrow()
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
        if (owner != null) {
            for (id in toFridgeIds) apiCall { api.toFridge(cid, id, ToFridgeInput(owner)) }.getOrThrow()
        }
        return paid
    }
}
