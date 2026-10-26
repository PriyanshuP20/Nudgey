# Project Structure and Code Examples
These are implementation patterns, not a complete compiled Android Studio project. Use the architecture decisions in TDD.md.

## 1. Suggested module structure
Start with one `:app` module to reduce MVP overhead. Keep package boundaries clean. Extract `:core:designsystem`, `:core:database`, `:core:domain` only when there is a concrete reuse/build-time reason.

```text
Unscroll/
  app/
    src/main/java/<application-package>/
      core/
      data/
      domain/
      feature/
    src/test/
    src/androidTest/
  gradle/libs.versions.toml
  build.gradle.kts
  settings.gradle.kts
```

## 2. Timer policy example
```kotlin
data class TimerSnapshot(
    val plannedMs: Long,
    val accumulatedActiveMs: Long,
    val activeStartedElapsedMs: Long?,
    val paused: Boolean
)

fun remainingMs(snapshot: TimerSnapshot, nowElapsedMs: Long): Long {
    val activeDelta = snapshot.activeStartedElapsedMs
        ?.let { (nowElapsedMs - it).coerceAtLeast(0L) }
        ?: 0L
    return (snapshot.plannedMs - snapshot.accumulatedActiveMs - activeDelta)
        .coerceAtLeast(0L)
}
```
Inject the elapsed clock; don't call system clocks directly in domain tests. Reconcile after reboot/process death as documented in TDD.

## 3. Idempotent completion pattern
```kotlin
@Transaction
suspend fun completeSession(id: String, completedAt: Long): Boolean {
    val session = getById(id) ?: return false
    if (session.completionRecorded) return false
    updateCompleted(id, completedAt, completionRecorded = true)
    return true
}
```
The actual DAO must use an atomic conditional update or transaction that prevents concurrent duplicate completion.

## 4. ViewModel state shape
```kotlin
data class SessionUiState(
    val title: String = "",
    val remainingMs: Long = 0L,
    val isRunning: Boolean = false,
    val isPaused: Boolean = false,
    val canComplete: Boolean = false,
    val errorMessage: String? = null
)
```
Expose immutable `StateFlow<SessionUiState>`. Compose collects lifecycle-aware state. One-off navigation and snackbar effects should not be encoded as sticky state without consumption semantics.

## 5. Replacement activity seed list
```kotlin
data class ReplacementActivity(
    val id: String,
    val category: String,
    val title: String,
    val description: String,
    val durationMinutes: Int
)

val defaultActivities = listOf(
    ReplacementActivity("stretch_2", "MOVE", "Stretch for two minutes",
        "Stand up and gently stretch.", 2),
    ReplacementActivity("read_2", "READ", "Read two pages",
        "Pick up a book or saved article.", 5),
    ReplacementActivity("water", "RESET", "Get a glass of water",
        "Leave your phone where it is.", 2),
    ReplacementActivity("tidy", "CREATE", "Clear one small surface",
        "Make one corner easier to use.", 3),
    ReplacementActivity("connect", "CONNECT", "Message someone intentionally",
        "Send a thoughtful message, then return.", 3)
)
```

## 6. Export JSON contract
```json
{
  "schemaVersion": 1,
  "exportedAtEpochMs": 0,
  "sessions": [
    {
      "id": "uuid",
      "startedAtEpochMs": 0,
      "endedAtEpochMs": 0,
      "plannedDurationMs": 600000,
      "accumulatedActiveMs": 480000,
      "status": "COMPLETED",
      "activityId": "read_2"
    }
  ],
  "preferences": {
    "goal": "GENERAL",
    "defaultDurationMinutes": 10
  }
}
```
Use real timestamps at runtime. Do not include installed app inventory, raw usage events, or free-text reflection by default.
