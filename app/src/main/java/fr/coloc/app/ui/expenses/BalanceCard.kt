package fr.coloc.app.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.repository.ExpensesData
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.colors

@Composable
internal fun BalanceCard(data: ExpensesData) {
    val white = Color.White
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(colors.accent).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Label(stringResource(R.string.balance_title), 11, 700, white.copy(alpha = .8f), Modifier.weight(1f), tracking = 0.45)
            Label(
                stringResource(if (data.myBalance >= 0) R.string.balance_owed_to_you else R.string.balance_you_owe), 12, 700, white,
                Modifier.clip(RoundedCornerShape(50)).background(white.copy(alpha = .18f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
        Label(data.myBalance.signedEuros(), 38, 800, white, tracking = -0.8)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallStat(stringResource(R.string.balance_total), data.total.euros(), Modifier.weight(1f))
            SmallStat(stringResource(R.string.balance_paid), data.myPaid.euros(), Modifier.weight(1f))
            SmallStat(stringResource(R.string.balance_share), data.myShare.euros(), Modifier.weight(1f))
        }
    }
}

@Composable
private fun SmallStat(label: String, value: String, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = .14f)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Label(label, 11, 600, Color.White.copy(alpha = .8f))
        Label(value, 14, 800, Color.White)
    }
}
