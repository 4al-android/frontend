package fr.coloc.app.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.layout.*
import fr.coloc.app.data.model.WidgetContent

@Composable
internal fun Messages(data: WidgetContent) {
    data.rows.take(2).forEach { item ->
        Row(GlanceModifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Avatar(item.initials.ifBlank { item.title.take(2).uppercase() }, green)
            Spacer(GlanceModifier.width(8.dp))
            Column(GlanceModifier.defaultWeight()) {
                Label(item.title, 13, bold = true)
                Label(item.detail, 12, muted)
            }
            Label(item.badge, 10, muted)
        }
    }
}
