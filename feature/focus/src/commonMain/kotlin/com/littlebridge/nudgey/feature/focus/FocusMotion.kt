package com.littlebridge.nudgey.feature.focus

import androidx.compose.runtime.Immutable
import com.littlebridge.nudgey.core.designsystem.motion.NudgeyAmbientProfile

/**
 * How the focus ring and its environment move in one [FocusPhase].
 *
 * This is presentation only: it reads the authoritative phase, never derives
 * or changes session state. Values are tuned so the three resting states are
 * unmistakable - inviting before a session, steady during one, and visibly
 * settled while paused.
 */
@Immutable
data class FocusRingMotion(
    /** Seconds per breath. Zero when the ring should hold still. */
    val breathPeriodSeconds: Float,
    /** Radius fraction of the breath. */
    val breathAmplitude: Float,
    /** Outer glow strength, 0..1. */
    val glowAlpha: Float,
    /** Progress-arc opacity, 0..1. */
    val arcAlpha: Float,
    /** Ambient profile handed to the environment for this state. */
    val ambientProfile: NudgeyAmbientProfile,
) {
    val breathing: Boolean get() = breathPeriodSeconds > 0f && breathAmplitude > 0f
}

/** Single source of truth for Focus's motion personality per state. */
fun focusRingMotion(phase: FocusPhase): FocusRingMotion = when (phase) {
    FocusPhase.READY -> FocusRingMotion(
        breathPeriodSeconds = 6.5f,
        breathAmplitude = 0.004f,
        glowAlpha = 0.18f,
        arcAlpha = 0.85f,
        ambientProfile = NudgeyAmbientProfile.Inviting,
    )
    FocusPhase.RUNNING -> FocusRingMotion(
        breathPeriodSeconds = 4.2f,
        breathAmplitude = 0.012f,
        glowAlpha = 0.30f,
        arcAlpha = 1f,
        ambientProfile = NudgeyAmbientProfile.Active,
    )
    FocusPhase.PAUSED -> FocusRingMotion(
        breathPeriodSeconds = 8f,
        breathAmplitude = 0.0015f,
        glowAlpha = 0.10f,
        arcAlpha = 0.55f,
        ambientProfile = NudgeyAmbientProfile.Settled,
    )
    FocusPhase.COMPLETING -> FocusRingMotion(
        breathPeriodSeconds = 0f,
        breathAmplitude = 0f,
        glowAlpha = 0.55f,
        arcAlpha = 1f,
        ambientProfile = NudgeyAmbientProfile.Reveal,
    )
    FocusPhase.BREAK -> FocusRingMotion(
        breathPeriodSeconds = 5f,
        breathAmplitude = 0.008f,
        glowAlpha = 0.22f,
        arcAlpha = 0.90f,
        ambientProfile = NudgeyAmbientProfile.Active,
    )
    FocusPhase.COMPLETED -> FocusRingMotion(
        breathPeriodSeconds = 0f,
        breathAmplitude = 0f,
        glowAlpha = 0.35f,
        arcAlpha = 0.80f,
        ambientProfile = NudgeyAmbientProfile.Reveal,
    )
    FocusPhase.ERROR -> FocusRingMotion(
        breathPeriodSeconds = 0f,
        breathAmplitude = 0f,
        glowAlpha = 0.12f,
        arcAlpha = 0.70f,
        ambientProfile = NudgeyAmbientProfile.Inviting,
    )
}
