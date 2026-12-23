package com.littlebridge.nudgey.feature.progress

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ProgressGrowthAnnouncementTest {

    @Test
    fun `each stage ordinal has a growth verb`() {
        // every ordinal 0..4 maps to a distinct verb; out-of-range clamps to the extremes
        val verbs = (0..4).map { growthAnnouncementVerb(it) }
        assertEquals(5, verbs.toSet().size)
        assertEquals(verbs.first(), growthAnnouncementVerb(-1))
        assertEquals(verbs.last(), growthAnnouncementVerb(99))
    }

    @Test
    fun `single-step predecessor is the last celebrated stage`() {
        assertEquals(2, growthAnnouncementPreviousStageOrdinal(2, 3))
        assertEquals(0, growthAnnouncementPreviousStageOrdinal(0, 1))
    }

    @Test
    fun `multi-stage jump announces its true predecessor`() {
        // lastCelebrated = 1, current = 4: the span is Growing -> Rooted,
        // not the assumed current - 1 (Blooming).
        assertEquals(1, growthAnnouncementPreviousStageOrdinal(1, 4))
        assertEquals(0, growthAnnouncementPreviousStageOrdinal(0, 4))
    }

    @Test
    fun `no true predecessor resolves to null`() {
        // None supplied (e.g. nothing celebrated before).
        assertNull(growthAnnouncementPreviousStageOrdinal(null, 3))
        // First stage has no predecessor.
        assertNull(growthAnnouncementPreviousStageOrdinal(0, 0))
        // Predecessor not before the current stage.
        assertNull(growthAnnouncementPreviousStageOrdinal(3, 3))
        assertNull(growthAnnouncementPreviousStageOrdinal(4, 2))
        // Out-of-range predecessors are never invented by clamping.
        assertNull(growthAnnouncementPreviousStageOrdinal(-1, 3))
        assertNull(growthAnnouncementPreviousStageOrdinal(99, 4))
    }

    @Test
    fun `out-of-range current stage clamps like the verb mapping`() {
        assertEquals(1, growthAnnouncementPreviousStageOrdinal(1, 99))
        assertNull(growthAnnouncementPreviousStageOrdinal(4, 99))
    }
}
