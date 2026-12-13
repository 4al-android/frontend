package fr.coloc.app.ui.courses

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.repository.Debt
import fr.coloc.app.data.repository.ExpensesData
import fr.coloc.app.data.repository.MemberBalance
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Caption
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.expenses.euros
import fr.coloc.app.ui.expenses.initials
import fr.coloc.app.ui.expenses.monthLabel
import fr.coloc.app.ui.expenses.signedEuros
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors
import java.util.Locale

@Composable
internal fun memberAvatarColor(name: String): Color =
    listOf(colors.second, colors.accent, colors.third)[Math.floorMod(name.hashCode(), 3)]

@Composable
internal fun SharedExpensesCard(expenses: ExpensesData, onBalance: () -> Unit, modifier: Modifier = Modifier) {
    val month = monthLabel(expenses.month).substringBefore(' ').uppercase(AppText.locale)
    Panel(modifier.fillMaxWidth(), 32.dp) {
        Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Caption(stringResource(R.string.expenses_shared_month, month))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Label(String.format(Locale.FRANCE, "%.2f", expenses.total), 40, 800, modifier = Modifier.alignByBaseline(),
                            line = 48, tracking = -0.8)
                        Label("€", 18, 700, colors.muted, Modifier.alignByBaseline())
                    }
                }
                Label(
                    stringResource(R.string.colocs_count, expenses.membersCount), 13, 700, colors.accentText,
                    Modifier.background(colors.greenBg, CircleShape).padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            PaidBar(expenses.members)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row {
                    Spacer(Modifier.weight(1f))
                    Caption(stringResource(R.string.expenses_paid))
                    Box(Modifier.width(92.dp), contentAlignment = Alignment.CenterEnd) { Caption(stringResource(R.string.expenses_balance)) }
                }
                expenses.members.forEach { MemberRow(it) }
            }
            val myId = expenses.members.firstOrNull { it.isMe }?.id
            expenses.debts.sortedByDescending { it.involvesMe }.forEach { debt ->
                Label(debtLabel(debt, myId), 14, 700, if (debt.involvesMe) colors.text else colors.muted)
            }
            val shape = RoundedCornerShape(26.dp)
            Row(
                Modifier.fillMaxWidth().height(52.dp).clip(shape).background(colors.raised).border(1.dp, colors.border, shape)
                    .clickable(role = Role.Button, onClick = onBalance),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            ) {
                Glyph(R.drawable.fig_euro, 20.dp, colors.text)
                Label(stringResource(R.string.expenses_settle_all), 15, 700)
            }
        }
    }
}

internal fun debtLabel(debt: Debt, myId: String?): String = when (myId) {
    debt.toId -> AppText.get(R.string.debt_owes_you, debt.from, debt.amount.euros())
    debt.fromId -> AppText.get(R.string.debt_you_owe, debt.amount.euros(), debt.to)
    else -> AppText.get(R.string.debt_owes, debt.from, debt.amount.euros(), debt.to)
}

@Composable
private fun PaidBar(members: List<MemberBalance>) {
    val payers = members.filter { it.paid > 0 }
    Row(Modifier.fillMaxWidth().height(10.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        if (payers.isEmpty()) Box(Modifier.weight(1f).height(10.dp).background(colors.raised, CircleShape))
        payers.forEach {
            Box(Modifier.weight(it.paid.toFloat()).height(10.dp).background(memberAvatarColor(it.name), CircleShape))
        }
    }
}

@Composable
private fun MemberRow(member: MemberBalance) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Initials(initials(member.name), memberAvatarColor(member.name), 36.dp, 13, member.photo)
        Label(if (member.isMe) stringResource(R.string.you) else member.name, 16, 700, modifier = Modifier.weight(1f))
        Label(member.paid.euros(), 14, 600, colors.muted)
        Box(Modifier.width(92.dp), contentAlignment = Alignment.CenterEnd) {
            Label(member.balance.signedEuros(), 14, 800, if (member.balance >= 0) colors.accentText else colors.warning)
        }
    }
}

internal val demoExpenses = ExpensesData(
    colocName = "Coloc Voltaire", month = "2026-11", membersCount = 4, total = 186.40,
    myPaid = 52.20, myShare = 46.60, myBalance = 5.60,
    members = listOf(
        MemberBalance("1", "Racim", 20.50, false, 67.10),
        MemberBalance("2", "Rémy", 5.60, true, 52.20),
        MemberBalance("3", "Erwan", -9.30, false, 37.30),
        MemberBalance("4", "Léa", -16.80, false, 29.80),
    ),
    debts = listOf(
        Debt("Léa", "Racim", 16.80, "4", "1"),
        Debt("Erwan", "Racim", 3.70, "3", "1"),
        Debt("Erwan", "Rémy", 5.60, "3", "2", involvesMe = true),
    ),
)

@ComponentPreviews
@Composable
private fun SharedExpensesCardPreview() = ColocTheme {
    SharedExpensesCard(demoExpenses, {}, Modifier.padding(16.dp))
}
