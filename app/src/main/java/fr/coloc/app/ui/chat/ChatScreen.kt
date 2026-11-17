package fr.coloc.app.ui.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.PagePreviews
import fr.coloc.app.ui.PreviewPage
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.components.RoundIcon
import fr.coloc.app.ui.theme.colors

@Composable
internal fun ChatScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    ChatContent(onBack, modifier)
}

@Composable
private fun ChatContent(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RoundIcon(R.drawable.fig_arrow_back, "Retour", onBack)
            Label("Messagerie", 24, 800, modifier = Modifier.padding(start = 14.dp))
        }
        Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
            Label("Aucun message pour le moment", 16, 600, colors.muted)
        }
    }
}

@PagePreviews
@Composable
private fun ChatPreview() = PreviewPage {
    ChatContent(onBack = {})
}
