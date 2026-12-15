package com.littlebridge.nudgey.feature.notifications

import androidx.compose.runtime.Immutable

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.notification.AppNotification
import com.littlebridge.nudgey.core.domain.notification.NotificationAction
import com.littlebridge.nudgey.core.domain.notification.NotificationCategory
import com.littlebridge.nudgey.core.domain.notification.NotificationDigestSettings
import com.littlebridge.nudgey.core.domain.notification.NotificationHistoryRepository
import com.littlebridge.nudgey.core.domain.profile.CurrentDayProvider
import com.littlebridge.nudgey.core.notification.NotificationPermissionController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val REFRESH_FEEDBACK_MILLIS = 450L

@Immutable
data class NotificationsUiState(
    val permissionGranted: Boolean = false,
    val canRequestPermission: Boolean = false,
    val permissionDenied: Boolean = false,
    val permissionPromptDismissed: Boolean = false,
    val selectedCategory: NotificationCategory? = null,
    val notifications: List<AppNotification> = emptyList(),
    val loaded: Boolean = false,
    val failed: Boolean = false,
    val refreshing: Boolean = false,
    val nowEpochMillis: Long = 0L,
    val todayEpochDay: Long = 0L,
    /** True while the digest quiet-hours window covers now; the vine sleeps. */
    val quietHoursActive: Boolean = false,
) {
    val hasNotifications: Boolean get() = notifications.isNotEmpty()

    // Eager body val: computed when state changes in the ViewModel, so repeated
    // reads from composition (empty checks, grouping) never re-filter the feed.
    val visibleNotifications: List<AppNotification> = notifications.filter {
        selectedCategory == null || it.category == selectedCategory
    }

    val unreadCount: Int get() = notifications.count { !it.read }
}

