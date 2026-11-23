package fr.coloc.app.data.repository

import fr.coloc.app.data.remote.api.MeApi
import fr.coloc.app.data.remote.api.WidgetsApi
import fr.coloc.app.data.remote.apiCall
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

internal class WidgetsRepository(private val api: WidgetsApi, private val me: MeApi) {
    suspend fun load(): DashboardWidgets? {
        val cid = apiCall { me.getMe() }.getOrThrow().colocation?.id ?: return null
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
