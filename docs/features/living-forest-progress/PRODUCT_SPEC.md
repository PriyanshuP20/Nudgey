# Living Forest — Product Specification

## 1. Problem and opportunity

Forest is Nudgey's default theme and its emotional home. Today, completed focus sessions drive a
small session-only Focus Tree card and ambient fireflies, but the tree is not a persistent record:
it levels up on session count alone, does not account for focused time, and never becomes a
collection the user can revisit.

The Living Forest turns focus into a **permanent, visible place**:

- one tree grows at a time;
- growth requires both consistent sessions and real focused time;
- a finished tree joins My Forest forever;
- a new seed begins automatically.

The feature should make progress feel earned without becoming a second game. Focus remains the
only input. There is no watering, feeding, decay or punishment.

## 2. Goals

1. Make Forest-theme progress glanceable on Home in under two seconds.
2. Reward both consistency (sessions) and depth (focused minutes).
3. Give completed work a permanent, explorable record.
4. Keep the loop calm: no streak pressure, tree death, public comparison or monetized trees.
5. Preserve existing progress by backfilling completed focus history once, safely and idempotently.
6. Ship behind a flag with no new permissions and no network dependency.

### Non-goals

- No changes to the focus timer, break timer or session rules.
- No cloud forest sync, account merge or cross-device ordering in V1.
- No abandoned-session credit in V1; Nudgey has no canonical abandoned-session record today.
- No tree trading, rarity, purchases, ads, social feed or leaderboards.
- No terrain editing, arbitrary placement or user-selected species in V1.
- No living forest scene on Home; Home gets a compact static portrait.
- No non-Forest theme UI. Ocean keeps Tide Garden; other themes keep the existing tree card.

## 3. Users and jobs

| User | Job |
| --- | --- |
| New Forest user | “Show me that my first focus sessions are building something.” |
| Consistent short-session user | “Let my five-minute sessions count toward time, but don't let them instantly finish a tree.” |
| Deep-focus user | “Let my long sessions matter, but don't let one marathon finish the whole forest.” |
| Returning user | “Show me everything I've already earned; don't reset me.” |
| Collector | “Let me revisit the trees I finished and see how many are in my forest.” |
| Accessibility user | “Let me read my progress and browse my forest without needing pinch/pan.” |

## 4. Mental model

```text
completed focus session
        ↓
session credit (if ≥ 5 focused minutes) + focused-time credit
        ↓
active tree banks
        ↓
both banks reach a stage threshold → stage advances
        ↓
both banks reach 20 sessions / 30,000 seconds → tree is complete
        ↓
completed tree is archived permanently; banks subtract the cost; next species seed starts
```

The forest is a **record**, not a habit chore. Missing a day changes nothing. There is no tree death,
wilting, decay, streak requirement or loss of previous trees.

## 5. Growth rules — V1

A tree is complete at **20 eligible completed sessions** and **30,000 focused seconds** (500 minutes
/ 8 h 20 min). Both gates are required at every stage.

| Stage | Index | Sessions | Focused time |
| --- | ---: | ---: | ---: |
| Seed | 0 | 0 | 0 min |
| Sprout | 1 | 2 | 50 min |
| Sapling | 2 | 5 | 125 min |
| Young tree | 3 | 10 | 250 min |
| Mature tree | 4 | 15 | 375 min |
| Fully grown | 5 | 20 | 500 min |

**Displayed progress** = `min(session bank / 20, focused seconds / 30,000, 1)`. The stage is the
highest threshold whose session **and** time targets are both met. The UI always shows both counters
and the next missing amount, so the user can see which dimension is limiting.

### 5.1 Credit policy

| Event | Session credit | Time credit |
| --- | ---: | ---: |
| Completed focus session, ≥ 5 focused minutes | 1 | Full focused duration |
| Completed focus session, < 5 minutes | 0 | Full focused duration |
| Abandoned/cancelled session | 0 | 0 in V1 (not persisted) |
| Break, idle, app-open time, timer animation | 0 | 0 |
| Duplicate completion of the same session ID | 0 | 0 |
| Imported/synced completed session not yet applied | Same rules | Same rules |

