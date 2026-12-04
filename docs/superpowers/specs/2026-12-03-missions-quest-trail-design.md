# Missions — Quest Trail redesign

Date: 2026-12-03
Status: draft (awaiting approval)
Scope: Missions tab, Forest first, Ocean via theme tokens

## Intent

The Missions hero is already alive, but the body reads as a settings list: a plain
level strip, a standard tab row, and six near-identical glass cards (icon, title,
one line, bar, XP pill). Daily, Weekly and Special share one recipe, so nothing has
its own identity and the only reward moment is a static `+50 XP` pill.

Make the screen feel like a living expedition in the grove: a level crest, a quest
trail, a weekly board and a golden expedition, with reward feedback that is earned
from real mission completion.

## Goals

- Rebuild the body into three distinct rhythms: Daily Quest Trail, Weekly Quest
  Board, Golden Expedition.
- Turn the hero into the level crest: XP ring, level/stage badge, XP numbers, and a
  tap target for the existing level dialog.
- Replace the standalone level card with a real daily-quest meter (`0 of 3`).
- Upgrade tabs into chapter tabs with real mission counts.
- Add one coherent reward beat when a mission completes and when the level rises.
- Keep every action, tab, section, tag and navigation destination.
- Forest first; Ocean works through palette/theme tokens only.

## Non-goals

- No new currency, shop, loot box, energy, or invented mission content.
- No changes to mission rules, XP awards, claim rules or level thresholds.
- No new navigation destinations; cards still open `MissionDetailScreen`.
- No changes to the locked bottom navigation.
- No server/API changes.

## Anti-goals

- Badges or coins that do not map to real state.
- Confetti on every tap.
- Horizontal-only content that hides missions.
- Motion that ignores reduced-motion or low-RAM.
- Losing the existing layout/a11y invariants.

## Constraints and contracts

- `MissionsUiState` is the only data source: `totalXp`, `level`, `levelStage`,
  `nextLevelXp`, `dailyMissions`, `weeklyMissions`, `specialMissions`,
  `completedHistory`, `expiredHistory`, `sessionsToday`, `loaded`.
- `MissionCenter` / `MissionsViewModel` business logic is unchanged, except the
  additive `levelStartXp` described below.
- Keep test tags: `missions_medallion`, `missions_help`, `missions_back`,
  `missions_wide`, `missions_controls_pane`, `missions_content_pane`.
- Keep `missions_help` free of the medallion (LayoutRegressionTest).
- Keep card tap → detail, help dialog, back, level dialog, tab switching,
  "View all", completed/expired empty states.
- Existing components (`MissionGlassSection`, `MissionIconTile`,
  `MissionProgressBar`, `MissionXpPill`, `MissionDialog*`) are the base language;
  extend rather than replace where possible.
- `MissionsPage` scroll container and wide two-pane structure are preserved.

## Approaches considered

- **A — Quest Trail (chosen).** One continuous world; daily missions are stops on a
  vine path, weekly is a single board, special is a golden expedition. Strongest
  structural change while keeping vertical readability and real-data gamification.
- **B — Grove Board.** Distinct card shapes per section but still a list. Safer,
  less of a transformation.
- **C — Expedition Map.** Illustrated map with markers. Strong identity but
  nested horizontal scrolling, hidden content and art cost. Rejected.

## Design

### 1. Hero → Level Crest

Keep `MissionsHeroScene` and its grove/reef, wind, leaves, motes, growth ring and
drifting sapling. Add:

- `level`, `nextLevelXp`, `totalXp` and `onLevelClick` to the scene.
- A **level badge and XP** rendered by the screen at the hero's bottom end, next
  to the medallion at normal text (inside the hero, 48dp touch): `Level 1 ·
  Seedling` (`missions_level_format`) + within-level XP. Above 1.3x the medallion
  is dropped and the crest stacks under the title so nothing can overlap or be
  occluded. At max level the XP span is zero and only the pill shows.
- **XP numbers** inside the lower part of the ring: within-level XP,
  `20 / 150 XP` (`missions_xp_format`), matching the ring exactly.
- The medallion becomes a button (`Role.Button`, `onClickLabel` =
  "View level details") that opens the existing level dialog. The ring is the
  affordance; add a small chevron/tap ripple.
- Keep `missions_medallion` on the medallion container; keep it clear of the help
  button.

The hero keeps the title/subtitle. Height stays 326dp portrait, with a
font-scale-aware height increase and a smaller medallion above 1.3× so the badge
and text cannot collide. Wide layout keeps the existing scene at its current size.

