package fr.coloc.app.ui.tasks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fr.coloc.app.R
import fr.coloc.app.ui.components.Label
import fr.coloc.app.ui.theme.colors

@Composable
internal fun TaskStreakBanner(streakWeeks: Int) {
    val title = when (streakWeeks) {
        0 -> stringResource(R.string.streak_start)
        1 -> stringResource(R.string.streak_one)
        else -> stringResource(R.string.streak_many, streakWeeks)
    }
    val subtitle = stringResource(R.string.streak_subtitle, streakWeeks + 1)

    Row(
        Modifier.fillMaxWidth()
            .background(colors.accent, RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier.size(44.dp).background(Color.White, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            FlameGlyph(colors.accent, Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Label(title, 15, 800, Color.White, line = 20)
            Label(subtitle, 12, 500, Color.White.copy(alpha = 0.88f), line = 17)
        }
    }
}

@Composable
private fun FlameGlyph(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val outer = Path().apply {
            moveTo(w * 0.52f, h * 0.08f)
            cubicTo(w * 0.52f, h * 0.30f, w * 0.84f, h * 0.42f, w * 0.82f, h * 0.68f)
            cubicTo(w * 0.80f, h * 0.86f, w * 0.66f, h * 0.94f, w * 0.50f, h * 0.94f)
            cubicTo(w * 0.30f, h * 0.94f, w * 0.18f, h * 0.80f, w * 0.18f, h * 0.62f)
            cubicTo(w * 0.18f, h * 0.46f, w * 0.30f, h * 0.36f, w * 0.36f, h * 0.28f)
            cubicTo(w * 0.36f, h * 0.40f, w * 0.44f, h * 0.42f, w * 0.46f, h * 0.34f)
            cubicTo(w * 0.48f, h * 0.24f, w * 0.48f, h * 0.16f, w * 0.52f, h * 0.08f)
            close()
        }
        drawPath(
            path = outer,
            color = tint,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}
