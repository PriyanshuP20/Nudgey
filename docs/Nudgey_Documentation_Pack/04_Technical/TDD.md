# Technical Design Document (TDD)
## Unscroll Android application
**Version:** 1.0 | **Date:** 27 October 2026

## 1. Decisions
- Native Android, Kotlin, Jetpack Compose, Material 3.
- Single app module for MVP; package-by-feature and clean boundaries. Extract modules only when justified.
- MVVM with unidirectional data flow: Compose UI → ViewModel → UseCase → Repository → data source.
- Room for durable session and daily summary data; DataStore for preferences.
- Hilt for dependency injection (or manual DI if keeping dependency count minimal; choose Hilt before implementation and do not mix approaches).
- Coroutines and Flow for asynchronous work.
- WorkManager for deferrable reminders only; exact-time reminders must account for Android alarm policy and permission constraints.
- No backend required for MVP.
- UsageStatsManager only after explicit opt-in and Usage Access grant.
- App blocking is not a P0 requirement. Accessibility Service use requires careful policy review and a user-benefit justification; do not use Accessibility to bypass platform controls or misrepresent functionality.

## 2. Architecture
```text
Compose Screens
    ↓ UI events / StateFlow
ViewModels (screen state, one-off effects)
    ↓
Use Cases (StartSession, PauseSession, CompleteSession,
           GetTodaySummary, GetWeeklySummary, ManageGoal)
    ↓
Repository interfaces (domain-owned)
    ↓
Repository implementations
    ├── Room: sessions, daily summaries, settings cache if needed
    ├── DataStore: user preferences
    ├── UsageStatsManager adapter: optional usage insights
    └── Notification scheduler: opt-in reminders
```
Dependency rule: presentation depends on domain; data implements domain interfaces; domain has no Android/Compose dependency. Keep UI models separate from persistence entities.

## 3. Suggested package structure
```text
app/src/main/java/com/example/unscroll/
  UnscrollApp.kt
  MainActivity.kt
  core/
    designsystem/ (tokens, theme, components)
    navigation/
    time/ (Clock, MonotonicClock abstractions)
    permissions/
    analytics/
  feature/
    onboarding/{ui,viewmodel,domain}
    today/{ui,viewmodel}
    session/{ui,viewmodel,domain}
    activities/{ui,viewmodel}
    progress/{ui,viewmodel}
    settings/{ui,viewmodel}
  domain/
    model/
    repository/
    usecase/
  data/
    local/room/{entity,dao,database}
    preferences/
    usage/
    repository/
  notification/
  testing/
```
Use a stable application ID supplied by the owner before release. Do not publish under `com.example.unscroll`.

## 4. Dependency/version policy
Use a Gradle version catalog. At project creation, choose mutually compatible stable versions of AGP, Kotlin, Compose BOM, Room, Lifecycle, Navigation Compose, Hilt/KSP, and test libraries. Pin versions and commit the lockfile/version catalog. Do not blindly copy versions from this document: Android toolchain compatibility and Play target API requirements change. The owner must set compileSdk/targetSdk to the current supported Play requirement at release time; proposed minSdk 26.

## 5. Domain models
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
    val completionRecorded: Boolean
)

data class DailySummary(
    val localDate: String, // ISO-8601 date in selected/current timezone
    val completedSessions: Int,
    val completedFocusMs: Long,
    val active: Boolean
)

