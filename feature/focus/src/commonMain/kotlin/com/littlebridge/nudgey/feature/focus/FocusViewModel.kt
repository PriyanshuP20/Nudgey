package com.littlebridge.nudgey.feature.focus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.analytics.AnalyticsService
import com.littlebridge.nudgey.core.domain.focus.ActiveBreakSession
import com.littlebridge.nudgey.core.domain.focus.ActiveFocusSession
import com.littlebridge.nudgey.core.domain.focus.BreakType
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusEnergy
import com.littlebridge.nudgey.core.domain.focus.FocusReflectionMood
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreset
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusSessionStatus
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import com.littlebridge.nudgey.core.domain.focus.FocusStats
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.feature.focus.session.BreakSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusCompletion
import com.littlebridge.nudgey.feature.focus.session.FocusSessionManager
import com.littlebridge.nudgey.feature.focus.session.FocusSystemController
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.notifications_focus_body
import com.littlebridge.nudgey.localization.notifications_focus_title
import org.jetbrains.compose.resources.getString

class FocusViewModel(
    private val sessionManager: FocusSessionManager,
    private val repository: FocusRepository,
    private val preferences: FocusPreferencesRepository,
    private val system: FocusSystemController,
    private val analytics: AnalyticsService,
    private val startRequests: FocusStartRequests,
    private val notificationHistory: NotificationHistoryRepository,
    private val breakManager: BreakSessionManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    private val _exitEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val exitEvents: SharedFlow<Unit> = _exitEvents.asSharedFlow()

    private var tickerJob: Job? = null
    private var breakTickerJob: Job? = null
    private var initialized = false
    private var keepRequested = false
    private var collectingStartRequests = false

    /** A start request received while the completion glow is still running. */
    private var startRequestAfterCompletion = false

    init {
        viewModelScope.launch { initialize() }
    }

    fun startFocus() {
        if (_uiState.value.hasActiveSession) return
        val draft = _uiState.value
        val intention = draft.intention.trim().takeIf { it.isNotBlank() }
        viewModelScope.launch {
            startSession(draft.durationMinutes)
            val active = sessionManager.active.value ?: return@launch
            val saved = execute("saveFocusIntention", error = FocusError.COMPLETE_FAILED) {
                repository.saveFocusIntention(active.id, intention, draft.energy)
            }.isSuccess
            if (saved) {
                _uiState.update { it.copy(intention = intention.orEmpty()) }
            }
        }
    }

    fun setIntention(value: String) {
        _uiState.update { it.copy(intention = value.take(MAX_INTENTION_LENGTH)) }
    }

    fun setEnergy(value: FocusEnergy) {
        _uiState.update { it.copy(energy = value) }
    }

    fun saveReflection(mood: FocusReflectionMood) {
        val sessionId = _uiState.value.completedSession?.id ?: return
        viewModelScope.launch {
            val saved = execute("saveFocusReflectionMood", error = FocusError.COMPLETE_FAILED) {
                repository.saveFocusReflectionMood(sessionId, mood)
            }.isSuccess
            if (saved) {
                _uiState.update { it.copy(reflectionMood = mood) }
            }
        }
    }

    fun saveReflectionTag(tag: String?) {
        val sessionId = _uiState.value.completedSession?.id ?: return
        viewModelScope.launch {
            val saved = execute("saveFocusReflectionTag", error = FocusError.COMPLETE_FAILED) {
                repository.saveFocusReflectionTag(sessionId, tag)
            }.isSuccess
            if (saved) {
                _uiState.update { it.copy(reflectionTag = tag) }
            }
        }
    }

    fun pauseOrResume() {
        val state = _uiState.value
        if (state.phase == FocusPhase.COMPLETING || state.phase == FocusPhase.COMPLETED) return
        if (state.phase == FocusPhase.READY || state.phase == FocusPhase.ERROR) {
            startFocus()
            return
        }
        val operationFailure = if (state.phase == FocusPhase.RUNNING) {
            FocusError.PAUSE_FAILED
        } else {
            FocusError.RESUME_FAILED
        }
        viewModelScope.launch {
            execute("pauseOrResume", error = operationFailure) {
                if (state.phase == FocusPhase.RUNNING) {
                    if (sessionManager.pause()) {
                        applySession(sessionManager.active.value)
                        syncReminderService()
                        analytics.logEvent("focus_paused")
                    } else {
                        completeIfDue()
                    }
                } else {
                    if (sessionManager.resume()) {
                        applySession(sessionManager.active.value)
                        syncReminderService()
                        analytics.logEvent("focus_resumed")
                    } else {
                        _stateError(FocusError.RESUME_FAILED)
                    }
                }
            }
        }
    }

    fun setFocusScreenActive(active: Boolean) {
        val stayAwake = active && _uiState.value.screenStayAwake
        runCatching { system.setScreenStayAwake(stayAwake) }
    }

    fun requestClose() {
        val state = _uiState.value
        when {
            state.phase == FocusPhase.COMPLETING -> Unit
            state.phase == FocusPhase.BREAK -> skipBreak()
            state.phase == FocusPhase.COMPLETED -> acknowledgeAndExit()
            state.hasActiveSession -> _uiState.update { it.copy(endSessionDialogVisible = true) }
            else -> emitExit()
        }
    }

    fun dismissEndSessionDialog() {
        _uiState.update { it.copy(endSessionDialogVisible = false) }
    }

    fun confirmEndSession() {
        _uiState.update { it.copy(endSessionDialogVisible = false) }
        viewModelScope.launch {
            tickerJob?.cancel()
            val cancelled = execute("cancelFocusSession", error = FocusError.COMPLETE_FAILED) {
                sessionManager.cancel()
            }.isSuccess
            if (!cancelled) return@launch
            execute("stopFocusServices", error = FocusError.SYSTEM_FAILED) {
                system.stopFocusReminder()
                system.restoreNotificationSilencing()
                system.cancelBreakReminder()
            }
            analytics.logEvent("focus_session_ended")
            emitExit()
        }
    }

    fun toggleNotificationSilencing() {
        val state = _uiState.value
        if (state.notificationToggle == FocusToggleState.ENABLING) return
        viewModelScope.launch {
            refreshSystemStateInternal()
            val latest = _uiState.value
            when (latest.notificationToggle) {
                FocusToggleState.ON -> {
                    execute("restoreNotificationSilencing", error = FocusError.SYSTEM_FAILED) {
                        system.restoreNotificationSilencing()
                    }
                    refreshSystemStateInternal()
                    syncReminderService()
                }
                FocusToggleState.PERMISSION_REQUIRED -> {
                    _uiState.update { it.copy(permissionDialog = FocusPermissionDialog.NOTIFICATION_SILENCE) }
                }
                FocusToggleState.ENABLING -> Unit
                FocusToggleState.OFF -> {
                    _uiState.update { it.copy(notificationToggle = FocusToggleState.ENABLING) }
                    val enabled = execute("silenceNotifications") {
                        system.silenceNotifications()
                    }.getOrDefault(false)
                    if (enabled) {
                        _uiState.update { it.copy(notificationToggle = FocusToggleState.ON) }
                        analytics.logEvent("focus_notifications_silenced")
                    } else {
                        _uiState.update { it.copy(error = FocusError.SYSTEM_FAILED) }
                        refreshSystemStateInternal()
                    }
                    syncReminderService()
                }
            }
        }
    }

    fun toggleKeepMeInFocus() {
        val state = _uiState.value
        if (state.keepMeInFocusToggle == FocusToggleState.ENABLING) return
        viewModelScope.launch {
            when (state.keepMeInFocusToggle) {
                FocusToggleState.ON -> {
                    keepRequested = false
                    execute("setKeepMeInFocus(false)", error = FocusError.SYSTEM_FAILED) {
                        preferences.setKeepMeInFocus(false)
                    }
                    execute("stopFocusReminder", error = FocusError.SYSTEM_FAILED) {
                        system.stopFocusReminder()
                    }
                    syncReminderService()
                    refreshSystemStateInternal()
                }
                FocusToggleState.PERMISSION_REQUIRED -> {
                    _uiState.update { it.copy(permissionDialog = FocusPermissionDialog.NOTIFICATIONS) }
                }
                FocusToggleState.ENABLING -> Unit
                FocusToggleState.OFF -> {
                    _uiState.update { it.copy(keepMeInFocusToggle = FocusToggleState.ENABLING) }
                    val started = execute("startFocusReminder") {
                        system.startFocusReminder()
                    }.getOrDefault(false)
                    if (started) {
                        keepRequested = true
                        execute("setKeepMeInFocus(true)", error = FocusError.SYSTEM_FAILED) {
                            preferences.setKeepMeInFocus(true)
                        }
                        analytics.logEvent("focus_reminder_enabled")
                    } else {
                        keepRequested = false
                        execute("setKeepMeInFocus(false)", error = FocusError.SYSTEM_FAILED) {
                            preferences.setKeepMeInFocus(false)
                        }
                        _stateError(FocusError.SYSTEM_FAILED)
                    }
                    refreshSystemStateInternal()
                    syncReminderService()
                }
            }
        }
    }

    fun dismissPermissionDialog() {
        _uiState.update { it.copy(permissionDialog = null) }
    }

    fun openPermissionSettings() {
        when (_uiState.value.permissionDialog) {
            FocusPermissionDialog.NOTIFICATION_SILENCE -> system.openNotificationSilenceSettings()
            FocusPermissionDialog.NOTIFICATIONS -> system.openNotificationSettings()
            null -> Unit
        }
        _uiState.update { it.copy(permissionDialog = null) }
    }

    fun refreshSystemState() {
        viewModelScope.launch { refreshSystemStateInternal() }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }

    fun retry() {
        _uiState.update { it.copy(error = null) }
        viewModelScope.launch {
            if (sessionManager.active.value == null) {
                initialized = false
                initialize()
            } else {
                startTicker()
            }
        }
    }

    fun continueAfterCompletion() {
        viewModelScope.launch {
            runCatching { breakManager.clear() }
            acknowledgeAndExit()
        }
    }

    fun pauseOrResumeBreak() {
        if (_uiState.value.phase != FocusPhase.BREAK) return
        val active = breakManager.active.value ?: return
        viewModelScope.launch {
            runCatching {
                if (active.status == FocusSessionStatus.RUNNING) breakManager.pause() else breakManager.resume()
                applyBreak(breakManager.active.value)
            }.onFailure { _stateError(FocusError.PAUSE_FAILED) }
        }
    }

    fun skipBreak() {
        breakTickerJob?.cancel()
        viewModelScope.launch {
            runCatching { breakManager.clear() }
            runCatching { system.cancelBreakReminder() }
            _uiState.update {
                it.copy(
                    phase = FocusPhase.COMPLETED,
                    breakRemainingMillis = 0L,
                    breakProgress = 0f,
                    breakPaused = false,
                )
            }
            analytics.logEvent("focus_break_skipped")
        }
    }

    /**
     * Applies a one-tap rhythm while the timer is still idle. Custom keeps the
     * current duration/break; fixed presets overwrite both and persist.
     */
    fun selectPreset(preset: FocusPreset) {
        val current = _uiState.value
        if (current.phase != FocusPhase.READY) return
        val duration = preset.durationMinutes ?: current.durationMinutes
        val breakMinutes = preset.breakMinutes ?: current.shortBreakMinutes
        _uiState.update {
            it.copy(
                focusPreset = preset,
                durationMinutes = duration,
                remainingMillis = duration * 60_000L,
                shortBreakMinutes = breakMinutes,
            )
        }
        viewModelScope.launch {
            runCatching {
                val prefs = preferences.load()
                preferences.save(
                    prefs.copy(
                        defaultDurationMinutes = duration,
                        shortBreakMinutes = breakMinutes,
                        preset = preset,
                    ),
                )
            }
        }
    }

    private suspend fun initialize() {
        if (initialized) return
        initialized = true
        val initializedOk = execute("initialize") {
            val prefs = preferences.load()
            val requestedDuration = startRequests.consumePendingDuration()
            keepRequested = prefs.keepMeInFocus
            _uiState.update {
                it.copy(
                    durationMinutes = requestedDuration ?: prefs.defaultDurationMinutes,
                    focusPreset = if (requestedDuration == null) {
                        prefs.preset
                    } else {
                        com.littlebridge.nudgey.core.domain.focus.FocusPreset.from(
                            requestedDuration,
                            prefs.shortBreakMinutes,
                        )
                    },
                    showMotivationalQuotes = prefs.showMotivationalQuotes,
                    autoStartBreak = prefs.autoStartBreak,
                    ambientAnimation = prefs.ambientAnimation,
                    screenStayAwake = prefs.screenStayAwake,
                    shortBreakMinutes = prefs.shortBreakMinutes,
                    longBreakIntervalSessions = prefs.longBreakIntervalSessions,
                )
            }

            val activeBreak = breakManager.restore()
            if (activeBreak != null && breakManager.remainingMillis() > 0L) {
                val pending = repository.latestUnacknowledgedCompletion()
                if (pending != null) {
                    _uiState.update {
                        it.copy(
                            completedSession = pending,
                            stats = runCatching { repository.statsFor(pending.completedEpochDay) }
                                .getOrDefault(FocusStats()),
                        )
                    }
                }
                applyBreak(activeBreak)
                startBreakTicker()
                return@execute
            }
            if (activeBreak != null) {
                runCatching { breakManager.clear() }
            }

            val active = sessionManager.restore()
            if (active != null) {
                val completion = sessionManager.sync()
                if (completion != null) {
                    handleCompletion(completion)
                } else {
                    applySession(active)
                    loadReflection(active.id)
                    refreshSystemStateInternal()
                    startTicker()
                    syncReminderService()
                }
            } else {
                val pending = repository.latestUnacknowledgedCompletion()
                if (pending != null) {
                    showPendingCompletion(pending)
                } else {
                    runCatching { system.restoreNotificationSilencing() }
                    _uiState.update {
                        it.copy(
                            phase = FocusPhase.READY,
                            durationMinutes = _uiState.value.durationMinutes,
                            remainingMillis = _uiState.value.durationMinutes * 60_000L,
                            progress = 0f,
                            completedSession = null,
                            stats = FocusStats(),
                            intention = "",
                            energy = null,
                            reflectionMood = null,
                            reflectionTag = null,
                        )
                    }
                }
            }
        }.isSuccess
        if (!initializedOk) {
            _uiState.update { it.copy(phase = FocusPhase.ERROR, error = FocusError.START_FAILED) }
        }
        startStartRequestCollection()
    }

    private fun startStartRequestCollection() {
        if (collectingStartRequests) return
        collectingStartRequests = true
        viewModelScope.launch {
            startRequests.requests.collect {
                if (_uiState.value.phase == FocusPhase.COMPLETING) {
                    // A notification "Start another" tap can arrive during the
                    // completion glow. Hold it until the phase settles instead
                    // of dropping it or restarting the timer mid-glow.
                    startRequestAfterCompletion = true
                    return@collect
                }
                applyStartRequest()
            }
        }
    }

    /**
     * Applies a start request that arrived while the completion glow was
     * running. Called only after the phase has settled to COMPLETED or BREAK.
     */
    private suspend fun applyPendingStartRequest() {
        if (!startRequestAfterCompletion) return
        startRequestAfterCompletion = false
        applyStartRequest()
    }

    /** Prepares the focus screen for a new session after a start request. */
    private suspend fun applyStartRequest() {
        startRequests.consumePendingDuration()?.let { minutes ->
            _uiState.update {
                it.copy(
                    durationMinutes = minutes,
                    remainingMillis = minutes * 60_000L,
                    focusPreset = FocusPreset.from(minutes, it.shortBreakMinutes),
                )
            }
        }
        if (_uiState.value.phase == FocusPhase.BREAK) {
            breakTickerJob?.cancel()
            runCatching { breakManager.clear() }
            runCatching { system.cancelBreakReminder() }
        }
        tickerJob?.cancel()
        if (_uiState.value.hasActiveSession) {
            startTicker()
        } else {
            _uiState.update {
                it.copy(
                    phase = FocusPhase.READY,
                    completedSession = null,
                    stats = FocusStats(),
                    intention = "",
                    energy = null,
                    reflectionMood = null,
                    reflectionTag = null,
                    error = null,
                    endSessionDialogVisible = false,
                    permissionDialog = null,
                )
            }
        }
    }

    private suspend fun startSession(durationMinutes: Int) {
        val started = execute("startSession") {
            val session = sessionManager.start(durationMinutes)
            runCatching { system.cancelBreakReminder() }
            _uiState.update { it.copy(durationMinutes = durationMinutes, error = null) }
            applySession(session)
            refreshSystemStateInternal()
            startTicker()
            syncReminderService()
            analytics.logEvent("focus_session_started", mapOf("duration_minutes" to durationMinutes))
        }.isSuccess
        if (!started) {
            _uiState.update { it.copy(phase = FocusPhase.ERROR, error = FocusError.START_FAILED) }
        }
    }

    private fun startTicker() {
        if (tickerJob?.isActive == true) return
        tickerJob = viewModelScope.launch {
            while (isActive) {
                delay(500)
                if (_uiState.value.phase == FocusPhase.COMPLETED ||
                    _uiState.value.phase == FocusPhase.COMPLETING
                ) {
                    break
                }
                val completion = execute("tickerSync", error = FocusError.COMPLETE_FAILED) {
                    sessionManager.sync()
                }.getOrNull()
                if (completion != null) {
                    handleCompletion(completion)
                    break
                }
                val active = sessionManager.active.value
                if (active == null) {
                    val pending = runCatching { repository.latestUnacknowledgedCompletion() }.getOrNull()
                    if (pending != null) {
                        showPendingCompletion(pending)
                    } else if (_uiState.value.hasActiveSession) {
                        emitExit()
                    }
                    break
                }
                applySession(active)
            }
        }
    }

    private fun applySession(session: ActiveFocusSession?) {
        if (session == null) return
        _uiState.update {
            it.copy(
                phase = if (session.status == FocusSessionStatus.PAUSED) {
                    FocusPhase.PAUSED
                } else {
                    FocusPhase.RUNNING
                },
                durationMinutes = (session.durationMillis / 60_000L).toInt(),
                remainingMillis = sessionManager.remainingMillis(),
                progress = sessionManager.progress(),
            )
        }
    }

    private suspend fun completeIfDue() {
        tickerJob?.cancel()
        val completion = execute("syncDue", error = FocusError.COMPLETE_FAILED) {
            sessionManager.sync()
        }.getOrNull()
        if (completion != null) {
            handleCompletion(completion)
        }
    }

    private suspend fun handleCompletion(completion: FocusCompletion) {
        _uiState.update {
            it.copy(
                phase = FocusPhase.COMPLETING,
                remainingMillis = 0L,
                progress = 1f,
                completedSession = completion.session,
                stats = completion.stats,
                notificationToggle = FocusToggleState.OFF,
                keepMeInFocusToggle = FocusToggleState.OFF,
                error = null,
            )
        }
        keepRequested = false
        runCatching { preferences.setKeepMeInFocus(false) }
        val autoStartBreak = _uiState.value.autoStartBreak
        runCatching {
            system.stopFocusReminder()
            system.restoreNotificationSilencing()
            if (!autoStartBreak) {
                system.scheduleBreakReminder(
                    minutes = _uiState.value.shortBreakMinutes,
                    completedAtEpochMillis = completion.session.completedAtEpochMillis,
                    completionId = completion.session.id,
                )
            }
            system.showCompletionNotification(completion.session, completion.stats)
        }
        analytics.logEvent(
            "focus_session_completed",
            mapOf("duration_minutes" to (completion.session.durationMillis / 60_000L).toInt()),
        )
        recordCompletionNotification(completion.session)
        loadReflection(completion.session.id)
        delay(COMPLETION_GLOW_MILLIS)
        if (autoStartBreak) {
            startBreak(completion.stats)
        } else {
            _uiState.update { it.copy(phase = FocusPhase.COMPLETED) }
        }
        applyPendingStartRequest()
    }

    private suspend fun showPendingCompletion(session: CompletedFocusSession) {
        val stats = runCatching { repository.statsFor(session.completedEpochDay) }
            .getOrDefault(com.littlebridge.nudgey.core.domain.focus.FocusStats())
        _uiState.update {
            it.copy(
                phase = FocusPhase.COMPLETED,
                remainingMillis = 0L,
                progress = 1f,
                durationMinutes = (session.durationMillis / 60_000L).toInt(),
                completedSession = session,
                stats = stats,
                notificationToggle = FocusToggleState.OFF,
                keepMeInFocusToggle = FocusToggleState.OFF,
            )
        }
        keepRequested = false
        runCatching { preferences.setKeepMeInFocus(false) }
        loadReflection(session.id)
        val autoStartBreak = _uiState.value.autoStartBreak
        runCatching {
            system.stopFocusReminder()
            system.restoreNotificationSilencing()
            if (!autoStartBreak) {
                system.scheduleBreakReminder(
                    minutes = _uiState.value.shortBreakMinutes,
                    completedAtEpochMillis = session.completedAtEpochMillis,
                    completionId = session.id,
                )
            }
        }
        recordCompletionNotification(session)
        if (autoStartBreak) {
            startBreak(stats)
        }
    }

    private suspend fun startBreak(stats: FocusStats) {
        val state = _uiState.value
        val interval = state.longBreakIntervalSessions.coerceAtLeast(1)
        val isLong = stats.sessionsToday > 0 && stats.sessionsToday % interval == 0
        val minutes = if (isLong) state.shortBreakMinutes * 2 else state.shortBreakMinutes
        runCatching {
            val breakSession = breakManager.start(
                type = if (isLong) BreakType.LONG else BreakType.SHORT,
                durationMinutes = minutes,
            )
            tickerJob?.cancel()
            system.cancelBreakReminder()
            _uiState.update {
                it.copy(
                    phase = FocusPhase.BREAK,
                    breakDurationMinutes = minutes,
                    breakRemainingMillis = breakManager.remainingMillis(),
                    breakProgress = breakManager.progress(),
                    breakPaused = false,
                    breakIsLong = isLong,
                )
            }
            startBreakTicker()
            analytics.logEvent(
                "focus_break_started",
                mapOf("minutes" to minutes, "long_break" to isLong),
            )
        }.onFailure {
            _uiState.update { it.copy(phase = FocusPhase.COMPLETED) }
        }
    }

    private fun startBreakTicker() {
        breakTickerJob?.cancel()
        breakTickerJob = viewModelScope.launch {
            while (isActive) {
                val active = breakManager.active.value ?: break
                if (breakManager.remainingMillis() <= 0L) {
                    finishBreak()
                    break
                }
                applyBreak(active)
                delay(500)
            }
        }
    }

    private suspend fun finishBreak() {
        breakTickerJob?.cancel()
        runCatching { breakManager.clear() }
        runCatching { system.cancelBreakReminder() }
        _uiState.update {
            it.copy(
                phase = FocusPhase.COMPLETED,
                breakRemainingMillis = 0L,
                breakProgress = 0f,
                breakPaused = false,
            )
        }
        analytics.logEvent("focus_break_completed")
    }

    private fun applyBreak(session: ActiveBreakSession?) {
        if (session == null) return
        _uiState.update {
            it.copy(
                phase = FocusPhase.BREAK,
                breakDurationMinutes = (session.durationMillis / 60_000L).toInt(),
                breakRemainingMillis = breakManager.remainingMillis(),
                breakProgress = breakManager.progress(),
                breakPaused = session.status == FocusSessionStatus.PAUSED,
                breakIsLong = session.type == BreakType.LONG,
            )
        }
    }

    /**
     * Runs a fallible Focus operation, records its failure on the existing
     * analytics seam and optionally surfaces a user-visible [FocusError].
     * Cancellation is rethrown so structured concurrency is never swallowed.
     */
    private inline fun <T> execute(
        logTag: String,
        error: FocusError? = null,
        block: () -> T,
    ): Result<T> = try {
        Result.success(block())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (failure: Exception) {
        analytics.logEvent(
            "focus_operation_failed",
            mapOf(
                "operation" to logTag,
                "type" to (failure::class.simpleName ?: "Exception"),
            ),
        )
        if (error != null) _stateError(error)
        Result.failure(failure)
    }

    private fun _stateError(error: FocusError) {
        _uiState.update { it.copy(error = error) }
    }

    private suspend fun recordCompletionNotification(session: CompletedFocusSession) {
        runCatching {
            val minutes = (session.durationMillis / 60_000L).toInt()
            notificationHistory.add(
                AppNotification(
                    id = "focus-${session.id}",
                    category = NotificationCategory.REMINDER,
                    title = getString(Res.string.notifications_focus_title),
                    description = getString(Res.string.notifications_focus_body, minutes),
                    createdAtEpochMillis = session.completedAtEpochMillis,
                    createdEpochDay = session.completedEpochDay,
                    read = false,
                    action = NotificationAction.OpenActivityLanding,
                ),
            )
        }
    }

    private suspend fun refreshSystemStateInternal() {
        val notificationsGranted = system.notificationsPermissionGranted()
        val silenceGranted = system.canSilenceNotifications()
        val silencingActive = system.isNotificationSilencingActive()
        if (!notificationsGranted && keepRequested) {
            keepRequested = false
            runCatching { preferences.setKeepMeInFocus(false) }
            runCatching { system.stopFocusReminder() }
        }
        _uiState.update {
            val notificationToggle = when {
                silencingActive -> FocusToggleState.ON
                !silenceGranted -> FocusToggleState.PERMISSION_REQUIRED
                else -> FocusToggleState.OFF
            }
            val keepToggle = when {
                !notificationsGranted -> FocusToggleState.PERMISSION_REQUIRED
                keepRequested && it.hasActiveSession -> FocusToggleState.ON
                else -> FocusToggleState.OFF
            }
            it.copy(
                notificationsPermissionGranted = notificationsGranted,
                silenceAccessGranted = silenceGranted,
                notificationToggle = notificationToggle,
                keepMeInFocusToggle = keepToggle,
            )
        }
    }

    private suspend fun syncReminderService() {
        val active = sessionManager.active.value
        val preferences = runCatching { preferences.load() }.getOrNull()
        val soundEnabled = preferences != null &&
            preferences.focusSound != FocusSound.NONE &&
            preferences.focusSoundVolume > 0
        val shouldRun = active != null &&
            (keepRequested || _uiState.value.notificationToggle == FocusToggleState.ON || soundEnabled)
        runCatching {
            if (shouldRun) {
                system.startFocusReminder()
            } else {
                system.stopFocusReminder()
            }
        }
    }

    private suspend fun loadReflection(sessionId: String) {
        val reflection = runCatching { repository.focusReflection(sessionId) }.getOrNull()
            ?: return
        _uiState.update {
            it.copy(
                intention = reflection.intention.orEmpty(),
                energy = reflection.energy,
                reflectionMood = reflection.mood,
                reflectionTag = reflection.tag,
            )
        }
    }

    private fun acknowledgeAndExit() {
        val sessionId = _uiState.value.completedSession?.id
        viewModelScope.launch {
            if (sessionId != null) {
                runCatching { repository.acknowledgeCompletion(sessionId) }
            }
            _uiState.update {
                it.copy(intention = "", energy = null, reflectionMood = null, reflectionTag = null)
            }
            exitAfterCompletion()
        }
    }

    private fun exitAfterCompletion() {
        runCatching {
            system.stopFocusReminder()
            system.restoreNotificationSilencing()
        }
        analytics.logEvent("focus_completion_continued")
        emitExit()
    }

    private fun emitExit() {
        _exitEvents.tryEmit(Unit)
    }

    override fun onCleared() {
        tickerJob?.cancel()
        breakTickerJob?.cancel()
        runCatching { system.setScreenStayAwake(false) }
        super.onCleared()
    }

    private companion object {
        const val COMPLETION_GLOW_MILLIS = 650L
        const val MAX_INTENTION_LENGTH = 80
    }
}
