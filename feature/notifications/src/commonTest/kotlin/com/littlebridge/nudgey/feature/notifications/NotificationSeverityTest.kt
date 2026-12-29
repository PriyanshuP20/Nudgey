package com.littlebridge.nudgey.feature.notifications

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificationSeverityTest {

    @Test
    fun `sections map to whispers severity`() {
        assertEquals(NotificationSeverity.BUD, notificationSeverity(NotificationSection.NEEDS_ATTENTION))
        assertEquals(NotificationSeverity.LEAF, notificationSeverity(NotificationSection.WORTH_KNOWING))
        assertEquals(NotificationSeverity.FADED, notificationSeverity(NotificationSection.EARLIER))
    }

    @Test
    fun `tug release triggers only at or past the threshold`() {
        assertFalse(tugReleaseTriggers(dragDxPx = 0f, thresholdPx = 120f))
        assertFalse(tugReleaseTriggers(dragDxPx = 119f, thresholdPx = 120f))
        assertTrue(tugReleaseTriggers(dragDxPx = 120f, thresholdPx = 120f))
        assertTrue(tugReleaseTriggers(dragDxPx = 240f, thresholdPx = 120f))
    }
}
