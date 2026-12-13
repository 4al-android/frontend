package fr.coloc.app.data.local

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import java.io.ByteArrayOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AvatarImageTest {
    private fun png(width: Int, height: Int): ByteArray = ByteArrayOutputStream().use { out ->
        Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            for (x in 0 until width step 7) for (y in 0 until height step 5) setPixel(x, y, Color.rgb(x % 256, y % 256, (x * y) % 256))
        }.compress(Bitmap.CompressFormat.PNG, 100, out)
        out.toByteArray()
    }

    private fun check(source: ByteArray) {
        val shrunk = shrinkImage(source)!!
        val decoded = BitmapFactory.decodeByteArray(shrunk, 0, shrunk.size)
        assertEquals(1024, maxOf(decoded.width, decoded.height))
        assertEquals(2f / 3f, decoded.height.toFloat() / decoded.width, 0.01f)
        assertTrue(shrunk.size < 1_000_000)
        assertTrue(shrunk.size < source.size)
    }

    @Test
    fun `une grande photo est réduite à 1024 px en JPEG de moins d'1 Mo`() = check(png(3000, 2000))

    @Test
    @Config(sdk = [27])
    fun `la réduction fonctionne aussi avant Android 9`() {
        val shrunk = shrinkImage(png(4096, 2731))!!
        val decoded = BitmapFactory.decodeByteArray(shrunk, 0, shrunk.size)
        assertTrue(maxOf(decoded.width, decoded.height) in 1024..2047)
        assertTrue(shrunk.size < 1_000_000)
    }

    @Test
    fun `une petite image garde sa taille`() {
        val shrunk = shrinkImage(png(300, 200))!!
        val decoded = BitmapFactory.decodeByteArray(shrunk, 0, shrunk.size)
        assertEquals(300, decoded.width)
    }

    @Test
    fun `un fichier qui n'est pas une image est refusé`() = assertNull(shrinkImage(byteArrayOf(1, 2, 3)))
}
