# 01 — Product and growth specification

## Intent

A forest is a permanent visual record of focus, not a second game the user has to maintain. The focus timer remains the source of truth. No tree death, watering chores, lost progress, ads, public competition, or punishment for missing a day. A completed tree is never overwritten by the next one. The forest only uses the forest theme in v1.

### Entry points

- Home: retain the current Start Focus CTA and daily stats. Show a compact Focus Tree card with species, stage, percent and two progress counters; tap opens Growing Tree, secondary link opens My Forest. Do not make the home screen a continuous high-framerate scene.
- Progress > Overview: replace the current static Focus Tree art with the current tree sprite and dual-metric progress. Avoid adding duplicate navigation tabs.
- My Forest: immersive exploration, camera pan, pinch zoom, center active tree, tap a tree to open its details, collection alternative.
- Completed session: once the focus record is committed, show stage advancement or a quiet tree-complete celebration. If multiple trees mature in one event, summarize them. The seed is planted by the transaction, not by the celebration button. A user may dismiss without losing anything.
- Collection: five discoverable species, all fully grown trees, tree history. No locked purchasable trees or forced monetization.

## Five species at launch

| First rotation | Species | Visual identity | Growth look | Emotional theme |
|---|---|---|---|---|
| 1 | Oak | rounded broad crown, heavy branches | acorn → two leaves → oak lobes → broad crown → thick branching → mature roots | consistency |
| 2 | Pine | tall needle silhouette | cone → needle tuft → tiered sapling → slender pine → fuller tiers → mature pine | resilience |
| 3 | Maple | warm orange-red canopy | paired samaras → red leaves → branching → saturated crown → dense foliage → twisted mature trunk | creativity |
| 4 | Cherry blossom | pink floral canopy | pit → leaves → branching → first blossoms → full bloom → mature flowering crown | mindfulness |
| 5 | Willow | drooping layered foliage | fluffy seed → leaf sprout → slender branch → drooping wisps → full curtain → mature trunk | calm |

Every species receives six authored stage silhouettes; stage 5 (complete, zero-indexed) is used permanently in the forest. No rarity gating. Oak is the starter, then the five-species order repeats. Users can eventually grow unlimited copies. A future explicit species-selection feature must persist species choice per tree and not reorder already published trees. V1 deterministic species sequence avoids choice-state complexity.

## V1 rule table (both gates required)

| Index | Stage | Completed sessions | Actual focused time |
|---:|---|---:|---:|
| 0 | Seed | 0 | 0m |
| 1 | Sprout | 2 | 50m |
| 2 | Sapling | 5 | 125m |
| 3 | Young tree | 10 | 250m |
| 4 | Mature tree | 15 | 375m |
| 5 | Fully grown | 20 | 500m (8h 20m) |

Progress = min(session bank / 20, focused seconds bank / 30000, 1). Integer seconds are authoritative; minutes are display-only. The stage is the highest threshold whose **two** values are met. Show the limiting dimension by displaying the two counters and the missing amount to next stage. Neither 20 sessions of five minutes nor one 8-hour session completes a tree. The former will earn the missing time later; the latter will earn session credits later. Users never see over-100% progress.

## Event and reward policy

A finalized focus session has a stable ID, actual active seconds (excluding pause and break), terminal `completed` boolean, and end timestamp. Consume exactly one terminal event per original session, not per pause/resume. A completed focus session of at least five actual minutes yields one session credit; any finalized focus event yields its validated active seconds, including an abandoned session. A canceled event of zero seconds yields no credits. No time is awarded for break/idle, app startup, calendar streak, ambient time, or a UI animation. The sample caps each event at 24h as a safety bound; align this with actual focus limits.

- Session counting and time are independent credit banks. On maturity subtract exactly 20 and 30000, archive the tree, plant next seed. Keep any excess in either bank. Multiple completions in a single event are valid if accumulated surplus allows them. Never award either credit twice.
- Consecutive sessions are not required. Streaks are a separate Nudgey metric.
- A completed tree's recorded credits are allocated amounts, not necessarily the set of specific sessions that happened entirely during that tree's life. Keep the event ledger for an audit. If exact per-tree event allocations are desired, add a normalized allocation table in production.
- Tree IDs in the sample are `tree-N` scoped to account; index and species stable in a single ordered ledger. Cloud reset/account merge needs owner-qualified IDs and server-authoritative sequencing.
- The new seed's stage may advance immediately if surplus from both gates is present. If both targets met again, finish that seed as another tree in the same transaction.

### Examples

1. 12 × 25m = 300m → 60%, Young tree. Next stage at 15 sessions and 375m.
2. 20 × 30m = 600m → Oak archived at 500m + 20 credits; Pine starts with 100 focused minutes and zero session credits, so the visible growth stays at seed until session count catches up.
3. 100 × 5m = 500m → Oak archived; 80 surplus completion credits await future focus time. Show retained credits, not misleading instant tree growth.
4. 19 completed 25m sessions + one abandoned 30m session → no new tree; user is one completion short, all valid time remains.
5. Duplicate delivery with identical ID and contents → no-op; same ID but different terminal payload → explicit conflict, not a silent correction.

## Long-term experience

| Trees | Focus time used at minimum | Reward |
|---:|---:|---|
| 1 | 8h 20m | First Roots; permanent tree |
| 3 | 25h | Deer appears (implemented) |
| 5 | 41h 40m | First Grove; all 5 species, squirrel appears (implemented) |
| 10 | 83h 20m | Woodland milestone (design only) |
| 25 | 208h 20m | Sanctuary milestone (design only) |
| 50 | 416h 40m | Ancient Forest milestone (design only) |
| 100 | 833h 20m | Legacy milestone (design only) |

No exponential effort curve. Fixed rules keep each tree attainable. Explore without network; add more terrain automatically as slots grow. Cosmetics can be unlocked later without changing already earned credits. First release excludes terrain editing, arbitrary placeable trees, seasonal resets, cloud weather, complex animal AI, and physical growth morphing; those are extensibility points, not delivered functions.
