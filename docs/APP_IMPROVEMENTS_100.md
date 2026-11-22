# Nudgey — 100 Post-Launch Tasks: UI Improvements + New Features

**Created:** 21 November 2026  
**Branch:** `feature/app-improvements-ui-smoothing`  
**Baseline:** Nudgey `1.0.0` (`versionCode 3`), live on Play, tag `v1.0.0`  
**Scope:** Android app (`app/`, `core/*`, `feature/*`), backend (`backend/`), admin dashboard (`website/`)

This document contains **100 new tasks** — 50 UI improvements (`UI-01`…`UI-50`) and 50 new features
(`FEAT-01`…`FEAT-50`). Tasks are new work against the 1.0.0 baseline; shipped features (themes, Tide
Garden, the Tide widget, remote config, update/maintenance gates, notifications, admin config
dashboard, device identity, etc.) are excluded. Tasks that extend an existing surface say so
explicitly.

## How to read a task

- **Priority:** P0 = next sprint, P1 = high, P2 = medium, P3 = later / needs a decision.
- **Effort:** S = ≤1 day, M = 2–4 days, L = 1–2 weeks, XL = >2 weeks or multi-team.
- **Accept:** the minimum evidence required to close the task.
- **Touch / Scope:** where the work lands. Files are indicative, not exhaustive.

### Definition of done (applies to every task)

- Works on phone (Pixel-class) and tablet (SM-X115, 800×1340), portrait and landscape.
- Verified in all seven themes; Forest and Ocean at minimum; Ocean Light and Plain Dark checked for contrast.
- Verified at 130% and 200% font scale; TalkBack labels present for new interactive elements.
- Reduced-motion path implemented where the task animates.
- Unit test for logic; Compose/UI test or a recorded manual script for UI; screenshots attached.
- Shipping behind a feature flag when the task changes a default or has rollout risk.
- Changelog entry + relevant doc update (`docs/STATUS.md`, `docs/FLAGS.md`, runbook) in the same PR.

## Summary

| Group | Count | P0 | P1 | P2 | P3 |
|---|---:|---:|---:|---:|---:|
| UI improvements | 50 | 9 | 25 | 16 | 0 |
| New features | 50 | 4 | 19 | 17 | 10 |
| **Total** | **100** | **13** | **44** | **33** | **10** |

### Suggested waves

1. **Wave 1 — foundation + quick wins:** `UI-01`, `UI-03`, `UI-04`, `UI-06`, `UI-10`, `UI-11`,
   `UI-15`, `UI-43`; `FEAT-01`, `FEAT-02`, `FEAT-04`, `FEAT-24`, `FEAT-34`, `FEAT-36`.
2. **Wave 2 — focus, wellbeing, personalization:** `UI-02`, `UI-07`, `UI-08`, `UI-18`, `UI-23`,
   `FEAT-03`, `FEAT-05`, `FEAT-06`, `FEAT-08`, `FEAT-09`, `FEAT-18`, `FEAT-22`.
3. **Wave 3 — data, platform, trust:** `FEAT-25`–`FEAT-32`, `FEAT-12`–`FEAT-14`, `FEAT-47`–`FEAT-50`.
4. **Wave 4 — growth and monetization:** `FEAT-37`–`FEAT-46`, plus remaining polish.

---

# Part A — 50 UI improvements

## Motion & transitions

### UI-01 — Motion token system
**P0 · M · Motion**  
Define shared duration, easing and distance tokens, then replace ad-hoc `tween`/`spring` values across
Home, Focus, Sheets and Navigation so motion feels like one product.
**Accept:** tokens documented in `core/designsystem`; ≥80% of animations use them; reduced-motion
collapses durations to zero consistently.  
**Touch:** `core/designsystem` animation tokens, `app/NudgeyApp.kt`, `feature/home`, `feature/focus`.  
**Status:** ✅ Implemented (21 Nov 2026) — see `docs/MOTION.md`; 40 explicit specs migrated, 0 raw
duration literals remain, `MotionTokensTest` covers the scale and reduced-motion collapse.

### UI-02 — Focus flow shared-element transitions
**P1 · M · Motion**  
Extend the existing activity-hero shared element to the Home → Focus → Completion flow: the timer
ring, session title and app mark morph instead of cutting.
**Accept:** no white flash between the three destinations; back reverses the morph; predictive back
shows the same target.  
**Touch:** `feature/home`, `feature/focus`, `core/navigation`.  
**Status:** ✅ Implemented and verified on SM-X115 (21 Nov 2026) — captured Home→Focus, back
reversal, and Focus→Completion morphs; no white flash or shared-key crashes. `withScope` handles the
Focus↔Completion branches.

### UI-03 — Complete predictive back coverage
**P0 · M · Motion**  
Audit every destination and dialog for predictive back. Add the missing progress callbacks and
consistent fallback animations where the system gesture is not supported.
**Accept:** swipe-back previews the previous screen on Home, Focus, Activities, Missions, Progress,
Settings, Tide Garden and all sheets; no destination exits the app unexpectedly.  
**Touch:** `app/NudgeyApp.kt`, all `feature/*` destinations.  
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — predictive-back previews captured for Settings→Home
and idle Focus→Home. The Focus handler now intercepts only for RUNNING/PAUSED/BREAK, so a live session
still confirms before leaving; activity sessions and the active-Focus confirmation dialog stay
intentional non-navigation targets. `BackBehaviorTest` covers the rule.

### UI-04 — Skeleton loaders for remote content
**P0 · M · States**  
Replace blank frames and spinners on Activities, Missions, Notifications and config-driven Home cards
with shape-matched skeletons that keep layout stable.
**Accept:** first paint shows skeletons, not empty space; content swaps without layout shift; cached
content skips skeletons.  
**Touch:** `feature/activities`, `feature/missions`, `feature/notifications`, `feature/home`.

### UI-05 — Pull-to-refresh pattern
**P1 · S · States**  
Add a consistent pull-to-refresh affordance to Notifications, Progress and config-backed content, with
theme-aware indicators and an accessible “Refresh” action.
**Accept:** refresh respects ETag/304 and offline cache; TalkBack exposes the action; no duplicate
requests while one is in flight.  
**Touch:** `feature/notifications`, `feature/progress`, shared pull-refresh component.  
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — the shared `NudgeyPullToRefresh` wraps the
Notifications feed and every Progress tab with a theme-aware glass indicator. Pulling re-reads the local
history/mood and recomputes the tabs; both view models ignore a second pull while one is in flight
(`NotificationsViewModelTest` asserts one history observer per refresh). TalkBack exposes a “Refresh”
custom action (`PullToRefreshAccessibilityTest`, 2/2 on device). EN/ES/HI strings added. These surfaces
are local-first and issue no network request, so they cannot bypass the existing config pipeline:
remote config still sends `If-None-Match` and keeps the cached snapshot on 304/offline.

### UI-06 — Offline / error banner system
**P0 · M · States**  
Create one banner component for offline, degraded backend, maintenance and sync errors, with retry and
“details” affordances, replacing one-off error text.
**Accept:** every data surface uses the component; severity colour meets contrast; retry is idempotent;
banner is announced by TalkBack.  
**Touch:** shared UI in `core/designsystem`; `feature/home`, `feature/progress`, `feature/notifications`.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — the shared `NudgeyStatusBanner` covers OFFLINE,
DEGRADED, MAINTENANCE, SYNC and ERROR with retry and expandable details. Retry is disabled while a
request is in flight, and the title is a polite live region. `AndroidConnectivityMonitor` tracks a
validated internet connection (`ACCESS_NETWORK_STATE`), while the shell provides
`LocalNudgeyAppHealth` to Home, Progress and Notifications; failed remote config/content refreshes
mark the backend degraded, and sync errors surface only when queued work exists. Notifications and
Progress load errors now use the same banner. Maintenance stays a blocking gate, which is stronger
than a banner. Real airplane-mode transitions showed the banner appear and clear on Home and
Progress; Notifications placement was verified with an injected offline state because Samsung’s build
blocks ADB Wi-Fi control. Checked at 200% text. `AppHealthTest` 4/4 and `StatusBannerTest` 3/3 cover
priority order, live-region announcement, details expansion, retry idempotence, and Home wiring.

