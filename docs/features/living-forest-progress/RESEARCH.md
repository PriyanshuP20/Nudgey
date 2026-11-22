# Living Forest — Research & Decision Record

This document records what exists today, what the reference kit provides, and why the plan chooses
its approach. It is the “read before coding” context for FEAT-51.

## 1. Existing Nudgey behavior audit

### 1.1 Focus sessions

- `CompletedFocusSession` (`core/domain/.../focus/FocusModels.kt`) stores `id`, `durationMillis`,
  `startedAtEpochMillis`, `completedAtEpochMillis`, `completedEpochDay`.
- `focus_completed_session` is the canonical completed-session table. It uses
  `INSERT OR IGNORE` by ID, so live completion is already idempotent.
- `FocusSessionManager.sync()` completes the session only when the running timer reaches zero and
  writes the completed row. `cancel()` clears the active session without writing a completed row.
- Pauses stop the timer; completion requires the remaining focus duration. `duration_ms` therefore
  represents focused duration, not wall-clock duration, for completed sessions.
- Breaks are stored separately and never count as focus.
- No table or terminal event exists for abandoned sessions. The kit's “credit abandoned focused
  seconds” rule cannot be implemented from current data without changing the focus engine.

**Implication:** V1 credits only completed sessions. This is a deliberate deviation from the kit;
the kit's abandoned-time policy becomes a future extension after a canonical terminal-session
record exists.

### 1.2 Existing progress tree

- `ProgressViewModel` computes `treeLevel` from `gardenProgressFor(totalSessions)`:
  `totalSessions / 20` levels with a 20-session remainder. There is no focused-time gate.
- `ProgressOverviewTab.FocusTreeCard` displays the current session-only tree; Ocean uses the same
  card to open Tide Garden. The tree card is a display projection, not persisted tree data.
- `FocusTreeCard` uses a static sapling image and session counters. The Forest copy is
  “Your Focus Tree”; Ocean copy is Tide Garden.
- `ProfileScreen` has legacy “profile_tree_*” string resources, but no current rendered Focus Tree
  section was found in the profile path. Missions use the 5-stage tree labels for level identity.
- Home currently has ambient fireflies (`ForestHomeGrove`) tied to total sessions, plus the aquarium
  in Ocean. There is no persistent tree collection on Home.

**Implication:** Forest needs a new persistent ledger. The old session-only level can be replaced in
Forest without migrating a persisted entity. Ocean/other themes must remain unchanged.

### 1.3 Data and sync

- The app is local-first with optional focus-session sync (`SyncStore.enqueueFocus`,
  `SyncScheduler`). Forest V1 should not add a backend; it can derive from the same completed
  sessions.
- `SqlDelightUserDataManager` owns JSON export and delete-all. New forest tables must be added to
  both paths.
- Database migrations are numbered `.sqm`; app limits added `8.sqm`, so forest is `9.sqm`.
- The app has a typed feature-flag system (`Feature` enum, default off for new features) and an
  existing server flag provider.

## 2. Reference kit audit

Kit: [`docs/Nudgey_Forest_Kit`](../../Nudgey_Forest_Kit/README.md).

### 2.1 What the kit provides

- Pure Kotlin engine with five species, six stages, dual session/time gates, carryover, species
  rotation and deterministic replay.
- Stable square-spiral layout and a spatial index.
- 30 stage sprites (5 × 6), 5 LODs, environment props, manifest with anchors and origins.
- Android Compose Canvas/bitmap-mesh renderer, camera and wind.
- Storage/sync recommendations, QA checklist and integration notes.
- 20 standalone core checks passed; asset checks passed in the kit environment.

### 2.2 What the kit does not verify

- No Gradle/Android APK build, no device performance/accessibility/iOS build was run in the kit
  environment.
- Art is 384×384 from smaller generated crops; production quality upgrade is recommended.
- The demo persistence is an AtomicFile ledger, not a production DB; Nudgey must implement a
  normalized SQLDelight projection.
- Remote config/cloud sync is proposed, not implemented.
- The kit assumes abandoned-session time credit; Nudgey cannot support that without changing its
  focus engine.

### 2.3 Rules adopted

V1 thresholds are the kit's:

| Stage | Sessions | Focused time |
| --- | ---: | ---: |
| Seed | 0 | 0 |
| Sprout | 2 | 50 min |
| Sapling | 5 | 125 min |
| Young tree | 10 | 250 min |
| Mature tree | 15 | 375 min |
| Fully grown | 20 | 500 min |

Why: the 20-session target matches the existing session-only tree cadence; the time gate prevents
five-minute grinding; the 25-minute average means a steady 25-minute focus habit reaches a tree in
about 20 sessions. Stages at 2/5/10/15/20 provide early, visible wins.

## 3. Decisions

### Decision 1 — Dual gate, not session-only

**Chosen:** both sessions and focused seconds at every stage.

**Rejected:** keep the existing 20-session-only level.

**Reason:** the user explicitly wants duration to matter; session-only allows 20 five-minute sessions
to complete a tree, and one long session to skip consistency. The dual gate is the core of the
feature.

### Decision 2 — Completed sessions only in V1

**Chosen:** session credit for completed sessions ≥ 5 min; time credit for all completed sessions;
no abandoned-session time.

**Rejected:** change the focus engine now to persist abandoned sessions.

**Reason:** the current canonical record only contains completed sessions; adding a terminal-session
table affects the timer, sync, stats, export and tests. The feature can ship correctly without it.
Document the gap and revisit later.

### Decision 3 — Backfill all completed history

**Chosen:** replay completed sessions on first enable/load; idempotent ledger; no per-tree
celebration for backfill.

**Rejected:** start every user at zero when the feature ships.

**Reason:** users have already done the work; resetting would feel punitive. Backfill also makes the
feature useful immediately and keeps focus history as the single source of truth.

