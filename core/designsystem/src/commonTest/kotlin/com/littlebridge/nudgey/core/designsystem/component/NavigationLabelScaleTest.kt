package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NavigationLabelScaleTest {

    @Test
    fun `bottom bar keeps approved height at normal scale and grows for two-line labels`() {
        assertEquals(76.dp, bottomNavBarHeight(1f))
        assertEquals(88.dp, bottomNavBarHeight(1.3f))
        assertEquals(96.dp, bottomNavBarHeight(1.5f))
        assertEquals(116.dp, bottomNavBarHeight(2f))
    }

    @Test
    fun `bottom bar height never shrinks or grows without bound`() {
        assertEquals(76.dp, bottomNavBarHeight(0.8f))
        assertEquals(156.dp, bottomNavBarHeight(3f))
        assertEquals(156.dp, bottomNavBarHeight(4f))
        assertEquals(100.dp, bottomNavBarHeight(2f, baseHeight = 60.dp))
    }

    @Test
    fun `rail targets grow with scaled labels and stay capped`() {
        assertEquals(64.dp, navigationRailItemHeight(1f))
        assertEquals(80.dp, navigationRailItemHeight(1.5f))
        assertEquals(96.dp, navigationRailItemHeight(2f))
        assertEquals(128.dp, navigationRailItemHeight(3f))
        assertEquals(64.dp, navigationRailItemHeight(0.8f))
        assertEquals(128.dp, navigationRailItemHeight(4f))
    }

    @Test
    fun `labels collapse when the slot cannot fit the scaled text`() {
        // Slot widths include horizontal system insets (8 dp per side in the
        // layoutlib preview device; real portrait phones contribute 0):
        // 412 dp phone -> 87-91 dp, 360 dp -> 74-78 dp, 320 dp -> 64-68 dp.
        assertTrue(bottomNavLabelFits(87.dp, fontScale = 1.3f))
        assertTrue(bottomNavLabelFits(78.dp, fontScale = 1.3f)) // no-inset 360 dp; widest label is ~69 dp
        assertFalse(bottomNavLabelFits(74.dp, fontScale = 1.3f)) // inset 360 dp
        assertFalse(bottomNavLabelFits(64.dp, fontScale = 1.3f)) // 320 dp collision case
        assertTrue(bottomNavLabelFits(91.dp, fontScale = 1f))
    }

    @Test
    fun `labels never render above the documented font-scale ceiling`() {
        assertTrue(bottomNavLabelFits(200.dp, fontScale = 1.5f))
        assertFalse(bottomNavLabelFits(200.dp, fontScale = 1.6f))
        assertFalse(bottomNavLabelFits(200.dp, fontScale = 2f))
    }

    @Test
    fun `label budget follows the shipped type metrics`() {
        assertEquals(61.dp, minimumLabelSlotWidth(1f))
        assertTrue(minimumLabelSlotWidth(1.3f) in 76.dp..77.dp)
        assertTrue(minimumLabelSlotWidth(1.5f) in 87.dp..88.dp)
        assertTrue(minimumLabelSlotWidth(0.5f) in 52.dp..54.dp)
        assertEquals(minimumLabelSlotWidth(3f), minimumLabelSlotWidth(4f))
    }
}
