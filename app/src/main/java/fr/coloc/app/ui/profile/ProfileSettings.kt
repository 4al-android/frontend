package fr.coloc.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.data.model.ThemeMode
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Caption
import fr.coloc.app.ui.components.Glyph
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.Panel
import fr.coloc.app.ui.components.SegmentedChoice
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ProfileSettings(
    theme: ThemeMode,
    onTheme: (ThemeMode) -> Unit,
    onWidgets: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Panel(modifier.fillMaxWidth(), radius = 22.dp) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Caption("APPARENCE")
            SegmentedChoice(
                listOf(ThemeMode.SYSTEM to "Téléphone", ThemeMode.LIGHT to "Clair", ThemeMode.DARK to "Sombre"),
                theme, onTheme,
            )
        }
        if (onWidgets != null) {
            HorizontalDivider(color = colors.border)
            SettingsLink(R.drawable.fig_home, "Widgets", "Ajoute la coloc à ton écran d’accueil", onWidgets)
        }
    }
}

@Composable
private fun SettingsLink(icon: Int, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(36.dp).background(colors.raised, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) { Glyph(icon, 18.dp, colors.text) }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Label(title, 15, 700)
            Label(subtitle, 12, 500, colors.muted)
        }
        Glyph(R.drawable.fig_chevron_right, 18.dp, colors.muted)
    }
}

@ComponentPreviews
@Composable
private fun ProfileSettingsPreview() = PreviewPage {
    ProfileSettings(ThemeMode.SYSTEM, {}, {})
}
