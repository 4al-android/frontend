package fr.coloc.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.data.repository.DashboardWidgets
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel

@Composable
internal fun ColumnScope.DashboardWidgets(
    data: DashboardWidgets,
    onFridge: () -> Unit,
    onExpenses: () -> Unit,
    onChat: () -> Unit,
) {
    Label("En un coup d’œil", 21, 800)
    WidgetCard("Tâches", "${data.tasks.todoCount} à faire", data.tasks.next.firstOrNull()?.let { "${it.title} · ${it.dueLabel}" } ?: "Rien de prévu")
    WidgetCard("Présence", data.presence.summaryLabel.ifBlank { "Aucun statut disponible" }, "${data.presence.home.size} à la maison · ${data.presence.away.size} absent(s)")
    WidgetCard("Courses", "${data.shopping.toBuyCount} article(s) à acheter", data.shopping.items.firstOrNull { it.status == "to_buy" }?.name ?: "La liste est à jour")
    WidgetCard("Messages", "${data.messages.unreadCount} non lu(s)", data.messages.last.firstOrNull()?.let { "${it.sender?.firstName ?: "Coloc"} : ${it.excerpt}" } ?: "Aucun message récent", onChat)
    WidgetCard("Frigo", "${data.fridge.productsCount} produit(s)", data.fridge.expiring.firstOrNull()?.let { "À consommer : ${it.name}" } ?: "Rien à consommer en urgence", onFridge)
    val balance = data.expenses.myBalanceCents / 100.0
    val balanceText = when {
        balance > 0 -> "On te doit ${"%.2f".format(balance)} €"
        balance < 0 -> "Tu dois ${"%.2f".format(-balance)} €"
        else -> "Comptes équilibrés"
    }
    WidgetCard("Dépenses · ${data.expenses.month}", "${"%.2f".format(data.expenses.totalCents / 100.0)} € dépensés", balanceText, onExpenses)
}

@Composable
private fun WidgetCard(title: String, value: String, detail: String, onClick: (() -> Unit)? = null) {
    Panel(
        Modifier.fillMaxWidth().clickable(enabled = onClick != null, role = Role.Button) { onClick?.invoke() },
        20.dp,
    ) {
        Column(Modifier.padding(horizontal = 17.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Label(title, 13, 700)
            Label(value, 17, 800)
            Label(detail, 12, 600)
        }
    }
}
