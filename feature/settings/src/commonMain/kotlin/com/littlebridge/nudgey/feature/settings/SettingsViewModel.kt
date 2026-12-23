package com.littlebridge.nudgey.feature.settings

import androidx.compose.runtime.Immutable

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.analytics.AnalyticsService
import com.littlebridge.nudgey.core.analytics.CrashReporter
import com.littlebridge.nudgey.core.analytics.TelemetryConsent
import com.littlebridge.nudgey.core.analytics.TelemetryMode
import com.littlebridge.nudgey.core.auth.AuthMode
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.common.AppEnvironment
import com.littlebridge.nudgey.core.common.MotionPreferences
import com.littlebridge.nudgey.core.common.NetworkConfig
import com.littlebridge.nudgey.core.domain.backup.LiveSessionRegistry
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.domain.sync.SyncNowAction
import com.littlebridge.nudgey.core.domain.profile.ProfileAvatarStore
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestFrequency
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestPreferences
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestScheduler
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestSettings
import com.littlebridge.nudgey.core.designsystem.IntensityMode
import com.littlebridge.nudgey.core.designsystem.theme.ThemeChoice
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.localization.AppLanguage
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.core.localization.supportedLanguages
import com.littlebridge.nudgey.core.notification.NotificationPermissionController
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** A single flag row for the debug UI. */
data class FeatureFlagRow(
    val feature: Feature,
    val enabled: Boolean,
    val overridden: Boolean,
)

/** Screen state for the Settings feature. */
@Immutable
data class SettingsUiState(
    val notificationPermissionGranted: Boolean = false,
    val notificationPermissionRequestable: Boolean = false,
    val accountName: String? = null,
    val accountEmail: String? = null,
    val accountPhotoUrl: String? = null,
    val localAvatarPath: String? = null,
    val accountId: String? = null,
    val isGuest: Boolean = false,
    val authEnabled: Boolean = true,
    val debugTools: Boolean = false,
    val notificationsFeatureEnabled: Boolean = true,
    val themesFeatureEnabled: Boolean = true,
    val telemetryFeatureEnabled: Boolean = true,
    val featureFlags: List<FeatureFlagRow> = emptyList(),
    val languages: List<AppLanguage> = emptyList(),
    val selectedLanguageTag: String? = null,
    val themeChoice: ThemeChoice = ThemeChoice.FOREST,
    val authModeName: String = "",
    val telemetryModeName: String = "",
    val telemetryConsentGranted: Boolean = false,
    val reduceMotion: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val intensityMode: IntensityMode = IntensityMode.INTENSE,
    val apiBaseUrl: String = "",
    val notificationDigest: NotificationDigestPreferences = NotificationDigestPreferences(),
)

internal fun updateDigestPreferences(
    settings: NotificationDigestSettings,
    transform: (NotificationDigestPreferences) -> NotificationDigestPreferences,
): NotificationDigestPreferences {
    val updated = transform(settings.load())
    settings.save(updated)
    return updated
}

