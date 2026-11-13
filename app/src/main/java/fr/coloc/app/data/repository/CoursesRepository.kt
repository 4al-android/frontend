package fr.coloc.app.data.repository

import fr.coloc.app.data.model.ShoppingArticle
import fr.coloc.app.data.model.shoppingArticle
import fr.coloc.app.data.remote.ApiClient
import java.io.IOException
import java.net.URLEncoder
import org.json.JSONObject

internal class CoursesRepository(private val api: ApiClient) {
    private var colocationId: String? = null

    suspend fun load(): List<ShoppingArticle> {
        colocationId = null
        val colocation = api.request("GET", "me").optJSONObject("colocation")
            ?: throw IOException("Rejoignez une colocation pour accéder aux courses.")
        colocationId = colocation.getString("id")
        val articles = mutableListOf<ShoppingArticle>()
        val cursors = mutableSetOf<String>()
        var cursor: String? = null
        do {
            val query = cursor?.let { "&cursor=${URLEncoder.encode(it, "UTF-8")}" }.orEmpty()
            val page = api.request("GET", "${itemsPath()}?limit=100$query")
            val items = page.getJSONArray("items")
            for (index in 0 until items.length()) {
                val item = items.getJSONObject(index)
                if (item.getString("status") != "cancelled") articles += shoppingArticle(item)
            }
            cursor = if (page.isNull("next_cursor")) null else page.getString("next_cursor").takeIf { it.isNotBlank() }
            if (cursor != null && !cursors.add(cursor)) throw IOException("Pagination du serveur invalide.")
        } while (cursor != null)
        return articles.distinctBy { it.id }
    }

    suspend fun add(name: String): ShoppingArticle {
        require(name.isNotBlank())
        return shoppingArticle(api.request("POST", itemsPath(), JSONObject()
            .put("name", name.trim()).put("quantity", "1").put("unit", "piece")))
    }

    suspend fun toggle(article: ShoppingArticle): ShoppingArticle = shoppingArticle(api.request(
        "POST", "${itemsPath()}/${article.id}/${if (article.checked) "uncheck" else "check"}",
        if (article.checked) null else JSONObject(),
    ))

    private fun itemsPath(): String = "colocations/${checkNotNull(colocationId)}/shopping/items"
}
