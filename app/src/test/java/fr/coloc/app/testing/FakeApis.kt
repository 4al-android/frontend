package fr.coloc.app.testing

import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.model.PickedFile
import fr.coloc.app.data.remote.api.AuthApi
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.FridgeApi
import fr.coloc.app.data.remote.api.HomeApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.dto.AdjustInputDto
import fr.coloc.app.data.remote.dto.AvatarUrlDto
import fr.coloc.app.data.remote.dto.AuthSession
import fr.coloc.app.data.remote.dto.BadgesDto
import fr.coloc.app.data.remote.dto.ColocationDetailDto
import fr.coloc.app.data.remote.dto.ColocationDto
import fr.coloc.app.data.remote.dto.CreatedColocation
import fr.coloc.app.data.remote.dto.FeedPageDto
import fr.coloc.app.data.remote.dto.FridgeCreateInputDto
import fr.coloc.app.data.remote.dto.FridgeItemDto
import fr.coloc.app.data.remote.dto.FridgePageDto
import fr.coloc.app.data.remote.dto.FridgePatchInputDto
import fr.coloc.app.data.remote.dto.FridgeProductDto
import fr.coloc.app.data.remote.dto.FridgeSummaryDto
import fr.coloc.app.data.remote.dto.GreetingDto
import fr.coloc.app.data.remote.dto.HomeViewDto
import fr.coloc.app.data.remote.dto.JoinInput
import fr.coloc.app.data.remote.dto.JoinedColocation
import fr.coloc.app.data.remote.dto.LoginRequest
import fr.coloc.app.data.remote.dto.LogoutRequest
import fr.coloc.app.data.remote.dto.MeDto
import fr.coloc.app.data.remote.dto.MemberDto
import fr.coloc.app.data.remote.dto.NewColocationInput
import fr.coloc.app.data.remote.dto.RefreshRequest
import fr.coloc.app.data.remote.dto.RegisterRequest
import fr.coloc.app.data.remote.dto.RoomInput
import fr.coloc.app.data.remote.dto.SettingsInput
import fr.coloc.app.data.remote.dto.ShoppingItemDto
import fr.coloc.app.data.remote.dto.ShoppingProductDto
import fr.coloc.app.data.remote.dto.ShoppingUserDto
import fr.coloc.app.data.remote.dto.TasksWeekDto
import fr.coloc.app.data.remote.dto.ThanksCountDto
import fr.coloc.app.data.remote.dto.TokenPair
import fr.coloc.app.data.remote.dto.UserDto
import fr.coloc.app.data.repository.AuthRepository
import okhttp3.MultipartBody
import fr.coloc.app.data.repository.ColocRepository
import fr.coloc.app.data.repository.ColocationRepository
import fr.coloc.app.data.repository.FridgeRepository
import kotlinx.serialization.json.JsonObject
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Call
import retrofit2.HttpException
import retrofit2.Response

internal fun httpError(status: Int, code: String = "error", message: String = "Erreur $status") =
    HttpException(Response.error<Any>(status, """{"error":{"code":"$code","message":"$message"}}""".toResponseBody()))

internal val session = AuthSession("access", "refresh", UserDto("u1", "remy@coloc.fr", "Rémy", "Thibaut"))

internal class FakeAuthApi : AuthApi {
    var failure: Exception? = null
    val logins = mutableListOf<LoginRequest>()
    val registrations = mutableListOf<RegisterRequest>()

    override suspend fun login(body: LoginRequest): AuthSession {
        logins += body
        failure?.let { throw it }
        return session
    }

    override suspend fun register(body: RegisterRequest): AuthSession {
        registrations += body
        failure?.let { throw it }
        return session
    }

    override fun refresh(body: RefreshRequest): Call<TokenPair> = throw UnsupportedOperationException()

    val logouts = mutableListOf<LogoutRequest>()
    var logoutFailure: Exception? = null

    override suspend fun logout(body: LogoutRequest) {
        logouts += body
        logoutFailure?.let { throw it }
    }
}

internal class FakeMeApi : MeApi {
    var meDto = MeDto()
    override suspend fun getMe() = meDto

    val avatars = mutableListOf<MultipartBody.Part>()
    var avatarFailure: Exception? = null
    override suspend fun uploadAvatar(file: MultipartBody.Part): AvatarUrlDto {
        avatarFailure?.let { throw it }
        avatars += file
        return AvatarUrlDto("https://cdn.coloc.fr/avatar.jpg")
    }

    val settings = mutableListOf<SettingsInput>()
    override suspend fun updateSettings(body: SettingsInput) {
        settings += body
    }
}

internal class FakeColocationApi : ColocationApi {
    var failure: Exception? = null
    val created = mutableListOf<NewColocationInput>()
    val joined = mutableListOf<Pair<String, JoinInput>>()
    val rooms = mutableListOf<Pair<String, String>>()
    private val colocation = ColocationDto("c1", "Voltaire", "Paris", "VOLT42")

