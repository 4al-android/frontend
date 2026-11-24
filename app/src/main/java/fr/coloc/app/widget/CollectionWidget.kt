package fr.coloc.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import fr.coloc.app.navigation.Destination
import android.os.Bundle
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import fr.coloc.app.ColocApplication
import fr.coloc.app.MainActivity
import fr.coloc.app.R
import fr.coloc.app.data.remote.api.WidgetsApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import retrofit2.HttpException
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

internal data class WidgetContent(val metric: String = "", val details: String = "", val fields: Map<Int, String> = emptyMap(), val shoppingStates: List<String> = emptyList())

internal abstract class CollectionWidget(private val heading: String, private val icon: Int, private val layout: Int, private val route: String) : AppWidgetProvider() {
    protected abstract suspend fun WidgetsApi.content(cid: String): WidgetContent

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        onUpdate(context, manager, intArrayOf(id))
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        WidgetRefreshService.schedule(context, javaClass)
    }

    internal suspend fun refresh(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val ids = manager.getAppWidgetIds(ComponentName(context, javaClass))
        if (ids.isEmpty()) return
        val app = context.applicationContext as ColocApplication
        val card = try {
            if (!app.authRepository.isLoggedIn) WidgetContent(details = "Connecte-toi dans Coloc.")
            else app.widgetsRepository.loadWidget { cid -> content(cid) }
                ?: WidgetContent(details = "Rejoins une colocation.")
        } catch (error: HttpException) {
            val reason = when (error.code()) {
                401 -> "Reconnecte-toi dans Coloc."
                403 -> "Accès à la colocation refusé."
                404 -> "Données introuvables."
                else -> throw error
            }
            WidgetContent(details = reason)
        }
        if (!WidgetRefreshService.samplesEnabled(context)) publish(context, manager, ids, card)
    }

    internal fun publish(context: Context, manager: AppWidgetManager, ids: IntArray, card: WidgetContent) {
        val samples = WidgetRefreshService.samplesEnabled(context)
        val intent = Intent(context, MainActivity::class.java).putExtra("open_page", route)
        val open = PendingIntent.getActivity(context, layout, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        for (id in ids) {
            val views = if (samples || card.fields.isNotEmpty()) {
                RemoteViews(context.packageName, layout).apply {
                    if (layout == R.layout.widget_shopping) {
                        val marks = listOf(R.id.shopping_mark_first, R.id.shopping_mark_second, R.id.shopping_mark_third,
                            R.id.shopping_mark_fourth, R.id.shopping_mark_fifth, R.id.shopping_mark_sixth)
                        val labels = listOf(R.id.shopping_first, R.id.shopping_second, R.id.shopping_third,
                            R.id.shopping_fourth, R.id.shopping_fifth, R.id.shopping_sixth)
                        marks.forEachIndexed { i, mark ->
                            val state = if (samples) { if (i == 5) "bought" else "to_buy" } else card.shoppingStates.getOrNull(i)
                            val icon = when (state) {
                                "bought" -> R.drawable.widget_shopping_bought
                                "to_buy" -> R.drawable.widget_shopping_pending
                                else -> 0
                            }
                            setImageViewResource(mark, icon)
                            setInt(labels[i], "setPaintFlags", android.graphics.Paint.ANTI_ALIAS_FLAG or
                                if (state == "bought") android.graphics.Paint.STRIKE_THRU_TEXT_FLAG else 0)
                        }
                    }
                    card.fields.forEach { (field, value) -> setTextViewText(field, value) }
                }
            } else {
                RemoteViews(context.packageName, R.layout.widget_card).apply {
                    setTextViewText(R.id.card_heading, heading)
                    setImageViewResource(R.id.card_icon, icon)
                    setViewVisibility(R.id.card_metric, View.GONE)
                    setTextViewText(R.id.card_lines, card.details)
                }
            }
            views.setOnClickPendingIntent(R.id.widget_content, open)
            manager.updateAppWidget(id, if (samples || card.fields.isNotEmpty()) fitWidget(context, layout, views, manager, id) else views)
        }
    }
}

internal class TasksWidget : CollectionWidget("Tâches", R.drawable.fig_tasks, R.layout.widget_tasks, Destination.TASKS) {
    override suspend fun WidgetsApi.content(cid: String) = tasks(cid).let { data ->
        fun row(index: Int) = data.next.getOrNull(index)?.let { "${it.title} · ${it.dueLabel}" }.orEmpty()
        WidgetContent(fields = mapOf(R.id.tasks_count to data.todoCount.toString(),
            R.id.tasks_first to row(0), R.id.tasks_second to row(1)))
    }
}

internal class NextTaskWidget : CollectionWidget("Prochaine tâche", R.drawable.fig_tasks, R.layout.widget_next_task, Destination.NEXT_TASK) {
    override suspend fun WidgetsApi.content(cid: String) = nextTask(cid).task.let {
        WidgetContent(fields = mapOf(R.id.next_task_due to (it?.dueLabel ?: "À jour"),
            R.id.next_task_title to (it?.title ?: "Aucune tâche prévue"), R.id.next_task_action to "Voir la tâche".takeIf { _ -> it != null }.orEmpty()))
    }
}

