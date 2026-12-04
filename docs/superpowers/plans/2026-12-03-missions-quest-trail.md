# Missions Quest Trail Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Rebuild the Missions tab as a living grove expedition: a level crest, a daily quest trail, a weekly board, a golden expedition and a trophy shelf, with truthful progression and earned reward feedback.

**Architecture:** Keep `MissionsUiState` as the only data source and `MissionsPage` as the scroll/wide shell. Add a focused `MissionQuestComponents.kt` for the new surfaces, evolve `MissionsHeroScene` into the crest, and recompose `MissionsScreen` around chapter tabs. Add two pure model helpers (`levelStartXp` progress and reward diffing) so the screen stays declarative and both are unit-tested.

**Tech Stack:** Kotlin Multiplatform, Jetpack Compose (Compose Multiplatform 1.7.3), Material 3, Compose resources, Koin, Compose UI tests, Gradle 9.6.

**Spec:** `docs/superpowers/specs/2026-12-03-missions-quest-trail-design.md`

## Global Constraints

- No new currency, shop, energy, loot, invented missions or server/API changes.
- Mission rules, XP awards, claim rules and level thresholds stay exactly as they are; only `levelStartXp` display plumbing is added.
- Keep every action and destination: card → detail, help, back, level dialog, tab switching, "View all", completed/expired empty states.
- Keep test tags: `missions_medallion`, `missions_help`, `missions_back`, `missions_wide`, `missions_controls_pane`, `missions_content_pane`.
- `missions_help` must not overlap `missions_medallion`.
- Forest first; Ocean must work through existing palette/theme tokens only.
- Respect `rememberReduceMotion()` and `LocalNudgeyLowRam`; one ambient animation per screen.
- 48dp minimum touch targets; `Role.Tab` + `selectableGroup`; `Role.Button` with `onClickLabel` for the crest.
- Exactly two new strings: `missions_level_details_cta`, `missions_level_next_remaining`. Reuse the rest.
- Do not modify the bottom nav, Progress feature, or any file outside the list below.
- The working tree has unrelated uncommitted work. Stage only the exact files named in each task.

## Review Focus

1. **False rewards:** opening Missions, rotating, or returning from a mission detail must never play an XP chip or level flash for work already completed. The baseline is per screen instance, primed from the first loaded state.
2. **Batched transitions:** several missions completing in one state emission must produce exactly one summed chip; a level-up takes precedence and must not double-fire.
3. **Narrow + large font:** the crest badge/XP text must not collide with the medallion art, title or help button; chapter tabs must keep full labels (icons hide above 1.3×).
4. **Reduced motion / low RAM:** the trail pulse, expedition sheen and reward flight park; ring and text still show correct values.
5. **Wide layout:** hero full width, `missions_controls_pane` and `missions_content_pane` side by side, no clipped end padding, tags present.

## File Structure

- `feature/missions/.../MissionModels.kt` — state fields, derived level progress, `MissionReward` + `missionRewardFor`.
- `feature/missions/.../MissionCenter.kt` — expose `levelStartXp` from the existing thresholds.
- `feature/missions/.../MissionQuestComponents.kt` (new) — daily meter, chapter tabs, quest trail, weekly board, expedition card, completed shelf, reward chip.
- `feature/missions/.../MissionsHeroScene.kt` — crest badge, within-level XP, level click.
- `feature/missions/.../MissionsScreen.kt` — composition, reward transitions, wide/narrow layouts.
- `feature/missions/.../MissionDetailScreen.kt` — one marker tag for navigation tests.
- `feature/missions/src/commonTest/.../MissionLevelProgressTest.kt` (new), `MissionRewardTest.kt` (new).
- `app/src/androidTest/.../MissionsQuestTrailTest.kt` (new).
- `core/localization/.../strings.xml` — two new strings.

---

### Task 1: Truthful level progress + reward reducer

