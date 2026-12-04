# Nudgey — UX/UI Tracker

**Updated:** 29 November 2026<br>
**Owner:** Design + Android<br>
**Branch:** `feature/ui-ux-improvements`<br>
**Target device:** Samsung SM-X115, Android 16 / API 36, 800 × 1340<br>
**Latest UI commit:** `644670e` (Ocean onboarding + themed goal step; development `1.1.0` / code 5)<br>
**Release status:** `1.0.0` (`versionCode 3`) is **live on Play**, tagged `v1.0.0`; current development is `1.1.0`. This tracker covers UX/UI only — post-launch hardening state lives in [`docs/STATUS.md`](docs/STATUS.md).<br>
**2026-11-29 audit:** the dated product/UX/QA/accessibility review is
[`docs/reviews/2026-11-29-product-ux-audit.md`](docs/reviews/2026-11-29-product-ux-audit.md). It
supersedes the open assumptions below; the top items are the goal/plan promise, weekly-vs-daily
target, App Limits beta, onboarding localization and the Today/Home merge.

## Scope

This is the execution tracker for visual design, interaction design, accessibility, and UX quality:

- Ocean theme execution and shipped theme work.
- Flow-level UX (focus, permissions, feedback, empty states).
- Adaptive layouts, motion, platform surfaces.
- Accessibility and visual-system consistency.
- Open findings from the on-device UI review.

It does **not** reopen release engineering, backend, auth, sync, or compliance work. Existing IDs are cross-referenced instead of duplicated:

| Existing source | Relevant IDs |
|---|---|
| [`PRODUCTION_REMEDIATION_TRACKER.md`](PRODUCTION_REMEDIATION_TRACKER.md) | `UX-01` adaptive layout, `TEST-01` UI/E2E tests, `TEST-03` lint/a11y warnings |
| [`docs/tasks/BACKLOG.md`](docs/tasks/BACKLOG.md) | `E-01` accessibility, `E-02` performance, `E-03` theme polish, `E-04` UI/screenshot tests, `E-05` localization/RTL, `E-07` content UX, `E-09` notification UX, `X-02` focus sounds, `X-03` onboarding/Today, `X-08` widgets/shortcuts |
| [`docs/THEMING.md`](docs/THEMING.md) | Theme bundles, Ocean art slots, adding a theme |

## Status legend

| Status | Meaning |
|---|---|
| **Shipped** | Implemented, built, installed, and visually verified on the SM-X115 |
| **Next** | In the immediate queue; small enough to batch together |
| **Backlog** | Agreed but not scheduled |
| **Fixed** | Finding was verified resolved; kept for traceability |
| **Blocked** | Waiting on an external dependency (not expected in this tracker) |

**Priority:** P0 = release/blocking · P1 = high · P2 = medium · P3 = low.  
**Effort:** S = ≤1 day · M = 2–5 days · L = 1–2 weeks.

## At a glance

| Bucket | Count |
|---|---:|
| Shipped | 64 |
| Next | 0 |
| Backlog | 0 |
| Fixed review findings | 18 |
| Blocked | 0 |

---

## 1. Shipped

