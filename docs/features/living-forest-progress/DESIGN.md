# Living Forest — UX & Visual Design

Design intent for the Forest-theme progress system. Reuse Nudgey's existing brand, glass, type and
motion systems — no new palette, font or decorative language.

## 1. Principles

1. **A record, not a chore.** The forest remembers focus; it never demands watering, feeding or
   daily attendance.
2. **Both kinds of effort are visible.** Sessions and focused time are shown together; the limiting
   dimension is named, not hidden.
3. **Quiet celebration.** A tree completing is a meaningful moment, not a casino.
4. **Permanent.** A completed tree is never lost, overwritten or decayed.
5. **Forest-native.** The feature belongs to the Forest theme; Ocean keeps its Tide Garden identity.
6. **Accessible by default.** Every scene has a text/list path; no gesture-only progress.

## 2. Visual direction

### Palette

Use `nudgeyTheme().palette` values. The kit's art palette maps to the Forest tokens:

| Role | Kit reference | Nudgey token guidance |
| --- | --- | --- |
| Forest night | `#071C14` | existing Forest screen backdrop |
| Emerald glass | `#123327` | `palette.glassTintTop/Bottom` |
| Active lime | `#B0F76C` | `palette.accent` / `accentInk` |
| Muted moss | `#B5CABB` | `palette.textMid` |
| Warm light | `#FFE7A0` | existing warm/amber accent for completion |
| Soil | warm brown | stage art only, not a UI token |

No hardcoded colors in screens except art asset content and the existing `theme-allow` sheen.

### Typography

- Home card: `titleSmall` / `labelSmall`, `titleMedium` for the species.
- Growing Tree: `displaySmall` for the species, `titleMedium` for stage, `labelMedium` for counters.
- My Forest: native Compose labels above the scene; no text baked into art.
- Progress card: `titleSmall`/`labelMedium`, consistent with the existing Focus Tree card.

### Glass

- Home card: `nudgeyGlassSurface` or the static glass token, not the full animated glass.
- Growing Tree scene: a full-bleed forest scene with a glass bottom control panel.
- My Forest: full-bleed scene; controls in small glass circles/pills; bottom sheet for detail.
- The scene is the hero; keep UI chrome restrained.

## 3. Information architecture

```text
Home (Forest)
  └── Your living forest card ── Growing Tree
        └── My forest › ─────── My Forest
              ├── scene / collection toggle
              └── tree tap → Tree detail sheet

Progress (Forest)
  └── Living Forest card ─────── Growing Tree / My Forest

Focus completion
  └── optional “Your tree grew” card ── Growing Tree / My Forest
```

No bottom-navigation tab changes. Forest routes are full-screen with back navigation, like App
Limits.

## 4. Screen specifications

### 4.1 Home card

**Placement:** Forest theme, flag on, below the check-in and optional App Limits card, above the
Start Focus card.

**Size:** full width, approximately 124–140 dp high, glass card. On wide tablets it occupies the
left column with the same width as the check-in/Focus cards; the right column is unchanged.

**Anatomy**

```text
┌──────────────────────────────────────────────────────┐
│  [tree portrait 64–80 dp]  Your living forest        │
│                            Oak · Young tree          │
│                            12 of 20 sessions          │
│                            300 of 500 min             │
│                            ██████████░░░  60%         │
│                            My forest ›               │
└──────────────────────────────────────────────────────┘
```

- Portrait: static stage sprite on a transparent/soft glow, right- or left-aligned; no wind.
- Title: “Your living forest”.
- Meta: “Oak · Young tree”.
- Two counters, not a single ambiguous number. If one gate is limiting, show it in the next-stage
  line: “Next: Mature tree — 3 more sessions and 75 more minutes”.
- Progress bar uses `palette.accent`; if complete is pending, use the completion accent.
- Tap the card → Growing Tree; the “My forest ›” text link → My Forest. Make the whole card
  clickable with a separate link semantics for the secondary action.
- Seed state: small seed portrait, “Oak seed”, “Your first tree starts with your next focus.”
- Just completed state: a brief border/sheen pulse on first render after completion, then static.
- Feature off / non-Forest: no card.

**Accessibility**

- Merged content description: “Your living forest. Oak, young tree. 12 of 20 sessions, 300 of 500
  minutes. 60 percent. My forest.”
- The secondary link is a separate accessible action, not hidden in the merged card.
- Tap targets ≥ 48 dp; 200% text stacks the counters and next-stage line.

### 4.2 Progress Overview card (Forest)

Replace the existing `FocusTreeCard` in Forest with the Living Forest card:

- Same card position and height budget as the current Focus Tree card; adapt the height for two
  counters and a next-stage line.
- Active tree portrait on the right, text on the left; glass scrim under text.
- Title “Your Living Forest”; meta species/stage; counters; percent; “View forest”.
- If no sessions yet: seed state with “Start your first tree”.
- Ocean: Tide Garden unchanged. Other themes: existing Focus Tree card unchanged.
- Do not show both the old and new card in Forest.

### 4.3 Growing Tree

Full-screen route `forest/growing`.

