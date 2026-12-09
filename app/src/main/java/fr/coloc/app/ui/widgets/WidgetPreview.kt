package fr.coloc.app.ui.widgets

import android.widget.FrameLayout
import android.widget.RemoteViews
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.ExperimentalGlanceRemoteViewsApi
import androidx.glance.appwidget.GlanceRemoteViews
import fr.coloc.app.data.local.widgetSample
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors
import fr.coloc.app.widget.WidgetCard

/** Taille de référence de l'aperçu selon le format du widget (2x2 ou 4x2). */
internal fun WidgetKind.previewSize(): DpSize = when (this) {
    WidgetKind.FRIDGE, WidgetKind.CHAT, WidgetKind.SHOPPING -> DpSize(364.dp, 170.dp)
    WidgetKind.TASKS, WidgetKind.NEXT, WidgetKind.PRESENCE, WidgetKind.EXPENSES -> DpSize(170.dp, 170.dp)
}

/** Affiche l'aperçu réel d'un widget Glance avec ses données d'exemple. */
@OptIn(ExperimentalGlanceRemoteViewsApi::class)
@Composable
internal fun WidgetPreview(kind: WidgetKind, modifier: Modifier = Modifier) {
    val target = kind.previewSize()
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val size = DpSize(minOf(target.width, maxWidth), target.height)
        if (LocalInspectionMode.current) {
            PreviewPlaceholder(kind, size)
        } else {
            val context = LocalContext.current
            val remoteViews by produceState<RemoteViews?>(initialValue = null, kind, size) {
                value = runCatching {
                    GlanceRemoteViews().compose(context, size) {
                        WidgetCard(kind, widgetSample(kind), GlanceModifier)
                    }.remoteViews
                }.getOrNull()
            }
            val views = remoteViews
            if (views == null) {
                PreviewPlaceholder(kind, size)
            } else {
                AndroidView(
                    modifier = Modifier.size(size),
                    factory = { FrameLayout(it) },
                    update = { container ->
                        container.removeAllViews()
                        val plainContext = container.context.applicationContext
                            .createConfigurationContext(container.resources.configuration)
                        container.addView(views.apply(plainContext, container))
                    },
                )
            }
        }
    }
}

@Composable
private fun PreviewPlaceholder(kind: WidgetKind, size: DpSize) {
    val shape = RoundedCornerShape(28.dp)
    Box(
        Modifier
            .size(size)
            .clip(shape)
            .background(colors.card)
            .border(1.dp, colors.border, shape),
        contentAlignment = Alignment.Center,
    ) {
        Label(kind.name, 13, 600, colors.muted)
    }
}

@ComponentPreviews
@Composable
private fun WidgetPreviewSample() = ColocTheme {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        WidgetPreview(WidgetKind.TASKS)
    }
}
