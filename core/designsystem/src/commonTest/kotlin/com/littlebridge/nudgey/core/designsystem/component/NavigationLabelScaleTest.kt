package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
