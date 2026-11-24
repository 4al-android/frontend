package fr.coloc.app.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.*
import fr.coloc.app.R
import fr.coloc.app.data.model.WidgetContent
import fr.coloc.app.ui.theme.WidgetMapColors

@Composable
internal fun NearbyCard(data: WidgetContent, modifier: GlanceModifier) {
    val size = LocalSize.current
    val colors = WidgetMapColors.forConfiguration(LocalContext.current.resources.configuration)
    val streets = remember(colors) { mapBackground(colors) }
    Box(modifier.fillMaxSize().cornerRadius(28.dp)) {
        Image(ImageProvider(streets), null, GlanceModifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
        val positions = listOf(198 to 8, 268 to 73, 173 to 88)
        data.rows.take(3).forEachIndexed { index, marker ->
            val (x, y) = positions[index]
            val diameter = minOf(size.width * (64f / 364), size.height * (64f / 170))
            Box(GlanceModifier.padding(start = size.width * (x / 364f), top = size.height * (y / 170f))) {
                Row(GlanceModifier.size(diameter).background(listOf(sage, green, primary)[index]).cornerRadius(diameter / 2),
                    verticalAlignment = Alignment.CenterVertically, horizontalAlignment = Alignment.CenterHorizontally) {
                    Glyph(R.drawable.fig_members, 12, white)
                    Spacer(GlanceModifier.width(3.dp))
                    Label(marker.title, 11, white, true)
                }
            }
        }
        Box(GlanceModifier.padding(12.dp)) {
            Column(GlanceModifier.background(surface).cornerRadius(20.dp).padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Glyph(R.drawable.fig_map, 14)
                    Spacer(GlanceModifier.width(6.dp))
                    Label("Colocs proches", 13, bold = true)
                }
                Spacer(GlanceModifier.height(4.dp))
                Label(listOf(data.value, data.note).filter(String::isNotBlank).joinToString(" · "), 11, muted)
            }
        }
    }
}

private val buildings = listOf(
    Rect(-10f, 6f, 8f, 32f), Rect(-10f, 50f, 16f, 64f), Rect(-10f, 138f, 16f, 158f),
    Rect(42f, 94f, 68f, 120f), Rect(42f, 138f, 76f, 164f), Rect(94f, 50f, 112f, 64f),
    Rect(94f, 138f, 128f, 158f), Rect(146f, 6f, 180f, 20f), Rect(146f, 94f, 172f, 108f),
    Rect(146f, 138f, 164f, 158f), Rect(198f, 6f, 216f, 26f), Rect(198f, 50f, 232f, 76f),
    Rect(198f, 94f, 216f, 108f), Rect(250f, 6f, 276f, 32f), Rect(250f, 50f, 284f, 64f),
    Rect(250f, 94f, 284f, 120f), Rect(302f, 6f, 336f, 32f), Rect(302f, 50f, 320f, 76f),
    Rect(354f, 6f, 380f, 26f), Rect(354f, 50f, 372f, 70f), Rect(354f, 94f, 380f, 120f),
    Rect(354f, 138f, 380f, 158f),
)

private fun mapBackground(colors: WidgetMapColors): android.graphics.Bitmap {
    val bitmap = ImageBitmap(364, 170)
    val canvas = Canvas(bitmap)
    val paint = Paint()
    paint.color = colors.base
    canvas.drawRect(Rect(0f, 0f, 364f, 170f), paint)
    paint.color = colors.building
    buildings.forEach { canvas.drawRoundRect(it.left, it.top, it.right, it.bottom, 3f, 3f, paint) }
    paint.color = colors.river
    paint.style = PaintingStyle.Stroke
    paint.strokeWidth = 14f
    val river = Path().apply { moveTo(0f, 120f); cubicTo(90f, 100f, 200f, 140f, 364f, 110f) }
    canvas.drawPath(river, paint)
    paint.color = colors.street
    paint.strokeWidth = 6f
    canvas.drawLine(Offset(120f, 0f), Offset(170f, 170f), paint)
    paint.strokeWidth = 5f
    canvas.drawLine(Offset(0f, 50f), Offset(364f, 70f), paint)
    return bitmap.asAndroidBitmap()
}
