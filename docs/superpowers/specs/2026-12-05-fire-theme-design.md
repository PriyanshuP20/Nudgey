# Ember / Fire theme — design

**Date:** 2026-12-05
**Status:** draft (awaiting approval)
**Branch:** `feature/fire_theme`
**Scope:** one new dark identity across the whole app; Android is the verification target, shared KMP code stays cross-platform.

## Intent

Add a first-class **Ember** theme (the Fire identity) to Nudgey: deep volcanic
surfaces, molten-orange to amber light, drifting embers, and restrained
golden highlights. It must feel like a premium wellness app with a subtle
gaming atmosphere — not a red/orange recolor of Forest.

The existing theme engine already gives every theme colour, copy and art. The
work is therefore the identity: a new palette and Material scheme, a generated
Fire art pack, a Fire ambient field, Fire identity branches where the app is
currently Forest/Ocean-only, and onboarding/garden/notification integration.
Existing themes must keep their current appearance and behaviour.

Display name: **Ember** (`ThemeId.FIRE`, stored value `"FIRE"`). The identity is
called “Fire” in this document; the picker shows “Ember”.

## Goals

1. Add `ThemeId.FIRE` / `ThemeChoice.FIRE` as a live-switchable, persisted,
   first-class theme with a Material 3 scheme and the extended `NudgeyPalette`.
2. Deliver a Fire identity at every application surface: Home, Focus, Today,
   Activities (landing, all, detail, session, completion), Missions, Progress
   (overview, goals, streak, garden), App Limits, Notifications, Settings,
   Profile, auth, online/offline/empty/loading/error/success states, dialogs,
   sheets, snackbars, the splash and onboarding.
3. Replace every art slot for Fire so no screen falls back to Forest artwork:
   all 33 `ThemeAssetSlot`s, the first-session backdrop and the three
   value-proposition pages.
4. Add the signature Fire layer: one shared ember field (slow radial glow +
   drifting embers), a flame motif, molten action gradients and a short
   ember-to-gold celebration on existing completion surfaces. No new reward
   mechanics.
5. Make the theme picker show a distinctive Ember tile and apply the theme
   immediately without a restart.
6. Preserve Forest, Ocean, Ocean Light, Simple Light, Charcoal, Plain Dark and
   System exactly as they are (colours, copy, art, motion).
7. Verify on a physical device with real screenshots; run unit, UI, lint,
   colour-lint and build checks.

## Non-goals

- **No Fire Light / light variant.** The architecture supports light
  identities (Ocean Light), but the Fire palette is a dark identity. “System”
  remains the light-aware choice.
- No new launcher icon alias. The Appearance dialog keeps Classic/Ocean icons;
  selecting Ember does not change the launcher icon.
- No new XP, currency, streak, mission or garden-threshold mechanics.
- No changes to existing themes’ palettes, copy, artwork, ambient fields,
  typography, navigation or reward logic.
- No new backend, database, analytics or feature-flag work.
- No iOS-only UI work; shared Compose code is the delivery vehicle.
- No new particle library or continuously animated cards.

## Anti-goals

- A generic red/orange reskin, pure-red dominance, Halloween/lava-lamp kitsch
  or green Forest saplings/leaves on volcanic surfaces.
- Ocean bubbles/fish, Forest fireflies/leaves, or neutral grayscale art under
  the Fire palette.
- White body text on orange fills (low contrast), or gold used for everything
  until nothing reads as important.
- Per-frame recomposition, many simultaneous infinite transitions, or
  animation that ignores reduced motion / low-RAM.
- Theme selection that requires a restart, or a Fire palette that leaks into
  other themes.

## Repository facts

- Themes are immutable bundles resolved from `ThemeChoice`:
  `NudgeyThemeBundle(id, isDark, Material ColorScheme, NudgeyPalette, NudgeyThemeCopy)`.
  `AppTheme(choice)` provides the bundle and Material scheme; switching is
  live and persisted through `ThemeStore` (`ThemeController`).
- `ThemeChoice` is persisted by `name`; `fromStored` migrates legacy values and
  defaults unknown values to Forest. The picker iterates
  `ThemeChoice.entries.chunked(2)`.