### 2. Daily meter (replaces the level card)

A compact glass strip below the hero:

```
Today's quests                       0 of 3
◆ ◇ ◇                                 Resets daily
```

- Gems = one per daily mission; filled when completed. Real count only.
- The strip is not clickable; it is the daily summary.
- This removes the duplicate "Level 1 · Seedling / 0/100 XP" card that repeats the
  hero.

### 3. Chapter tabs

Replace `MissionTabRow` with `MissionChapterTabs`:

- 4 equal segments: Daily, Weekly, Special, Completed.
- Each shows an icon, the label and a small count (real list size; Completed =
  completed + expired).
- Sliding pill follows the selected index (same deterministic approach as the
  Progress segmented control, not measured bounds).
- Large font (>1.3×): icons hide and labels keep full text, two-line wrap allowed.
- Semantics: `selectableGroup`, `Role.Tab`, selected state; count is included in
  the spoken label.

### Chapter composition (decided)

- **Daily (overview):** Daily Quest Trail + Weekly Quest Board + Golden
  Expedition with "View all". This preserves today's overview behavior.
- **Weekly:** the Weekly Quest Board only.
- **Special:** all Golden Expedition cards.
- **Completed:** Trophy shelf + expired history.

"View all" in Daily still switches to the Special chapter.

### 4. Daily Quest Trail

`MissionQuestTrail` renders `state.dailyMissions` as stops on a vertical vine:

- A decorative Canvas path runs behind the cards on the start side, connecting
  nodes. Nodes are not focusable.
- Each stop is a `MissionQuestStop`: a glass stone with a status node on the path,
  the existing `MissionIconTile`, title, description, a **progress ring around the
  tile** plus the existing linear bar (or ring only when compact), and an XP gem.
- Status:
  - completed → accent border, bloomed node, check, XP gem lit;
  - next incomplete → soft pulsing halo on the node and tile;
  - later → quiet node.
- The trail is a single column. Cards keep full width minus a 16–20dp path indent;
  no alternating offsets (readability).
- Tap → detail, unchanged.
- Empty list → existing empty-state copy pattern.

### 5. Weekly Quest Board

`MissionWeeklyBoard` is one glass surface containing three rows (not three cards):

- Header: "Weekly Missions" + "Resets weekly".
- Each row: icon tile, title (2 lines), a segmented 5-step/3-step/120-step progress
  expressed as a bar with a big percentage or `x / y` on the end, XP gem.
- Completed rows get the bloom treatment.
- Rows are individually clickable and open the detail screen.
- On wide, the board can use two columns; on narrow it stays a single surface.

### 6. Golden Expedition (Special)

`MissionExpeditionCard`:

- Gilded glass surface (amber/gold accents), existing sapling art as a tinted
  crest, a real N-step path (target steps, capped at 7 visible dots for larger
  targets), current step lit.
- Big `+500 XP` reward, progress `0 / 7`, title/description.
- Soft moving sheen; static under reduced-motion/low-RAM.
- "View all" in the Daily tab still switches to the Special chapter.
- Multiple special missions render as stacked expedition cards; the first is the
  featured one.

### 7. Completed → Trophy shelf

- Completed entries become a **trophy shelf**: rows with a medal, title, cycle
  label and `+XP`, on a warm glass surface.
- Expired entries keep the quiet history styling.
- Empty states are preserved with the existing NudgeyEmptyState and copy.
- No new actions.

### 8. Reward beat

Derived from state transitions only:

