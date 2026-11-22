# Living Forest — Technical Design

## 1. Architecture

```text
FocusSessionManager.sync()
        ↓
focus_completed_session (existing canonical session record)
        ↓
ForestProjector (ordered, idempotent, transactional)
        ↓
ForestEngine (pure Kotlin, dual-gate rules)
        ↓
forest_account · forest_event · forest_tree · forest_rule_snapshot
        ↓
ForestRepository.observeState()
        ↓
Home card · Progress card · Growing Tree · My Forest · completion celebration
```

The focus timer remains the source of truth. The forest is a **projection** of completed focus
sessions, never a second session engine. No Android APIs belong in the pure engine or the domain
models.

## 2. Existing code audit

| Area | Current behavior | Forest implication |
| --- | --- | --- |
| `focus_completed_session` | Stores `id`, `duration_ms`, `started_at`, `completed_at`, `completed_epoch_day`, `acknowledged` | Use as the canonical completed-session source |
| `CompletedFocusSession` | Domain model with stable session ID and duration | Reuse; do not create a parallel timer model |
| `FocusSessionManager.sync()` | Completes once when the running session reaches zero; `INSERT OR IGNORE` by ID | Live completions are idempotent at the focus layer |
| `FocusSessionManager.cancel()` | Clears the active row; no completed record | Abandoned sessions have no canonical record — excluded from V1 credit |
| Pause | Stops the timer; completion requires the remaining duration to elapse | `duration_ms` equals focused duration for completed sessions |
| Breaks | Separate `focus_break_session` | Never count toward forest credit |
| Existing Progress Focus Tree | `gardenProgressFor(totalSessions)`, 20 sessions per level, no time gate | Replace in Forest only; legacy level is display-only |
| Tide Garden | Ocean-only session visual | Leave unchanged |
| Home fireflies | `homeFireflyCount(totalFocusSessions)` ambient decoration | Leave unchanged; the forest card is separate |
| Sync | Completed focus sessions enqueue to the sync outbox | Forest V1 stays local; a future server can rebuild from canonical sessions |

**Important:** `duration_ms` is the planned focus duration, and a session only completes when that
duration has elapsed. Pauses extend wall-clock time but do not add to the focused duration. Breaks are
separate. Therefore `duration_ms` is the correct V1 focused-time value for a completed session.

## 3. Domain model

Package: `core/domain/forest` (commonMain, no Android imports).

```kotlin
enum class ForestSpecies { OAK, PINE, MAPLE, CHERRY, WILLOW }

enum class ForestStage { SEED, SPROUT, SAPLING, YOUNG, MATURE, COMPLETE }

data class GrowthThreshold(
    val sessions: Long,
    val seconds: Long,
)

data class GrowthRules(
    val version: Int,
    val stages: List<GrowthThreshold>,
    val minCompletedSeconds: Long,
) {
    val target: GrowthThreshold get() = stages.last()

    companion object {
        val V1 = GrowthRules(
            version = 1,
            stages = listOf(
                GrowthThreshold(0, 0),
                GrowthThreshold(2, 3_000),
                GrowthThreshold(5, 7_500),
                GrowthThreshold(10, 15_000),
                GrowthThreshold(15, 22_500),
                GrowthThreshold(20, 30_000),
            ),
            minCompletedSeconds = 300,
        )
    }
}

data class ForestEvent(
    val sessionId: String,
    val focusedSeconds: Long,
    val completed: Boolean,
    val endedAtEpochMs: Long,
)

data class CompletedForestTree(
    val index: Int,
    val species: ForestSpecies,
    val plantedAtEpochMs: Long,
    val completedAtEpochMs: Long,
    val allocatedSessions: Long,
    val allocatedSeconds: Long,
    val rulesVersion: Int,
)

data class ActiveForestTree(
    val index: Int,
    val species: ForestSpecies,
    val sessions: Long,
    val seconds: Long,
    val plantedAtEpochMs: Long?,
    val rules: GrowthRules,
) {
    val progress: Float
    val stage: ForestStage
    val nextThreshold: GrowthThreshold?
    val remainingSessions: Long
    val remainingSeconds: Long
}

data class ForestState(
    val rules: GrowthRules = GrowthRules.V1,
    val completed: List<CompletedForestTree> = emptyList(),
    val bankSessions: Long = 0,
    val bankSeconds: Long = 0,
    val totalSessions: Long = 0,
    val totalSeconds: Long = 0,
    val plantedAtEpochMs: Long? = null,
    val lastEffectiveTime: Long = 0,
    /** Pure-replay idempotency; production also enforces the DB unique key. */
    val processed: Map<String, ForestEvent> = emptyMap(),
) {
    val active: ActiveForestTree
}

data class ForestGrowthResult(
    val state: ForestState,
    val newTrees: List<CompletedForestTree>,
    val stageChanged: Boolean,
    val duplicate: Boolean,
)
```

