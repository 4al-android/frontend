package fr.coloc.app.data.repository

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.local.ColocDatabase
import fr.coloc.app.data.local.TokenStore
import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.api.WidgetsApi
import fr.coloc.app.data.remote.dto.ActiveColocationDto
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

internal class WidgetsRepository(
    private val api: WidgetsApi,
    private val me: MeApi,
    private val tokens: TokenStore,
    private val db: ColocDatabase? = null,
) {
    private data class SessionCard(val session: String, val content: WidgetContent)

    private val cards = WidgetKind.entries.associateWith { MutableStateFlow<SessionCard?>(null) }
    private val lookup = Mutex()
    private var cachedSession: String? = null
    private var cachedColocation: ActiveColocationDto? = null
    private var expiresAt = 0L

    private suspend fun activeColocation(): ActiveColocationDto? = lookup.withLock {
        val session = tokens.session.value ?: return@withLock null
        if (cachedColocation != null && cachedSession == session && TimeUnit.NANOSECONDS.toMillis(System.nanoTime()) < expiresAt) return@withLock cachedColocation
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

    fun cachedCard(kind: WidgetKind) = combine(cards.getValue(kind), tokens.session) { card, session ->
        when {
            session == null -> WidgetContent(note = AppText.get(R.string.widget_sign_in))
            card?.session == session -> card.content
            kind == WidgetKind.EXPENSES -> null
            else -> db?.localCard(kind)
        }
    }

    suspend fun refresh(kind: WidgetKind): WidgetContent {
        val session = tokens.session.value
        val content = try {
            if (session == null) WidgetContent(note = AppText.get(R.string.widget_sign_in))
            else activeColocation()?.let { api.loadCard(kind, it.id, it.name) } ?: WidgetContent(note = AppText.get(R.string.widget_join))
        } catch (error: HttpException) {
            val reason = when (error.code()) {
                401 -> AppText.get(R.string.widget_reconnect)
                403 -> AppText.get(R.string.widget_forbidden)
                404 -> AppText.get(R.string.widget_not_found)
                else -> throw error
            }
            WidgetContent(note = reason)
        } catch (error: IOException) {
            db?.localCard(kind) ?: throw error
        }
        if (session != tokens.session.value) return cachedCard(kind).first() ?: WidgetContent()
        cards.getValue(kind).value = session?.let { SessionCard(it, content) }
        return content
    }
}
