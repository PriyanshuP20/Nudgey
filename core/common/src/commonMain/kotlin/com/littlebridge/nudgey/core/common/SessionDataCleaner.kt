package com.littlebridge.nudgey.core.common

/**
 * Called after authentication with the stable provider user id. The app shell
 * binds an implementation that clears local user data when the account changes.
 */
interface SessionDataCleaner {
    suspend fun onAuthenticated(
        userId: String,
        guestProgressPolicy: GuestProgressPolicy = GuestProgressPolicy.DISCARD,
    )
}
