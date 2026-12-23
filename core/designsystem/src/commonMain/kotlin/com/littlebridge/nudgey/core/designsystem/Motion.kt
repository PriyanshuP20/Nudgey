package com.littlebridge.nudgey.core.designsystem

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * App-level override for reduced motion. Platform settings are also honoured by
 * [rememberReduceMotion].
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

/**
 * Marks [LocalReduceMotion] as carrying a fully resolved value: the app
 * preference combined with the platform setting. A root host provides this once
 * so [rememberReduceMotion] can return the local value directly instead of
 * registering platform observers at every call site.
 */
val LocalReduceMotionResolved = staticCompositionLocalOf { false }

/** App-level haptics gate; the platform's own haptics setting still applies. */
val LocalHapticsEnabled = staticCompositionLocalOf { true }

/**
 * Calm↔Intensity presentation preference, stored with the other motion
 * preferences (`nudgey_motion`). Re-exported here so UI code reads it from
 * the design system alongside [rememberReduceMotion]; the canonical type
 * lives in `:core:common` with the storage interface.
 */
typealias IntensityMode = com.littlebridge.nudgey.core.common.IntensityMode

/**
 * The resolved intensity mode. Defaults to [IntensityMode.INTENSE] so hosts
 * that do not provide it keep the shipped behaviour exactly.
 */
val LocalIntensityMode = staticCompositionLocalOf { IntensityMode.INTENSE }

/** True when the platform or the app asks for reduced motion. */
@Composable
expect fun rememberReduceMotion(): Boolean

/** The user's Calm↔Intensity choice, as provided at the app root. */
@Composable
expect fun rememberIntensityMode(): IntensityMode

/**
 * Whether numeric streak/XP intensity is shown. Calm hides it in favour of
 * the gentle weekly summary; the weekly frame itself stays visible in both.
 * Pure so it can be used outside composition and tested directly.
 */
fun intensityShowsStreakNumbers(mode: IntensityMode): Boolean = mode == IntensityMode.INTENSE

/**
 * The single motion vocabulary for Nudgey.
 *
 * Use the duration tokens instead of raw millisecond literals. Use
 * [nudgeyTween]/[nudgeySpring] for finite UI motion so reduced motion collapses
 * to zero automatically. Infinite ambient art loops use [Ambient] durations and
 * freeze their phase when [rememberReduceMotion] is true — they must not call
 * [nudgeyTween], because a zero-length infinite loop would spin.
 *
 * Distance tokens cover small translations (icon nudges, press offsets); larger
 * travel is expressed as a fraction of the available space.
 */
object NudgeyMotion {

    // --- UI durations (milliseconds) -------------------------------------

    /** No animation. Used for reduced-motion paths and state jumps. */
    const val Instant = 0

    /** Press, hover and colour feedback. */
    const val Fast = 160

    /** Default enter/exit, sheets, tabs and small content swaps. */
    const val Standard = 220

    /** Emphasised transitions such as expanding cards and hero content. */
    const val Emphasized = 320

    /** Large surface changes and completion reveals. */
    const val Slow = 480

    /** Splash reveal and other one-off entrances. */
    const val ExtraSlow = 700

    // --- Easing ----------------------------------------------------------

    /** Decelerate; the default for entrances and most state changes. */
    val StandardEasing: Easing = FastOutSlowInEasing

    /** Strong decelerate for hero/expanding surfaces. */
    val EnterEasing: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

    /** Accelerate for exits and dismissals. */
    val ExitEasing: Easing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

    /** Constant motion for ambient loops and indeterminate progress. */
    val Linear: Easing = LinearEasing

    // --- Springs ---------------------------------------------------------

    /** Soft spring for selection bubbles and large moving surfaces. */
    const val SpringDamping = 0.84f
    val SpringStiffness: Float = Spring.StiffnessMediumLow

    /** Snappier spring for press feedback. */
    const val PressSpringDamping = 0.78f
    const val PressSpringStiffness = 600f

    // --- Distances -------------------------------------------------------

