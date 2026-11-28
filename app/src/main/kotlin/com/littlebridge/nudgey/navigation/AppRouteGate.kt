package com.littlebridge.nudgey.navigation

import com.littlebridge.nudgey.core.navigation.DeepLinkGate
import com.littlebridge.nudgey.core.navigation.DeepLinkTarget

/**
 * Runtime route gate backed by the app's current feature/onboarding state.
 * The shell updates the predicate; the core deep-link resolver calls [isAllowed].
 */
class AppRouteGate : DeepLinkGate {
    // Cold-start deep links are resolved before composition initializes feature
    // state. Stay permissive until the shell supplies the real predicate; the
    // consumption-side gate in MainScaffold still blocks disallowed routes.
    private var predicate: (String) -> Boolean = { true }

    fun update(allowed: (String) -> Boolean) {
        predicate = allowed
    }

    override fun isAllowed(target: DeepLinkTarget): Boolean = predicate(target.route)
}
