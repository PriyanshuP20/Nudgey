package com.littlebridge.nudgey.core.domain.focus

import kotlinx.coroutines.flow.Flow

interface FocusRepository {
    suspend fun getActiveSession(): ActiveFocusSession?
    fun observeActiveSession(): Flow<ActiveFocusSession?>
    suspend fun saveActiveSession(session: ActiveFocusSession)
    suspend fun clearActiveSession()
    suspend fun completeSession(session: CompletedFocusSession): FocusStats
    suspend fun latestUnacknowledgedCompletion(): CompletedFocusSession?
    suspend fun acknowledgeCompletion(id: String)
    fun observeCompletedSessions(): Flow<List<CompletedFocusSession>>
    suspend fun statsFor(epochDay: Long): FocusStats
}

interface FocusPreferencesRepository {
    suspend fun load(): FocusPreferences
    suspend fun save(preferences: FocusPreferences)
    suspend fun setDefaultDurationMinutes(minutes: Int)
    suspend fun setKeepMeInFocus(enabled: Boolean)
}
