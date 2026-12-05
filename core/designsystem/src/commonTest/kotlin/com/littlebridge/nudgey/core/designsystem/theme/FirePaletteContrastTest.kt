package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * WCAG AA checks for the Ember/Fire identity. The Fire palette is dark-only, so
 * the text ramp is checked against the Material background and surface rather
 * than an artwork overlay.
 */
class FirePaletteContrastTest {

    @Test
    fun `core fire text pairs meet wcag aa`() {
        assertAtLeast("onAccent/accent", FIRE_PALETTE.onAccent, FIRE_PALETTE.accent, 4.5)
        assertAtLeast("textHigh/background", FIRE_PALETTE.textHigh, FireColorScheme.background, 4.5)
        assertAtLeast("textMid/surface", FIRE_PALETTE.textMid, FireColorScheme.surface, 4.5)
        assertAtLeast("textLow/background", FIRE_PALETTE.textLow, FireColorScheme.background, 4.5)
        assertAtLeast("textLow/surface", FIRE_PALETTE.textLow, FireColorScheme.surface, 4.5)
        assertAtLeast("textFaint/background", FIRE_PALETTE.textFaint, FireColorScheme.background, 4.5)
        assertAtLeast("accentInk/background", FIRE_PALETTE.accentInk, FireColorScheme.background, 4.5)
        assertAtLeast("danger/background", FIRE_PALETTE.danger, FireColorScheme.background, 4.5)
    }

    @Test
    fun `fire control borders meet the non-text contrast floor`() {
        assertEquals(EmberControlBorder, FireColorScheme.outline)
        assertEquals(EmberControlBorder, FIRE_PALETTE.controlBorder)
        assertAtLeast("controlBorder/background", FIRE_PALETTE.controlBorder, FireColorScheme.background, 3.0)
        assertAtLeast("controlBorder/surface", FIRE_PALETTE.controlBorder, FireColorScheme.surface, 3.0)
        assertAtLeast(
            "controlBorder/surfaceElevated",
            FIRE_PALETTE.controlBorder,
            Color(0xFF2B1914),
            3.0,
        )
    }

    @Test
    fun `fire material error follows the readable danger token`() {
        assertEquals(EmberDanger, FireColorScheme.error)
        assertEquals(FIRE_PALETTE.danger, FireColorScheme.error)
    }

    @Test
    fun `fire action gradient runs accent to secondary`() {
        assertEquals(
            listOf(FIRE_PALETTE.accent, FIRE_PALETTE.accentSecondary),
            FIRE_PALETTE.actionGradient,
        )
        assertTrue(FIRE_PALETTE.actionGradient.size >= 2)
    }

    @Test
    fun `existing themes keep the solid accent action gradient`() {
        listOf(
            FOREST_PALETTE,
            OCEAN_PALETTE,
            OCEAN_LIGHT_PALETTE,
            LIGHT_PALETTE,
            DARK_PALETTE,
            DARK_PLAIN_PALETTE,
        ).forEach { palette ->
            assertEquals(listOf(palette.accent, palette.accent), palette.actionGradient)
        }
    }

    @Test
    fun `success token matches each identity's semantic green`() {
        assertEquals(GrowthGreen, FOREST_PALETTE.success)
        assertEquals(GrowthGreen, DARK_PALETTE.success)
        listOf(
            OCEAN_PALETTE,
            OCEAN_LIGHT_PALETTE,
            LIGHT_PALETTE,
            DARK_PLAIN_PALETTE,
        ).forEach { palette ->
            assertEquals(palette.accent, palette.success)
        }
    }

    private fun assertAtLeast(role: String, fg: Color, bg: Color, minimum: Double) {
        val ratio = contrastRatio(fg, bg)
        assertTrue(
            ratio >= minimum,
            "Fire $role contrast $ratio:1 is below $minimum:1",
        )
    }

    private fun contrastRatio(fg: Color, bg: Color): Double {
        val lighter = maxOf(fg.luminance(), bg.luminance())
        val darker = minOf(fg.luminance(), bg.luminance())
        return (lighter + 0.05) / (darker + 0.05)
    }
}