| ID | Item | Area | Evidence |
|---|---|---|---|
| SHIP-01 | Ocean palette, underwater backdrop, reef Home card, Tidal Pause copy, completion badge | Theme | `7ba0ad6` and earlier theme commits |
| SHIP-02 | Ocean Focus Mode settings rebuilt from the supplied design (turtle header, duration cards, toggles) | Theme | `993fcbe` |
| SHIP-03 | Ocean gear hero + gear badge on Settings | Theme | `6c08ccc` |
| SHIP-04 | Forest lime/emerald gear hero + gear badge; Forest unaffected by Ocean gear | Theme | `51992da` |
| SHIP-05 | Status-bar padding fixed for Progress and Missions headers | Layout | `09a0850` |
| SHIP-06 | Asset-pack marine medallions: coral → Progress, turtle → Missions, dolphin → Profile, oyster → Notifications | Theme | `cd2557b`, `a2321b2` |
| SHIP-07 | Activity art pass: featured walk banner, pack gallery cards, lighter detail hero, feathered landing header, heart moved off copy | Activities | `5517fff` |
| SHIP-08 | Appearance theme previews: two-column mini theme mockups with selection state | Settings | `5517fff` |
| SHIP-09 | Launcher icon picker: Classic and Ocean, backed by activity aliases; Ocean adaptive icon | Platform | `5517fff` |
| SHIP-10 | Splash polish: neutral native pre-splash, themed Ocean Compose splash with animated bubbles | Platform | `5517fff` |
| SHIP-11 | Tide Garden 2.0: coral/jellyfish/manta/turtle stages at 0/5/10/20 sessions, progress, locked states, pinned header | Progress | `5517fff` |
| SHIP-12 | New UI copy localized in English, Spanish, and Hindi (app icon, Tide Garden, stages) | Localization | `5517fff` |
| SHIP-13 | `ASSET_GUIDE.md` updated with activity, launcher, jellyfish, manta, and garden integrations | Documentation | `5517fff` |
| SHIP-14 | Full device verification of Ocean screens and Forest regression (gear, activities, Focus Tree → Profile) | QA | Screenshots + checks, 17 Nov 2026 |
| SHIP-15 | Critical-flow Compose instrumentation harness: onboarding, focus pause/resume/end, back, recreation, backgrounding, duplicate start, completion, and geometry regressions | QA | `c83ad0c` — 10 tests on SM-X115 |
| SHIP-16 | Activity flow coverage and Home quick-pick navigation fix (selected activity now opens its detail) | QA | `bbdfa51` — 3 tests; 13 total on SM-X115 |
| SHIP-17 | A11Y-03 + A11Y-02: 48 dp targets, dialog/back/calendar/heart/focus controls, focus disclaimer, login legal/placeholder contrast | Accessibility | `d4d2312` — 4 target tests + 4 palette contrast tests; 17 device tests total |
| SHIP-18 | Adaptive shell: landscape navigation rail, two-column Home, two-pane Focus | Adaptive | `bf99695` — 2 opt-in adaptive tests; landscape verified on SM-X115 |
| SHIP-19 | ADAPT-01b: two-pane Settings, two-column Progress tabs, two-pane Missions | Adaptive | 3 opt-in adaptive tests; wide layouts verified on SM-X115 |
| SHIP-20 | UX-03 + UX-04: permission reconciliation, launcher-icon feedback, notification clear undo | UX reliability | `2536f55` — 2 device tests + 3 host tests; permission and undo manually verified |
| SHIP-21 | UX-06 + REV-04/09: Tide Garden stage detail sheet and unlock celebration, wave Home glyph, feathered Focus turtle header | Visual polish | `100fbea` — 1 device test + 3 host tests; stage sheet, celebration, wave, and feather verified on SM-X115 |
| SHIP-22 | TEST-01b: theme/icon preference, notification undo/permission state, Tide Garden celebration, activity completion, and focus timer progression coverage | QA | `7e42372` — host tests for completion/progression plus device preference/undo tests; suite is 119 automated + 21 standard device tests |
| SHIP-23 | A11Y-05: in-app Reduce Motion and Haptics preferences wired through the design system and Settings | Accessibility | `7de9980` — nav/theme/icon haptics gated; `AccessibilityPreferencesTest` passes on SM-X115 |
| SHIP-24 | A11Y-01 + A11Y-08: 130–200% large-text pass; goal ring, chart labels, metric cards, tab strips, and Settings wrapping; edge-to-edge unlock celebration | Accessibility | `c0092a5` — device-verified at 130% and 200%; `ProgressLayoutTest` guards scale heights |
| SHIP-25 | A11Y-04: TalkBack semantics for chart bars, calendar days, Tide Garden stages/progress, mission bars, activity timer, and focus timer | Accessibility | `db190fd` — `TalkBackSemanticsTest` passes; 23 standard + 3 adaptive tests pass |
| SHIP-26 | A11Y-07: EN/ES/HI string and plural parity; runtime language switch verified with restoration | Localization | `7b317b2` — `LocalizationTest` passes; RTL not applicable to shipped LTR locales |
| SHIP-27 | ADAPT-01c: compact-phone and foldable/split-width adaptive cases added alongside the tablet landscape cases | Adaptive | `54f43cd` — 5 opt-in adaptive tests pass on SM-X115 |
| SHIP-28 | Ocean ambient bubbles promoted from the splash into the app theme; one shared canvas on every non-splash screen | Theme system | `21d8b69` — reduced-motion aware; `ThemeAmbientBubblesTest` passes |
| SHIP-29 | Start Focus launcher shortcut backed by the existing `nudgey://focus` deep link | Platform | `f131230` — `StartFocusShortcutTest` verifies the intent opens Focus |
| SHIP-30 | Tide Garden and Streak launcher shortcuts with route-aware `nudgey://garden` / `nudgey://streak` deep links | Platform | `1e34f0f` — `ProgressDeepLinkTest` verifies the garden dialog and Streak tab |
| SHIP-31 | VIS-08: localized native duration pills cover the baked English chips on Ocean activity cards/banners | Localization | `c389cfb` — verified in English and Hindi |
| SHIP-32 | ADAPT-03: per-tab Progress scroll restoration | Navigation | `529219d` — `ProgressScrollTest` verifies independent tab offsets |
| SHIP-33 | PLAT-04 (Ocean): themed monochrome launcher layer | Platform | `693e320` — Classic remains its legacy PNG |
| SHIP-34 | Living Ocean: clownfish swims the Focus ring and a growing Home school appears in the header water | Ocean identity | `d6520a6` — one fish per 5 completed sessions, capped at 6; reduced-motion aware |
| SHIP-35 | Activity duration picker: 5/10/15/20/30 minutes (plus the activity default) before starting | Activity UX | `2baa12c` — `ActivityFlowTest` starts a 10-minute walk from a 5-minute activity |
| SHIP-36 | Living water: drifting sunbeams, surface caustics, glints, and plankton on Home | Ocean identity | `bb92b28` — one blurred canvas, reduced-motion aware; Ocean only |
| SHIP-37 | Focus timer school: four layered vector fish chase the progress arc | Ocean identity | `23438d2` — lead clownfish + three followers fade in as the timer advances; Ocean only |
| SHIP-38 | Missions turtle swims inside its porthole | Ocean identity | `9ce5f35` — slow pan/zoom/tilt inside a static accent ring; reduced-motion freeze; Forest keeps the static sapling |
| SHIP-39 | Ocean whirlpools rotate behind Settings icon tiles | Ocean identity | `a65dcfe`, `fbacef7` — one shared 7s clock per page with moving glints; icons stay upright; reduced-motion freeze; other themes static |
| SHIP-40 | Settings hero gear turns inside a small whirlpool | Ocean identity | `b158787` — 16s gear turn and 8s water arcs/glints; Forest static; reduced-motion freeze |
| SHIP-41 | Tide Garden aquarium: eight fish swim through the reef hero | Ocean identity | `5ac9db5` — detailed vector fish, staggered paths, rising bubbles; Forest static; reduced-motion freeze |
| SHIP-42 | Guided Tidal Pause breathing: inhale/hold/exhale ring halo, haptics, paused/reduced-motion fallbacks | Ocean identity | `db1c917`, `ce10403` — 4s in / 4s hold / 6s out |
| SHIP-43 | Pre-focus intention + energy chips and post-focus reflection | Intentional focus | `95bed79` — optional, local-only, survives process death |
| SHIP-44 | One-tap Home mood check-in with adaptive activity order and a Progress insight | Personalization | `42eec6e` — Low/Steady/High; local per-day storage; no migration |
| SHIP-45 | Human Progress empty states and first-week guidance | Explain, don’t report blanks | `0961a36` — zero-range banner, specific insight copy, no repeated no-data labels |
| SHIP-46 | Weekly Tide Report card with a shareable weekly summary | Retention and sharing | `da4cc85` — minutes, best window, top activity, streak, reef stage |
| SHIP-47 | Gentle new-tide restart after a broken streak | Lower guilt, better retention | `3edc3be` — Home + Streak tab; no history rewrite |
| SHIP-48 | Selectable Ocean companion on Profile | Delight and identity | `6a654dd` — Jellyfish/Manta/Turtle; bob reacts to streak; reduced-motion freeze |
| SHIP-49 | Home-screen tide widget | Glanceable progress | `76218c9` — ring, sessions/goal, streak, Start focus; local snapshot |
| SHIP-50 | Live focus notification audit | Control without reopening the app | existing 1s refresh + pause/resume/end + progress verified |
| SHIP-51 | Predictive back + activity hero transitions | Modern navigation feel | `6a9225d` — 180–220 ms nav fades/slides, predictive back preview with intact hero, Home/Landing/All → detail art morph |
| SHIP-52 | Ocean soundscapes with volume | Deeper focus experience | `75c7904` — generated Ocean/rain/forest Opus loops, 0–100% media volume, fades, pause/resume/completion aware |
| SHIP-53 | Shared radius scale | Consistent shapes | `d697701` — 12/16/20/24/28 tokens; cards 24, dialogs 28, controls 16–20, compact tiles 12 |
| SHIP-54 | Tide Garden stage shared hero | Connected motion | `51acc58` — stage row art morphs into the detail medallion; in-window swap; back closes detail then garden |
| SHIP-55 | Illustration and ring size tokens | Scalable artwork | `089a95c` — 132/190/210/220 art sizes and 1.2/1.5/1.8/2 dp ring weights; clear illustration cases mapped |
| SHIP-56 | Spacing scale | Predictable rhythm | `57b5b19` — 4/8/12/16/20/24 tokens; 590 values normalized across 34 files |
| SHIP-57 | Glass hierarchy | Depth consistency | `57b5b19` — Page/Card/Control/Pill recipes; dialogs use Page, circles/pills use Control/Pill |
| SHIP-58 | Classic adaptive launcher icon | Visual consistency | `e475767` — approved DPI artwork inset into the adaptive viewport; hand-drawn foreground removed; monochrome silhouette retained |
| SHIP-59 | Neutral **Simple Light** theme | Theme | `4ea6e59` — sixth picker option, charcoal/zinc palette, generated grayscale line-art pack, neutral copy and stage names; LM-F100 visual pass |
| SHIP-60 | Neutral **Plain Dark** theme | Theme | `aa9d56c` — seventh picker option, charcoal/zinc palette, light-gray accent, generated dark line-art pack, neutral copy and stage names; Charcoal retained as the lime-accent dark theme; LM-F100 visual pass |
| SHIP-61 | Focus Mode simplification | Focus | Removed the pre-focus intention/energy input card; ready state goes straight to the timer and controls. Saved intentions still render as a compact pill; reflection chips unchanged |
| SHIP-62 | Fully Ocean system notifications | Notifications | `38509b3` — ocean custom layouts, aqua action icons, dynamic tide-phase header, 1s timer/progress updates; normal nudges use ocean small icon, accent, and reef big picture |
| SHIP-62 | Immersive Forest motion | Theme | Ambient firefly field on the app shell and splash, Home firefly grove (+1 firefly per 5 sessions), and a leaf trail that sprouts along the Focus progress ring; all layers park under reduced motion |
| SHIP-63 | Ocean/Ocean Light value-proposition intro art | Theme | Three baked Ocean pages selected by `ThemeId.isOcean`; Forest and other themes keep the shipped pages; live page counter/Skip/Back/CTA, goal step, and first-session card unchanged. Ocean keeps baked dots in portrait, shows the live pill on short/wide windows that crop them, and hides the low-contrast side arrows. The Ocean goal step takes the aqua accent, the Back label sits on a small dark pill for AA contrast, and system Back dismisses the goal step instead of scrolling the pager. `OceanOnboardingTest` (Ocean, Ocean Light, Forest, goal-step Back) + mapping unit test pass on SM-X115; screenshots in `build/ui-verification/ocean-intro/20261129-010932/` |

