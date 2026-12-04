# Focus Grove / Tide Garden Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Make the garden theme-aware and alive: a procedural Focus Grove in Forest, the existing Tide Garden in Ocean, a real growth crest and a stage trail — with no threshold, data or navigation loss.

**Architecture:** Add a pure `GardenVariant` copy/stage model (Forest Grove / Ocean Reef) with shared 0/5/10/20 thresholds, keep `nextGardenCelebrationThreshold` untouched, add a focused `GardenGroveArt.kt` for the procedural tree, and recompose `TideGardenScreen` around the variant. Only Forest's Focus Journey card changes to open the Garden; neutral themes keep Profile.

**Tech Stack:** Kotlin Multiplatform, Compose Multiplatform 1.7.3, Material 3, Compose resources, Koin, Compose UI tests, Gradle 9.6.

**Spec:** `docs/superpowers/specs/2026-12-04-garden-grove-design.md`

## Global Constraints

- Stage thresholds stay 0/5/10/20; `nextGardenCelebrationThreshold` and `TideGardenCelebrationTest` stay valid.
- Theme mapping: FOREST → Focus Grove; OCEAN/OCEAN_LIGHT → Tide Garden; LIGHT/DARK/DARK_PLAIN keep Profile on the card and show the Reef on a GARDEN deep link.
- Real data only: `treeLevel`, `treeSessions`, `treeTargetSessions`, `currentStreak`; no XP/currency.
- Keep tags `garden_stage_<threshold>`, `garden_stage_art`, `garden_stage_close`, `garden_stage_overlay`, `garden_unlock_art`, `garden_unlock_celebration`; keep stage detail, close/back, celebration store, zero-session Start Focus, tabletop split, shared-element art.
- Twelve new Forest strings exactly: `progress_grove_title`, `progress_grove_subtitle`, four `progress_grove_stage_*_desc`, `progress_grove_footer`, `progress_grove_empty_title`, `progress_grove_empty_body`, `progress_grove_new_stage_title`, `progress_grove_unlock_body`, `progress_grove_complete`. Reuse `progress_tree_stage_seedling/growing/flourishing/rooted`, all shared garden strings, and Ocean's existing copy.
- No new raster assets; Forest art is procedural Canvas. Ocean keeps its assets.
- One ambient loop; reduce-motion/low-RAM static; values unchanged.
- 48dp, headings, state descriptions, no colour-only state.
- LM-F100 only (`ANDROID_SERIAL=192.168.1.30:5555`); never the tablet; never `wm size`.
- Stage only the files named per task; the tree has unrelated uncommitted work.

## Review Focus

1. **Navigation/theme mapping:** Forest opens the Grove; Ocean still opens the Tide Garden; neutral themes keep Profile and the GARDEN deep link still works with the Reef.
2. **Real progression:** level/sessions/streak/stage counts come from `OverviewData`; thresholds unchanged; the celebration still fires once per level/threshold.
3. **Nothing lost:** stage detail, close behavior, celebration, zero-session CTA, tabletop hinge split, tags, shared elements.
4. **Living Forest hero/trail:** the procedural grove grows within a stage; one ambient; no per-frame recomposition; reduced-motion/low-RAM static.
5. **A11y/large font/RTL:** crest/trail semantics, 48dp nodes, headings, contrast, wrapping.

## File Structure

- `feature/progress/.../GardenVariant.kt` (new): variant/copy/stage model + theme mapping.
- `feature/progress/.../GardenGroveArt.kt` (new): procedural grove hero + stage medallions.
- `feature/progress/.../TideGardenScreen.kt`: variant branch, crest, trail, hero/detail/celebration.
- `feature/progress/.../ProgressOverviewTab.kt`: Forest card → garden.
- `core/localization/.../values/strings.xml`: 12 Forest strings.
- `feature/progress/src/commonTest/.../GardenVariantTest.kt` (new).
- `app/src/androidTest/.../GardenGroveTest.kt` (new).

---

### Task 1: Garden variant model + Forest strings

