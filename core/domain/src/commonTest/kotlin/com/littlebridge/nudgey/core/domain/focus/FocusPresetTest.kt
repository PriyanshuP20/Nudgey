package com.littlebridge.nudgey.core.domain.focus

import kotlin.test.Test
import kotlin.test.assertEquals

class FocusPresetTest {
    @Test
    fun `fixed presets map to their durations and custom is the fallback`() {
        assertEquals(FocusPreset.CLASSIC, FocusPreset.from(25, 5))
        assertEquals(FocusPreset.DEEP, FocusPreset.from(50, 10))
        assertEquals(FocusPreset.SPRINT, FocusPreset.from(15, 3))
        assertEquals(FocusPreset.CUSTOM, FocusPreset.from(25, 10))
        assertEquals(null, FocusPreset.CUSTOM.durationMinutes)
        assertEquals(null, FocusPreset.CUSTOM.breakMinutes)
    }
}
