# Technical Design

Version 2.0 | Target design for the Nudgey product loop

This document specifies how the planned Nudgey domain should be built on the existing KMP
infrastructure. Items marked Planned are not in the repository yet.

## 1. Design decisions

- Shared domain and UI through Kotlin Multiplatform and Compose Multiplatform.
- SQLDelight for structured local data (not Room).
- SharedPreferences/UserDefaults for simple preferences (not DataStore).
- Koin for dependency injection.
- Ktor for network access if a remote feature is added.
- Optional Firebase telemetry behind a build flag.
- No backend required for the MVP core loop.

## 2. Target domain model

```kotlin
enum class UserGoal { STUDY, WORK, SLEEP, CONNECTION, GENERAL }
enum class SessionStatus { RUNNING, PAUSED, COMPLETED, ENDED_EARLY }

data class FocusSession(
    val id: String,
    val startedAtEpochMs: Long,
    val endedAtEpochMs: Long?,
    val plannedDurationMs: Long,
    val accumulatedActiveMs: Long,
    val status: SessionStatus,
    val activityId: String?,
    val completionRecorded: Boolean,
)

data class DailySummary(
    val localDate: String,
    val completedSessions: Int,
    val completedFocusMs: Long,
    val active: Boolean,
)

data class UserPreferences(
    val goal: UserGoal = UserGoal.GENERAL,
    val defaultDurationMinutes: Int = 10,
    val reminderEnabled: Boolean = false,
    val reminderTime: String? = null,
    val usageInsightsEnabled: Boolean = false,
)

data class ReplacementActivity(
    val id: String,
    val category: String,
    val title: String,
    val description: String,
    val durationMinutes: Int,
)
```

All domain timestamps are epoch milliseconds. Day grouping uses the user's current timezone for
display. Persist timezone metadata if historical grouping must be exact.

## 3. Persistence

### SQLDelight tables (planned)

`focus_sessions`:

- `id TEXT PRIMARY KEY`
- `started_at_epoch_ms INTEGER NOT NULL`
- `ended_at_epoch_ms INTEGER`
- `planned_duration_ms INTEGER NOT NULL CHECK > 0`
- `accumulated_active_ms INTEGER NOT NULL DEFAULT 0`
- `status TEXT NOT NULL`
- `activity_id TEXT`
- `completion_recorded INTEGER NOT NULL DEFAULT 0`
- `created_at_epoch_ms INTEGER NOT NULL`

Indexes on `started_at_epoch_ms` and `status`.

`daily_summaries` is an optional cache; `focus_sessions` remains the source of truth.

`replacement_activities` can be bundled seed data or a static Kotlin list for the MVP.

Preferences remain in the existing platform preference stores:

- Goal, default duration, reminder settings, and usage opt-in.
- Auth/session data uses the existing auth stores and remains excluded from backup.

### Migrations

- Version every schema change.
- Never use destructive migration for user session data in production.
- Add migration tests before release.
- Export/delete must cover sessions, preferences, caches, and scheduled reminders.

## 4. Timer correctness

Do not decrement a counter once per second as the source of truth.

- Persist `startedAtEpochMs`, `accumulatedActiveMs`, and the active-start marker.
- Derive remaining time from `SystemClock.elapsedRealtime()` while the process is alive.
- On pause, add the elapsed delta to accumulated duration.
- On resume, set a new active-start marker.
- On process death or reboot, reconcile using persisted state and an explicit policy.
- Reject duplicate completion at the repository layer.
- Unit-test pause/resume, backgrounding, process death, reboot, wall-clock changes, and duplicate
  callbacks.

## 5. Repository contracts

```kotlin
interface FocusSessionRepository {
    fun observeSessions(fromEpochMs: Long, toEpochMs: Long): Flow<List<FocusSession>>
    suspend fun getActiveSession(): FocusSession?
    suspend fun createSession(session: FocusSession)
    suspend fun updateSession(session: FocusSession)
    suspend fun completeSession(id: String, completedAtEpochMs: Long): Boolean
}

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>
    suspend fun update(transform: (UserPreferences) -> UserPreferences)
}

interface UsageInsightsRepository {
    suspend fun hasUsageAccess(): Boolean
    suspend fun queryDailyUsage(startEpochMs: Long, endEpochMs: Long): List<AppUsageSummary>
}
```

`completeSession` must be transactional or an atomic conditional update and must return `false` if the
session was already completed.

## 6. Permissions

- Notifications: request only after the user enables a reminder; explain why; handle denial.
- Usage Access: user-initiated through system settings; explain scope, local processing, and
  revocation. Core app works without it.
- Accessibility Service: not used in the MVP. If introduced later, requires policy review, explicit
  disclosure, and no collection of screen text or credentials.
- Internet: not required for the core loop; keep optional and disclosed.
- Exact alarms: avoid unless essential; prefer flexible reminders.
- Keep-screen-awake: not default; no wakelock for a normal timer.

## 7. Security and privacy

- Local-first storage; no login required for the core loop.
- Never log reflection text, app inventory, raw usage timelines, or sensitive app names.
- Backup rules must exclude auth/session preferences.
- Export is user-controlled and warns that it may contain personal data.
- Deletion clears local databases, preferences, caches, and pending reminders.
- Do not implement custom cryptography.
- No secrets or API keys in source.
- Play Data Safety answers must match the shipped binary.

## 8. Error handling

- Storage failure: preserve usability, show retry, do not silently reset the database.
- Permission missing: explain and offer manual-session fallback.
- Reminder scheduling failure: state that the reminder may not fire.
- Invalid duration: clamp to 5–45 minutes.
- Timezone change: recompute grouping without mutating original timestamps.
- Duplicate event: repository idempotency prevents duplicate completion.

## 9. Implementation order

1. Domain models and timer tests.
2. SQLDelight schema and migration tests.
3. Preferences repository updates.
4. Session repository and idempotent completion.
5. Session view model and timer UI.
6. Today, completion, and replacement-activity UI.
7. Progress summaries.
8. Export/delete and reminder flows.
9. Optional Usage Access.
