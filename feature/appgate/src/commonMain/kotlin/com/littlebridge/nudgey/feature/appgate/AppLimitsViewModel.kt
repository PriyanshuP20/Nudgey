package com.littlebridge.nudgey.feature.appgate

import androidx.compose.runtime.Immutable

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitMode
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.featureflags.FeatureFlags
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class AppLimitsUiState(
    val rules: List<AppLimitRule> = emptyList(),
    val usageMinutes: Map<String, Int> = emptyMap(),
    val installedApps: List<InstalledApp> = emptyList(),
    val usageAccessGranted: Boolean = false,
    val overlayGranted: Boolean = false,
    val hardModeEnabled: Boolean = true,
    val nowEpochMillis: Long = 0L,
    val loaded: Boolean = false,
) {
    fun usageFor(rule: AppLimitRule): Int = usageMinutes[rule.packageName] ?: 0
    val enabledCount: Int get() = rules.count { it.enabled }
    val remainingMinutes: Int
        get() = rules.filter { it.enabled }
            .sumOf { (it.dailyLimitMinutes - usageFor(it)).coerceAtLeast(0) }
}

class AppLimitsViewModel(
    private val repository: AppGateRepository,
    private val usageReader: AppGateUsageReader,
    private val installedAppsProvider: InstalledAppsProvider,
    private val permissions: AppGatePermissions,
    private val monitorControl: AppGateMonitorControl,
    private val clock: ActivityClock,
    private val featureFlags: FeatureFlags,
) : ViewModel() {

    private val _state = MutableStateFlow(AppLimitsUiState())
    val state: StateFlow<AppLimitsUiState> = _state.asStateFlow()

    init {
        refresh()
        viewModelScope.launch {
            repository.observeRules().collect { rules ->
                _state.update { it.copy(rules = rules) }
                refreshUsage()
                syncMonitor(rules)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            val rules = runCatching { repository.rules() }.getOrDefault(emptyList())
            val apps = withContext(Dispatchers.IO) {
                runCatching { installedAppsProvider.launchableApps() }.getOrDefault(emptyList())
            }
            _state.update {
                it.copy(
                    rules = rules,
                    installedApps = apps,
                    usageAccessGranted = permissions.usageAccessGranted(),
                    overlayGranted = permissions.overlayGranted(),
                    hardModeEnabled = featureFlags.isEnabled(Feature.APP_GATE_HARD),
                    nowEpochMillis = clock.epochMillis(),
                    loaded = true,
                )
            }
            refreshUsage()
            syncMonitor(rules)
        }
    }

    fun openUsageAccessSettings() = permissions.openUsageAccessSettings()

    fun openOverlaySettings() = permissions.openOverlaySettings()

    fun save(rule: AppLimitRule) {
        viewModelScope.launch {
            repository.upsert(rule)
            refresh()
        }
    }

    fun delete(packageName: String) {
        viewModelScope.launch {
            repository.delete(packageName)
            refresh()
        }
    }

    fun setEnabled(packageName: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.setEnabled(packageName, enabled)
        }
    }

    fun snooze(packageName: String) {
        viewModelScope.launch {
            repository.setSnooze(
                packageName,
                clock.epochMillis() + AppLimitRule.DEFAULT_SNOOZE_MINUTES * 60_000L,
            )
        }
    }

    private fun refreshUsage() {
        viewModelScope.launch {
            val packages = _state.value.rules.mapTo(mutableSetOf()) { it.packageName }
            val usage = withContext(Dispatchers.Default) {
                runCatching { usageReader.usageTodayMinutes(packages) }.getOrDefault(emptyMap())
            }
            _state.update { it.copy(usageMinutes = usage) }
        }
    }

    private fun syncMonitor(rules: List<AppLimitRule>) {
        val shouldRun = featureFlags.isEnabled(Feature.APP_GATE) &&
            rules.any { it.enabled } &&
            permissions.usageAccessGranted() &&
            permissions.overlayGranted()
        runCatching {
            if (shouldRun) monitorControl.start() else monitorControl.stop()
        }
    }
}