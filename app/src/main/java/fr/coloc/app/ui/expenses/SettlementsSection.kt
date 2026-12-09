package fr.coloc.app.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.repository.Debt
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.theme.colors

@Composable
internal fun SettlementsSection(debts: List<Debt>, busy: Boolean, onSettle: (Debt) -> Unit, readOnly: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Label(stringResource(R.string.settlements_title), 21, 800, line = 29, tracking = -0.42)
        if (debts.isEmpty()) {
            Label(stringResource(R.string.settlements_none), 15, 600, colors.muted)
        } else {
            Label(
                stringResource(if (debts.size > 1) R.string.settlements_count_many else R.string.settlements_count_one, debts.size),
                13, 600, colors.muted,
            )
            Panel(Modifier.fillMaxWidth(), radius = 24.dp) {
                debts.forEachIndexed { index, debt ->
                    if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.border))
                    DebtRow(debt, busy, onSettle, readOnly)
                }
            }
        }
    }
}

@Composable
private fun DebtRow(debt: Debt, busy: Boolean, onSettle: (Debt) -> Unit, readOnly: Boolean) {
    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Initials(initials(debt.from), colors.second, 28.dp, 10, debt.fromPhoto)
        Label("›", 14, 700, colors.muted, Modifier.padding(horizontal = 6.dp))
        Initials(initials(debt.to), colors.third, 28.dp, 10, debt.toPhoto)
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Label(stringResource(R.string.settlement_owes_to, debt.from, debt.to), 12, 600, colors.muted)
            Label(debt.amount.euros(), 17, 800)
        }
        if (debt.involvesMe && !readOnly) {
            Label(
                if (busy) "…" else stringResource(R.string.settle), 13, 700, Color.White,
                Modifier.clip(RoundedCornerShape(50)).background(colors.accent)
                    .clickable(enabled = !busy, role = Role.Button) { onSettle(debt) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
    }
}