class NotificationsViewModel(
    private val history: NotificationHistoryRepository,
    private val permissionController: NotificationPermissionController,
    private val clock: ActivityClock,
    private val digestSettings: NotificationDigestSettings,
    private val dayProvider: CurrentDayProvider,
) : ViewModel() {

    private val _state = MutableStateFlow(NotificationsUiState())
    val state: StateFlow<NotificationsUiState> = _state.asStateFlow()

    private val _actions = MutableSharedFlow<NotificationAction>(extraBufferCapacity = 1)
    val actions: SharedFlow<NotificationAction> = _actions.asSharedFlow()

    /**
     * Emits the removed notification(s) so the UI can restore them exactly.
     * A single delete emits one item; clear-all emits the whole snapshot.
     */
    private val _undoEvents = MutableSharedFlow<List<AppNotification>>(extraBufferCapacity = 1)
    val undoEvents: SharedFlow<List<AppNotification>> = _undoEvents.asSharedFlow()

    /** Emits the IDs that were unread before a mark-all-read, for one-tap undo. */
    private val _markAllReadEvents = MutableSharedFlow<List<String>>(extraBufferCapacity = 1)
    val markAllReadEvents: SharedFlow<List<String>> = _markAllReadEvents.asSharedFlow()

    private var observationJob: Job? = null

    init {
        observeHistory()
        refreshPermission()
    }

    fun refreshPermission() {
        val granted = permissionController.isGranted()
        if (granted && permissionController.isPromptDismissed()) {
            // A grant supersedes an old "Not now"; a future revocation should
            // be allowed to surface the prompt again.
            permissionController.setPromptDismissed(false)
        }
        val nowEpochMillis = clock.epochMillis()
        _state.update {
            it.copy(
                permissionGranted = granted,
                canRequestPermission = permissionController.canRequestPermission(),
                permissionDenied = !granted && permissionController.wasRequested(),
                permissionPromptDismissed = permissionController.isPromptDismissed(),
                nowEpochMillis = nowEpochMillis,
                todayEpochDay = clock.localEpochDay(),
                // Presentation read-through only: the digest worker stays the
                // sole enforcer of quiet hours; the feed just lets its vine
                // sleep while the window is active.
                quietHoursActive = digestSettings.load()
                    .isQuietHour(dayProvider.localHourOfDay(nowEpochMillis)),
            )
        }
    }

    fun enableNotifications() {
        if (!_state.value.permissionGranted) {
            permissionController.requestPermission()
        }
    }

    fun openNotificationSettings() {
        permissionController.openNotificationSettings()
    }

    fun dismissPermissionBanner() {
        permissionController.setPromptDismissed(true)
        _state.update { it.copy(permissionPromptDismissed = true) }
    }

    fun maybeLater() {
        permissionController.setPromptDismissed(true)
        _state.update { it.copy(permissionPromptDismissed = true) }
    }

    fun selectCategory(category: NotificationCategory?) {
        _state.update { it.copy(selectedCategory = category) }
    }

    fun openNotification(notification: AppNotification) {
        markRead(notification.id)
        emitAction(notification.action)
    }

    fun performAction(notification: AppNotification) {
        markRead(notification.id)
        emitAction(notification.action)
    }

    fun dismissAction(notification: AppNotification) {
        markRead(notification.id)
    }

    fun setRead(id: String, read: Boolean) {
        viewModelScope.launch {
            runCatching { history.setRead(id, read) }
                .onFailure { _state.update { it.copy(failed = true) } }
        }
    }

    fun markAllRead() {
        val unreadIds = _state.value.notifications.filter { !it.read }.map { it.id }
        if (unreadIds.isEmpty()) return
        viewModelScope.launch {
            runCatching { history.markAllRead() }
                .onSuccess { _markAllReadEvents.emit(unreadIds) }
                .onFailure { _state.update { it.copy(failed = true) } }
        }
    }

    /** Undo for [markAllRead]: restore only the rows that were unread before it. */
    fun restoreUnread(ids: List<String>) {
        if (ids.isEmpty()) return
        viewModelScope.launch {
            runCatching { ids.forEach { history.setRead(it, false) } }
                .onFailure { _state.update { it.copy(failed = true) } }
        }
    }

    fun delete(id: String) {
        val removed = _state.value.notifications.firstOrNull { it.id == id } ?: return
        viewModelScope.launch {
            runCatching { history.delete(id) }
                .onSuccess { _undoEvents.emit(listOf(removed)) }
                .onFailure { _state.update { it.copy(failed = true) } }
        }
    }

    /**
     * Clearing is immediately reversible: snapshot the current history, clear,
     * then emit the snapshot for an undo snackbar. No confirmation dialog is
     * needed because the action can be undone in one tap.
     */
    fun requestClearAll() {
        if (_state.value.notifications.isEmpty()) return
        viewModelScope.launch {
            runCatching { history.clear() }
                .onSuccess { removed ->
                    if (removed.isNotEmpty()) _undoEvents.emit(removed)
                }
                .onFailure { _state.update { it.copy(failed = true) } }
        }
    }

    fun restoreCleared(notifications: List<AppNotification>) {
        if (notifications.isEmpty()) return
        viewModelScope.launch {
            runCatching { notifications.forEach { history.add(it) } }
                .onFailure { _state.update { state -> state.copy(failed = true) } }
        }
    }

    fun retry() {
        _state.update { it.copy(failed = false, loaded = false, refreshing = false) }
        observeHistory()
        refreshPermission()
    }

    /**
     * Pull-to-refresh re-reads the permission state and re-subscribes to the
     * local history. A second pull while the indicator is visible is ignored,
     * so the feed never opens two observers at once.
     */
    fun refreshFromPull() {
        if (_state.value.refreshing) return
        viewModelScope.launch {
            _state.update { it.copy(refreshing = true) }
            refreshPermission()
            observeHistory()
            // Local history answers immediately; keep the indicator visible
            // long enough for the gesture to feel acknowledged.
            delay(REFRESH_FEEDBACK_MILLIS)
            _state.update { it.copy(refreshing = false) }
        }
    }

    private fun markRead(id: String) {
        viewModelScope.launch {
            runCatching { history.setRead(id, true) }
                .onFailure { _state.update { it.copy(failed = true) } }
        }
    }

    private fun emitAction(action: NotificationAction) {
        if (action == NotificationAction.None) return
        viewModelScope.launch { _actions.emit(action) }
    }

    private fun observeHistory() {
        observationJob?.cancel()
        observationJob = viewModelScope.launch {
            history.observeAll()
                .catch {
                    _state.update { it.copy(loaded = true, failed = true) }
                }
                .collect { notifications ->
                    _state.update {
                        it.copy(
                            notifications = notifications,
                            loaded = true,
                            failed = false,
                        )
                    }
                }
        }
    }
}