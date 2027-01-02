package com.littlebridge.nudgey.sync

import com.littlebridge.nudgey.core.auth.model.AuthState

/**
 * Event-driven sync trigger: flush on a real sign-in or account switch
 * (including guest upgrade to an account). Local-only guest sessions never
 * sync. Cold-start restores of real accounts stay offline-quiet unless the
 * persisted outbox already has pending work; token refreshes for the same user
 * remain quiet.
 */
internal fun shouldRequestSyncOnAuthChange(
    previous: AuthState?,
    current: AuthState,
    pendingOperations: Int = 0,
): Boolean {
    if (current !is AuthState.Authenticated) return false
    if (current.session.user.isGuest) return false
    if (previous is AuthState.Unauthenticated) return true
    if (previous is AuthState.Authenticated) {
        return previous.session.user.id != current.session.user.id
    }
    // Initial restore (null/Unknown -> Authenticated account): only touch the
    // network when local writes were left in the outbox before the process died.
    return pendingOperations > 0
}