- Art is resolved from `ThemeAssetSlot` through `themeDrawable` /
  `themePainter` / `themePainterOrNull`; screens pass their bundled Forest
  drawable as the fallback. Missing slots therefore show Forest art.
- Backdrops resolve through `themedBackdrop`: Forest artwork, Ocean artwork,
  and palette gradients for the other themes.
- Identity-specific visual branches currently exist in `HomeScreen`
  (`LeafAccent`), `FocusScreen` (ring fish/leaf), `ProgressCanopy` (canopy vs
  reef), `MissionsHeroScene` (grove vs water), `TideGardenScreen` (grove vs
  reef), `SplashScreen`, `ValuePropositionScreen` / goal step / first session,
  and the theme picker mini-preview.
- `nudgeySemanticColors()` maps identity hues (green/teal/gold/purple/blue) for
  Forest, Ocean and neutral themes; Fire needs explicit mappings.
- Ambient fields are one-canvas components: `OceanAmbientBubbles`,
  `ForestAmbientFireflies`, composed by `NudgeyAmbientField`; both freeze their
  phase under reduced motion or `LocalNudgeyLowRam`.
- `NudgeyMotion.Ambient` owns ambient durations; `rememberReduceMotion()` and
  `LocalNudgeyLowRam` are the performance gates.
- System bars and window backgrounds are resolved per `ThemeId` in
  `MainActivity`; `values/colors.xml` + `values/themes.xml` (and `-v31`) hold
  the launch-window colours. Onboarding currently forces dark status-bar icons.
- Ocean is the precedent for a full identity: generated art
  (`scripts/generate_ocean_art.py`), a custom ambient field, onboarding art,
  garden art, copy and notification layouts. Ocean’s art is ~5.7 MB.
- CI runs `:app:testDebugUnitTest`, `testAndroidHostTest`, `:app:lintDebug`,
  `scripts/check_ui_colors.py`, and the repository requires physical-device
  screenshot verification under `build/ui-verification/`.

## Visual brief (source of truth)

No pixel mockup exists in the repository. The source of truth is the product
brief that commissioned this work, distilled here so a builder who was not in
the conversation can judge the result:

- **Feeling:** warm but sophisticated, energetic but calming, bold but
  readable, gamified but not childish, premium rather than decorative.
- **Signature:** deep volcanic darkness illuminated by amber and molten-orange
  light. Backgrounds read as charcoal and volcanic stone; elevated cards carry
  warm undertones; text stays highly readable; pure red is avoided; the
  brightest orange/gold is reserved for important actions and achievements.
- **Light language:** deep burgundy→burnt-orange and orange→golden-amber
  gradients, subtle radial illumination, warm edge lighting, soft animated
  gradients, occasional flame-inspired illustration. Embers are sparse, not a
  particle curtain.
- **Components:** primary actions use the warm gradient and may glow; cards are
  dark volcanic surfaces with subtle warm borders and layered elevation; nav is
  dark translucent with a warm active indicator; chips are muted when inactive
  and amber when selected; progress uses amber/orange fills and gold milestones;
  dialogs/sheets are deep warm surfaces with refined dividers and typography.
- **Restraint:** no particles on every component, no effects over text, no
  expensive particle systems, no per-frame recomposition of large sections.

**Acceptance imagery:** the device screenshot pass judges each captured screen
against the criteria above plus the palette/contrast table. Pass means: correct
Fire palette, no Forest/Ocean art or ornament, readable text, one restrained
atmosphere layer, and no functional regression. Failures are listed with the
screen and corrected in bounded cycles. “Compare to the brief” means this
section, not an external image.

## Approaches considered

- **A — Full Ocean-parity generated pack.** ~5–7 MB of generated art for every
  slot plus a full onboarding pack. Highest coverage, but largest APK and the
  greatest risk of reading as a recolored Ocean; slowest iteration.
- **B — Procedural-only identity.** No PNG pack; everything drawn in Compose.
  Tiny APK, but ~33 bespoke slot illustrations are unrealistic, and the
  resource-backed `themePainter` contract would have to change across screens;
  missing slots would still fall back to Forest art.