**Files:**
- Modify: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionModels.kt`
- Modify: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionCenter.kt`
- Create: `feature/missions/src/commonTest/kotlin/com/littlebridge/nudgey/feature/missions/MissionLevelProgressTest.kt`
- Create: `feature/missions/src/commonTest/kotlin/com/littlebridge/nudgey/feature/missions/MissionRewardTest.kt`
- Modify: `core/localization/src/commonMain/composeResources/values/strings.xml`

**Interfaces:**
- Produces: `MissionsUiState.levelStartXp: Int = 0`, `levelXp: Int`, `levelXpSpan: Int`, `isMaxLevel: Boolean`, corrected `experienceProgress: Float`.
- Produces: `@Immutable data class MissionReward(val xp: Int, val levelUp: Int? = null)`.
- Produces: `internal fun missionRewardFor(newlyCompleted: List<MissionProgress>, previousLevel: Int, currentLevel: Int): MissionReward?`.
- Produces strings: `missions_level_details_cta` = "View level details", `missions_level_next_remaining` = "%1$d XP to next level".

- [ ] **Step 1: Write the failing level-progress tests**

```kotlin
class MissionLevelProgressTest {
    @Test fun `level one progress starts at zero`() {
        val s = MissionsUiState(totalXp = 50, levelStartXp = 0, nextLevelXp = 100)
        assertEquals(50, s.levelXp)
        assertEquals(100, s.levelXpSpan)
        assertEquals(0.5f, s.experienceProgress, 0.0001f)
    }

    @Test fun `level two uses the within-level span`() {
        val s = MissionsUiState(totalXp = 120, levelStartXp = 100, nextLevelXp = 250)
        assertEquals(20, s.levelXp)
        assertEquals(150, s.levelXpSpan)
        assertEquals(20f / 150f, s.experienceProgress, 0.0001f)
    }

    @Test fun `max level is a full ring`() {
        val s = MissionsUiState(totalXp = 2500, levelStartXp = 2000, nextLevelXp = 2000)
        assertTrue(s.isMaxLevel)
        assertEquals(1f, s.experienceProgress, 0.0001f)
    }

    @Test fun `xp below the level start clamps to zero`() {
        val s = MissionsUiState(totalXp = 90, levelStartXp = 100, nextLevelXp = 250)
        assertEquals(0, s.levelXp)
        assertEquals(0f, s.experienceProgress, 0.0001f)
    }
}
```

- [ ] **Step 2: Run the tests to verify they fail**

Run: `./gradlew :feature:missions:testAndroidHostTest --tests "*MissionLevelProgressTest"`
Expected: FAIL — `levelStartXp`, `levelXp`, `levelXpSpan`, `isMaxLevel` unresolved.

- [ ] **Step 3: Implement the state math**

Add `levelStartXp` (default `0`) to `MissionsUiState`, then derive:

```kotlin
val levelXp: Int get() = (totalXp - levelStartXp).coerceAtLeast(0)
val levelXpSpan: Int get() = (nextLevelXp - levelStartXp).coerceAtLeast(0)
val isMaxLevel: Boolean get() = levelXpSpan <= 0
val experienceProgress: Float
    get() = if (isMaxLevel) 1f else (levelXp.toFloat() / levelXpSpan).coerceIn(0f, 1f)
```

In `MissionCenter.LevelSnapshot` add `startXp: Int`, return `startXp = thresholds[index]` from `levelFor`, and pass `levelStartXp = level.startXp` into `MissionsUiState`.

- [ ] **Step 4: Write the failing reward tests**

