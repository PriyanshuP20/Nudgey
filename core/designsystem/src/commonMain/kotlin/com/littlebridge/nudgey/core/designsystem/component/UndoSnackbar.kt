package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.undo
import org.jetbrains.compose.resources.stringResource

/**
 * True while a touch-exploration screen reader (TalkBack) is active. Provided
 * by the shell so the shared undo policy can hold the snackbar open.
 */
val LocalScreenReaderActive = staticCompositionLocalOf { false }

/**
 * One undo timeout policy for the whole app:
 * - 10 seconds for the standard case;
 * - indefinite while a screen reader is active, with an explicit dismiss
 *   action, so the timeout cannot expire while TalkBack is navigating it.
 *
 * Material3 still applies the platform's recommended timeout scaling for other
 * accessibility settings before this duration is used.
 */
internal fun nudgeyUndoDuration(screenReaderActive: Boolean): SnackbarDuration =
    if (screenReaderActive) SnackbarDuration.Indefinite else SnackbarDuration.Long

/**
 * Shows destructive-action undo snackbars through one shared host and policy.
 * The callback runs only when the user taps Undo, and [SnackbarHostState]
 * serialises snackbars so rapid deletes cannot stack on top of each other.
 */
@Stable
class NudgeyUndoController internal constructor(
    private val hostState: SnackbarHostState,
    private val actionLabel: String,
    private val screenReaderActive: Boolean,
) {
    suspend fun show(
        message: String,
        onUndo: suspend () -> Unit,
    ): SnackbarResult {
        val result = hostState.showSnackbar(
            message = message,
            actionLabel = actionLabel,
            withDismissAction = screenReaderActive,
            duration = nudgeyUndoDuration(screenReaderActive),
        )
        if (result == SnackbarResult.ActionPerformed) onUndo()
        return result
    }
}

@Composable
fun rememberNudgeyUndoController(
    hostState: SnackbarHostState,
    actionLabel: String = stringResource(Res.string.undo),
): NudgeyUndoController {
    val screenReaderActive = LocalScreenReaderActive.current
    return remember(hostState, actionLabel, screenReaderActive) {
        NudgeyUndoController(
            hostState = hostState,
            actionLabel = actionLabel,
            screenReaderActive = screenReaderActive,
        )
    }
}

/** Shared glass host for undo snackbars. Place it above the navigation bar. */
@Composable
fun NudgeyUndoHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    NudgeyGlassSnackbarHost(
        hostState = hostState,
        modifier = modifier,
    )
}