- **C — Lean generated pack + procedural signature (chosen).** A deterministic
  generator supplies compact Fire art for every slot (no Forest fallback),
  while the signature atmosphere — molten backdrop, radial glow, drifting
  embers, action gradients and completion glow — is procedural and shared.
  This keeps the identity coherent, the APK bounded, and the motion
  lightweight.

## Design

### 1. Identity and model

- `ThemeId`: add `FIRE` (after `FOREST`), `isFire` helper.
- `ThemeChoice`: add `FIRE` after `FOREST` so the picker groups identities;
  `resolve(SYSTEM)` stays `LIGHT`/`DARK_PLAIN`; `FIRE` always resolves to
  `ThemeId.FIRE`; `fromStored` accepts `"FIRE"` and `"EMBER"`.
- `NudgeyThemeBundles.FIRE`: `isDark = true`, `FireColorScheme`,
  `FIRE_PALETTE`, `FIRE_COPY`.
- Extend `NudgeyPalette` with two defaulted tokens so components do not need
  Fire branches:
  - `success: Color = accent` — Fire `#A6D98C`; existing themes unchanged.
  - `actionGradient: List<Color> = listOf(accent, accent)` — Fire
    `[#FF7138, #FFAA52]`; existing themes keep their current solid primary
    action look.
- **Action-gradient contract.** The token applies only where a primary action
  currently paints a *solid* accent: `SettingsDialogAction` (primary),
  Login's `ContinueButton` and Google-link confirm, the value-proposition CTA,
  the goal-step Continue, and the first-session Start button. Buttons that
  already paint `Brush.horizontalGradient(accent, accentSecondary)`
  (`StartFocusButton`, `MissionPrimaryButton`) keep that exact brush and are
  not switched to the token, so Forest/Ocean gradients are not flattened.
  Destructive actions keep `danger`, not the action gradient. Existing themes
  see a one-stop gradient equal to their solid accent; Fire sees molten
  orange→amber.
- No separate theme engine or parallel token system.

### 2. Palette and Material scheme

Base tokens from the brief:

| Token | Value |
|---|---|
| Background | `#140D0B` |
| Secondary background / surface | `#21120F` |
| Elevated surface | `#2B1914` |
| Primary accent | `#FF7138` |
| Secondary accent | `#FFAA52` |
| Highlight / gold | `#FFD18A` |
| Deep ember | `#B93824` |
| Primary text | `#FFF4EA` |
| Secondary text | `#BDA99D` |
| Divider / outline | `#493027` |
| Success | `#A6D98C` |

Adapted semantic values (contrast-checked against `#140D0B`):

| Token | Value | Notes |
|---|---|---|
| `accent` | `#FF7138` | primary action / progress |
| `accentInk` | `#FFD18A` | small icons/text on dark surfaces |
| `onAccent` | `#1C0B04` | ink on orange/amber fills (6.98:1+) |
| `accentGlow` | `#FF8A4C` | halos, focus ring glow |
| `danger` | `#FF8A72` | readable error text (7.53:1); deep ember is for containers/gradients |
| `onDanger` | `#1C0B04` | |
| `accentSecondary` | `#FFAA52` | gradients, rings, secondary progress |
| `accentTertiary` | `#FFD18A` | milestones, achievements, gold highlights |
| `success` | `#A6D98C` | success states (11.83:1) |
| `textHigh` | `#FFF4EA` | 17.75:1 |
| `textMid` | `#BDA99D` | 8.54:1 |
| `textLow` | `#A99182` | 6.46:1 |
| `textFaint` | `#957D6F` | 4.98:1; floor for non-essential text |
| `glassTintTop` | `#F22B1914` | warm volcanic glass |
| `glassTintBottom` | `#EE1A0F0C` | |
| `glassBorderTop` | `#FFD9B8` @ 20% | warm edge light |
| `glassBorderBottom` | `#FF7138` @ 7% | |
| `glassSheen` | `#FFE3C4` @ 7% | |
| `glassOverlaySolid` | `#F21A0F0C` | dialogs/sheets |
| `screenOverlayTop/Mid/Bottom` | `#8A140D0B` / `#B31C100C` / `#E6120A08` | artwork scrims |
| `backdropGradient` | `#140D0B`, `#1B0F0B`, `#2A150E` | gradient screens |
| Nav bar top/bottom/mid | `#D92A1712` / `#EE160C09` / `#E320120E` | |
| Nav active icon/label/border | `#FFD18A` / `#FFE9C9` / `#FF7138` | |
| Nav active fill top/bottom | `#F0421C10` / `#F52A1008` | |
| Nav inactive icon/label | `#A98F80` / `#C9B3A3` | |
| Nav badge / glow | `#FFAA52` / `#FF7138` | |

