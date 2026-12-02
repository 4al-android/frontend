package fr.coloc.app.data.repository

import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.data.model.shoppingArticle
import fr.coloc.app.data.remote.ApiException
import fr.coloc.app.data.remote.api.CoursesApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.ShoppingCheckoutInput
import fr.coloc.app.data.remote.dto.ShoppingCreateInput
import java.io.IOException

internal class CoursesRepository(private val api: CoursesApi, private val me: MeApi) {
    private var colocationId: String? = null

    suspend fun load(): List<ShoppingArticle> {
        colocationId = null
        val colocation = apiCall { me.getMe() }.getOrThrow().colocation
            ?: throw IOException("Rejoignez une colocation pour accéder aux courses.")
        colocationId = colocation.id
        val articles = mutableListOf<ShoppingArticle>()
        val cursors = mutableSetOf<String>()
        var cursor: String? = null
        do {
            val page = apiCall { api.list(checkNotNull(colocationId), cursor = cursor) }.getOrThrow()
            for (item in page.items) {
                if (item.status != "cancelled" && item.expenseId == null) articles += shoppingArticle(item)
            }
            cursor = page.nextCursor?.takeIf { it.isNotBlank() }
            if (cursor != null && !cursors.add(cursor)) throw IOException("Pagination du serveur invalide.")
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
                throw ApiException(404, "unknown_barcode", "Aucun produit trouvé pour le code $ean.")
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

    suspend fun checkout(itemIds: List<String>, totalCents: Int, toFridgeIds: List<String> = emptyList()): List<String> =
        apiCall {
            api.checkout(checkNotNull(colocationId), ShoppingCheckoutInput(itemIds, totalCents, toFridgeIds.ifEmpty { null }))
        }.getOrThrow().items.map { it.id }
}