### Decision 4 — Forest-only UI, global data

**Chosen:** Home/Progress living forest cards only in Forest; Ocean keeps Tide Garden; other themes
keep the existing card. The forest ledger accumulates regardless of active theme once the flag is on.

**Rejected:** replace all themes' tree visuals with the forest.

**Reason:** Ocean has a distinct Tide Garden identity; the forest is a Forest-theme reward. Keeping
other themes unchanged reduces scope and design risk.

### Decision 5 — Deterministic species rotation

**Chosen:** Oak → Pine → Maple → Cherry → Willow, repeat; no species choice in V1.

**Rejected:** user-selected species or random drops.

**Reason:** deterministic species makes the first tree reliable, avoids choice-state and ordering
complexity, and keeps the collection fair. A future species picker can persist per-tree choice.

### Decision 6 — Local SQLDelight projection, no cloud

**Chosen:** pure engine + forest tables + projector; local-only; no server in V1.

**Rejected:** server-authoritative forest now.

**Reason:** the app already has local focus history and no requirement for cross-device trees. A
server adds auth, ordering, consent, conflict and migration scope. The schema reserves owner/sequence
fields for a later phase.

### Decision 7 — Static Home, immersive dedicated screens

**Chosen:** Home card uses a static stage portrait; the 2.5D scene runs only on Growing Tree/My
Forest.

**Rejected:** live forest scene on Home.

**Reason:** Home already has ambient art and scroll; a continuous scene would add jank/battery cost
and compete with the Start Focus CTA. The kit's renderer is suited to a dedicated viewport.

### Decision 8 — Collection fallback before world map

**Chosen:** My Forest always has a virtualized collection list; the immersive map is gated by
`LIVING_FOREST_WORLD` and can be disabled while art/perf/accessibility are validated.

**Rejected:** map-only in V1.

**Reason:** accessibility and low-end devices need a non-gesture path; it also de-risks the renderer
schedule. The data model does not change when the map turns on.

### Decision 9 — No old-level grandfathering by default

**Chosen:** backfill accurately; explain the dual gate; do not fabricate trees for old session-only
levels.

**Open:** if user research shows trust harm from “demotion” on short-session histories, consider a
one-time legacy grant or a softer migration. Do not decide before data.

**Reason:** the old level was a display projection, not a persisted asset. Fabricating trees would
contradict the growth rule and create permanent credit that later rules cannot explain.

## 4. Alternatives considered

| Alternative | Why not now |
| --- | --- |
| Keep session-only tree and add a separate “forest” page | Two conflicting progress models; the tree still ignores duration |
| Use current `focus_completed_session` directly at render time (no ledger) | Expensive/ambiguous history replay; no durable tree identity; no backfill audit |
| Store a JSON ledger like the kit demo | Not transactional; duplicates/conflicts hard to enforce; no queryable tree list |
| 3D engine / skeletal trees | Heavy for a focus app; 2.5D sprites are enough for V1 |
| One pixel-art tree with scaling instead of six sprites | Cheap but loses authored stage silhouettes; the kit already provides six |
| Daily streak as the growth gate | Conflicts with the no-pressure brand; sessions + time are enough |
| Random species / loot-box style drops | Unfair, hard to test, unnecessary monetization signal |
| Cloud-first forest | Adds auth/ordering/consent/backend work before validating the local feature |

## 5. Open research questions

1. **Device performance:** What are the actual frame times and decoded memory on SM-X115 and LM-F100
   for 1/10/100 trees? The kit has no Android measurements.
2. **Art quality:** Are 384×384 sprites acceptable at the target tablet/phone sizes, or does the
   first release need 768–1024 px replacements?
3. **Backfill UX:** How many existing users would see fewer completed trees than their old
   session-only level? Need a read-only query on anonymized/local test data before deciding on a
   legacy grant.
4. **Abandoned time:** Is there demand for counting abandoned focus time, and can the focus engine
   persist terminal active seconds without destabilizing stats/sync?
5. **Map need:** Does the collection list satisfy the “forest” fantasy, or does the immersive map
   materially improve retention? Prototype both if possible.
6. **Sync:** Do users expect the forest across devices? If yes, design server ordering and consent
   before shipping cross-device.
7. **Rule tuning:** Are 20 sessions / 500 min and the stage thresholds right for the audience? Could
   the first tree be 10/250 and later trees 20/500? Do not tune after release without a rule
   version and a per-tree pin.

## 6. References

- Kit product/growth: `docs/Nudgey_Forest_Kit/docs/01_product_growth.md`
- Kit art: `docs/Nudgey_Forest_Kit/docs/02_art_and_assets.md`
- Kit integration: `docs/Nudgey_Forest_Kit/docs/03_integration.md`
- Kit renderer: `docs/Nudgey_Forest_Kit/docs/04_renderer.md`
- Kit storage/sync: `docs/Nudgey_Forest_Kit/docs/05_storage_sync.md`
- Kit QA: `docs/Nudgey_Forest_Kit/docs/06_qa_release.md`
- Kit engine: `docs/Nudgey_Forest_Kit/shared/src/commonMain/kotlin/com/nudgey/forest/`
- Nudgey focus model: `core/domain/src/commonMain/kotlin/com/littlebridge/nudgey/core/domain/focus/`
- Nudgey focus schema: `core/database/src/commonMain/sqldelight/focus/.../Focus.sq`
- Existing progress tree: `feature/progress/src/commonMain/kotlin/.../ProgressViewModel.kt`,
  `ProgressOverviewTab.kt`
- Existing Home grove: `feature/home/src/commonMain/kotlin/.../HomeGrove.kt`
- Theme system: `docs/THEMING.md`
- Feature flags: `docs/FLAGS.md`