**Files:**
- Create: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/GardenVariant.kt`
- Create: `feature/progress/src/commonTest/kotlin/com/littlebridge/nudgey/feature/progress/GardenVariantTest.kt`
- Modify: `core/localization/src/commonMain/composeResources/values/strings.xml`

**Interfaces:**
- `internal enum class GardenVariant { GROVE, REEF }`
- `internal sealed interface GardenStageArt { data class ProceduralTree(val stageIndex: Int) : GardenStageArt; data class Asset(val slot: ThemeAssetSlot) : GardenStageArt }`
- `internal data class GardenStageCopy(val threshold: Int, val titleRes: StringResource, val descriptionRes: StringResource, val art: GardenStageArt)`
- `internal data class GardenCopy(val titleRes: StringResource, val subtitleRes: StringResource, val footerRes: StringResource, val emptyTitleRes: StringResource, val emptyBodyRes: StringResource, val newStageTitleRes: StringResource, val unlockBodyRes: StringResource, val completeRes: StringResource, val stages: List<GardenStageCopy>)`
- `internal fun gardenVariantFor(themeId: ThemeId): GardenVariant` — `FOREST -> GROVE`, else `REEF`.
- `internal fun gardenOpensFromJourney(themeId: ThemeId): Boolean` — `FOREST` or `isOcean`.
- `internal fun gardenCopyFor(variant: GardenVariant): GardenCopy`.

- [ ] **Step 1: Write the failing tests**

```kotlin
class GardenVariantTest {
    @Test fun `forest is the grove and neutral deep links stay reef`() {
        assertEquals(GardenVariant.GROVE, gardenVariantFor(ThemeId.FOREST))
        assertEquals(GardenVariant.REEF, gardenVariantFor(ThemeId.OCEAN))
        assertEquals(GardenVariant.REEF, gardenVariantFor(ThemeId.OCEAN_LIGHT))
        assertEquals(GardenVariant.REEF, gardenVariantFor(ThemeId.LIGHT))
        assertEquals(GardenVariant.REEF, gardenVariantFor(ThemeId.DARK_PLAIN))
    }

    @Test fun `only forest and ocean open the garden from the journey card`() {
        assertTrue(gardenOpensFromJourney(ThemeId.FOREST))
        assertTrue(gardenOpensFromJourney(ThemeId.OCEAN))
        assertTrue(gardenOpensFromJourney(ThemeId.OCEAN_LIGHT))
        assertFalse(gardenOpensFromJourney(ThemeId.LIGHT))
        assertFalse(gardenOpensFromJourney(ThemeId.DARK))
        assertFalse(gardenOpensFromJourney(ThemeId.DARK_PLAIN))
    }

    @Test fun `both variants have the same four thresholds`() {
        val grove = gardenCopyFor(GardenVariant.GROVE)
        val reef = gardenCopyFor(GardenVariant.REEF)
        assertEquals(listOf(0, 5, 10, 20), grove.stages.map { it.threshold })
        assertEquals(listOf(0, 5, 10, 20), reef.stages.map { it.threshold })
        assertEquals(4, grove.stages.size)
        assertEquals(4, reef.stages.size)
    }
}
```

- [ ] **Step 2: Run the tests to verify they fail**

Run: `./gradlew :feature:progress:testAndroid`
Expected: FAIL — unresolved variant/copy APIs.

- [ ] **Step 3: Implement the variant and copy model**

Grove stage labels reuse `progress_tree_stage_seedling/growing/flourishing/rooted`; descriptions use the four new grove desc strings; art is `ProceduralTree(index)`. Reef uses the existing coral/jellyfish/manta/turtle strings/assets. Copy uses the existing Ocean title/subtitle/footer/empty/new/unlock/complete for REEF and the new grove strings for GROVE. Keep `nextGardenCelebrationThreshold` behavior identical by sourcing its 5/10/20 thresholds from a shared constant (`gardenStageThresholds`) rather than the removed private `gardenStages` list.

- [ ] **Step 4: Add the 12 Forest strings**

Exact values:
`progress_grove_title` = "Focus Grove", `progress_grove_subtitle` = "Every focused session grows your grove.",
4 descriptions, `progress_grove_footer` = "Small steps. A living grove.",
`progress_grove_empty_title` = "Your grove is waiting",
`progress_grove_empty_body` = "Complete your first focus session to plant the seed.",
`progress_grove_new_stage_title` = "New grove stage",
`progress_grove_unlock_body` = "%1$s now grows in your Focus Grove.",
`progress_grove_complete` = "Your grove is fully grown."

- [ ] **Step 5: Run tests and compile**

Run: `./gradlew :feature:progress:testAndroid :app:assembleDebug`
Expected: PASS / BUILD SUCCESSFUL.

- [ ] **Step 6: Commit**

```bash
git add feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/GardenVariant.kt \
  feature/progress/src/commonTest/kotlin/com/littlebridge/nudgey/feature/progress/GardenVariantTest.kt \
  core/localization/src/commonMain/composeResources/values/strings.xml
