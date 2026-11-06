package fr.coloc.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.R
import fr.coloc.app.data.local.demoActivity
import fr.coloc.app.data.local.demoContributions
import fr.coloc.app.data.local.demoProducts
import fr.coloc.app.data.model.Activity
import fr.coloc.app.data.model.Contribution
import fr.coloc.app.data.model.Owner
import fr.coloc.app.ui.components.Caption
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Heading
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.components.Section
import fr.coloc.app.ui.components.Stat
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.theme.colors
import kotlin.math.roundToInt

@Composable
internal fun ColumnScope.HomeScreen(
    onFridge: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    HomeContent(state, onFridge, viewModel::onThanks)
}

/** Écran sans état : affiche l'UiState et remonte les clics. Utilisé tel quel par les previews. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.HomeContent(state: HomeUiState, onFridge: () -> Unit, onThanks: () -> Unit) {
    var showActivity by rememberSaveable { mutableStateOf(false) }
    Heading("Salut ${state.user.label}", "DIM. 1 NOVEMBRE") {
        RoundIcon(R.drawable.fig_message, "Messages non lus", badge = true)
        Glyph(
            if (colors.background == Color(0xFF0C1712)) R.drawable.fig_bell_dark else R.drawable.fig_bell,
            46.dp, description = "Notifications",
        )
        Initials(state.user.initials, colors.accent, 46.dp, 17)
    }
    WeeklyTasks(state)
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Shortcut("Carte", R.drawable.fig_pin, primary = true)
        Shortcut("Ma coloc", R.drawable.fig_members)
        Shortcut("Dépenses", R.drawable.fig_euro)
    }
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

@Composable
private fun memberColor(member: Owner) = when (member) {
    Owner.Remy -> colors.accent
    Owner.Racim -> colors.second
    else -> colors.third
}

@Composable
private fun WeeklyTasks(state: HomeUiState) {
    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(21.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Caption("TÂCHES DE LA COLOC · SEMAINE 45")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Label(state.tasksDone.toString(), 46, 800, modifier = Modifier.alignByBaseline(), line = 62, tracking = -0.92)
                        Label("/ ${state.tasksTotal} faites", 14, 600, colors.muted, Modifier.alignByBaseline())
                    }
                }
                Box(
                    Modifier.background(colors.accent, CircleShape).padding(horizontal = 11.dp, vertical = 6.dp),
                ) { Label("${(state.progress * 100).roundToInt()} %", 13, 700, Color.White, line = 18) }
            }
            Box(Modifier.fillMaxWidth().height(8.dp).background(colors.raised, CircleShape)) {
                Box(Modifier.fillMaxWidth(state.progress).fillMaxHeight().background(colors.accent, CircleShape))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                state.contributions.forEach { ContributionBar(it) }
            }
        }
    }
}

@Composable
private fun ContributionBar(contribution: Contribution) {
    val color = memberColor(contribution.member)
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val shape = RoundedCornerShape(14.dp)
        Box(Modifier.size(56.dp).background(colors.raised, shape), contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.fillMaxWidth().fillMaxHeight(contribution.done.toFloat() / contribution.total).background(color, shape))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Initials(contribution.member.initials, color, 28.dp, 11)
            Label("${contribution.done}/${contribution.total}", 11, 700, tracking = 0.55)
        }
    }
}

@Composable
private fun Shortcut(text: String, icon: Int, primary: Boolean = false) {
    val foreground = if (primary) Color.White else colors.text
    Row(
        Modifier.height(if (primary) 45.dp else 47.dp).background(if (primary) colors.accent else colors.raised, CircleShape)
            .border(1.dp, if (primary) Color.Transparent else colors.border, CircleShape)
            .padding(horizontal = if (primary) 18.dp else 17.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Glyph(icon, 18.dp, foreground)
        Label(text, 14, 700, foreground)
    }
}

@Composable
private fun AlertTile(
    title: String, subtitle: String, asset: Int, tint: Color, background: Color, modifier: Modifier, onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    Panel(modifier.clip(shape).clickable(role = Role.Button, onClick = onClick), 22.dp) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier.size(34.dp).background(background, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) { Glyph(asset, 18.dp, tint) }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Label(title, 14, 700, line = 19)
                Label(subtitle, 12, 600, tint, line = 16)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActivityCard(activity: Activity, onThanks: () -> Unit) {
    val extra = activity.articles - activity.items.size
    Panel(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Initials(activity.author.initials, memberColor(activity.author), 38.dp, 14)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Label("${activity.author.label} a fait les courses", 15, 700, line = 20)
                    Label("${activity.timeAgo} · ${activity.place}", 12, 500, colors.muted, line = 16)
                }
                Box(Modifier.size(38.dp).background(colors.raised, CircleShape), contentAlignment = Alignment.Center) {
                    Glyph(R.drawable.fig_basket_activity, 18.dp, colors.accentText)
                }
            }
            FlowRow(
                Modifier.fillMaxWidth().background(colors.raised, RoundedCornerShape(20.dp)).padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                (activity.items + if (extra > 0) listOf("+$extra") else emptyList()).forEach { item ->
                    Label(item, 12, 700, modifier = Modifier.background(colors.card, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 6.dp))
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Stat("ARTICLES", activity.articles.toString())
                Stat("TOTAL", "%d,%02d".format(activity.totalCents / 100, activity.totalCents % 100), "€")
                Stat("AU FRIGO", activity.inFridge.toString(), "/ ${activity.articles}", colors.accentText)
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onThanks),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Glyph(R.drawable.fig_heart, 18.dp, description = if (activity.thanked) "Retirer mon merci" else "Dire merci")
                    Label("${activity.thanks + if (activity.thanked) 1 else 0} mercis", 13, 700)
                }
                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                    activity.thankedBy.forEach { Initials(it.initials, memberColor(it), 28.dp, 11) }
                }
            }
        }
    }
}

@PagePreviews
@Composable
private fun HomePreview() = PreviewPage {
    HomeContent(homeUiState(Owner.Remy, demoContributions, demoActivity, demoProducts), {}, {})
}
