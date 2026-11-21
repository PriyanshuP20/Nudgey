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

    /** Stores the optional pre-focus intention/energy for a session. */
    suspend fun saveFocusIntention(
        sessionId: String,
        intention: String?,
        energy: FocusEnergy?,
    )

    /** Stores the post-focus mood for a session. */
    suspend fun saveFocusReflectionMood(sessionId: String, mood: FocusReflectionMood)

    /** Stores the optional post-session tag. */
    suspend fun saveFocusReflectionTag(sessionId: String, tag: String?)

    /** Returns the intention/reflection for a session, if one was recorded. */
    suspend fun focusReflection(sessionId: String): FocusReflection?

    /** All completed sessions with a stored reflection, newest first. */
    fun observeJournal(): Flow<List<FocusJournalEntry>>
}

/** Persisted short/long break lifecycle, separate from the focus session. */
interface BreakRepository {
    suspend fun getActiveBreak(): ActiveBreakSession?
    suspend fun saveActiveBreak(session: ActiveBreakSession)
    suspend fun clearActiveBreak()
}

interface FocusPreferencesRepository {
    suspend fun load(): FocusPreferences
    suspend fun save(preferences: FocusPreferences)

    /** Applies a server-authoritative snapshot without enqueueing it back. */
    suspend fun applyRemote(preferences: FocusPreferences)
    suspend fun setDefaultDurationMinutes(minutes: Int)
    suspend fun setKeepMeInFocus(enabled: Boolean)
}
