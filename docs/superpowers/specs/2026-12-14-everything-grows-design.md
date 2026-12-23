# Everything Grows — Nudgey UX redesign design

Date: 2026-12-14
Status: Direction approved by product owner (visual-companion session, 2026-12-14); builder check complete with resolutions folded in (see below). Next: implementation plan for Wave 1.
Branch context: `feature/notifications-living-grove` (stacked on `feature/living-motion-system`; contains the Living Vine notifications and the backend-health self-heal).

## Intent and the why

Nudgey already works as a weekly loop — Home sets intent, Focus/Activities/Missions act, Progress reflects — but the surfaces behave like separate pages that share a theme, not one place the user lives in. The redesign makes the app one growing place: **progress is a place, not points.** The same flora/fauna follow the user Home → Focus completion → Progress → widget; weekly progress is planted, grown, and provable; every surface speaks the grammar of the current world (Forest grove, Ocean reef, Emberlands).

Success looks like: a user returning after a missed week finds a seedling, not guilt; finishing a session visibly plants itself into their world; glancing at Home answers "where does my week stand?" without reading a chart.

## Goals

- One continuous growth grammar across Home, Focus, Activities, Missions, Progress, Notifications, Settings/Profile, Onboarding, and the widget.
- The five user-approved signature gestures (below) as the primary "hands" of the app, each with a button/text twin.
- Progress becomes proof of growth (time-lapse, stepping stones, scrubable tide), not numeric judgment.
- Every persona in the research set (stressed worker, student, gentle beginner, fragmented-time parent, accessibility-first user, night-owl analyst) has a designed moment, mediated by one Calm↔Intensity dial and text twins for every animation.
- Zero change to the underlying data model, sync contract, or navigation destinations unless a Wave-2 item explicitly says so.

## Non-goals and anti-goals

- No social features, leaderboards, currencies, or streak-shame mechanics. Anti-goal: making the world feel like a slot machine or a chore checklist.
- No new weekly-frame semantics: the 3-session week, Monday-start weeks, and goal-plan minutes stay as shipped.
- No cartoonish styling. The existing premium, calm, organic glass language is the ceiling, not the floor.
- Not a rewrite of the living-motion system: the shared ambient clock, celebration plumbing, and reduced-motion profiles are reused, not replaced.

## Constraints

- Kotlin Multiplatform / Compose (Android + shared modules). Concepts must be buildable with Canvas/draw scopes, `Animatable`, shared-element transitions, and standard gesture detectors; ambient clock read only in draw scopes (existing rule — no recomposition from the clock).
- Accessibility is a hard gate: ≥48dp targets, TalkBack semantics for every gesture (button/`customActions` equivalents), reduced-motion freezes ambient motion to still frames, large-text (200%) layouts remain valid. Every growth animation has a text twin (e.g. "Sapling → Young Tree · +1 leaf").
- Themes are worlds: Forest, Ocean, Emberlands, plus System/light/charcoal/plain fallbacks. Wave 1 must at least not regress the plain themes (static twins acceptable there).
- Performance: ambient particles already respect low-RAM freezes; new Canvas work must follow the same lifecycle/profile discipline as `NudgeyAmbientMotion`.
- Known pre-existing issue (unrelated, not a regression gate): `MindfulNotificationCenterTest`/`ProgressScrollTest` time out in `waitForTag` on this branch because ambient animations never idle under the legacy test rule. Verified identical on base `de2d598`. Do not let it block Wave 1; track separately.

## Approaches considered

Three global directions were mocked up side-by-side in the visual companion (Home screen in each):

- **A · Habitat, Not Pages** — one continuous backdrop behind glass cards; navigation sprouts on the world's edge. Most immersive, but heaviest backdrop-performance surface and risks density discipline.
- **B · Living Clock** — time-of-day/weather as interface (dawn/day/dusk/night tints, hour-driven particles). Magical and night-owl friendly, but multiplies the QA matrix (hour palettes × worlds) and can fight the user's chosen theme.
- **C · Everything Grows** — progress is a place; the same flora/fauna follow Home → Focus completion → Progress; numbers feel grown; the Progress tab sprouts a leaf on level-up. Deepest identity and emotional payoff; cost is art/animation surface area.

**Decision (product owner, 2026-12-14): C.** Browser events show repeated selection of C (one exploratory click on B). B's clock survives only as the existing ambient time-of-day tinting inside profiles; A's continuous backdrop survives only where Progress already is full-bleed.

## What was decided (source of truth for the plan)

### Signature gestures (user-selected in the companion)

