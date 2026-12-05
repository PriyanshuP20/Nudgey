# Ember / Fire Theme Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship Ember — a first-class dark Fire identity — across every Nudgey surface, with a generated art pack, procedural ember atmosphere, onboarding/garden/notification integration, and no changes to existing themes.

**Architecture:** Extend the existing immutable theme bundle model (id → Material scheme + `NudgeyPalette` + copy + asset slots). Add `ThemeId.FIRE` / `ThemeChoice.FIRE`, a Fire palette and scheme, a deterministic art generator, one shared ember canvas, and explicit Fire branches only where the app currently draws Forest/Ocean-only ornament. Two new palette tokens (`success`, `actionGradient`) with defaults keep existing themes unchanged. Art resolves through the existing `ThemeAssetSlot` pipeline; no screen owns Fire hexes.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform (Material 3, Compose resources), Koin, Compose UI tests, Gradle, Python 3 + Pillow (asset generator, same pattern as `scripts/generate_ocean_art.py`).

**Spec:** `docs/superpowers/specs/2026-12-05-fire-theme-design.md`

## Global Constraints

- Dark-only Fire. No `FIRE_LIGHT`. `SYSTEM` still resolves to Simple Light / Plain Dark.
- Display name is **Ember**; stored value `FIRE`; `fromStored` also accepts `EMBER`.
- Existing themes (Forest, Ocean, Ocean Light, Simple Light, Charcoal, Plain Dark) keep byte-identical palettes, copy, artwork, motion and behaviour. New palette tokens default to current values.
- Every one of the 33 `ThemeAssetSlot`s resolves to a Fire drawable; no Forest fallback. Plus `first_session_fire`, 3 Fire value-prop pages, 4 Fire notification state artworks, Fire notification icons/layouts.
- New asset budget: target ≤4.5 MB, hard ceiling 5 MB; report the actual delta.
- One ember field per screen, one ambient loop; freeze under reduced motion or `LocalNudgeyLowRam`; no per-frame recomposition.
- Body text ≥4.5:1, large text/icons ≥3:1. Material `error` is `#FF8A72`, not deep ember.
- New user-facing strings land in `values`, `values-es` and `values-hi` together.
- Theme-engine raw colours keep the `theme-allow:` marker so `python3 scripts/check_ui_colors.py` stays clean.
- Preserve existing test tags, semantics, 48 dp targets, garden thresholds (0/5/10/20), XP/reward mechanics and navigation.
- Physical device only: **LM-F100 only**. Discover its serial at runtime
  (`adb devices -l`, currently `192.168.1.30:5555`) and pass the explicit id.
  Do not use the SM-X115 tablet, emulators or AVDs. Never `wm size`.
- Screenshot artifacts: `build/ui-verification/ember/<run-id>/`. Maximum five visual correction cycles per screen group.
- No push, merge, release or destructive migration in this plan.

## Review Focus

1. **Identity leakage:** no Forest art/leaf/firefly, Ocean fish/bubble/reef art, or neutral art under Fire — including slots, Home/Focus/Progress/Missions ornaments, onboarding, notifications and the picker.
2. **Readability:** `onAccent` on orange/amber, `error` on dark, textFaint floor, gold reserved for achievements, no colour-only state.
3. **Existing-theme regression:** adding `success`/`actionGradient` must not flatten Forest/Ocean gradients; palette/art/copy/motion must not change; onboarding branches must preserve Forest/Ocean.
4. **Motion/performance:** one ember loop, draw-pass reads only, frozen under reduced motion/low RAM, smooth scrolling on the phone, no multiple infinite transitions.
5. **Persistence/system chrome:** `FIRE` survives restart; cold-start window background and splash background are Ember; dark Fire onboarding does not force dark status-bar icons.

## File Structure