The engine is adapted from `docs/Nudgey_Forest_Kit/shared/.../ForestEngine.kt`:

- Validate rules: six stages, strictly increasing thresholds, first threshold zero, positive
  limits, supported version.
- Validate events: stable session ID, seconds in `0..86_400`, non-negative timestamp.
- If the event ID was already processed: exact duplicate → no-op; conflicting payload → conflict.
- Session credit: `completed && focusedSeconds >= minCompletedSeconds`.
- Add both credits to the banks.
- While both banks meet the target: archive the next tree, subtract exactly the target amounts,
  assign species by completed index, set planted time to the completion time, continue.
- Keep all surplus and totals.
- Add the event to the processed set only after the transaction is accepted.

Pure unit tests must not depend on Android, wall-clock time, or the database.

## 4. Persistence

SQLDelight schema in `core/database`, migration **`9.sqm`** (app-limits used `8.sqm`).

```sql
CREATE TABLE forest_account (
    owner_id TEXT NOT NULL PRIMARY KEY,
    rule_version INTEGER NOT NULL,
    session_bank INTEGER NOT NULL CHECK (session_bank >= 0),
    seconds_bank INTEGER NOT NULL CHECK (seconds_bank >= 0),
    total_sessions INTEGER NOT NULL,
    total_seconds INTEGER NOT NULL,
    active_index INTEGER NOT NULL,
    planted_at_epoch_ms INTEGER,
    last_applied_seq INTEGER NOT NULL DEFAULT 0,
    last_applied_at_epoch_ms INTEGER NOT NULL DEFAULT 0,
    backfill_done INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE forest_event (
    owner_id TEXT NOT NULL,
    session_id TEXT NOT NULL,
    focused_seconds INTEGER NOT NULL,
    completed INTEGER NOT NULL CHECK (completed IN (0, 1)),
    ended_at_epoch_ms INTEGER NOT NULL,
    applied_seq INTEGER NOT NULL,
    PRIMARY KEY (owner_id, session_id)
);

CREATE INDEX forest_event_ended_idx
    ON forest_event(owner_id, ended_at_epoch_ms, session_id);

CREATE TABLE forest_tree (
    owner_id TEXT NOT NULL,
    tree_index INTEGER NOT NULL,
    species TEXT NOT NULL,
    rule_version INTEGER NOT NULL,
    planted_at_epoch_ms INTEGER,
    completed_at_epoch_ms INTEGER NOT NULL,
    allocated_sessions INTEGER NOT NULL,
    allocated_seconds INTEGER NOT NULL,
    PRIMARY KEY (owner_id, tree_index)
);

CREATE TABLE forest_rule_snapshot (
    version INTEGER NOT NULL PRIMARY KEY,
    payload_json TEXT NOT NULL
);
```

- `owner_id = "local"` for V1. The column is present so a future authenticated/server ordering can
  use the same schema without a destructive migration.
- `applied_seq` is a monotonically increasing local sequence per owner; `last_applied_seq` on the
  account tracks the watermark. It preserves deterministic replay and future conflict diagnostics.
- `forest_event` is the idempotency ledger. A duplicate `session_id` is ignored; a different payload
  for an existing ID is a conflict and must not award credit.
- `forest_tree` stores allocated credits, not specific session IDs; the event ledger is the audit.
- `forest_rule_snapshot` pins V1 JSON; V1 code also embeds the rules. A missing snapshot for a
  completed tree is a data error; do not silently substitute a different rule.