1. **Drag the Daylight (Home).** Drag the ecosystem orb vertically; world light shifts dawn→dusk; releasing past a threshold morphs the orb into the planned Focus session. Reduced-motion: static hero + Start button.
2. **Tug the Vine (Notifications).** Pull a leaf card outward; the vine spine bows toward it (quadratic curve in the existing `drawBehind`), revealing Open/Snooze mid-pull. Reduced-motion: straight static vine + trailing icon buttons (current shipped behavior).
3. **Visit Your Homeland (Settings).** Swipe a `HorizontalPager` of living theme previews; page ambience changes inside Settings; tap Apply to commit. Reduced-motion: radio list.
4. **Scrub the Tide (Progress).** Weekly chart bars become water columns on a tide line; horizontal drag lifts a column, the wave line follows, a tooltip card narrates that day (handles tracked, selection haptics per day, slider semantics per day). Reduced-motion: tappable bars + values list.
5. **Stepping-Stone Garden (Progress).** Streak calendar dots become stones along the grove path; tap/long-press a stone enlarges it with that day's reflection; milestone stones bloom. Reduced-motion: static grid with per-day content descriptions.

Not selected this round (available for Wave 2): circular scrub-ring duration setting, drag-to-path Activities tray, hold-to-claim mission seal.

### Per-screen signatures (Everything Grows grammar)

- **Home:** mini-habitat hero; three dormant seed/bubble/ember slots represent the week; Start Focus pill (planned minutes) at hero base; tapping an empty slot surfaces a fitting suggestion. Empty states never say "behind".
- **Focus:** the ring is canopy/pond/crater — closes during Work, opens during Break, releases world particles on Complete; completion performs a shared-element flight into Progress and plants itself.
- **Activities:** energy selection reads as today's conditions over the clearing; Move/Create/Unwind/Learn are winding paths; featured activity is a landmark clearing; completion plants a trail crest.
- **Missions:** daily stepping-stones across a habitat strip; featured mission = gate card; weekly = horizon quest; a session lights the next stone; manual break/social stones stay pale and XP-free.
- **Progress:** sticky full-bleed ecosystem; Field Notes below as growth-rings/tide-lines/ember-strata with spoken data labels; next-transformation card previews the silhouette; tapping world parts (with button equivalents) narrates what grew; Scrub-the-Tide + Stone Garden replace the weekly bars/streak calendar in ecosystem themes (plain themes keep existing charts).
- **Notifications:** the Living Vine is retained; Needs Attention items become bud/ember knots with actions, Worth Knowing leaves, Earlier fades; quiet-hours vine visibly sleeps; digest unfurls as one cluster; Tug-the-Vine (above).
- **Settings/Profile:** profile is a habitat passport (avatar in a living circle, rings not scores); themes via Visit Your Homeland; App Limits framed as a world gate; accessibility settings preview instantly on-card.
- **Onboarding:** choose homeland via living postcards (+plain); goal plants the first seed; a breathing ring previews Focus (static under reduced motion); permissions framed as gentle-wake opt-in, skippable; ends with a named world + first-session plan.

### Cross-cutting systems

- **Calm↔Intensity dial** (one user setting, surfaced in onboarding and Settings): Calm hides streak/XP intensity and foregrounds gentle returns; Intensity reveals the dense "lab" layer (detailed charts, export). Weekly 0/3–3/3 stays foreground in both. This resolves the persona tensions (worker/beginner vs student/analyst) without forking layouts.
- **Text twins:** every growth/celebration beat announces its meaning in text ("Sapling → Young Tree · +1 leaf") via semantics/live regions; animation-only meaning is banned.
- **Presence-made-visible:** existing `worldPresence` (sessions/streak/stage) drives particle density/alpha and ambient profile amplitude, so a mature grove is visibly lusher — carried from the motion research into Wave 1 scope.
- **World grammar for states:** loading = mist-haze skeleton; empty = dormant seed; error = frosted retry card; offline = last world + quiet banner; permission-denied = closed gate → Settings. All states 48dp, labelled, static under reduced motion.

### Build waves

Decided 2026-12-14 (owner, builder-check round): Wave 1 includes the full Notifications treatment and the Settings/Profile restyle; Activities, Missions, and Onboarding signatures are Wave 2. In ecosystem themes the old weekly bars and streak calendar are **replaced** (not augmented) by Scrub-the-Tide and the Stone Garden; non-ecosystem/plain themes keep the existing charts as fallback.

- **Wave 1 — identity core:** growth grammar across Home (trail seeds + daylight orb), Focus completion flight into Progress, Progress leaf badge on the tab, widget becomes Pocket Grove (same plant, one tap starts the planned session); the five signature gestures; Calm↔Intensity dial; text twins; presence-made-visible; **Notifications Whispers treatment** (bud/leaf severity grammar, sleeping vine in quiet hours, digest unfurls as one cluster — tug-the-vine included); **Settings/Profile restyle** (habitat passport profile with rings not scores, Visit Your Homeland pager, App Limits as world gate, live accessibility preview on-card); wiring `LocalNudgeyWorldState` at the app root from existing repositories.
- **Wave 2 — deepen the world:** Activities Foraging (weather/conditions reveal discoveries; completions bring creatures/plants into Progress) and its path reskin, Missions Pilgrimage (firefly-lit path, rest stops) and its stepping-stone reskin, Onboarding homeland/seed/ring-preview flow, Account Transplant framing (guest seedling grove → rooted account, exact carry-over list), Sync Weather narration, Admin Season Composer (preview content drops inside each world, schedule as seasons). Wave 2 is specified at principle level here; each item gets its own short spec before planning.

