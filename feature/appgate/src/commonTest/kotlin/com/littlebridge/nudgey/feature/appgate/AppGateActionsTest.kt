package com.littlebridge.nudgey.feature.appgate

import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.appgate.AppGateEvent
import com.littlebridge.nudgey.core.domain.appgate.AppGateEventType
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private const val PACKAGE = "com.example.limited"
private const val DAY = 20_000L

class AppGateActionsTest {

    @Test
    fun `snooze budget counts records older than the 500 event window`() = runTest {
        val repository = FakeRepository()
        repeat(AppLimitRule.MAX_SNOOZES_PER_DAY) { index ->
            repository.add(AppGateEventType.SNOOZED, timestamp = 100L + index)
        }
        repeat(600) { index ->
            repository.add(AppGateEventType.LIMIT_NUDGE_SHOWN, timestamp = 1_000L + index)
        }
        val actions = AppGateActions(repository, FakeClock())

        assertFalse(actions.canSnooze(PACKAGE))
    }

    @Test
    fun `concurrent snoozes consume only one remaining daily slot`() = runTest {
        val repository = FakeRepository(yieldOnCount = true, yieldOnWrite = true)
        repeat(AppLimitRule.MAX_SNOOZES_PER_DAY - 1) { index ->
            repository.add(AppGateEventType.SNOOZED, timestamp = 100L + index)
        }
        val actions = AppGateActions(repository, FakeClock())

        val first = async { actions.snooze(PACKAGE, AppLimitRule.DEFAULT_SNOOZE_MINUTES) }
        val second = async { actions.snooze(PACKAGE, AppLimitRule.DEFAULT_SNOOZE_MINUTES) }
        val results = listOf(first.await(), second.await())

        assertEquals(1, results.count { it })
        assertEquals(
            AppLimitRule.MAX_SNOOZES_PER_DAY,
            repository.eventCount(AppGateEventType.SNOOZED),
        )
    }

    @Test
    fun `snooze counting does not read the capped events feed`() = runTest {
        val repository = FakeRepository(failOnEvents = true)
        repeat(AppLimitRule.MAX_SNOOZES_PER_DAY) { index ->
            repository.add(AppGateEventType.SNOOZED, timestamp = 100L + index)
        }
        repository.add(AppGateEventType.SNOOZED, timestamp = 200L, epochDay = DAY - 1)
        repository.add(AppGateEventType.SNOOZED, timestamp = 201L, packageName = "com.example.other")
        val actions = AppGateActions(repository, FakeClock())

        assertEquals(AppLimitRule.MAX_SNOOZES_PER_DAY, actions.snoozesToday(PACKAGE))
        assertFalse(actions.canSnooze(PACKAGE))
        assertEquals(1, actions.snoozesToday("com.example.other"))
        assertTrue(actions.canSnooze("com.example.other"))
    }

    private class FakeClock : ActivityClock {
        override fun elapsedRealtimeMillis(): Long = 1_000L
        override fun epochMillis(): Long = 1_793_000_000_000L
        override fun localEpochDay(): Long = DAY
    }

    private class FakeRepository(
        private val yieldOnCount: Boolean = false,
        private val yieldOnWrite: Boolean = false,
        private val failOnEvents: Boolean = false,
    ) : AppGateRepository {
        private val stored = mutableListOf<AppGateEvent>()
        private val rules = MutableStateFlow<List<AppLimitRule>>(emptyList())
        var snoozeUntil = 0L
            private set

        fun add(
            type: AppGateEventType,
            timestamp: Long,
            epochDay: Long = DAY,
            packageName: String = PACKAGE,
        ) {
            stored += AppGateEvent(
                id = stored.size + 1L,
                packageName = packageName,
                type = type,
                timestampEpochMillis = timestamp,
                epochDay = epochDay,
            )
        }

        fun eventCount(type: AppGateEventType, packageName: String = PACKAGE): Int =
            stored.count { it.packageName == packageName && it.type == type }

        override fun observeRules(): Flow<List<AppLimitRule>> = rules

        override suspend fun rules(): List<AppLimitRule> = rules.value

        override suspend fun enabledRules(): List<AppLimitRule> = rules.value.filter { it.enabled }

        override suspend fun rule(packageName: String): AppLimitRule? =
            rules.value.firstOrNull { it.packageName == packageName }

        override suspend fun upsert(rule: AppLimitRule) {
            rules.value = rules.value.filterNot { it.packageName == rule.packageName } + rule
        }

        override suspend fun delete(packageName: String) {
            rules.value = rules.value.filterNot { it.packageName == packageName }
        }

        override suspend fun setEnabled(packageName: String, enabled: Boolean) = Unit

        override suspend fun setSnooze(packageName: String, untilEpochMillis: Long) {
            snoozeUntil = untilEpochMillis
        }

        override suspend fun setGrace(packageName: String, untilEpochMillis: Long) = Unit

        override suspend fun setPauseUntil(packageName: String, untilEpochMillis: Long) = Unit

        override suspend fun saveUsage(epochDay: Long, packageName: String, minutes: Int) = Unit

        override suspend fun usageFor(epochDay: Long): Map<String, Int> = emptyMap()

        override suspend fun recordEvent(event: AppGateEvent) {
            if (yieldOnWrite) yield()
            stored += event.copy(id = stored.size + 1L)
        }

        override suspend fun events(limit: Int): List<AppGateEvent> {
            if (failOnEvents) error("snooze counts must use the dedicated query, not events()")
            if (yieldOnCount) yield()
            return stored.sortedByDescending { it.timestampEpochMillis }.take(limit)
        }

        override suspend fun snoozeCountForDay(packageName: String, epochDay: Long): Int {
            if (yieldOnCount) yield()
            return stored.count {
                it.packageName == packageName &&
                    it.type == AppGateEventType.SNOOZED &&
                    it.epochDay == epochDay
            }
        }
    }
}