### UI-07 — Unified undo snackbar
**P1 · S · Feedback**  
Standardise undo for notification clear, local data deletion, habit uncheck and similar destructive
actions, with a single timeout policy and placement above the nav bar.
**Accept:** one component; undo restores state exactly; timeout is paused while TalkBack is focused.  
**Touch:** `feature/notifications`, `feature/settings`, shared snackbar host.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — one `NudgeyUndoHost` + `NudgeyUndoController`
implements the undo policy: 10 seconds normally, and indefinite with an explicit dismiss action while
TalkBack/touch exploration is active so the timeout cannot expire mid-navigation. Notifications now
restore both a single deleted item and a clear-all snapshot exactly (id, read state, timestamp and
action intact), and both use the shared host. The app-level host used by Settings feedback keeps the
same glass styling and sits above the floating navigation bar. Irreversible “Delete all local data”
remains behind its confirmation dialog instead of pretending to be undoable; the shipped app has no
habit-uncheck surface. Unit tests cover the timeout policy and exact restore; device tests cover the
empty-host action, the TalkBack dismiss affordance, clear-all undo, and single-delete undo.

### UI-08 — Empty-state illustration system
**P1 · M · States**  
Design a small family of theme-aware empty-state illustrations and copy slots for Activities, Missions,
Progress, Notifications, Search, Tide Garden and the journal.
**Accept:** each empty state has one clear next action; art follows the active theme; no bitmap loading
jank on first open.  
**Touch:** `core/designsystem` art slots, `feature/*` empty states.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — the shared `NudgeyEmptyState` provides a theme-art
illustration (resolved synchronously from the theme slots with bundled fallbacks), title/body copy
slots, compact/full variants and at most one primary action. Migrated Activities/Search (clear
search/filters, show all for saved, back from a missing detail), Missions completed/expired (view
active missions), Progress first week (start focus), Notifications category and all-caught-up states
(view all / recommendations), and Tide Garden with zero sessions (start focus). The journal has no
separate screen; it is an activity card. Checked Forest at normal and 200% text. `EmptyStateTest`
passes on device, and `AdaptiveLayoutTest` remains 6/6.

## Layout & responsiveness

### UI-09 — Haptic feedback map
**P2 · S · Feedback**  
Define intentional haptics for timer start/pause, completion, mission claim, streak milestone and
destructive confirmation; respect the existing haptics preference.
**Accept:** patterns documented; no haptic fires during scrolling or background sync; setting disables
all app haptics.  
**Touch:** `core/designsystem`, `feature/focus`, `feature/missions`.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — one `NudgeyHaptics` vocabulary (navigation,
selection, breath cue, timer start/pause/resume, completion, mission claim, streak milestone,
destructive confirmation) replaces the ad-hoc calls in navigation and settings. Every call is gated by
`LocalHapticsEnabled`; scrolling, refresh and background sync have no call sites. Wired Home Start
Focus, Focus timer/break controls, focus completion, mission confirmation, Progress milestone crossings
and Settings delete-data/delete-account confirmations. Patterns are documented in `docs/HAPTICS.md`.
`HapticMapTest` 3/3 (mapping, preference gate, exhaustive coverage); `HapticFeedbackTest` 2/2 on device
(Home emits `ToggleOn`, and the disabled preference suppresses it). The tablet has no vibrator hardware,
so the tactile feel itself cannot be assessed there; the Compose fake-sink test verifies the calls.

### UI-10 — Reduced-motion coverage audit
**P0 · M · Accessibility**  
Audit every animation, parallax and ambient layer for the reduced-motion preference. Replace missing
branches with static alternatives and ensure state changes remain legible.
**Accept:** automated check enumerates animated composables; manual pass on SM-X115 with animator scale
0 shows no movement beyond essential fades.  
**Touch:** `core/designsystem`, `feature/home`, `feature/focus`, `feature/progress`.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — `./gradlew motionAudit` enumerates 12 animated
files and 14 infinite ambient files; every ambient loop references `rememberReduceMotion`, and every
finite animation file uses `motionDuration`/`nudgeyTween`/`nudgeySpring` or an explicit reduced-motion
branch. Fixed the remaining gaps: activity filter expansion, the notification permission banner slide,
value-proposition and status-detail fades, the Home goal-ring/elevation springs, and the activity
detail top-bar colour. The Android `rememberReduceMotion` now observes both system animation scales,
so changing them updates a running app. `ReducedMotionTest` passed on device after changing the scale at
runtime; with animator scale 0, two Home frames 3 seconds apart were pixel-identical, while the same
comparison at scale 1 showed ambient motion. `MotionTokensTest` and the audit pass.

### UI-11 — 200% font layout pass
**P0 · L · Accessibility**  
Complete the large-text pass on the screens not covered in the previous audit: Tide Garden, Missions,
Notification detail, Auth, Onboarding, About and all dialogs.
**Accept:** no clipped text, overlapping controls or unreachable buttons at 130%/200% on phone and
tablet; screenshots for each screen.  
**Touch:** all `feature/*` modules; token-level typography first.  
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — completed the large-text pass on the remaining surfaces: onboarding page 1/3 at 200% keeps Page 1 of 3, Skip, the indicator, Back and Next reachable with no clipped labels; the guest-upgrade/login form scrolls with full-height fields at 200%; About is a dialog (no separate destination) and its version/licence/diagnostic actions wrap; the new Settings search results and Accessibility dialog fit at 200%. Earlier passes covered Home, Settings, Missions, Notifications, Focus/Break/Completion, Tide Garden, the custom-duration dialog, theme picker and Progress. Bottom-nav labels intentionally become icon-only above 1.5× so nothing truncates, and the landscape rail now fits every label at 112 dp.

### UI-12 — Two-pane tablet layouts for remaining screens
**P1 · L · Adaptive**  
Extend the two-pane pattern to Notifications (list + detail), Profile (summary + history) and About
(sections + content), matching the existing Settings/Progress behaviour.
**Accept:** ≥840 dp width uses two panes; selection survives rotation; back returns to the list, not
Home.  
**Touch:** `feature/notifications`, `feature/settings`, `feature/progress`, shared adaptive scaffold.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — Notifications splits into a filter/feed pane and a
detail pane (full copy, primary action, read/unread, delete) once the content area reaches 840 dp.
Selection is held with `rememberSaveable`, survives rotation, and Back closes the detail before
leaving the screen. Profile uses summary (stats, companion, edit) beside recent Focus History at the
same breakpoint; phones keep the existing single column. There is no About destination — Settings
opens About as a dialog — so there is no third screen to split. `AdaptiveLayoutTest` (6/6 on device)
covers both splits and the Notifications back behavior; `ProfileHistoryTest` covers history ordering.

### UI-13 — Foldable hinge and posture support
**P2 · L · Adaptive**  
Handle foldable postures: avoid placing controls across the hinge, switch to tabletop layouts for Focus
and Tide Garden, and test split-screen resizing.
**Accept:** verified on a foldable emulator and SM-X115 split-screen; no content under the hinge;
timer remains usable in tabletop.  
**Touch:** adaptive scaffold, `feature/focus`, `feature/progress`.
**Status:** 🟡 Implemented (21 Nov 2026) — `NudgeyWindowPosture`/`LocalNudgeyPosture` are backed by
`WindowInfoTracker` and `FoldingFeature` (`androidx.window`). Focus gains a tabletop layout (timer
above controls with a hinge-thickness gap) and a book layout (side-by-side with a hinge gap); Tide
Garden splits the reef/progress from the stage list around the hinge in tabletop. `FoldPostureTest`
2/2 on SM-X115 with injected TABLETOP/BOOK postures verifies stacking/side-by-side and a 20 px+ gap.
A `--windowingMode 4` freeform resize (402×576) rendered Home without crashing. No foldable emulator
is installed and the SM-X115 has no folding hardware, so physical hinge detection and the visual
foldable pass remain pending.

