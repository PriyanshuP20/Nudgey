# Settings — Keeper's Workshop redesign

Date: 2026-12-03
Status: draft (awaiting approval)
Scope: Settings tab, Forest first, Ocean via theme tokens

## Intent

Settings is complete but reads as a static list: a 292dp hero with a mostly
static gear, then six identical glass sections. Nothing responds to the state of
the user's setup, and the only movement is an optional Ocean whirlpool.

Turn Settings into the keeper's workbench: a living orrery that reflects how much
of the grove is tuned, a real keeper crest for the player's streak and today, a
"Tune your grove" capability track, and six rooms with their own identity and
live status. Every game element maps to real state.

## Goals

- Replace the static hero with a living orrery: turning gear, orbiting leaves,
  harmony arc for tuned capabilities, and a real keeper strip.
- Add a real, optional "Tune your grove" track (app limits, notifications,
  DND access, focus goal) with tuned/untuned seals.
- Rebuild the six sections as rooms with distinct headers, live status and
  inline visuals (theme swatches, status lamps, breathing leaf).
- Preserve every row, dialog, action, deep link, tag and wide layout.
- Keep the screen honest: no XP, currency, invented levels, or fake progress.
- Forest first; Ocean works through existing palette/theme tokens.

## Non-goals

- No new settings, permissions, storage, server, or business rules.
- No changes to SettingsViewModel, the DI graph, or the settings data model.
- No removal or collapsing of existing rows. Everything stays visible.
- No new navigation destinations; existing actions keep their destinations.
- Non-Forest/Ocean themes keep their existing bell hero art; they still get the
  harmony chip, tune track, keeper crest and rooms. Only the gear themes
  (Forest, Ocean) get the orrery.
- No changes to the locked bottom nav.
- No XP/levels in Settings: real progression lives in Profile/Missions.

## Anti-goals

- Badges that don't map to a real capability.
- A completion meter that scolds the user for optional choices.
- Hiding settings behind taps to look cleaner.
- Motion that ignores reduced-motion or low-RAM.
- Losing the existing test tags, targets or wide two-column layout.

## Constraints and contracts

- `SettingsUiState` is the only screen state; the hero stats are passed from the
  app root where `focusStats` and `bestStreakDays` already exist.
- Keep these tags: `settings_back`, `settings_appearance`, `settings_focus_mode`,
  `settings_app_limits`, `settings_help`, `settings_haptics`,
  `settings_reduce_motion`, `settings_language`, `settings_goal`,
  `settings_profile_preview`, `settings_wide`, `settings_left_column`,
  `settings_right_column`, `settings_recent_*`, `app_icon_status`,
  `dialog_close`.
- Keep search + recent, `initialRow` deep links, every dialog, auth actions,
  export/import/delete, developer tools, telemetry, language, goal, theme,
  notifications digest, DND, haptics, reduce motion, app limits.
- Keep `AccessibilityPreferencesTest`, `AccessibilityTargetTest` and
  `AdaptiveLayoutTest` green.
- New strings are limited to four: `settings_tune_title`,
  `settings_tuned_count`, `settings_keeper_today`, `settings_tune_goal`.
  Reuse `focus_state_on` / `focus_state_off`, `home_current_streak`,
  `profile_stat_best_streak`, `app_limits_title`, `settings_notifications_title`,
  `settings_dnd_title`, and the existing section labels.

## Approaches considered

- **A — Keeper's Workshop (chosen).** Living orrery + real keeper stats + tune
  track + rooms. Strong identity, honest data, all rows visible.
- **B — Control Deck.** Instrument tiles and sheets. Strong hierarchy, less
  warmth and more sheet plumbing.
- **C — Trail Map.** Rooms on a grove path. Best art, worst accessibility and
  content visibility.

## Data mapping (real only)

- Keeper stats (new parameters from `NudgeyApp`): `streakDays`,
  `sessionsToday`, `bestStreakDays`. Shown in the account room; tap opens Profile.
