package com.littlebridge.nudgey.core.data.focus

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.data.sync.SyncScheduler
import com.littlebridge.nudgey.core.data.sync.SyncStore
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.focus.ActiveBreakSession
import com.littlebridge.nudgey.core.domain.focus.ActiveFocusSession
import com.littlebridge.nudgey.core.domain.focus.BreakRepository
import com.littlebridge.nudgey.core.domain.focus.BreakType
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusEnergy
import com.littlebridge.nudgey.core.domain.focus.FocusReflection
import com.littlebridge.nudgey.core.domain.focus.FocusReflectionMood
import com.littlebridge.nudgey.core.domain.focus.FocusJournalEntry
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreset
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.featureflags.FeatureParam
import com.littlebridge.nudgey.core.featureflags.FeatureParams
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.focus.FocusSchedule
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** How long a finished session may wait to be acknowledged on-screen. */
internal const val PENDING_COMPLETION_WINDOW_MILLIS = 24L * 60L * 60L * 1000L

/**
 * Oldest completion timestamp that may still count as a pending "finished
 * just now" screen. Older rows are history, never a fresh completion.
 */
internal fun pendingCompletionCutoff(nowEpochMillis: Long?): Long =
    nowEpochMillis?.minus(PENDING_COMPLETION_WINDOW_MILLIS) ?: Long.MIN_VALUE