```text
┌───────────────────────────────────────┐
│ ‹ back                    My forest › │
│                                       │
│            [forest scene]             │
│               active tree             │
│               root-pinned             │
│                                       │
│  OAK · YOUNG TREE                     │
│  Your Oak                             │
│  ┌─────────────────────────────────┐  │
│  │ 12 of 20 sessions   ██████░░░   │  │
│  │ 300 of 500 min      ██████░░░   │  │
│  │ Next: Mature tree               │  │
│  │ 3 sessions · 75 min             │  │
│  └─────────────────────────────────┘  │
│  [ Start focus ]        [ My forest ] │
└───────────────────────────────────────┘
```

- Scene: active tree centered, ground/shadow, soft sunlight, a few fireflies/leaves. No other
  completed trees in the hero unless the user opens My Forest.
- Stage rail: six small labeled nodes (Seed → Fully grown), current node highlighted; the rail is
  scrollable/wrappable at 200% text. It can live under the title or in a collapsible “Stages” row.
- Counters are independent bars with explicit values; progress percent is the lower of the two.
- Next-stage hint names the missing dimension(s), e.g. “3 more sessions and 75 more minutes”.
- “Start focus” uses the existing focus CTA/duration action; no new timer.
- “My forest” opens the collection.
- If a stage advance is pending from a just-completed session, show a one-time crossfade or a
  “New stage” chip; reduced motion uses a cut.
- Back returns to the previous screen (Home/Progress).

### 4.4 My Forest

Full-screen route `forest/world`.

> Implementation note: the immersive Canvas scene is now implemented, with the collection grid
> available as the accessible alternative. `LIVING_FOREST_WORLD` remains reserved for a future
> richer world mode; the current scene is always available when the master flag is on.

- Scene: ground, pond, root shadows, completed trees + active tree, props, optional wildlife.
- Camera: pan, pinch zoom, recenter; zoom 0.45–3.2 relative. No rotation.
- Controls:
  - Recenter on active tree (bottom-right).
  - Zoom in/out (bottom-right, accessible buttons).
  - Collection/list toggle (top-right or bottom-left).
- Tree tap: select, show name plate, tap again or “Details” opens the tree sheet. The active tree
  has a soft lime ring; completed trees have no ring.
- Collection view: virtualized list/grid with mature tree portrait, species, tree number, completion
  date. This is the primary non-gesture/accessibility path.
- Empty state: a seed in the center with “Your first tree is still growing.”
- One tree: center it; the collection toggle remains.
- Many trees: no layout jump when a new tree is added; new completed tree appears at its stable
  slot; the active tree moves to the next slot.
- Wildlife: deer at 3 completed trees, squirrel at 5; decorative, no interaction required. A small
  “New in your forest” chip can acknowledge the unlock once.
- Reduced motion: no wind/fireflies/particle drift; static sprite composition; camera still works.

### 4.5 Tree detail sheet

A bottom sheet (not a full screen) with:

- Mature stage art / portrait header.
- “Oak · Tree 3”.
- “Planted 12 Oct 2026 · Completed 2 Nov 2026”.
- “Grown with 20 sessions and 8 h 20 min of focus.”
- “Permanent — this tree stays in your forest.”
- Close button. No delete action in V1.
- If the tree is the active one: “Still growing” and the counters, with “Open growing tree” action.

### 4.6 Completion celebration

Integrate into the existing focus completion screen, after the main completion content:

- Stage up: glass card with the new stage portrait, “Your Oak is now a young tree”, one line of
  encouragement, optional “See your forest”.
- Tree complete: “Your Oak is home. A Pine seed is waiting.” with the completed tree portrait and
  forest count.
- Multiple trees: one card, “3 trees joined your forest”, with a compact row of species portraits.
- No growth: do not add a card.
- Never block “Done”; the card is dismissible and secondary to the focus result.
- Do not animate confetti or particles; a soft halo/sheen is enough.
- Backfill: no per-tree burst. A single “Your forest is ready” intro card on first open.
- The celebration reads the committed forest result, not a recomposition counter.

### 4.7 Loading, error, empty

| State | Treatment |
| --- | --- |
| Loading | Skeleton card with a soft tree silhouette; no zeroed counters |
| No sessions | Seed portrait, “Your first tree starts with your next focus” |
| Forest empty | Empty-state scene with seed and start-focus action |
| Backfill running | “Planting your past focus…” quiet progress; no fake tree animation |
| Projection error | Calm error card, Retry; keep existing forest visible if available |
| Asset failure | Static stage placeholder/seed; counters and CTA remain |
| Flag off | No forest UI; existing tree card remains |

## 5. Motion and haptics

- Home card: no continuous animation; a 180–240 ms sheen on first appear only.
- Stage crossfade: 550 ms (kit), `0 ms` with reduced motion.
- Tree completion: gentle scale/opacity reveal, no confetti; use `NudgeyMotion.Standard` or the
  existing celebration token.
- My Forest wind: mesh deformation ~30 fps; pause when backgrounded or reduced motion.
- Fireflies/leaves: ambient loops only on dedicated forest screens; no Home scene.
- Haptics: `SELECTION` on tree tap/stage rail; `BREATH_CUE` on tree completion if haptics are on.
- Respect `rememberReduceMotion`, system animator scale, battery saver and app background.
- Frame clock stops when the screen is not resumed; no recomposition per frame for the scene.