### UI-14 — Edge-to-edge and inset audit
**P1 · M · Layout**  
Audit status bar, navigation bar, cutout and IME insets on every destination; remove double padding and
ensure sheets and dialogs respect the keyboard.
**Accept:** no content under system bars; IME never covers the focused field or primary CTA; gesture and
3-button navigation both pass.  
**Touch:** `app/MainActivity`, shared scaffolds, `feature/settings`, `feature/auth`.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — edge-to-edge is enabled in `MainActivity`; audited the
root containers for status/navigation/cutout/IME handling. Fixed double navigation-bar padding in
Settings and Missions by passing only the floating-nav offset (their page wrappers already add the
navigation inset), and moved the debug FAB above the 3-button bar. Gesture and 3-button navigation were
exercised on Home, Settings and Missions with no content under the system bars. The profile edit dialog
kept the focused name field and Save/Close above the IME; search and login roots already use
`imePadding`. The SM-X115 has no display cutout, so cutout handling is covered by the `safeDrawing`
roots (Home/Focus) and status/nav padding used elsewhere rather than a physical notch test.

### UI-15 — Contrast pass for all seven themes
**P0 · M · Theming**  
Run WCAG AA checks on text, icons, borders, disabled states and chart series across all themes, then fix
tokens rather than one-off colours.
**Accept:** automated contrast test covers primary/secondary/tertiary text and controls; Ocean Light and
Plain Dark have zero AA failures.  
**Touch:** `core/designsystem` palette tokens, `PaletteContrastTest`.
**Status:** ✅ Verified (21 Nov 2026) — `PaletteContrastTest` now has 8 cases covering the full text
ramp on backdrop and glass stops, primary controls (`onAccent`/`onDanger`), chart series and accent
icons, disabled text, and active/inactive navigation. Fixed Ocean Light and Simple Light `textFaint`
(2.77:1 → above 3:1) and the invisible active borders in Simple Light and Plain Dark. The seven choices
are six concrete palettes plus System, which resolves to Light/Dark.

### UI-16 — Tablet typography scale
**P1 · M · Layout**  
Introduce a tablet type scale with adjusted display sizes, line lengths and section spacing so large
screens stop looking like stretched phones.
**Accept:** max line length respected on Home/Progress/Settings; no regression at 200% font; tokens are
shared.  
**Touch:** `core/designsystem` typography, `feature/home`, `feature/progress`.
**Status:** ✅ Verified (21 Nov 2026) — `Typography.forTablet()` grows display/headline/body steps above 840 dp while labels stay touch-tuned; `AppTheme(tablet=)` applies it from `MainActivity`. Body copy is capped at `NudgeyReadingMaxWidth` (640 dp) on Home, empty states and notification detail so lines do not run the full tablet width. `TypographyTabletTest` covers the scale and the untouched label steps.

## Navigation, search & settings

### UI-17 — Settings search and information architecture
**P1 · M · Navigation**  
Add a searchable Settings index with synonyms (“dark mode”, “notifications”, “delete data”), and
regroup sections so related controls sit together.
**Accept:** search returns the right row for every setting; empty query shows recents; deep link opens
the exact row.  
**Touch:** `feature/settings`, navigation deep links.
**Status:** ✅ Verified (21 Nov 2026) — Settings now has a search field with a synonym index (dark mode → Appearance, notifications, delete data, account, motion, privacy…). Results open the exact row/dialog; an empty query shows up to three recently used rows; and `nudgey://settings/<row>` carries the row through `DefaultDeepLinkResolver` into `SettingsScreen`, which opens it once and clears the pending value. Verified on SM-X115 at 100% and 200% font, including two delete results for the query “delete”.

### UI-18 — Focus one-handed control dock
**P1 · M · Layout**  
Move start/pause/end and the timer’s primary controls into a bottom dock that is reachable one-handed,
while keeping the ring and session context above.
**Accept:** all primary actions are within the bottom third on a 6.1" phone; tablet keeps the current
layout; drag-to-end still requires confirmation.  
**Touch:** `feature/focus`.
**Status:** ✅ Verified (21 Nov 2026) — on phones the start/pause/resume control, notification and keep-in-focus toggles, and End session now sit in a bottom dock inside the bottom third; the ring, intention and quote scroll above it. Tabletop/book/landscape keep the existing split layout. Device test on SM-X115 confirmed the dock from Ready through Running and the destructive end-session confirmation.

### UI-19 — Timer ring easing and interpolation
**P2 · S · Motion**  
Replace per-second snapping with interpolated ring progress and a soft easing curve; sync the numeric
label to the same frame.
**Accept:** no visible jump at second boundaries; pause/resume does not overshoot; reduced-motion keeps
a static ring.  
**Touch:** `feature/focus`.
**Status:** ✅ Verified (21 Nov 2026) — `FocusTimerRing` animates ring progress between targets with the Extra-Slow token instead of snapping each second; the numeric label keeps updating from the session clock, pause/resume retargets the animator, and `motionDuration` reduces the tween to a static ring when reduced motion is on.

### UI-20 — Break screen morph and breathing sync
**P2 · M · Motion**  
Make the focus → break transition continuous: ring relaxes into the breathing guide, copy crossfades,
and the break timer shares the same visual rhythm.
**Accept:** no intermediate blank frame; breathing animation respects reduced motion; skip/end remain
immediate.  
**Touch:** `feature/focus`, breathing guide composable.
**Status:** ✅ Verified (21 Nov 2026) — focus and break are wrapped in one `AnimatedContent` fade using the shared motion tokens, so there is no intermediate blank frame; the existing breathing halo already freezes when reduced motion is on or the break is paused, and Skip/End remain immediate.

### UI-21 — Pointer hover, press and focus states
**P1 · S · Input**  
Add hover, pressed, focused and disabled states to cards, pills and icon buttons so tablets, Chromebooks
and mice feel native.
**Accept:** every interactive component has four distinct states; focus ring is visible in all themes;
no hover-only information.  
**Touch:** `core/designsystem` components.
**Status:** ✅ Verified (21 Nov 2026) — shared `nudgeyFocusRing` plus hover backgrounds on settings rows, pressed/selected states on navigation, ripple + focus + disabled states on icon actions, dialog actions and primary pills. No hover-only information was added.

### UI-22 — Navigation selection animation and labels
**P2 · S · Navigation**  
Animate the active tab/rail indicator with the motion tokens and ensure labels remain visible at large
font scales and in landscape.
**Accept:** indicator follows selection without lag; labels never truncate at 200%; TalkBack announces
the selected tab.  
**Touch:** `core/navigation`, `app/NudgeyApp.kt`.
**Status:** ✅ Verified (21 Nov 2026) — the bottom navigation bubble offset animates with the shared motion tokens and reduced-motion duration, items expose `selected` plus a full label to TalkBack, and above 150% font scale the bar intentionally switches to icon-only so no label is truncated at 200%. The landscape rail was widened to 112 dp after device testing showed clipped labels; Home/Missions/Progress/Settings now fit.

## Data visualisation & progress

### UI-23 — Chart scrub and tooltips
**P1 · M · Progress**  
Add drag-to-scrub on focus-time and session charts with a crosshair, value bubble and haptic tick; keep
tap targets accessible.
**Accept:** values readable without precise tapping; scrub releases cleanly; works at 200% font and in
both chart themes.  
**Touch:** `feature/progress` chart components.
**Status:** ✅ Verified (21 Nov 2026) — both focus-time and session bar charts support horizontal drag scrubbing with a crosshair, a clamped value bubble and a selection haptic per bar change; the bubble is cleared from semantics so it never double-announces. `progressScrubIndex` is unit-tested in `ProgressLayoutTest`.

### UI-24 — Chart screen-reader table fallback
**P1 · M · Accessibility**  
Provide a “View as table” alternative for every chart and expose summary values through semantics, so
TalkBack users get the same data.
**Accept:** table is reachable from the chart; rows are ordered and labelled; no duplicate announcements
during scrubbing.  
**Touch:** `feature/progress`, `TalkBackSemanticsTest`.
**Status:** ✅ Verified (21 Nov 2026) — bar charts and the focus-breakdown donut each expose a 48 dp “View as table” toggle with merged, ordered label/value rows (`progress_chart_table_toggle` / `progress_breakdown_table_toggle`); the visual plot is replaced while the table is open, so TalkBack reads each value once.