git commit -m "feat(progress): garden variant model and grove copy"
```

---

### Task 2: Red Forest garden contract test

**Files:**
- Create: `app/src/androidTest/kotlin/com/littlebridge/nudgey/GardenGroveTest.kt`

**Interfaces:**
- Consumes tags: `garden_crest`, `garden_trail`, `garden_stage_0`, `garden_stage_art`, `garden_stage_close`; navigation `nav_progress` → `progress_tide_garden`.

- [ ] **Step 1: Write the test**

Set `ThemeChoice.FOREST` via `ThemeController` (restore in `@After`), launch, navigate Progress, click `progress_tide_garden`, wait `garden_crest`, assert text "Focus Grove", assert `garden_trail` and four `garden_stage_*` tags, open `garden_stage_0`, wait `garden_stage_art`, close, wait for it to disappear.

- [ ] **Step 2: Run RED**

Run: `ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.GardenGroveTest`
Expected: FAIL — Forest card still opens Profile / crest tag missing.

- [ ] **Step 3: Commit**

```bash
git add app/src/androidTest/kotlin/com/littlebridge/nudgey/GardenGroveTest.kt
git commit -m "test(progress): forest garden contract"
```

---

### Task 3: Procedural grove art

**Files:**
- Create: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/GardenGroveArt.kt`

**Interfaces:**
- `GroveHero(fraction: Float, stageIndex: Int, bobPhase: State<Float>, modifier: Modifier = Modifier)`
- `GroveStageMedallion(stageIndex: Int, unlocked: Boolean, size: Dp, modifier: Modifier = Modifier)`
- Internal `drawGroveTree` helper shared by both.

- [ ] **Step 1: Build the grove Canvas**

A layered forest scene: distant hills, a trunk/branch system, canopy clusters that grow with `fraction` and `stageIndex`, blossoms at stages 3–4, fireflies and drifting leaves, a soft light shaft. Geometry is remembered per stage/theme; only the phase reads in draw callbacks. Static when reduced motion/low-RAM.

- [ ] **Step 2: Build the medallion**

A circular clip with a glow ring, the same tree at a small size and stage, unlocked/locked alpha, bobbing from `bobPhase`; tag `garden_stage_art` when used by the stage detail.

- [ ] **Step 3: Compile and commit**

Run: `./gradlew :feature:progress:compileAndroidMain`
Expected: BUILD SUCCESSFUL.

```bash
git add feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/GardenGroveArt.kt
git commit -m "feat(progress): procedural grove art"
```

---

### Task 4: Garden composition and Forest navigation

