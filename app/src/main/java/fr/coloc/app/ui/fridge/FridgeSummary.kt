package fr.coloc.app.ui.fridge

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.Category
import fr.coloc.app.ui.components.Caption
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.Stat
import fr.coloc.app.ui.theme.colors

@Composable
internal fun FridgeSummary(state: FridgeUiState) {
    val counts = state.categoryCounts
    val tints = listOf(colors.accent, colors.second, colors.third)
    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(21.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Stat(stringResource(R.string.fridge_stat_products), state.active.size.toString())
                Stat(stringResource(R.string.fridge_stat_expiring), state.alerts.toString(), stringResource(R.string.fridge_stat_expiring_suffix), colors.warning)
                Stat(stringResource(R.string.fridge_stat_restock), state.lowStock.toString(), color = colors.third)
            }
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Caption(stringResource(R.string.fridge_by_category))
                Row(
                    Modifier.fillMaxWidth().height(10.dp).background(colors.raised, CircleShape),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    counts.forEachIndexed { index, count ->
                        if (count > 0) {
                            Box(Modifier.weight(count.toFloat()).fillMaxHeight().background(tints[index], CircleShape))
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Category.entries.forEachIndexed { index, category ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(8.dp).background(tints[index], CircleShape))
                            Label("${stringResource(category.label)} ${counts[index]}", 12, 600, colors.muted)
                        }
                    }
                }
            }
        }
    }
}