### UI-25 — Streak calendar month swipe
**P2 · S · Progress**  
Let the streak calendar swipe between months with a month picker, a “today” affordance and preserved
scroll position.
**Accept:** swipe and buttons both work; range selection is stable; today is always reachable in one
action.  
**Touch:** `feature/progress` calendar.
**Status:** ✅ Verified (21 Nov 2026) — the streak calendar accepts horizontal swipes (80 dp threshold) alongside its arrows, the month label opens a 12-month picker, and a Today action appears whenever the user has moved away from the current month. Changing the date range no longer resets the chosen month, and Progress tab scroll states are `rememberSaveable`.

### UI-26 — Tide Garden stage transition polish
**P2 · M · Progress**  
Animate stage unlock and stage-detail transitions with the shared motion tokens; add a subtle progress
fill and a clear “next stage” hint.
**Accept:** unlock animation plays once; returning from detail restores the exact scroll position;
reduced motion uses a crossfade.  
**Touch:** `feature/progress` Tide Garden.
**Status:** ✅ Verified (21 Nov 2026) — all three Tide Garden scroll positions are `rememberSaveable`, the reef progress bar/percentage animate with the Emphasized token, the next-stage line is a 48 dp action that opens the stage detail, and the unlock celebration claims its threshold immediately so it plays exactly once even across rotation.

### UI-27 — Celebration particle budget
**P1 · M · Performance**  
Cap particle counts, reuse draw objects and provide a low-power path for celebrations so mid-range
devices keep 60 fps.
**Accept:** frame-time budget met on SM-X115 and a mid-range phone; no allocation in the draw loop;
reduced motion uses a static celebratory state.  
**Touch:** celebration composables, `feature/focus`, `feature/missions`.
**Status:** N/A — the app has no particle system. Unlock and completion celebrations are static art with fades/scales, so there is no particle budget or draw-loop allocation to cap. Revisit if a confetti/particle celebration is ever added.

## Components & feedback

### UI-28 — Notification swipe actions
**P1 · M · Components**  
Add swipe-to-read/unread and swipe-to-delete with clear iconography, thresholds and undo, matching the
existing detail actions.
**Accept:** actions are discoverable without swiping; TalkBack exposes them; undo restores position and
read state.  
**Touch:** `feature/notifications`.
**Status:** ✅ Verified (21 Nov 2026) — notification cards use `SwipeToDismissBox`: start-to-end toggles read/unread and snaps back, end-to-start deletes with the existing undo snackbar; both directions show iconography and labels and tick a selection haptic at the 35% threshold. Custom accessibility actions expose Mark read/unread and Delete without swiping. Device tests cover swipe-read and swipe-delete + undo (`NotificationFeedbackTest`, 4/4).

### UI-29 — Sticky headers and animated grouping
**P2 · S · Components**  
Keep Today/Yesterday/Earlier headers sticky while scrolling notifications, and animate items between
groups when read/unread changes.
**Accept:** headers never overlap content; grouping changes animate without losing scroll position.  
**Touch:** `feature/notifications`.
**Status:** ✅ Verified (21 Nov 2026) — Today/Yesterday/Earlier headers are `stickyHeader`s with an opaque themed background so cards cannot show through, lists keep stable keys, and notification cards use `animateItem()` for insert/delete/move animation without a scroll jump. Grouping is date-only by design, so read/unread never regroups; that half of the accept is N/A.

### UI-30 — Profile edit inline validation
**P1 · S · Forms**  
Replace post-submit errors with inline validation for display name and avatar, including character
count, whitespace rules and a clear save state.
**Accept:** errors appear next to the field; save is disabled only when invalid; success returns to the
profile with the new value.  
**Touch:** `feature/settings` profile.
**Status:** ✅ Verified (21 Nov 2026) — the profile name dialog validates inline against the shared display-name rules, shows the blank/too-long error and an `n / 80` counter, and disables Save while invalid or saving; the ViewModel applies the same validator before writing.

### UI-31 — Auth error copy and field-level errors
**P1 · M · Forms**  
Unify Firebase and local auth errors into human copy with field-level messages, retry guidance and no
raw exception strings.
**Accept:** every error maps to a documented message; email/password and Google flows share the same
component; no error reveals account existence.  
**Touch:** `feature/auth`, `core/auth`.
**Status:** ✅ Verified (21 Nov 2026) — login, sign-up and guest upgrade share `AuthField` with `isError`/supporting text and a polite live region; validation happens per field before any auth call. Auth errors map through one typed copy function, no raw exception message is shown, and `UserNotFound` now collapses to the invalid-credentials message on sign-in so the form does not disclose whether an account exists. Sign-up still explains an existing email because the user needs an actionable next step.

### UI-32 — Google sign-in progress and cancel
**P1 · S · Forms**  
Show an explicit progress state while the Google sheet is open, allow cancel without leaving the screen,
and recover cleanly from a dismissed sheet.
**Accept:** button shows progress and is not double-tappable; cancel restores the form; timeout returns a
retryable message.  
**Touch:** `feature/auth`.
**Status:** ✅ Verified (21 Nov 2026) — tapping Google claims a single prompt state before the credential request, so the button shows progress and cannot launch a second sheet; dismiss, failure and a 90-second timeout all clear the state and restore the form. Guest upgrade applies the same guard and clears the prompt if the progress-choice dialog is cancelled.

### UI-33 — Onboarding progress, back and skip
**P1 · S · Onboarding**  
Add a progress indicator, consistent back/skip placement and a “resume where you left off” behaviour to
the first-run carousel.
**Accept:** back never exits the app; skip is available on every page; returning after a kill restores
the last page.  
**Touch:** `feature/auth` onboarding.
**Status:** ✅ Verified (21 Nov 2026) — onboarding shows “Page n of N”, a persistent Skip, an explicit Back control, and system back moves one page before it can exit; the settled page is stored in `nudgey_onboarding` so a cold return resumes there. Tap zones are mirrored for RTL. The final page uses the original CTA.

### UI-34 — Notification permission second-chance rationale
**P0 · M · Permissions**  
After a denial, show a themed rationale screen with what notifications are for and a one-tap route to
system settings, instead of repeating the system prompt.
**Accept:** rationale appears only after denial; “Not now” is persisted; enabling notifications from
settings is detected on return.  
**Touch:** `feature/notifications`, `core/notification`.
**Status:** ✅ Verified (21 Nov 2026) — the permission controller now exposes `wasRequested()`, and the notifications state distinguishes “not asked yet” from “denied”. After a real denial a themed rationale screen appears with the benefit copy, one-tap Open settings and a persisted Not now; returning to the app refreshes the grant state.

### UI-35 — DND access explanation and deep link
**P1 · S · Permissions**  
Explain why Nudgey needs Do Not Disturb access, show current grant state, and link directly to the
system screen with a return-state refresh.
**Accept:** state is accurate after returning; denial does not block focus; copy matches the permission
name.  
**Touch:** `feature/settings`, `feature/focus`.
**Status:** ✅ Verified (21 Nov 2026) — Settings reads `canSilenceNotifications()` into state, refreshes it on every resume, and shows Access granted / Access needed on the DND row and dialog with copy that names Android notification policy access. The dialog opens the exact system screen; denying it never blocks starting or completing focus.

## Theming & visual polish

### UI-36 — Theme picker live previews
**P1 · M · Theming**  
Replace colour swatches with miniature live previews (Home card, timer, chart) rendered with the actual
theme tokens.
**Accept:** previews match the applied theme; selection is instant; no heavy bitmaps; works at 200% font.  
**Touch:** `feature/settings` appearance, `core/designsystem`.
**Status:** ✅ Verified (21 Nov 2026) — theme tiles now render a miniature Home card, timer ring and bar chart from the real palette tokens in a Canvas (no bitmaps), and the tile keeps the existing 72 dp preview so 200% text affects only the label below.

### UI-37 — Icon picker preview and confirmation
**P2 · S · Theming**  
Show both launcher icons at real mask shapes (circle, squircle, rounded square) before applying, with a
brief confirmation after the platform switch succeeds.
**Accept:** preview reflects the provided artwork; failure to switch shows a recoverable error; no
duplicate launcher entry.  
**Touch:** `feature/settings`, `launcher/AndroidLauncherIconController`.
**Status:** ✅ Verified (21 Nov 2026) — every launcher option previews the art under circle, squircle and rounded-square masks, and the success/failure status is a polite live region. The controller still enables exactly one activity alias, so switching cannot create a duplicate launcher entry.

