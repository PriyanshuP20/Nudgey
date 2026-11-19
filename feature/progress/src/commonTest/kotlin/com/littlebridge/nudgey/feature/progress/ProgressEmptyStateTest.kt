package com.littlebridge.nudgey.feature.progress

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ProgressEmptyStateTest {

    @Test
    fun `first week banner only appears when the range has no sessions`() {
        assertTrue(shouldShowFirstWeekBanner(0))
        assertFalse(shouldShowFirstWeekBanner(1))
    }

    @Test
    fun `the shared first week note needs at least two missing comparisons`() {
        assertFalse(shouldShareNoPriorNote(0))
        assertFalse(shouldShareNoPriorNote(1))
        assertTrue(shouldShareNoPriorNote(2))
        assertTrue(shouldShareNoPriorNote(4))
    }
}
