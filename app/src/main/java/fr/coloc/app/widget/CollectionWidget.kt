package fr.coloc.app.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import fr.coloc.app.ColocApplication
import fr.coloc.app.data.model.WidgetKind

internal abstract class CollectionWidget(private val kind: WidgetKind) : GlanceAppWidgetReceiver() {
    final override val glanceAppWidget = ColocGlanceWidget(kind)

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        WidgetRefreshService.schedule(context, javaClass, userInitiated = true)
    }

    internal suspend fun refresh(context: Context) {
        val app = context.applicationContext as ColocApplication
        val ids = AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, javaClass))
        if (ids.isEmpty()) return
        app.refreshWidgetCardUseCase(kind)
        val manager = GlanceAppWidgetManager(context)
        for (widgetId in ids) {
            val id = manager.getGlanceIdBy(widgetId)
            glanceAppWidget.update(context, id)
        }
    }
}

internal class TasksWidget : CollectionWidget(WidgetKind.TASKS)
internal class NextTaskWidget : CollectionWidget(WidgetKind.NEXT)
internal class PresenceWidget : CollectionWidget(WidgetKind.PRESENCE)
internal class ShoppingWidget : CollectionWidget(WidgetKind.SHOPPING)
internal class MessagesWidget : CollectionWidget(WidgetKind.CHAT)
internal class FridgeWidget : CollectionWidget(WidgetKind.FRIDGE)
internal class ExpensesWidget : CollectionWidget(WidgetKind.EXPENSES)

internal fun widgetKindForReceiver(className: String): WidgetKind? = when (className) {
    TasksWidget::class.java.name -> WidgetKind.TASKS
    NextTaskWidget::class.java.name -> WidgetKind.NEXT
    PresenceWidget::class.java.name -> WidgetKind.PRESENCE
    ShoppingWidget::class.java.name -> WidgetKind.SHOPPING
    MessagesWidget::class.java.name -> WidgetKind.CHAT
    FridgeWidget::class.java.name -> WidgetKind.FRIDGE
    ExpensesWidget::class.java.name -> WidgetKind.EXPENSES
    else -> null
}
