package com.littlebridge.nudgey.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.analytics.AnalyticsService
import com.littlebridge.nudgey.core.common.ApiState
import com.littlebridge.nudgey.core.domain.model.Post
import com.littlebridge.nudgey.core.domain.usecase.ObservePostsUseCase
import com.littlebridge.nudgey.core.notification.NotificationService
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.home_demo_notification_body
import com.littlebridge.nudgey.localization.notification_title
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class HomeViewModel(
    private val observePosts: ObservePostsUseCase,
    private val notificationService: NotificationService,
    private val analytics: AnalyticsService,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ApiState<List<Post>>>(ApiState.Idle)
    val uiState: StateFlow<ApiState<List<Post>>> = _uiState.asStateFlow()

    init {
        observe()
        refresh()
    }

    private fun observe() {
        viewModelScope.launch {
            observePosts().collect { state ->
                _uiState.update { current ->
                    val emptySuccess = state is ApiState.Success && state.data.isEmpty()
                    if (emptySuccess && current is ApiState.Error) current else state
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = ApiState.Loading
            when (val result = observePosts.refresh()) {
                is ApiState.Error -> _uiState.update { current ->
                    // Keep showing cached data if we have it; otherwise surface the error.
                    if (current is ApiState.Success && current.data.isNotEmpty()) current else result
                }
                else -> Unit
            }
        }
    }

    /** Demonstrates the notification service + gated deep link on tap. */
    fun sendSampleNotification() {
        viewModelScope.launch {
            notificationService.notify(
                id = DEMO_NOTIFICATION_ID,
                title = getString(Res.string.notification_title),
                body = getString(Res.string.home_demo_notification_body),
                deepLink = "nudgey://settings",
            )
        }
    }

    /** Demonstrates the analytics abstraction (gated by `Feature.TELEMETRY`). */
    fun logDemoEvent() {
        analytics.logEvent("home_demo_event", mapOf("source" to "home_showcase"))
    }

    private companion object {
        const val DEMO_NOTIFICATION_ID = 2001
    }
}