### Verified snapshot

| Date | Commit | Verified on SM-X115 |
|---|---|---|
| 17 Nov 2026 | `5517fff` | Activity landing/detail, theme previews, icon switch, themed splash, Tide Garden, Forest regression |
| 17 Nov 2026 | `a2321b2` | Profile dolphin, Forest/Ocean settings, Focus Mode, Progress, Missions, notifications empty state |
| 17 Nov 2026 | `51992da` | Forest gear |
| 18 Nov 2026 | `c83ad0c` | 10 instrumentation tests; Progress/Missions collisions, focus ring, completion scrim, streak date, chart type floor |
| 18 Nov 2026 | `bbdfa51` | Activity flow tests; Home quick picks now open the selected activity detail |
| 18 Nov 2026 | `d4d2312` | 48 dp target/contrast pass; 17 instrumentation tests |
| 18 Nov 2026 | `bf99695` | Landscape navigation rail, two-column Home, two-pane Focus |

---

## 2. Recommended next batches

### Batch A — remaining quick wins

| ID | Item | Why now |
|---|---|---|
| UX-03 | Permission and setup UX: actionable “Set up” instead of dead-end “Permission required” | Controls look broken in default state |
| UX-04 | Feedback and undo layer: icon-change confirmation, notification clear undo, haptics | New actions currently give no closure |
| UX-06 | Tide Garden stage detail sheet + unlock celebration | Locks currently have no path or payoff |
| REV-04 | Replace the Wi-Fi-like Home headline accent | Ambiguous icon |
| REV-09 | Feather/mask the Focus Mode turtle header | Visible rectangular crop seam |
| REV-08 | Remove violet/amber decorative tiles from Ocean surfaces | Palette consistency |