class FocusRepositoryImpl(
    private val database: FocusDatabase,
    private val dispatchers: AppDispatchers,
    private val syncStore: SyncStore? = null,
    private val syncScheduler: (() -> SyncScheduler)? = null,
    private val clock: ActivityClock? = null,
    private val featureFlags: FeatureFlags? = null,
): FocusRepository, FocusPreferencesRepository, BreakRepository {

    override suspend fun getActiveSession(): ActiveFocusSession? = withContext(dispatchers.io) {
        database.focusQueries.selectActiveSession { id, status, durationMs, startedAt, endsAt, pausedRemaining, _ ->
            ActiveFocusSession(
                id = id,
                status = if (status == FocusSessionStatus.PAUSED.name) {
                    FocusSessionStatus.PAUSED
                } else {
                    FocusSessionStatus.RUNNING
                },
                durationMillis = durationMs,
                startedAtEpochMillis = startedAt,
                endsAtEpochMillis = endsAt,
                remainingWhenPausedMillis = pausedRemaining,
            )
        }.executeAsOneOrNull()
    }

    override fun observeActiveSession(): Flow<ActiveFocusSession?> =
        database.focusQueries.selectActiveSession { id, status, durationMs, startedAt, endsAt, pausedRemaining, _ ->
            ActiveFocusSession(
                id = id,
                status = if (status == FocusSessionStatus.PAUSED.name) {
                    FocusSessionStatus.PAUSED
                } else {
                    FocusSessionStatus.RUNNING
                },
                durationMillis = durationMs,
                startedAtEpochMillis = startedAt,
                endsAtEpochMillis = endsAt,
                remainingWhenPausedMillis = pausedRemaining,
            )
        }
            .asFlow()
            .mapToOneOrNull(dispatchers.io)

    override suspend fun saveActiveSession(session: ActiveFocusSession): Unit = withContext(dispatchers.io) {
        database.focusQueries.upsertActiveSession(
            id = session.id,
            status = session.status.name,
            duration_ms = session.durationMillis,
            started_at_epoch_ms = session.startedAtEpochMillis,
            ends_at_epoch_ms = session.endsAtEpochMillis,
            remaining_when_paused_ms = session.remainingWhenPausedMillis,
            updated_at_epoch_ms = session.startedAtEpochMillis,
        )
    }

    override suspend fun clearActiveSession(): Unit = withContext(dispatchers.io) {
        database.focusQueries.deleteAllActive()
    }

    override suspend fun completeSession(session: CompletedFocusSession): FocusStats =
        withContext(dispatchers.io) {
            database.focusQueries.transaction {
                database.focusQueries.insertCompletedSession(
                    id = session.id,
                    duration_ms = session.durationMillis,
                    started_at_epoch_ms = session.startedAtEpochMillis,
                    completed_at_epoch_ms = session.completedAtEpochMillis,
                    completed_epoch_day = session.completedEpochDay,
                )
                database.focusQueries.deleteActiveSession(session.id)
            }
            syncStore?.enqueueFocus(session, clock?.timeZoneId() ?: "UTC")
            syncScheduler?.invoke()?.requestSync()
            statsFor(session.completedEpochDay)
        }

    override suspend fun getActiveBreak(): ActiveBreakSession? = withContext(dispatchers.io) {
        database.breaksQueries.selectActiveBreakSession { id, type, status, durationMs, startedAt, endsAt, pausedRemaining, _ ->
            ActiveBreakSession(
                id = id,
                type = if (type == BreakType.LONG.name) BreakType.LONG else BreakType.SHORT,
                status = if (status == FocusSessionStatus.PAUSED.name) {
                    FocusSessionStatus.PAUSED
                } else {
                    FocusSessionStatus.RUNNING
                },
                durationMillis = durationMs,
                startedAtEpochMillis = startedAt,
                endsAtEpochMillis = endsAt,
                remainingWhenPausedMillis = pausedRemaining,
            )
        }.executeAsOneOrNull()
    }

    override suspend fun saveActiveBreak(session: ActiveBreakSession): Unit = withContext(dispatchers.io) {
        database.breaksQueries.upsertActiveBreakSession(
            id = session.id,
            type = session.type.name,
            status = session.status.name,
            duration_ms = session.durationMillis,
            started_at_epoch_ms = session.startedAtEpochMillis,
            ends_at_epoch_ms = session.endsAtEpochMillis,
            remaining_when_paused_ms = session.remainingWhenPausedMillis,
            updated_at_epoch_ms = session.startedAtEpochMillis,
        )
    }

    override suspend fun clearActiveBreak(): Unit = withContext(dispatchers.io) {
        database.breaksQueries.deleteAllActiveBreakSessions()
    }

    override suspend fun latestUnacknowledgedCompletion(): CompletedFocusSession? =
        withContext(dispatchers.io) {
            // Only a recent completion can be a pending "finished just now"
            // screen. Anything older must never replay as a fresh success.
            val minCompletedAt = pendingCompletionCutoff(clock?.epochMillis())
            database.focusQueries.selectLatestUnacknowledged(minCompletedAt) { id, durationMs, startedAt, completedAt, epochDay, _ ->
                CompletedFocusSession(
                    id = id,
                    durationMillis = durationMs,
                    startedAtEpochMillis = startedAt,
                    completedAtEpochMillis = completedAt,
                    completedEpochDay = epochDay,
                )
            }.executeAsOneOrNull()
        }

    override suspend fun acknowledgeCompletion(id: String): Unit = withContext(dispatchers.io) {
        database.focusQueries.acknowledgeCompletedSession(id)
    }

    override fun observeCompletedSessions(): Flow<List<CompletedFocusSession>> =
        database.focusQueries.selectCompletedSessions { id, durationMs, startedAt, completedAt, epochDay, _ ->
            CompletedFocusSession(
                id = id,
                durationMillis = durationMs,
                startedAtEpochMillis = startedAt,
                completedAtEpochMillis = completedAt,
                completedEpochDay = epochDay,
            )
        }
            .asFlow()
            .mapToList(dispatchers.io)

    override suspend fun statsFor(epochDay: Long): FocusStats =
        withContext(dispatchers.io) { statsForDay(epochDay) }

    override suspend fun saveFocusIntention(
        sessionId: String,
        intention: String?,
        energy: FocusEnergy?,
    ): Unit = withContext(dispatchers.io) {
        val now = clock?.epochMillis() ?: 0L
        val energyName = energy?.name
        database.reflectionsQueries.insertReflectionIntention(
            session_id = sessionId,
            intention = intention,
            energy = energyName,
            updated_at_epoch_ms = now,
        )
        database.reflectionsQueries.updateReflectionIntention(
            intention = intention,
            energy = energyName,
            updated_at_epoch_ms = now,
            session_id = sessionId,
        )
    }

    override suspend fun saveFocusReflectionMood(
        sessionId: String,
        mood: FocusReflectionMood,
    ): Unit = withContext(dispatchers.io) {
        val now = clock?.epochMillis() ?: 0L
        database.reflectionsQueries.insertReflectionMood(
            session_id = sessionId,
            mood = mood.name,
            updated_at_epoch_ms = now,
        )
        database.reflectionsQueries.updateReflectionMood(
            mood = mood.name,
            updated_at_epoch_ms = now,
            session_id = sessionId,
        )
    }

    override suspend fun focusReflection(sessionId: String): FocusReflection? =
        withContext(dispatchers.io) {
            database.reflectionsQueries.selectReflection(sessionId) {
                    _, intention, energy, mood, tag, _ ->
                FocusReflection(
                    sessionId = sessionId,
                    intention = intention,
                    energy = energy?.let { runCatching { FocusEnergy.valueOf(it) }.getOrNull() },
                    mood = mood?.let { runCatching { FocusReflectionMood.valueOf(it) }.getOrNull() },
                    tag = tag,
                )
            }.executeAsOneOrNull()
        }

    override suspend fun saveFocusReflectionTag(sessionId: String, tag: String?): Unit =
        withContext(dispatchers.io) {
            val now = clock?.epochMillis() ?: 0L
            database.reflectionsQueries.insertReflectionTag(
                session_id = sessionId,
                tag = tag,
                updated_at_epoch_ms = now,
            )
            database.reflectionsQueries.updateReflectionTag(
                tag = tag,
                updated_at_epoch_ms = now,
                session_id = sessionId,
            )
        }

    override fun observeJournal(): Flow<List<FocusJournalEntry>> =
        database.reflectionsQueries.selectJournal { sessionId, intention, energy, mood, tag,
                completedAt, epochDay, durationMs ->
            FocusJournalEntry(
                sessionId = sessionId,
                completedAtEpochMillis = completedAt,
                completedEpochDay = epochDay,
                durationMillis = durationMs,
                intention = intention,
                energy = energy?.let { runCatching { FocusEnergy.valueOf(it) }.getOrNull() },
                mood = mood?.let { runCatching { FocusReflectionMood.valueOf(it) }.getOrNull() },
                tag = tag,
            )
        }
            .asFlow()
            .mapToList(dispatchers.io)

    override suspend fun load(): FocusPreferences = withContext(dispatchers.io) {
        val duration = preferenceIntOrRemote(
            KEY_DURATION_MINUTES,
            FeatureParams.FOCUS_DEFAULT_MINUTES,
            FocusPreferences.DEFAULT_DURATION_MINUTES,
            FocusPreferences.MIN_DURATION_MINUTES,
            FocusPreferences.MAX_DURATION_MINUTES,
        )
        val keep = preferenceBoolean(KEY_KEEP_ME_IN_FOCUS, false)
        val shortBreak = preferenceIntOrRemote(
            KEY_SHORT_BREAK_MINUTES,
            FeatureParams.FOCUS_SHORT_BREAK_MINUTES,
            FocusPreferences.DEFAULT_SHORT_BREAK_MINUTES,
            FocusPreferences.MIN_SHORT_BREAK_MINUTES,
            FocusPreferences.MAX_SHORT_BREAK_MINUTES,
        )
        val longBreak = preferenceIntOrRemote(
            KEY_LONG_BREAK_INTERVAL,
            FeatureParams.FOCUS_LONG_BREAK_INTERVAL,
            FocusPreferences.DEFAULT_LONG_BREAK_INTERVAL,
            FocusPreferences.MIN_LONG_BREAK_INTERVAL,
            FocusPreferences.MAX_LONG_BREAK_INTERVAL,
        )
        FocusPreferences(
            defaultDurationMinutes = duration,
            keepMeInFocus = keep,
            blockNotifications = preferenceBoolean(KEY_BLOCK_NOTIFICATIONS, false),
            shortBreakMinutes = shortBreak,
            longBreakIntervalSessions = longBreak,
            autoStartBreak = preferenceBooleanOrRemote(
                KEY_AUTO_START_BREAK,
                FeatureParams.FOCUS_AUTO_START_BREAK,
                true,
            ),
            focusSound = preferenceEnumOrRemote(
                KEY_FOCUS_SOUND,
                FocusSound.FOREST,
                FeatureParams.FOCUS_SOUND,
            ),
            focusSoundVolume = preferenceIntOrRemote(
                KEY_FOCUS_SOUND_VOLUME,
                FeatureParams.FOCUS_VOLUME,
                FocusPreferences.DEFAULT_FOCUS_SOUND_VOLUME,
                FocusPreferences.MIN_FOCUS_SOUND_VOLUME,
                FocusPreferences.MAX_FOCUS_SOUND_VOLUME,
            ),
            showMotivationalQuotes = preferenceBoolean(KEY_SHOW_QUOTES, true),
            ambientAnimation = preferenceBoolean(KEY_AMBIENT_ANIMATION, true),
            screenStayAwake = preferenceBoolean(KEY_SCREEN_STAY_AWAKE, true),
            autoStartScheduledSession = preferenceBoolean(KEY_AUTO_START_SCHEDULED, false),
            schedule = preferenceEnum(KEY_FOCUS_SCHEDULE, FocusSchedule.OFF),
            endSessionOnAppExit = preferenceBoolean(KEY_END_ON_EXIT, false),
            dailyGoalSessions = preferenceIntOrRemote(
                KEY_DAILY_GOAL_SESSIONS,
                FeatureParams.HOME_DAILY_GOAL,
                FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS,
                FocusPreferences.MIN_DAILY_GOAL_SESSIONS,
                FocusPreferences.MAX_DAILY_GOAL_SESSIONS,
            ),
            preset = preferenceEnum(
                KEY_FOCUS_PRESET,
                FocusPreset.from(duration, shortBreak),
            ),
        )
    }

    override suspend fun save(preferences: FocusPreferences): Unit = withContext(dispatchers.io) {
        persistPreferences(preferences)
        syncStore?.let { store ->
            val base = store.state(SyncStore.KEY_PREFERENCES_ROW_VERSION)?.toLongOrNull()
            store.enqueuePreferences(preferences, clock?.epochMillis() ?: 0L, base)
            syncScheduler?.invoke()?.requestSync()
        }
    }

    override suspend fun applyRemote(preferences: FocusPreferences): Unit = withContext(dispatchers.io) {
        // Volume is device-local (it is not part of the synced preferences
        // payload), so a server snapshot must not reset it.
        val localVolume = preferenceInt(
            KEY_FOCUS_SOUND_VOLUME,
            preferences.focusSoundVolume,
            FocusPreferences.MIN_FOCUS_SOUND_VOLUME,
            FocusPreferences.MAX_FOCUS_SOUND_VOLUME,
        )
        val localBlockNotifications = preferenceBoolean(
            KEY_BLOCK_NOTIFICATIONS,
            preferences.blockNotifications,
        )
        persistPreferences(
            preferences.copy(
                focusSoundVolume = localVolume,
                blockNotifications = localBlockNotifications,
                // Presets are a local convenience and are not part of the
                // server payload; infer one from the synced durations.
                preset = FocusPreset.from(preferences.defaultDurationMinutes, preferences.shortBreakMinutes),
            ),
        )
    }

    private fun persistPreferences(preferences: FocusPreferences) {
        val values = listOf(
            KEY_DURATION_MINUTES to preferences.defaultDurationMinutes
                .coerceIn(FocusPreferences.MIN_DURATION_MINUTES, FocusPreferences.MAX_DURATION_MINUTES)
                .toString(),
            KEY_KEEP_ME_IN_FOCUS to preferences.keepMeInFocus.toString(),
            KEY_BLOCK_NOTIFICATIONS to preferences.blockNotifications.toString(),
            KEY_SHORT_BREAK_MINUTES to preferences.shortBreakMinutes
                .coerceIn(FocusPreferences.MIN_SHORT_BREAK_MINUTES, FocusPreferences.MAX_SHORT_BREAK_MINUTES)
                .toString(),
            KEY_LONG_BREAK_INTERVAL to preferences.longBreakIntervalSessions
                .coerceIn(FocusPreferences.MIN_LONG_BREAK_INTERVAL, FocusPreferences.MAX_LONG_BREAK_INTERVAL)
                .toString(),
            KEY_AUTO_START_BREAK to preferences.autoStartBreak.toString(),
            KEY_FOCUS_SOUND to preferences.focusSound.name,
            KEY_FOCUS_SOUND_VOLUME to preferences.focusSoundVolume
                .coerceIn(
                    FocusPreferences.MIN_FOCUS_SOUND_VOLUME,
                    FocusPreferences.MAX_FOCUS_SOUND_VOLUME,
                )
                .toString(),
            KEY_SHOW_QUOTES to preferences.showMotivationalQuotes.toString(),
            KEY_AMBIENT_ANIMATION to preferences.ambientAnimation.toString(),
            KEY_SCREEN_STAY_AWAKE to preferences.screenStayAwake.toString(),
            KEY_AUTO_START_SCHEDULED to preferences.autoStartScheduledSession.toString(),
            KEY_FOCUS_SCHEDULE to preferences.schedule.name,
            KEY_END_ON_EXIT to preferences.endSessionOnAppExit.toString(),
            KEY_DAILY_GOAL_SESSIONS to preferences.dailyGoalSessions
                .coerceIn(FocusPreferences.MIN_DAILY_GOAL_SESSIONS, FocusPreferences.MAX_DAILY_GOAL_SESSIONS)
                .toString(),
            KEY_FOCUS_PRESET to preferences.preset.name,
        )
        database.focusQueries.transaction {
            values.forEach { (key, value) ->
                database.focusQueries.upsertPreference(key, value)
            }
        }
    }

    override suspend fun setDefaultDurationMinutes(minutes: Int): Unit = withContext(dispatchers.io) {
        database.focusQueries.upsertPreference(
            KEY_DURATION_MINUTES,
            minutes.coerceIn(FocusPreferences.MIN_DURATION_MINUTES, FocusPreferences.MAX_DURATION_MINUTES).toString(),
        )
    }

    override suspend fun setKeepMeInFocus(enabled: Boolean): Unit = withContext(dispatchers.io) {
        database.focusQueries.upsertPreference(KEY_KEEP_ME_IN_FOCUS, enabled.toString())
    }

    private fun preferenceInt(key: String, default: Int, min: Int, max: Int): Int =
        preferenceValue(key)
            ?.toIntOrNull()
            ?.coerceIn(min, max)
            ?: default

    private fun preferenceIntOrRemote(
        key: String,
        param: FeatureParam<Int>,
        default: Int,
        min: Int,
        max: Int,
    ): Int = preferenceValue(key)
        ?.toIntOrNull()
        ?.coerceIn(min, max)
        ?: featureFlags?.value(param)?.coerceIn(min, max)
        ?: default

    private fun preferenceBooleanOrRemote(
        key: String,
        param: FeatureParam<Boolean>,
        default: Boolean,
    ): Boolean = preferenceValue(key)
        ?.toBooleanStrictOrNull()
        ?: featureFlags?.value(param)
        ?: default

    private inline fun <reified T : Enum<T>> preferenceEnumOrRemote(
        key: String,
        default: T,
        param: FeatureParam<String>,
    ): T {
        preferenceValue(key)?.let { stored ->
            enumValues<T>().firstOrNull { it.name == stored }?.let { return it }
        }
        val remote = featureFlags?.value(param)
        return enumValues<T>().firstOrNull { it.name.equals(remote, true) } ?: default
    }

    private fun preferenceValue(key: String): String? =
        database.focusQueries.selectPreference(key).executeAsOneOrNull()

    private fun preferenceBoolean(key: String, default: Boolean): Boolean =
        database.focusQueries.selectPreference(key)
            .executeAsOneOrNull()
            ?.toBooleanStrictOrNull()
            ?: default

    private inline fun <reified T : Enum<T>> preferenceEnum(key: String, default: T): T =
        database.focusQueries.selectPreference(key)
            .executeAsOneOrNull()
            ?.let { value -> enumValues<T>().firstOrNull { it.name == value } }
            ?: default

    private suspend fun statsForDay(epochDay: Long): FocusStats {
        val today = database.focusQueries.selectStatsForDay(epochDay).executeAsOne()
        val days = database.focusQueries.selectCompletedDays().executeAsList().toSet()
        var cursor = if (epochDay in days) epochDay else epochDay - 1
        var streak = 0
        while (cursor in days) {
            streak += 1
            cursor -= 1
        }
        return FocusStats(
            sessionsToday = today.session_count.toInt(),
            minutesToday = ((today.duration_ms ?: 0L) / 60_000L).toInt(),
            streakDays = streak,
        )
    }

    private companion object {
        const val KEY_DURATION_MINUTES = "default_duration_minutes"
        const val KEY_KEEP_ME_IN_FOCUS = "keep_me_in_focus"
        const val KEY_BLOCK_NOTIFICATIONS = "block_notifications"
        const val KEY_SHORT_BREAK_MINUTES = "short_break_minutes"
        const val KEY_LONG_BREAK_INTERVAL = "long_break_interval"
        const val KEY_AUTO_START_BREAK = "auto_start_break"
        const val KEY_FOCUS_SOUND = "focus_sound"
        const val KEY_FOCUS_SOUND_VOLUME = "focus_sound_volume"
        const val KEY_SHOW_QUOTES = "show_motivational_quotes"
        const val KEY_AMBIENT_ANIMATION = "ambient_animation"
        const val KEY_SCREEN_STAY_AWAKE = "screen_stay_awake"
        const val KEY_AUTO_START_SCHEDULED = "auto_start_scheduled_session"
        const val KEY_FOCUS_SCHEDULE = "focus_schedule"
        const val KEY_END_ON_EXIT = "end_session_on_app_exit"
        const val KEY_DAILY_GOAL_SESSIONS = "daily_goal_sessions"
        const val KEY_FOCUS_PRESET = "focus_preset"
    }
}
