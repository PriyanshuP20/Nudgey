package com.littlebridge.nudgey.feature.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SettingsTuneTest {
    @Test fun `nothing tuned when all capabilities are off`() {
        val tune = settingsTuneFor(
            limitsAvailable = true,
            limitsConfigured = false,
            notificationGranted = false,
            dndGranted = false,
            hasGoal = false,
        )
        assertEquals(0, tune.tunedCount)
        assertEquals(4, tune.total)
    }

    @Test fun `counts every enabled capability`() {
        val tune = settingsTuneFor(
            limitsAvailable = true,
            limitsConfigured = true,
            notificationGranted = true,
            dndGranted = false,
            hasGoal = true,
        )
        assertTrue(tune.limits)
        assertTrue(tune.notifications)
        assertFalse(tune.dnd)
        assertTrue(tune.goal)
        assertEquals(3, tune.tunedCount)
        assertEquals(4, tune.total)
    }

    @Test fun `all four tuned`() {
        assertEquals(
            4,
            settingsTuneFor(
                limitsAvailable = true,
                limitsConfigured = true,
                notificationGranted = true,
                dndGranted = true,
                hasGoal = true,
            ).tunedCount,
        )
    }

    @Test fun `feature off excludes app limits from the total`() {
        val tune = settingsTuneFor(
            limitsAvailable = false,
            limitsConfigured = false,
            notificationGranted = true,
            dndGranted = true,
            hasGoal = true,
        )
        assertFalse(tune.limitsAvailable)
        assertFalse(tune.limits)
        assertEquals(3, tune.total)
        assertEquals(3, tune.tunedCount)
    }

    @Test fun `complete only when every capability is tuned`() {
        assertTrue(
            settingsTuneFor(
                limitsAvailable = true,
                limitsConfigured = true,
                notificationGranted = true,
                dndGranted = true,
                hasGoal = true,
            ).isComplete,
        )
        assertFalse(
            settingsTuneFor(
                limitsAvailable = true,
                limitsConfigured = true,
                notificationGranted = true,
                dndGranted = false,
                hasGoal = true,
            ).isComplete,
        )
    }

    @Test fun `complete with three tuned when the feature is off`() {
        assertTrue(
            settingsTuneFor(
                limitsAvailable = false,
                limitsConfigured = false,
                notificationGranted = true,
                dndGranted = true,
                hasGoal = true,
            ).isComplete,
        )
    }

    @Test fun `configured limits never count while the feature is off`() {
        val tune = settingsTuneFor(
            limitsAvailable = false,
            limitsConfigured = true,
            notificationGranted = false,
            dndGranted = false,
            hasGoal = false,
        )
        assertEquals(3, tune.total)
        assertEquals(0, tune.tunedCount)
    }
}
