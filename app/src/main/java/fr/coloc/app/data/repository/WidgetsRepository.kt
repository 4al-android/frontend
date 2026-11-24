package fr.coloc.app.data.repository

import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.api.WidgetsApi
import android.os.SystemClock
import fr.coloc.app.data.local.TokenStore
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import fr.coloc.app.data.remote.dto.*
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

internal data class DashboardWidgets(
    val tasks: TasksWidgetDto,
    val presence: PresenceWidgetDto,
    val shopping: ShoppingWidgetDto,
    val messages: MessagesWidgetDto,
    val fridge: FridgeWidgetDto,
    val expenses: ExpensesWidgetDto,
)

internal class WidgetsRepository(private val api: WidgetsApi, private val me: MeApi, private val tokens: TokenStore) {
    private val lookup = Mutex()
    private var cachedSession: String? = null
    private var cachedCid: String? = null
    private var expiresAt = 0L

    private suspend fun activeColocation(): String? = lookup.withLock {
        val session = tokens.current?.access ?: return@withLock null
        if (cachedSession == session && SystemClock.elapsedRealtime() < expiresAt) return@withLock cachedCid
        val cid = me.getMe().colocation?.id
        cachedSession = session
        cachedCid = cid
        expiresAt = SystemClock.elapsedRealtime() + 120_000
        cid
    }

    suspend fun <T> loadWidget(read: suspend WidgetsApi.(String) -> T): T? {
        val cid = activeColocation() ?: return null
        return api.read(cid)
    }

    suspend fun load(): DashboardWidgets? {
        val cid = activeColocation() ?: return null
        return coroutineScope {
            val tasks = async { api.tasks(cid) }
            val presence = async { api.presence(cid) }
            val shopping = async { api.shopping(cid) }
            val messages = async { api.messages(cid) }
            val fridge = async { api.fridge(cid) }
            val expenses = async { api.expenses(cid) }
            DashboardWidgets(tasks.await(), presence.await(), shopping.await(), messages.await(), fridge.await(), expenses.await())
        }
    }
}