- Harmony (0..4) from existing state:
  - app limits on (`appLimitsEnabled`)
  - notifications ready (`state.notificationPermissionGranted`)
  - quiet hours available (`dndAccessGranted`)
  - focus goal chosen (`onboardingGoal != null`)
- Account: name/email/avatar/guest/auth from `SettingsUiState`.
- Style: `themeChoice`, goal, language.
- Quiet: `reduceMotion`, `hapticsEnabled`.
- Roots: telemetry consent, export/import/delete.
- No new data sources, no SettingsViewModel changes.

## Design

### 1. Hero orrery

Keep the existing 292dp hero frame and `SettingsHeroGear`, but:

- The gear turns slowly in Forest too (one ambient animation), and a ring of
  small leaf glyphs orbits it. Ocean keeps its whirlpool.
- A **harmony arc** circles the gear: four ticks, `tuned/4` filled, with a soft
  glow on earned ticks. At 0 the arc is a quiet track.
- Under the subtitle: a compact `2 of 4 tuned` chip (`settings_tuned_count`,
  tag `settings_harmony`). It is display-only; the tune track sits directly
  below it.
- Reduced motion / low RAM: gear and orbit frozen, arc static, all values shown.
- Large font: hero height grows, orrery shrinks; above 1.5x the orrery hides and
  the title/harmony chip stack. Nothing overlaps.
- `settings_back` stays.

### 2. Tune your grove

A section directly under the hero:

- Label `settings_tune_title` (tag `settings_tune_track`).
- Four capability chips in a 2x2 grid (one row of four on wide):
  - App limits (`app_limits_title`) → `onAppLimitsClick`, state on/off.
  - Notifications (`settings_notifications_title`) →
    `SettingsDialog.Notifications`, state ready/not.
  - Quiet hours (`settings_dnd_title`) → `SettingsDialog.Dnd`, state
    available/not.
  - Focus goal (`settings_tune_goal`) → `SettingsDialog.Goal`, state set/not.
- Each chip: icon medallion, label, filled seal when tuned, `focus_state_on` /
  `focus_state_off` as the state description. Minimum 48dp; tags
  `settings_tune_limits`, `settings_tune_notifications`, `settings_tune_dnd`,
  `settings_tune_goal`.
- Optional, not a gate: the copy says "tuned", never "incomplete".

### 3. Keeper crest (Account room)

The account section becomes the player crest:

- A larger avatar in a double ring, name and email.
- Three real stats in a row: current streak (`home_current_streak`), today
  (`settings_keeper_today`), best streak (`profile_stat_best_streak`), tags
  `settings_keeper_streak`, `settings_keeper_today`, `settings_keeper_best`.
- Tapping the crest opens Profile, as today (`settings_profile_preview` stays).
- Sign-in / log-out rows and tags unchanged, inside the same room.

### 4. Rooms

Every existing section becomes a `SettingsRoom` card: an icon medallion, a room
title (existing label, heading semantics, tag `settings_room_<id>`), an optional
status strip, then the existing rows and dividers inside one tinted glass
surface. All rows stay visible; nothing collapses.

- **Focus Grounds** (`settings_room_focus`): Focus Mode, Notifications, DND,
  App limits. Status strip: Limits / Alerts / Quiet lamps from real state.
- **Style Glade** (`settings_room_style`): Appearance, goal, language. Inline
  row of theme swatches (current theme highlighted, from `themeChoice`); tapping
  a swatch opens the existing Appearance dialog (no new apply behavior).
- **Quiet Grove** (`settings_room_quiet`): reduce motion and haptics toggles; a
  small breathing leaf preview that only animates when motion is allowed.
- **Roots & Records** (`settings_room_roots`): telemetry, export, delete
  data/account. Import and export-CSV remain search entries and deep-link
  actions exactly as today; the room does not add new rows. Earth-toned header.
- **About the Grove** (`settings_room_about`): help, about, developer (debug
  only), brand footer.