- A session credit is based on **completed** status and a minimum of 300 focused seconds.
- Focused seconds are the session's completed focus duration; breaks and paused/idle time are not
  included. Nudgey's completed session `durationMillis` is the authoritative source.
- Session IDs are stable and unique. The projector never awards the same session twice.
- There is no daily cap and no streak requirement; surplus banks carry into the next tree.
- A single event can complete more than one tree only if both banks already contain enough surplus.
  The UI summarizes multiple completions rather than stacking dialogs.

### 5.2 Worked examples

1. **12 × 25 min, all completed** → 12 sessions / 300 min → Young tree (10/250), next at 15/375.
2. **20 × 30 min** → 20 sessions / 600 min → Oak completes; 100 min carries over; Pine starts at
   0 sessions / 100 min and remains Seed until session credits catch up.
3. **100 × 5 min** → 100 sessions / 500 min → **one** Oak completes; 80 session credits carry
   into the next tree, which starts at 0 min and needs 20 sessions plus 500 min. A five-minute
   session always counts, but it still takes 20 of them plus the time gate for each tree.
4. **19 × 25 min + one 60 min abandoned** → 19 sessions / 475 min → no completion (and, in V1, the
   abandoned time is not stored). The user is one session short.
5. **One 8-hour session** → 1 session / 480 min → Mature tree at most; the session gate still needs
   19 more eligible sessions. Long work is respected but cannot skip consistency.

### 5.3 Stage and species rules

- Species rotation: **Oak → Pine → Maple → Cherry blossom → Willow → Oak …**
- The first tree is always Oak. Species are assigned when a tree is planted and never change.
- A completed tree is permanent. Its species, completion date, allocated credits and rule version
  are stored for the detail sheet.
- Completed trees are never overwritten or removed by later progress.
- Up to unlimited trees are supported by the data model; the scene uses culling and LOD for large
  collections.

## 6. What the user sees

### 6.1 Home — Forest theme only

A compact glass card below the check-in/App Limits block and above the Start Focus card:

```text
┌────────────────────────────────────────────┐
│  [Oak stage art]  Your living forest       │
│                   Oak · Young tree         │
│                   12 / 20 sessions         │
│                   300 / 500 min            │
│                   █████████░░░  60%        │
│                   My forest ›              │
└────────────────────────────────────────────┘
```

- Static portrait; no continuous scene animation on Home.
- Tap the card → **Growing Tree**.
- “My forest” link → **My Forest**.
- No card when `Feature.LIVING_FOREST` is off, when the active theme is not Forest, or when the
  feature has no data yet? The seed state still shows the card after the first completed session;
  before any session, the card may show a “Plant your first tree” seed state. Product decision:
  show the seed card in Forest whenever the feature is enabled, so the feature is discoverable.
- The existing Home stats (focus time today, streak) remain unchanged.

### 6.2 Progress — Overview

- **Forest theme:** replace the session-only Focus Tree card with the Living Forest card. It shows
  the active species/stage, both counters, the limiting dimension and a “View forest” action.
- **Ocean / Ocean Light:** Tide Garden is unchanged.
- **Simple Light / Charcoal / Plain Dark / System-dark Forest?:** keep the current generic tree card.
  The living forest data still accrues while another theme is active, but no living forest card is
  shown outside Forest.
- No duplicate “Focus Tree” card appears alongside the new card in Forest.

### 6.3 Growing Tree screen

A focused, single-tree view:

- Full-screen forest scene with the active tree at its current stage, root-pinned and centered.
- Species name, stage name, stage rail (six stages), dual counters, progress percent.
- “Next: Sapling — 3 more sessions and 25 more minutes.”
- “Start focus” CTA (existing timer action) and “My forest” link.
- If the forest has completed trees, a small “3 trees in your forest” strip.
- Reduced motion: static tree, no wind/fireflies; stage change crossfades or cuts.

