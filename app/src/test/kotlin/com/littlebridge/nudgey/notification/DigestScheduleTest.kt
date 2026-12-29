package com.littlebridge.nudgey.notification

import com.littlebridge.nudgey.core.domain.notification.NotificationDigestPreferences
import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class DigestScheduleTest {

    @Test
    fun `quiet hours move the delivery to the end of the window`() {
        val now = LocalDateTime.of(2026, 12, 6, 8, 0)
        val next = nextDigestRun(
            now = now,
            preferences = NotificationDigestPreferences(quietStartHour = 22, quietEndHour = 7),
        )

        assertEquals(LocalDateTime.of(2026, 12, 7, 7, 0), next)
    }

    @Test
    fun `before the quiet window ends the delivery is today`() {
        val now = LocalDateTime.of(2026, 12, 6, 6, 0)
        val next = nextDigestRun(
            now = now,
            preferences = NotificationDigestPreferences(quietStartHour = 22, quietEndHour = 7),
        )

        assertEquals(LocalDateTime.of(2026, 12, 6, 7, 0), next)
    }

    @Test
    fun `quiet hours off keeps the default morning delivery`() {
        val beforeDefault = LocalDateTime.of(2026, 12, 6, 8, 0)
        val afterDefault = LocalDateTime.of(2026, 12, 6, 10, 0)
        val preferences = NotificationDigestPreferences(quietStartHour = 0, quietEndHour = 0)

        assertEquals(
            LocalDateTime.of(2026, 12, 6, 9, 0),
            nextDigestRun(beforeDefault, preferences),
        )
        assertEquals(
            LocalDateTime.of(2026, 12, 7, 9, 0),
            nextDigestRun(afterDefault, preferences),
        )
    }

    @Test
    fun `quiet hours delay lands after the window with second precision`() {
        val now = LocalDateTime.of(2026, 12, 6, 6, 59, 15)
        val preferences = NotificationDigestPreferences(
            quietStartHour = 22,
            quietEndHour = 7,
        )

        val runAt = now.plusNanos(initialDelayMillis(now, preferences) * 1_000_000)
        assertEquals(LocalDateTime.of(2026, 12, 6, 7, 0), runAt)
        assertFalse(preferences.isQuietHour(runAt.hour))
    }

    @Test
    fun `quiet hours delay stays outside the window for a pre window run`() {
        val now = LocalDateTime.of(2026, 12, 6, 21, 59, 59, 900_000_000)
        val preferences = NotificationDigestPreferences(
            quietStartHour = 22,
            quietEndHour = 7,
        )

        val runAt = now.plusNanos(initialDelayMillis(now, preferences) * 1_000_000)
        assertEquals(LocalDateTime.of(2026, 12, 7, 7, 0), runAt)
        assertFalse(preferences.isQuietHour(runAt.hour))
    }

    @Test
    fun `a wrapping quiet window uses its end hour`() {
        val now = LocalDateTime.of(2026, 12, 6, 5, 0)
        val next = nextDigestRun(
            now = now,
            preferences = NotificationDigestPreferences(quietStartHour = 23, quietEndHour = 6),
        )

        assertEquals(LocalDateTime.of(2026, 12, 6, 6, 0), next)
    }
}
