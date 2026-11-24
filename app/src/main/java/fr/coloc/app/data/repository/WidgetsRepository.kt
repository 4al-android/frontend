package fr.coloc.app.data.repository

import java.util.concurrent.TimeUnit
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.data.remote.dto.ActiveColocationDto
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.api.WidgetsApi
import fr.coloc.app.data.local.WidgetCardDao
import fr.coloc.app.data.local.SavedWidgetCard
import fr.coloc.app.data.model.WidgetContent
import kotlinx.coroutines.flow.combine
import kotlinx.serialization.json.Json
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import java.io.IOException
import retrofit2.HttpException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class WidgetsRepository(
    private val api: WidgetsApi,
    private val me: MeApi,
    private val tokens: TokenStore,
    private val cards: WidgetCardDao,
) {
    private val lookup = Mutex()
    private var cachedSession: String? = null
    private var cachedColocation: ActiveColocationDto? = null
    private var expiresAt = 0L

    private suspend fun activeColocation(): ActiveColocationDto? = lookup.withLock {
        val session = tokens.session.value ?: return@withLock null
        if (cachedSession == session && TimeUnit.NANOSECONDS.toMillis(System.nanoTime()) < expiresAt) return@withLock cachedColocation
        val coloc = me.getMe().colocation
        cachedSession = session
        cachedColocation = coloc
        expiresAt = TimeUnit.NANOSECONDS.toMillis(System.nanoTime()) + 120_000
        coloc
    }

    fun observeCard(kind: WidgetKind) = flow {
        val previous = cachedCard(kind).first()
        if (previous != null) emit(previous)
        try {
            refresh(kind)
        } catch (error: IOException) {
            if (previous == null) throw error
        } catch (error: HttpException) {
            if (previous == null || (error.code() != 429 && error.code() !in 500..599)) throw error
        }
        emitAll(cachedCard(kind).filterNotNull())
    }

    fun cachedCard(kind: WidgetKind) = combine(cards.observe(kind.name), tokens.session) { row, session ->
        when {
            session == null -> WidgetContent(note = "Connecte-toi dans Coloc.")
            row?.session == session -> Json.decodeFromString<WidgetContent>(row.content)
            else -> null
        }
    }

    suspend fun refresh(kind: WidgetKind): WidgetContent {
        val session = tokens.session.value
        val content = try {
            if (session == null) WidgetContent(note = "Connecte-toi dans Coloc.")
            else activeColocation()?.let { api.loadCard(kind, it.id, it.name) } ?: WidgetContent(note = "Rejoins une colocation.")
        } catch (error: HttpException) {
            val reason = when (error.code()) {
                401 -> "Reconnecte-toi dans Coloc."
                403 -> "Accès à la colocation refusé."
                404 -> "Données introuvables."
                else -> throw error
            }
            WidgetContent(note = reason)
        }
        if (session != tokens.session.value) return cachedCard(kind).first() ?: WidgetContent()
        if (session != null) cards.put(SavedWidgetCard(kind.name, session, Json.encodeToString(content)))
        else cards.remove(kind.name)
        return content
    }
}
