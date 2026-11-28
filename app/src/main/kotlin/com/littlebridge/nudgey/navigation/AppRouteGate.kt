package com.littlebridge.nudgey.navigation

import com.littlebridge.nudgey.core.navigation.DeepLinkGate
import com.littlebridge.nudgey.core.navigation.DeepLinkTarget

/**
 * Runtime route gate backed by the app's current feature/onboarding state.
 * The shell updates the predicate; the core deep-link resolver calls [isAllowed].
 */
class AppRouteGate : DeepLinkGate {
    private var predicate: (String) -> Boolean = { false }

    fun update(allowed: (String) -> Boolean) {
        predicate = allowed
    }

    override fun isAllowed(target: DeepLinkTarget): Boolean = predicate(target.route)
}
