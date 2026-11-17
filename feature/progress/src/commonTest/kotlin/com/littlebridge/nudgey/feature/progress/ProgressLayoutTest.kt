package com.littlebridge.nudgey.feature.progress

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class ProgressLayoutTest {

    @Test
    fun `metric cards grow with font scale`() {
        assertEquals(154.dp, progressMetricCardHeight(1f))
        assertEquals(154.dp, progressMetricCardHeight(1.15f))
        assertEquals(196.dp, progressMetricCardHeight(1.3f))
        assertEquals(236.dp, progressMetricCardHeight(2f))
    }
}