```kotlin
class MissionRewardTest {
    private fun mission(id: String, xp: Int): MissionProgress = MissionProgress(
        definition = MissionDefinition(
            id = id, rule = null, period = MissionPeriod.DAILY,
            target = 1, rewardXp = xp, manual = false, sortKey = 0,
        ),
        current = 1, completed = true, canConfirm = false,
    )

    @Test fun `no newly completed missions means no reward`() {
        assertNull(missionRewardFor(emptyList(), previousLevel = 1, currentLevel = 1))
    }

    @Test fun `one emission sums all newly completed rewards`() {
        val reward = missionRewardFor(listOf(mission("a", 50), mission("b", 20)), 1, 1)
        assertEquals(70, reward?.xp)
        assertNull(reward?.levelUp)
    }

    @Test fun `level up is carried with the summed xp`() {
        val reward = missionRewardFor(listOf(mission("a", 50)), previousLevel = 1, currentLevel = 2)
        assertEquals(50, reward?.xp)
        assertEquals(2, reward?.levelUp)
    }
}
```

- [ ] **Step 5: Run the reward tests to verify they fail**

Run: `./gradlew :feature:missions:testAndroidHostTest --tests "*MissionRewardTest"`
Expected: FAIL — `MissionReward` / `missionRewardFor` unresolved.

- [ ] **Step 6: Implement the reducer**

```kotlin
@Immutable
data class MissionReward(val xp: Int, val levelUp: Int? = null)

internal fun missionRewardFor(
    newlyCompleted: List<MissionProgress>,
    previousLevel: Int,
    currentLevel: Int,
): MissionReward? {
    if (newlyCompleted.isEmpty()) return null
    return MissionReward(
        xp = newlyCompleted.sumOf { it.rewardXp },
        levelUp = currentLevel.takeIf { it > previousLevel },
    )
}
```

- [ ] **Step 7: Add the two strings**

In `core/localization/src/commonMain/composeResources/values/strings.xml`:

```xml
<string name="missions_level_details_cta">View level details</string>
<string name="missions_level_next_remaining">%1$d XP to next level</string>
```

- [ ] **Step 8: Run the tests to verify they pass**

Run: `./gradlew :feature:missions:testAndroidHostTest`
Expected: PASS, all four level tests and three reward tests green.

- [ ] **Step 9: Commit**

```bash
git add feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionModels.kt \
  feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionCenter.kt \
  feature/missions/src/commonTest/kotlin/com/littlebridge/nudgey/feature/missions/MissionLevelProgressTest.kt \
  feature/missions/src/commonTest/kotlin/com/littlebridge/nudgey/feature/missions/MissionRewardTest.kt \
  core/localization/src/commonMain/composeResources/values/strings.xml
git commit -m "feat(missions): truthful level progress and reward reducer"
```

---

### Task 2: Instrumented contract tests (red first)

**Files:**
- Create: `app/src/androidTest/kotlin/com/littlebridge/nudgey/MissionsQuestTrailTest.kt`
- Modify: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionDetailScreen.kt` (add marker tag only)

**Interfaces:**
- Consumes: screen tags from Tasks 3–5: `missions_daily_meter`, `missions_chapters`, `missions_quest_trail`, `missions_quest_stop`, `missions_weekly_board`, `missions_special_section`, `missions_completed_shelf`, `mission_detail`.
- Produces: `MissionsQuestTrailTest` with three tests.

- [ ] **Step 1: Add the detail marker**

In `MissionDetailScreen`, inside the `MissionsPage` content, add `Box(Modifier.testTag("mission_detail"))` as the first element. No visual change.

- [ ] **Step 2: Write the tests**

Follow the `ActivityScenario` + `waitForTag` pattern in `LayoutRegressionTest`:

- `missionsShowsCrestMeterAndChapters`: launch, click `nav_missions`, wait for `missions_daily_meter`, assert `missions_chapters` and `missions_quest_trail` exist.
- `chapterTabsSwitchContent`: launch, click `nav_missions`; click text "Weekly" → wait `missions_weekly_board`; click "Special" → wait `missions_special_section`; click "Completed" → wait `missions_completed_shelf`.
- `firstQuestOpensDetail`: launch, click `nav_missions`, wait `missions_quest_stop`, click the first node with that tag, wait `mission_detail`.

- [ ] **Step 3: Run them to verify they fail**

Run: `ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.MissionsQuestTrailTest`
Expected: FAIL — the new tags do not exist yet.

- [ ] **Step 4: Commit the tests and marker**

```bash
git add app/src/androidTest/kotlin/com/littlebridge/nudgey/MissionsQuestTrailTest.kt \
  feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionDetailScreen.kt