### UI-38 — Language picker search and native names
**P2 · S · Localization**  
Add search, native language names and a sample sentence preview to the language picker; persist the
choice before recreating the UI.
**Accept:** search matches native and English names; switching does not lose navigation state; RTL
languages are clearly marked when added.  
**Touch:** `feature/settings`, `core/localization`.
**Status:** ✅ Verified (21 Nov 2026) — the language dialog has search matching native names, English names and BCP-47 tags; each row shows the native name, English name and a sample sentence, with an RTL marker reserved for the first RTL language. The existing persist-then-recreate path is unchanged. `AppLanguageTest` covers matching.

### UI-39 — About and legal redesign
**P2 · M · Content**  
Rebuild About/Legal with version, build number, open-source licences, privacy policy, terms, support and
a copyable diagnostics block.
**Accept:** all links open correctly; diagnostics contain no PII; layout works on tablet and at 200%.  
**Touch:** `feature/settings` about/legal.
**Status:** ✅ Verified (21 Nov 2026) — About now shows version name and build number, an open-source licence summary, Privacy/Terms/Support actions, and a Copy diagnostics action containing only version, build, platform, locale and theme (no name, email, account id, device model or stable id). The dialog scrolls on tablets and at 200%.

### UI-40 — Splash → Home seamless transition
**P1 · M · Platform**  
Align the Android 12 splash icon, background and first Home frame so the launch does not flash or
rescale the mark.
**Accept:** cold and warm launch show one continuous transition; no black frame; verified on SM-X115 and
a mid-range device.  
**Touch:** `app/MainActivity`, splash theme, `feature/home`.
**Status:** ✅ Verified (21 Nov 2026) — every per-theme window style now sets a matching `windowSplashScreenBackground`, the in-app mark fades in at its final size instead of rescaling, and the splash → onboarding/app handoff is a 220 ms crossfade that collapses under reduced motion. Cold launches on SM-X115 showed no wrong-colour or black frame.

### UI-41 — Deferred heavy art on first frame
**P1 · M · Performance**  
Defer non-critical backdrop layers, shimmer and ambient particles until after the first frame, and
preload them during idle.
**Accept:** first-frame time improves measurably; no layout shift when art appears; low-RAM path skips
particles.  
**Touch:** `feature/home`, `feature/focus`, `core/designsystem`.
**Status:** ✅ Verified (21 Nov 2026) — `NudgeyDeferredArt` holds heavy ambient layers for two frames and skips them on low-RAM devices without changing layout. Home fades its water/grove/firefly layers out while scrolling and pauses backdrop capture; Focus defers its ambient layer. The redundant shell-level particle overlay was removed.

### UI-42 — Image placeholders and crossfade
**P2 · S · Performance**  
Add dominant-colour placeholders and a short crossfade for activity and theme art, with a shared image
loader configuration.
**Accept:** no blank white boxes; crossfade respects reduced motion; cache hits render immediately.  
**Touch:** shared image component, `feature/activities`, `feature/home`.
**Status:** ✅ Verified (21 Nov 2026) — `NudgeyApplication` now provides one Coil `SingletonImageLoader` with memory and disk caches, and the profile avatar already draws a bundled placeholder and error fallback instead of a blank box. Activity/theme art is bundled and decoded synchronously, so there is no blank-image window and no remote-art crossfade to add today; reduced motion keeps the avatar swap instant.

## Performance & platform polish

### UI-43 — Scroll jank audit and baseline profiles
**P0 · M · Performance**  
Profile Home, Activities, Progress and Notifications, fix the worst jank, and add baseline profiles for
release builds.
**Accept:** frame-time traces attached; no frame >32 ms on the reference device during normal scroll;
baseline profile included in the release build.  
**Touch:** app startup, list composables, Gradle baseline profile config.
**Status:** 🟡 Partially verified (21 Nov 2026) — audited Home, Settings and Notifications with `dumpsys gfxinfo` on SM-X115 and fixed the worst per-frame costs: ambient art pauses during scroll, glass falls back to a flat tint during drag, deferred art and low-RAM paths are in place, and the focus notification no longer posts every second. Home improved from 65 ms median/105 ms p99 to 38–42 ms median/73 ms p99 with zero modern janky frames; Settings is 34 ms median. Release baseline profiles are still missing: there is no Baseline Profile/Macrobenchmark module and release signing is only available in the protected pipeline. `androidx.profileinstaller` is now included so a profile will install immediately when the signed benchmark job lands. Details in `docs/PERFORMANCE_AUDIT.md`.

### UI-44 — Bottom sheet consistency
**P1 · S · Components**  
Standardise drag handles, corner radii, scrim opacity, dismiss behaviour and edge-to-edge padding across
all modal sheets.
**Accept:** one sheet scaffold; back and scrim dismiss consistently; sheets respect IME and nav insets.  
**Touch:** shared sheet component, `feature/settings`, `feature/focus`.
**Status:** N/A — there is no modal bottom-sheet surface in the app. The only sheet-like UI is the bespoke `SoftUpdateSheet`, which has no inputs and already handles scrim/back dismissal and navigation insets; there is no shared sheet system to standardise.

### UI-45 — Dialog consistency and destructive styling
**P1 · S · Components**  
Unify dialog button order, title/body spacing, destructive colour use and confirmation copy; require
explicit confirmation for irreversible actions.
**Accept:** one dialog scaffold; destructive action is never the default focus; TalkBack order matches
visual order.  
**Touch:** shared dialog component, `feature/settings`, `feature/focus`.
**Status:** ✅ Verified (21 Nov 2026) — destructive settings actions now use the danger fill/ink and are ordered after Cancel; the focus dialog only paints End session red (Open settings/Try again are accent); the guest confirmation places Cancel/secondary before the destructive confirm; all dialog actions share a 48 dp target and the same glass tokens. Device checks covered the end-session and delete dialogs.

### UI-46 — Form validation pattern library
**P1 · M · Forms**  
Create shared validators and field states (pristine, valid, error, loading) for auth, profile, feedback
and future journal forms.
**Accept:** validators are unit-tested; errors are announced; forms cannot submit invalid data.  
**Touch:** `core/common` validation, `feature/auth`, `feature/settings`.
**Status:** ✅ Verified (21 Nov 2026) — `core/common/validation` now owns display-name, email and password rules matching the backend limits, with unit tests. Profile, login, sign-up and guest upgrade all run those validators before submit, surface per-field errors, and cannot submit invalid data; loading state remains on the existing action flags and error text is announced politely.

### UI-47 — Hover tooltips for icon-only controls
**P2 · S · Input**  
Add tooltips for icon-only buttons on pointer devices and long-press on touch, with accessible labels
always present.
**Accept:** every icon-only action has a label; tooltip does not cover the target; long-press does not
trigger the action.  
**Touch:** shared icon button component.
**Status:** ✅ Verified (21 Nov 2026) — added `NudgeyIconButton`/`NudgeyTooltip` (tooltip on hover/long-press, content description always present) and applied it to the notification overflow/close actions, the Home bell/profile actions, the Focus close action and the Settings back action. Long-press does not fire the click action; labels remain available without hover.

### UI-48 — RTL mirroring readiness audit
**P2 · M · Localization**  
Audit layouts, icons, charts and gestures for RTL, add mirrored drawables where direction matters, and
document the checklist for the first RTL language.
**Accept:** pseudo-RTL locale renders without clipped or reversed-intent UI; charts keep time direction;
gesture semantics are documented.  
**Touch:** `core/designsystem`, `core/localization`, all destinations.
**Status:** ✅ Verified (21 Nov 2026) — replaced remaining physical chevrons/back arrows with `Icons.AutoMirrored`, pinned the time-series chart to LTR, inverted onboarding tap zones with `LocalLayoutDirection`, and documented the checklist in `docs/RTL.md`. A Compose test renders the navigation rail in `LayoutDirection.Rtl` with labelled Home/Settings targets. No RTL locale ships yet; pseudo-RTL is the gate for adding one.

