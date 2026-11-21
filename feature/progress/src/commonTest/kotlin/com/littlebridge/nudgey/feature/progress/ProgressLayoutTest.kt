package com.littlebridge.nudgey.feature.progress

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class ProgressLayoutTest {

    @Test
    fun `chart scrub maps positions to bars and clamps`() {
        assertEquals(0, progressScrubIndex(0f, 100f, 4))
        assertEquals(1, progressScrubIndex(30f, 100f, 4))
        assertEquals(3, progressScrubIndex(99f, 100f, 4))
        assertEquals(3, progressScrubIndex(150f, 100f, 4))
        assertEquals(-1, progressScrubIndex(10f, 100f, 0))
    }

    @Test
    fun `chart grows with font scale`() {
        assertEquals(184.dp, progressChartHeight(1f))
        assertEquals(216.dp, progressChartHeight(1.3f))
        assertEquals(264.dp, progressChartHeight(2f))
    }

    @Test
    fun `repeated missing comparisons collapse to one note`() {
        assertEquals(false, shouldShareNoPriorNote(0))
        assertEquals(false, shouldShareNoPriorNote(1))
        assertEquals(true, shouldShareNoPriorNote(2))
        assertEquals(true, shouldShareNoPriorNote(4))
    }

    @Test
    fun `metric cards grow with font scale`() {
        assertEquals(154.dp, progressMetricCardHeight(1f))
        assertEquals(173.5.dp, progressMetricCardHeight(1.15f))
        assertEquals(193.dp, progressMetricCardHeight(1.3f))
        assertEquals(284.dp, progressMetricCardHeight(2f))
    }
}