### Batch B — adaptive + accessibility

| ID | Item | Why now |
|---|---|---|
| ADAPT-01b | Two-pane Settings/Progress/Missions | Delivered in `SHIP-19` |
| ADAPT-01c | Compact/large-phone/foldable matrix | Delivered in `54f43cd` |
| A11Y-01 | Large-text audit at 130–200% font scale | Verified at 130% and 200% on SM-X115 |

### Batch C — focus loop

| ID | Item | Why now |
|---|---|---|
| UX-01 | Pre-focus intention + post-focus reflection | Turns the timer into a habit loop and feeds insights |
| UX-02 | Guided 4-4-6 breathing on Tidal Pause | Makes the break screen useful |
| UX-08 | One-tap mood/energy check-in on Home | Personalizes suggestions and reports |

---

## 3. UX flows

| ID | Item | UX outcome | Priority | Effort | Status | Maps to |
|---|---|---|---|---|---|---|
| UX-01 | Pre-focus intention (“What are you focusing on?”) + energy chips; post-focus reflection | Intentional sessions, richer insights | P1 | M | Shipped | X-03 — `95bed79` |
| UX-02 | Guided breathing on Tidal Pause (ring expands/contracts, haptics, reduced-motion fallback) | A break that actively helps | P1 | S | Shipped | `db1c917`, `ce10403` |
| UX-03 | Permission/setup UX: benefit sheet + “Set up” actions for notifications, DND, keep-in-focus; remember “Not now” | Remove dead-ends | P1 | S | Shipped | E-09 — `2536f55` |
| UX-04 | Feedback & undo: snackbars, undo clear notifications, icon-change confirmation, theme-change haptic | Closure for actions | P1 | S | Shipped | E-07 — `2536f55` |
| UX-05 | Motion system: 180–240 ms transitions, shared-element activity/garden heroes, predictive back, scroll restoration | Connected navigation | P2 | M | Shipped | E-03 — nav in `6a9225d`; garden stage shared hero in `51acc58` |
| UX-06 | Garden stage detail sheet + full-screen unlock celebration with the new creature | A payoff for consistency | P1 | S | Shipped | — `100fbea` |
| UX-07 | Weekly Tide Report + share card (minutes, best window, top activity, streak, reef stage) | Retention and sharing | P2 | M | Shipped | — `da4cc85` |
| UX-08 | Mood/energy check-in on Home; adapt suggestions and reports | Personalization | P2 | M | Shipped | X-03 — `42eec6e` |
| UX-09 | Ocean soundscapes (waves, reef, rain) with volume, tied to Ambient Animation | Deeper focus experience | P2 | L | Shipped | X-02 — `75c7904`; Ocean/rain/forest loops, media volume, pause/resume aware |
| UX-10 | Ocean companion selection on Profile; reacts to streak; reduced-motion aware | Delight and identity | P3 | M | Shipped | — `6a654dd` |
| UX-11 | Gentle streak repair flow (“start a new tide today”) | Lower guilt, better retention | P2 | M | Shipped | — `3edc3be` |
| UX-12 | Human insights and empty states (“Your first week starts here”) replacing “No prior data” | Explain, don’t report blanks | P2 | S | Shipped | — `0961a36` |
| UX-13 | Activity duration choice before starting | Respect the user’s time | P1 | S | Shipped | `2baa12c` |