internal class PresenceWidget : CollectionWidget("À la maison", R.drawable.fig_home, R.layout.widget_presence, Destination.COLOC_PROFILE) {
    override suspend fun WidgetsApi.content(cid: String) = presence(cid).let { data ->
        val members = data.home + data.away
        WidgetContent(fields = buildMap {
            listOf(R.id.presence_avatar_one, R.id.presence_avatar_two, R.id.presence_avatar_three, R.id.presence_avatar_four)
                .forEachIndexed { i, id -> put(id, members.getOrNull(i)?.firstName.orEmpty().take(2).uppercase()) }
            put(R.id.presence_home, data.home.joinToString(" et ") { it.firstName }.ifEmpty { "Personne à la maison" })
            put(R.id.presence_away, data.away.joinToString(" · ") { it.firstName })
        })
    }
}

internal class ShoppingWidget : CollectionWidget("Courses", R.drawable.fig_basket, R.layout.widget_shopping, Destination.COURSE) {
    override suspend fun WidgetsApi.content(cid: String) = shopping(cid).let { data ->
        WidgetContent(shoppingStates = data.items.map { it.status }, fields = buildMap {
            put(R.id.shopping_count, data.toBuyCount.toString())
            listOf(R.id.shopping_first, R.id.shopping_second, R.id.shopping_third, R.id.shopping_fourth, R.id.shopping_fifth, R.id.shopping_sixth)
                .forEachIndexed { i, id -> put(id, data.items.getOrNull(i)?.name.orEmpty()) }
        })
    }
}

internal class MessagesWidget : CollectionWidget("Messagerie", R.drawable.fig_message, R.layout.widget_messages, Destination.CHAT) {
    override suspend fun WidgetsApi.content(cid: String) = messages(cid).let { data ->
        WidgetContent(fields = buildMap {
            put(R.id.messages_heading, "Messagerie")
            put(R.id.messages_count, data.unreadCount.toString())
            val slots = listOf(
                listOf(R.id.messages_avatar_one, R.id.messages_sender_one, R.id.messages_excerpt_one, R.id.messages_time_one),
                listOf(R.id.messages_avatar_two, R.id.messages_sender_two, R.id.messages_excerpt_two, R.id.messages_time_two))
            slots.forEachIndexed { i, (avatar, sender, excerpt, time) ->
                val msg = data.last.getOrNull(i)
                val name = msg?.sender?.firstName.orEmpty()
                put(avatar, name.take(2).uppercase())
                put(sender, name)
                put(excerpt, msg?.excerpt.orEmpty())
                put(time, msg?.createdAt?.let { stamp -> runCatching {
                    java.time.Instant.parse(stamp).atZone(java.time.ZoneId.systemDefault()).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
                }.getOrNull() }.orEmpty())
            }
        })
    }
}

internal class FridgeWidget : CollectionWidget("À consommer vite", R.drawable.fig_fridge, R.layout.widget_fridge, Destination.FRIGO) {
    override suspend fun WidgetsApi.content(cid: String) = fridge(cid).let { data ->
        WidgetContent(fields = buildMap {
            put(R.id.fridge_count, "${data.productsCount} PRODUITS")
            val slots = listOf(
                listOf(R.id.fridge_initial_one, R.id.fridge_name_one, R.id.fridge_owner_one, R.id.fridge_due_one),
                listOf(R.id.fridge_initial_two, R.id.fridge_name_two, R.id.fridge_owner_two, R.id.fridge_due_two),
                listOf(R.id.fridge_initial_three, R.id.fridge_name_three, R.id.fridge_owner_three, R.id.fridge_due_three))
            slots.forEachIndexed { i, (initial, name, owner, due) ->
                val item = data.expiring.getOrNull(i)
                put(initial, item?.name.orEmpty().take(1))
                put(name, item?.name.orEmpty())
                put(owner, item?.ownerLabel.orEmpty())
                put(due, item?.daysLeft?.let { if (it == 1) "Demain" else "$it j" }.orEmpty())
            }
        })
    }
}

internal class ExpensesWidget : CollectionWidget("Dépenses", R.drawable.fig_euro, R.layout.widget_expenses, Destination.EXPENSES) {
    override suspend fun WidgetsApi.content(cid: String) = expenses(cid).let {
        val symbol = Currency.getInstance(it.currency).getSymbol(Locale.FRANCE)
        WidgetContent(fields = mapOf(R.id.expenses_month to it.month, R.id.expenses_total to String.format(Locale.FRANCE, "%.2f", it.totalCents / 100.0),
            R.id.expenses_currency to symbol, R.id.expenses_balance to String.format(Locale.FRANCE, "Ton solde %+.2f %s", it.myBalanceCents / 100.0, symbol)))
    }
}

internal class NearbyWidget : CollectionWidget("Colocs proches", R.drawable.fig_map, R.layout.widget_nearby, Destination.NEARBY) {
    override suspend fun WidgetsApi.content(cid: String): WidgetContent {
        val coloc = mapDetail(cid)
        val point = coloc.publicLocation ?: coloc.location ?: return WidgetContent(details = "Position indisponible.")
        val data = nearby(point.latitude, point.longitude)
        return WidgetContent(fields = mapOf(R.id.nearby_pin_one to "", R.id.nearby_pin_two to "", R.id.nearby_pin_three to "",
            R.id.nearby_summary to "${data.colocationsCount} colocs · ${data.roomsAvailableCount} chambres libres"))
    }
}