    override suspend fun create(body: NewColocationInput): CreatedColocation {
        created += body
        failure?.let { throw it }
        return CreatedColocation(colocation, "VOLT42")
    }

    override suspend fun join(code: String, body: JoinInput): JoinedColocation {
        joined += code to body
        failure?.let { throw it }
        return JoinedColocation(colocation)
    }

    override suspend fun get(colocationId: String): ColocationDetailDto =
        ColocationDetailDto(colocation.id, colocation.name, city = colocation.city, inviteCode = colocation.inviteCode)

    override suspend fun members(colocationId: String): List<MemberDto> = emptyList()

    override suspend fun updateRoom(colocationId: String, body: RoomInput) {
        rooms += colocationId to body.roomLabel
    }
}

internal class FakeFridgeApi : FridgeApi {
    val itemsList = mutableListOf<FridgeItemDto>()

    override suspend fun items(
        colocationId: String,
        scope: String?,
        query: String?,
        sort: String?,
        limit: Int,
        cursor: String?,
    ): FridgePageDto = FridgePageDto(itemsList)

    override suspend fun summary(colocationId: String, scope: String?): FridgeSummaryDto =
        FridgeSummaryDto(productsCount = itemsList.size.toLong())

    override suspend fun expiring(colocationId: String, days: Int?, scope: String?): List<FridgeItemDto> =
        itemsList.filter { (it.daysLeft ?: 99) <= (days ?: 3) }

    override suspend fun add(colocationId: String, body: FridgeCreateInputDto): FridgeItemDto {
        val newItem = FridgeItemDto(
            id = "fridge-${itemsList.size + 1}",
            product = FridgeProductDto(name = body.product?.name ?: "Produit", category = body.product?.category ?: "epicerie"),
            quantity = body.quantity,
            unit = body.unit,
        )
        itemsList += newItem
        return newItem
    }

    override suspend fun patch(colocationId: String, id: String, body: FridgePatchInputDto): FridgeItemDto =
        itemsList.first { it.id == id }

    override suspend fun adjust(colocationId: String, id: String, body: AdjustInputDto): FridgeItemDto {
        val item = itemsList.first { it.id == id }
        val newQty = ((item.quantity.toDoubleOrNull() ?: 1.0) + body.delta).coerceAtLeast(0.0).toString()
        val updated = item.copy(quantity = newQty)
        val index = itemsList.indexOf(item)
        itemsList[index] = updated
        return updated
    }

    override suspend fun consume(colocationId: String, id: String): FridgeItemDto {
        val item = itemsList.first { it.id == id }
        val updated = item.copy(consumedAt = "2026-11-19T12:00:00Z")
        val index = itemsList.indexOf(item)
        itemsList[index] = updated
        return updated
    }

    override suspend fun delete(colocationId: String, id: String): Response<Unit> {
        itemsList.removeAll { it.id == id }
        return Response.success(Unit)
    }

    override suspend fun restock(colocationId: String, id: String): ShoppingItemDto {
        val item = itemsList.first { it.id == id }
        return ShoppingItemDto(
            id = "shop-${item.id}",
            product = ShoppingProductDto(name = item.product.name, category = item.product.category),
            quantity = item.quantity,
            unit = item.unit,
            addedBy = ShoppingUserDto("Rémy"),
            status = "to_buy",
        )
    }
}

internal class FakeHomeApi : HomeApi {
    var homeView = HomeViewDto(
        greeting = GreetingDto(firstName = "Rémy", date = "2026-11-19"),
        badges = BadgesDto(unreadMessages = 0, unreadNotifications = 0),
        tasksWeek = TasksWeekDto(done = 3, total = 5),
    )
    var feedPage = FeedPageDto(emptyList())
    var reactionCount = 1L

    override suspend fun home(colocationId: String, timezone: String?): HomeViewDto = homeView

    override suspend fun feed(colocationId: String, limit: Int?, cursor: String?): FeedPageDto = feedPage

    override suspend fun react(colocationId: String, eventId: String, body: JsonObject): ThanksCountDto {
        reactionCount++
        return ThanksCountDto(reactionCount)
    }

    override suspend fun deleteReaction(colocationId: String, eventId: String): ThanksCountDto {
        reactionCount = (reactionCount - 1).coerceAtLeast(0)
        return ThanksCountDto(reactionCount)
    }
}

internal class FakeBackend {
    val auth = FakeAuthApi()
    val me = FakeMeApi()
    val colocations = FakeColocationApi()
    val fridge = FakeFridgeApi()
    val home = FakeHomeApi()
    val tokens = TokenStore()
    var pushId: String? = "push-1"
    var pickedFile: PickedFile? = PickedFile(byteArrayOf(1, 2, 3), "image/png")
    val authRepository = AuthRepository(auth, me, tokens, "Pixel", { pushId }, { pickedFile })
    val colocationRepository = ColocationRepository(colocations)
    val fridgeRepository = FridgeRepository(fridge, me, tokens)
    val colocRepository = ColocRepository(home, me, colocations, tokens)
}
