package com.littlebridge.nudgey

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.math.hypot
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Both launcher choices must resolve to adaptive icons on modern Android. */
@RunWith(AndroidJUnit4::class)
class LauncherIconResourcesTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    private data class LayerRender(
        val minX: Int,
        val minY: Int,
        val maxX: Int,
        val maxY: Int,
        val maxRadius: Float,
        val farthest: String,
    )

    @Test
    fun classicAndOceanLauncherIconsAreAdaptive() {
        val ids = listOf(
            R.mipmap.ic_launcher,
            R.mipmap.ic_launcher_round,
            R.mipmap.ic_launcher_ocean,
            R.mipmap.ic_launcher_ocean_round,
        )
        ids.forEach { id ->
            val drawable = ContextCompat.getDrawable(context, id)
            assertTrue("$id is not an adaptive icon", drawable is AdaptiveIconDrawable)
        }
    }

    /**
     * Adaptive layers only render the inner 72 of their 108 viewport, and
     * launchers crop that to a mask. A mark that reaches the edge gets cut off
     * on a fresh install, so the classic art must sit inside the 66dp safe
     * circle.
     */
    @Test
    fun classicLayersStayInsideSafeZone() {
        val classic = ContextCompat.getDrawable(context, R.mipmap.ic_launcher) as AdaptiveIconDrawable
        val layers = buildList {
            add("foreground" to requireNotNull(classic.foreground))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add("monochrome" to requireNotNull(classic.monochrome))
            }
        }

        // 108 viewport units -> 432px, so the 33-unit safe radius is 132px.
        val size = 432
        val safeRadius = size * (33f / 108f)
        layers.forEach { (name, layer) ->
            val render = renderLayer(layer, size)
            assertTrue(
                "classic $name reaches ${render.maxRadius.toInt()}px from center at " +
                    "${render.farthest} (${render.minX}, ${render.minY})-(${render.maxX}, " +
                    "${render.maxY}); safe radius is ${safeRadius.toInt()}px",
                render.maxRadius <= safeRadius + 2f,
            )
        }
    }

    /** Themed (monochrome) art must at least stay inside the visible viewport. */
    @Test
    fun oceanMonochromeStaysInsideVisibleViewport() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val ocean = ContextCompat.getDrawable(context, R.mipmap.ic_launcher_ocean) as AdaptiveIconDrawable
        val monochrome = requireNotNull(ocean.monochrome)

        val size = 432
        val edge = (18f / 108f * size).toInt()
        val render = renderLayer(monochrome, size)
        assertTrue(
            "ocean monochrome bleeds to (${render.minX}, ${render.minY})-(${render.maxX}, " +
                "${render.maxY}); visible viewport is $edge..${size - edge}",
            render.minX >= edge - 1 && render.minY >= edge - 1 &&
                render.maxX <= size - edge + 1 && render.maxY <= size - edge + 1,
        )
    }

    /**
     * The Ocean foreground is a full-bleed bitmap. It must be padded to the
     * central visible viewport (432 of 648px) or launcher masks crop the art.
     */
    @Test
    fun oceanForegroundIsPaddedToVisibleViewport() {
        val ocean = ContextCompat.getDrawable(context, R.mipmap.ic_launcher_ocean) as AdaptiveIconDrawable
        val foreground = requireNotNull(ocean.foreground)

        val size = 648
        val inset = 108
        val render = renderLayer(foreground, size)
        assertTrue(
            "ocean foreground bleeds to (${render.minX}, ${render.minY})-(${render.maxX}, " +
                "${render.maxY}); content must stay within $inset..${size - inset}",
            render.minX >= inset && render.minY >= inset &&
                render.maxX < size - inset && render.maxY < size - inset,
        )
    }

    /** Opaque bounds and maximum center distance of a layer rendered at [size]. */
    private fun renderLayer(layer: Drawable, size: Int): LayerRender {
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            layer.setBounds(0, 0, size, size)
            layer.draw(canvas)

            val pixels = IntArray(size * size)
            bitmap.getPixels(pixels, 0, size, 0, 0, size, size)
            var minX = size
            var minY = size
            var maxX = -1
            var maxY = -1
            var maxRadius = 0f
            var farthest = ""
            for (y in 0 until size) {
                for (x in 0 until size) {
                    if (pixels[y * size + x] ushr 24 < 8) continue
                    if (x < minX) minX = x
                    if (y < minY) minY = y
                    if (x > maxX) maxX = x
                    if (y > maxY) maxY = y
                    val distance = hypot((x + 0.5f) - size / 2f, (y + 0.5f) - size / 2f)
                    if (distance > maxRadius) {
                        maxRadius = distance
                        farthest = "($x, $y)"
                    }
                }
            }
            assertTrue("layer rendered empty", maxX >= minX && maxY >= minY)
            return LayerRender(minX, minY, maxX, maxY, maxRadius, farthest)
        } finally {
            bitmap.recycle()
        }
    }
}
