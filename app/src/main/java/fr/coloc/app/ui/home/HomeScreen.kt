package fr.coloc.app.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.R
import fr.coloc.app.data.local.demoActivity
import fr.coloc.app.data.local.demoContributions
import fr.coloc.app.data.local.demoProducts
import fr.coloc.app.data.model.Owner
import fr.coloc.app.data.repository.DashboardWidgets
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Heading
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.components.Section
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ColumnScope.HomeScreen(
    onFridge: () -> Unit,
    onExpenses: () -> Unit,
    onProfile: () -> Unit,
    onNotifications: () -> Unit,
    onChat: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val widgets by viewModel.dashboardWidgets.collectAsStateWithLifecycle()
    HomeContent(state, widgets, onFridge, onExpenses, onProfile, onNotifications, onChat, viewModel::onThanks)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.HomeContent(
    state: HomeUiState,
    widgets: DashboardWidgets?,
    onFridge: () -> Unit,
    onExpenses: () -> Unit,
    onProfile: () -> Unit,
    onNotifications: () -> Unit,
    onChat: () -> Unit,
    onThanks: () -> Unit,
) {
    var showActivity by rememberSaveable { mutableStateOf(false) }
    Heading("Salut ${state.user.label}", "DIM. 1 NOVEMBRE") {
        RoundIcon(R.drawable.fig_message, "Messages non lus", onChat, badge = true)
        Box(Modifier.clip(CircleShape).clickable(role = Role.Button, onClickLabel = "Notifications", onClick = onNotifications)) {
            Glyph(
                if (colors.background == Color(0xFF0C1712)) R.drawable.fig_bell_dark else R.drawable.fig_bell,
                46.dp, description = "Notifications",
            )
        }
        Box(Modifier.clip(CircleShape).clickable(role = Role.Button, onClickLabel = "Profil", onClick = onProfile)) {
            Initials(state.user.initials, colors.accent, 46.dp, 17)
        }
    }
    WeeklyTasks(state)
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Shortcut("Carte", R.drawable.fig_pin, primary = true)
        Shortcut("Ma coloc", R.drawable.fig_members)
        Shortcut("Dépenses", R.drawable.fig_euro, onClick = onExpenses)
    }
    if (widgets != null) DashboardWidgets(widgets, onFridge, onExpenses, onChat)
    Section("À surveiller", "Frigo", onFridge)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        state.expiring?.let { product ->
            val days = product.expiresIn ?: 0
            val subtitle = when (days) {
                0 -> "Expire aujourd’hui"
                1 -> "Expire demain"
                else -> "Expire dans $days j"
            }
            AlertTile(product.name, subtitle, R.drawable.fig_warning, colors.warning, colors.warningBg,
                Modifier.weight(1f), onFridge)
        }
        state.lowStock?.let { product ->
            AlertTile("${product.name} ×${product.quantity}", "Bientôt épuisé", R.drawable.fig_package, colors.third,
                colors.greenBg, Modifier.weight(1f), onFridge)
        }
    }
    Section("Fil de la coloc", "Tout voir") { showActivity = true }
    ActivityCard(state.activity, onThanks)
    if (showActivity) {
        AlertDialog(
            onDismissRequest = { showActivity = false },
            title = { Label("Fil de la coloc", 21, 800) },
            text = { ActivityCard(state.activity, onThanks) },
            confirmButton = { TextButton(onClick = { showActivity = false }) { Label("Fermer", 14, 700) } },
        )
    }
}

@PagePreviews
@Composable
private fun HomePreview() = PreviewPage {
    HomeContent(homeUiState(Owner.Remy, demoContributions, demoActivity, demoProducts), null, {}, {}, {}, {}, {}, {})
}