git commit -m "test(missions): quest trail contract tests"
```

---

### Task 3: Quest components

**Files:**
- Create: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionQuestComponents.kt`

**Interfaces:**
- Consumes: Task 1 strings and models; existing `MissionProgress`, `MissionHistoryEntry`, `MissionTab`, `missionVisual`, `missionTitle`, `missionDescription`, `missionHistoryCycleLabel`, `MissionSectionHeader`, `MissionIconTile`, `MissionProgressBar`, `MissionXpPill`, `MissionGlassSection`, `MissionCardShape`, `MissionTileShape`, `MissionReward`.
- Produces: composables with exactly these signatures:
  - `MissionDailyMeter(completed: Int, total: Int, modifier: Modifier = Modifier)`
  - `MissionChapterTabs(selected: MissionTab, counts: Map<MissionTab, Int>, onSelect: (MissionTab) -> Unit, modifier: Modifier = Modifier)`
  - `MissionQuestTrail(missions: List<MissionProgress>, onMissionClick: (String) -> Unit, modifier: Modifier = Modifier)`
  - `MissionWeeklyBoard(missions: List<MissionProgress>, onMissionClick: (String) -> Unit, modifier: Modifier = Modifier)`
  - `MissionExpeditionCard(mission: MissionProgress, onMissionClick: (String) -> Unit, modifier: Modifier = Modifier)`
  - `MissionCompletedShelf(completed: List<MissionHistoryEntry>, expired: List<MissionHistoryEntry>, onBrowseActive: () -> Unit, modifier: Modifier = Modifier)`
  - `MissionRewardChip(reward: MissionReward, stageLabel: String?, modifier: Modifier = Modifier)`

Required tags: `missions_daily_meter`, `missions_chapters` (on the track), `missions_quest_trail`, `missions_quest_stop` (each stop), `missions_weekly_board`, `missions_completed_shelf`, `missions_reward_chip`.

- [ ] **Step 1: Build the daily meter**

Glass strip, title `missions_today_section`, `missions_progress_format(completed, total)`, one gem per mission (`total` up to 8) with filled treatment, `missions_resets_daily` as the footer. Not clickable. Tag `missions_daily_meter`.

- [ ] **Step 2: Build the chapter tabs**

Adapt the deterministic Dp-pill approach from `MissionTabRow` (do not measure text bounds). Four equal slots, `selectableGroup`, `Role.Tab`, 48dp height. Each slot: `themeMotif` icon (Daily = Today, Weekly = DateRange, Special = AutoAwesome/Star, Completed = EmojiEvents) above or beside the label, plus the count from `counts`. Hide the icon and keep the full label at `fontScale > 1.3f`; allow the label two lines. Tag `missions_chapters`.

- [ ] **Step 3: Build the quest trail**

No section header (the daily meter above owns `missions_today_section`). A `Column` with a `Canvas` vine behind the stops on the start side. Each stop is a `MissionCardShape` glass surface with a 16dp start indent, a status node on the path, `MissionIconTile` wrapped in a progress ring, title/description, `MissionProgressBar`, `MissionXpPill`. Completed stops get accent border, check and a bloomed node; the first incomplete stop pulses once per ambient loop (not per card). Each stop is `clickable(role = Role.Button)` and tagged `missions_quest_stop`; the trail root is `missions_quest_trail`.

- [ ] **Step 4: Build the weekly board**

One `MissionGlassSection`-style surface with header (`missions_weekly_section` + `missions_resets_weekly`) and three rows, separated by hairlines. Each row: icon tile, title (2 lines), progress bar + `current/target`, XP pill; clickable to detail. Tag `missions_weekly_board`.

