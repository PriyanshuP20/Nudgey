package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * WCAG AA contrast checks for the semantic text ramp against the palette's
 * actual base and glass surfaces. These are the surfaces text is drawn on
 * before artwork scrims; artwork-backed screens add a screen overlay on top of
 * the darkest stop.
 */
class PaletteContrastTest {

    private val palettes = listOf(
        "Forest" to FOREST_PALETTE,
        "Ocean" to OCEAN_PALETTE,
        "Ocean Light" to OCEAN_LIGHT_PALETTE,
        "Simple Light" to LIGHT_PALETTE,
        "Plain Dark" to DARK_PLAIN_PALETTE,
        "Dark" to DARK_PALETTE,
    )

    @Test
    fun `primary and secondary text meet aa over every backdrop stop`() {
        palettes.forEach { (name, palette) ->
            palette.backdropGradient.forEach { background ->
                assertAtLeast(name, "textHigh", palette.textHigh, background, 4.5)
                assertAtLeast(name, "textMid", palette.textMid, background, 4.5)
            }
        }
    }

    @Test
    fun `tertiary text meets aa over the base and glass surfaces`() {
        palettes.forEach { (name, palette) ->
            val base = palette.backdropGradient.first()
            assertAtLeast(name, "textLow", palette.textLow, base, 4.5)
            assertAtLeast(
                name,
                "textLow/glass",
                palette.textLow,
                palette.glassOverlaySolid.compositeOver(base),
                4.5,
            )
        }
    }

    @Test
    fun `focus disclaimer text meets aa over the brightest ocean overlay`() {
        val focusBackdrop = OCEAN_PALETTE.screenOverlayBottom.compositeOver(Color(0xFF0A5A6E))
        assertAtLeast("Ocean", "focus disclaimer", OCEAN_PALETTE.textMid, focusBackdrop, 4.5)
    }

    @Test
    fun `navigation inactive labels and icons meet aa`() {
        palettes.forEach { (name, palette) ->
            val nav = palette.nav
            listOf(nav.barTop, nav.barBottom).forEach { background ->
                assertAtLeast(name, "nav icon", nav.inactiveIcon, background, 4.5)
                assertAtLeast(name, "nav label", nav.inactiveLabel, background, 4.5)
            }
        }
    }


    @Test
    fun `all text roles meet aa on both glass stops`() {
        palettes.forEach { (name, palette) ->
            val base = palette.backdropGradient.first()
            listOf(
                "glassTop" to palette.glassTintTop,
                "glassBottom" to palette.glassTintBottom,
                "glassOverlay" to palette.glassOverlaySolid,
            ).forEach { (surfaceName, tint) ->
                val background = tint.compositeOver(base)
                assertAtLeast(name, "textHigh/$surfaceName", palette.textHigh, background, 4.5)
                assertAtLeast(name, "textMid/$surfaceName", palette.textMid, background, 4.5)
                assertAtLeast(name, "textLow/$surfaceName", palette.textLow, background, 4.5)
            }
        }
    }

    @Test
    fun `primary controls and chart series meet contrast`() {
        palettes.forEach { (name, palette) ->
            assertAtLeast(name, "onAccent", palette.onAccent, palette.accent, 4.5)
            assertAtLeast(name, "onDanger", palette.onDanger, palette.danger, 4.5)
            val base = palette.backdropGradient.first()
            assertAtLeast(name, "accent icon", palette.accentInk, base, 3.0)
            assertAtLeast(name, "accent series", palette.accent, base, 3.0)
            assertAtLeast(name, "secondary series", palette.accentSecondary, base, 3.0)
            assertAtLeast(name, "tertiary series", palette.accentTertiary, base, 3.0)
            assertAtLeast(name, "danger icon", palette.danger, base, 3.0)
        }
    }

    @Test
    fun `navigation active state meets contrast on its fill`() {
        palettes.forEach { (name, palette) ->
            val nav = palette.nav
            listOf(nav.activeFillTop, nav.activeFillBottom).forEach { fill ->
                assertAtLeast(name, "active icon", nav.activeIcon, fill, 3.0)
                assertAtLeast(name, "active label", nav.activeLabel, fill, 3.0)
            }
        }
    }


    @Test
    fun `disabled text and active control borders meet non-text contrast`() {
        palettes.forEach { (name, palette) ->
            val base = palette.backdropGradient.first()
            val glass = palette.glassTintTop.compositeOver(base)
            assertAtLeast(name, "textFaint/base", palette.textFaint, base, 3.0)
            assertAtLeast(name, "textFaint/glass", palette.textFaint, glass, 3.0)
            val nav = palette.nav
            assertAtLeast(name, "active border", nav.activeBorder, nav.activeFillTop, 3.0)
        }
    }

    private fun assertAtLeast(name: String, role: String, fg: Color, bg: Color, minimum: Double) {
        val ratio = contrastRatio(fg, bg)
        assertTrue(
            ratio >= minimum,
            "$name $role contrast $ratio:1 is below ${minimum}:1",
        )
    }

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val foreground = fg.compositeOver(bg)
        val l1 = luminance(foreground)
        val l2 = luminance(bg)
        return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
    }

    private fun luminance(color: Color): Double {
        fun channel(value: Float): Double {
            val v = value.toDouble()
            return if (v <= 0.03928) v / 12.92 else ((v + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(color.red) +
            0.7152 * channel(color.green) +
            0.0722 * channel(color.blue)
    }

    private fun Color.compositeOver(background: Color): Color {
        val a = alpha
        if (a >= 1f) return this
        val inv = 1f - a
        return Color(
            red = red * a + background.red * inv,
            green = green * a + background.green * inv,
            blue = blue * a + background.blue * inv,
            alpha = 1f,
        )
    }
}
