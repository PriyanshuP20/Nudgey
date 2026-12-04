# Focus Grove / Tide Garden — living garden redesign

Date: 2026-12-04
Status: draft (awaiting approval)
Scope: the garden dialog opened from Progress, Forest first; Ocean keeps its reef identity

## Intent

The Tide Garden is Ocean-only: Forest's "Your Focus Tree" card opens Profile, the
garden stages are coral/jellyfish/manta/turtle, and Forest has no garden art. The
existing dialog already has a reef hero, fish, progress card and stage list, but
it reads as a one-off scene rather than a living growth journey.

Make one theme-aware garden: a living **Focus Grove** in Forest and the **Tide
Garden** in Ocean, with a hero that visibly grows, a real growth crest, a stage
trail, and the same unlock celebration. Forest first; Ocean keeps its art.

## Goals

- Add the Forest variant: Focus Grove copy, four grove stages at the same real
  thresholds, and a continuously growing procedural grove hero.
- Make Forest's Focus Journey card open the Grove (Profile stays reachable from
  Settings).
- Add a real growth crest: level, current streak, stages unlocked, next stage in
  N sessions.
- Replace the flat stage list with a **growth trail**: a vine/current path with
  four stage nodes, current stage pulsing, completed checks, locked silhouettes,
  and tap-to-detail.
- Keep the existing progress card/next-stage action, stage detail, unlock
  celebration, zero-session state and tabletop split.
- No invented XP/currency: sessions, level, streak and stages are the game.

## Non-goals

- No changes to session/level rules, stage thresholds (0/5/10/20), the garden
  celebration store, or the Progress/Missions data.
- No new navigation destination; the garden stays a full-screen dialog over
  Progress.
- No new raster assets: the Forest grove is procedural Canvas art; Ocean keeps
  its existing reef/fish assets.
- No change to Ocean stage labels/art or the existing thresholds.
- No removal of Profile (Settings still opens it) or any existing tag/action.

## Anti-goals

- Corals/jellyfish in a forest or forest trees in the reef.
- Fake XP or badges that don't map to real sessions/stages.
- A static stage list that ignores the current position.
- Motion that ignores reduced-motion or low-RAM.

## Constraints and contracts

- Real data: `OverviewData.treeLevel`, `treeSessions`, `treeTargetSessions`,
  `currentStreak`. Current level progress is `treeSessions / max(treeTarget, 20)`.
- Stage thresholds stay 0 / 5 / 10 / 20 for both variants, so
  `nextGardenCelebrationThreshold` and `TideGardenCelebrationTest` stay valid.
- Keep tags: `garden_stage_<threshold>`, `garden_stage_art`,
  `garden_stage_close`, `garden_stage_overlay`, `garden_unlock_art`,
  `garden_unlock_celebration`.
- Keep the stage detail overlay, close/back behavior, unlock store semantics,
  zero-session Start Focus, tabletop hinge split, and the `onDismiss` /
  `onStartFocus` callbacks.
- New Forest strings (12): `progress_grove_title` "Focus Grove",
  `progress_grove_subtitle` "Every focused session grows your grove.",
  `progress_grove_stage_seedling_desc`, `_growing_desc`, `_flourishing_desc`,
  `_rooted_desc`, `progress_grove_footer` "Small steps. A living grove.",
  `progress_grove_empty_title` "Your grove is waiting",
  `progress_grove_empty_body` "Complete your first focus session to plant the
  seed.", `progress_grove_new_stage_title` "New grove stage",
  `progress_grove_unlock_body` "%1$s now grows in your Focus Grove.",
  `progress_grove_complete` "Your grove is fully grown."
  Reuse `progress_tree_stage_seedling/growing/flourishing/rooted` for the four
  grove stage labels; reuse all shared garden strings (Level, Stages, Unlocked,
  Locked, sessions to unlock, next, progress, complete, continue, view stage).
- Forest first; Ocean through its existing palette/assets.

## Approaches considered

- **A — Theme-aware living garden (chosen).** Grove in Forest, reef in Ocean,
  shared growth crest/trail/celebration, procedural forest hero.
- **B — Redesign the Tide Garden only.** Ocean-only; Forest still Profile.
- **C — Reskin the reef in Forest colours.** Incoherent metaphor; rejected.

## Design

### 1. Garden variant model

A small `GardenVariant` (Forest Grove / Ocean Reef) owns:
- title/subtitle/footer/empty/new-stage/unlock copy resources,
- four `GardenStage`s (threshold 0/5/10/20, title resource, description resource,
  art kind: procedural tree stage for Forest, `ThemeAssetSlot` for Ocean).
- `nextStage`, `unlocked`, `remaining`, `complete` helpers.
Threshold logic remains shared, so the celebration function/tests are unchanged.

### 2. Living hero

- **Forest `GroveHero`:** a procedural Canvas grove that grows continuously with
  a **within-stage fraction** (0 at the current stage threshold, 1 at the next
  unlock): a trunk/branch system, layered leaf canopy, blossoms at the later
  stages, fireflies and drifting leaves, and a soft light shaft. The tree is the
  continuous growth affordance; the numeric growth ring lives in the progress
  card/crest below, so the hero stays a scene rather than a duplicate gauge.
- **Ocean `ReefHero`:** keep the reef art, medallion cluster, fish school and
  bubbles; add the same growth ring/medallion treatment.
- Both: one ambient loop; reduce-motion/low-RAM freezes the life and keeps all
  values visible.