class SettingsViewModel(
    private val notificationPermissionController: NotificationPermissionController,
    private val notificationDigestSettings: NotificationDigestSettings,
    private val notificationDigestScheduler: NotificationDigestScheduler,
    private val authRepository: AuthRepository,
    private val syncNowAction: SyncNowAction,
    private val userDataManager: UserDataManager,
    private val avatarStore: ProfileAvatarStore,
    private val analytics: AnalyticsService,
    private val crashReporter: CrashReporter,
    private val telemetryConsent: TelemetryConsent,
    private val motionPreferences: MotionPreferences,
    private val featureFlags: FeatureFlags,
    private val localeController: LocaleController,
    private val themeController: ThemeController,
    environment: AppEnvironment,
    authMode: AuthMode,
    telemetryMode: TelemetryMode,
    networkConfig: NetworkConfig,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            notificationPermissionGranted = notificationPermissionController.isGranted(),
            notificationPermissionRequestable = notificationPermissionController.canRequestPermission(),
            accountName = (authRepository.authState.value as? AuthState.Authenticated)
                ?.session?.user?.displayName,
            accountEmail = (authRepository.authState.value as? AuthState.Authenticated)?.session?.user?.email,
            accountPhotoUrl = (authRepository.authState.value as? AuthState.Authenticated)
                ?.session?.user?.photoUrl,
            accountId = (authRepository.authState.value as? AuthState.Authenticated)?.session?.user?.id,
            isGuest = (authRepository.authState.value as? AuthState.Authenticated)
                ?.session?.user?.isGuest == true,
            authEnabled = authMode != AuthMode.OPEN,
            debugTools = environment.debug,
            notificationsFeatureEnabled = featureFlags.isEnabled(Feature.NOTIFICATIONS),
            themesFeatureEnabled = featureFlags.isEnabled(Feature.THEMES),
            telemetryFeatureEnabled = featureFlags.isEnabled(Feature.TELEMETRY),
            featureFlags = featureFlags.rows(),
            languages = supportedLanguages,
            selectedLanguageTag = localeController.current.value.tag,
            themeChoice = themeController.choice.value,
            authModeName = authMode.name,
            telemetryModeName = telemetryMode.name,
            telemetryConsentGranted = telemetryConsent.isGranted(),
            reduceMotion = motionPreferences.reduceMotion.value,
            hapticsEnabled = motionPreferences.hapticsEnabled.value,
            intensityMode = motionPreferences.intensityMode.value,
            apiBaseUrl = networkConfig.baseUrl,
            notificationDigest = notificationDigestSettings.load(),
        ),
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private var avatarJob: Job? = null
    private var avatarUserId: String? = null

    init {
        viewModelScope.launch {
            authRepository.authState.collect { state ->
                val user = (state as? AuthState.Authenticated)?.session?.user
                _uiState.update {
                    it.copy(
                        accountName = user?.displayName,
                        accountEmail = user?.email,
                        accountPhotoUrl = user?.photoUrl,
                        accountId = user?.id,
                        isGuest = user?.isGuest == true,
                    )
                }
                val userId = user?.id
                if (userId.isNullOrBlank()) {
                    avatarJob?.cancel()
                    avatarUserId = null
                    _uiState.update { it.copy(localAvatarPath = null) }
                } else if (userId != avatarUserId) {
                    avatarJob?.cancel()
                    avatarUserId = userId
                    avatarJob = viewModelScope.launch {
                        avatarStore.observe(userId).collect { path ->
                            _uiState.update { it.copy(localAvatarPath = path) }
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            featureFlags.snapshot.collect { snapshot ->
                _uiState.update {
                    it.copy(
                        notificationsFeatureEnabled = snapshot.isEnabled(Feature.NOTIFICATIONS),
                        themesFeatureEnabled = snapshot.isEnabled(Feature.THEMES),
                        telemetryFeatureEnabled = snapshot.isEnabled(Feature.TELEMETRY),
                        featureFlags = Feature.entries.map { feature ->
                            FeatureFlagRow(
                                feature = feature,
                                enabled = snapshot.isEnabled(feature),
                                overridden = snapshot.isOverridden(feature),
                            )
                        },
                    )
                }
            }
        }
        viewModelScope.launch {
            localeController.current.collect { language ->
                _uiState.update { it.copy(selectedLanguageTag = language.tag) }
            }
        }
        viewModelScope.launch {
            themeController.choice.collect { choice ->
                _uiState.update { it.copy(themeChoice = choice) }
            }
        }
        viewModelScope.launch {
            motionPreferences.reduceMotion.collect { enabled ->
                _uiState.update { it.copy(reduceMotion = enabled) }
            }
        }
        viewModelScope.launch {
            motionPreferences.hapticsEnabled.collect { enabled ->
                _uiState.update { it.copy(hapticsEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            motionPreferences.intensityMode.collect { mode ->
                _uiState.update { it.copy(intensityMode = mode) }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            if (_uiState.value.isGuest) {
                // A guest identity cannot be recovered after logout, so remove
                // the local progress and photo the confirmation dialog warns about.
                _uiState.value.accountId?.let { avatarStore.clear(it) }
                runCatching {
                    // Guest identity cannot be recovered: stop any live session
                    // before the wipe so it cannot re-insert a completion.
                    LiveSessionRegistry.stopAll()
                    userDataManager.deleteAll()
                }
            } else {
                // Best-effort final flush so unsynced local sessions are not lost.
                runCatching { withTimeoutOrNull(5_000) { syncNowAction.syncNow() } }
            }
            authRepository.signOut()
        }
    }

    fun logTestEvent() {
        analytics.logEvent("test_event", mapOf("screen" to "settings", "source" to "manual"))
    }

    fun recordNonFatalError() {
        crashReporter.recordException(
            IllegalStateException("Test non-fatal error from Settings"),
            mapOf("screen" to "settings"),
        )
    }

    fun setFeatureFlag(feature: Feature, enabled: Boolean) {
        featureFlags.setOverride(feature, enabled)
    }

    fun clearFeatureOverrides() {
        featureFlags.clearOverrides()
    }

    fun setLanguage(language: AppLanguage) {
        localeController.setLanguage(language)
    }

    fun setThemeChoice(choice: ThemeChoice) {
        themeController.setChoice(choice)
    }

    fun setDigestEnabled(enabled: Boolean) = updateDigest {
        it.copy(enabled = enabled)
    }

    fun setDigestFrequency(frequency: NotificationDigestFrequency) = updateDigest {
        it.copy(frequency = frequency)
    }

    fun setDigestReminders(enabled: Boolean) = updateDigest {
        it.copy(includeReminders = enabled)
    }

    fun setDigestUpdates(enabled: Boolean) = updateDigest {
        it.copy(includeUpdates = enabled)
    }

    fun setDigestTips(enabled: Boolean) = updateDigest {
        it.copy(includeTips = enabled)
    }

    private fun updateDigest(transform: (NotificationDigestPreferences) -> NotificationDigestPreferences) {
        // Read-modify-write from the store: the dedicated preferences screen
        // can change fields (quiet hours) this dialog does not own, and a
        // stale snapshot would silently overwrite them.
        val updated = updateDigestPreferences(notificationDigestSettings, transform)
        _uiState.update { it.copy(notificationDigest = updated) }
        notificationDigestScheduler.schedule(updated)
    }

    /** Re-reads fields changed on the dedicated notification preferences screen. */
    fun refreshNotificationDigest() {
        val latest = notificationDigestSettings.load()
        _uiState.update { it.copy(notificationDigest = latest) }
    }

    fun refreshNotificationPermission() {
        _uiState.update {
            it.copy(
                notificationPermissionGranted = notificationPermissionController.isGranted(),
                notificationPermissionRequestable = notificationPermissionController.canRequestPermission(),
            )
        }
    }

    fun requestNotificationPermission() {
        notificationPermissionController.requestPermission()
        // Do not refresh here: while the system dialog is open the rationale
        // check reports "not requestable" and would flip the UI to the blocked
        // state. ON_RESUME reconciles the real result when the dialog closes.
    }

    fun openNotificationSettings() {
        notificationPermissionController.openNotificationSettings()
    }

    fun setReduceMotion(enabled: Boolean) {
        motionPreferences.setReduceMotion(enabled)
    }

    fun setHapticsEnabled(enabled: Boolean) {
        motionPreferences.setHapticsEnabled(enabled)
    }

    fun setIntensityMode(mode: IntensityMode) {
        motionPreferences.setIntensityMode(mode)
    }

    fun setTelemetryConsent(granted: Boolean) {
        telemetryConsent.setGranted(granted)
        analytics.setCollectionEnabled(granted)
        crashReporter.setCollectionEnabled(granted)
        _uiState.update { it.copy(telemetryConsentGranted = granted) }
    }
}

private fun FeatureFlags.rows(): List<FeatureFlagRow> =
    Feature.entries.map { feature ->
        FeatureFlagRow(
            feature = feature,
            enabled = isEnabled(feature),
            overridden = isOverridden(feature),
        )
    }