- Room entrance: one-shot fade + 12dp rise, staggered 40ms, when the screen
  first composes; skipped under reduced motion/low RAM.

### 5. Search and deep links

Order (decided): hero → tune track → search/recent → keeper crest → rooms. The
tune track is the hero's action band; search keeps its conventional place above
the rooms. The search field and recent rows are otherwise unchanged, and
`initialRow` handling, all `SettingsSearchEntry` actions and dialog routing are
unchanged.

## Motion, performance and a11y

- One ambient animation for the orrery; one-shot room entrance; one-shot leaf
  spark on toggle change; no per-row infinite animation.
- Respect `rememberReduceMotion()` and `LocalNudgeyLowRam`.
- Room titles are headings; harmony chip and tune chips have state descriptions;
  toggles keep native Switch semantics; touch targets >= 48dp.
- Status lamps use text labels, not colour alone. Contrast: no `textLow` for
  critical state.
- Large font: hero grows/hides orrery, tune chips wrap to one column at 2x,
  room headers wrap, keeper stats wrap.
- RTL: rows and chevrons auto-mirror; orrery is symmetric; tune grid follows
  reading order.

## Responsive

- Narrow: hero → tune grid (2x2) → search/recent → keeper crest → rooms, one
  column.
- Wide: hero and tune track full width; keep the two existing columns
  (`settings_left_column`: Account/Focus/Style; `settings_right_column`:
  Quiet/Roots/About) and the `settings_wide` tag.

## File plan and ownership

- `feature/settings/.../SettingsRooms.kt` (new): room card, tune track/chip,
  keeper stat strip, harmony arc helpers, status lamps, theme swatches.
- `feature/settings/.../SettingsScreen.kt`: hero evolution, stats parameters,
  composition, room wrappers, search unchanged.
- `feature/settings/.../SettingsComponents.kt`: small additions only if shared.
- `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt`: pass
  `streakDays`, `sessionsToday`, `bestStreakDays` to `SettingsScreen`.
- `core/localization/.../values/strings.xml`: four new strings.
- Tests: `app/src/androidTest/.../SettingsWorkshopTest.kt` (harmony, tune chips,
  rooms, keeper stats, goal dialog from the tune chip). Existing tests unchanged.

No two agents edit the same file: components agent owns `SettingsRooms.kt`;
screen agent owns `SettingsScreen.kt`; app agent owns `NudgeyApp.kt` wiring;
strings are shared but two lines each, done first by the model/integration owner.

## Verification

- `:app:assembleDebug`
- `:app:testDebugUnitTest`, `:core:designsystem:testAndroidHostTest`,
  `:feature:settings:testAndroid`
- Instrumented on LM-F100 (`ANDROID_SERIAL=192.168.1.30:5555`):
  `AccessibilityPreferencesTest`, `AccessibilityTargetTest`,
  `AdaptiveLayoutTest`, `SettingsWorkshopTest`.
- Device pass Forest: top, tune chips, each room, search, theme dialog, goal
  dialog, notification/DND dialogs, app limits entry, profile entry, delete
  dialogs; screenshots under `build/ui-verification/settings-redesign/`.
- Ocean pass top + one room, then restore Forest.
- Independent read-only review (pr-reviewer + accessibility-auditor).

## Left to the builder

- Exact orrery glyph geometry, arc thickness, room tints and illustration motifs.
- Whether the keeper strip shows three or four stats (three preferred).
- Tune chip icon choices (Shield/Limits, Bell, Moon, Target).
- Entrance animation values and stagger.

## Decisions from the builder check

- Top-level order is hero → tune track → search/recent → keeper crest → rooms.
- The orrery stays gear-theme only (Forest, Ocean); bell themes keep the bell
  and gain the harmony chip and all data-driven sections.
- Roots keeps exactly its existing rows; import/export-CSV stay search/deep-link
  actions, not new visible rows.

## Open decisions

- None that change the screen shape. The four new strings are fixed above;
  no SettingsViewModel or DI changes.
