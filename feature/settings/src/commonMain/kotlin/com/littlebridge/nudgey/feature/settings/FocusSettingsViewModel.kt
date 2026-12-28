package com.littlebridge.nudgey.feature.settings

import androidx.compose.runtime.Immutable

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreset
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusSchedule
import com.littlebridge.nudgey.core.domain.focus.FocusSound
import com.littlebridge.nudgey.core.domain.focus.FocusSystemController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Immutable
data class FocusSettingsUiState(
    val defaultDurationMinutes: Int = FocusPreferences.DEFAULT_DURATION_MINUTES,
    val shortBreakMinutes: Int = FocusPreferences.DEFAULT_SHORT_BREAK_MINUTES,
    val longBreakIntervalSessions: Int = FocusPreferences.DEFAULT_LONG_BREAK_INTERVAL,
    val autoStartBreak: Boolean = true,
    val focusSound: FocusSound = FocusSound.FOREST,
    val focusSoundVolume: Int = FocusPreferences.DEFAULT_FOCUS_SOUND_VOLUME,
    val showMotivationalQuotes: Boolean = true,
    val ambientAnimation: Boolean = true,
    val screenStayAwake: Boolean = true,
    val autoStartScheduledSession: Boolean = false,
    val schedule: FocusSchedule = FocusSchedule.OFF,
    val endSessionOnAppExit: Boolean = false,
    val dailyGoalSessions: Int = FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS,
    val keepMeInFocus: Boolean = false,
    val blockNotifications: Boolean = false,
    val silenceAccessGranted: Boolean = false,
    val notificationsPermissionGranted: Boolean = false,
    val preset: FocusPreset = FocusPreset.CLASSIC,
    val loaded: Boolean = false,
)

class FocusSettingsViewModel(
    private val preferences: FocusPreferencesRepository,
    private val system: FocusSystemController,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FocusSettingsUiState())
    val uiState: StateFlow<FocusSettingsUiState> = _uiState.asStateFlow()

    private val saveMutex = Mutex()

    init {
        viewModelScope.launch {
            val prefs = preferences.load()
            _uiState.value = prefs.toUiState(loaded = true).copy(
                silenceAccessGranted = system.canSilenceNotifications(),
                notificationsPermissionGranted = system.notificationsPermissionGranted(),
            )
        }
    }

    fun refreshPermissionState() {
        _uiState.update {
            it.copy(
                silenceAccessGranted = system.canSilenceNotifications(),
                notificationsPermissionGranted = system.notificationsPermissionGranted(),
            )
        }
    }

    fun setBlockNotifications(enabled: Boolean) {
        if (enabled && !system.canSilenceNotifications()) {
            refreshPermissionState()
            return
        }
        if (!enabled && system.isNotificationSilencingActive()) {
            runCatching { system.restoreNotificationSilencing() }
        }
        update { it.copy(blockNotifications = enabled) }
    }

    fun setKeepMeInFocus(enabled: Boolean) {
        if (enabled && !system.notificationsPermissionGranted()) {
            refreshPermissionState()
            return
        }
        update { it.copy(keepMeInFocus = enabled) }
        if (!enabled) {
            runCatching { system.stopFocusReminder() }
        }
    }

    fun openNotificationSilenceSettings() {
        system.openNotificationSilenceSettings()
    }

    fun openNotificationSettings() {
        system.openNotificationSettings()
    }

    fun setPreset(preset: FocusPreset) = update {
        it.copy(
            preset = preset,
            defaultDurationMinutes = preset.durationMinutes ?: it.defaultDurationMinutes,
            shortBreakMinutes = preset.breakMinutes ?: it.shortBreakMinutes,
        )
    }

    fun setDefaultDuration(minutes: Int) = update {
        it.copy(
            preset = FocusPreset.CUSTOM,
            defaultDurationMinutes = minutes.coerceIn(
                FocusPreferences.MIN_DURATION_MINUTES,
                FocusPreferences.MAX_DURATION_MINUTES,
            ),
        )
    }

    fun setShortBreak(minutes: Int) = update {
        it.copy(
            preset = FocusPreset.CUSTOM,
            shortBreakMinutes = minutes.coerceIn(
                FocusPreferences.MIN_SHORT_BREAK_MINUTES,
                FocusPreferences.MAX_SHORT_BREAK_MINUTES,
            ),
        )
    }

    fun setLongBreakInterval(sessions: Int) = update {
        it.copy(
            longBreakIntervalSessions = sessions.coerceIn(
                FocusPreferences.MIN_LONG_BREAK_INTERVAL,
                FocusPreferences.MAX_LONG_BREAK_INTERVAL,
            ),
        )
    }

    fun setAutoStartBreak(enabled: Boolean) = update { it.copy(autoStartBreak = enabled) }

    fun setFocusSound(sound: FocusSound) = update { it.copy(focusSound = sound) }

    fun setFocusSoundVolume(volume: Int) = update {
        it.copy(
            focusSoundVolume = volume.coerceIn(
                FocusPreferences.MIN_FOCUS_SOUND_VOLUME,
                FocusPreferences.MAX_FOCUS_SOUND_VOLUME,
            ),
        )
    }

    fun setAmbientAnimation(enabled: Boolean) = update { it.copy(ambientAnimation = enabled) }

    fun setScreenStayAwake(enabled: Boolean) = update { it.copy(screenStayAwake = enabled) }

    fun setAutoStartScheduledSession(enabled: Boolean) = update {
        it.copy(autoStartScheduledSession = enabled)
    }

    fun setSchedule(schedule: FocusSchedule) = update { it.copy(schedule = schedule) }

    fun setEndSessionOnAppExit(enabled: Boolean) = update {
        it.copy(endSessionOnAppExit = enabled)
    }

    private fun update(transform: (FocusSettingsUiState) -> FocusSettingsUiState) {
        if (!_uiState.value.loaded) return
        _uiState.update(transform)
        val snapshot = _uiState.value.toPreferences()
        viewModelScope.launch {
            saveMutex.withLock {
                preferences.save(snapshot)
            }
        }
    }
}