- Hero art is decorative; the growth ring/medallion carries progress semantics.

### 3. Growth crest

A compact crest under the header:
- `Level N` pill (existing).
- Real `N-day streak` (`OverviewData.currentStreak`; reuse existing streak
  strings or a shared "Day streak" label).
- `X of 4 stages` unlocked.
- The existing progress card directly below the crest owns the next-stage text
  and 48dp action; the crest does not duplicate it.
- Large font stacks; the crest scales without clipping (labels may wrap).

### 4. Growth trail

Replace `GardenStagesList` with a trail inside a glass/earth surface:
- A vine (Forest) or current (Ocean) line behind four stage nodes.
- Nodes: stage art medallion, title, status (`Unlocked`, `N sessions to
  unlock`), a small progress tick, current-stage pulse; completed = check,
  locked = silhouette + lock; next = accent glow.
- The current stage pulses once per ambient loop; only one pulse on screen.
- Tap → the existing stage detail overlay (shared-element art retained, tag
  `garden_stage_<threshold>` stays).
- A header row with `Stages` and the real `X of 4 unlocked` count.
- The current level progress card sits above the trail with sessions/target and
  the next-stage action (existing behavior).

### 5. Unlock celebration and stage detail

- Keep the one-shot `GardenCelebrationStore` behavior and tags.
- Celebration: stage art in a large medallion, a radial bloom/particles, the
  variant's "New stage" copy, and Continue.
- Stage detail: variant art, description, unlock state, progress, Continue;
  shared-element art; close on scrim/48dp button.

### 6. Navigation and theme mapping (decided)

- **FOREST → Focus Grove.** The Focus Journey card opens the Garden.
- **OCEAN / OCEAN_LIGHT → Tide Garden.** Unchanged.
- **LIGHT / DARK / DARK_PLAIN → Profile.** The card keeps opening Profile; those
  themes are not part of this redesign. If the Garden is opened via the GARDEN
  deep link in a neutral theme, it shows the existing Reef variant (least
  invasive; no grove copy/art under a neutral identity).
- `onOpenProfile` stays live for the neutral themes. Profile remains reachable
  from Settings in every theme.
- `GardenVariant` selection is a three-way theme branch; Forest is the only
  theme that renders the Grove.

## Motion and performance

- One ambient loop (hero life / current pulse); the trail pulse derives from the
  same phase.
- Growth ring animates to the fraction; celebration is a one-shot enter.
- Procedural grove: static geometry is remembered per stage/theme; only draw
  phase reads animate (no per-frame recomposition); bounded Canvas allocations.
- Reduce motion / low RAM: frozen hero, static trail, values unchanged.

## Accessibility

- Growth crest is one merged progress/stat summary, label-first.
- Trail nodes: 48dp, `stateDescription` with unlocked/remaining/current,
  progress semantics on the ring, headings on sections.
- Celebration and detail announce via normal content; close is 48dp.
- No colour-only state: check/lock/ring/text.
- Large font: header/crest stack, trail nodes grow, hero shrinks; contrast uses
  textHigh/textMid, not faint tokens for state.

## Responsive

- Phone: header → hero → crest/progress → trail → footer.
- Tabletop: keep the existing two-scroll split (hero/progress top, trail
  bottom), with the hinge spacer.
- Wide: content capped to a centered column; the hero art stays within it.

## File plan and ownership

- `feature/progress/.../GardenVariant.kt` (new): variant/copy/stage model,
  thresholds, helpers; unit tests.
- `feature/progress/.../TideGardenScreen.kt`: variant branch, GroveHero,
  growth crest, trail, celebration/detail updates, tabletop.
- `feature/progress/.../ProgressOverviewTab.kt`: Forest card → garden.
- `core/localization/.../values/strings.xml`: 12 Forest strings.
- Tests: `GardenVariantTest` (commonTest) + `GardenGroveTest` (androidTest)
  opening the garden from Progress in Forest and checking the title/crest/trail
  tags, stage detail, and the Unlocked/Locked state; keep
  `TideGardenCelebrationTest`.
- No changes to session/level logic, Progress data, Ocean assets or other
  screens.

## Verification

- `:app:assembleDebug`
- `:feature:progress:testAndroid` (variant + celebration tests)
- `:app:testDebugUnitTest`, `:core:designsystem:testAndroidHostTest`
- Instrumented on LM-F100 (`ANDROID_SERIAL=192.168.1.30:5555`):
  `GardenGroveTest`, `NavigationMotionTest`, `AccessibilityTargetTest` (known
  pre-existing failures only), `ActivityFlowTest` unaffected.
- Device pass Forest: open from Progress, hero growth, crest, trail, stage
  detail, celebration if reachable, zero-session state if possible; Ocean pass
  title/hero/trail; restore Forest.
- Independent read-only review (pr-reviewer + accessibility-auditor).

## Left to the builder

- Exact procedural tree geometry, canopy/blossom density, firefly counts and
  growth mapping.
- Trail curvature, node spacing, and the crest layout.
- Celebration particle treatment and copy hierarchy.
- Exact Forest stage description wording within the 12-string budget.

## Open decisions

- No threshold, navigation or data-rule changes; 12 new Forest strings
  (including `progress_grove_complete`); Forest art is procedural, Ocean and
  neutral deep links keep the Reef assets.
- Theme mapping: only FOREST gets the Grove; OCEAN/OCEAN_LIGHT the Reef;
  LIGHT/DARK/DARK_PLAIN keep Profile on the card and the Reef on a deep link.