## 4. Adaptive and platform

| ID | Item | UX outcome | Priority | Effort | Status | Maps to |
|---|---|---|---|---|---|---|
| ADAPT-01 | Adaptive shell: landscape rail, two-column Home, two-pane Focus | Uses the 800 px canvas properly | P1 | L | Shipped | UX-01 — `bf99695` |
| ADAPT-01b | Two-pane Settings/Progress/Missions content | Genuine wide-screen panes | P1 | L | Shipped | UX-01 — `SHIP-19` |
| ADAPT-01c | Compact/large-phone/foldable/split-screen matrix | Validate every window class | P2 | M | Shipped | UX-01 — `54f43cd` |
| ADAPT-02 | Predictive back + shared-element transitions | Modern navigation feel | P2 | S | Shipped | `6a9225d` — nav fades/slides, predictive back preview, activity card-to-hero morph |
| ADAPT-03 | Per-tab scroll restoration and state preservation | Returning to a tab feels continuous | P2 | S | Shipped | `529219d` |
| PLAT-01 | App shortcuts: Start 25-min focus, Tide Garden, Streak | Habit access from the launcher | P2 | S | Shipped | `f131230`, `1e34f0f` |
| PLAT-02 | Home-screen widget: tide ring, streak, Start Focus | Glanceable progress | P2 | M | Shipped | X-08 — `76218c9` |
| PLAT-03 | Live focus notification with pause/skip and tide progress | Control without reopening the app | P2 | M | Shipped | E-09 — audited (existing) |
| PLAT-04 | Themed monochrome launcher icon (Android 13+) | Visual consistency | P3 | S | Shipped | `2eb8968` — Classic adaptive foreground, round icon and monochrome layer; Ocean already shipped |

## 5. Accessibility

