package com.littlebridge.nudgey.feature.focus.session

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BreakReminderPolicyTest {

    private val now = 1_000_000_000_000L
    private val minute = 60_000L

    @Test
    fun `uses the requested time when no reminder exists`() {
        assertEquals(
            now + 5 * minute,
            BreakReminderPolicy.nextDueAt(
                nowEpochMillis = now,
                requestedDueAt = now + 5 * minute,
                existingDueAt = 0L,
            ),
        )
    }

    @Test
    fun `keeps an earlier existing reminder instead of postponing it`() {
        assertEquals(
            now + 2 * minute,
            BreakReminderPolicy.nextDueAt(
                nowEpochMillis = now,
                requestedDueAt = now + 5 * minute,
                existingDueAt = now + 2 * minute,
            ),
        )
    }

    @Test
    fun `shortens an existing reminder that is later than requested`() {
        assertEquals(
            now + 5 * minute,
            BreakReminderPolicy.nextDueAt(
                nowEpochMillis = now,
                requestedDueAt = now + 5 * minute,
                existingDueAt = now + 10 * minute,
            ),
        )
    }

    @Test
    fun `replaces an overdue reminder`() {
        assertEquals(
            now + 5 * minute,
            BreakReminderPolicy.nextDueAt(
                nowEpochMillis = now,
                requestedDueAt = now + 5 * minute,
                existingDueAt = now - 1 * minute,
            ),
        )
    }

    @Test
    fun `fresh completion is eligible`() {
        assertTrue(
            BreakReminderPolicy.isCompletionEligible(
                nowEpochMillis = now,
                completedAtEpochMillis = now - 10 * minute,
            ),
        )
    }

    @Test
    fun `stale completion is not eligible`() {
        assertFalse(
            BreakReminderPolicy.isCompletionEligible(
                nowEpochMillis = now,
                completedAtEpochMillis = now - 3 * 60 * minute,
            ),
        )
    }

    @Test
    fun `future-skewed completion beyond tolerance is not eligible`() {
        assertFalse(
            BreakReminderPolicy.isCompletionEligible(
                nowEpochMillis = now,
                completedAtEpochMillis = now + 30 * minute,
            ),
        )
    }

    @Test
    fun `a completion is scheduled only once`() {
        assertTrue(
            BreakReminderPolicy.isNewCompletion(
                completionId = "session-1",
                lastScheduledCompletionId = null,
            ),
        )
        assertTrue(
            BreakReminderPolicy.isNewCompletion(
                completionId = "session-2",
                lastScheduledCompletionId = "session-1",
            ),
        )
        assertFalse(
            BreakReminderPolicy.isNewCompletion(
                completionId = "session-1",
                lastScheduledCompletionId = "session-1",
            ),
        )
    }

    @Test
    fun `a matching armed reminder is delivered when no session is active`() {
        assertTrue(
            BreakReminderPolicy.isDeliveryCurrent(
                scheduledDueAt = now,
                persistedDueAt = now,
                hasActiveSession = false,
            ),
        )
    }

    @Test
    fun `an obsolete alarm is not delivered`() {
        assertFalse(
            BreakReminderPolicy.isDeliveryCurrent(
                scheduledDueAt = now - minute,
                persistedDueAt = now,
                hasActiveSession = false,
            ),
        )
    }

    @Test
    fun `a fired or cancelled reminder is not delivered again`() {
        assertFalse(
            BreakReminderPolicy.isDeliveryCurrent(
                scheduledDueAt = now,
                persistedDueAt = 0L,
                hasActiveSession = false,
            ),
        )
    }

    @Test
    fun `a reminder is not delivered while a focus session is active`() {
        assertFalse(
            BreakReminderPolicy.isDeliveryCurrent(
                scheduledDueAt = now,
                persistedDueAt = now,
                hasActiveSession = true,
            ),
        )
    }
}
