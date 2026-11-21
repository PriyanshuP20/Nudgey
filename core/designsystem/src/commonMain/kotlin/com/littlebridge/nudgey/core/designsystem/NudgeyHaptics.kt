package com.littlebridge.nudgey.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/**
 * Intentional haptic vocabulary. Each value has exactly one platform mapping;
 * screens never reach for [HapticFeedbackType] directly.
 */
enum class NudgeyHaptic {
    /** Bottom navigation / rail selection. */
    NAVIGATION,

    /** Inline option or theme selection. */
    SELECTION,

    /** A paced-breathing cue during a break. */
    BREATH_CUE,

    TIMER_START,
    TIMER_PAUSE,
    TIMER_RESUME,

    /** A focus/activity has completed. */
    COMPLETION,

    /** A manual mission has just been claimed. */
    MISSION_CLAIM,

    /** The streak crossed a milestone (3/7/14/30/60 days). */
    STREAK_MILESTONE,

    /** Confirming an irreversible delete, sign-out or session end. */
    DESTRUCTIVE_CONFIRM,
}

/**
 * Thin gate over the platform haptics engine. The app preference is applied
 * here, so every call site gets the same enabled/disabled behaviour.
 */
@Stable
class NudgeyHaptics internal constructor(
    private val feedback: HapticFeedback,
    private val enabled: Boolean,
) {
    fun perform(haptic: NudgeyHaptic) {
        if (!enabled) return
        feedback.performHapticFeedback(haptic.platformType())
    }
}

@Composable
fun rememberNudgeyHaptics(): NudgeyHaptics {
    val feedback = LocalHapticFeedback.current
    val enabled = LocalHapticsEnabled.current
    return remember(feedback, enabled) {
        NudgeyHaptics(feedback = feedback, enabled = enabled)
    }
}

internal fun NudgeyHaptic.platformType(): HapticFeedbackType = when (this) {
    NudgeyHaptic.NAVIGATION -> HapticFeedbackType.TextHandleMove
    NudgeyHaptic.SELECTION -> HapticFeedbackType.SegmentTick
    NudgeyHaptic.BREATH_CUE -> HapticFeedbackType.TextHandleMove
    NudgeyHaptic.TIMER_START -> HapticFeedbackType.ToggleOn
    NudgeyHaptic.TIMER_PAUSE -> HapticFeedbackType.ToggleOff
    NudgeyHaptic.TIMER_RESUME -> HapticFeedbackType.ToggleOn
    NudgeyHaptic.COMPLETION -> HapticFeedbackType.Confirm
    NudgeyHaptic.MISSION_CLAIM -> HapticFeedbackType.Confirm
    NudgeyHaptic.STREAK_MILESTONE -> HapticFeedbackType.Confirm
    NudgeyHaptic.DESTRUCTIVE_CONFIRM -> HapticFeedbackType.LongPress
}
