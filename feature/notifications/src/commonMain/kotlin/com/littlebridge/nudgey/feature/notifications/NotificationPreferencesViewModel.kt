package com.littlebridge.nudgey.feature.notifications

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestFrequency
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestPreferences
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestScheduler
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestSettings
import com.littlebridge.nudgey.core.notification.NotificationChannelStatus
import com.littlebridge.nudgey.core.notification.NotificationChannelStatusProvider
import com.littlebridge.nudgey.core.notification.NotificationPermissionController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@Immutable
data class NotificationPreferencesUiState(
    val permissionGranted: Boolean = false,
    val canRequestPermission: Boolean = false,
    val channels: List<NotificationChannelStatus> = emptyList(),
    val channelsFailed: Boolean = false,
    val digest: NotificationDigestPreferences = NotificationDigestPreferences(),
    val loaded: Boolean = false,
) {
    val quietHoursEnabled: Boolean
        get() = digest.quietStartHour != digest.quietEndHour

    val includedCategoryCount: Int
        get() = listOf(
            digest.includeReminders,
            digest.includeUpdates,
            digest.includeTips,
        ).count { it }
}

/**
 * Owns only settings the existing delivery path can actually enforce:
 * the WorkManager digest (frequency, categories, quiet hours) plus the real
 * Android permission/channel status. Focus timers and in-app history are not
 * presented as pausable here because this screen does not control them.
 */
class NotificationPreferencesViewModel(
    private val permissionController: NotificationPermissionController,
    private val digestSettings: NotificationDigestSettings,
    private val digestScheduler: NotificationDigestScheduler,
    private val channelStatusProvider: NotificationChannelStatusProvider,
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationPreferencesUiState())
    val state: StateFlow<NotificationPreferencesUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val channelResult = runCatching { channelStatusProvider.channels() }
        _state.update {
            it.copy(
                permissionGranted = permissionController.isGranted(),
                canRequestPermission = permissionController.canRequestPermission(),
                channels = channelResult.getOrDefault(emptyList()),
                channelsFailed = channelResult.isFailure,
                digest = digestSettings.load(),
                loaded = true,
            )
        }
    }

    fun requestPermission() {
        if (permissionController.canRequestPermission()) {
            permissionController.requestPermission()
        } else {
            permissionController.openNotificationSettings()
        }
    }

    fun openSystemSettings() {
        permissionController.openNotificationSettings()
    }

    fun openChannelSettings(channelId: String) {
        runCatching { channelStatusProvider.openChannelSettings(channelId) }
    }

    fun setDigestEnabled(enabled: Boolean) = updateDigest { it.copy(enabled = enabled) }

    fun setDigestFrequency(frequency: NotificationDigestFrequency) =
        updateDigest { it.copy(frequency = frequency) }

    fun setIncludeReminders(enabled: Boolean) =
        updateDigest { it.copy(includeReminders = enabled) }

    fun setIncludeUpdates(enabled: Boolean) =
        updateDigest { it.copy(includeUpdates = enabled) }

    fun setIncludeTips(enabled: Boolean) =
        updateDigest { it.copy(includeTips = enabled) }

    /**
     * Quiet hours use the existing fixed overnight window (22:00–07:00), which
     * the digest worker already enforces. Disabling sets an empty window.
     */
    fun setQuietHoursEnabled(enabled: Boolean) = updateDigest {
        if (enabled) {
            it.copy(quietStartHour = 22, quietEndHour = 7)
        } else {
            it.copy(quietStartHour = 0, quietEndHour = 0)
        }
    }

    private fun updateDigest(transform: (NotificationDigestPreferences) -> NotificationDigestPreferences) {
        val updated = transform(_state.value.digest)
        _state.update { it.copy(digest = updated) }
        digestSettings.save(updated)
        digestScheduler.schedule(updated)
    }
}
