# Try Something Instead — The Clearing redesign

Date: 2026-12-04
Status: draft (awaiting approval)
Scope: Activity landing screen (`ActivityLandingScreen`), Forest first, Ocean via theme tokens

## Intent

The "Try something instead" landing is a static catalogue: leaf art, a search
field, one featured card and a horizontal quick-picks rail. It never reflects
what the user has actually tried, and the categories are hidden behind a filter
button.

Turn it into a living clearing: a real explorer crest, a playful energy/time
choice, five category trails with real completion, and a featured quest. Every
game layer is real data (favourites, completed sessions, streak), not invented
XP.

## Goals

- Add a real explorer crest: tried / total, today, activity-day streak.
- Add a mood dial (Low / Medium / High energy) and time tokens that filter the
  catalogue — playful, contextual choices.
- Turn the five categories into always-visible trails with tried/total rings and
  a real "trail complete" badge.
- Upgrade the featured card into a quest card with energy/time badges and a
  tried state; keep quick picks and favourites with the same badges.
- Preserve every existing action, tag, filter, search, favourite, shared
  element and navigation.
- Forest first; Ocean through palette/theme tokens.

## Non-goals

- No XP, currency, levels, loot, streak multipliers or invented progress.
- No changes to the activity catalogue, session/completion logic, detail,
  session or completion screens, or All Activities.
- No new navigation destinations.
- No removal of the search, filter panel, favourites toggle, empty states or
  quick picks.
- No change to the bottom nav.

## Anti-goals

- Badges that do not map to real state.
- A daily quest that rotates randomly or claims completion.
- Hiding activities behind horizontal-scroll-only content.
- Motion that ignores reduced-motion or low-RAM.
- Colour-only completion/selection states.

## Constraints and contracts

- Keep tags: `activity_landing`, `activity_landing_list`, `activity_featured`,
  `activity_card_*`, search/filter/favorite tags, and shared-element art keys.
- Keep `activity_featured` tappable → activity detail (NavigationMotionTest),
  return to `activity_landing`; keep `activity_landing_list` scrollable
  (AccessibilityTargetTest).
- Keep search, category filter panel, favourites toggle
  (`activity_show_saved` / `activity_show_all`), empty states, snackbar errors,
  quick picks and `onOpenAll` → All Activities.
- Real data only:
  - catalogue: 10 activities today (use `catalogue.size`, never a hardcoded
  number), 5 categories, energy, duration, favourites
  - completed sessions: distinct tried IDs, total minutes, completed today,
    activity-day streak (`ActivityStatsCalculator`)
- New strings (6 max): `activity_tried` = "Tried",
  `activity_trails_title` = "Explore trails",
  `activity_energy_prompt` = "Pick your energy",
  `activity_time_prompt` = "How much time?",
  `activity_trail_complete` = "Trail complete",
  `activity_today` = "Today".
  Reuse `activity_energy_*`, `activity_duration_*`, `activity_completed_streak`,
  `activity_featured`, `activity_quick_picks`, `activity_start`,
  `activity_details_energy`, `activity_minutes`, category labels.
- Respect `rememberReduceMotion()` / `LocalNudgeyLowRam`; one ambient.
- 48dp targets, headings, selected/state descriptions, no colour-only state.
- Forest first; Ocean through palette tokens. No changes outside the files in
  the plan.

## Approaches considered

- **A — The Clearing (chosen).** Explorer crest + energy/time choices + category
  trails + quest card. Strong, honest progression with real data.
- **B — Quest Board.** One daily quest card and an activity grid. More literal,
  less scenic.
- **C — Trail Map.** Activities on a winding path. Best art, hidden content and
  accessibility risk.

## Data mapping (real only)

- `triedIds` = distinct `activityId` in completed sessions.
- `totalMinutes` = sum of completed session durations (minutes).
- `completedToday` and `streakDays` = `ActivityStatsCalculator.calculate`.
- Trail progress per category = distinct tried IDs in that category / catalogue
  count in that category (today: Move 4, Create 5, Unwind 2, Learn 2, Connect 2
  per the real catalog; derive at runtime).
- Energy/duration choices filter the visible list (and the featured/quick picks
  derive from it).
- Favourites are unchanged; add a saved count and a one-shot spark on toggle.
- No XP, levels or currency.

## Design

### 1. Explorer crest (hero)

Keep the leaf artwork and the two-line title/subtitle. Add a crest strip under
the subtitle:

- `<tried> / <catalogue.size> Tried` with a real progress ring (`activity_tried`, tag
  `activity_explorer_crest` / `activity_tried_stat`).
- `2` `Streak` (`activity_completed_streak`, tag `activity_streak_stat`).
- `0` `Today` (`activity_today`, tag `activity_today_stat`).
- The ring fills `triedIds.size / catalogue.size`; the values update live when a
  session completes and the user returns.
- At large font the crest stacks; above 1.5x the leaf art is hidden.

### 2. Mood dial and time tokens

A "Set the mood" band:

- `activity_energy_prompt`: one stop per energy **present in the catalogue**
  (`ActivityEnergy.entries` filtered by the catalogue; today Low + Medium, High
  appears automatically when a high-energy activity ships). No dead stops. Each
  stop has an icon and 48dp target; selecting filters the list to that energy;
  selecting again clears. Selected stop glows and
  carries `selected` semantics + a state description. Tags
  `activity_energy_low/medium/high`.