### 6.4 My Forest

- A permanent collection of completed trees plus the active tree.
- V1 scene: 2.5D ground, trees sorted by root depth, camera pan/zoom, tap tree for details.
- Controls: recenter on active tree, zoom in/out, collection toggle.
- **Collection view** is always available as a non-gesture alternative: a virtualized list/grid of
  trees with species, completion date and tree number. This is the accessibility and fallback path.
- Empty state: “Your first tree is still growing. Finish a focus session to give it light.”
- One tree: the scene centers it; the collection toggle is still available.
- Many trees: culling, LOD and stable layout; no layout jump when a new tree is added.
- Wildlife unlocks (deer at 3 trees, squirrel at 5) are decorative and skippable; they do not alter
  growth or rewards.

### 6.5 Tree detail

Bottom sheet or detail panel:

- Species art (fully grown), tree number, planted/completed dates.
- “Grown with 20 sessions and 8 h 20 min of focus.”
- Rule version (internal) and forest total.
- “This tree is permanent” reassurance.
- No destructive actions. Trees cannot be deleted individually in V1; global data deletion clears
  the forest.

### 6.6 Completion celebration

The existing focus completion screen gains a quiet forest section:

- **Stage advance:** “Your Oak is now a sapling.” with the new stage portrait.
- **Tree complete:** “Your Oak is home. A Pine seed is waiting.” with forest count.
- **Multiple trees:** “3 trees joined your forest.” summarized in one card.
- **No growth:** no forest section; the normal completion screen is unchanged.
- The celebration is dismissible and never gates the reward. Progress is committed before the
  celebration renders. Recomposition cannot re-award credit.
- Backfilled trees do not trigger a burst of celebrations; the first enable shows a single
  “Your forest is ready” summary.

### 6.7 Feature-off / loading / error

- Flag off: no forest card, no routes, no projection; existing tree card remains.
- Loading: skeleton card, not a blank or zeroed forest.
- Asset load failure: static fallback portrait from the stage art or a neutral seed illustration;
  the numeric progress remains usable.
- Database projection failure: show a calm “Your forest couldn't update” card with Retry; preserve
  the database and never reset progress automatically.

## 7. Existing-user migration

The current Progress Focus Tree is a display-only session level: `totalSessions / 20`. It is not a
persisted tree and has no time dimension. The new forest will be built by replaying **all completed
focus sessions** through the V1 rules.

Rules:

1. Backfill once when the feature is first enabled (or first loaded after enablement).
2. Sort by `completedAtEpochMs` ascending, then stable session ID.
3. Insert each processed session into the forest ledger exactly once.
4. Apply the same dual-gate engine as live sessions.
5. Do not show per-tree celebrations for backfilled history; show a one-time summary.
6. The old session-only level is not copied as a tree. No new tree is fabricated.
7. Sessions remain in focus history and exports; nothing is deleted.

**One-time explainer copy (draft):** “Your forest grows from both focus sessions and focused time.
Your past sessions have been planted. Short sessions still count toward time, but a tree also needs
consistent sessions to grow.”

**Migration risk:** a user with many sub-5-minute or very short sessions may see fewer completed
trees than their old session-only level suggested. That level was a UI projection, not a permanent
asset. The explainer must be kind and must not say “lost”, “reset” or “failed”. If research shows
this is a major trust issue, revisit a one-time grandfather grant; it is not the default.

## 8. Entry points and navigation

| Entry | Destination | Notes |
| --- | --- | --- |
| Home Living Forest card | `forest/growing` | Primary glance and action |
| Home “My forest” link | `forest/world` | Secondary link |
| Progress Overview card | `forest/growing` | Forest theme only |
| Progress “View forest” | `forest/world` | Collection |
| Focus completion forest section | `forest/growing` / `forest/world` | Optional “See your forest” |
| Tree tap in My Forest | Detail sheet | No new route required in V1 |
| Deep link (optional) | `nudgey://forest` | Future; not required for V1 |

