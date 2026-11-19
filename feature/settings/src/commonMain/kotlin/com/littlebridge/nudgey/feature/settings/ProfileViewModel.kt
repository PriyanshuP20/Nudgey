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
import com.littlebridge.nudgey.core.domain.focus.FocusRepository
import com.littlebridge.nudgey.core.domain.focus.FocusStatsCalculator
import com.littlebridge.nudgey.core.domain.profile.CompanionRepository
import com.littlebridge.nudgey.core.domain.profile.OceanCompanion
import com.littlebridge.nudgey.core.domain.profile.CurrentDayProvider
import com.littlebridge.nudgey.core.domain.profile.ProfileAvatarStore
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MAX_DISPLAY_NAME_LENGTH = 80

data class ProfileUiState(
    val accountName: String? = null,
    val accountEmail: String? = null,
    val accountPhotoUrl: String? = null,
    val localAvatarPath: String? = null,
    val accountId: String? = null,
    val providerIds: List<String> = emptyList(),
    val isGuest: Boolean = false,
    val companion: OceanCompanion = OceanCompanion.JELLYFISH,
    val totalSessions: Int = 0,
    val totalMinutes: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val isSavingName: Boolean = false,
    val profileUpdateFailed: Boolean = false,
)

class ProfileViewModel(
    private val focusRepository: FocusRepository,
    private val companionRepository: CompanionRepository,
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
                        providerIds = if (openAccess) emptyList() else user?.providerIds.orEmpty(),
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
            val companion = runCatching { companionRepository.selected() }
                .getOrDefault(OceanCompanion.JELLYFISH)
            _uiState.update { it.copy(companion = companion) }
        }
    }

    fun selectCompanion(companion: OceanCompanion) {
        _uiState.update { it.copy(companion = companion) }
        viewModelScope.launch {
            runCatching { companionRepository.select(companion) }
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

    private fun applySessions(sessions: List<CompletedFocusSession>) {
        val stats = FocusStatsCalculator.calculate(sessions, currentDayProvider.currentEpochDay())
        _uiState.update {
            it.copy(
                totalSessions = sessions.size,
                totalMinutes = sessions.sumOf { session -> (session.durationMillis / 60_000L).toInt() },
                currentStreak = stats.streakDays,
                bestStreak = bestStreakDays(sessions),
            )
        }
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
}
