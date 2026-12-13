package fr.coloc.app.data.repository

import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.local.ColocDatabase
import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.data.model.WidgetEntry
import fr.coloc.app.data.model.WidgetKind
import fr.coloc.app.data.remote.api.WidgetsApi
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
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
        WidgetEntry(item.name, item.ownerLabel, daysLabel(item.daysLeft))
    }) }
    WidgetKind.EXPENSES -> expenses(cid).let {
        val money = NumberFormat.getCurrencyInstance(Locale.FRANCE).apply { currency = Currency.getInstance(it.currency) }
        WidgetContent(money.format(it.totalCents / 100.0), listOf(WidgetEntry(it.month)), AppText.get(R.string.widget_balance, (if (it.myBalanceCents > 0) "+" else "") + money.format(it.myBalanceCents / 100.0)))
    }

}

internal suspend fun ColocDatabase.localCard(kind: WidgetKind, today: LocalDate = LocalDate.now()): WidgetContent? {
    val coloc = colocations().active() ?: return null
    val cid = coloc.id
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val myOpenTasks = tasks().between(cid, monday.toString(), monday.plusDays(7).toString())
        .filter { it.assigneeId == coloc.myUserId && it.status in setOf("todo", "overdue") }
    return when (kind) {
        WidgetKind.TASKS -> WidgetContent(myOpenTasks.size.toString(), myOpenTasks.map { WidgetEntry(it.title, it.dueLabel) })
        WidgetKind.NEXT -> myOpenTasks.firstOrNull()?.let { WidgetContent(it.dueLabel, listOf(WidgetEntry(it.title, badge = localTime(it.dueAt)))) }
            ?: WidgetContent(AppText.get(R.string.widget_up_to_date), note = AppText.get(R.string.widget_no_task))
        WidgetKind.PRESENCE -> colocations().members(cid).let { members ->
            WidgetContent(members.count { it.presence == "home" }.toString(), members.map { WidgetEntry(it.firstName, it.presence.orEmpty()) })
        }
        WidgetKind.SHOPPING -> shopping().toBuy(cid).let { items -> WidgetContent(items.size.toString(), items.map { WidgetEntry(it.name) }) }
        WidgetKind.CHAT -> WidgetContent(rows = messages().messages(cid).filterNot { it.deleted }.takeLast(3).reversed().map {
            WidgetEntry(it.senderName ?: AppText.get(R.string.coloc_fallback), it.content.orEmpty(), localTime(it.createdAt))
        }, heading = coloc.name)
        WidgetKind.FRIDGE -> fridge().items(cid).let { items ->
            WidgetContent(items.size.toString(), items.filter { (it.daysLeft ?: Int.MAX_VALUE) <= 3 }.sortedBy { it.daysLeft }.map {
                WidgetEntry(it.name, it.ownerName.orEmpty(), daysLabel(it.daysLeft))
            })
        }
        WidgetKind.EXPENSES -> WidgetContent(note = AppText.get(R.string.widget_offline_unavailable))
    }
}

private fun daysLabel(days: Int?): String = days?.let { if (it == 1) AppText.get(R.string.tomorrow) else AppText.get(R.string.days_short, it) }.orEmpty()

private fun localTime(stamp: String?): String = try {
    stamp?.let { Instant.parse(it).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("HH:mm")) }.orEmpty()
} catch (_: java.time.format.DateTimeParseException) {
    ""
}
