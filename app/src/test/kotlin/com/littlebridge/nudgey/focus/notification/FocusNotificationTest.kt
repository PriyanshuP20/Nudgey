package com.littlebridge.nudgey.focus.notification

import org.junit.Assert.assertEquals
import org.junit.Test

class FocusNotificationTest {

    @Test
    fun progressIsClampedAndRoundsToWholePercent() {
        assertEquals(0, focusNotificationProgressPercent(1_000L, 1_000L))
        assertEquals(50, focusNotificationProgressPercent(1_000L, 500L))
        assertEquals(100, focusNotificationProgressPercent(1_000L, 0L))
        assertEquals(100, focusNotificationProgressPercent(1_000L, -500L))
        assertEquals(0, focusNotificationProgressPercent(0L, 500L))
    }
}
