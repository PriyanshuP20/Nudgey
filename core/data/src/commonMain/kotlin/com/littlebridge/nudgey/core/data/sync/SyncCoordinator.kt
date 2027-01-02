package com.littlebridge.nudgey.core.data.sync

import com.littlebridge.nudgey.core.common.AppDispatchers
import com.littlebridge.nudgey.core.common.AppLog
import com.littlebridge.nudgey.core.common.DeviceInfoProvider
import com.littlebridge.nudgey.core.common.PushTokenProvider
import com.littlebridge.nudgey.core.common.TokenProvider
import com.littlebridge.nudgey.core.database.focus.FocusDatabase
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.activity.CompletedActivitySession
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusSchedule
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.featureflags.FeatureParams
import com.littlebridge.nudgey.core.common.locale.LocaleTagProvider
import com.littlebridge.nudgey.core.network.api.nudgey.ApiException
import com.littlebridge.nudgey.core.network.api.nudgey.DevicePatchDto
import com.littlebridge.nudgey.core.network.api.nudgey.DeviceRegistrationDto
import com.littlebridge.nudgey.core.network.api.nudgey.NudgeyApi
import com.littlebridge.nudgey.core.network.api.nudgey.PreferencesDto
import com.littlebridge.nudgey.core.network.api.nudgey.SyncOperationDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

data class SyncStatus(
    val running: Boolean = false,
    val pendingOperations: Int = 0,
    val lastSuccessEpochMillis: Long? = null,
    val lastError: String? = null,
)

