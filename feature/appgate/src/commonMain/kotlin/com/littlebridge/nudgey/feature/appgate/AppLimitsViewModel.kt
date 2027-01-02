package com.littlebridge.nudgey.feature.appgate

import androidx.compose.runtime.Immutable

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.appgate.AppGateRepository
import com.littlebridge.nudgey.core.domain.appgate.AppLimitMode
import com.littlebridge.nudgey.core.domain.appgate.AppLimitRule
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
    val notificationsGranted: Boolean = false,
    val hardModeEnabled: Boolean = true,
    val nowEpochMillis: Long = 0L,
    val loaded: Boolean = false,
    val failed: Boolean = false,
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
    private val eligibility: AppGateEligibility,
    private val actions: AppGateActions,
) : ViewModel() {

    private val _state = MutableStateFlow(AppLimitsUiState())
    val state: StateFlow<AppLimitsUiState> = _state.asStateFlow()

    init {
        refresh()
        viewModelScope.launch {
            repository.observeRules().collect { rules ->
                _state.update { it.copy(rules = rules, failed = false) }
                refreshUsage()
                syncMonitor(rules)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            val rulesResult = runCatching { repository.rules() }
            val appsResult = withContext(Dispatchers.IO) {
                runCatching { installedAppsProvider.launchableApps() }
            }
            // AppOps checks (and the usage probe fallback) touch system
            // services, so keep them off the main thread.
            val (usageGranted, overlayGranted, notificationsGranted) = withContext(Dispatchers.IO) {
                Triple(
                    permissions.usageAccessGranted(),
                    permissions.overlayGranted(),
                    permissions.notificationsGranted(),
                )
            }
            val rules = rulesResult.getOrDefault(emptyList())
            val apps = appsResult.getOrDefault(emptyList())
            _state.update {
                it.copy(
                    rules = rules,
                    installedApps = apps,
                    failed = rulesResult.isFailure || appsResult.isFailure,
                    usageAccessGranted = usageGranted,
                    overlayGranted = overlayGranted,
                    notificationsGranted = notificationsGranted,
                    hardModeEnabled = eligibility.isHardModeEnabled(),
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

    fun requestNotifications() = permissions.requestNotifications()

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
            actions.snooze(packageName, AppLimitRule.DEFAULT_SNOOZE_MINUTES)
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
        val shouldRun = eligibility.canMonitor(rules)
        runCatching {
            if (shouldRun) monitorControl.start() else monitorControl.stop()
        }
    }
}