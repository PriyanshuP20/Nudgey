package com.littlebridge.nudgey.core.designsystem

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

/**
 * App-level override for reduced motion. Platform settings are also honoured by
 * [rememberReduceMotion].
 */
val LocalReduceMotion = staticCompositionLocalOf { false }

/** App-level haptics gate; the platform's own haptics setting still applies. */
val LocalHapticsEnabled = staticCompositionLocalOf { true }

/** True when the platform or the app asks for reduced motion. */
@Composable
expect fun rememberReduceMotion(): Boolean

/** Shared durations for navigation, sheets, and shared-element motion. */
object NudgeyMotion {
    const val FastMillis = 180
    const val StandardMillis = 220
    const val EmphasizedMillis = 240

    val StandardEasing = FastOutSlowInEasing
}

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