- No foreign key to `focus_completed_session` is required (and may complicate deletion); the
  projector verifies the session exists before inserting an event.

### Deletion/export

Update `SqlDelightUserDataManager`:

- `exportJson()` includes `forestAccount`, `forestTrees`, and `forestEvents` (or a compact tree
  summary plus enough to rebuild; full fidelity is preferred for this small dataset).
- `deleteAll()` calls `deleteAllForestAccount`, `deleteAllForestEvents`, `deleteAllForestTrees`,
  `deleteAllForestRules`.
- CSV export can include a tree summary; the full JSON export is the backup path.

## 5. Projector

`core/data/forest/ForestProjector.kt` (or `ForestRepositoryImpl`) owns the transaction.

### 5.1 Query

```sql
SELECT id, duration_ms, completed_at_epoch_ms
FROM focus_completed_session
WHERE id NOT IN (SELECT session_id FROM forest_event WHERE owner_id = 'local')
ORDER BY completed_at_epoch_ms ASC, id ASC;
```

SQLDelight can express an anti-join; if not, fetch IDs and filter in Kotlin for the first
implementation. Sessions are immutable once inserted.

### 5.2 Apply

For each new completed session, inside one database transaction (or bounded batches):

1. Convert `duration_ms` to `focused_seconds` (integer division by 1000).
2. Insert `forest_event` only if absent.
3. Apply the pure engine to the in-memory snapshot for this batch.
4. Insert any newly completed `forest_tree` rows.
5. Update `forest_account` with the new banks/totals/active index/planted time/last applied.
6. Mark `backfill_done = 1` after the initial replay.

The repository serializes writers with a `Mutex` (and the database transaction); there is exactly
one projector per profile.

### 5.3 Backfill vs live growth

- **Backfill:** runs once when `LIVING_FOREST` is first enabled (or the forest UI first loads). It
  processes all existing completed sessions, returns the final state, and does **not** return a
  per-tree celebration. It shows one “Your forest is ready” summary.
- **Live:** after a session completes, the completion flow calls
  `forestRepository.applyCompletedSession(session.id)`. The projector processes that session (or any
  newly discovered sessions) and returns the growth delta for the celebration.
- **Catch-up:** on app start and when the forest UI opens, run a lightweight `syncFromHistory()` for
  sessions completed in the background, imported or synced. Growth is persisted but no historical
  celebration is replayed.
- If the feature is off, do not project; enabling later runs the full backfill. Keeping the tables
  empty while off avoids hidden work and makes the flag reversible.

### 5.4 Conflict and error policy

- Duplicate ID + identical payload: no-op.
- Duplicate ID + different payload: log locally, keep the existing event, do not create a tree;
  surface a non-destructive error if it affects the current completion.
- Missing completed session row: ignore (it may have been deleted by the user); do not fabricate.
- Transaction failure: roll back; keep existing forest; return an error for Retry. Never reset the
  database or delete progress automatically.
- A completed session with `duration_ms <= 0` contributes no time/session credit but is still
  recorded to prevent repeated processing.

## 6. Repository API

`core/domain/forest/ForestRepository.kt`:

```kotlin
interface ForestRepository {
    fun observeState(): Flow<ForestState>
    suspend fun state(): ForestState
    suspend fun backfillIfNeeded(): ForestGrowthResult
    suspend fun syncFromHistory(): ForestGrowthResult
    suspend fun applyCompletedSession(sessionId: String): ForestGrowthResult
}
```

- `observeState()` maps the account row + ordered tree rows to `ForestState`; `active` is computed
  from the banks and next index/species.
- `backfillIfNeeded()` is a no-op after `backfill_done = 1`.
- `syncFromHistory()` uses the projector's anti-join; returns only new state/delta.
- `applyCompletedSession()` validates that the session exists, then processes it. It is idempotent.

DI:

```kotlin
single { ForestRepositoryImpl(get(), get(), get()) }
single<ForestRepository> { get<ForestRepositoryImpl>() }
```

The engine itself is an object/pure class in commonMain; the repository is commonMain with
SQLDelight access via the existing database.

