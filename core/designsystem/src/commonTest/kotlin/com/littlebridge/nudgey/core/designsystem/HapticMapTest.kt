package com.littlebridge.nudgey.core.designsystem

import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HapticMapTest {

    @Test
    fun `timer and completion use the documented platform types`() {
        val feedback = FakeHapticFeedback()
        val haptics = NudgeyHaptics(feedback, enabled = true)

        haptics.perform(NudgeyHaptic.TIMER_START)
        haptics.perform(NudgeyHaptic.TIMER_PAUSE)
        haptics.perform(NudgeyHaptic.TIMER_RESUME)
        haptics.perform(NudgeyHaptic.COMPLETION)
        haptics.perform(NudgeyHaptic.DESTRUCTIVE_CONFIRM)

        assertEquals(
            listOf(
                HapticFeedbackType.ToggleOn,
                HapticFeedbackType.ToggleOff,
                HapticFeedbackType.ToggleOn,
                HapticFeedbackType.Confirm,
                HapticFeedbackType.LongPress,
            ),
            feedback.types,
        )
    }

    @Test
    fun `the app preference disables every haptic`() {
        val feedback = FakeHapticFeedback()
        val haptics = NudgeyHaptics(feedback, enabled = false)

        NudgeyHaptic.entries.forEach(haptics::perform)

        assertTrue(feedback.types.isEmpty())
    }

    @Test
    fun `every semantic haptic has a platform mapping`() {
        NudgeyHaptic.entries.forEach { haptic ->
            haptic.platformType()
        }
    }

    private class FakeHapticFeedback : HapticFeedback {
        val types = mutableListOf<HapticFeedbackType>()

        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
            types += hapticFeedbackType
        }
    }
}