**Theme engine**
- `core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/theme/ThemeId.kt`
- `.../theme/Color.kt` (Fire scheme + constants)
- `.../theme/NudgeyPalette.kt` (Fire palette, `success`, `actionGradient`)
- `.../theme/NudgeyThemeBundle.kt`
- `.../theme/NudgeyThemeCopy.kt`
- `.../theme/ThemeAssets.kt`
- `.../theme/ThemedBackdrop.kt`
- `.../theme/ThemeMotifs.kt`
- `.../theme/SemanticColors.kt`

**Signature components**
- `core/designsystem/.../component/FireAmbientEmbers.kt` (new)
- `core/designsystem/.../component/FireCelebration.kt` (new)
- `core/designsystem/.../Motion.kt` (ambient token)

**Art**
- `scripts/generate_fire_art.py` (new)
- `core/designsystem/src/commonMain/composeResources/drawable/fire_*.png`,
  `first_session_fire.png`
- `app/src/main/res/drawable-nodpi/nudgey_value_prop_fire_1..3.png`,
  `fire_notif_art_*.png`
- `app/src/main/res/drawable/fire_ic_focus_notification.xml`,
  `fire_ic_notification_ember.xml`
- `app/src/main/res/layout/notification_focus_collapsed_fire.xml`,
  `notification_focus_expanded_fire.xml`
- `app/src/main/res/drawable/bg_notif_collapsed_fire.xml`,
  `bg_notif_expanded_fire.xml`

**App shell / onboarding**
- `app/src/main/kotlin/com/littlebridge/nudgey/MainActivity.kt`
- `app/src/main/kotlin/com/littlebridge/nudgey/SplashScreen.kt`
- `app/src/main/kotlin/com/littlebridge/nudgey/ValuePropositionArt.kt`
- `app/src/main/kotlin/com/littlebridge/nudgey/ValuePropositionScreen.kt`
- `app/src/main/res/values/colors.xml`, `values/themes.xml`,
  `values-v31/themes.xml`

**Features**
- `feature/home/.../HomeScreen.kt`
- `feature/focus/.../FocusScreen.kt`
- `feature/progress/.../ProgressCanopy.kt`, `GardenVariant.kt`,
  `TideGardenScreen.kt`
- `feature/missions/.../MissionsHeroScene.kt`, `MissionCopy.kt`
- `feature/settings/.../SettingsScreen.kt`, `SettingsRooms.kt`,
  `SettingsComponents.kt`
- `feature/auth/.../LoginScreen.kt`
- `app/.../focus/notification/NotificationTheme.kt`,
  `FocusNotificationFactory.kt`
- `app/.../push/ThemedNotificationService.kt`

**Localization**
- `core/localization/.../values/strings.xml`, `values-es`, `values-hi`

**Tests**
- `core/designsystem/src/commonTest/.../DefaultThemeControllerTest.kt`
- `core/designsystem/src/commonTest/.../FirePaletteContrastTest.kt` (new)
- `core/designsystem/src/commonTest/.../FireAssetCoverageTest.kt` (new)
- `feature/progress/src/commonTest/.../GardenVariantTest.kt`
- `app/src/androidTest/.../FireAmbientEmbersTest.kt` (new)
- `app/src/androidTest/.../FireIdentityTest.kt` (new)
- `app/src/androidTest/.../OceanOnboardingTest.kt` (Fire cases)
- `app/src/androidTest/.../ThemeAndIconPreferenceTest.kt` (Fire case)
- `app/src/androidTest/.../focus/notification/FireNotificationThemeTest.kt` (new)

---

### Task 1: Theme engine foundation

**Files:**
- Modify: theme engine files listed above.
- Modify: `core/localization/.../values/strings.xml`, `values-es`, `values-hi`.
- Test: `DefaultThemeControllerTest.kt`, new `FirePaletteContrastTest.kt`.

**Interfaces:**
- Produces: `ThemeId.FIRE`, `ThemeChoice.FIRE`, `NudgeyThemeBundles.FIRE`,
  `FIRE_PALETTE`, `FireColorScheme`, `FIRE_COPY`,
  `NudgeyPalette.success`, `NudgeyPalette.actionGradient`.
