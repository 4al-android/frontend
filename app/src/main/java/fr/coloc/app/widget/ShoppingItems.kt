package fr.coloc.app.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.*
import fr.coloc.app.R
import fr.coloc.app.data.model.WidgetContent

@Composable
internal fun ShoppingItems(data: WidgetContent, compact: Boolean) {
    val columns = if (LocalSize.current.width < 235.dp) 1 else 2
    data.rows.take(columns * if (compact) 2 else 3).chunked(columns).forEach { pair ->
        Row(GlanceModifier.fillMaxWidth().padding(vertical = 3.dp)) {
            pair.forEach { item ->
                Row(GlanceModifier.defaultWeight(), verticalAlignment = Alignment.CenterVertically) {
                    Box(GlanceModifier.size(18.dp).background(if (item.checked) primary else muted).cornerRadius(9.dp),
                        contentAlignment = Alignment.Center) {
                        if (item.checked) Glyph(R.drawable.fig_check, 11, white)
                        else Box(GlanceModifier.size(15.dp).background(surface).cornerRadius(8.dp)) {}
                    }
                    Spacer(GlanceModifier.width(7.dp))
                    Label(item.title, 13, if (item.checked) muted else ink, crossed = item.checked)
                }
            }
        }
    }
}
