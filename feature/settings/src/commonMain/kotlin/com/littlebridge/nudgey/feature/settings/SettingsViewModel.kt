package com.littlebridge.nudgey.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.analytics.AnalyticsService
import com.littlebridge.nudgey.core.analytics.CrashReporter
import com.littlebridge.nudgey.core.analytics.TelemetryMode
import com.littlebridge.nudgey.core.auth.AuthMode
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.common.AppEnvironment
import com.littlebridge.nudgey.core.common.NetworkConfig
import com.littlebridge.nudgey.core.data.sync.SyncCoordinator
import com.littlebridge.nudgey.core.domain.backup.UserDataManager
import com.littlebridge.nudgey.core.domain.profile.ProfileAvatarStore
import com.littlebridge.nudgey.core.designsystem.theme.ThemeController
import com.littlebridge.nudgey.core.designsystem.theme.ThemeMode
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import com.littlebridge.nudgey.core.localization.AppLanguage
import com.littlebridge.nudgey.core.localization.LocaleController
import com.littlebridge.nudgey.core.localization.supportedLanguages
import com.littlebridge.nudgey.core.notification.NotificationService
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.notification_body
import com.littlebridge.nudgey.localization.notification_title
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.getString

/** A single flag row for the debug UI. */
data class FeatureFlagRow(
    val feature: Feature,
    val enabled: Boolean,
    val overridden: Boolean,
)

/** Screen state for the Settings feature. */
data class SettingsUiState(
    val notificationPermissionGranted: Boolean = false,
    val accountName: String? = null,
    val accountEmail: String? = null,
    val accountPhotoUrl: String? = null,
    val localAvatarPath: String? = null,
    val accountId: String? = null,
    val isGuest: Boolean = false,
    val authEnabled: Boolean = true,
    val debugTools: Boolean = false,
    val notificationsFeatureEnabled: Boolean = true,
    val telemetryFeatureEnabled: Boolean = true,
    val featureFlags: List<FeatureFlagRow> = emptyList(),
    val languages: List<AppLanguage> = emptyList(),
    val selectedLanguageTag: String? = null,
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val authModeName: String = "",
    val telemetryModeName: String = "",
    val apiBaseUrl: String = "",
)

class SettingsViewModel(
    private val notificationService: NotificationService,
    private val authRepository: AuthRepository,
    private val syncCoordinator: SyncCoordinator,
    private val userDataManager: UserDataManager,
    private val avatarStore: ProfileAvatarStore,
    private val analytics: AnalyticsService,
    private val crashReporter: CrashReporter,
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
            notificationPermissionGranted = notificationService.areNotificationsEnabled(),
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
            telemetryFeatureEnabled = featureFlags.isEnabled(Feature.TELEMETRY),
            featureFlags = featureFlags.rows(),
            languages = supportedLanguages,
            selectedLanguageTag = localeController.current.value.tag,
            themeMode = themeController.mode.value,
            authModeName = authMode.name,
            telemetryModeName = telemetryMode.name,
            apiBaseUrl = networkConfig.baseUrl,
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
            themeController.mode.collect { mode ->
                _uiState.update { it.copy(themeMode = mode) }
            }
        }
    }

    /** Sends a notification whose tap deep-links to Settings through the gated navigator. */
    fun sendTestNotification() {
        if (!featureFlags.isEnabled(Feature.NOTIFICATIONS)) return
        viewModelScope.launch {
            notificationService.notify(
                id = TEST_NOTIFICATION_ID,
                title = getString(Res.string.notification_title),
                body = getString(Res.string.notification_body),
                deepLink = "nudgey://settings",
            )
            _uiState.update {
                it.copy(notificationPermissionGranted = notificationService.areNotificationsEnabled())
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            if (_uiState.value.isGuest) {
                // A guest identity cannot be recovered after logout, so remove
                // the local progress and photo the confirmation dialog warns about.
                _uiState.value.accountId?.let { avatarStore.clear(it) }
                runCatching { userDataManager.deleteAll() }
            } else {
                // Best-effort final flush so unsynced local sessions are not lost.
                runCatching { withTimeoutOrNull(5_000) { syncCoordinator.syncNow() } }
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

    fun setThemeMode(mode: ThemeMode) {
        themeController.setMode(mode)
    }

    private companion object {
        const val TEST_NOTIFICATION_ID = 1001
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
