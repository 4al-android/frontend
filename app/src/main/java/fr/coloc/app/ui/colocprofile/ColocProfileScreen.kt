package fr.coloc.app.ui.colocprofile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.coloc.app.R
import fr.coloc.app.data.repository.ColocMember
import fr.coloc.app.data.repository.ColocProfileData
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Caption
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.LoadingIndicator
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.components.Stat
import fr.coloc.app.ui.theme.colors
import java.util.Locale

@Composable
internal fun ColocProfileScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ColocProfileViewModel = viewModel(factory = ColocProfileViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ColocProfileContent(state, onBack, onRetry = viewModel::load, modifier = modifier)
}

@Composable
private fun ColocProfileContent(
    state: ColocProfileUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val data = state.data
    Column(modifier, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(R.drawable.fig_arrow_back, stringResource(R.string.back), onBack)
            Label(stringResource(R.string.home_my_coloc), 20, 800, modifier = Modifier.padding(start = 14.dp))
        }
        when {
            state.loading && data == null -> LoadingIndicator(stringResource(R.string.coloc_loading), Modifier.fillMaxSize())
            data == null -> {
                Label(state.error ?: stringResource(R.string.error_generic), 15, 600, colors.warning)
                Label(stringResource(R.string.retry), 15, 700, colors.accentText, Modifier.clickable(role = Role.Button, onClick = onRetry))
            }
            else -> Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                ColocHeaderCard(data)
                StatsRow(data)
                if (data.inviteCode.isNotBlank()) InviteCodeCard(data.inviteCode)
                MembersSection(data.members)
            }
        }
    }
}

@Composable
private fun ColocHeaderCard(data: ColocProfileData) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(colors.accent),
            contentAlignment = Alignment.Center,
        ) {
            Glyph(R.drawable.fig_home, 28.dp, Color.White)
        }
        Label(data.name, 28, 800, line = 36, tracking = -0.5)
        if (data.address.isNotBlank()) {
            Label(data.address, 14, 600, colors.muted)
        }
        Label(
            stringResource(if (data.isPublic) R.string.coloc_public else R.string.coloc_private),
            12,
            700,
            colors.accentText,
            Modifier.clip(RoundedCornerShape(50)).background(colors.greenBg).padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun StatsRow(data: ColocProfileData) {
    Panel(Modifier.fillMaxWidth(), radius = 24.dp) {
        Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Stat(stringResource(R.string.coloc_stat_members), data.membersCount.toString())
            Stat(stringResource(R.string.coloc_stat_tasks), data.tasksPerWeek.toString())
            Stat(stringResource(R.string.coloc_stat_expenses), "${data.expensesMonthEuros} €")
        }
    }
}

@Composable
private fun InviteCodeCard(code: String) {
    Panel(Modifier.fillMaxWidth(), radius = 24.dp) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Caption(stringResource(R.string.coloc_invite_code))
            Label(code, 26, 800, colors.accentText, tracking = 1.5)
            Label(stringResource(R.string.coloc_invite_desc), 13, 600, colors.muted)
        }
    }
}

@Composable
private fun MembersSection(members: List<ColocMember>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Label(stringResource(R.string.coloc_members), 21, 800, line = 29, tracking = -0.42)
        Panel(Modifier.fillMaxWidth(), radius = 24.dp) {
            members.forEachIndexed { index, member ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(colors.border))
                MemberRow(member)
            }
        }
    }
}

@Composable
private fun MemberRow(member: ColocMember) {
    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Initials(
            member.name.take(2).uppercase(Locale.FRANCE),
            if (member.isMe) colors.accent else colors.second,
            36.dp,
            12,
            member.photo,
        )
        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Label(if (member.isMe) stringResource(R.string.coloc_member_me, member.name) else member.name, 15, 700)
            if (member.room.isNotBlank()) Label(member.room, 12, 600, colors.muted)
        }
        Label(
            stringResource(if (member.isHome) R.string.at_home else R.string.away),
            12,
            700,
            if (member.isHome) colors.accentText else colors.muted,
        )
    }
}

@PagePreviews
@Composable
private fun ColocProfilePreview() = PreviewPage {
    val data = ColocProfileData(
        name = "Coloc Voltaire",
        address = "12 rue Saint-Maur · 75011 Paris",
        isPublic = true,
        inviteCode = "VLT-4827",
        membersCount = 4,
        tasksPerWeek = 10,
        expensesMonthEuros = 186,
        members = listOf(
            ColocMember("1", "Rémy", "Chambre 1", isHome = true, isMe = true),
            ColocMember("2", "Racim", "Chambre 2", isHome = true, isMe = false),
            ColocMember("3", "Erwan", "Chambre 3", isHome = true, isMe = false),
            ColocMember("4", "Léa", "Chambre 4", isHome = false, isMe = false),
        ),
    )
    ColocProfileContent(ColocProfileUiState(loading = false, data = data), {}, {}, Modifier.fillMaxSize())
}
