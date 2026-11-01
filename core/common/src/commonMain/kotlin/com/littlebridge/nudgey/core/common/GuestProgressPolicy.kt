package com.littlebridge.nudgey.core.common

/**
 * What to do with data that belongs to the current guest when the app switches
 * to an existing account.
 */
enum class GuestProgressPolicy {
    /** Remove the guest's local sessions and queued work. */
    DISCARD,

    /** Keep local sessions/outbox so the next sync can merge them into the account. */
    MERGE,
}