data class UserPreferences(
    val goal: UserGoal = UserGoal.GENERAL,
    val defaultDurationMinutes: Int = 10,
    val reminderEnabled: Boolean = false,
    val reminderTime: String? = null,
    val usageInsightsEnabled: Boolean = false
)
```
Persist timestamps in epoch milliseconds; group by the user's current timezone for display. Store timezone metadata on sessions if exact historical day grouping matters.

## 6. Room schema (v1)
### focus_sessions
- id TEXT PRIMARY KEY
- started_at_epoch_ms INTEGER NOT NULL
- ended_at_epoch_ms INTEGER NULL
- planned_duration_ms INTEGER NOT NULL CHECK > 0
- accumulated_active_ms INTEGER NOT NULL DEFAULT 0
- status TEXT NOT NULL
- activity_id TEXT NULL
- completion_recorded INTEGER NOT NULL DEFAULT 0
- created_at_epoch_ms INTEGER NOT NULL
Indexes: started_at_epoch_ms, status.
### daily_summaries (optional cache; source of truth remains sessions)
- local_date TEXT PRIMARY KEY
- completed_sessions INTEGER NOT NULL DEFAULT 0
- completed_focus_ms INTEGER NOT NULL DEFAULT 0
- active INTEGER NOT NULL DEFAULT 0
### replacement_activities (bundled seed data or static Kotlin list for MVP)
- id TEXT PRIMARY KEY
- category TEXT NOT NULL
- title TEXT NOT NULL
- description TEXT NOT NULL
- duration_minutes INTEGER NOT NULL
- enabled INTEGER NOT NULL DEFAULT 1
### preferences
Use DataStore rather than Room for preferences.

Migration policy: versioned Room migrations; never destructive migration for user session data in production. Add migration tests.

## 7. Timer correctness
Do not decrement an integer once per second as the source of truth. Persist session start/last-resume elapsed realtime and accumulated active duration. While process is alive, derive remaining time from `SystemClock.elapsedRealtime()`. On pause, add elapsed delta to accumulated duration. On resume, set a new active start marker. On process death/restart, reconcile using persisted state and an explicit policy; elapsed realtime is monotonic but not stable across reboot, so persist wall-clock plus boot/session metadata or end the session safely after reboot. Unit-test pause/resume, app background, process death, reboot, clock changes, and duplicate completion.

## 8. Repository contracts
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
`completeSession` must be transactional/idempotent and return false if already completed.

## 9. Permissions
- Notifications: request only after user enables reminder; explain why; handle denial gracefully.
- Usage Access: user must grant through system Settings; app cannot silently grant it. Explain the scope, local processing, and revocation path.
- Accessibility Service: do not request in MVP. If later used, build a separate policy-reviewed feature, disclose behavior, provide bypass, and never collect screen text or credentials.
- Internet: not required for core app. Add only for a reviewed feature (e.g. remote crash reporting) with disclosures.
- Exact alarms: avoid unless essential; prefer user-friendly flexible reminders.
- Keep screen awake: not default; no wakelock needed for a normal timer.

## 10. Security / privacy
- Local-first storage; no login.
- Exclude reflection text, app package inventory, raw usage timelines, and sensitive app names from logs and analytics.
- Use Android backup rules deliberately; document whether session data is backed up. Default recommendation: allow normal device backup only if deletion/export implications are documented.
- Export creates a user-controlled file and warns that it may contain personal data.
- Delete action clears Room, DataStore, pending notifications, and any local caches.
- Avoid custom cryptography. Use Android Keystore only if a real encryption requirement is established.
- No secrets or API keys in source.
- Publish a privacy policy that describes actual app behavior, SDKs, retention, deletion, and contact details.
- Play Data Safety answers must match the shipped binary, not this plan alone.

## 11. Error handling
- Room failure: preserve app usability; show retry; do not silently reset database.
- Permission missing: show explanation and manual-session fallback.
- Notification scheduling failure: report reminder may not fire; do not claim guaranteed delivery.
- Invalid duration: clamp to supported values 5–45 minutes.
- Timezone change: recompute display grouping; never mutate original event timestamps.
- Duplicate event: repository idempotency prevents duplicate completion.

## 12. Testing
Unit: timer calculations, streak/date grouping, completion threshold, use cases, migration, export/delete.
UI: onboarding, start/pause/resume/complete, early exit, permission denial, empty states, dynamic font.
Integration: Room transactions, process recreation, notifications, UsageStatsManager adapter.
Device: Android 8+ minimum through current target, Pixel/AOSP and at least two OEM skins; small and large screens.
Performance: startup, frame jank, battery drain, DB query time.
Security/privacy: inspect logs, backups, export contents, network traffic, and permission prompts.

## 13. Release checklist
- Set applicationId, versionCode/versionName, signing and Play App Signing.
- Verify target API requirement and policy changes on release date.
- Complete privacy policy, Data Safety, ads declaration (no ads in MVP), content rating, store listing, screenshots, support contact.
- Internal test → closed test → staged production.
- Verify app bundle on physical devices and pre-launch report.
- Rollback plan: halt rollout; ship forward fix; preserve local user data.
