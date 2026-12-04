package com.littlebridge.nudgey.core.data.appgate

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.appgate.AppGateEvent
import com.littlebridge.nudgey.core.domain.appgate.AppGateEventType
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitMode
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SqlDelightAppGateRepository(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
) : AppGateRepository {

    override fun observeRules(): Flow<List<AppLimitRule>> =
        database.appGateQueries.selectAppGateRules()
            .asFlow()
            .mapToList(dispatchers.io)
            .map { rows -> rows.map { it.toDomain() } }

    override suspend fun rules(): List<AppLimitRule> = withContext(dispatchers.io) {
        database.appGateQueries.selectAppGateRules().executeAsList().map { it.toDomain() }
    }

    override suspend fun enabledRules(): List<AppLimitRule> = withContext(dispatchers.io) {
        database.appGateQueries.selectEnabledAppGateRules().executeAsList().map { it.toDomain() }
    }

    override suspend fun rule(packageName: String): AppLimitRule? = withContext(dispatchers.io) {
        database.appGateQueries.selectAppGateRule(packageName).executeAsOneOrNull()?.toDomain()
    }

    override suspend fun upsert(rule: AppLimitRule): Unit = withContext(dispatchers.io) {
        database.appGateQueries.upsertAppGateRule(
            id = rule.id,
            package_name = rule.packageName,
            app_label = rule.appLabel,
            mode = rule.mode.name,
            daily_limit_minutes = AppLimitRule.normalizeLimit(rule.dailyLimitMinutes).toLong(),
            open_pause_seconds = AppLimitRule.normalizePause(rule.openPauseSeconds).toLong(),
            cooldown_minutes = rule.cooldownMinutes.coerceAtLeast(1).toLong(),
            enabled = if (rule.enabled) 1L else 0L,
            snooze_until_epoch_ms = rule.snoozeUntilEpochMillis,
            grace_until_epoch_ms = rule.graceUntilEpochMillis,
            pause_until_epoch_ms = rule.pauseUntilEpochMillis,
            created_at_epoch_ms = rule.createdAtEpochMillis,
        )
    }

    override suspend fun delete(packageName: String): Unit = withContext(dispatchers.io) {
        database.appGateQueries.deleteAppGateRule(packageName)
    }

    override suspend fun setEnabled(packageName: String, enabled: Boolean): Unit =
        withContext(dispatchers.io) {
            database.appGateQueries.updateAppGateEnabled(if (enabled) 1L else 0L, packageName)
        }

    override suspend fun setSnooze(packageName: String, untilEpochMillis: Long): Unit =
        withContext(dispatchers.io) {
            database.appGateQueries.updateAppGateSnooze(untilEpochMillis, packageName)
        }

    override suspend fun setGrace(packageName: String, untilEpochMillis: Long): Unit =
        withContext(dispatchers.io) {
            database.appGateQueries.updateAppGateGrace(untilEpochMillis, packageName)
        }

    override suspend fun setPauseUntil(packageName: String, untilEpochMillis: Long): Unit =
        withContext(dispatchers.io) {
            database.appGateQueries.updateAppGatePause(untilEpochMillis, packageName)
        }

    override suspend fun saveUsage(epochDay: Long, packageName: String, minutes: Int): Unit =
        withContext(dispatchers.io) {
            database.appGateQueries.upsertAppGateUsage(epochDay, packageName, minutes.toLong())
        }

    override suspend fun usageFor(epochDay: Long): Map<String, Int> = withContext(dispatchers.io) {
        database.appGateQueries.selectAppGateUsageForDay(epochDay)
            .executeAsList()
            .associate { it.package_name to it.minutes.toInt() }
    }

    override suspend fun recordEvent(event: AppGateEvent): Unit = withContext(dispatchers.io) {
        database.appGateQueries.insertAppGateEvent(
            package_name = event.packageName,
            type = event.type.name,
            timestamp_epoch_ms = event.timestampEpochMillis,
            epoch_day = event.epochDay,
        )
    }

    override suspend fun events(limit: Int): List<AppGateEvent> = withContext(dispatchers.io) {
        database.appGateQueries.selectAppGateEvents(limit.toLong())
            .executeAsList()
            .mapNotNull { row ->
                val type = AppGateEventType.entries.firstOrNull { it.name == row.type } ?: return@mapNotNull null
                AppGateEvent(
                    id = row.id,
                    packageName = row.package_name,
                    type = type,
                    timestampEpochMillis = row.timestamp_epoch_ms,
                    epochDay = row.epoch_day,
                )
            }
    }

    override suspend fun snoozeCountForDay(packageName: String, epochDay: Long): Int =
        withContext(dispatchers.io) {
            database.appGateQueries
                .countAppGateSnoozesForDay(package_name = packageName, epoch_day = epochDay)
                .executeAsOne()
                .toInt()
        }

    private fun com.littlebridge.nudgey.core.database.focus.App_gate_rule.toDomain(): AppLimitRule =
        AppLimitRule(
            id = id,
            packageName = package_name,
            appLabel = app_label,
            mode = AppLimitMode.entries.firstOrNull { it.name == mode } ?: AppLimitMode.NUDGE,
            dailyLimitMinutes = daily_limit_minutes.toInt(),
            openPauseSeconds = open_pause_seconds.toInt(),
            cooldownMinutes = cooldown_minutes.toInt(),
            enabled = enabled != 0L,
            snoozeUntilEpochMillis = snooze_until_epoch_ms,
            graceUntilEpochMillis = grace_until_epoch_ms,
            pauseUntilEpochMillis = pause_until_epoch_ms,
            createdAtEpochMillis = created_at_epoch_ms,
        )
}
