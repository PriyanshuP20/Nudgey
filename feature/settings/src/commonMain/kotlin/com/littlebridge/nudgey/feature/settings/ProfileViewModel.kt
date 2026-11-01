package com.littlebridge.nudgey.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.littlebridge.nudgey.core.auth.AuthMode
import com.littlebridge.nudgey.core.auth.model.AuthState
import com.littlebridge.nudgey.core.auth.repository.AuthRepository
import com.littlebridge.nudgey.core.common.ApiState
import com.littlebridge.nudgey.core.data.sync.SyncCoordinator
import com.littlebridge.nudgey.core.data.sync.SyncStore
import com.littlebridge.nudgey.core.domain.activity.ActivityClock
import com.littlebridge.nudgey.core.domain.focus.CompletedFocusSession
import com.littlebridge.nudgey.core.domain.focus.FocusPreferences
import com.littlebridge.nudgey.core.domain.focus.FocusPreferencesRepository
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.core.domain.profile.CurrentDayProvider
import com.littlebridge.nudgey.core.domain.profile.ProfileAvatarStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

private const val DAYS_IN_WEEK = 7
private const val SESSIONS_PER_TREE_LEVEL = 20
private const val RECENT_SESSION_LIMIT = 8
private const val MAX_DISPLAY_NAME_LENGTH = 80

enum class FocusTreeStage {
    SEEDLING,
    GROWING,
    FLOURISHING,
    BLOOMING,
    ROOTED,
}

data class ProfileHistoryItem(
    val id: String,
    val minutes: Int,
    val daysAgo: Long,
)

data class ProfileUiState(
    val accountName: String? = null,
    val accountEmail: String? = null,
    val accountPhotoUrl: String? = null,
    val localAvatarPath: String? = null,
    val accountId: String? = null,
    val isGuest: Boolean = false,
    val totalSessions: Int = 0,
    val totalMinutes: Int = 0,
    val sessionsToday: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val weeklyMinutes: List<Int> = List(DAYS_IN_WEEK) { 0 },
    val recentSessions: List<ProfileHistoryItem> = emptyList(),
    val dailyGoalSessions: Int = FocusPreferences.DEFAULT_DAILY_GOAL_SESSIONS,
    val treeLevel: Int = 1,
    val treeStage: FocusTreeStage = FocusTreeStage.SEEDLING,
    val treeProgressSessions: Int = 0,
    val treeTargetSessions: Int = SESSIONS_PER_TREE_LEVEL,
    val loaded: Boolean = false,
    val isSavingName: Boolean = false,
    val profileUpdateFailed: Boolean = false,
) {
    val dailyGoalProgress: Float
        get() = if (dailyGoalSessions <= 0) {
            0f
        } else {
            (sessionsToday.toFloat() / dailyGoalSessions).coerceIn(0f, 1f)
        }
}

