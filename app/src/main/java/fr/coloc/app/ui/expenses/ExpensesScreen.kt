package fr.coloc.app.ui.expenses

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.R
import fr.coloc.app.data.repository.Debt
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LoadingIndicator
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.theme.colors
import java.util.Locale

// 1) Le "branchement" : récupère le ViewModel et l'état, puis appelle l'écran pur.
@Composable
internal fun ExpensesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExpensesViewModel = viewModel(factory = ExpensesViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ExpensesContent(state, onBack, viewModel::load, modifier)
}

// 2) L'écran pur : il reçoit un état et affiche. Il ne connaît ni le ViewModel ni l'API.
@Composable
private fun ExpensesContent(
    state: ExpensesUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(R.drawable.fig_arrow_back, "Retour", onBack)
            Label("Dépenses", 24, 800, modifier = Modifier.padding(start = 14.dp))
        }
        when {
            state.loading -> LoadingIndicator("Chargement des comptes…", Modifier.fillMaxSize())
            state.error != null -> {
                Label(state.error, 15, 600, colors.warning)
                Label("Réessayer", 15, 700, colors.accentText, Modifier.clickable(role = Role.Button, onClick = onRetry))
            }
            state.debts.isEmpty() -> Label("Tout le monde est à jour 🎉", 16, 600, colors.muted)
            else -> state.debts.forEach { DebtRow(it) }
        }
    }
}

@Composable
private fun DebtRow(debt: Debt) {
    Panel(Modifier.fillMaxWidth(), radius = 20.dp) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Label("${debt.from} doit à ${debt.to}", 16, 700, modifier = Modifier.weight(1f))
            Label(debt.amount.asEuros(), 18, 800, colors.accentText)
        }
    }
}

private fun Double.asEuros(): String = String.format(Locale.FRANCE, "%.2f €", this)

@PagePreviews
@Composable
private fun ExpensesPreview() = PreviewPage {
    ExpensesContent(
        ExpensesUiState(loading = false, debts = listOf(Debt("Jade", "Rémy", 12.5), Debt("Léa", "Rémy", 30.0))),
        {}, {}, Modifier.fillMaxSize(),
    )
}
