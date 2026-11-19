package com.littlebridge.nudgey.feature.focus

internal enum class BreathPhase { INHALE, HOLD, EXHALE }

internal data class BreathState(
    val phase: BreathPhase,
    /** 0..1 inside the current phase. */
    val phaseProgress: Float,
    /** 0..1 inside the full breathing cycle. */
    val cycleProgress: Float,
)

internal const val BREATH_INHALE_MILLIS = 4_000L
internal const val BREATH_HOLD_MILLIS = 2_000L
internal const val BREATH_EXHALE_MILLIS = 6_000L
internal const val BREATH_CYCLE_MILLIS =
    BREATH_INHALE_MILLIS + BREATH_HOLD_MILLIS + BREATH_EXHALE_MILLIS

/** 4s in, 2s hold, 6s out — a calm, repeatable tidal rhythm. */
internal fun breathState(elapsedMillis: Long): BreathState {
    val cycle = (elapsedMillis.coerceAtLeast(0L) % BREATH_CYCLE_MILLIS)
    val holdEnd = BREATH_INHALE_MILLIS + BREATH_HOLD_MILLIS
    return when {
        cycle < BREATH_INHALE_MILLIS -> BreathState(
            phase = BreathPhase.INHALE,
            phaseProgress = cycle.toFloat() / BREATH_INHALE_MILLIS,
            cycleProgress = cycle.toFloat() / BREATH_CYCLE_MILLIS,
        )
        cycle < holdEnd -> BreathState(
            phase = BreathPhase.HOLD,
            phaseProgress = (cycle - BREATH_INHALE_MILLIS).toFloat() / BREATH_HOLD_MILLIS,
            cycleProgress = cycle.toFloat() / BREATH_CYCLE_MILLIS,
        )
        else -> BreathState(
            phase = BreathPhase.EXHALE,
            phaseProgress = (cycle - holdEnd).toFloat() / BREATH_EXHALE_MILLIS,
            cycleProgress = cycle.toFloat() / BREATH_CYCLE_MILLIS,
        )
    }
}

/** Ring scale: expands on the inhale, holds, then settles on the exhale. */
internal fun breathRingScale(state: BreathState): Float = when (state.phase) {
    BreathPhase.INHALE -> 0.94f + 0.12f * smoothstep(state.phaseProgress)
    BreathPhase.HOLD -> 1.06f
    BreathPhase.EXHALE -> 1.06f - 0.12f * smoothstep(state.phaseProgress)
}

private fun smoothstep(progress: Float): Float {
    val value = progress.coerceIn(0f, 1f)
    return value * value * (3f - 2f * value)
}