- `ThemeChoice.fromStored("FIRE"|"EMBER") == FIRE`;
  `ThemeChoice.FIRE.resolve(any) == ThemeId.FIRE`;
  `NudgeyThemeBundles.of(ThemeId.FIRE).isDark == true`.

- [ ] **Step 1: Add failing tests** in `DefaultThemeControllerTest`:
  - `fireRestoresFromStorage`: `FIRE` and `EMBER` → `FIRE`.
  - `fireResolvesToFireBundle`: explicit choice ignores OS dark; bundle id/isDark.
  - `fireIsIdentityNotOceanOrNeutral`: `isFire`, `!isOcean`, `!isNeutral`, `!isForest`.
  - Include `FIRE` in `everyThemeResolvesToABundleWithMatchingIdentity`.
- [ ] **Step 2: Add `FirePaletteContrastTest`** using `Color.luminance()`:
  - `onAccent`/`accent` ≥4.5; `textHigh`/Material background ≥4.5;
    `textMid`/surface ≥4.5; `textFaint`/background ≥4.5;
    `accentInk`/background ≥4.5; `danger`/background ≥4.5.
  - Assert `actionGradient.size >= 2` for Fire and equals
    `[accent, accentSecondary]`; existing palette default is `[accent, accent]`.
- [ ] **Step 3: Run tests, expect failure**

Run: `./gradlew :core:designsystem:testAndroidHostTest --tests "*DefaultThemeControllerTest*" --tests "*FirePaletteContrastTest*"`
Expected: FAIL (unresolved `FIRE`/`FIRE_PALETTE` or assertions).

- [ ] **Step 4: Implement the engine**
  - `ThemeId`: insert `FIRE` after `FOREST`; `isFire`.
  - `ThemeChoice`: insert `FIRE` after `FOREST`; `resolve`; `fromStored`.
  - `Color.kt`: Ember constants + `FireColorScheme` exactly as the spec
    (error `#FF8A72`, deep ember `#B93824` for containers/inverse).
  - `NudgeyPalette.kt`: `FIRE_PALETTE` with all tokens; add
    `success: Color = accent` and `actionGradient: List<Color> = listOf(accent, accent)`
    at the end of the data class.
  - `NudgeyThemeBundle.kt`: `FIRE` bundle; `of`.
  - `NudgeyThemeCopy.kt`: `FIRE_COPY` and string imports.
  - `SemanticColors.kt`: Fire mappings for green/gold/teal/purple/blue.
  - `ThemedBackdrop.kt`: Fire → `Gradient(palette.backdropGradient)`.
  - Add the English/`es`/`hi` strings from the spec (theme copy 8 + garden 16).
- [ ] **Step 5: Run tests, expect pass**

Run: `./gradlew :core:designsystem:testAndroidHostTest --tests "*DefaultThemeControllerTest*" --tests "*FirePaletteContrastTest*"`
Expected: PASS.

- [ ] **Step 6: Colour lint**

Run: `python3 scripts/check_ui_colors.py`
Expected: `UI color lint clean.` (theme-engine files already carry `theme-allow`).

- [ ] **Step 7: Commit**

```bash
git add core/designsystem/src/commonMain core/designsystem/src/commonTest \
  core/localization/src/commonMain/composeResources
git commit -m "feat(theme): add Ember theme engine and palette"
```

---

### Task 2: Fire art generator, assets and coverage

**Files:**
- Create: `scripts/generate_fire_art.py`
- Create: generated `fire_*.png`, `first_session_fire.png`,
  `nudgey_value_prop_fire_1..3.png`, `fire_notif_art_*.png`
- Modify: `ThemeAssets.kt` (`FireThemeAssets`, resolution, first-session art)
- Test: new `FireAssetCoverageTest.kt`

**Interfaces:**
- Produces: `FireThemeAssets.drawable(slot: ThemeAssetSlot): DrawableResource?`
  covering `ThemeAssetSlot.entries`;
  `firstSessionArtPainter()` returns `first_session_fire` for `FIRE`.
