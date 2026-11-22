# FEAT-51 — Living Forest progress (implementation plan)

> Canonical docs: [`docs/features/living-forest-progress/`](../features/living-forest-progress/README.md).
> Reference kit: [`docs/Nudgey_Forest_Kit/`](../Nudgey_Forest_Kit/README.md).

## Goal

In the Forest theme, grow one permanent tree from the user's focus work. Growth requires **both**
completed sessions and focused time. A finished tree joins My Forest forever and a new species seed
starts automatically. Home and Progress show the active tree; dedicated Growing Tree and My Forest
screens make the collection explorable.

## Status

- Branch: `feature/living-forest-progress` (created from `development`, which now includes app limits)
- Phase: **implementation in progress** — engine/data + static Forest UI landed
- Backlog: FEAT-51 (new)
- Flags: `LIVING_FOREST` = off, `LIVING_FOREST_WORLD` = off
- No code, DB migration or assets are integrated yet

## Current implementation status

- [x] Engine + host tests (13 tests)
- [x] Schema 9, projector, backfill, flags, export/delete
- [x] Home/Progress static cards
- [x] Growing Tree static screen
- [x] Immersive My Forest Canvas (pan/zoom, culling, LOD, props, pond, lighting, wildlife cutouts)
- [x] My Forest collection + tree detail
- [x] Stage art packaged (30 sprites + 5 LODs + 17 environment assets)
- [ ] Species unlock thresholds / next-tree selection
- [ ] Growth and completion celebrations
- [ ] Forest timeline/settings screens
- [ ] Projector integration tests
- [ ] Full accessibility/performance device pass
- [ ] Signed release/rollout

## Product rules (V1)

- Tree completion: **20 eligible completed sessions + 30,000 focused seconds (500 min)**.
- Stages: 0/0, 2/50m, 5/125m, 10/250m, 15/375m, 20/500m; both gates at every stage.
- Session credit: one per **completed** session with at least 300 focused seconds.
- Time credit: full completed session duration; no break/idle time.
- Abandoned/cancelled sessions: **no credit in V1** (not persisted by the current focus engine).
- Surplus carries into the next tree; one event can complete multiple trees if surplus allows.
- Species rotation: Oak → Pine → Maple → Cherry blossom → Willow → repeat.
- Completed trees are permanent; no death/decay/streak requirement.
- Backfill all completed focus history on first enable; no per-tree celebration for backfill.
- Local-only; no new permissions; no network; Forest-only UI.

See [PRODUCT_SPEC.md](../features/living-forest-progress/PRODUCT_SPEC.md) for the full rules and
examples.

## Work breakdown

### Phase 0 — Planning gate

- [x] Product spec, technical design, design, art, privacy, research docs.
- [x] Growth rules fixture `growth_rules_v1.json`.
- [x] Branch and backlog ID.
- [ ] Product/design approval of thresholds, backfill explainer and Forest-only scope.
- [ ] Performance/asset sign-off on the kit's 384 px art or a production art plan.

### Phase 1 — Pure domain engine

- [ ] Create `core/domain/forest` models: species, stages, thresholds, rules, event, tree, state,
      result, summary.
- [ ] Port/adapt `ForestEngine` from the kit with Nudgey naming and package.
- [ ] Enforce rule invariants, event validation, duplicate/conflict behavior.
- [ ] Implement dual-gate stage resolution, carryover, while-loop tree completion, species rotation,
      totals and planted/completed timestamps.
- [ ] Add `ForestLayout` stable square-spiral placement + spatial index (if the world screen is in
      scope; the collection list does not require it).
- [ ] Unit-test matrix:
  - [ ] every stage just below/at both thresholds;
  - [ ] 20 × 5 min vs 20 × 25 min vs one 8 h session;
  - [ ] 100 × 5 min → one tree + 80 session credits; surplus conservation;
  - [ ] species rotation 5/6/100 trees;
  - [ ] duplicate exact event = no-op; conflicting payload = conflict;
  - [ ] invalid rules/events rejected;
  - [ ] replay determinism and ordering;
  - [ ] 10k layout positions / spatial index.
- [ ] Verify commonMain has no Android/time/DB dependencies.

**Exit:** all engine tests pass; no UI/DB needed.

### Phase 2 — Persistence, projector and backfill

- [ ] Add SQLDelight schema `Forest.sq`:
  - `forest_account`, `forest_event`, `forest_tree`, `forest_rule_snapshot`;
  - account single-row local owner; unique event IDs; indexes; constraints.
