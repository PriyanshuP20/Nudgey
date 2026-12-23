package com.littlebridge.nudgey.core.domain.focus

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FocusCueTest {

    @Test
    fun `minute mark counts down once per elapsed focus minute`() {
        assertEquals(24, FocusVibrationCues.minuteMark(25 * 60_000L))
        assertEquals(24, FocusVibrationCues.minuteMark(24 * 60_000L + 1L))
        assertEquals(23, FocusVibrationCues.minuteMark(24 * 60_000L))
        assertEquals(0, FocusVibrationCues.minuteMark(1L))
        assertNull(FocusVibrationCues.minuteMark(0L))
        assertNull(FocusVibrationCues.minuteMark(-10L))
    }

    @Test
    fun `pulse fires on a minute boundary only after a baseline exists`() {
        assertFalse(FocusVibrationCues.shouldPulse(null, 24 * 60_000L))
        assertFalse(FocusVibrationCues.shouldPulse(24, 24 * 60_000L + 1L))
        assertTrue(FocusVibrationCues.shouldPulse(24, 24 * 60_000L))
        assertTrue(FocusVibrationCues.shouldPulse(24, 23 * 60_000L))
        assertFalse(FocusVibrationCues.shouldPulse(0, 0L))
    }

    @Test
    fun `vibration is the only option without an audio loop`() {
        assertTrue(FocusSound.MUSIC.hasAudioTrack)
        assertTrue(FocusSound.TICK_TOCK.hasAudioTrack)
        assertTrue(FocusSound.WHITE_NOISE.hasAudioTrack)
        assertTrue(FocusSound.EMBERS.hasAudioTrack)
        assertTrue(FocusSound.FOREST.hasAudioTrack)
        assertFalse(FocusSound.VIBRATION.hasAudioTrack)
        assertFalse(FocusSound.NONE.hasAudioTrack)
    }
}
