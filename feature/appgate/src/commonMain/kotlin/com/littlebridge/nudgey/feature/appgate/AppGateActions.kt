package com.littlebridge.nudgey.feature.appgate

import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.appgate.AppGateEvent
import com.littlebridge.nudgey.core.domain.appgate.AppGateEventType
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Single source for user-facing app-gate state changes and their event records.
 * Every write stays best-effort, matching the existing overlay and monitor.
 */
class AppGateActions(
    private val repository: AppGateRepository,
    private val clock: ActivityClock,
) {
    // Serializes the check-then-write so simultaneous taps cannot share one slot.
    private val snoozeMutex = Mutex()

    suspend fun snoozesToday(packageName: String): Int {
        val today = clock.localEpochDay()
        return runCatching { repository.snoozeCountForDay(packageName, today) }.getOrDefault(0)
    }

    suspend fun canSnooze(packageName: String): Boolean =
        snoozesToday(packageName) < AppLimitRule.MAX_SNOOZES_PER_DAY

    /** Returns false when the daily snooze budget is exhausted; writes nothing. */
    suspend fun snooze(packageName: String, minutes: Int): Boolean = snoozeMutex.withLock {
        if (!canSnooze(packageName)) return@withLock false
        runCatching { repository.setSnooze(packageName, clock.epochMillis() + minutes * 60_000L) }
        record(packageName, AppGateEventType.SNOOZED)
        true
    }

    /** Short grace window paired with the event that caused it. */
    suspend fun applyGrace(packageName: String, minutes: Int, eventType: AppGateEventType) {
        runCatching { repository.setGrace(packageName, clock.epochMillis() + minutes * 60_000L) }
        record(packageName, eventType)
    }

    suspend fun record(packageName: String, type: AppGateEventType) {
        runCatching {
            repository.recordEvent(
                AppGateEvent(
                    packageName = packageName,
                    type = type,
                    timestampEpochMillis = clock.epochMillis(),
                    epochDay = clock.localEpochDay(),
                ),
            )
        }
    }
}
