package fr.coloc.app.ui.expenses

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.R
import fr.coloc.app.data.repository.Debt
import fr.coloc.app.data.repository.ExpensesData
import fr.coloc.app.data.repository.MemberBalance
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LoadingIndicator
import fr.coloc.app.ui.components.LocalOfflineReadOnly
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ExpensesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExpensesViewModel = viewModel(factory = ExpensesViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ExpensesContent(state, onBack, onRetry = viewModel::load, onSettle = viewModel::settle, modifier = modifier)
}

@Composable
private fun ExpensesContent(
    state: ExpensesUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSettle: (Debt) -> Unit,
    modifier: Modifier = Modifier,
) {
    val data = state.data
    val readOnly = LocalOfflineReadOnly.current

    Column(modifier, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        ExpensesHeader(data, onBack)

        when {
            state.loading && data == null -> LoadingIndicator(stringResource(R.string.expenses_loading), Modifier.fillMaxSize())
            data == null -> {
                Label(state.error ?: stringResource(R.string.error_generic), 15, 600, colors.warning)
                Label(stringResource(R.string.retry), 15, 700, colors.accentText, Modifier.clickable(role = Role.Button, onClick = onRetry))
            }
            else -> Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                if (state.error != null) Label(state.error, 14, 600, colors.warning)
                BalanceCard(data)
                MemberBalancesSection(data.members)
                SettlementsSection(data.debts, state.settling, onSettle, readOnly)
            }
        }
    }
}

@PagePreviews
@Composable
private fun ExpensesPreview() = PreviewPage {
    val data = ExpensesData(
        "Coloc Voltaire", "2026-11", 4, 186.40, 52.20, 46.60, 5.60,
        listOf(
            MemberBalance("1", "Racim", 20.50, false), MemberBalance("2", "Toi", 5.60, true),
            MemberBalance("3", "Erwan", -9.30, false), MemberBalance("4", "Léa", -16.80, false),
        ),
        listOf(Debt("Erwan", "Toi", 5.60, involvesMe = true), Debt("Léa", "Racim", 16.80)),
    )
    ExpensesContent(ExpensesUiState(loading = false, data = data), {}, {}, {}, Modifier.fillMaxSize())
}