**Files:**
- Modify: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/TideGardenScreen.kt`
- Modify: `feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressOverviewTab.kt`

**Interfaces:**
- Consumes Tasks 1/3; produces the composed garden with the Task 2 tags.

- [ ] **Step 1: Variant branch**

`val variant = gardenVariantFor(nudgeyTheme().id)` and `val copy = gardenCopyFor(variant)`. Header title/subtitle, empty/new-stage/unlock/complete copy and stage list all come from `copy`. Hero: `GroveHero` for GROVE, existing `ReefHero` for REEF.
For the Grove hero, pass a **within-stage** fraction, never the level fraction: `val stageStart = copy.stages.last { sessions >= it.threshold }.threshold`, `val next = copy.stages.firstOrNull { sessions < it.threshold }?.threshold`, `val withinStage = if (next == null || next <= stageStart) 1f else (sessions - stageStart).toFloat() / (next - stageStart)`. Wrap the trail in `CompositionLocalProvider(LocalGroveBobPhase provides bobPhase)`. Gate the ambient `bobPhase` on `!reduceMotion && !LocalNudgeyLowRam.current`.
Delete the private `GardenStage`/`gardenStages` list and source `nextGardenCelebrationThreshold` plus the next-stage/locked logic from `gardenStageThresholds` (and `copy.stages`), so the shared constant is authoritative. Behavior and tests must stay identical.

- [ ] **Step 2: Growth crest**

Under the header: level pill (existing), real streak (`currentStreak`), `X of 4 stages` unlocked, and `Next: <stage> in N sessions` with a 48dp action. Tag `garden_crest`; merge semantics; large-font stack.

- [ ] **Step 3: Growth trail**

Replace `GardenStagesList` with `GardenTrail`: a vine/current line behind four nodes, each with stage art (`GroveStageMedallion` or the Ocean asset), title, status (`Unlocked` / `N sessions to unlock`), current pulse from `bobPhase`, completed check, locked silhouette; keep `garden_stage_<threshold>` and its stateDescription/click. Tag the trail `garden_trail`. Keep the progress card above it with sessions/target and the next-stage action (variant copy for complete).

- [ ] **Step 4: Detail/celebration/empty**

Stage detail art branches (Grove medallion with `garden_stage_art` / Ocean image), copy from the variant; celebration art branches; empty state uses the variant copy and keeps Start Focus. Keep all tags and one-shot store behavior.

- [ ] **Step 5: Forest navigation**

In `ProgressOverviewTab`, the Focus Journey card onClick becomes `if (gardenOpensFromJourney(theme.id)) onOpenGarden else onOpenProfile`. Neutral themes keep Profile. Keep `onOpenProfile` for those.

- [ ] **Step 6: Run the tests**

Run: `GardenGroveTest`, `TideGardenTest`, `ProgressDeepLinkTest`, `TalkBackSemanticsTest` on LM-F100; expected all PASS (GardenGroveTest was red).
Run: `:feature:progress:testAndroid :app:assembleDebug :app:testDebugUnitTest :core:designsystem:testAndroidHostTest`.
Run `AccessibilityTargetTest`; confirm only the known pre-existing failures.

- [ ] **Step 7: Commit**

```bash
git add feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/TideGardenScreen.kt \
  feature/progress/src/commonMain/kotlin/com/littlebridge/nudgey/feature/progress/ProgressOverviewTab.kt
git commit -m "feat(progress): theme-aware grove garden"
```

---

### Task 5: Verification, screenshots and independent review

**Files:** none (read-only except `build/ui-verification/`).

- [ ] **Step 1: Forest pass (LM-F100)**

Open Progress → Your Focus Grove; capture hero growth, crest, trail, stage detail, close, zero-session if possible, under `build/ui-verification/garden-redesign/final/`.

- [ ] **Step 2: Ocean pass**

Appearance → Ocean; open Progress → Tide Garden; capture title/hero/trail; restore Forest.

- [ ] **Step 3: Independent review**

`pr-reviewer` + `accessibility-auditor` read-only on the diff; fix confirmed findings only.

- [ ] **Step 4: Report**

Commands, exits, screenshots, review findings, unverified large-font/TalkBack/RTL checks.

## Self-Review Notes

- Spec coverage: variant/copy (Task 1), red contract (Task 2), grove art (Task 3), crest/trail/detail/celebration/navigation (Task 4), verification (Task 5).
- Thresholds and celebration tests unchanged; no new raster assets; Ocean assets preserved; neutral themes keep Profile/Reef deep link.
- Existing tags/tests preserved; tabletop split and store behavior untouched.
- The plan names the 12 Forest strings exactly; `nextGardenCelebrationThreshold` keeps its behavior but sources its thresholds from the shared `gardenStageThresholds` constant.