## Resolutions from builder check (2026-12-14)

Settled during the builder-check round. Owner decisions are marked ◆; the rest are author calls the owner may veto while reading.

1. ◆ **Wave-1 scope:** core list + full Notifications + Settings/Profile (above). Activities/Missions/Onboarding signatures → Wave 2.
2. **Calm↔Intensity dial is a local-only presentation preference** (same storage class as `nudgey_motion`); no domain/data/sync change. It re-gates already-existing surfaces (streak/XP visibility, detailed charts, export); it builds no new "lab" features.
3. **Widget stays the existing `TideWidget`** (RemoteViews + bitmap snapshot of the growth stage — no Compose/Glance rewrite, no shared-element flight across processes). Tap semantics preserve current behavior: deep-link to the Focus-ready screen with planned minutes; it does not auto-start a timer.
4. **Stone content (no new data model):** tapping a stone shows that day's aggregated sessions (count/minutes), its `DailyMood` when present, and the latest journal reflection from that day when present — in that priority, text-first. A **milestone stone** is a day the ecosystem stage increased or an existing streak-milestone day was reached.
5. ◆ **Charts: replace in ecosystem themes.** Scrub-the-Tide replaces the weekly bar rendering and the Stone Garden replaces the streak calendar **only in ecosystem variants** (Forest/Ocean/Emberlands); plain/light themes keep the existing components. Regression tests for the removed renderings are updated/removed deliberately in the plan.
6. **Focus→Progress flight is purely presentational:** no auto-navigation on completion (navigation destinations unchanged), no persisted plant-per-session record. Growth derives from existing stage/session data; exactly-once celebration reuses `EcosystemCelebrationStore`. The flight plays on the Focus end state and again (statically settled) when Progress is visited.
7. **Presence wiring is Wave-1 scope:** provide `LocalNudgeyWorldState` at the app root from existing repositories (it is currently defined but never provided, so `worldPresence` is always 0).
8. **Leaf badge:** new non-numeric nav badge type. Trigger: newly earned ecosystem stage **or** first weekly 3/3 completion since the last Progress visit, whichever comes first. Clears when the Progress tab is opened.

## Open product calls — builder defaults (owner may override)

Marked as the author's calls, reversible in review:

1. **Partial/interrupted sessions:** a session that is paused and later resumed counts once toward the week when completed; abandoning under 1 minute does not count. (Sam/Maya personas.)
2. **Week boundary:** Monday-start local weeks as shipped. A wake-time-anchored boundary for night-owl schedules is explicitly Wave-2 exploratory, not Wave 1.
3. **App Limits friction:** gentle friction by default; hard gates remain opt-in per app (current beta behavior). Exception path stays one tap in Settings.

## What's left to the builder

- Exact growth-stage art/curve per world (seed→…→stage visuals reuse existing ecosystem stages; no new flagship characters in Wave 1).
- Particle budgets per profile/world and the QA matrix for plain/light themes (static twins acceptable).
- Scrub-the-Tide hit-testing details (column sizing at 31 bars belongs to the already-scoped daily chart fix upstream; this spec's tide chart is weekly-granularity).
- Celebration choreography reuse: exactly-once IDs via the existing celebration system; no new celebration framework.
- Measurement: weekly-goal completion, return-after-first-session, focus completion rate, notification opt-outs, guest→account conversion, plus a qualitative "world feels alive" prompt in-app. Baselines from current release reports.

## Risks

- Art/animation surface area is the main cost (direction C's known con). Mitigation: Wave 1 reuses existing stage art and particle systems; new art is limited to seed/slot states and the completion flight.
- Gesture discoverability: every signature gesture has a visible button twin and a first-run hint; gestures are enhancements, never the only path.
- Theme parity: Emberlands ecosystem variants lag Forest/Ocean in places (noted in STATUS); Wave 1 work must not deepen the gap — plain fallback path is the safety net.

## Evidence

- Visual-companion session `38677-1797267918` (this worktree, `.superpowers/brainstorm/`): direction clicks (C selected repeatedly), interaction clicks (daylight-orb, tug-vine, theme-pager, scrub-tide, stone-garden).
- Inputs: UX direction exploration, product feature-leap map, Compose interaction research, persona research (all 2026-12-14, this session).
- Existing systems reused: `NudgeyAmbientMotion`/`NudgeyAmbientClock`, celebration system, Progress ecosystem (`ProgressEcosystemContent`), Living Vine (`NotificationLivingSeed`), shared-element keys (`nudgeySharedElement`).
