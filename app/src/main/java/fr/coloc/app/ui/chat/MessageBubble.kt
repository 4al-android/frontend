package fr.coloc.app.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

/** Bulle d'un message : verte à droite pour soi, blanche pour les autres. */
@Composable
internal fun MessageBubble(
    text: String?,
    mine: Boolean,
    modifier: Modifier = Modifier,
    deleted: Boolean = false,
    /** Dernière bulle du groupe : coin resserré côté expéditeur. */
    tail: Boolean = false,
    shared: (@Composable () -> Unit)? = null,
) {
    val small = if (tail) 6.dp else 24.dp
    val shape = RoundedCornerShape(24.dp, 24.dp, if (mine) small else 24.dp, if (mine) 24.dp else small)
    Column(
        modifier.widthIn(max = 300.dp).background(if (mine) colors.accent else colors.card, shape)
            .padding(horizontal = if (shared != null) 12.dp else 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        shared?.invoke()
        when {
            deleted -> Label("Message supprimé", 15, 500, if (mine) Color.White.copy(alpha = 0.7f) else colors.muted)
            text != null -> Label(
                text, 16, 500, if (mine) Color.White else colors.text,
                Modifier.padding(horizontal = if (shared != null) 6.dp else 0.dp), line = 22,
            )
        }
    }
}

@ComponentPreviews
@Composable
private fun MessageBubblePreview() = ColocTheme {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MessageBubble("Quelqu'un a vu mes clés ?", mine = false)
        MessageBubble("Je passe au Carrefour ce soir, il manque quoi ?", mine = true, tail = true)
        MessageBubble(null, mine = false, deleted = true)
        MessageBubble("Tout est dans la liste", mine = false, shared = {
            SharedEntityCard("Liste de courses", "5 articles · ~13,64 €")
        })
    }
}