class SyncCoordinator(
    private val api: NudgeyApi,
    private val store: SyncStore,
    private val database: FocusDatabase,
    private val tokenProvider: TokenProvider,
    private val deviceInfo: DeviceInfoProvider,
    private val clock: ActivityClock,
    private val featureFlags: FeatureFlags,
    private val notifications: NotificationHistoryRepository,
    private val pushTokens: PushTokenProvider?,
    private val preferences: FocusPreferencesRepository,
    private val userData: UserDataManager,
    private val dispatchers: AppDispatchers,
    private val json: Json,
    private val localeTagProvider: LocaleTagProvider,
) : SyncScheduler {
    private val scope = CoroutineScope(SupervisorJob() + dispatchers.io)
    private val mutex = Mutex()
    private val syncRequests = Channel<Unit>(Channel.CONFLATED)
    private val _status = MutableStateFlow(SyncStatus())
    val status: StateFlow<SyncStatus> = _status.asStateFlow()

    init {
        // Seed the visible pending count from persisted outbox work so the
        // retry banner is accurate before the first sync completes on a cold
        // start. Guard against overwriting a newer sync result if one races in.
        scope.launch {
            val pending = runCatching { store.pendingCount() }.getOrDefault(0)
            _status.update { current ->
                if (
                    !current.running &&
                    current.pendingOperations == 0 &&
                    current.lastError == null &&
                    current.lastSuccessEpochMillis == null
                ) {
                    current.copy(pendingOperations = pending)
                } else {
                    current
                }
            }
        }
        // Event-driven only: coalesce bursts from write hooks and flush after a
        // short idle window. There is no background polling loop or periodic
        // WorkManager job, so a sleeping backend cannot burn radio/battery.
        scope.launch {
            for (ignored in syncRequests) {
                delay(SYNC_DEBOUNCE_MILLIS)
                while (syncRequests.tryReceive().isSuccess) {
                    // Collapse requests that arrived during the debounce window.
                }
                syncNow()
            }
        }
    }

    override fun requestSync() {
        if (tokenProvider.isGuestSession()) {
            // Guest mode is local-only: leave queued work on device for a
            // future account upgrade and clear any stale sync error.
            _status.update { it.copy(running = false, lastError = null) }
            return
        }
        syncRequests.trySend(Unit)
    }

    fun onLocalGuestSession() {
        _status.update { it.copy(running = false, lastError = null) }
    }

    fun close() {
        syncRequests.close()
        scope.cancel()
    }

    suspend fun syncNow(): Boolean {
        if (!featureFlags.isEnabled(Feature.BACKEND) || !featureFlags.isEnabled(Feature.SYNC)) return true
        if (tokenProvider.isGuestSession()) {
            onLocalGuestSession()
            return true
        }
        return mutex.withLock {
            _status.update { it.copy(running = true, lastError = null) }
            try {
                val token = tokenProvider.refreshAccessToken() ?: tokenProvider.accessToken()
                if (token.isNullOrBlank()) {
                    _status.update { it.copy(running = false, lastError = "Not authenticated") }
                    return@withLock false
                }
                withContext(dispatchers.io) {
                    ensureDevice()
                    backfillLocalHistory()
                    pushOutbox()
                    pullFeed()
                    syncAnnouncements()
                }
                val pending = store.pendingCount()
                _status.update {
                    it.copy(
                        running = false,
                        pendingOperations = pending,
                        lastSuccessEpochMillis = clock.epochMillis(),
                        lastError = null,
                    )
                }
                AppLog.debug("NudgeySync: success pending=$pending")
                true
            } catch (e: ApiException) {
                if (e.status == 401) {
                    tokenProvider.onAuthenticationLost()
                }
                if (e.status == 410 && e.code == "E-ACCOUNT-GONE") {
                    clearLocalAccount()
                }
                fail("${e.status} ${e.code}${e.detail?.let { ": $it" } ?: ""}")
                false
            } catch (t: Throwable) {
                fail(t.message ?: t::class.simpleName ?: "sync failed")
                false
            }
        }
    }

    private suspend fun clearLocalAccount() {
        runCatching { userData.deleteAll() }
        runCatching { store.clear() }
        tokenProvider.onAuthenticationLost()
        AppLog.debug("NudgeySync: account gone; local data cleared")
    }

    private suspend fun fail(reason: String) {
        val pending = runCatching { store.pendingCount() }.getOrDefault(0)
        _status.update { it.copy(running = false, pendingOperations = pending, lastError = reason) }
        AppLog.debug("NudgeySync: failed $reason")
    }

    private suspend fun ensureDevice() {
        val storedClientId = store.state(SyncStore.KEY_CLIENT_ID)
        // Prefer the platform-stable id so reinstalls reuse the same device row
        // instead of creating a new entry on every install.
        val clientId = deviceInfo.stableDeviceId
            ?: storedClientId
            ?: SyncStore.randomUuid()
        val identityChanged = storedClientId != clientId
        // Refresh the profile on every sync so backend guest/registration
        // changes after an account link are reflected promptly.
        val me = api.me()
        store.putState(SyncStore.KEY_USER_ID, me.userId)
        if (identityChanged || store.state(SyncStore.KEY_DEVICE_VERSION) != deviceInfo.appVersion) {
            api.registerDevice(
                DeviceRegistrationDto(
                    clientId = clientId,
                    platform = deviceInfo.platform,
                    appVersion = deviceInfo.appVersion,
                    locale = deviceInfo.locale,
                    timezone = clock.timeZoneId(),
                    deviceModel = deviceInfo.deviceModel,
                ),
            )
            store.putState(SyncStore.KEY_CLIENT_ID, clientId)
            store.putState(SyncStore.KEY_DEVICE_VERSION, deviceInfo.appVersion)
            // Force the push token onto the (possibly new) device row. If the
            // token cannot be read yet, the empty marker retries next sync.
            store.putState(SyncStore.KEY_FCM_TOKEN, "")
        }
        syncPushToken(clientId)
        AppLog.debug("NudgeySync: device ready $clientId version=${deviceInfo.appVersion}")
    }

    private suspend fun syncPushToken(clientId: String) {
        val provider = pushTokens ?: return
        val token = withTimeoutOrNull(10_000) { provider.token() } ?: return
        if (store.state(SyncStore.KEY_FCM_TOKEN) == token) return
        runCatching {
            api.patchDevice(
                clientId,
                DevicePatchDto(fcmToken = token, topics = PUSH_TOPICS),
            )
            provider.subscribe(PUSH_TOPICS)
        }.onSuccess {
            store.putState(SyncStore.KEY_FCM_TOKEN, token)
            AppLog.debug("NudgeySync: push token registered")
        }.onFailure { error ->
            if (error is ApiException && error.status == 401) throw error
            AppLog.debug("NudgeySync: push token registration failed ${error.message}")
        }
    }

    /**
     * Existing installs made local progress before the outbox existed. Upload
     * that history exactly once; the server deduplicates by session id.
     */
    private suspend fun backfillLocalHistory() {
        if (store.state(SyncStore.KEY_BACKFILL_DONE) == "true") return
        val timezone = clock.timeZoneId()
        var queued = 0
        database.focusQueries.selectCompletedSessions().executeAsList().forEach { row ->
            store.enqueueFocus(
                CompletedFocusSession(
                    id = row.id,
                    durationMillis = row.duration_ms,
                    startedAtEpochMillis = row.started_at_epoch_ms,
                    completedAtEpochMillis = row.completed_at_epoch_ms,
                    completedEpochDay = row.completed_epoch_day,
                ),
                timezone,
            )
            queued++
        }
        database.activitiesQueries.selectCompletedActivitySessions().executeAsList().forEach { row ->
            store.enqueueActivity(
                CompletedActivitySession(
                    id = row.id,
                    activityId = row.activity_id,
                    durationMillis = row.duration_ms,
                    startedAtEpochMillis = row.started_at_epoch_ms,
                    completedAtEpochMillis = row.completed_at_epoch_ms,
                    completedEpochDay = row.completed_epoch_day,
                ),
                timezone,
            )
            queued++
        }
        store.putState(SyncStore.KEY_BACKFILL_DONE, "true")
        if (queued > 0) AppLog.debug("NudgeySync: backfilled $queued local session(s)")
    }

    private suspend fun pushOutbox() {
        // Keep each request short: backend applies operations serially and a
        // large batch can exceed the 30s client timeout on slow instances.
        repeat(25) {
            val ops = store.pending(featureFlags.value(FeatureParams.SYNC_BATCH_OPS))
            if (ops.isEmpty()) return
            AppLog.debug("NudgeySync: push ${ops.size} operation(s)")
            val response = api.push(
                ops.map { op ->
                    SyncOperationDto(
                        operationId = op.operationId,
                        type = op.type,
                        schemaVersion = op.schemaVersion,
                        occurredAtEpochMillis = op.occurredAtEpochMillis,
                        payload = json.parseToJsonElement(op.payload).jsonObject,
                    )
                },
            )
            val byId = response.results.associateBy { it.operationId }
            for (op in ops) {
                val result = byId[op.operationId] ?: continue
                when (result.status) {
                    "applied", "duplicate" -> {
                        store.delete(op.operationId)
                        if (op.type == "PREFERENCES_UPDATED" && result.rowVersion != null) {
                            store.putState(SyncStore.KEY_PREFERENCES_ROW_VERSION, result.rowVersion.toString())
                        }
                    }
                    "rejected" -> {
                        if (result.retryable) {
                            val reason = result.reason ?: "retryable rejection"
                            if (reason == "E-PREFERENCE-VERSION" && op.type == "PREFERENCES_UPDATED") {
                                retryPreferences(op, reason)
                            } else {
                                store.recordFailure(
                                    op.operationId,
                                    reason,
                                    clock.epochMillis(),
                                )
                            }
                        } else {
                            store.markDead(op.operationId, result.reason ?: "terminal rejection")
                        }
                    }
                }
            }
        }
    }

    private suspend fun retryPreferences(op: OutboxOperation, reason: String) {
        val payload = json.parseToJsonElement(op.payload).jsonObject
        val preferences = payload["preferences"]?.jsonObject ?: return
        val server = api.preferences()
        store.putState(SyncStore.KEY_PREFERENCES_ROW_VERSION, server.rowVersion.toString())
        store.delete(op.operationId)
        store.enqueuePreferencesJson(preferences, clock.epochMillis(), server.rowVersion)
        AppLog.debug("NudgeySync: rebased preferences after $reason")
    }

    private suspend fun pullFeed() {
        var cursor = store.state(SyncStore.KEY_CURSOR)
        var resetForExpiry = false
        var pages = 0
        while (pages < 10) {
            pages++
            val page = try {
                api.pull(cursor)
            } catch (e: ApiException) {
                if (!resetForExpiry && e.status == 410 && e.code == "E-SYNC-CURSOR-GONE") {
                    resetForExpiry = true
                    AppLog.debug("NudgeySync: cursor expired; re-pulling from the start")
                    cursor = "0"
                    store.putState(SyncStore.KEY_CURSOR, "0")
                    continue
                }
                throw e
            }
            AppLog.debug("NudgeySync: pull ${page.response.results.size} entry(ies)")
            page.response.results.forEach { applyEntry(it) }
            page.response.tombstones.forEach { tombstone ->
                when (tombstone.kind) {
                    "focus_session" -> database.focusQueries.deleteCompletedSessionById(tombstone.targetId)
                    "activity_session" -> database.activitiesQueries.deleteCompletedActivitySessionById(tombstone.targetId)
                }
            }
            val next = page.nextCursor
            if (next.isNullOrBlank() || next == cursor) {
                if (next != null) store.putState(SyncStore.KEY_CURSOR, next)
                return
            }
            cursor = next
            store.putState(SyncStore.KEY_CURSOR, next)
        }
    }

    private suspend fun applyEntry(entry: JsonObject) {
        when (entry.string("type")) {
            "FOCUS_SESSION" -> {
                val session = entry["session"]?.jsonObject ?: return
                val id = session.string("sessionId") ?: return
                val completed = session.long("completedAtEpochMillis") ?: return
                val started = session.long("startedAtEpochMillis") ?: return
                val durationSeconds = session.long("durationSeconds") ?: 0
                val day = session.long("completedEpochDay") ?: clock.localEpochDay()
                // Pulled history is already-completed work from the account,
                // not a completion waiting to be acknowledged on this device.
                // Marking it unacknowledged would replay old "Great job!"
                // screens (and auto-break timers) every time Focus opens.
                database.focusQueries.importCompletedSession(
                    id = id,
                    duration_ms = durationSeconds * 1000,
                    started_at_epoch_ms = started,
                    completed_at_epoch_ms = completed,
                    completed_epoch_day = day,
                    acknowledged = 1L,
                )
            }
            "ACTIVITY_SESSION" -> {
                val session = entry["session"]?.jsonObject ?: return
                val id = session.string("sessionId") ?: return
                val activityId = session.string("activityId") ?: return
                val completed = session.long("completedAtEpochMillis") ?: return
                val started = session.long("startedAtEpochMillis") ?: return
                val durationSeconds = session.long("durationSeconds") ?: 0
                val day = session.long("completedEpochDay") ?: clock.localEpochDay()
                database.activitiesQueries.insertCompletedActivitySession(
                    id = id,
                    activity_id = activityId,
                    duration_ms = durationSeconds * 1000,
                    started_at_epoch_ms = started,
                    completed_at_epoch_ms = completed,
                    completed_epoch_day = day,
                )
            }
            "PREFERENCES" -> {
                val hasPendingLocal = store.pending(100).any { it.type == "PREFERENCES_UPDATED" }
                val remote = entry["preferences"]?.jsonObject
                if (!hasPendingLocal && remote != null) {
                    runCatching {
                        preferences.applyRemote(
                            json.decodeFromJsonElement(PreferencesDto.serializer(), remote).toDomain(),
                        )
                    }
                }
                if (!hasPendingLocal) {
                    entry.long("rowVersion")?.let {
                        store.putState(SyncStore.KEY_PREFERENCES_ROW_VERSION, it.toString())
                    }
                }
            }
        }
    }

    private suspend fun syncAnnouncements() {
        if (!featureFlags.isEnabled(Feature.NOTIFICATIONS)) return
        var cursor: String? = null
        var total = 0
        repeat(10) {
            val (page, next) = api.notifications(cursor)
            total += page.items.size
            val localeTag = localeTagProvider.currentTag()
            page.items.forEach { item ->
                val copy = (localeTag?.let { item.copy[it] } ?: item.copy["en"]
                    ?: item.copy.values.firstOrNull())?.jsonObject ?: return@forEach
                val title = copy.string("title") ?: return@forEach
                val body = copy.string("body") ?: return@forEach
                val action = when (item.action.string("type")) {
                    "focus" -> NotificationAction.OpenFocus
                    "progress" -> NotificationAction.OpenProgress
                    "activity_landing" -> NotificationAction.OpenActivityLanding
                    "activity" -> item.action.string("id")?.let(NotificationAction::OpenActivity)
                        ?: NotificationAction.None
                    else -> NotificationAction.None
                }
                notifications.add(
                    AppNotification(
                        id = item.id,
                        category = when (item.category) {
                            "TIP" -> NotificationCategory.TIP
                            else -> NotificationCategory.UPDATE
                        },
                        title = title,
                        description = body,
                        createdAtEpochMillis = item.publishedAtEpochMillis,
                        createdEpochDay = clock.localEpochDayAt(item.publishedAtEpochMillis),
                        read = false,
                        action = action,
                    ),
                )
            }
            if (next.isNullOrBlank() || next == cursor) {
                AppLog.debug("NudgeySync: notifications $total")
                return
            }
            cursor = next
        }
        AppLog.debug("NudgeySync: notifications $total")
    }

    private fun PreferencesDto.toDomain(): FocusPreferences = FocusPreferences(
        defaultDurationMinutes = defaultDurationMinutes,
        keepMeInFocus = keepMeInFocus,
        shortBreakMinutes = shortBreakMinutes,
        longBreakIntervalSessions = longBreakIntervalSessions,
        autoStartBreak = autoStartBreak,
        focusSound = FocusSound.entries.firstOrNull { it.name == focusSound } ?: FocusSound.FOREST,
        showMotivationalQuotes = showMotivationalQuotes,
        ambientAnimation = ambientAnimation,
        screenStayAwake = screenStayAwake,
        autoStartScheduledSession = autoStartScheduledSession,
        schedule = FocusSchedule.entries.firstOrNull { it.name == schedule } ?: FocusSchedule.OFF,
        endSessionOnAppExit = endSessionOnAppExit,
        dailyGoalSessions = dailyGoalSessions,
    )

    private fun JsonObject.string(key: String): String? =
        this[key]?.jsonPrimitive?.contentOrNull

    private fun JsonObject.long(key: String): Long? =
        this[key]?.jsonPrimitive?.longOrNull

    private companion object {
        const val SYNC_DEBOUNCE_MILLIS = 1_500L
        val PUSH_TOPICS = listOf("announcements", "reminders", "missions")
    }
}