| ID | Item | UX outcome | Priority | Effort | Status | Maps to |
|---|---|---|---|---|---|---|
| A11Y-01 | Large-text audit (130–200%) across Home, Focus, Progress, Tide Garden, Settings | No clipped or overlapping copy | P1 | M | Shipped | E-01 — `c0092a5` |
| A11Y-02 | Contrast pass: faint labels, chart labels, disclaimers, glass-on-photo text | WCAG-minded readability | P1 | M | Shipped | E-01 — `d4d2312` |
| A11Y-03 | Enforce 48 dp touch targets (hearts, chips, chevrons, back/help) | Touch accuracy | P1 | S | Shipped | E-01 — `d4d2312` |
| A11Y-04 | TalkBack semantics for charts, Tide Garden stages, progress bars, live timers | Screen-reader parity | P1 | M | Shipped | E-01 — `db190fd` |
| A11Y-05 | In-app Reduce Motion and Haptics settings (in addition to system setting) | User control | P1 | S | Shipped | UX-01, E-03 — `7de9980` |
| A11Y-06 | Color-blind-safe status: icons + labels, never colour alone | Status clarity | P2 | S | Verified | Audit found icons/labels on trends, missions, calendar, garden, and toggles |
| A11Y-07 | Localization QA and RTL layout pass; plurals | ES/HI/RTL quality | P2 | M | Shipped | E-05 — `7b317b2` |
| A11Y-08 | Dynamic type inside charts and compact cards | Scalable data UI | P2 | S | Shipped | E-01 — `c0092a5` |

## 6. Visual system

| ID | Item | UX outcome | Priority | Effort | Status | Maps to |
|---|---|---|---|---|---|---|
| VIS-01 | Spacing scale (4/8/12/16/20/24) applied to cards, sections, dialogs | Predictable rhythm | P2 | M | Shipped | `57b5b19` — `NudgeySpacing`; 590 padding/spacer/section values normalized across 34 files |
| VIS-02 | Radius scale (12/16/20/24/28) mapped to components | Consistent shapes | P2 | S | Shipped | `d697701` — tokens in `Radius.kt`; 139 card/dialog/tile/chip call sites mapped |
| VIS-03 | Type floor: no labels below 10–11 sp; chart labels 10–11 sp | Readability | P1 | S | Shipped | E-01 — Progress labels raised to 10 sp in `c83ad0c` |
| VIS-04 | Palette discipline: remove violet/amber decorative tiles from Ocean; amber reserved for warnings | Cohesive theme | P1 | M | Shipped | E-03 — `608c63c` |
| VIS-05 | Glass hierarchy: page/card/control levels with fixed blur, tint, shadow | Depth consistency | P2 | M | Shipped | `57b5b19` — `NudgeyGlassLevel` Page/Card/Control/Pill; dialog, cards, controls mapped |
| VIS-06 | Illustration/medallion size system (132/190/210/220) and ring weight | Scalable artwork | P2 | S | Shipped | `089a95c` — `NudgeyArtSize` + `NudgeyRingWeight`; profile/empty-state/hero art mapped |
| VIS-07 | Medallion ring quality: thicker stroke, no aliasing at small sizes | Premium finish | P3 | S | Shipped | `110781a` |
| VIS-08 | Replace baked English duration/icon chips in activity art with native overlays or localized assets | Correct ES/HI cards | P2 | M | Shipped | E-05 — `c389cfb` |
| VIS-09 | Ocean ambient bubbles on every screen | Living Ocean identity | P2 | S | Shipped | `21d8b69` |
| VIS-10 | Focus-ring fish and growable Home aquarium school | Living Ocean identity | P2 | M | Shipped | `d6520a6` |
| VIS-11 | Living Home water: sunbeams, moving caustics, glints, plankton | Ocean feels alive | P2 | M | Shipped | `bb92b28` |
| VIS-12 | Focus timer fish school and detailed fish renderer | Living Ocean identity | P2 | S | Shipped | `23438d2` |
| VIS-13 | Animated Missions turtle medallion | Living Ocean identity | P2 | S | Shipped | `9ce5f35` |
| VIS-14 | Rotating Settings icon whirlpools | Living Ocean identity | P2 | S | Shipped | `a65dcfe`, `fbacef7` |
| VIS-15 | Rotating Settings hero gear whirlpool | Living Ocean identity | P2 | S | Shipped | `b158787` |
| VIS-16 | Tide Garden live fish school and animated bubbles | Living Ocean identity | P2 | M | Shipped | `5ac9db5` |

## 7. Review findings still open

Severity comes from the on-device review. `REV-01`, `REV-02`, `REV-03`, `REV-05`, `REV-06`, and `REV-07` are fixed in `c83ad0c`; `REV-04` and `REV-09` are fixed in `100fbea`, `REV-12`/`REV-14` in `d4d2312`, and `REV-13` in `1aff4bb`; see section 8.

