package fr.coloc.app.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.repository.MemberBalance
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.theme.colors
import kotlin.math.abs

@Composable
internal fun MemberBalancesSection(members: List<MemberBalance>) {
    val biggest = members.maxOfOrNull { abs(it.balance) } ?: 0.0
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Label(stringResource(R.string.expenses_balances), 21, 800, line = 29, tracking = -0.42)
        Panel(Modifier.fillMaxWidth(), radius = 24.dp) {
            members.forEachIndexed { index, member ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.border))
                MemberRow(member, biggest)
            }
        }
    }
}

@Composable
private fun MemberRow(member: MemberBalance, biggest: Double) {
    val positive = member.balance >= 0
    val color = if (positive) colors.accent else colors.warning
    Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Initials(initials(member.name), if (member.isMe) colors.accent else colors.second, 28.dp, 10, member.photo)
            Label(
                if (member.isMe) stringResource(R.string.you) else member.name, 15, 700,
                modifier = Modifier.weight(1f).padding(start = 10.dp),
            )
            Label(member.balance.signedEuros(), 15, 800, color)
        }
        BalanceBar(member.balance, biggest, color)
    }
}

@Composable
private fun BalanceBar(balance: Double, biggest: Double, color: androidx.compose.ui.graphics.Color) {
    val filled = if (biggest > 0) (abs(balance) / biggest).toFloat() / 2f else 0f
    val empty = 0.5f - filled
    val (left, right) = if (balance >= 0) 0.5f to empty else empty to 0.5f
    Row(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(colors.raised)) {
        if (left > 0f) Box(Modifier.weight(left))
        if (filled > 0f) Box(Modifier.weight(filled).fillMaxHeight().background(color))
        if (right > 0f) Box(Modifier.weight(right))
    }
}
