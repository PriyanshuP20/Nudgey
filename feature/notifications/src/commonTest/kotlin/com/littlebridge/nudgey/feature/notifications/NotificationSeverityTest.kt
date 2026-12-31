package com.littlebridge.nudgey.feature.notifications

import kotlin.test.Test
import kotlin.test.assertEquals

class NotificationSeverityTest {

    @Test
    fun `sections map to whispers severity`() {
        assertEquals(NotificationSeverity.BUD, notificationSeverity(NotificationSection.NEEDS_ATTENTION))
        assertEquals(NotificationSeverity.LEAF, notificationSeverity(NotificationSection.WORTH_KNOWING))
        assertEquals(NotificationSeverity.FADED, notificationSeverity(NotificationSection.EARLIER))
    }

}
