package com.littlebridge.nudgey.navigation

import com.littlebridge.nudgey.feature.focus.FocusPhase

/**
 * Leaving Focus must ask for confirmation only while a session is live. An
 * idle Focus screen lets the system run the predictive-back preview into Home.
 */
fun shouldInterceptFocusBack(phase: FocusPhase): Boolean = when (phase) {
    FocusPhase.RUNNING,
    FocusPhase.PAUSED,
    FocusPhase.BREAK,
    -> true

    FocusPhase.READY,
    FocusPhase.COMPLETING,
    FocusPhase.COMPLETED,
    FocusPhase.ERROR,
    -> false
}
