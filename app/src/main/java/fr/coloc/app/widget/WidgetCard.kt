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
import fr.coloc.app.data.model.WidgetKind

@Composable
internal fun WidgetCard(kind: WidgetKind, data: WidgetContent, modifier: GlanceModifier) {
    val compact = LocalSize.current.height < 145.dp
    Column(modifier.fillMaxSize().background(if (kind == WidgetKind.NEXT) sage else surface)
        .cornerRadius(28.dp).padding(if (compact) 10.dp else 16.dp)) {
        CardHeader(kind, data)
        if (kind in listOf(WidgetKind.NEXT, WidgetKind.EXPENSES) && !compact) Spacer(GlanceModifier.defaultWeight())
        Spacer(GlanceModifier.height(if (compact) 4.dp else 8.dp))
        when (kind) {
            WidgetKind.SHOPPING -> ShoppingItems(data, compact)
            WidgetKind.FRIDGE -> FridgeItems(data, compact)
            WidgetKind.CHAT -> Messages(data)
            WidgetKind.PRESENCE -> Members(data)
            WidgetKind.EXPENSES -> if (data.value.isNotBlank()) {
                Label(AppText.get(R.string.widget_expenses_caption), 10, muted, true)
                Spacer(GlanceModifier.height(if (compact) 2.dp else 10.dp))
                Label(data.value, if (compact) 22 else 28, bold = true)
            }
            WidgetKind.NEXT -> {
                Label(data.value, if (compact) 22 else 28, white, true)
                data.rows.firstOrNull()?.let {
                    Spacer(GlanceModifier.height(if (compact) 2.dp else 8.dp))
                    Label(it.title, 13, white, true)
                    Spacer(GlanceModifier.height(if (compact) 2.dp else 8.dp))
                    Badge(if (it.badge.isEmpty()) AppText.get(R.string.widget_see_task) else AppText.get(R.string.widget_validate_at, it.badge), white, sage, R.drawable.fig_check)
                }
            }
            WidgetKind.TASKS -> {
                if (data.value.isNotEmpty()) Label(AppText.get(R.string.widget_to_do, data.value), 24, bold = true)
                data.rows.take(if (compact) 1 else 2).forEach {
                    Spacer(GlanceModifier.height(4.dp))
                    Label("●  ${it.title} · ${it.detail}", 12, muted)
                }

            }
        }
        if (data.note.isNotEmpty()) {
            Spacer(GlanceModifier.height(4.dp))
            if (kind == WidgetKind.EXPENSES && data.value.isNotEmpty()) Badge(data.note)
            else Label(data.note, 12, if (kind == WidgetKind.NEXT) white else muted, lines = 2)
        }
    }
}

@Composable
private fun CardHeader(kind: WidgetKind, data: WidgetContent) {
    val icon = when (kind) {
        WidgetKind.TASKS, WidgetKind.NEXT -> R.drawable.fig_tasks
        WidgetKind.CHAT -> R.drawable.fig_message
        WidgetKind.FRIDGE -> R.drawable.fig_fridge
        WidgetKind.EXPENSES -> R.drawable.fig_euro
        WidgetKind.PRESENCE -> R.drawable.fig_home
        WidgetKind.SHOPPING -> R.drawable.fig_basket
    }
    val trailingIcon = kind == WidgetKind.EXPENSES || kind == WidgetKind.NEXT
    Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (!trailingIcon) {
            Glyph(icon, 16)
            Spacer(GlanceModifier.width(7.dp))
        }
        val heading = when (kind) {
            WidgetKind.CHAT -> data.heading.ifBlank { kind.title }
            WidgetKind.EXPENSES -> data.rows.firstOrNull()?.title ?: kind.title
            WidgetKind.NEXT -> kind.title.uppercase()
            else -> kind.title
        }
        Label(heading, if (kind == WidgetKind.NEXT) 11 else 14, if (kind == WidgetKind.NEXT) white else ink, true)
        if (kind in listOf(WidgetKind.SHOPPING, WidgetKind.CHAT) && data.value.isNotEmpty()) {
            Spacer(GlanceModifier.width(7.dp))
            Badge(data.value)
        }
        Spacer(GlanceModifier.defaultWeight())
        when {
            kind == WidgetKind.NEXT -> TaskBinIcon()
            trailingIcon -> Glyph(icon, 16, accent)
            kind == WidgetKind.SHOPPING || kind == WidgetKind.CHAT -> Box(
                GlanceModifier.size(30.dp).background(primary).cornerRadius(15.dp), contentAlignment = Alignment.Center) {
                Glyph(if (kind == WidgetKind.SHOPPING) R.drawable.fig_add else R.drawable.fig_send, 14, white)
            }
            kind == WidgetKind.FRIDGE && data.value.isNotEmpty() -> Label(AppText.get(R.string.widget_products, data.value), 10, muted, true)
        }
    }
}

private val WidgetKind.title: String get() = when (this) {
    WidgetKind.TASKS -> AppText.get(R.string.widget_tasks)
    WidgetKind.NEXT -> AppText.get(R.string.widget_next)
    WidgetKind.PRESENCE -> AppText.get(R.string.widget_presence)
    WidgetKind.SHOPPING -> AppText.get(R.string.widget_shopping)
    WidgetKind.CHAT -> AppText.get(R.string.widget_chat)
    WidgetKind.FRIDGE -> AppText.get(R.string.widget_fridge)
    WidgetKind.EXPENSES -> AppText.get(R.string.widget_expenses)
}