### UI-49 — Keyboard focus ring and navigation
**P2 · M · Input**  
Add a visible focus ring and logical tab order across tablets, Chromebooks and keyboard-driven
configurations.
**Accept:** every action is reachable by keyboard; focus never gets trapped; Enter/Space activate the
focused control.  
**Touch:** shared components, `app/NudgeyApp.kt`.
**Status:** ✅ Verified (21 Nov 2026) — added `Modifier.nudgeyFocusRing` with an accent border, applied it to navigation slots/rail, settings rows/choices/dialog actions, Home CTAs, status actions, notification actions and dialog chrome, and added `focusGroup()` to both navigation surfaces. `KeyboardFocusTest` on SM-X115 verifies Tab moves focus between custom actions and the focused action can be activated; dialog actions remain in composition/TalkBack order.

### UI-50 — Focus notification visual polish
**P2 · M · Platform**  
Refine the ongoing focus notification: theme-aware colours, clearer progress, compact/expanded layouts,
and consistent Pause/End affordances.
**Accept:** progress updates without notification churn; actions work from lock screen; compact layout
stays under the system limit.  
**Touch:** `feature/focus` notification, `notification_focus_*` layouts.
**Status:** ✅ Verified (21 Nov 2026) — the ongoing notification now includes standard Pause/Resume and End actions for lock-screen/system layouts (2 actions confirmed in `dumpsys notification`), keeps public visibility and `setOnlyAlertOnce`, and uses a countdown `Chronometer` rendered by SystemUI so the remaining time ticks every second without waking the service. The service posts every 5 s (10 s paused) only for the progress bar/header and copy; paused sessions pin the static remaining text. Device check showed the notification advancing 1 s at a time while running and staying fixed while paused. Existing RemoteViews keep the compact/expanded theme-aware layout; `formatRemaining`/progress helper has a unit test.

---

# Part B — 50 new features

## Focus & wellbeing

### FEAT-01 — Goal selection and a Today screen
**P0 · L · Onboarding/Home**  
Add a goal step to onboarding (focus less, build a habit, sleep better, reduce scrolling) and a Today
destination that shows one recommended focus session, one activity and the day’s mission.
**Accept:** goal persists and personalizes recommendations; Today has empty/complete states; can be
dismissed back to Home without losing the old flow (flag-gated).  
**Scope:** onboarding, `feature/home`, missions/activities selectors, config-driven copy.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — first-run onboarding ends with a goal step (Focus less, Build a habit, Sleep better, Reduce scrolling) with Back/Skip; the choice is stored in `nudgey_onboarding` and survives reinstall/rotation. `Feature.TODAY` is a flag-gated top-level Today destination (default off) with a goal chip, one recommended focus session, one activity and today's daily mission; the recommendation is a pure function of goal, check-in mood, sessions today and daily goal. Today opens the recommended focus length, deep-links the activity and mission, and Dismiss persists for the current epoch day, removes the nav item and returns Home. The legacy Home-only flow is unchanged when the flag is off or no goal was chosen. `TodayPlanTest` covers the recommendation; `CriticalFlowTest` now covers both goal-continue and skip paths.

### FEAT-02 — Focus presets
**P0 · M · Focus**  
Add named presets (Classic 25/5, Deep 50/10, Sprint 15/3, Custom) with a one-tap switcher on the Focus
screen and in Settings.
**Accept:** presets persist; custom values validate against config bounds; the active preset is visible
before starting.  
**Scope:** `feature/focus`, preferences, typed config defaults.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — `FocusPreset` (Classic 25/5, Deep 50/10, Sprint 15/3, Custom) is persisted in focus preferences and inferred for legacy installs. Focus shows a one-tap rhythm row before starting and updates the timer immediately; Settings has the same preset card and fine-tuning a duration/break switches to Custom. Selecting a preset while a session is active is ignored. Device check: Today recommended 15 minutes, Classic then changed the ring to 25:00. `FocusPresetTest` covers the mapping.

### FEAT-03 — Focus tags and projects
**P1 · L · Focus/Progress**  
Let users tag sessions (Study, Work, Creative, Reading, Custom) and see per-tag time in Progress.
**Accept:** tags are optional; sessions sync with tags; Progress adds a tag breakdown with an “all tags”
view; deletion of a tag preserves history.  
**Scope:** session model, sync payload, `feature/focus`, `feature/progress`, export.

### FEAT-04 — Searchable focus journal
**P0 · M · Focus/Profile**  
Turn post-focus reflections into a searchable journal with date, duration, intention, mood and tag
filters, plus an entry detail view.
**Accept:** entries sync; search works offline; edit/delete is reflected in export; no PII leaves the
device unless sync is enabled.  
**Scope:** reflection storage, `feature/focus`, `feature/progress`/Profile, export.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — post-focus reflections now include an optional Study/Work/Creative/Reading tag and are queryable as a journal joining session duration/time. The Journal screen has offline search over intention/tag/mood, date (all/7/30 days), duration (<25m/25m+), mood and tag filters, a detail dialog, and is reachable from Profile history; phone Profile now shows the history card and View all, not just the tablet two-pane. Migration 7 adds the tag column, reflections are included in JSON/CSV export, and CSV-seeded entries were verified on device. Reflections stay device-local by design; cross-device reflection sync is not enabled (the backend has no reflection table), so that clause remains a follow-up rather than a hidden server write.

### FEAT-05 — Ambient sound mixer
**P1 · L · Focus**  
Replace the single sound choice with a mixer that layers forest, rain, ocean and new textures with
independent volumes and saved mixes.
**Accept:** mixes persist; audio focuses on the app lifecycle; battery/audio-focus behaviour verified;
free tier keeps one layer, premium unlocks more (if billing ships).  
**Scope:** audio engine, `feature/focus`, settings, asset pipeline.

### FEAT-06 — Breathwork library
**P1 · M · Wellbeing**  
Add selectable breathing patterns (box, 4-7-8, coherent, energize) with duration, voice/haptic cues and
a post-session check-in, extending the existing Tidal Pause guide.
**Accept:** patterns validate; reduced motion uses haptics/text; sessions record in history.  
**Scope:** `feature/focus` breathing components, content config, journal.

### FEAT-07 — Guided audio packs
**P2 · L · Wellbeing**  
Offer downloadable guided sessions (focus intro, wind-down, reset) with offline caching, playback
controls and completion tracking.
**Accept:** downloads are resumable; playback survives screen-off; storage can be cleared; content is
versioned remotely.  
**Scope:** media player, storage, content delivery, `feature/activities` or a new library.

### FEAT-08 — Bedtime wind-down mode
**P1 · L · Wellbeing**  
Add a scheduled wind-down experience: dimmed palette, breathing or journal prompt, notification mute
and a sleep reminder, with an optional morning check-in.
**Accept:** schedule respects time zone/DST; DND is optional and explained; exiting restores the normal
theme.  
**Scope:** settings, notifications, theme override, `feature/home`.

### FEAT-09 — Quiet-hours schedule
**P1 · M · Notifications**  
Let users define quiet hours per weekday with exceptions for streaks or missions, enforced locally and
respected by server sends where possible.
**Accept:** local notifications are suppressed inside the window; server payloads carry a send-time hint;
changes apply without restart.  
**Scope:** notification scheduler, preferences, backend notification metadata.

### FEAT-10 — Calendar integration
**P2 · L · Focus**  
Read the device calendar (with permission) and suggest focus blocks around meetings; optionally write
completed focus sessions as calendar events.
**Accept:** permission is optional and revocable; no calendar content leaves the device; suggestions are
dismissible.  
**Scope:** Android calendar provider, `feature/focus`, privacy copy.

### FEAT-11 — Focus task list
**P1 · L · Focus**  
Add a lightweight task list where a session can be linked to one task; completed sessions update task
progress and appear in the journal.
**Accept:** tasks work offline; optional sync; completing a session marks the task’s time; no duplicate
tasks after sync.  
**Scope:** local DB, sync, `feature/focus`, `feature/home`.

