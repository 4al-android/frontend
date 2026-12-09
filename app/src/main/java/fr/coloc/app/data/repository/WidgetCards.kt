package fr.coloc.app.data.repository

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetEntry
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.data.remote.api.WidgetsApi
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

internal suspend fun WidgetsApi.loadCard(kind: WidgetKind, cid: String, name: String): WidgetContent = when (kind) {
    WidgetKind.TASKS -> tasks(cid).let { WidgetContent(it.todoCount.toString(), it.next.map { task -> WidgetEntry(task.title, task.dueLabel) }) }
    WidgetKind.NEXT -> nextTask(cid).task?.let { WidgetContent(it.dueLabel, listOf(WidgetEntry(it.title, badge = localTime(it.dueAt)))) } ?: WidgetContent(AppText.get(R.string.widget_up_to_date), note = AppText.get(R.string.widget_no_task))
    WidgetKind.PRESENCE -> presence(cid).let { WidgetContent(it.home.size.toString(), (it.home + it.work + it.away).map { member -> WidgetEntry(member.firstName, member.presence) }, it.summaryLabel) }
    WidgetKind.SHOPPING -> shopping(cid).let { WidgetContent(it.toBuyCount.toString(), it.items.map { item -> WidgetEntry(item.name, checked = item.status == "bought") }) }
    WidgetKind.CHAT -> messages(cid).let { data -> WidgetContent(data.unreadCount.toString(), data.last.map {
        WidgetEntry(it.sender?.firstName ?: AppText.get(R.string.coloc_fallback), it.excerpt, localTime(it.createdAt))
    }, heading = name) }
    WidgetKind.FRIDGE -> fridge(cid).let { WidgetContent(it.productsCount.toString(), it.expiring.map { item ->
        WidgetEntry(item.name, item.ownerLabel, item.daysLeft?.let { d -> if (d == 1) AppText.get(R.string.tomorrow) else AppText.get(R.string.days_short, d) }.orEmpty())
    }) }
    WidgetKind.EXPENSES -> expenses(cid).let {
        val money = NumberFormat.getCurrencyInstance(Locale.FRANCE).apply { currency = Currency.getInstance(it.currency) }
        WidgetContent(money.format(it.totalCents / 100.0), listOf(WidgetEntry(it.month)), AppText.get(R.string.widget_balance, (if (it.myBalanceCents > 0) "+" else "") + money.format(it.myBalanceCents / 100.0)))
    }

}


private fun localTime(stamp: String?): String = try {
    stamp?.let { Instant.parse(it).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm")) }.orEmpty()
} catch (_: java.time.format.DateTimeParseException) {
    ""
}
