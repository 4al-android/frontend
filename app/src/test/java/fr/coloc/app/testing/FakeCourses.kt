package fr.coloc.app.testing

import fr.coloc.app.data.remote.api.CoursesApi
import fr.coloc.app.data.remote.api.ExpenseApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.dto.ActiveColocationDto
import fr.coloc.app.data.remote.dto.BalancesResponse
import fr.coloc.app.data.remote.dto.CheckoutExpenseDto
import fr.coloc.app.data.remote.dto.MeDto
import fr.coloc.app.data.remote.dto.MemberSummaryDto
import fr.coloc.app.data.remote.dto.ProductDto
import fr.coloc.app.data.remote.dto.SettingsInput
import fr.coloc.app.data.remote.dto.SettleInput
import fr.coloc.app.data.remote.dto.ShoppingCheckoutInput
import fr.coloc.app.data.remote.dto.ShoppingCheckoutResult
import fr.coloc.app.data.remote.dto.ShoppingCreateInput
import fr.coloc.app.data.remote.dto.ShoppingItemDto
import fr.coloc.app.data.remote.dto.ShoppingListDto
import fr.coloc.app.data.remote.dto.ShoppingProductDto
import fr.coloc.app.data.remote.dto.ShoppingUserDto
import fr.coloc.app.data.remote.dto.SummaryResponse
import fr.coloc.app.data.remote.dto.ToFridgeInput
import fr.coloc.app.data.remote.dto.UserRefDto
import kotlinx.serialization.json.JsonObject
import retrofit2.Response

internal fun shoppingItem(id: String, name: String = "Lait", status: String = "to_buy", priceCents: Int? = null) =
    ShoppingItemDto(id, ShoppingProductDto(name, "frais"), "1", "piece", ShoppingUserDto("Léa"), status, priceCents)

internal class ColocMeApi : MeApi {
    override suspend fun getMe() = MeDto(ActiveColocationDto("c1", "Coloc"), UserRefDto("u1", "Rémy"))
    override suspend fun updateSettings(body: SettingsInput) = Unit
    override suspend fun uploadAvatar(file: okhttp3.MultipartBody.Part) = throw UnsupportedOperationException()
}

internal class FakeCoursesApi : CoursesApi {
    val items = mutableListOf<ShoppingItemDto>()
    var failure: Exception? = null

    override suspend fun list(colocationId: String, limit: Int, cursor: String?): ShoppingListDto {
        failure?.let { throw it }
        return ShoppingListDto(items.toList())
    }

    override suspend fun add(colocationId: String, body: ShoppingCreateInput) =
        shoppingItem("n${items.size}", body.name ?: products.values.first { it.id == body.productId }.name).also { items += it }

    val products = mutableMapOf<String, ProductDto>()

    override suspend fun byBarcode(ean: String) = products[ean] ?: throw httpError(404, "not_found", "Ressource introuvable")

    override suspend fun check(colocationId: String, id: String, body: JsonObject) = setStatus(id, "bought")
    override suspend fun uncheck(colocationId: String, id: String) = setStatus(id, "to_buy")

    private fun setStatus(id: String, status: String): ShoppingItemDto {
        failure?.let { throw it }
        val index = items.indexOfFirst { it.id == id }
        return items[index].copy(status = status).also { items[index] = it }
    }

    override suspend fun delete(colocationId: String, id: String): Response<Unit> = TODO()
    override suspend fun toFridge(colocationId: String, id: String, body: ToFridgeInput) = TODO()
    val checkouts = mutableListOf<ShoppingCheckoutInput>()

    override suspend fun checkout(colocationId: String, body: ShoppingCheckoutInput): ShoppingCheckoutResult {
        if (items.any { it.id in body.itemIds && it.status != "to_buy" }) {
            throw httpError(409, "item_not_to_buy", "only items still to buy can be checked out")
        }
        checkouts += body
        val paid = items.filter { it.id in body.itemIds }.map { it.copy(expenseId = "e1") }
        items.replaceAll { item -> paid.firstOrNull { it.id == item.id } ?: item }
        return ShoppingCheckoutResult(CheckoutExpenseDto("e1", body.totalCents), paid)
    }
}

internal class FakeExpenseApi : ExpenseApi {
    var failure: Exception? = null
    var members = listOf(
        MemberSummaryDto("u2", "Racim", balanceCents = 2050, paidCents = 6710),
        MemberSummaryDto("u1", "Rémy", balanceCents = 560, paidCents = 5220),
    )

    override suspend fun balances(colocationId: String) = BalancesResponse()

    override suspend fun summary(colocationId: String, month: String?): SummaryResponse {
        failure?.let { throw it }
        return SummaryResponse(members, members.size, "2026-11", 560, members.sumOf { it.paidCents })
    }

    override suspend fun settle(colocationId: String, body: SettleInput) = Unit
}
