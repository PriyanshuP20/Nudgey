package com.littlebridge.nudgey.feature.progress

import kotlin.test.Test
import kotlin.test.assertEquals

class ProgressWeeklyStripTest {

    @Test
    fun `weekly strip is capped at three segments`() {
        assertEquals(3, weeklyStripSegments(5))
        assertEquals(2, weeklyStripSegments(2))
        assertEquals(1, weeklyStripSegments(0))
    }
}