- `activity_time_prompt`: 5 / 10 / 15+ / 30+ chips (`activity_duration_*`),
  single-select, tap-again clears. Tags `activity_time_5/10/15/30`.
- Both are `selectableGroup`s with `Role.RadioButton`, `selected` semantics and
  a live result count using the existing `activity_result_count` plurals.
- New filter state only affects the landing list; All Activities keeps its own.

### 3. Trails (categories)

An always-visible `activity_trails_title` section with five cards:

- Icon, category label, `tried / total`, a progress ring/bar, and a
  `activity_trail_complete` badge when every activity in the category has been
  tried.
- Tap selects that category (filters the list); tap again clears. Selected card
  glows and is marked selected. Tag `activity_trail_<category>`.
- Layout: 2-column grid on narrow (2+2+1), 5 across on wide; no hidden content.
- The existing filter button/panel stays and still selects categories.

### 4. Featured quest

The featured card becomes a quest card:

- Keep the art, title, short description, duration, shared-element key and
  `activity_featured` tag; tap → detail.
- Add energy and duration badges (`activity_details_energy`, `activity_minutes`),
  a real `Tried` badge when the activity is in `triedIds`, and the
  `activity_start` CTA beat.
- A single soft shimmer on the card while motion is allowed; static otherwise.
- No fake daily rotation; it remains the first filtered activity.

### 5. Quick picks and favourites

- Keep the horizontal rail and its cards; add energy/time badges and a real
  `Tried` check.
- Favourite toggle keeps its heart, adds a one-shot spark burst and a saved
  count in the top bar.
- Empty/saved/search states remain as they are.

### 6. Search, filter, All Activities

Unchanged behavior. The energy/time state is landing-only. The filter panel
remains for category selection and the button's active state reflects it.

## Motion, performance and a11y

- One ambient (leaves/fireflies behind the content); crest ring animates to
  progress; energy/time selection slides; favourite spark is one-shot; quest
  shimmer is one-shot/ambient-gated.
- Respect `rememberReduceMotion()` and `LocalNudgeyLowRam`; no per-card infinite
  loops.
- Energy/time chips: 48dp, `selectableGroup`, `Role.RadioButton`, selected
  semantics. Trail cards: selected + tried/total + complete state descriptions.
- Crest is a merged progress node with a content description; stat values are
  label-first.
- Headings on the hero title, trails, quest and quick picks.
- Search field keeps a persistent accessible name (add a content description if
  the placeholder is the only label).
- No colour-only selection/completion (ring + check + text).
- Large font: crest stacks, chips wrap, trails go one column, quest card grows.
- RTL: row order/chevrons mirror; art is decorative.

## Responsive

- Narrow: hero + crest → mood/time → trails (2-column) → quest → quick picks.
- Wide: content capped to an 760dp centered column; trails 5 across; crest
  horizontal. The LazyColumn remains the scroll container.

## File plan and ownership

- `feature/activities/.../ActivityProgress.kt` (new): pure progress model +
  `activityProgressFor(sessions, today)` + category helpers; unit tests.
- `feature/activities/.../ActivityFilters.kt`: optional `energy` filter.
- `feature/activities/.../ActivityDiscoveryViewModels.kt`: landing state fields
  (`energy`, `duration`, `progress`), completed-sessions collector, setters.
- `feature/activities/.../ActivityLandingScreen.kt`: composition.
- `feature/activities/.../ActivityComponents.kt`: new clearing components
  (crest, energy dial, time tokens, trail card, badges); reuse cards.
- `core/localization/.../values/strings.xml`: six strings.
- Tests: `feature/activities/src/commonTest/.../ActivityProgressTest.kt`,
  `ActivityFiltersEnergyTest.kt`; `app/src/androidTest/.../ActivityLandingTest.kt`.
- No changes to All Activities, detail, session or completion screens.

No two agents edit the same file: progress/filters agent owns the two model
files + tests; components agent owns `ActivityComponents.kt`; screen agent owns
`ActivityLandingScreen.kt` + VM state wiring; strings are a small shared edit.

## Verification

- `:app:assembleDebug`
- `:feature:activities:testAndroidHostTest` (new progress/filter tests + existing)
- `:app:testDebugUnitTest`, `:core:designsystem:testAndroidHostTest`
- Instrumented on LM-F100 (`ANDROID_SERIAL=192.168.1.30:5555`):
  `ActivityLandingTest`, `NavigationMotionTest`, `AccessibilityTargetTest`,
  `ActivityFlowTest` (confirm only the two known pre-existing a11y failures).
- Device pass Forest: top, crest, energy/time selection, trails, quest, quick
  picks, favourites, search, filter, empty state, detail and back.
- Ocean pass top + one trail; restore Forest.
- Independent read-only review (pr-reviewer + accessibility-auditor).

## Left to the builder

- Exact crest ring geometry, dial styling, trail card art and badge treatments.
- Whether the saved count goes in the top bar or the crest.
- Trail grid breakpoints and quest shimmer timing.
- Whether "Tried" also appears on the quick-pick cards or only the quest.

## Decisions from the builder check

- The catalogue remains 10 activities; every denominator (crest, trails) is
  derived from `catalogue.size` / per-category counts, never hardcoded. The
  "15" in the draft was illustrative and is removed.
- The energy dial renders only the energies present in the catalogue (today Low
  and Medium). High is not shown while no high-energy activity exists; it
  appears automatically when one ships. No dead filter and no catalogue change.

## Open decisions

- No model or navigation changes beyond the landing state/filter additions; six
  new strings; no XP/currency.