- Resource names: `fire_<slot name lowercased>` (e.g. `fire_home_card_bg`,
  `fire_logo`, `fire_garden_coral`).

- [ ] **Step 1: Write the failing coverage test**

```kotlin
@Test
fun fireCoversEveryAssetSlot() {
    ThemeAssetSlot.entries.forEach { slot ->
        assertNotNull("Fire is missing $slot", FireThemeAssets.drawable(slot))
    }
}
```

- [ ] **Step 2: Run it, expect failure**

Run: `./gradlew :core:designsystem:testAndroidHostTest --tests "*FireAssetCoverageTest*"`
Expected: FAIL (`FireThemeAssets` unresolved).

- [ ] **Step 3: Write and run the generator**

`scripts/generate_fire_art.py` is deterministic, Pillow-based, and follows
`generate_ocean_art.py`. It must emit every resource above plus the 3
onboarding pages and 4 notification state artworks. Use the palette constants
from the spec. Art direction: basalt darkness, one warm light source, molten
gradients, ember sparks, warm rim light, dark negative space for live UI; no
baked text/dots/CTA in onboarding pages.

Run: `python3 scripts/generate_fire_art.py`
Expected: files created; no missing slot names.

- [ ] **Step 4: Add `FireThemeAssets` and resolution**
  - Map all 33 slots; wire `themeDrawable`, `themePainterOrNull`,
    `firstSessionArtPainter`.
  - Keep Forest/Ocean/neutral maps unchanged.

- [ ] **Step 5: Run coverage test, expect pass**

Run: `./gradlew :core:designsystem:testAndroidHostTest --tests "*FireAssetCoverageTest*"`
Expected: PASS.

- [ ] **Step 6: Determinism + size report**

```bash
python3 scripts/generate_fire_art.py
git status --porcelain -- core/designsystem/src/commonMain/composeResources app/src/main/res/drawable-nodpi
du -ch core/designsystem/src/commonMain/composeResources/drawable/fire_* \
  core/designsystem/src/commonMain/composeResources/drawable/first_session_fire.png \
  app/src/main/res/drawable-nodpi/nudgey_value_prop_fire_* \
  app/src/main/res/drawable-nodpi/fire_notif_art_* | tail -1
```
Expected: no diff; total ≤4.5 MB (hard ceiling 5 MB).

- [ ] **Step 7: Commit**

```bash
git add scripts/generate_fire_art.py \
  core/designsystem/src/commonMain/composeResources \
  core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem/theme/ThemeAssets.kt \
  core/designsystem/src/commonTest \
  app/src/main/res/drawable-nodpi
git commit -m "feat(theme): generate and wire Ember artwork"
```

---

### Task 3: Ember atmosphere, motif and splash

**Files:**
- Create: `core/designsystem/.../component/FireAmbientEmbers.kt`
- Modify: `.../component/ForestAmbientFireflies.kt` (`NudgeyAmbientField`)
- Modify: `.../Motion.kt` (`Ambient.Embers = 18_000`)
- Modify: `.../theme/ThemeMotifs.kt`
- Modify: `app/src/main/kotlin/com/littlebridge/nudgey/SplashScreen.kt`
- Test: new `FireAmbientEmbersTest.kt`

**Interfaces:**
- Produces: `FireAmbientEmbers(modifier, alphaScale)`; tag
  `theme_ambient_embers`; `NudgeyAmbientField` composes it for Fire;
  `themeMotif(...)` returns a flame glyph for Fire.

- [ ] **Step 1: Write the failing UI test** (mirror `ThemeAmbientBubblesTest`):
  - Launch app; set `FIRE`; wait for `theme_ambient_embers` and assert displayed.
  - Set `FOREST`; assert embers absent. Set `OCEAN`; assert embers absent.
- [ ] **Step 2: Run it, expect failure**

Run (phone):
`ANDROID_SERIAL=<phone> ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.FireAmbientEmbersTest`
Expected: FAIL (tag absent).