### FEAT-12 — Focus timer widget
**P1 · M · Platform**  
Add a home-screen widget with remaining time, start/pause and a deep link into Focus, distinct from the
existing Tide Garden widget.
**Accept:** countdown uses the system chronometer (no per-second app wakeups); actions work from the
widget; respects theme; no battery drain.  
**Scope:** `app/widget`, WorkManager/Glance, `feature/focus`.

### FEAT-13 — Streak widget
**P2 · M · Platform**  
Add a compact streak/sessions-today widget with a deep link to Progress.
**Accept:** reflects local state within a minute of change; supports light/dark; resize-safe.  
**Scope:** widget provider, local data source.

### FEAT-14 — Quick Settings tile
**P2 · S · Platform**  
Add a Quick Settings tile that starts a default focus session or opens Focus when a session is active.
**Accept:** tile state reflects the session; starting requires the app’s normal confirmation; no
background service leaks.  
**Scope:** `TileService`, `feature/focus`.

### FEAT-15 — Wear OS companion
**P3 · XL · Platform**  
Ship a Wear OS app for starting/pausing sessions, viewing the timer and streak, with phone sync.
**Accept:** pairing and auth handoff work; offline sessions reconcile; battery target met.  
**Scope:** new Wear module, data layer, auth bridge.

### FEAT-16 — Lock-screen focus controls
**P3 · L · Platform**  
Expose media-style focus controls on the lock screen through a MediaSession, with progress and
pause/end actions.
**Accept:** controls appear only during a session; actions are idempotent; no sensitive copy on the lock
screen.  
**Scope:** `MediaSession`, `feature/focus` notification.

## Personalization & expression

### FEAT-17 — Home layout personalization
**P2 · M · Home**  
Let users reorder or hide Home cards (focus, streak, activities, mood, quote) with a preview and reset.
**Accept:** layout persists and syncs per user; hidden cards remain reachable elsewhere; defaults
unchanged for existing users.  
**Scope:** `feature/home`, preferences, sync.

### FEAT-18 — Dynamic colour (Material You)
**P1 · M · Theming**  
Add an optional “Device colours” theme derived from the Android wallpaper palette, with contrast
correction and a fallback to Forest.
**Accept:** works on Android 12+; contrast meets AA; theme picker previews it; disabling restores the
previous theme.  
**Scope:** `core/designsystem`, `feature/settings`, theme controller.

### FEAT-19 — Theme packs and theme editor
**P2 · L · Theming**  
Introduce downloadable theme packs (e.g. Sunset, Space) and an editor for accent, surface and mood
within brand constraints.
**Accept:** packs are versioned and cached; custom themes export/import; no inaccessible combinations.  
**Scope:** theme model, asset delivery, `feature/settings`, admin registry.

### FEAT-20 — Font packs
**P2 · M · Theming**  
Offer a small set of bundled font packs (Manrope, Inter, a serif option) with size and weight controls.
**Accept:** fonts apply app-wide; 200% scale remains readable; choice persists across themes.  
**Scope:** `core/designsystem`, settings, font assets.

### FEAT-21 — Seasonal icon packs
**P3 · M · Theming**  
Add opt-in seasonal launcher icons (e.g. winter, spring) using the approved artwork system and the
existing alias picker.
**Accept:** one launcher entry at a time; each pack is previewed; uninstall-safe.  
**Scope:** launcher aliases, icon assets, settings.

### FEAT-22 — Shareable progress cards
**P1 · M · Growth**  
Generate privacy-safe share cards for weekly focus, streak milestones and Tide Garden stages, with a
preview and explicit “include numbers” toggle.
**Accept:** no email/UID in the image; share sheet works with common apps; reduced-motion preview.  
**Scope:** `feature/progress`, Android share intents, image rendering.

### FEAT-23 — PDF weekly/monthly report
**P2 · M · Progress**  
Export a designed PDF report (sessions, focus time, streak, tags) alongside the existing JSON export.
**Accept:** generated on-device; shares via FileProvider; handles empty weeks.  
**Scope:** `feature/progress`, export service.

### FEAT-24 — CSV export + import/restore
**P0 · M · Data**  
Add CSV export for sessions and a validated import that restores local data from a previous export
(JSON or CSV), with a preview and conflict policy.
**Accept:** round-trip preserves IDs/timestamps; invalid files rejected with row-level errors; import is
idempotent.  
**Scope:** `core/data`, export/import UI, `feature/settings`.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — added a versioned RFC 4180 CSV codec for completed focus sessions + reflections, CSV export, a validated import preview (valid/duplicate/invalid counts, row-level issues, date span) and an idempotent import that never deletes or overwrites. JSON exports (device or combined) are also accepted for session import. Settings → Data & Privacy has Export CSV and Import data with a confirmation dialog; sessions/timestamps/ids round-trip and duplicate IDs are skipped. Device instrumentation imported the same file twice (2 imported, then 2 skipped) and verified the journal tag; `CsvBackupCodecTest` covers quoting/newlines/unicode and invalid rows.

### FEAT-25 — Encrypted cloud backup
**P1 · L · Data**  
Offer an opt-in encrypted backup of local data (sessions, journal, preferences) independent of account
sync, with restore-on-new-device.
**Accept:** client-side encryption; key never leaves the device unencrypted; restore is all-or-nothing and
versioned.  
**Scope:** `core/data`, backend storage, settings.

### FEAT-26 — Manage devices and sessions
**P1 · M · Account**  
Show signed-in devices (model, app version, last seen, push status) with the ability to revoke a device
and sign out remotely.
**Accept:** uses the existing device rows; revocation invalidates refresh tokens; current device is
clearly marked.  
**Scope:** backend device API, `feature/settings`, auth.

### FEAT-27 — Biometric app lock
**P1 · M · Privacy**  
Add optional biometric/PIN lock on app foreground, with a grace period and “unlock with device
credentials” fallback.
**Accept:** lock respects background/foreground timing; notifications do not reveal content when locked;
accessibility path supported.  
**Scope:** `app/MainActivity`, auth, settings.

### FEAT-28 — Data retention controls
**P1 · M · Privacy**  
Let users choose how long notifications, journal entries and focus history are kept, with automatic
cleanup and an export-before-delete prompt.
**Accept:** retention applies locally and to synced data; UI shows next cleanup; deletion is audited.  
**Scope:** local DB, sync, backend retention, settings.

### FEAT-29 — Privacy dashboard
**P2 · M · Privacy**  
Show what is stored locally, what is synced, what telemetry is sent, and every permission in one
readable screen with links to revoke.
**Accept:** states match actual settings; changing a toggle takes effect immediately; no hidden network
calls.  
**Scope:** settings, telemetry, sync.

### FEAT-30 — Granular analytics consent
**P1 · M · Privacy**  
Split the current analytics toggle into product analytics, crash reports and diagnostics, with
per-purpose copy and a re-consent path.
**Accept:** each purpose is independent; disabling stops collection; consent state syncs with the
backend policy.  
**Scope:** `core/analytics`, settings, backend privacy policy.

## Insights & automation

### FEAT-31 — Usage Access insights
**P2 · L · Wellbeing**  
With optional Usage Access, show screen-time vs focus-time trends and suggest a focus window; all
analysis stays on-device.
**Accept:** permission is optional and revocable; no app-usage data leaves the device; data can be
deleted independently.  
**Scope:** Android UsageStats, `feature/progress`, privacy dashboard.

### FEAT-32 — App interruption experiment
**P3 · XL · Wellbeing**  
Prototype an opt-in interruption flow (pause before opening a chosen app) behind a flag, with a
breathing/focus prompt and a strict policy review.
**Accept:** only user-selected apps; emergency/allowlist bypass; measured outcomes; can be disabled
instantly via kill switch.  
**Scope:** Accessibility/Usage Access, flags, policy review.

### FEAT-33 — Smart notification timing
**P3 · L · Notifications**  
Learn each user’s active hours locally and schedule reminders inside them, with a transparent “why now”
explanation.
**Accept:** timing is on-device; quiet hours always win; users can pin preferred times.  
**Scope:** local scheduler, feature flag, notifications.

