# 00 — Project Audit

Audit date: 22 November 2026. Branch: `feature/living-forest-progress`, based on `development`
after the App Limits merge. This audit is the integration baseline, not a greenfield design.

## 1. Module structure

- `core/domain` — pure domain models and engines (`focus`, `activity`, `progress`, `appgate`,
  `forest`).
- `core/data` — SQLDelight repositories, projectors and sync (`focus`, `activity`, `forest`, `sync`,
  `backup`).
- `core/database` — shared `FocusDatabase` with SQLDelight `.sq` schema and numbered `.sqm`
  migrations (current migration: `9.sqm`, forest).
- `core/designsystem` — theme tokens, typography, glass, motion, tree labels.
- `core/navigation` — typed `AppRoute` destinations.
- `core/featureflags` — typed `Feature` registry and server-driven flags.
- `core/notification`, `core/network`, `core/localization`, `core/common`.
- Feature modules: `feature/home`, `feature/focus`, `feature/progress`, `feature/settings`,
  `feature/missions`, `feature/notifications`, `feature/activities`, `feature/appgate`,
  `feature/forest`.
- `app` — Android shell, DI, routes, services, release assets.
- `backend` — Ktor API; `website` — public site and admin config UI.
- iOS — shared KMP targets exist; there is no runnable iOS app shell in this repository.

## 2. Focus lifecycle and session source

- `FocusSessionManager` owns the active session, pause/resume, monotonic anchor, process recovery
  and one-shot completion.
- A session is written to `focus_completed_session` only when the timer reaches zero. The insert is
  idempotent by session ID (`INSERT OR IGNORE`). `cancel()` clears the active row without a
  completed record.
- `CompletedFocusSession` carries `id`, `durationMillis`, `startedAt`, `completedAt`, `epochDay`.
- Pauses stop the timer; completion requires the remaining focus duration. `durationMillis` is the
  focused duration for completed sessions; breaks are a separate table and never count.
- `FocusRepositoryImpl.completeSession` writes the row, clears the active row, enqueues a
  `FOCUS_SESSION_COMPLETED` outbox operation and requests sync.
- Existing `focus_completed_session` has no abandoned-session record. The forest V1 therefore
  credits completed sessions only; abandoned-time credit is a documented follow-up.

## 3. Existing progress and tree surfaces

- `ProgressViewModel` derives a display-only Focus Tree level from `totalSessions / 20`; there is no
  time gate and no persisted tree record.
- `ProgressOverviewTab.FocusTreeCard` is a static card with a sapling asset. Ocean routes the same
  card to Tide Garden.
- `ProfileScreen` has legacy `profile_tree_*` strings but no current rendered living-tree section.
- Home has ambient fireflies (`ForestHomeGrove`) tied to session count; there is no persistent tree
  card before this feature.
- Missions use five generic tree-stage labels for level identity; those labels are unrelated to the
  six authored tree stages.

## 4. Persistence, export and sync

- `FocusDatabase` is the single shared SQLDelight database; migrations are numbered; no destructive
  recreation.
- `SqlDelightUserDataManager` owns JSON/CSV export and delete-all.
- `SyncStore` queues focus, activity, mission, profile and preferences operations. `SyncCoordinator`
  backfills local history once, pushes the outbox, pulls the feed and syncs announcements.
- Focus sync sends `sessionId`, timestamps, timezone, `durationSeconds` and `completedEpochDay`.
- There is no server forest endpoint, no forest outbox type and no server-authoritative forest
  ordering. V1 is local-only.
- Guest/authenticated mode is handled by the existing auth/token layer; forest V1 uses one local
  `owner_id = "local"` and does not merge across accounts.

## 5. Feature flags, config and admin

- `Feature` is a typed enum with safe defaults; new flags are default-off.
- Server config supports revisions, draft/preview/publish/rollback/audit through
  `AdminConfigRoutes` and `AdminConfigService`; the website has an admin dashboard.
- Forest rules are currently pinned in code (`GrowthRules.V1`); the flags `LIVING_FOREST` and
  `LIVING_FOREST_WORLD` are registered but no forest config keys are in the admin registry.
