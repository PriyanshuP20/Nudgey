package com.littlebridge.nudgey.core.auth.model

/**
 * Result of connecting a Google credential to an existing email/password
 * account. [googleLinked] is false when the password sign-in succeeded but the
 * link itself could not be completed (for example a transient network error);
 * the user is still signed in and can retry the link later.
 */
data class GoogleLinkOutcome(
    val session: AuthSession,
    val googleLinked: Boolean,
)