Material `FireColorScheme` (`darkColorScheme`): primary `#FF7138`
(onPrimary `#1C0B04`), primaryContainer `#4A1F10`
(onPrimaryContainer `#FFD9C2`); secondary `#FFAA52`
(onSecondary `#1C0B04`), secondaryContainer `#4A2A12`;
tertiary `#FFD18A` (onTertiary `#1C0B04`), tertiaryContainer `#4A3616`;
background `#140D0B` / onBackground `#FFF4EA`; surface `#21120F` /
onSurface `#FFF4EA`; surfaceVariant `#2B1914` / onSurfaceVariant
`#BDA99D`; surfaceDim `#140D0B`, surfaceBright `#3A241C`;
surfaceContainerLowest `#0E0806`, Low `#1A0F0C`, Container `#21120F`,
High `#2B1914`, Highest `#352019`; inverseSurface `#FFF4EA`,
inverseOnSurface `#21120F`, inversePrimary `#B93824`; **error `#FF8A72`**
(onError `#1C0B04`, errorContainer `#5A1F15`, onErrorContainer `#FFDAD2`);
outline `#493027`, outlineVariant `#35221B`. Material `error` follows the
readable `danger` token because `LoginScreen` renders error copy and borders
from `colorScheme.error`; the deep ember `#B93824` stays a container,
inverse-primary and gradient-stop value. This is the brief's contrast
requirement overriding the raw deep-ember row, not an oversight.

`NudgeySemanticColors` for Fire: `lime = accent`, `green = success`,
`teal = accentSecondary`, `gold = accentTertiary`, `purple = accent`,
`blue = accentSecondary`, `coral = danger`.

### 3. Copy

`FIRE_COPY` in `NudgeyThemeCopy` (English; `es`, `hi` translated in the same
change):

- `theme_fire` = “Ember”
- Focus journey: “Your Ember Path” / “Keep focusing to stoke your ember and
  unlock new stages.”
- Ambient: “Show drifting embers and a slow molten glow.”
- Break: “EMBER PAUSE” / “Let the ember settle” / “Rest by the fire” /
  “Step away and let the heat fade.”

Garden strings (16 new, reuse all shared garden labels):

- `progress_ember_title` “Ember Garden”
- `progress_ember_subtitle` “Every focused session feeds your fire.”
- `progress_ember_footer` “Small steps. A steady flame.”
- `progress_ember_empty_title` “Your ember is waiting”
- `progress_ember_empty_body` “Complete your first focus session to spark it.”
- `progress_ember_new_stage_title` “New ember stage”
- `progress_ember_unlock_body` “%1$s now burns in your Ember Garden.”
- `progress_ember_complete` “Your fire is fully kindled.”
- Stage names: “First Spark”, “Steady Flame”, “Bright Blaze”,
  “Everlasting Ember” (`0/5/10/20` sessions, unchanged thresholds) with one
  description each.
- Mission level-stage labels for Fire reuse the Ember stage names.

### 4. Art

A deterministic `scripts/generate_fire_art.py` (same pattern as
`generate_ocean_art.py`) produces:

- `core/designsystem/src/commonMain/composeResources/drawable/fire_*.png` for
  all 33 `ThemeAssetSlot`s.
- `first_session_fire.png` for `firstSessionArtPainter`.
- `app/src/main/res/drawable-nodpi/nudgey_value_prop_fire_1..3.png` for the
  onboarding pager.
- Android notification art: `fire_ic_focus_notification`,
  `fire_ic_notification_ember` (timer), four state artworks
  (`fire_notif_art_active`, `_paused`, `_break`, `_completed`) and Fire
  collapsed/expanded layouts/backgrounds (see §7).
