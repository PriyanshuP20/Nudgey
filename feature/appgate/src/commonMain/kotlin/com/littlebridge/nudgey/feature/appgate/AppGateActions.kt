package com.littlebridge.nudgey.feature.appgate

import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.appgate.AppGateEvent
import com.littlebridge.nudgey.core.domain.appgate.AppGateEventType
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule

/**
 * Single source for user-facing app-gate state changes and their event records.
 * Every write stays best-effort, matching the existing overlay and monitor.
 */
class AppGateActions(
    private val repository: AppGateRepository,
    private val clock: ActivityClock,
) {
    suspend fun snoozesToday(packageName: String): Int {
        val today = clock.localEpochDay()
        return runCatching {
            repository.events(500).count {
                it.packageName == packageName &&
                    it.type == AppGateEventType.SNOOZED &&
                    it.epochDay == today
            }
        }.getOrDefault(0)
    }

    suspend fun canSnooze(packageName: String): Boolean =
        snoozesToday(packageName) < AppLimitRule.MAX_SNOOZES_PER_DAY

    /** Returns false when the daily snooze budget is exhausted; writes nothing. */
    suspend fun snooze(packageName: String, minutes: Int): Boolean {
        if (!canSnooze(packageName)) return false
        runCatching { repository.setSnooze(packageName, clock.epochMillis() + minutes * 60_000L) }
        record(packageName, AppGateEventType.SNOOZED)
        return true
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