- [ ] **Step 5: Build the expedition card**

Gilded surface: amber/gold gradient tint over glass, `MissionExpeditionCard` crest art (`ThemeAssetSlot.MISSIONS_SAPLING`), `missions_special_section` title handled by the screen, current/target, XP pill, and a dot path of `min(target, 7)` steps with the current step lit. Soft sheen animation unless reduced motion/low RAM. Clickable to detail.

- [ ] **Step 6: Build the completed shelf**

Completed rows on a warm surface (medal tile, title, cycle label, `+XP`), then the expired section with quiet rows. Preserve both `NudgeyEmptyState` branches with the existing copy and "View active missions" action. Tag `missions_completed_shelf`.

- [ ] **Step 7: Build the reward chip**

Glass pill with `+N XP` (`missions_reward_xp`) or `Level N · Stage` (`missions_level_format`) when `levelUp != null`, accent glow, tag `missions_reward_chip`. No animation inside; the screen owns enter/exit.

- [ ] **Step 8: Compile**

Run: `./gradlew :feature:missions:compileAndroidMain`
Expected: BUILD SUCCESSFUL.

- [ ] **Step 9: Commit**

```bash
git add feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionQuestComponents.kt
git commit -m "feat(missions): quest trail components"
```

---

### Task 4: Hero crest

**Files:**
- Modify: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsHeroScene.kt`

**Interfaces:**
- Produces: `MissionsHeroScene(level: Int, levelStage: MissionLevelStage, levelXp: Int, levelXpSpan: Int, xpFraction: Float, sessionsToday: Int, onLevelClick: () -> Unit, modifier: Modifier = Modifier)`.
- Tag `missions_medallion` stays on the medallion container; new tag `missions_level_badge`.

- [ ] **Step 1: Extend the signature and layout**

Add the new parameters. Inside the medallion Box, below the art, add a `Column` with:
- the level badge: `missions_level_format(level, missionLevelStageLabel(levelStage))` in a filled pill, `Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClickLabel = stringResource(Res.string.missions_level_details_cta), onClick = onLevelClick)`;
- the XP line: `missions_xp_format(levelXp, levelXpSpan)` in `labelSmall`/`textMid`.
Tag the badge `missions_level_badge`.

- [ ] **Step 2: Respect motion and font scale**

The existing `animateFloatAsState` for the ring must snap when `rememberReduceMotion()` is true. The badge and XP text must scale with font scale and must not push the medallion into the help button; keep the medallion top-anchored and grow downward only.

- [ ] **Step 3: Compile and run the existing layout test**

Run: `./gradlew :feature:missions:compileAndroidMain`
Expected: BUILD SUCCESSFUL.
Run: `ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.LayoutRegressionTest`
Expected: PASS (help/medallion still clear).

- [ ] **Step 4: Commit**

```bash
git add feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsHeroScene.kt
git commit -m "feat(missions): level crest in the hero"
```

---

### Task 5: Screen composition and reward transitions

**Files:**
- Modify: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsScreen.kt`
- Modify: `feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsComponents.kt` (delete `MissionLevelCard` only if grep shows no remaining caller)

**Interfaces:**
- Consumes: everything from Tasks 1, 3, 4.
- Produces: the composed screen; tags from Task 2; `missions_special_section`.

- [ ] **Step 1: Recompose the hero area**

Wrap `MissionsHero` in a `Box`. Pass level/XP/`onLevelClick = { showLevel = true }`. Add a font-scale-aware hero height. Overlay `MissionRewardChip` at the top center while a reward is active, with fade/slide unless reduced motion.

- [ ] **Step 2: Remove the duplicate level card**

Delete both `MissionLevelCard` calls (wide and narrow). Add `MissionDailyMeter(completed = dailyMissions.count { it.completed }, total = dailyMissions.size)` below the hero.

- [ ] **Step 3: Chapter tabs and counts**

