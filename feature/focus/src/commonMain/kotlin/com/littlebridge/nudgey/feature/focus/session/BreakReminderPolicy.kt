package com.littlebridge.nudgey.feature.focus.session

/**
 * Pure timing rules for the optional post-focus break reminder.
 *
 * The reminder is a single coalesced promise, not a queue: repeated completion
 * paths (in-app completion, background service, pending-completion recovery)
 * must not push an already-scheduled reminder further into the future, and a
 * completion that is already old must not schedule a late reminder at all.
 */
object BreakReminderPolicy {

    /** How old a completion may be before its break reminder is obsolete. */
    const val MAX_COMPLETION_AGE_MILLIS: Long = 2 * 60 * 60 * 1_000L

    /** Tolerated clock skew when a completion timestamp is slightly ahead. */
    const val FUTURE_SKEW_TOLERANCE_MILLIS: Long = 5 * 60 * 1_000L

    /**
     * Returns the due time to persist and arm. An existing, still-future
     * reminder always wins when it is earlier than the newly requested one, so
     * re-entrant completion handling is idempotent and never postpones it.
     */
    fun nextDueAt(
        nowEpochMillis: Long,
        requestedDueAt: Long,
        existingDueAt: Long,
    ): Long = if (existingDueAt > nowEpochMillis) {
        minOf(existingDueAt, requestedDueAt)
    } else {
        requestedDueAt
    }

    /** Whether this completion has not already armed its break reminder. */
    fun isNewCompletion(
        completionId: String?,
        lastScheduledCompletionId: String?,
    ): Boolean = completionId.isNullOrBlank() || completionId != lastScheduledCompletionId

    /** Whether a completion happened recently enough to justify a reminder. */
    fun isCompletionEligible(
        nowEpochMillis: Long,
        completedAtEpochMillis: Long,
        maxAgeMillis: Long = MAX_COMPLETION_AGE_MILLIS,
        futureToleranceMillis: Long = FUTURE_SKEW_TOLERANCE_MILLIS,
    ): Boolean = completedAtEpochMillis >= nowEpochMillis - maxAgeMillis &&
        completedAtEpochMillis <= nowEpochMillis + futureToleranceMillis

    /**
     * Whether a broadcast still represents the single armed reminder. A stale
     * alarm (superseded due time), a fired/cancelled reminder (no persisted due
     * time), and an active focus session must all be dropped.
     */
    fun isDeliveryCurrent(
        scheduledDueAt: Long,
        persistedDueAt: Long,
        hasActiveSession: Boolean,
    ): Boolean = persistedDueAt > 0L &&
        scheduledDueAt == persistedDueAt &&
        !hasActiveSession
}
