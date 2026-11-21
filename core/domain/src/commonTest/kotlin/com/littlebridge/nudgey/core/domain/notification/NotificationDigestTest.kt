package com.littlebridge.nudgey.core.domain.notification

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificationDigestTest {
    @Test
    fun `quiet window wraps midnight`() {
        val prefs = NotificationDigestPreferences(quietStartHour = 22, quietEndHour = 7)
        assertTrue(prefs.isQuietHour(22))
        assertTrue(prefs.isQuietHour(2))
        assertTrue(prefs.isQuietHour(6))
        assertFalse(prefs.isQuietHour(7))
        assertFalse(prefs.isQuietHour(15))
    }

    @Test
    fun `category controls gate digest membership`() {
        val prefs = NotificationDigestPreferences(includeTips = false)
        assertTrue(prefs.includes(NotificationCategory.REMINDER))
        assertTrue(prefs.includes(NotificationCategory.UPDATE))
        assertFalse(prefs.includes(NotificationCategory.TIP))
    }
}
