package com.littlebridge.nudgey.core.designsystem.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import kotlin.math.floor

/**
 * One environmental rhythm for every ambient element on a surface.
 *
 * The clock owns a monotonic, frame-driven second counter. Consumers derive
 * their own phase from it with [NudgeyAmbientClock.phase], passing their own
 * period and offset, so nothing moves in mechanical lockstep: a bubble rises
 * on 9 s, fireflies drift on 16 s, embers climb on 18 s, and each keeps its
 * own offset.
 *
 * The counter is a [State] read only inside draw scopes. Advancing it
 * invalidates the drawing lambda that read it, not the composable that owns
 * it, so a full-screen ambient field never recomposes its host screen.
 *
 * The clock stops when the app leaves the foreground, when the surface is not
 * visible, on low-RAM devices, and under reduced motion. The elapsed value is
 * preserved so motion resumes from the same point instead of jumping.
 */
@Stable
class NudgeyAmbientClock internal constructor(
    /** Continuous elapsed ambient seconds, wrapped to [AmbientPhaseCycleSeconds]. */
    val seconds: State<Float>,
    /** Resolved ambient intensity, 0 when motion is suppressed. */
    val intensity: State<Float>,
) {
    /** Normalized phase for [periodSeconds], offset by [offset] turns. */
    fun phase(periodSeconds: Float, offset: Float = 0f): Float =
        ambientPhase(seconds.value, periodSeconds, offset)

    companion object {
        /** A frozen clock for previews, tests and hosts without an ambient scope. */
        val Still: NudgeyAmbientClock = NudgeyAmbientClock(
            seconds = StaticFloatState(0f),
            intensity = StaticFloatState(1f),
        )
    }
}

private class StaticFloatState(override val value: Float) : State<Float>

/** Wraps the clock so float precision stays exact during long sessions. */
const val AmbientPhaseCycleSeconds: Float = 3_600f

/** A frame gap longer than this is a stall or a background jump, not motion. */
private const val MaxFrameDeltaNanos: Long = 100_000_000L

/**
 * Normalized, wrapped phase for [seconds] at [periodSeconds].
 * Pure so ambient choreography is deterministic in tests.
 */
fun ambientPhase(seconds: Float, periodSeconds: Float, offset: Float = 0f): Float {
    if (periodSeconds <= 0f || !seconds.isFinite()) return 0f
    val raw = seconds / periodSeconds + offset
    return raw - floor(raw)
}

/**
 * Advances the ambient counter by one frame.
 *
 * [deltaNanos] is clamped so a backgrounded app, a GC pause or a debugger stop
 * never produces a jump; [speed] lets a calmer profile slow the whole
 * environment without retuning every period.
 */
fun ambientAdvance(elapsedSeconds: Float, deltaNanos: Long, speed: Float): Float {
    if (deltaNanos <= 0L || speed <= 0f) return elapsedSeconds
    val deltaSeconds = deltaNanos.coerceAtMost(MaxFrameDeltaNanos) / 1_000_000_000f
    val next = elapsedSeconds + deltaSeconds * speed
    if (!next.isFinite()) return elapsedSeconds
    return next % AmbientPhaseCycleSeconds
}

/**
 * Internal motion configuration for a surface: the design-side profile plus
 * runtime state (visibility, interaction, reduced motion). It is not a user
 * setting; screens and themes share it so every environment obeys the same
 * rules.
 */
@Immutable
data class NudgeyAmbientMotionConfig(
    val intensity: Float = 1f,
    val speed: Float = 1f,
    val amplitude: Float = 1f,
    val reducedMotion: Boolean = false,
    val visible: Boolean = true,
    val interacting: Boolean = false,
) {
    /** Ambient energy after suppression and interaction dimming. */
    fun resolvedIntensity(): Float = when {
        reducedMotion -> 0f
        interacting -> intensity * InteractionDimming
        else -> intensity
    }.coerceIn(0f, 1f)

    companion object {
        /** Ambient fades back while a pointer is down so it never competes with the touch. */
        const val InteractionDimming: Float = 0.55f
    }
}

