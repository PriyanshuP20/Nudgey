package com.littlebridge.nudgey.feature.settings

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SettingsTuneTest {
    @Test fun `nothing tuned when all capabilities are off`() {
        val tune = settingsTuneFor(false, false, false, false)
        assertEquals(0, tune.tunedCount)
        assertEquals(4, tune.total)
    }

    @Test fun `counts every enabled capability`() {
        val tune = settingsTuneFor(true, true, false, true)
        assertTrue(tune.limits)
        assertTrue(tune.notifications)
        assertFalse(tune.dnd)
        assertTrue(tune.goal)
        assertEquals(3, tune.tunedCount)
    }

    @Test fun `all four tuned`() {
        assertEquals(4, settingsTuneFor(true, true, true, true).tunedCount)
    }
}