- Logo: an ember flame mark (not text).

**Art direction.** Basalt/charcoal darkness with one warm light source;
molten-orange to amber gradients; gold only for focal highlights; ember
sparks; warm rim light; soft vignette; dark negative space where live UI sits.
Activity slots use distinct lifestyle silhouettes lit by firelight (walk,
read, music, stretch), not ocean creatures or forest leaves. Sapling slots
become an “ember sprout” that brightens by stage. Garden slots become ember
garden stages (spark, flame, blaze, everlasting ember). No baked text, dots or
CTA chrome in onboarding pages.

**Budget.** Target ≤ 4.5 MB total new assets; hard ceiling 5 MB. This includes
the 33 slots, three onboarding pages, first-session art and four notification
state artworks. Prefer smaller dimensions and optimized PNG/JPEG over Ocean’s
5.7 MB pack. Report the actual delta.

**Coverage contract.** Every `ThemeAssetSlot` resolves to a Fire drawable; a
unit test asserts the Fire map covers `ThemeAssetSlot.entries` so a future
slot cannot silently fall back to Forest.

### 5. Ambient signature

New `core/designsystem/component/FireAmbientEmbers.kt`:

- Early-returns unless `nudgeyTheme().id.isFire`.
- One Canvas: a very low-alpha radial glow near the top and ~14–16 embers
  rising on individual phases with gentle lateral drift and twinkle.
- One infinite transition (`NudgeyMotion.Ambient.Embers`, ~18 s); the phase is
  read only inside the draw pass, so no per-frame recomposition.
- Reduced motion or low RAM skips the transition and draws a stable phase.
- `testTag("theme_ambient_embers")`, decorative only, never consumes input.
- Added to `NudgeyAmbientField` and the splash. One field per screen maximum.

A reusable `FireCelebration` glow (one-shot radial bloom + a few embers,
~900 ms, static under reduced motion) is used only on existing focus and
mission completion surfaces — not on every card. Palette mapping gives XP,
badges, streak and milestone components their gold/amber emphasis without
inventing mechanics.

### 6. Backdrops, motifs and identity branches

- `themedBackdrop` for Fire returns the palette gradient; the ember field adds
  the atmosphere. Full-bleed artwork remains for Forest/Ocean.
- `themeMotif(forest, ocean)` returns a flame glyph for Fire (no call-site
  churn); neutral keeps its ring.
- Add explicit Fire branches where the app currently draws Forest/Ocean-only
  ornament:
  - `HomeScreen.LeafAccent` → flame accent.
  - `FocusScreen` timer ring → ember trail (no fish/leaf).
  - `ProgressCanopy` → rising embers instead of falling leaves.
  - `MissionsHeroScene` → ember field / basalt ground instead of grove field.
  - `TideGardenScreen` → Ember variant motion (ember rise, not reef sway).
  - `SplashScreen` → Fire gradient + embers.
  - `SettingsScreen` uses the gear hero for Fire.
- Forest/Ocean/neutral branches stay as they are.

### 7. Onboarding, first session, notifications and system chrome

- **Value-proposition pager:** three dark Fire pages; no baked dots/CTA/status
  chrome. Live chrome uses the Fire palette. Fire always shows live dots and
  the side arrows (verify contrast on the dark art).
- **Goal step:** Fire uses the `UPDATE_HERO` Fire backdrop, a dark ember scrim,
  light ink, palette-driven cards and the Fire action gradient for Continue.
  Status-bar icons stay light while the dark Fire step is open.
- **First session:** `first_session_fire` backdrop and a dark volcanic glass
  card with light text and the Fire action gradient. `MainActivity` must not
  force dark status-bar icons for the dark Fire onboarding; Forest/Ocean/neutral
  onboarding keep their current polarity.
- **Notifications:** Fire accent from `palette.accent`; a Fire small icon and
  timer icon; Fire collapsed/expanded layouts and backgrounds; and the four
  focus state artworks (active, paused, break, completed) so Ocean’s state art
  does not fall through to Forest. Focus action icons (pause/play/end/
  progress/restart/dismiss) remain the neutral brand set in this pass; the
  push `APP_LIMITS`/`GENERAL` small icon uses the Fire mark. This is a
  deliberate scope line, not an omission.
