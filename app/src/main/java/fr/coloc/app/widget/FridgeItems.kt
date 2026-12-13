package fr.coloc.app.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.*
import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.WidgetContent

@Composable
internal fun FridgeItems(data: WidgetContent, compact: Boolean) {
    val wide = LocalSize.current.width >= 275.dp
    data.rows.take(if (compact) 2 else 3).forEach { item ->
        val color = if (item.badge == AppText.get(R.string.tomorrow) || (item.badge.substringBefore(" ").toIntOrNull() ?: 3) <= 2) orange else green
        Row(GlanceModifier.fillMaxWidth().padding(vertical = if (compact) 2.dp else 5.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Box(GlanceModifier.size(if (compact) 21.dp else 28.dp).background(color).cornerRadius(9.dp),
                contentAlignment = Alignment.Center) { Label(item.title.take(1), 12, white, true) }
            Spacer(GlanceModifier.width(8.dp))
            Label(item.title, 13, bold = true, modifier = GlanceModifier.defaultWeight())
            if (wide) {
                Label(item.detail, 11, muted)
                Spacer(GlanceModifier.width(8.dp))
            }
            if (item.badge.isNotEmpty()) Badge(item.badge, color, icon = R.drawable.fig_clock)
        }
    }
}