/**
 * A reusable motion personality for a screen or theme. Profiles change the
 * *character* of the environment - not its layout - and are deliberately few.
 */
@Immutable
data class NudgeyAmbientProfile(
    val intensity: Float,
    val speed: Float,
    val amplitude: Float,
) {
    companion object {
        /** Inviting and quiet: nothing pulls at the user before they begin. */
        val Inviting = NudgeyAmbientProfile(intensity = 0.55f, speed = 0.60f, amplitude = 0.55f)

        /** Fully alive: a steady, calm environment during a session. */
        val Active = NudgeyAmbientProfile(intensity = 0.95f, speed = 1f, amplitude = 1f)

        /** Settled: motion recedes and the paused state is unmistakable. */
        val Settled = NudgeyAmbientProfile(intensity = 0.40f, speed = 0.35f, amplitude = 0.40f)

        /** A brief outward reaction for a meaningful event. */
        val Reveal = NudgeyAmbientProfile(intensity = 1f, speed = 1.35f, amplitude = 1.25f)
    }
}

/** The screen's ambient motion configuration; providers override it per surface. */
val LocalNudgeyAmbientMotion = staticCompositionLocalOf { NudgeyAmbientMotionConfig() }

/** The surface's shared environmental rhythm. */
val LocalNudgeyAmbientClock = staticCompositionLocalOf { NudgeyAmbientClock.Still }

/**
 * Creates and hosts one ambient clock for the current surface.
 *
 * The frame loop is lifecycle aware: it runs only while the owner is resumed,
 * the surface is visible, motion is allowed and the device is not low-RAM.
 * Every ambient element on the surface should derive its phase from this one
 * clock instead of starting its own infinite transition.
 */
@Composable
fun rememberNudgeyAmbientClock(
    config: NudgeyAmbientMotionConfig = LocalNudgeyAmbientMotion.current,
): NudgeyAmbientClock {
    val lifecycleOwner = LocalLifecycleOwner.current
    val lowRam = LocalNudgeyLowRam.current
    val elapsed = remember { mutableFloatStateOf(0f) }
    val intensity = remember { mutableFloatStateOf(config.resolvedIntensity()) }
    SideEffect { intensity.floatValue = config.resolvedIntensity() }

    var resumed by remember(lifecycleOwner) {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            resumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val running = resumed && config.visible && !config.reducedMotion && !lowRam
    LaunchedEffect(running, config.speed) {
        if (!running) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos != 0L) {
                    elapsed.floatValue = ambientAdvance(
                        elapsedSeconds = elapsed.floatValue,
                        deltaNanos = now - lastNanos,
                        speed = config.speed,
                    )
                }
                lastNanos = now
            }
        }
    }
    return remember(elapsed, intensity) { NudgeyAmbientClock(elapsed, intensity) }
}

/**
 * Press/scroll state for a surface, fed by real pointer events rather than an
 * idle timer. Ambient motion dims while the user is touching the screen and
 * returns as soon as the gesture ends.
 */
@Stable
class NudgeyAmbientInteraction {
    private val interactingState = mutableStateOf(false)

    val interacting: Boolean get() = interactingState.value

    /** Intensity after interaction dimming, for an ambient field's alpha scale. */
    fun dim(base: Float): Float =
        if (interacting) base * NudgeyAmbientMotionConfig.InteractionDimming else base

    internal fun set(value: Boolean) {
        interactingState.value = value
    }
}

@Composable
fun rememberNudgeyAmbientInteraction(): NudgeyAmbientInteraction =
    remember { NudgeyAmbientInteraction() }

/**
 * Observes pointer events on this container (without consuming them) and
 * updates [interaction]. Apply once at a screen root.
 */
fun Modifier.nudgeyAmbientInteraction(interaction: NudgeyAmbientInteraction): Modifier =
    pointerInput(interaction) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                interaction.set(event.changes.any { it.pressed })
            }
        }
    }
