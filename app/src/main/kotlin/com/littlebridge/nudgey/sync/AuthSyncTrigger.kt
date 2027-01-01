package com.littlebridge.nudgey.sync

import com.littlebridge.nudgey.core.auth.model.AuthState

/**
 * Event-driven sync trigger: flush on a real sign-in or account switch
 * (including guest upgrade), but stay quiet on cold-start restores and token
 * refreshes for the same user.
 */
internal fun shouldRequestSyncOnAuthChange(previous: AuthState?, current: AuthState): Boolean {
    if (current !is AuthState.Authenticated) return false
    if (previous is AuthState.Unauthenticated) return true
    return previous is AuthState.Authenticated &&
        previous.session.user.id != current.session.user.id
}