private fun FocusPreferences.toUiState(loaded: Boolean) = FocusSettingsUiState(
    defaultDurationMinutes = defaultDurationMinutes,
    shortBreakMinutes = shortBreakMinutes,
    longBreakIntervalSessions = longBreakIntervalSessions,
    autoStartBreak = autoStartBreak,
    focusSound = focusSound,
    focusSoundVolume = focusSoundVolume,
    showMotivationalQuotes = showMotivationalQuotes,
    ambientAnimation = ambientAnimation,
    screenStayAwake = screenStayAwake,
    autoStartScheduledSession = autoStartScheduledSession,
    schedule = schedule,
    endSessionOnAppExit = endSessionOnAppExit,
    dailyGoalSessions = dailyGoalSessions,
    keepMeInFocus = keepMeInFocus,
    blockNotifications = blockNotifications,
    preset = preset,
    loaded = loaded,
)

private fun FocusSettingsUiState.toPreferences() = FocusPreferences(
    defaultDurationMinutes = defaultDurationMinutes,
    keepMeInFocus = keepMeInFocus,
    blockNotifications = blockNotifications,
    shortBreakMinutes = shortBreakMinutes,
    longBreakIntervalSessions = longBreakIntervalSessions,
    autoStartBreak = autoStartBreak,
    focusSound = focusSound,
    focusSoundVolume = focusSoundVolume,
    showMotivationalQuotes = showMotivationalQuotes,
    ambientAnimation = ambientAnimation,
    screenStayAwake = screenStayAwake,
    autoStartScheduledSession = autoStartScheduledSession,
    schedule = schedule,
    endSessionOnAppExit = endSessionOnAppExit,
    dailyGoalSessions = dailyGoalSessions,
    preset = preset,
)