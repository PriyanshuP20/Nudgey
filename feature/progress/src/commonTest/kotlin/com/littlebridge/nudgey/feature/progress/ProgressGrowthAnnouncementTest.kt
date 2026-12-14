package com.littlebridge.nudgey.feature.progress

import kotlin.test.Test
import kotlin.test.assertEquals

class ProgressGrowthAnnouncementTest {

    @Test
    fun `each stage ordinal has a growth verb`() {
        // every ordinal 0..4 maps to a distinct verb; out-of-range clamps to the extremes
        val verbs = (0..4).map { growthAnnouncementVerb(it) }
        assertEquals(5, verbs.toSet().size)
        assertEquals(verbs.first(), growthAnnouncementVerb(-1))
        assertEquals(verbs.last(), growthAnnouncementVerb(99))
    }
}