| ID | Finding | Severity | Effort | Status | Evidence / fix direction |
|---|---|---|---|---|---|
| REV-04 | Home headline accent after “life.” reads as a Wi-Fi symbol | Medium | S | Fixed | Layered wave mark in `100fbea` |
| REV-08 | Violet/amber decorative icon tiles break the Ocean palette | Medium | M | Fixed | Ocean Settings/Progress decorative hues mapped to aqua/teal; device-verified (`608c63c`) |
| REV-09 | Focus Mode turtle header has a visible rectangular crop seam | Medium | S | Fixed | Radial feather mask in `100fbea` |
| REV-10 | Medallion rings are thin/aliased; dark discs read as stickers | Low | S | Fixed | Thicker aligned ring, halo, and page-matched disc (`110781a`) |
| REV-11 | Overview chart is cut by the bottom nav on first paint; the 25 m bar looks detached | Low | S | Fixed | Full chart and labels verified at 130/200%; clearance and chart labels fixed in `c83ad0c`/`c0092a5` |
| REV-12 | Login microcopy and legal footer are borderline on contrast | Low | S | Fixed | Placeholder/legal/guest copy raised to `textMid` in `d4d2312` |
| REV-13 | “No prior data” repeats four times in the Progress stat cards | Medium | S | Fixed | One shared note in `1aff4bb` |
| REV-14 | Focus disclaimer is ~11 sp and low contrast | Medium | S | Fixed | 12 sp `textMid` in `d4d2312` |

## 8. Fixed findings

| ID | Finding | Resolution | Commit |
|---|---|---|---|
| FIX-01 | Activity landing art collided with the subtitle/search and had a hard rectangular seam | Feathered/dimmed header art; text remains on the page background | `5517fff` |
| FIX-02 | Activity detail hero was nearly black and the activity art was invisible | Ocean activity art with a lighter scrim | `5517fff` |
| FIX-03 | Quick-pick favourites crowded body copy and caused truncation | Heart moved onto the artwork; text gets full card width | `5517fff` |
| REV-01 | Progress “This Week” chip sat inside the coral medallion | Chip moved to the top-start control lane; bounds regression test added | `c83ad0c` |
| REV-02 | Missions help “?” sat inside the turtle medallion | Medallion lowered below the control row; bounds regression test added | `c83ad0c` |
| REV-03 | Focus completion had a hard dark rectangular scrim | Ocean completion no longer draws the scrim; completion screenshot test added | `c83ad0c` |
| REV-05 | Focus ring track was nearly invisible; low-progress cap looked like a toggle | Visible accent track; glow/cap suppressed until progress is meaningful | `c83ad0c` |
| REV-06 | Chart labels were 8 sp; bars looked square | 10 sp labels; 8 dp rounded bar tops | `c83ad0c` |
| REV-07 | Streak calendar replaced today’s number with a leaf | Date number retained with a small marker | `c83ad0c` |
| VIS-03 | Labels below 10 sp in Progress | Chart, calendar, badge, and goal labels raised to 10 sp | `c83ad0c` |
| REV-12 | Login microcopy/legal contrast | Placeholder, legal, and guest microcopy raised to `textMid` | `d4d2312` |
| REV-14 | Focus disclaimer size/contrast | 12 sp `textMid` | `d4d2312` |
| REV-08 | Violet/amber Ocean decorative tiles | Gold/purple resolve to Ocean aqua/teal; Forest unchanged | `608c63c` |
| REV-10 | Thin medallion rings | 1.8 dp aligned ring, halo, and page-matched disc | `110781a` |
| REV-11 | Chart cut/detached bar | Full chart verified at 130/200%; labels/clearance previously fixed | `c0092a5` |

**Resolved:** pack-art consistency is resolved for Activities, and the Focus Mode turtle header now feathers into the gradient (`REV-09`).

---

## 9. Known UX debt and risks

- **Baked English chips in activity art** — the pack’s gallery cards include “5 min / 10 min” pills. Spanish and Hindi users see English units. Tracked as `VIS-08`.
- **Fixed-duration art** — if an activity duration changes, the baked chip will be wrong. Prefer native overlays in the next art pass.
- **Launcher icon refresh** — some launchers may need a moment or a restart before the new alias icon appears. Appearance now confirms the change and warns about the refresh (`UX-04`, `2536f55`).
- **Native splash is intentionally neutral** — the system starting window shows a dark frame, then the themed Compose splash. Do not “fix” this by hardcoding the Ocean icon; Forest would flash blue.
- **Medallion artwork is raster** — 600 px sources are adequate at current sizes; larger tablet layouts need higher-resolution exports.
- **Reduced motion** is honoured by infinite animations, but focus/activity hero transitions are not yet motion-audited.

---

## 10. Definition of done

Every item moves to **Shipped** only when all of the following are true:

- [ ] Implemented on `feature/ocean-theme-enhancement`.
- [ ] `./gradlew :app:assembleDebug` passes.
- [ ] Installed on the SM-X115 (`adb install -r`), cold launch verified.
- [ ] Ocean behaviour verified with a screenshot.
- [ ] Forest regression checked where the change is not Ocean-exclusive.
- [ ] `scripts/check_ui_colors.py` is clean.
- [ ] `:app:lintDebug testAndroidHostTest :app:testDebugUnitTest` passes.
- [ ] Relevant screenshot(s) reviewed for clipping, contrast, and touch targets.
- [ ] Commit pushed and this tracker updated with the commit hash.

