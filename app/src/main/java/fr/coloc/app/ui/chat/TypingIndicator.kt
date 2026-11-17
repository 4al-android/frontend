package fr.coloc.app.ui.chat

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import fr.coloc.app.ui.ComponentPreviews
import fr.coloc.app.ui.components.Initials
import fr.coloc.app.ui.theme.ColocTheme
import fr.coloc.app.ui.theme.colors

/** Avatar du coloc qui écrit et bulle à trois points qui pulsent. */
@Composable
internal fun TypingIndicator(initials: String, name: String, modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition("typing").animateFloat(
        initialValue = 0f, targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Restart), label = "dots",
    )
    Row(
        modifier.semantics { contentDescription = "$name écrit…" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Initials(initials, colors.second, 40.dp, 14)
        Row(
            Modifier.background(colors.card, RoundedCornerShape(24.dp)).padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(3) { index ->
                val active = pulse.toInt() == index
                Box(Modifier.size(9.dp).alpha(if (active) 1f else 0.4f).background(colors.muted, CircleShape))
            }
        }
    }
}

@ComponentPreviews
@Composable
private fun TypingIndicatorPreview() = ColocTheme {
    TypingIndicator("RA", "Racim", Modifier.padding(16.dp))
}
