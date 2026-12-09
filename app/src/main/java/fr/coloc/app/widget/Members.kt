package fr.coloc.app.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.color.ColorProvider
import androidx.glance.layout.*
import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.ui.theme.Dark
import fr.coloc.app.ui.theme.Light

@Composable
internal fun Members(data: WidgetContent) {
    Row {
        data.rows.take(4).forEachIndexed { index, member ->
            val background = when {
                member.detail != "home" -> ColorProvider(Light.selected, Dark.selected)
                index == 0 -> primary
                else -> sage
            }
            Avatar(member.badge.ifBlank { member.title.take(2).uppercase() }, background)
            Spacer(GlanceModifier.width(2.dp))
        }
    }
    val home = data.rows.filter { it.detail == "home" }
    if (home.isNotEmpty()) {
        Spacer(GlanceModifier.height(6.dp))
        Label(home.joinToString(AppText.get(R.string.and_separator)) { it.title }, 15, bold = true)
    }
}