### Verification commands

```bash
cd /Users/priyanshupatel/AndroidStudioProjects/Nudgey
python3 scripts/check_ui_colors.py
./gradlew :app:lintDebug testAndroidHostTest :app:testDebugUnitTest
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -W -n com.littlebridge.nudgey/.MainActivity
```

---

## 11. Change log

| Date | Change |
|---|---|
| 17 Nov 2026 | Created tracker. Recorded shipped work through `5517fff`; opened the UX/UI roadmap. |
| 18 Nov 2026 | Added critical-flow instrumentation harness (`SHIP-15`); fixed and verified REV-01/02/03/05/06/07 and VIS-03 in `c83ad0c`. |
| 18 Nov 2026 | Added activity-flow coverage and fixed Home quick-pick navigation (`SHIP-16`, `bbdfa51`); suite is 13 tests. |
| 19 Nov 2026 | Converted the light theme to **Ocean Light** (`b880105`): pale-aqua palette, Ocean artwork, Tide Garden copy, wave motifs, and an "Ocean Light" picker label. |
| 20 Nov 2026 | Added the sixth theme, **Simple Light** (`4ea6e59`): plain white/gray surfaces, charcoal accent, neutral target motifs, generated grayscale line art, neutral copy and stage names. Verified on LM-F100 while the SM-X115 was offline; host tests 156, total 179. |
| 20 Nov 2026 | Themed the Android system notifications for Ocean (`SHIP-62`, `38509b3`): custom ocean collapsed/expanded layouts, aqua action icons, dynamic tide-phase header, live timer/progress, and ocean visuals for normal nudges. |
| 20 Nov 2026 | Removed the pre-focus intention/energy input card from Focus Mode (`SHIP-61`): the ready screen now goes straight to the timer and controls, while saved intentions still show as a compact pill. |
| 20 Nov 2026 | Added the seventh theme, **Plain Dark** (`aa9d56c`): charcoal surfaces, light-gray accent, neutral target motifs, generated dark line art, and neutral copy. Renamed the older lime-accent dark theme to **Charcoal** to keep the picker unambiguous. Verified on LM-F100 while the SM-X115 was offline; host tests 157, total 180. |
| 20 Nov 2026 | Started the immersive Forest motion pass on `feature/immersive-forest` (`SHIP-62`): ambient fireflies (shell + splash), Home firefly grove, and the Focus ring leaf trail. |
| 29 Nov 2026 | Added the Ocean/Ocean Light value-proposition intro (`SHIP-63`): three theme-gated baked pages, Forest/other themes unchanged, live chrome and goal step intact, with an Ocean-only dots/arrow adjustment for short windows, Ocean goal-step accent, a contrast-safe Back pill, and a goal-step Back fix; `OceanOnboardingTest` (Ocean, Ocean Light, Forest, goal-step Back) + mapping unit test pass on SM-X115, with page and Forest-regression screenshots. |
| 29 Nov 2026 | Completed the dated product/UX/QA/accessibility audit. Key findings: Today is built but flag-off in the live config; the goal promise is not delivered (no editor, Home ignores it); the 4/day goal conflicts with the 3/week north star; guest installs silently create a cloud identity/sync; App Limits is live but beta with reboot/DND/usage/permission/overlay/a11y risks; theme copy leaks; 19 routes/34 dialogs. The recommended next release is “First Three”. Evidence: [`docs/reviews/2026-11-29-product-ux-audit.md`](docs/reviews/2026-11-29-product-ux-audit.md). |
| 19 Nov 2026 | Shipped A11Y-02/03 (`SHIP-17`, `d4d2312`), the adaptive shell/Home/Focus (`SHIP-18`, `bf99695`), two-pane Settings/Progress/Missions (`SHIP-19`), permission/feedback/undo (`SHIP-20`, `2536f55`), Tide Garden/visual polish (`SHIP-21`, `100fbea`), TEST-01b coverage (`SHIP-22`), A11Y-05 motion/haptics (`SHIP-23`, `7de9980`), the 130/200% large-text pass (`SHIP-24`, `c0092a5`), TalkBack semantics (`SHIP-25`, `db190fd`), localization QA (`SHIP-26`, `7b317b2`), the adaptive matrix (`SHIP-27`, `54f43cd`), and theme-wide Ocean bubbles (`SHIP-28`, `21d8b69`). Device suite: 25 standard + 5 opt-in adaptive tests pass on the SM-X115. |