## 7. Feature flags and gating

Add to `core/featureflags/Feature.kt`:

| Flag | Default | Effect |
| --- | --- | --- |
| `LIVING_FOREST` | `false` | Master switch for projection, Home/Progress cards and routes |
| `LIVING_FOREST_WORLD` | `false` | Immersive My Forest map; when off, show the collection grid/list |

- Use typed flags; no ad-hoc strings.
- `LIVING_FOREST` off: no projection, no UI, no data writes. Existing Focus Tree card stays.
- `LIVING_FOREST_WORLD` off: My Forest still exists as a collection list; the map is not shipped
  until art/performance/accessibility sign-off.
- Local rollout can enable the master flag for internal builds first; the server flag enables beta.
- No new permissions, no exact alarms, no background services.
- The flag is the kill switch. Disabling it stops UI/projection but never deletes trees.

## 8. UI architecture

### Module layout

| Module | Responsibility |
| --- | --- |
| `core/domain/forest` | Models, rules, engine, layout (pure) |
| `core/data/forest` | `ForestRepositoryImpl`, projector, mapping |
| `core/database` | Tables, queries, migration 9 |
| `feature/forest` | Growing Tree, My Forest/world, tree detail, forest ViewModel |
| `feature/home` | Compact `HomeLivingForestCard` (uses a summary model) |
| `feature/progress` | Replace the Forest tree card; keep Ocean/other themes |
| `app` | Routes, DI, focus completion hook, asset loader wiring |

### Routing

Add to `core/navigation/AppRoute.kt`:

```kotlin
data object ForestGrowing : AppRoute("forest/growing")
data object ForestWorld : AppRoute("forest/world")
```

Tree details are a bottom sheet inside `ForestWorld` in V1; no separate route is required. Optional
`nudgey://forest` deep link later. Add route guards in `NudgeyApp` for `LIVING_FOREST`, and exclude
the forest routes from the bottom navigation like App Limits/Help.

### ViewModels

- `ForestViewModel` (feature/forest): loads `ForestRepository.observeState()`, exposes
  `ForestUiState` (loading/data/error), handles backfill/sync, and exposes stage/forest summaries.
- `Home` gets a `ForestHomeSummary` (species, stage, sessions, seconds, target, tree count) from
  `NudgeyApp` or a small state holder. Keep `HomeScreen` free of a `feature/forest` dependency by
  passing primitives/summary or a composable slot.
- `Progress` gets the same summary for the Forest card. Ocean's `GardenProgress` path remains.
- Completion: `FocusCompletionViewModel` or the completion route calls
  `forestRepository.applyCompletedSession(session.id)` after the focus record is committed; pass the
  `ForestGrowthResult` into the completion screen as an optional section.

### Home card

- Only render when `LIVING_FOREST` is on and `nudgeyTheme.id.isForest`.
- Placement: below the check-in/App Limits block and above the Start Focus card.
- Static portrait; no `Canvas` scene, no frame clock.
- Content: species/stage, sessions/target, minutes/target, progress, “My forest”.
- Use existing glass/text tokens and a new `HomeLivingForestCard` composable in `feature/home`.

### Progress card

- Forest: `LivingForestProgressCard` with active species/stage, dual counters, limiting dimension,
  and a “View forest” action. Replace the current `FocusTreeCard` only in Forest.
- Ocean: leave `TideGarden` and `gardenProgressFor` untouched.
- Other themes: leave the existing tree card; no living-forest data is shown.

### Completion celebration

- `FocusCompletionScreen` accepts `forestGrowth: ForestGrowthResult?` (or a small summary).
- Show a card only when `newTrees.isNotEmpty()` or a stage changed during this live session.
- Do not show for backfill; do not re-show on recomposition; do not block “Done”.
- If the app completes in the background, the next forest screen shows the new state; a missed
  celebration is acceptable (progress is not lost).

## 9. Renderer and assets

The renderer follows the kit's `ForestCanvas`/`ForestAssets` design but is integrated as Android
Compose code:

- `feature/forest` holds the renderer in `androidMain` (or the app module if asset packaging is
  simpler). Shared domain stays in `core/domain/forest`.