    val DistanceXSmall: Dp = 4.dp
    val DistanceSmall: Dp = 8.dp
    val DistanceMedium: Dp = 16.dp
    val DistanceLarge: Dp = 24.dp
    val DistanceXLarge: Dp = 32.dp
    val DistanceHuge: Dp = 48.dp

    /** Fraction of the viewport used by forward/back navigation slides. */
    const val NavigationSlideFraction = 0.1f

    /**
     * Authored durations for ambient art loops. These are content animation, not
     * UI motion; they keep their exact timing and are frozen by reduced motion.
     */
    object Ambient {
        const val Shimmer = 1_250
        const val FishTail = 1_400
        const val Pulse = 1_600
        const val FocusGlow = 4_200
        const val Profile = 6_200
        const val Focus = 6_500
        const val ShortLoop = 7_000
        const val MediumLoop = 8_000
        const val NavSheen = 8_500
        const val Bubbles = 9_000
        const val LongLoop = 12_000
        const val HomeFocus = 10_000
        const val Drift = 16_000
        const val Embers = 18_000
        const val SlowDrift = 24_000
        const val MaxDrift = 26_000
    }
}

/**
 * Collapses a UI duration when the user or platform asked for reduced motion.
 * Pure so it can be used inside non-composable transition lambdas and tested.
 */
fun motionDuration(durationMillis: Int, reduceMotion: Boolean): Int =
    if (reduceMotion) 0 else durationMillis

/**
 * Combines the app preference with the platform reduce-motion signal. The
 * platform setting ("Remove animations") always wins, so it is OR'd in.
 */
fun resolveReduceMotion(appPreference: Boolean, platformReduceMotion: Boolean): Boolean =
    appPreference || platformReduceMotion

/** Composition-aware version of [motionDuration]. */
@Composable
fun motionDuration(durationMillis: Int): Int =
    motionDuration(durationMillis, rememberReduceMotion())

/**
 * Tween that honours reduced motion. Call from composition with a token
 * duration; do not use for infinite ambient loops.
 */
@Composable
fun <T> nudgeyTween(
    durationMillis: Int = NudgeyMotion.Standard,
    delayMillis: Int = 0,
    easing: Easing = NudgeyMotion.StandardEasing,
): TweenSpec<T> = tween(
    durationMillis = motionDuration(durationMillis),
    delayMillis = delayMillis,
    easing = easing,
)

/** Spring that becomes a snap when reduced motion is active. */
@Composable
fun <T> nudgeySpring(
    dampingRatio: Float = NudgeyMotion.SpringDamping,
    stiffness: Float = NudgeyMotion.SpringStiffness,
): AnimationSpec<T> =
    if (rememberReduceMotion()) snap() else spring(dampingRatio = dampingRatio, stiffness = stiffness)

/**
 * Carries the shared-transition scope and the current destination's visibility
 * scope into a screen without making the screen own the layout.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
class NudgeySharedTransition(
    val layout: SharedTransitionScope,
    val destination: AnimatedVisibilityScope,
)

/**
 * Re-targets the same shared-transition layout to a nested animated scope, such
 * as an `AnimatedContent` branch. Use this when two states inside one
 * destination (for example focus running → completed) morph into each other.
 */
@OptIn(ExperimentalSharedTransitionApi::class)
fun NudgeySharedTransition.withScope(scope: AnimatedVisibilityScope): NudgeySharedTransition =
    NudgeySharedTransition(layout, scope)

/** Stable keys for cross-screen shared elements. */
object NudgeySharedKeys {
    const val FocusOrb = "focus-flow-orb"
    const val FocusTitle = "focus-flow-title"
    const val FocusMark = "focus-flow-mark"
}

/**
 * Bounds-morphs an image or card between two destinations. Pass `null` when the
 * screen is rendered outside a [SharedTransitionLayout] (tests, previews, or
 * single-pane hosts).
 */
@Composable
@OptIn(ExperimentalSharedTransitionApi::class)
fun Modifier.nudgeySharedElement(
    transition: NudgeySharedTransition?,
    key: String,
): Modifier {
    if (transition == null) return this
    return with(transition.layout) {
        this@nudgeySharedElement.sharedBounds(
            rememberSharedContentState(key = key),
            animatedVisibilityScope = transition.destination,
        )
    }
}