- **System chrome:** `MainActivity` resolves Fire as dark; add
  `Theme.Nudgey.WindowBg.Fire` with `nudgey_window_background_fire = #140D0B`
  in `values` and `values-v31` (splash background); persisted theme is applied
  pre-composition as today.

### 8. Theme picker

- The Appearance grid gets the Ember tile from `ThemeChoice.entries`.
- `ThemeMiniPreview` gets a Fire-only flame glyph and a warm radial wash; all
  other tiles are untouched.
- Add Fire to the four representative swatches (five dots total: Forest,
  Ember, Ocean, Simple Light, Plain Dark).
- Selecting Ember commits through the existing accent wash and controller;
  no restart. Reopening the dialog shows the selected state.
- Launcher icon options are unchanged.

### 9. Motion and performance

- One ember field per screen, one 18 s loop, draw-pass-only reads.
- Slow radial glow is part of the same canvas, not a second infinite
  transition.
- Completion glow is one-shot and short; no looping celebration.
- Reduced motion and low-RAM freeze all Fire ambience at a stable frame.
- No Fire animation on cards, chips, dialogs or list rows beyond the existing
  press/selection motion.
- Device check: scrolling Home/Progress/Missions/Settings stays smooth; no
  measurable regression versus Forest on the same device.

### 10. Accessibility and contrast

- Body text pairs meet ≥ 4.5:1; large text/icons ≥ 3:1 (see table above).
- `textFaint` is used only for non-essential metadata; state is never conveyed
  by colour alone.
- The ember field is decorative; the picker tile keeps its label, selected
  check and `stateDescription`.
- Fire onboarding keeps light status-bar icons; dialogs/sheets keep their
  48 dp targets and existing semantics.
- Large font: the picker grid, goal step and garden crest must not clip.

## File plan and ownership

**Theme engine**
- `core/designsystem/.../theme/ThemeId.kt`
- `.../theme/NudgeyPalette.kt` — Fire palette + `success`/`actionGradient`
  tokens
- `.../theme/Color.kt` — `FireColorScheme` + ember constants
- `.../theme/NudgeyThemeBundle.kt`
- `.../theme/NudgeyThemeCopy.kt`
- `.../theme/ThemeAssets.kt`
- `.../theme/ThemedBackdrop.kt`
- `.../theme/ThemeMotifs.kt`
- `.../theme/SemanticColors.kt`
- `core/designsystem/.../component/FireAmbientEmbers.kt` (new)
- `.../component/FireCelebration.kt` (new, if kept separate)

**Art**
- `scripts/generate_fire_art.py` (new)
- generated `fire_*.png`, `first_session_fire.png`
- `app/src/main/res/drawable-nodpi/nudgey_value_prop_fire_1..3.png`
- Fire notification layouts/backgrounds/icons/state artworks under
  `app/src/main/res/`

**App shell / onboarding**
- `app/.../MainActivity.kt`
- `app/src/main/res/values/colors.xml`, `values/themes.xml`,
  `values-v31/themes.xml`
- `app/.../SplashScreen.kt`
- `app/.../ValuePropositionArt.kt`, `ValuePropositionScreen.kt`

**Features**
- `feature/home/.../HomeScreen.kt` (LeafAccent)
- `feature/focus/.../FocusScreen.kt` (ring + completion glow)
- `feature/progress/.../ProgressCanopy.kt`, `GardenVariant.kt`,
  `TideGardenScreen.kt`
- `feature/missions/.../MissionsHeroScene.kt`, `MissionCopy.kt`
- `feature/settings/.../SettingsScreen.kt`, `SettingsRooms.kt`
- `feature/auth/.../LoginScreen.kt` (action gradient token)
- `app/.../focus/notification/NotificationTheme.kt`,
  `FocusNotificationFactory.kt`, `push/ThemedNotificationService.kt`

**Localization**
- `core/localization/.../values/strings.xml`, `values-es`, `values-hi`

**Tests / docs**
- `core/designsystem/.../commonTest`: `DefaultThemeControllerTest`,
  new Fire palette-contrast test, new Fire asset-coverage test
