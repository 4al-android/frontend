package fr.coloc.app.widget

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import fr.coloc.app.AppText
import fr.coloc.app.ColocApplication
import fr.coloc.app.MainActivity
import fr.coloc.app.R
import fr.coloc.app.data.local.widgetSample
import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.navigation.Destination
import kotlinx.coroutines.flow.first

internal class ColocGlanceWidget(private val kind: WidgetKind) : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val intent = Intent(context, MainActivity::class.java)
            .setData(Uri.parse("coloc://widget/${kind.route}")).putExtra("open_page", kind.route)
        val app = context.applicationContext as ColocApplication
        val cached = app.observeCachedWidgetCardUseCase(kind)
        val samples = WidgetRefreshService.observeSamples(context)
        val initial = cached.first()
        provideContent {
            val demo by samples.collectAsState()
            val saved by cached.collectAsState(initial = initial)
            val data = when {
                demo -> widgetSample(kind)
                else -> saved ?: WidgetContent(note = AppText.get(R.string.widget_refreshing))
            }
            WidgetCard(kind, data, GlanceModifier.clickable(actionStartActivity(intent)))
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideContent { WidgetCard(kind, widgetSample(kind), GlanceModifier) }
    }
}

private val WidgetKind.route: String get() = when (this) {
    WidgetKind.TASKS -> Destination.TASKS
    WidgetKind.NEXT -> Destination.NEXT_TASK
    WidgetKind.PRESENCE -> Destination.COLOC_PROFILE
    WidgetKind.SHOPPING -> Destination.COURSE
    WidgetKind.CHAT -> Destination.CHAT
    WidgetKind.FRIDGE -> Destination.FRIGO
    WidgetKind.EXPENSES -> Destination.EXPENSES
}