- Assets: `app/src/main/assets/forest/` (or a feature Android asset source) containing only the
  runtime WebP files and `manifest.json`.
- Loading: IO coroutine, shared `Bitmap` cache keyed by asset ID; never one bitmap per tree.
- Home: decode only the active stage portrait (and optionally the next stage for a crossfade).
- My Forest: decode mature stage sprites for completed species + active stage + LODs + visible props.
  Do not load all 30 sprites on Home.
- Scene: camera transform, stable square-spiral layout, root-Y sorting, culling, LOD, reduced-motion
  static mode. No geometry allocation per frame; cache ordered draw lists while the camera is still.
- No live scene on Home; no GIF/video background.
- Fallback: if an asset fails to decode, use the stage placeholder or a static illustrated seed; the
  counters and CTA remain usable.

Detailed asset contract, memory budgets and quality gates: [ART_AND_ASSETS.md](ART_AND_ASSETS.md).

## 10. Backfill / migration sequence

1. Ship schema migration 9 and the projector behind `LIVING_FOREST = false`. No UI, no writes.
2. On first enable (or first forest load), `backfillIfNeeded()`:
   - create `forest_account` if absent;
   - replay completed sessions in order;
   - insert events/trees atomically;
   - set `backfill_done = 1`.
3. If the transaction fails, leave `backfill_done = 0` and show Retry; no partial credit is visible.
4. After backfill, run `syncFromHistory()` on app start/forest open for new sessions.
5. Test migrations from a real pre-feature database backup, including a large history.
6. The old Progress tree level is not migrated as a tree. The one-time explainer is shown by the
   feature UI, not by the database layer.

## 11. Sync and accounts

- V1 forest is local-only. It is not part of the sync outbox and has no backend endpoints.
- The existing focus-session sync can still import completed sessions on another device; the local
  projector will catch up when it sees them, but forests on two devices are independent in V1.
- `owner_id = "local"` for now. A future server design must use an authenticated owner, canonical
  session IDs, server ordering and idempotency; the schema already includes owner/sequence fields.
- Account logout does not delete the local forest; data deletion/sign-out behavior must follow the
  existing user-data policy. If account switching is added, scope or clear the forest explicitly.
- No forest data is sent to analytics. Aggregate, opt-in completion counts only if telemetry is
  explicitly extended later.

## 12. Error handling

| Failure | Behavior |
| --- | --- |
| Backfill transaction fails | Roll back; show Retry; preserve DB |
| Duplicate event ID, same payload | No-op |
| Duplicate event ID, different payload | Keep first; log; no award; surface a non-destructive error |
| Forest asset missing/corrupt | Placeholder/static fallback; counters still work |
| Projection disabled mid-use | Stop UI/writes; do not clear tables |
| User deletes local data | Clear all forest tables with existing delete-all |
| Clock changes | Use persisted session timestamps; never compute credit from wall-clock deltas |
| Session deleted from history | Keep forest event/tree; do not re-award if the same ID reappears |

## 13. Testing

### Unit (commonTest)

- Rule invariants and all stage boundaries (just below/at each dual threshold).
- Short sessions fail the session gate; long single sessions fail the session gate.
- Carryover of sessions and seconds; one event completing multiple trees from surplus.
- Species rotation over 5/6/100 trees.
- Duplicate/conflict/idempotent replay.
- Clock-order independence / stable ordering.
- Layout determinism for 10k indices and spatial index vs brute force.
- Rule version pinning; invalid rule payloads rejected.
- Projection mapping of `duration_ms` to seconds and min-credit threshold.

### Database/integration

- Migration 9 from a real pre-feature DB; fresh install.
- Backfill from 0, 1, 19, 20, 100 sessions; import/sync catch-up; duplicate IDs.
- Transaction rollback preserves previous state.
- Export includes forest; delete-all clears forest; CSV behavior.
- Feature-off no writes; enable → backfill; disable → no UI/writes; re-enable → catch-up.

### UI