- [ ] **Step 3: Implement**
  - Fire ember canvas: radial glow + 14–16 embers, one infinite transition,
    draw-pass-only phase reads, static under reduced motion/low RAM.
  - Add Fire to `NudgeyAmbientField` and `SplashScreen`; Fire motif.
- [ ] **Step 4: Run test, expect pass** (same command).
- [ ] **Step 5: Commit**

```bash
git add core/designsystem/src/commonMain/kotlin/com/littlebridge/nudgey/core/designsystem \
  app/src/main/kotlin/com/littlebridge/nudgey/SplashScreen.kt \
  app/src/androidTest/kotlin/com/littlebridge/nudgey/FireAmbientEmbersTest.kt
git commit -m "feat(theme): add Ember ambient field, motif and splash"
```

---

### Task 4: Home + Focus identity and celebration

**Files:**
- Modify: `feature/home/.../HomeScreen.kt` (`LeafAccent`)
- Modify: `feature/focus/.../FocusScreen.kt` (ring ornament, completion glow)
- Create: `core/designsystem/.../component/FireCelebration.kt`
- Test: new `app/src/androidTest/.../FireIdentityTest.kt` (Home + Focus cases)

**Interfaces:**
- Produces: Fire flame accent on Home (tag `home_identity_accent`), ember
  timer ornament (tag `focus_identity_ornament`), one-shot completion glow
  (tag `fire_completion_glow`).

- [ ] **Step 1: Write the failing UI test**
  - Set `FIRE`, launch, assert `home_identity_accent`.
  - Navigate Focus (existing `nav_focus` tag), assert `focus_identity_ornament`.
- [ ] **Step 2: Run it, expect failure.**
- [ ] **Step 3: Implement** Fire branches; keep Forest/Ocean/neutral intact.
- [ ] **Step 4: Run test; expect pass.**
- [ ] **Step 5: Screenshot Home/Focus on the phone** into
  `build/ui-verification/ember/<run-id>/home.png`, `focus.png`; check against
  the visual brief.
- [ ] **Step 6: Commit**

```bash
git add feature/home/src feature/focus/src core/designsystem/src/commonMain \
  app/src/androidTest/kotlin/com/littlebridge/nudgey/FireIdentityTest.kt
git commit -m "feat(theme): add Ember identity to Home and Focus"
```

---

### Task 5: Progress, garden and missions

**Files:**
- Modify: `feature/progress/.../ProgressCanopy.kt`, `TideGardenScreen.kt`,
  `GardenVariant.kt`, `ProgressFormat.kt` (Fire stage labels)
- Modify: `feature/missions/.../MissionsHeroScene.kt`, `MissionCopy.kt`
- Test: `feature/progress/src/commonTest/.../GardenVariantTest.kt`

**Interfaces:**
- Produces: `GardenVariant.EMBER`; Fire stages use `GARDEN_CORAL`,
  `GARDEN_JELLYFISH`, `GARDEN_MANTA`, `GARDEN_TURTLE` with Ember copy;
  `gardenOpensFromJourney(FIRE) == true`; Fire mission stage labels use the
  Ember stage names; Fire ornaments in Progress/Missions are tagged
  (`progress_identity_ornament`, `missions_identity_ornament`).

- [ ] **Step 1: Add failing unit tests** in `GardenVariantTest`:
  - `gardenVariantFor(FIRE) == EMBER`;
  - Ember copy title/complete/stage thresholds 0/5/10/20;
  - `gardenOpensFromJourney(FIRE)`.
- [ ] **Step 2: Run, expect failure**

Run: `./gradlew :feature:progress:testAndroidHostTest --tests "*GardenVariantTest*"`
Expected: FAIL. (`testAndroid` is an aggregate lifecycle task and rejects
`--tests`; the host-test task is the executable one.)

- [ ] **Step 3: Implement** `EMBER` variant/copy/stages, Fire branches in
  `ProgressCanopy`/`MissionsHeroScene`, Ember garden motion, Fire mission
  labels.
- [ ] **Step 4: Run tests, expect pass** (same command).
- [ ] **Step 5: Add the Progress/Missions cases to `FireIdentityTest` and run.**
- [ ] **Step 6: Screenshot Progress/garden/missions.**
- [ ] **Step 7: Commit**