- `feature/progress/.../commonTest`: `GardenVariantTest`
- `app/src/androidTest`: Fire theme/ambient/selection test; existing theme
  tests stay green
- `docs/THEMING.md`, `docs/STATUS.md`

## Verification

1. `python3 scripts/generate_fire_art.py` is deterministic; re-running produces
   no diff; asset-size report within budget.
2. `./gradlew :app:assembleDebug`
3. `./gradlew :app:testDebugUnitTest testAndroidHostTest :app:lintDebug`
4. `python3 scripts/check_ui_colors.py` — clean.
5. Targeted connected tests with an explicit physical-device id:
   Fire theme selection/ambient/contrast tests, existing theme-switch and
   garden tests. No emulator.
6. Screenshot pass on the physical device (`android` CLI, artifacts under
   `build/ui-verification/ember/<run-id>/`): splash, onboarding pager, goal
   step, first session, Home, Focus running/completed, Today, Activities
   landing/all/detail/session/completion, Missions, Progress overview/goals/
   streak/garden, App Limits, Notifications, Settings, Profile, auth, a dialog,
   a bottom sheet, empty/loading/error states. Judge every capture against the
   **Visual brief (source of truth)** section and the palette/contrast table;
   fix meaningful differences in bounded cycles (max five).
7. Regression spot check: Forest and Ocean screens unchanged; theme switching
   persists after process restart.
8. Performance: Home/Progress/Missions/Settings scroll on the device; ember
   field frozen under reduced motion and low-RAM; no continuous recomposition.
9. Independent read-only reviews: pr-reviewer, architecture-reviewer,
   accessibility-auditor, performance-engineer; verify findings against the
   diff before fixing.

## Risks

- **Generated art quality/consistency** — the largest risk. Mitigate with the
  art-direction contract, a contact sheet, and device screenshot review before
  wiring every slot.
- **Hidden Forest/Ocean branches** in Home/Focus/Progress/Missions — audit the
  entire identity-branch list and screenshot every screen.
- **Onboarding regression** for Forest/Ocean while adding Fire branches —
  preserve existing branches and re-run the onboarding UI tests + screenshots.
- **APK growth** — dimension/quality budget and an actual size measurement.
- **Existing-theme drift** from the new palette tokens — defaults keep current
  values; spot-check Forest/Ocean.
- **Low-end device jank** — one canvas, one loop, low-RAM freeze, gfxinfo check.
- **Translation quality** for `es`/`hi` — review the new strings in context.

## Left to the builder

- Exact ember count, phases, sizes, glow falloff and 18 s loop tuning.
- Exact art geometry/compositions per slot, within the art-direction contract
  and size budget.
- Onboarding page compositions and the first-session card treatment.
- Flame motif path / Material icon choice.
- Mini-preview flame placement and the five-swatch spacing.
- Completion-glow implementation details and which existing completion
  surfaces get it first.
- Notification layout details within the existing RemoteViews structure.
- Exact wording variants within the listed string budget.

## Calls made during the builder check

- **Material error colour:** `#FF8A72` (readable), not deep ember `#B93824`.
  Deep ember remains a container/inverse/gradient value. Rationale: the brief
  explicitly asks tokens to adapt to contrast, and `LoginScreen` uses
  `colorScheme.error` for text and borders.
- **Action gradient scope:** only currently-solid primary actions adopt
  `actionGradient`; existing accent→secondary gradients keep their brush so
  Forest/Ocean are unchanged. Exact call sites are listed in §1.
- **Notification state art:** four Fire focus state artworks are included
  (active, paused, break, completed) plus the small/timer icons and Fire
  layouts; action icons stay neutral. This keeps Ocean from leaking into Fire
  notifications without expanding into a full custom action-icon set.
- **Visual reference:** no pixel mockup exists; the “Visual brief” section in
  this document is the acceptance source, and the screenshot pass records a
  pass/fail per screen against it.

## Open decisions

- Display name is **Ember**; change to “Fire” is a one-string change if
  preferred.
- Fire garden reuses the four stable `GARDEN_*` asset-slot identifiers for
  ember art (the identifiers are stable contracts, not ocean-specific visuals).
- No launcher icon alias in this pass.