## 6. Accessibility

- **TalkBack order** on Home: card title → species/stage → sessions → minutes → percent → My forest.
- **Progress bars:** `progressBarRangeInfo` with current/target and a content description that
  names the metric.
- **Growing Tree:** stage rail nodes are buttons with state descriptions; counters are text, not
  color-only. “Next stage” is announced once, politely.
- **My Forest:** collection view is a complete alternative to the map; all trees reachable and
  described. Map controls have labels. No pinch-only requirement.
- **Tree detail:** sheet has a heading, dates, credits, and a close action.
- **Large text:** 200% stacks counters/next-stage; the Home card can grow vertically; stage rail
  wraps or scrolls; no clipped labels.
- **RTL:** back/forward icons and camera controls mirror; the tree art and time numbers do not.
- **Reduced motion:** no wind/fireflies/leaves/crossfade; static portrait; completion uses a cut.
- **Contrast:** text over art has a glass scrim; test all Forest background states and Ocean
  unaffected.
- **Haptics:** never the only feedback; labels and semantics carry meaning.

## 7. Localization

- All UI strings in `core/localization` (en/es/hi); no text baked into sprites.
- Species: Oak, Pine, Maple, Cherry blossom, Willow; translate naturally and keep tree art
  recognizable.
- Stages: Seed, Sprout, Sapling, Young tree, Mature tree, Fully grown; translate consistently with
  existing tree copy where possible, but do not reuse the 5-stage Ocean labels.
- Pluralize “sessions”, “minutes”, “trees” and “days” with the existing plural resources.
- Frameworks: dates use the app's localized date formatter; durations use localized `h/m` units.
- RTL: mirror layout, not the scene; numbers/time remain LTR.
- Copy rules: no blame, no “died/lost/failed”, no competitive language.

## 8. Copy deck (draft)

| Key | English |
| --- | --- |
| `home_forest_title` | Your living forest |
| `home_forest_meta` | %1$s · %2$s |
| `home_forest_seed` | Your first tree starts with your next focus. |
| `home_forest_sessions` | %1$d of %2$d sessions |
| `home_forest_minutes` | %1$d of %2$d min |
| `home_forest_next` | Next: %1$s — %2$d more sessions and %3$d more minutes |
| `home_forest_view` | My forest |
| `forest_growing_title` | Your %1$s |
| `forest_stage_rail` | Stages |
| `forest_start_focus` | Start focus |
| `forest_my_forest` | My forest |
| `forest_tree_count` | %1$d trees |
| `forest_tree_stage_up` | Your %1$s is now a %2$s. |
| `forest_tree_complete` | Your %1$s is home. A %2$s seed is waiting. |
| `forest_trees_joined` | %1$d trees joined your forest. |
| `forest_detail_grown` | Grown with %1$d sessions and %2$s of focus. |
| `forest_detail_permanent` | This tree is permanent. |
| `forest_empty_body` | Your first tree is still growing. Finish a focus session to give it light. |
| `forest_backfill_title` | Your forest is ready |
| `forest_backfill_body` | Your past focus sessions have been planted. |
| `forest_error_body` | Your forest couldn't update. Your progress is safe. |

## 9. Edge cases and states

- **First session under 5 minutes:** time bank grows, session bank stays 0; card shows “0 of 20
  sessions · 5 of 500 min” and the limiting dimension. No shame copy.
- **One long session:** Mature tree at most; next line names the session gap.
- **Exactly at a threshold:** both gates must be met; the stage updates after commit, not during
  the timer.
- **Multiple trees:** summarize; do not stack dialogs.
- **Backfill with many trees:** show “Your forest is ready” once; no per-tree celebration.
- **Feature disabled after use:** keep the trees; hide UI; re-enable catches up.
- **Theme switch:** forest data persists; only Forest shows the living UI.
- **Process death after completion:** forest grows on next sync; celebration is optional.
- **User deletes data:** forest clears with the global delete-all; no orphan rows.
- **App reinstall without backup:** local forest is gone, consistent with local focus history
  unless restored from export/backup.
- **Tree art missing:** fallback silhouette; growth still works.

## 10. Handoff checklist

1. All colors/spacing/type from tokens; run `motionAudit`.
2. Home card and Progress card reviewed in Forest, Ocean, Ocean Light and Plain Dark for contrast
   (Ocean must remain unchanged).
3. Growing Tree/My Forest reviewed at 100% and 200% text, RTL, reduced motion and TalkBack.
4. My Forest collection fallback is complete before the map is considered shippable.
5. Assets at actual render size; no text in art; safe zones respected.
6. Performance budgets attached to the PR; no Home scene clock.
7. Copy reviewed in en/es/hi; no blame language.
8. Screenshots: phone + tablet, Forest + Ocean, normal + 200%, reduced motion; saved under
   `docs/screenshots/ui-inventory`.
9. Update `docs/README.md`, `docs/STATUS.md` (only when shipped), and the feature README status.