Replace `MissionTabRow` with `MissionChapterTabs`. Counts: daily/weekly/special list sizes; Completed = `completedHistory.size + expiredHistory.size`.

- [ ] **Step 4: Compose the chapters**

- Daily: `MissionQuestTrail(daily)`, spacer, `MissionWeeklyBoard(weekly)`, spacer, `MissionSectionHeader(missions_special_section, trailing = View all, modifier = Modifier.testTag("missions_special_section"))`, then `state.specialMissions.forEach { MissionExpeditionCard(it) }`.
- Weekly: `MissionWeeklyBoard(weekly)`.
- Special: header without "View all", then all expedition cards.
- Completed: `MissionCompletedShelf(completed, expired, onBrowseActive)`.
Keep both wide and narrow branches; wide left pane = daily meter + chapter tabs, right pane = the chapter content. Preserve `missions_wide`, `missions_controls_pane`, `missions_content_pane`.

- [ ] **Step 5: Wire the reward baseline**

Use `rememberSaveable` for `primed`, `lastLevel`, `lastCompletedIds` (List<String>). On each loaded state, compute completed ids; on first run prime and return; otherwise diff, call `missionRewardFor`, store the chip, update baselines. Clear the chip with a separate `LaunchedEffect(reward)` after 2.6s so a new state emission cannot cancel the clear. No reward when returning from detail because the saved baseline already contains those ids.

- [ ] **Step 6: Fix the dialog numbers**

Show `state.levelXp` / `state.levelXpSpan` with `missions_xp_format`. Replace the next-level line with `missions_level_next_remaining(state.levelXpSpan - state.levelXp)`; when `state.isMaxLevel`, hide that line.

- [ ] **Step 7: Run the contract tests**

Run: `ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.MissionsQuestTrailTest`
Expected: PASS (3 tests).

- [ ] **Step 8: Run the existing gates**

Run: `./gradlew :app:assembleDebug :feature:missions:testAndroid :app:testDebugUnitTest`
Expected: BUILD SUCCESSFUL.
Run: `ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.LayoutRegressionTest`
Expected: PASS.
Run: `ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.AdaptiveLayoutTest`
Expected: PASS.
Run: `ANDROID_SERIAL=192.168.1.30:5555 ./gradlew :app:connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.littlebridge.nudgey.AccessibilityTargetTest`
Expected: PASS.

- [ ] **Step 9: Commit**

```bash
git add feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsScreen.kt \
  feature/missions/src/commonMain/kotlin/com/littlebridge/nudgey/feature/missions/MissionsComponents.kt
git commit -m "feat(missions): quest trail screen"
```

---

### Task 6: Verification, screenshots and independent review

**Files:** none (read-only except `build/ui-verification/`).

- [ ] **Step 1: Device pass (Forest)**

Launch on LM-F100 (`ANDROID_SERIAL=192.168.1.30:5555`). Capture top, scroll, each chapter, a detail, help, level dialog and completed empty state under `build/ui-verification/missions-redesign/final/`.

- [ ] **Step 2: Ocean pass**

Switch Settings → Appearance → Ocean, repeat the top + one of each card, then restore Forest.

- [ ] **Step 3: Independent review**

Run `pr-reviewer` and `accessibility-auditor` read-only on the diff in parallel; verify and fix confirmed findings only.

- [ ] **Step 4: Report**

List commands, exit codes, screenshots, review findings and any unverified landscape/large-font checks.

## Self-Review Notes

- Spec coverage: crest (Task 4), meter/tabs/trail/board/expedition/shelf (Task 3), screen composition + reward beats (Task 5), XP display (Task 1), tests (Tasks 1, 2, 5), verification (Task 6).
- Wide left pane intentionally has no level summary; the crest owns it.
- `MissionLevelCard` is removed from the screen in Task 5; the same task deletes the component after a grep confirms no other caller.
- Reward clearing uses a second effect keyed on the reward, so a state emission cannot cancel it.