- Home card in Forest; hidden in Ocean/other themes; hidden when flag off.
- Progress card replacement in Forest; Tide Garden untouched in Ocean.
- Growing Tree stage/counters/next-stage copy at each stage.
- My Forest empty/one/many; recenter; collection list; tree detail.
- Completion: stage up, tree complete, multiple trees, no growth, backfill (no per-tree burst).
- 200% text, RTL, TalkBack, reduced motion, keyboard/D-pad, color contrast.
- Error/loading/asset-failure states.

### Device/performance

- SM-X115 and LM-F100; low-RAM emulator/device if available.
- Cold start, Home scroll, forest open, pan/zoom, 1/10/100/1000 trees.
- Decoded bitmap memory, GC, frame time p50/p95/p99, thermal/battery.
- Background/resume: frame clock stops; no forest animation while backgrounded.
- Release build with R8 and signed AAB.

## 14. File map (implementation)

**Create**
- `core/domain/src/commonMain/kotlin/.../forest/ForestModels.kt`
- `core/domain/src/commonMain/kotlin/.../forest/GrowthRules.kt`
- `core/domain/src/commonMain/kotlin/.../forest/ForestEngine.kt`
- `core/domain/src/commonMain/kotlin/.../forest/ForestLayout.kt`
- `core/domain/src/commonTest/kotlin/.../forest/ForestEngineTest.kt`
- `core/data/src/commonMain/kotlin/.../forest/SqlDelightForestRepository.kt`
- `core/data/src/commonMain/kotlin/.../forest/ForestProjector.kt`
- `core/database/src/commonMain/sqldelight/focus/9.sqm`
- `core/database/src/commonMain/sqldelight/focus/.../Forest.sq`
- `feature/forest/build.gradle.kts`
- `feature/forest/src/commonMain/.../ForestViewModel.kt`
- `feature/forest/src/commonMain/.../GrowingTreeScreen.kt`
- `feature/forest/src/commonMain/.../MyForestScreen.kt`
- `feature/forest/src/commonMain/.../ForestTreeDetail.kt`
- `feature/forest/src/androidMain/.../ForestAssets.kt`
- `feature/forest/src/androidMain/.../ForestCanvas.kt`
- `feature/home/src/commonMain/.../HomeLivingForestCard.kt`
- `feature/progress/src/commonMain/.../LivingForestCard.kt`
- `app/src/main/assets/forest/**` (runtime WebP + manifest)

**Modify**
- `settings.gradle.kts`, `app/build.gradle.kts`
- `core/domain/.../focus/FocusModels.kt` (only if a shared helper is needed; avoid changing the timer)
- `core/data/.../di/DataModule.kt`
- `core/data/.../backup/SqlDelightUserDataManager.kt`
- `core/featureflags/.../Feature.kt`
- `core/navigation/.../AppRoute.kt`, `DefaultDeepLinkResolver.kt` (optional)
- `feature/home/.../HomeScreen.kt`
- `feature/progress/.../ProgressOverviewTab.kt`, `ProgressViewModel.kt`, `ProgressModels.kt`
- `app/src/main/kotlin/.../NudgeyApp.kt`
- `app/src/main/kotlin/.../di/AppModules.kt`
- `core/localization/.../strings.xml` (en/es/hi)
- `feature/focus/...` completion screen/ViewModel (only to pass the optional forest growth)

## 15. Open technical questions

1. Does `duration_ms` always equal actual focused seconds for completed sessions in every engine
   path (timer service, recovery, notification completion)? Confirm with an integration test.
2. Should the projector write `forest_event` for zero-second completed sessions? Yes, to prevent
   repeated processing; they award nothing.
3. Backfill in one transaction or bounded batches? Recommend batches of 500 with a single logical
   backfill transaction/watermark, or one transaction if the expected history is small.
4. Is `ForestState` best derived from SQL on every UI state read, or cached in a repository
   `StateFlow` updated after projection? Recommend a hot `StateFlow` for UI, with DB as truth.
5. Should My Forest load completed trees with stage 5 only, or support stage-at-completion snapshots
   (always fully grown)? Recommend always stage 5 for completed trees; snapshots are unnecessary.
6. Do we need a dedicated `forest_growth_event` table for one-time celebrations across process
   death? V1 can skip; progress is durable and celebration is best-effort.