Navigation remains full-screen with existing back behavior. No new bottom-navigation tab.

## 9. Copy and tone

- Calm, specific, non-competitive. Never “You failed”, “Your tree died”, “Don't lose your streak”.
- Show numbers only when useful: “12 of 20 sessions · 300 of 500 min”.
- Celebrate quietly: “Your Oak is home.” rather than confetti language.
- Species and stage names are localized; tree art contains no text.
- Use “focused time” or “focus minutes”, not “screen time”, for forest credit.
- The forest is “yours”, not a score to optimize.

Draft strings (English; final keys in the implementation):

```text
home_forest_title        Your living forest
home_forest_meta         %1$s · %2$s
home_forest_sessions     %1$d / %2$d sessions
home_forest_minutes      %1$d / %2$d min
home_forest_view         My forest
forest_growing_title     Your %1$s
forest_next_stage        Next: %1$s — %2$d more sessions and %3$d more minutes
forest_tree_complete     Your %1$s is home
forest_new_seed          A %1$s seed is waiting
forest_my_forest         My forest
forest_tree_count        %1$d trees
forest_empty_body        Your first tree is still growing. Finish a focus session to give it light.
forest_detail_grown      Grown with %1$d sessions and %2$s of focus
```

## 10. Success metrics

Measure locally/aggregate only; no session-level analytics without consent.

- Feature enablement rate among Forest-theme users.
- Home card tap-through to Growing Tree and My Forest.
- First tree completion rate and median sessions/time to first tree.
- Stage advancements per active user per week (aggregate).
- Backfill success/error counts (no duration payloads).
- Retention correlation: forest users vs non-forest users (aggregate cohorts, opt-in analytics).
- Performance: cold start, Home scroll jank, My Forest frame time, crash-free sessions.

Do not optimize for “trees per day” or streak pressure. The north star is meaningful focus, not
collection speed.

## 11. Rollout

1. **Flag off** in production; docs and tests land first.
2. **Internal** builds on SM-X115/LM-F100 with the flag on; verify backfill, visuals, performance.
3. **Beta / Forest cohort** via server flag; monitor crashes and performance.
4. **100% of Forest-theme users** when stable; keep the flag as a kill switch.
5. If disabled, stop UI/projection but retain forest tables; re-enabling catches up new sessions.

## 12. Acceptance criteria

- [ ] A completed session ≥ 5 min advances both banks by 1 and its duration.
- [ ] A completed session < 5 min adds time but no session credit.
- [ ] Thresholds require both gates at every stage.
- [ ] Tree completion archives the tree, subtracts exact costs, plants the next species and carries
      surplus.
- [ ] Five trees produce Oak, Pine, Maple, Cherry, Willow in order; the sixth is Oak.
- [ ] Duplicate session IDs never award twice; conflicting payloads are rejected without data loss.
- [ ] Existing completed history backfills idempotently and does not fabricate trees.
- [ ] Forest data is included in export and delete-all.
- [ ] Home/Progress cards only appear in Forest with the flag on.
- [ ] Completion celebration is shown at most once per actual growth and never gates credit.
- [ ] Reduced motion, TalkBack, 200% text and the collection fallback are usable.
- [ ] Feature-off is a no-op; re-enable preserves the forest.
- [ ] No new Android permissions and no network calls.

## 13. Open decisions

| Question | Recommendation | Owner |
| --- | --- | --- |
| Credit abandoned focus time? | No in V1; add later only with a canonical terminal-session record | Product + tech |
| Grandfather old session-only levels? | No; explain the dual gate; revisit only if data shows harm | Product |
| Ship immersive My Forest in V1? | Phase it: collection view first; world map behind `LIVING_FOREST_WORLD` | Design + perf |
| Species choice? | Deterministic rotation in V1 | Product |
| Remote rule config? | No; V1 rules pinned and versioned; add validated config later | Tech |
| Cloud sync? | Local-only V1; sync after backend ordering/consent design | Product + backend |
| Home placement | Below check-in/App Limits, above Start Focus | Design |
