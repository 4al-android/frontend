package fr.coloc.app.ui.expenses

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.AppText
import fr.coloc.app.R
import fr.coloc.app.data.repository.ExpensesData
import fr.coloc.app.ui.components.Caption
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ExpensesHeader(data: ExpensesData?, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(R.drawable.fig_arrow_back, stringResource(R.string.back), onBack)
            Box(Modifier.weight(1f))
            if (data != null && data.month.isNotBlank()) {
                Row(
                    Modifier.clip(RoundedCornerShape(50)).background(colors.raised)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) { Label(monthLabel(data.month), 13, 700) }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (data != null) {
                val parts = listOfNotNull(data.colocName.takeIf { it.isNotBlank() }, stringResource(R.string.colocs_count, data.membersCount))
                Caption(parts.joinToString(" · ").uppercase(AppText.locale))
            }
            Label(stringResource(R.string.home_expenses), 30, 800, line = 41, tracking = -0.6)
        }
    }
}