- When one or more missions flip to completed in a single state emission, the
  existing per-card celebrations play, plus one screen beat: a single `+N XP`
  chip (N = sum of those missions' rewards) rises toward the crest and fades; the
  ring animates via its existing `animateFloatAsState`.
- When `level` increases, the crest flashes once and shows a "Level N · Stage"
  chip for ~2.5s instead of the XP chip. No persistent new UI.
- Baseline lifetime (decided at review): it lives only while the Missions
  composition is alive (`remember`, not `rememberSaveable`). Opening the tab,
  restoring it, rotating, or returning from the detail screen re-primes from the
  current state, so no beat fires for work done elsewhere. Within one continuous
  composition a completion still gets its beat; a mission confirmed in detail
  does not replay on return.
- Reward chip is announced politely (`liveRegion = Polite`).
- Under reduced motion: no flight/particles; show the chip and update the ring
  without animation.

## Truthful XP display (decided: within-level everywhere)

`experienceProgress` currently computes `totalXp / nextLevelXp`. That is only
correct at level 1; at level 2 (120/250) it shows 48% instead of 13%. The fix is
consistent, not ring-only:

- `MissionCenter.levelFor` exposes `levelStartXp` (additive field on
  `MissionsUiState`).
- Ring progress = `(totalXp - levelStartXp) / (nextLevelXp - levelStartXp)`,
  clamped, and `1f` when `nextLevelXp <= levelStartXp`.
- The crest and level dialog show within-level XP with the existing
  `missions_xp_format`: `20 / 150 XP`.
- The dialog's next-level line uses a new string
  `missions_level_next_remaining` = "%1$d XP to next level".
- Pure helper + unit tests for level 1, level 2, and the max-level guard.
- No rule or XP change.

This is a display correctness fix and part of making progression meaningful.

## Motion and performance

- Use existing `NudgeyMotion` tokens, `rememberReduceMotion`, `LocalNudgeyLowRam`.
- One ambient animation per screen (hero already owns it); the trail/board must not
  add per-card infinite animations beyond the single "next" pulse and expedition
  sheen.
- All decorative Canvases draw behind content; no recomposition per frame outside
  the existing hero.
- Haptics: reuse `NudgeyHaptic.MISSION_CLAIM` for confirm; add a light haptic on
  level-up only if it does not fire on first load.

## Accessibility and responsiveness

- Decorative paths/nodes: no semantics. Cards remain the semantic unit with all
  text.
- Chapter tabs: selectable group, Role.Tab, 48dp targets.
- Hero level button: label + `onClickLabel` (`missions_level_details_cta`), 48dp
  touch area.
- Reward chip: polite live region; not focusable.
- Contrast: critical text uses `textHigh`/`textMid`; no `textLow` for counts.
- Large font: hero height grows; above 1.3x the medallion is hidden, the crest
  stacks under the title, chapter icons hide and the tab height scales with text
  (60dp + 36dp per font step); the trail keeps its indent.
- Wide (`LocalWideContent`): hero full width; left pane = daily meter + chapter
  tabs; right pane = active chapter content. There is no separate level/XP
  summary — the crest owns level and XP in both layouts. Tags unchanged.
- RTL: trail path mirrors; chevrons use AutoMirrored icons.

## File plan and ownership

- `feature/missions/.../MissionQuestComponents.kt` (new): daily meter, chapter
  tabs, quest trail, weekly board, expedition card, trophy shelf, reward chip.
- `feature/missions/.../MissionsHeroScene.kt`: crest badge, XP text, tap target,
  level flash hook.
- `feature/missions/.../MissionsScreen.kt`: composition, state derivation, reward
  transitions, removal of the level card, wide/narrow layouts.
- `feature/missions/.../MissionsComponents.kt`: small additions only (shared
  shapes/pills); do not duplicate.
- `feature/missions/.../MissionModels.kt` + `MissionCenter.kt`: `levelStartXp`
  and truthful progress (additive).
- Localization: 2 new strings (`missions_level_details_cta`,
  `missions_level_next_remaining`); reuse `missions_today_section`,
  `missions_progress_format`, `missions_xp_format` and the tab strings otherwise.
- Tests: `feature/missions/src/commonTest` for progress math;
  `app/src/androidTest` for chapter switching, detail navigation, daily meter and
  tag presence.

No two agents edit the same file: hero agent owns `MissionsHeroScene.kt`;
screen agent owns `MissionsScreen.kt`; components agent owns the new file; model
agent owns `MissionModels.kt`/`MissionCenter.kt`; tests agent works after code.

## Verification

- `:app:assembleDebug`
- `:feature:missions:testAndroid`
- `:app:testDebugUnitTest`, `:core:designsystem:testAndroidHostTest`
- Instrumented: `LayoutRegressionTest`, `AdaptiveLayoutTest`,
  `AccessibilityTargetTest` on LM-F100 (`ANDROID_SERIAL=192.168.1.30:5555`).
- Device pass, Forest: top, scroll, tab switch, card → detail, back, help, level
  dialog, View all, Completed empty/non-empty; screenshots under
  `build/ui-verification/missions-redesign/<run>/`.
- Ocean pass: hero + one of each card; no layout difference.
- Independent read-only review (pr-reviewer + accessibility-auditor) before
  reporting.

## Left to the builder

- Exact path curvature, node geometry, glass tints and sheen values.
- Whether the daily trail shows a ring or a bar inside each stop (keep both if it
  reads well).
- Two-column weekly board on wide screens.
- Reward-chip styling and wording (reuse `missions_reward_xp`).
- Test file names and tag names not already in use.