```bash
git add feature/progress/src feature/missions/src \
  app/src/androidTest/kotlin/com/littlebridge/nudgey/FireIdentityTest.kt
git commit -m "feat(theme): add Ember progress, garden and missions"
```

---

### Task 6: Onboarding, first session and system chrome

**Files:**
- Modify: `app/.../MainActivity.kt`
- Modify: `app/src/main/res/values/colors.xml`, `values/themes.xml`,
  `values-v31/themes.xml`
- Modify: `app/.../ValuePropositionArt.kt`, `ValuePropositionScreen.kt`
- Test: `OceanOnboardingTest.kt` (Fire cases)

**Interfaces:**
- Produces: `FireValuePropositionArt`; Fire onboarding pages/backdrop; Fire
  first-session card; `Theme.Nudgey.WindowBg.Fire`; Fire `darkTheme`;
  dark Fire onboarding keeps light status-bar icons.

- [ ] **Step 1: Add failing Fire onboarding tests** (extend
  `OceanOnboardingTest`):
  - `fireOnboardingUsesFireArtworkAndLiveDots`: Fire pages, live dots true,
    Forest/Ocean pages absent.
  - `fireGoalStepUsesDarkScrimAndLightStatusBarIcons`: backdrop tag, status
    bar `isAppearanceLightStatusBars == false`.
  - `fireFirstSessionUsesFireBackdrop`.
- [ ] **Step 2: Run, expect failure.**
- [ ] **Step 3: Implement**
  - `MainActivity`: add `FIRE` to dark themes; window bg style; onboarding
    status-bar exception.
  - Window-background XML for API <31 and 31+.
  - `ValuePropositionArt`: Fire list; `valuePropositionArt` branch.
  - `ValuePropositionScreen`/`GoalStep`/`FirstSessionScreen`: Fire branches
    using palette, action gradient, dark glass card; preserve Forest/Ocean.
- [ ] **Step 4: Run tests; expect pass.**
- [ ] **Step 5: Screenshot onboarding/goal/first session; cold-start splash.**
- [ ] **Step 6: Commit.**

---

### Task 7: Theme picker and action gradients

**Files:**
- Modify: `feature/settings/.../SettingsScreen.kt`, `SettingsRooms.kt`,
  `SettingsComponents.kt`
- Modify: `feature/auth/.../LoginScreen.kt`
- Test: `ThemeAndIconPreferenceTest.kt`

**Interfaces:**
- Produces: Ember tile label/tag `theme_fire`; Fire mini-preview flame; Fire
  in representative swatches; `SettingsDialogAction`/Login primary CTAs use
  `palette.actionGradient`; Fire uses the gear settings hero.

- [ ] **Step 1: Add a failing Fire selection test** to
  `ThemeAndIconPreferenceTest`: open Appearance, click `theme_fire`, wait for
  controller `FIRE`, reopen, assert selected state, restore original.
- [ ] **Step 2: Run, expect failure.**
- [ ] **Step 3: Implement** label, gear, swatches, mini-preview flame,
  actionGradient in solid primary actions only.
- [ ] **Step 4: Run tests; expect pass.**
- [ ] **Step 5: Screenshot Settings/Appearance/auth.**
- [ ] **Step 6: Commit.**

---

### Task 8: Ember notifications

**Files:**
- Modify: `app/.../focus/notification/NotificationTheme.kt`,
  `FocusNotificationFactory.kt`, `app/.../push/ThemedNotificationService.kt`
- Create: Fire notification layouts/backgrounds/icons (generated art from
  Task 2)
- Test: new `FireNotificationThemeTest.kt`

**Interfaces:**
- Produces: Fire accent, small icon, timer icon, four state artworks, Fire
  collapsed/expanded layouts; action icons stay neutral.

