package fr.coloc.app.data.repository

import fr.coloc.app.data.local.ColocDatabase
import fr.coloc.app.data.local.FridgeItemEntity
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.local.demoProducts
import fr.coloc.app.data.model.Category
import fr.coloc.app.data.model.Product
import fr.coloc.app.data.remote.api.FridgeApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.apiCall
import fr.coloc.app.data.remote.dto.AdjustInputDto
import fr.coloc.app.data.remote.dto.FridgeCreateInputDto
import fr.coloc.app.data.remote.dto.FridgeItemDto
import fr.coloc.app.data.remote.dto.NewProductInputDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class FridgeRepository(
    private val api: FridgeApi? = null,
    private val me: MeApi? = null,
    private val tokens: TokenStore? = null,
    initial: List<Product> = demoProducts,
    private val db: ColocDatabase? = null,
) {
    private val hasLiveBackend = api != null && me != null && tokens != null
    private val _products = MutableStateFlow(if (hasLiveBackend) emptyList() else initial)
    val products: StateFlow<List<Product>> = _products.asStateFlow()
    private var colocationId: String? = null
    private var myId: String? = null
    private var loadedSession = tokens?.session?.value

    suspend fun load(): List<Product> {
        val session = tokens?.session?.value
        if (session != loadedSession) {
            loadedSession = session
            colocationId = null
            myId = null
            _products.value = emptyList()
        }
        if (tokens?.hasOfflineSession == true && api != null && me != null) {
            val colocation = runCatching { me?.activeColocation(db?.colocations()) }.getOrNull()
            if (colocation != null) {
                colocationId = colocation.id
                myId = colocation.myUserId
                val entities = withLocalFallback(local = { db?.fridge()?.items(colocation.id) }) {
                    val items = mutableListOf<FridgeItemDto>()
                    var cursor: String? = null
                    do {
                        val page = apiCall { api.items(colocation.id, cursor = cursor) }.getOrThrow()
                        items.addAll(page.items.filter { it.consumedAt == null })
                        cursor = page.nextCursor?.takeIf { it.isNotBlank() }
                    } while (cursor != null)
                    items.map { it.toEntity(colocation.id) }.also { db?.fridge()?.replaceAll(colocation.id, it) }
                }
                val mapped = entities.map { it.toProduct(myId) }
                _products.value = mapped
                return mapped
            }
        }
        return _products.value
    }

    suspend fun setQuantity(id: String, quantity: Int) {
        if (tokens?.isOfflineOnly == true) return
        val current = _products.value.find { it.id == id }
        val oldQty = current?.quantity ?: 0
        val targetQty = quantity.coerceAtLeast(0)
        val delta = targetQty - oldQty
        _products.update { products ->
            products.map { if (it.id == id) it.copy(quantity = targetQty) else it }
        }
        val cid = colocationId
        if (tokens?.isLoggedIn == true && api != null && cid != null) {
            try {
                if (targetQty <= 0) {
                    apiCall { api.consume(cid, id) }.onSuccess { db?.fridge()?.delete(id) }
                } else if (delta != 0) {
                    apiCall { api.adjust(cid, id, AdjustInputDto(delta)) }.onSuccess { db?.fridge()?.setQuantity(id, targetQty) }
                }
            } catch (_: Exception) {}
        }
    }

    suspend fun setQuantity(id: Int, quantity: Int) = setQuantity(id.toString(), quantity)

    suspend fun add(name: String, category: Category = Category.Pantry, mine: Boolean = false) {
        if (tokens?.isOfflineOnly == true) return
        require(name.isNotBlank())
        val cid = colocationId
        if (tokens?.isLoggedIn == true && api != null && cid != null) {
            val catStr = when (category) {
                Category.Fresh -> "frais"
                Category.Pantry -> "epicerie"
                Category.Frozen -> "surgeles"
            }
            val res = apiCall {
                api.add(
                    cid,
                    FridgeCreateInputDto(
                        product = NewProductInputDto(name = name.trim(), category = catStr),
                        quantity = "1",
                        unit = "piece",
                        ownerId = if (mine) myId else null,
                    ),
                )
            }.getOrNull()
            if (res != null) {
                val entity = res.toEntity(cid)
                db?.fridge()?.upsert(listOf(entity))
                val newProd = entity.toProduct(myId)
                _products.update { listOf(newProd) + it.filterNot { p -> p.id == newProd.id } }
                return
            }
        }
        _products.update { products ->
            val nextId = (products.mapNotNull { it.id.toIntOrNull() }.maxOrNull() ?: 0) + 1
            listOf(Product(nextId.toString(), name, category, mine = mine)) + products
        }
    }

    suspend fun consume(id: String) {
        if (tokens?.isOfflineOnly == true) return
        _products.update { products -> products.map { if (it.id == id) it.copy(quantity = 0) else it } }
        val cid = colocationId
        if (tokens?.isLoggedIn == true && api != null && cid != null) {
            apiCall { api.consume(cid, id) }.onSuccess { db?.fridge()?.delete(id) }
        }
    }

    suspend fun delete(id: String) {
        if (tokens?.isOfflineOnly == true) return
        _products.update { products -> products.filterNot { it.id == id } }
        val cid = colocationId
        if (tokens?.isLoggedIn == true && api != null && cid != null) {
            apiCall { api.delete(cid, id) }.onSuccess { db?.fridge()?.delete(id) }
        }
    }

    suspend fun restock(id: String) {
        if (tokens?.isOfflineOnly == true) return
        val cid = colocationId
        if (tokens?.isLoggedIn == true && api != null && cid != null) {
            apiCall { api.restock(cid, id) }
        }
    }
}

internal fun productFromDto(item: FridgeItemDto, myId: String? = null): Product = item.toEntity("").toProduct(myId)

internal fun FridgeItemDto.toEntity(colocationId: String) = FridgeItemEntity(
    id = id,
    colocationId = colocationId,
    name = product.name,
    category = product.category,
    quantity = quantity.toDoubleOrNull()?.toInt() ?: 1,
    unit = unit,
    ownerId = owner?.id,
    ownerName = owner?.firstName,
    daysLeft = daysLeft,
    lowStock = lowStock,
)

internal fun FridgeItemEntity.toProduct(myId: String?): Product {
    val category = when (category.lowercase()) {
        "frais" -> Category.Fresh
        "epicerie", "épicerie" -> Category.Pantry
        "surgeles", "surgelés" -> Category.Frozen
        else -> Category.Pantry
    }
    return Product(
        id = id,
        name = name,
        category = category,
        quantity = quantity,
        owner = ownerName,
        mine = myId != null && ownerId == myId,
        expiresIn = daysLeft,
        unit = when (unit) {
            "piece" -> null
            "pack" -> "paquet"
            else -> unit
        },
        lowStockThreshold = if (lowStock) quantity else 0,
    )
}
