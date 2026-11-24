package fr.coloc.app.widget

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.layout.size

@Composable
internal fun TaskBinIcon() {
    val image = remember {
        val bitmap = ImageBitmap(48, 48)
        val canvas = Canvas(bitmap)
        canvas.scale(3f, 3f)
        val path = PathParser().parsePathString(
            "M2 4H14 M12.67 4V13.33Q12.67 14.67 11.33 14.67H4.67Q3.33 14.67 3.33 13.33V4 " +
                "M5.33 4V2.67Q5.33 1.33 6.67 1.33H9.33Q10.67 1.33 10.67 2.67V4"
        ).toPath()
        canvas.drawPath(path, Paint().apply {
            color = Color.White
            style = PaintingStyle.Stroke
            strokeWidth = 2f
            strokeCap = StrokeCap.Round
            strokeJoin = StrokeJoin.Round
        })
        ImageProvider(bitmap.asAndroidBitmap())
    }
    Image(image, null, GlanceModifier.size(16.dp))
}