- [ ] Add migration `9.sqm` (app limits used `8.sqm`).
- [ ] Implement `SqlDelightForestRepository` + `ForestProjector`:
  - anti-join completed sessions not in `forest_event`;
  - ordered by `completed_at_epoch_ms`, id;
  - insert event + apply engine + insert trees + update account in a transaction;
  - backfill once; `syncFromHistory()`; `applyCompletedSession(id)`;
  - Mutex + error rollback; no reset.
- [ ] Add `ForestRepository` contract and Koin bindings.
- [ ] Add `Feature.LIVING_FOREST` and `Feature.LIVING_FOREST_WORLD` (default off).
- [ ] Update `SqlDelightUserDataManager` export/delete for forest tables.
- [ ] Test:
  - [ ] fresh migration and migration from a 1.0.1/1.0.2 DB;
  - [ ] backfill 0/1/19/20/100 sessions; repeat backfill = no-op;
  - [ ] background/import/sync catch-up;
  - [ ] duplicate/conflict;
  - [ ] transaction failure leaves previous state;
  - [ ] feature-off = no writes;
  - [ ] export/delete all includes forest.

**Exit:** projector is idempotent and the DB is the source of truth.

### Phase 3 — Home and Progress

- [ ] Create `HomeLivingForestCard` in `feature/home` using a small summary model; no `feature/forest`
      dependency if avoidable.
- [ ] Wire `NudgeyApp` to collect a forest summary for Home and Progress.
- [ ] Place the card below check-in/App Limits and above Start Focus in Forest only.
- [ ] Add the Forest version of the Progress Overview card; keep Ocean Tide Garden and other themes
      unchanged.
- [ ] Add seed / growing / just-completed / loading / error states.
- [ ] Add localized strings (en/es/hi) and content descriptions.
- [ ] Test both card placements at 100%/200% text, Forest/Ocean/other themes, flag on/off.

**Exit:** the active tree is visible and tappable without opening the full screen.

### Phase 4 — Growing Tree and completion

- [ ] Add routes `forest/growing` and route guards.
- [ ] Build `GrowingTreeScreen`: scene/portrait, species/stage, six-stage rail, dual counters,
      next-stage hint, Start Focus, My Forest.
- [ ] Add `ForestViewModel` (observe/sync/loading/error).
- [ ] Integrate the focus completion screen:
  - [ ] call `applyCompletedSession(id)` after the focus record commits;
  - [ ] pass `ForestGrowthResult` into the completion UI;
  - [ ] stage-up/tree-complete/multiple/no-growth states;
  - [ ] no celebration on backfill; no re-award on recomposition.
- [ ] Handle background completion / missed celebration / process death.
- [ ] Test each stage, completion, multiple trees, backfill, error.

**Exit:** a real session visibly grows the tree and announcing the result is safe/idempotent.

### Phase 5 — My Forest and assets

- [ ] Copy runtime WebP + manifest into the app assets (not source/previews).
- [ ] Implement lazy `ForestAssetLoader` and shared bitmap cache.
- [ ] Build My Forest collection list/grid first (always available).
- [ ] Build the 2.5D scene behind `LIVING_FOREST_WORLD`:
  - [ ] ground/pond/shadows, root-Y sorting, camera pan/zoom, culling/LOD;
  - [ ] active tree ring, tree tap → detail sheet;
  - [ ] wildlife unlocks/decorations;
  - [ ] reduced-motion static mode.
- [ ] Tree detail sheet.
- [ ] Empty/one/many states; layout stability on new trees.
- [ ] Asset QA: decode, dimensions, anchors, alpha, manifest, memory.

**Exit:** completed trees are browsable; collection works with the world flag off.

### Phase 6 — Performance, accessibility, localization

- [ ] Home card static (no scene clock).
- [ ] Frame-time/memory benchmark: 1/10/100/1000 trees; normal/low-RAM.
- [ ] Stop scene clock on background; respect battery saver.
- [ ] TalkBack: card, stage rail, counters, collection, tree detail, completion.
- [ ] 200% font, RTL, contrast, keyboard/D-pad, reduced motion.
- [ ] en/es/hi copy and pluralization; no baked text.
- [ ] Asset fallback path tested.
- [ ] Run `motionAudit`; add screenshots to `docs/screenshots/ui-inventory`.

**Exit:** release-gate matrix passes on SM-X115 and LM-F100.

### Phase 7 — Rollout

- [ ] Merge to `development`, then `main`.
- [ ] Bump versionCode/name; build signed AAB/APK; install internal track.
- [ ] Enable flags for internal users only; verify backfill on a real existing account.
- [ ] Beta Forest cohort; monitor crash-free rate, forest open, Home scroll, memory.
- [ ] 100% Forest theme; keep kill switch.
- [ ] Update README status, `docs/STATUS.md`, `docs/FLAGS.md`, changelog.