class ProfileViewModel(
    private val focusRepository: FocusRepository,
    private val preferences: FocusPreferencesRepository,
    private val authRepository: AuthRepository,
    private val avatarStore: ProfileAvatarStore,
    private val syncStore: SyncStore,
    private val syncCoordinator: SyncCoordinator,
    private val clock: ActivityClock,
    private val currentDayProvider: CurrentDayProvider,
    authMode: AuthMode,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val openAccess = authMode == AuthMode.OPEN
    private val saveMutex = Mutex()
    private var avatarJob: Job? = null
    private var avatarUserId: String? = null

    init {
        viewModelScope.launch {
            authRepository.authState.collect { state ->
                val user = (state as? AuthState.Authenticated)?.session?.user
                _uiState.update {
                    it.copy(
                        accountName = if (openAccess) null else user?.displayName,
                        accountEmail = if (openAccess) null else user?.email,
                        accountPhotoUrl = if (openAccess) null else user?.photoUrl,
                        accountId = if (openAccess) null else user?.id,
                        isGuest = if (openAccess) true else user?.isGuest == true,
                    )
                }
                val userId = if (openAccess) null else user?.id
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
            focusRepository.observeCompletedSessions().collect(::applySessions)
        }
        viewModelScope.launch {
            val prefs = preferences.load()
            _uiState.update {
                it.copy(
                    dailyGoalSessions = prefs.dailyGoalSessions,
                    loaded = true,
                )
            }
        }
    }

    fun updateDisplayName(rawName: String) {
        val name = rawName.trim()
        if (name.isBlank() || name.length > MAX_DISPLAY_NAME_LENGTH) {
            _uiState.update { it.copy(profileUpdateFailed = true) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSavingName = true, profileUpdateFailed = false) }
            when (authRepository.updateDisplayName(name)) {
                is ApiState.Success -> {
                    if (!openAccess) {
                        runCatching { syncStore.enqueueProfile(name, clock.epochMillis()) }
                            .onSuccess { syncCoordinator.requestSync() }
                    }
                    _uiState.update {
                        it.copy(
                            accountName = name,
                            isSavingName = false,
                            profileUpdateFailed = false,
                        )
                    }
                }
                is ApiState.Error -> _uiState.update {
                    it.copy(isSavingName = false, profileUpdateFailed = true)
                }
                ApiState.Idle, ApiState.Loading -> Unit
            }
        }
    }

    fun removeAvatar() {
        val userId = _uiState.value.accountId ?: return
        viewModelScope.launch {
            avatarStore.clear(userId)
        }
    }

    fun clearProfileError() {
        _uiState.update { it.copy(profileUpdateFailed = false) }
    }

    fun setDailyGoal(sessions: Int) {
        val goal = sessions.coerceIn(
            FocusPreferences.MIN_DAILY_GOAL_SESSIONS,
            FocusPreferences.MAX_DAILY_GOAL_SESSIONS,
        )
        _uiState.update { it.copy(dailyGoalSessions = goal) }
        viewModelScope.launch {
            saveMutex.withLock {
                preferences.save(preferences.load().copy(dailyGoalSessions = goal))
            }
        }
    }

    private fun applySessions(sessions: List<CompletedFocusSession>) {
        val today = currentDayProvider.currentEpochDay()
        val stats = FocusStatsCalculator.calculate(sessions, today)
        val totalSessions = sessions.size
        val totalMinutes = sessions.sumOf { (it.durationMillis / 60_000L).toInt() }
        val level = totalSessions / SESSIONS_PER_TREE_LEVEL + 1
        _uiState.update {
            it.copy(
                totalSessions = totalSessions,
                totalMinutes = totalMinutes,
                sessionsToday = stats.sessionsToday,
                currentStreak = stats.streakDays,
                bestStreak = bestStreakDays(sessions),
                weeklyMinutes = weeklyMinutes(sessions, today),
                recentSessions = sessions
                    .sortedByDescending { session -> session.completedAtEpochMillis }
                    .take(RECENT_SESSION_LIMIT)
                    .map { session ->
                        ProfileHistoryItem(
                            id = session.id,
                            minutes = (session.durationMillis / 60_000L).toInt(),
                            daysAgo = (today - session.completedEpochDay).coerceAtLeast(0),
                        )
                    },
                treeLevel = level,
                treeStage = stageFor(level),
                treeProgressSessions = totalSessions % SESSIONS_PER_TREE_LEVEL,
                loaded = true,
            )
        }
    }

    private fun weeklyMinutes(sessions: List<CompletedFocusSession>, today: Long): List<Int> =
        (DAYS_IN_WEEK - 1 downTo 0).map { offset ->
            val day = today - offset
            sessions
                .filter { it.completedEpochDay == day }
                .sumOf { (it.durationMillis / 60_000L).toInt() }
        }

    private fun bestStreakDays(sessions: List<CompletedFocusSession>): Int {
        val days = sessions.map { it.completedEpochDay }.distinct().sorted()
        var best = 0
        var run = 0
        var previous: Long? = null
        days.forEach { day ->
            run = if (previous != null && day == previous + 1) run + 1 else 1
            if (run > best) best = run
            previous = day
        }
        return best
    }

    private fun stageFor(level: Int): FocusTreeStage = when {
        level <= 1 -> FocusTreeStage.SEEDLING
        level == 2 -> FocusTreeStage.GROWING
        level == 3 -> FocusTreeStage.FLOURISHING
        level == 4 -> FocusTreeStage.BLOOMING
        else -> FocusTreeStage.ROOTED
    }

}