- [ ] **Step 1: Write the failing test**
  - Launch app/Koin; set `FIRE`; assert
    `currentNotificationThemeId(context) == ThemeId.FIRE` and
    `currentNotificationAccent(context) == FIRE_PALETTE.accent.toArgb()`.
  - Switch `FOREST`; assert forest accent (regression check).
- [ ] **Step 2: Run, expect failure** (Fire icon/mapping absent).
- [ ] **Step 3: Implement** resolution + mapping + layouts/icons.
- [ ] **Step 4: Run, expect pass.**
- [ ] **Step 5: Commit.**

```bash
git add app/src/main/kotlin/com/littlebridge/nudgey/focus/notification \
  app/src/main/kotlin/com/littlebridge/nudgey/push \
  app/src/main/res app/src/androidTest/kotlin/com/littlebridge/nudgey/focus/notification
git commit -m "feat(theme): theme notifications for Ember"
```

---

### Task 9: Full verification, documentation and review

**Files:**
- Modify: `docs/THEMING.md`, `docs/STATUS.md`
- No production code until findings are verified.

- [ ] **Step 1: Full native checks**

```bash
./gradlew :app:testDebugUnitTest testAndroidHostTest :app:lintDebug :app:assembleDebug
python3 scripts/check_ui_colors.py
```
Record exact exit codes; fix introduced failures.

- [ ] **Step 2: Targeted connected tests on the phone**

```bash
ANDROID_SERIAL=<LM-F100-serial> ./gradlew :app:connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.FireAmbientEmbersTest,com.littlebridge.nudgey.FireIdentityTest,com.littlebridge.nudgey.ThemeAndIconPreferenceTest,com.littlebridge.nudgey.OceanOnboardingTest,com.littlebridge.nudgey.focus.notification.FireNotificationThemeTest
```

- [ ] **Step 3: Screenshot pass** using the `android` CLI with the explicit
  device id; capture every surface listed in the spec’s verification section;
  store under `build/ui-verification/ember/<run-id>/`; judge against the
  visual brief; fix in bounded cycles (max five).
- [ ] **Step 4: Performance check** on the phone: scroll Home/Progress/
  Missions/Settings; verify one ember loop, frozen under reduced motion and
  low-RAM; no jank.
- [ ] **Step 5: Regression spot check** Forest and Ocean screenshots/palette;
  theme switch persists after process restart.
- [ ] **Step 6: Docs** — add Ember to `THEMING.md` (identity, generator
  command, asset budget, ambient, copy, picker, window bg) and the themes row
  in `STATUS.md`.
- [ ] **Step 7: Independent review** — parallel read-only pr-reviewer,
  architecture-reviewer, accessibility-auditor, performance-engineer on the
  full diff; verify every finding; fix only confirmed issues.
- [ ] **Step 8: Final report** with commands, exit codes, screenshots,
  asset-size delta, skipped checks and residual risks. No push/merge without
  approval.

---

## Self-Review Notes

- Spec coverage: engine (§1–2), copy (§3), art (§4), ambient (§5), identity
  branches (§6), onboarding/notifications/system chrome (§7), picker (§8),
  motion/perf (§9), accessibility (§10), verification.
- Type consistency: `ThemeId.FIRE`, `ThemeChoice.FIRE`,
  `NudgeyThemeBundles.FIRE`, `FIRE_PALETTE`, `FireColorScheme`, `FIRE_COPY`,
  `FireThemeAssets`, `FireAmbientEmbers`, `GardenVariant.EMBER`,
  `palette.actionGradient`.
- Review Focus lines each have an owning task/test: leakage (Tasks 2/4/5/6/8),
  contrast (Task 1), regression (Tasks 1/6/7/9), motion (Tasks 3/4/9),
  persistence/system chrome (Tasks 1/6/9).

## Execution Handoff

Execution method: **subagent-driven** — disjoint file areas run in parallel
(engine/art, then ambient/onboarding/picker, then Home/Focus + Progress/
Missions + notifications), with a fresh reviewer before the whole-branch
review. The user asked to build, so implementation starts immediately after
this plan is saved; any execution-method change can be requested at any time.