## File map

**Create**

- `core/domain/src/commonMain/kotlin/.../forest/ForestModels.kt`
- `core/domain/src/commonMain/kotlin/.../forest/GrowthRules.kt`
- `core/domain/src/commonMain/kotlin/.../forest/ForestEngine.kt`
- `core/domain/src/commonMain/kotlin/.../forest/ForestLayout.kt`
- `core/domain/src/commonMain/kotlin/.../forest/ForestRepository.kt`
- `core/domain/src/commonTest/kotlin/.../forest/ForestEngineTest.kt`
- `core/data/src/commonMain/kotlin/.../forest/ForestProjector.kt`
- `core/data/src/commonMain/kotlin/.../forest/SqlDelightForestRepository.kt`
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
- `core/data/.../di/DataModule.kt`
- `core/data/.../backup/SqlDelightUserDataManager.kt`
- `core/featureflags/.../Feature.kt`
- `core/navigation/.../AppRoute.kt` (+ optional deep link)
- `feature/home/.../HomeScreen.kt`
- `feature/progress/.../ProgressOverviewTab.kt`, `ProgressViewModel.kt`, `ProgressModels.kt`
- `feature/focus/.../FocusCompletionScreen/ViewModel` (optional forest result)
- `app/.../NudgeyApp.kt`, `app/.../di/AppModules.kt`
- `core/localization/.../strings.xml` (en/es/hi)
- `docs/README.md`, `docs/APP_IMPROVEMENTS_100.md`, `docs/tasks/BACKLOG.md`

## Test plan

| Layer | Cases |
| --- | --- |
| Engine | Stage bounds, dual gate, short/long sessions, carryover, multiple trees, species rotation, duplicates/conflicts, invalid rules, layout determinism |
| DB | Migration 9, backfill sizes, idempotent replay, transaction rollback, export/delete, feature flag off/on |
| UI | Home/Progress cards, seed/growing/just-completed/loading/error, Growing Tree stages, My Forest empty/one/many, tree detail, completion states |
| Accessibility | TalkBack order/labels, progress semantics, collection fallback, 200% text, RTL, reduced motion, keyboard/D-pad, contrast |
| Performance | 1/10/100/1000 trees, frame time, PSS/bitmap memory, cold start, Home scroll, background/resume, battery/thermal |
| Device | SM-X115 + LM-F100; Forest + Ocean; normal/low-RAM; flag off/on; reinstall/backfill |

## Rollout checklist

- [ ] Feature flags default off in code and server config.
- [ ] Signed AAB contains only runtime forest assets.
- [ ] Backfill verified on an existing account with real history.
- [ ] Kill switch verified: off hides UI, stops projection, keeps data.
- [ ] Re-enable catches up without duplicate credit.
- [ ] Play Data Safety/privacy unchanged (local-only) or updated if needed.
- [ ] No new permissions/FGS/alarms.
- [ ] Screenshots/docs updated.

## Risks and mitigations

| Risk | Mitigation |
| --- | --- |
| Backfill produces fewer trees than old session-only levels | One-time explainer; no “loss” language; consider legacy grant only with data |
| 384 px art looks soft on tablets | Art quality gate; production 768–1024 px upgrade if needed |
| Renderer jank/memory | Static Home; collection first; world behind flag; lazy assets; benchmarks |
| Users expect abandoned sessions to count | Document completed-only V1; future terminal-event design |
| Duplicate credit from sync/import | Stable IDs + unique event PK + projector tests |
| Forest data survives deletion | Export/delete tests; explicit DB cleanup |
| Feature feels like a second game | No chores/decay/competition; fixed rules; quiet celebration |

## Effort estimate (planning)

| Phase | Estimate |
| --- | --- |
| 1. Engine + tests | 2–3 days |
| 2. DB/projector/backfill | 3–4 days |
| 3. Home/Progress | 2–3 days |
| 4. Growing Tree + completion | 2–3 days |
| 5. My Forest + assets | 4–6 days |
| 6. Perf/a11y/localization | 3–5 days |
| 7. Release/rollout | 1–2 days |
| **Total** | **~17–26 working days** (map can be deferred to reduce) |

## Open decisions before coding

1. Approve 20 sessions / 500 min and six stages.
2. Approve completed-sessions-only V1 (no abandoned credit).
3. Approve backfill-all-history with no grandfathering.
4. Decide whether My Forest map is V1 or the collection-only fallback is V1.
5. Confirm Home card placement and copy.
6. Confirm art quality: 384 px kit art vs production upgrade.
7. Confirm local-only and no cloud sync for V1.
