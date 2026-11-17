package fr.coloc.app.testing

import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.remote.api.AuthApi
import fr.coloc.app.data.remote.api.ColocationApi
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.dto.AuthSession
import fr.coloc.app.data.remote.dto.ColocationDto
import fr.coloc.app.data.remote.dto.CreatedColocation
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
import fr.coloc.app.data.remote.dto.TokenPair
import fr.coloc.app.data.remote.dto.UserDto
import fr.coloc.app.data.repository.AuthRepository
import fr.coloc.app.data.repository.ColocationRepository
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
    override suspend fun getMe() = MeDto()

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

    override suspend fun members(colocationId: String): List<MemberDto> = emptyList()

    override suspend fun updateRoom(colocationId: String, body: RoomInput) {
        rooms += colocationId to body.roomLabel
    }
}

internal class FakeBackend {
    val auth = FakeAuthApi()
    val me = FakeMeApi()
    val colocations = FakeColocationApi()
    val tokens = TokenStore()
    var pushId: String? = "push-1"
    val authRepository = AuthRepository(auth, me, tokens, "Pixel") { pushId }
    val colocationRepository = ColocationRepository(colocations)
}