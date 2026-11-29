package fr.coloc.app.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ColocSheet(
    sheet: ColocSheetState?,
    onFavorite: () -> Unit,
    onJoin: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    Column(
        modifier.fillMaxWidth().shadow(16.dp, shape).background(colors.card, shape)
            .navigationBarsPadding().padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Box(Modifier.align(Alignment.CenterHorizontally).size(40.dp, 4.dp).background(colors.border, CircleShape))
        if (sheet == null) {
            Label("Chargement de la coloc…", 16, 600, colors.muted, Modifier.padding(vertical = 24.dp))
            return@Column
        }
        var profileOpen by rememberSaveable(sheet.id) { mutableStateOf(false) }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(Modifier.size(60.dp).background(colors.greenBg, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) {
                Glyph(R.drawable.fig_home, 28.dp, colors.accentText)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Label(sheet.title, 24, 800, line = 30, tracking = -0.5)
                Label(sheet.subtitle, 15, 500, colors.muted)
            }
            MapRoundButton(
                R.drawable.fig_heart, if (sheet.isFavorite) "Retirer des favoris" else "Ajouter aux favoris", onFavorite,
                size = 48.dp, elevated = false,
                background = if (sheet.isFavorite) colors.warningBg else colors.raised,
                tint = if (sheet.isFavorite) colors.warning else colors.text,
            )
        }

        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            InfoChip(R.drawable.fig_members, sheet.membersLabel)
            InfoChip(R.drawable.fig_bed, sheet.roomsLabel, highlighted = sheet.hasRooms)
            sheet.rentLabel?.let { InfoChip(R.drawable.fig_euro, it) }
        }

        if (sheet.initials.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MemberAvatars(sheet.initials)
                Label(sheet.namesLabel, 15, 500, colors.muted)
            }
        }

        Row(
            Modifier.fillMaxWidth().background(colors.raised, RoundedCornerShape(16.dp)).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Glyph(R.drawable.fig_pin, 18.dp, colors.muted)
            Label("Position approximative : seul le quartier est affiché", 13, 500, colors.muted)
        }

        if (profileOpen) Label(sheet.description ?: "Cette coloc n'a pas encore de description.", 15, 500)

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { profileOpen = !profileOpen },
                modifier = Modifier.weight(1f).height(56.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
            ) { Label(if (profileOpen) "Masquer le profil" else "Voir le profil", 17, 700, Color.White) }
            MapRoundButton(
                R.drawable.fig_message, if (sheet.joinPending) "Demande envoyée" else "Demander à rejoindre", onJoin,
                size = 56.dp, elevated = false, background = colors.raised, enabled = !sheet.joinPending,
            )
        }
        if (sheet.joinPending) Label("Demande envoyée : l'admin de la coloc va te répondre.", 13, 600, colors.accentText)
    }
}

@Composable
private fun InfoChip(icon: Int, text: String, highlighted: Boolean = false) {
    val foreground = if (highlighted) colors.accentText else colors.text
    Row(
        Modifier.background(if (highlighted) colors.greenBg else colors.raised, CircleShape).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Glyph(icon, 18.dp, foreground)
        Label(text, 15, if (highlighted) 700 else 600, foreground)
    }
}

@Composable
private fun MemberAvatars(initials: List<String>) {
    val palette = listOf(colors.second, colors.third, colors.accent, colors.accentText)
    val size = 36.dp
    val step = 24.dp
    Box(Modifier.width(size + step * (initials.size - 1)).height(size)) {
        initials.forEachIndexed { i, text ->
            Box(
                Modifier.offset(x = step * i).size(size).background(palette[i % palette.size], CircleShape).border(2.dp, colors.card, CircleShape),
                contentAlignment = Alignment.Center,
            ) { Label(text, 12, 700, Color.White) }
        }
    }
}

internal val demoSheet = ColocSheetState(
    id = "lilas",
    title = "Coloc des Lilas",
    subtitle = "Belleville · Paris 20e · à 1,2 km",
    membersLabel = "5 colocs",
    roomsLabel = "1 chambre libre",
    hasRooms = true,
    rentLabel = "~ 620 € / mois",
    initials = listOf("CL", "MA", "JA", "SK"),
    namesLabel = "Clara, Malik, Jade et 2 autres",
    description = "Grand appart lumineux avec balcon, à deux pas du parc de Belleville.",
    isFavorite = false,
    joinPending = false,
)

@ComponentPreviews
@Composable
private fun ColocSheetPreview() = ColocTheme { ColocSheet(demoSheet, {}, {}) }

@ComponentPreviews
@Composable
private fun ColocSheetPendingPreview() = ColocTheme {
    ColocSheet(demoSheet.copy(isFavorite = true, joinPending = true, rentLabel = null, roomsLabel = "Complet", hasRooms = false), {}, {})
}

@ComponentPreviews
@Composable
private fun ColocSheetLoadingPreview() = ColocTheme { ColocSheet(null, {}, {}) }