- **Conflict:** the supplied specification asks for remotely configurable thresholds and species
  unlocks. The existing config platform can host them, but the backend/admin contract is not wired
  yet.

## 6. Assets and art kit

- `docs/Nudgey_Forest_Kit` contains 30 tree-stage PNG/WebP images, five LODs, 17 environment PNGs,
  a manifest, a pure engine, a Compose renderer prototype, scripts and QA artifacts.
- The kit is a **reference project**, not an integrated build. Its own README states that Android
  build/performance/accessibility were not verified in the kit environment.
- The runtime images are 384×384 crops from generated sources; the spec's 1024/512/256 targets are
  not met by the source. There are no separate trunk/canopy layers, no rigged branches and no
  multi-frame wildlife sheets. Wind is a root-pinned whole-sprite approximation.
- The kit's 30 stage sprites and environment props are now packaged in
  `feature/forest/src/commonMain/composeResources/drawable`; only runtime files ship.
- Provenance/rights still require organizational approval before Play release.

## 7. Design system and navigation

- Existing Forest/Ocean themes, glass components, motion tokens, typography, haptics and reduced
  motion are reusable and used.
- Forest labels use `core/designsystem/forest/ForestLabels.kt`; strings are in `core/localization`
  (en/es/hi).
- Full-screen routes follow App Limits: `AppRoute`, NavHost composable, route guard, navigation
  exclusion and back handling. No bottom-nav tab was added.
- The new Home/Progress cards are slots from `NudgeyApp`; the feature module does not own the Home
  layout.

## 8. Tests and platform boundaries

- Existing test culture: host tests per core module, Android instrumentation tests in `app`,
  MotionAudit, UI and theme tests.
- Added: 13 forest engine tests, 4 renderer/camera tests; app/AndroidTest builds pass.
- Pending: projector/database integration tests, backfill idempotency on real migrations,
  accessibility/200%/RTL, rendering visual regressions and performance benchmarks.
- Shared code must stay free of Android classes. The feature module compiles for
  `iosSimulatorArm64`; no iOS shell consumes it yet.

## 9. Reusable vs new

| Reusable | Replaced / not reused |
| --- | --- |
| Focus session lifecycle and completed-session rows | Kit's AtomicFile demo ledger |
| SQLDelight + migration mechanism | Kit's local JSON/TSV codec |
| Theme, glass, typography, motion | Kit's demo Activity/navigation |
| Feature flags and config platform | Server forest contract (not present) |
| Sync outbox architecture | Kit's cloud proposal (not implemented) |
| Home/Progress slots and route pattern | Session-only Focus Tree card in Forest |

## 10. Missing components and risks

1. **Abandoned focus events** — no canonical row; V1 excludes abandoned time. Changing this affects
   timer, stats, sync and export.
2. **Species choice/unlocks** — specification asks for thresholds and next-tree selection; current
   engine is deterministic and has no persisted active/next species.
3. **Backend/admin** — no forest endpoint/config keys; this is a separate service + admin release.
4. **Art quality** — 384 px composites; no layered growth or frame-animated wildlife. High-res
   authored art is an external asset dependency.
5. **Performance** — only a 5-tree device visual pass; 1k/10k, memory, thermal and battery are not
   measured.
6. **iOS** — shared compile passes; no runnable shell or iOS renderer.
7. **Migration** — one real device migrated 8→9 and backfilled; full rollback/export/delete and
   large-history tests remain.
8. **One-time celebrations** — no consumed-event table; current UI updates state but does not show
   a stage/completion celebration.
9. **World mechanics** — no terrain chunks, bridges, streams/waterfalls, procedural collision or
   cross-device world seed; the Canvas uses a stable layout and culling.

## 11. Audit conclusion

The existing app provides the correct foundation: focus sessions, SQLDelight migrations, feature
flags, design tokens, navigation and test infrastructure. The delivered forest reuses those rather
than copying the kit's demo. The first integrated slice is functional and visually real, but the
specification extends beyond this slice into species selection, celebrations, backend/admin, richer
art and large-scale performance. Those gaps are tracked in `21_KNOWN_LIMITATIONS.md`.