### FEAT-34 — Notification digest
**P1 · M · Notifications**  
Offer a daily or weekly digest that bundles missions, streak and announcements into one notification.
**Accept:** per-category controls; digest respects quiet hours; tapping opens the relevant destination.  
**Scope:** notification scheduler, backend announcement metadata.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — notification digest preferences (daily/weekly, reminders/updates/tips, fixed 22:00–07:00 quiet window) live in the Notifications dialog and are persisted. A WorkManager worker posts one digest of unread eligible history items with `nudgey://notifications` as the deep link, skips quiet hours and disabled notifications, and is re-armed on app start; the device confirmed `NotificationDigestWorker` enqueued. Server pushes carrying a category in their data payload are suppressed when that category is in the digest; payloads without category metadata are left alone rather than silently dropped.

### FEAT-35 — Per-category notification schedules
**P2 · M · Notifications**  
Let users set days/times per category (reminders, missions, announcements) instead of one global toggle.
**Accept:** schedules persist; server sends respect the metadata; UI shows the next scheduled send.  
**Scope:** settings, notification scheduler, backend payload.

### FEAT-36 — Help center and FAQ
**P1 · M · Support**  
Add an in-app help center with searchable articles (focus, sync, notifications, privacy, account) and a
contact path that attaches non-PII diagnostics.
**Accept:** articles are remote-updatable; search works offline; contact includes app version/device
model with consent.  
**Scope:** settings, content delivery, support mailbox.
**Status:** ✅ Verified on SM-X115 (21 Nov 2026) — added a Help center with six offline articles (focus, notifications, sync, privacy, data, account), search across title/body/keywords, category filters, article detail, empty state, and a contact action that asks for consent before opening email with app version/platform/device model/locale only. Reachable from Settings search, the About group and a dedicated route. The catalog is bundled so search works offline; a remote content overlay is not wired yet because the backend has no help-content kind, so “remote-updatable” remains the documented follow-up.

### FEAT-37 — NPS and feedback prompts
**P2 · S · Growth**  
Add consent-aware, frequency-capped micro-surveys after meaningful milestones, with a route to the
feedback form.
**Accept:** never shown during focus; capped per version; results stored without PII.  
**Scope:** feature flags, analytics, settings.

## Social & growth

### FEAT-38 — Referral programme
**P3 · L · Growth**  
Add invite links/codes that grant a cosmetic or premium trial to both sides, with abuse limits.
**Accept:** codes are single-use per account; attribution is auditable; no contact-list access.  
**Scope:** backend, deep links, premium entitlements.

### FEAT-39 — Friend accountability streaks
**P3 · XL · Social**  
Let two consenting users share a weekly focus goal and see each other’s completion status without
sharing session details.
**Accept:** mutual opt-in; revoke removes access immediately; no precise timestamps shared.  
**Scope:** backend social graph, notifications, privacy review.

### FEAT-40 — Community challenges
**P3 · XL · Social**  
Run time-boxed community challenges (e.g. “10 focus hours this week”) with progress, badges and an
opt-in leaderboard.
**Accept:** enrollment is explicit; progress is aggregated; moderation and reporting paths exist.  
**Scope:** backend, admin dashboard, `feature/missions`.

### FEAT-41 — Opt-in leaderboards
**P3 · L · Social**  
Provide friend or global leaderboards for focus minutes with pseudonymous names and an easy opt-out.
**Accept:** off by default; no PII shown; leaving removes the user from rankings.  
**Scope:** backend, `feature/progress`, privacy review.

### FEAT-42 — XP shop and rewards
**P2 · L · Progression**  
Spend XP on cosmetic themes, icon packs, sound packs and streak freezes, with a clear balance and
history.
**Accept:** purchases are atomic; refunds on failure; no pay-to-win on wellbeing features.  
**Scope:** backend rewards, `feature/missions`/Profile, inventory.

### FEAT-43 — Achievement collections
**P2 · M · Progression**  
Group existing achievements into collections with progress, rare badges and a shareable completion
card.
**Accept:** retroactive progress computed correctly; hidden achievements don’t leak; collection completion
is idempotent.  
**Scope:** achievements, Profile, progress sync.

### FEAT-44 — Custom missions and goals
**P1 · M · Progression**  
Let users create personal missions (e.g. “focus 20 minutes after lunch”) with schedules, reminders and
completion tracking.
**Accept:** custom missions respect quiet hours; can be edited/paused; reward rules are explicit.  
**Scope:** missions, notifications, local DB/sync.

## Monetization & content

### FEAT-45 — Premium subscription
**P2 · XL · Monetization**  
Introduce an optional subscription (advanced themes, sound mixer layers, cloud backup, reports) using
Play Billing, with entitlement checks and a restore flow.
**Accept:** purchase/restore works on a licensed test track; server verifies receipts; all core wellbeing
features stay free.  
**Scope:** Play Billing, backend entitlements, paywall UI, settings.

### FEAT-46 — Content marketplace
**P3 · XL · Content**  
Let creators publish guided audio, theme packs and mission sets through the admin dashboard, with
versioning, review and rollout controls.
**Accept:** content is signed/validated; takedown works; offline caches expire; no executable payloads.  
**Scope:** backend content service, admin dashboard, app downloader.

## Admin & backend

### FEAT-47 — Admin content editor
**P2 · L · Admin**  
Add CRUD editors for activities, missions, quotes and reminder templates in the dashboard, with
validation, preview and publish/rollback.
**Accept:** edits are versioned and audited; preview renders the app payload; invalid content cannot
publish.  
**Scope:** `backend/api/admin`, `website/src/components/admin`.

### FEAT-48 — Admin push composer
**P1 · L · Admin**  
Compose announcement pushes with audience filters (platform, app version, channel, tag), schedule,
preview and send, with delivery reporting.
**Accept:** test send to one device; quiet-hours metadata respected; send is audited and cancelable before
dispatch.  
**Scope:** backend push service, admin dashboard, FCM.

### FEAT-49 — Admin experiment and cohort analytics
**P2 · L · Admin**  
Show flag exposure, rollout cohorts and outcome metrics (retention, sessions) for config experiments,
with CSV export.
**Accept:** no PII; cohorts reproducible; metrics match the analytics source; data retention documented.  
**Scope:** backend analytics, admin dashboard, telemetry.

### FEAT-50 — Admin user/device lookup and audit export
**P1 · M · Admin**  
Search a user by Firebase UID or device by client id, view device/session status, and export audit
history for compliance.
**Accept:** access is admin-only and rate-limited; every lookup is audited; exports are redacted and
time-boxed.  
**Scope:** backend admin API, admin dashboard, audit log.

### FEAT-51 — Living Forest progress
**P1 · L · Forest / Progress · new in the Living Forest planning cycle**

Grow a permanent tree in the Forest theme from both completed focus sessions and focused time.
Each tree takes 20 eligible sessions and 500 focused minutes; finished trees join My Forest and a
new species starts. Add Home/Progress cards, a Growing Tree screen, a collection/My Forest, and a
quiet post-session celebration. Backfill existing completed focus history. Local-only in v1; no new
permissions.

**Accept:** dual gates at every stage; surplus carries over; completed trees are permanent and
idempotent; backfill does not double-credit; Forest-only UI leaves Ocean/Tide Garden untouched;
assets, 200% text, RTL, reduced motion and TalkBack pass on SM-X115/LM-F100.

**Scope:** `core/domain/forest`, `core/data/forest`, `core/database` migration 9, `feature/forest`,
`feature/home`, `feature/progress`, app routes/DI/assets, en/es/hi strings.

**Docs:** [feature set](features/living-forest-progress/README.md) ·
[implementation plan](tasks/FEAT-51_living_forest_progress_plan.md) ·
[reference kit](Nudgey_Forest_Kit/README.md)

---

## Task intake checklist

When picking up a task:

1. Confirm it is still new against `main` (no shipped equivalent).
2. Add the feature flag key (if user-visible default changes) to `Feature` and the registry.
3. Write the acceptance test first; add the unit/UI test in the same PR.
4. Capture phone + tablet screenshots in Forest and Ocean (plus Ocean Light/Plain Dark for contrast work).
5. Update `docs/STATUS.md`, `docs/FLAGS.md`, the runbook, and the changelog.
6. For backend/admin tasks: run `backend/./gradlew test` and the website lint/build; update
   `docs/api/CURRENT_API_STATUS.md` when routes change.
