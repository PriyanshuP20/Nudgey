# UX / UI Specification

Version 3.1 | Updated 29 November 2026 | Nudgey

> **29 Nov 2026 audit:** see [`../../reviews/2026-11-29-product-ux-audit.md`](../../reviews/2026-11-29-product-ux-audit.md)
> for the current product/UX/QA/accessibility findings. This spec describes the intended experience;
> the live feature-flag state and known gaps are tracked in that report and in `docs/STATUS.md`.
>
> **2026-12-05 Home weekly success (branch `feature/home-weekly-success`):** Home hero minutes now
> follow the onboarding goal (10/15/15/25) and Start Focus starts those minutes. Home and Progress
> lead with a weekly 3-session frame; the daily target is optional and defaults to 1. The Today
> destination is retired. Missions keep a weekly target of 3 and manual self-check missions award
> 0 XP. See `docs/STATUS.md` for verification.

## 1. Experience principles

1. Calm, not guilt-inducing.
2. One primary action per screen.
3. Explain permissions at the moment of need.
4. Celebrate attempts and progress, not perfection.
5. Avoid addictive mechanics: no public leaderboards, punitive streak loss, random rewards, or
   infinite content.
6. Respect Android navigation, font scaling, TalkBack, and reduced motion.

> **Theme note:** screen descriptions below often use the Forest theme as the visual reference. The
> active theme (System, Forest, Ocean, Ocean Light, Simple Light, Charcoal, or Plain Dark) changes the
> backdrop, glass, text, accents, and app artwork across the whole app. Surface descriptions are not
> Forest-only claims.

## 2. Design tokens

All visual tokens are defined in [BRAND_SYSTEM.md](BRAND_SYSTEM.md). The Compose theme in
`:core:designsystem` is the implementation source of truth.

## 3. Screen status

| Screen | Status | Notes |
|---|---|---|
| Splash | Implemented | Full-screen leaf background, centered Mindful Pause icon, “A little more you” |
| Value proposition carousel | Implemented | Three full-screen pages, swipe or side-tap navigation, hints, dots, CTA |
| Login | Implemented | Visible in `on_device` or `provider` auth modes |
| Home | Implemented | Nudgey home UI with live focus-time/streak stats; activity shortcuts open discovery; hero minutes follow the onboarding goal and the weekly 3-session strip is the primary success frame |
| Today | Retired on `feature/home-weekly-success` | The goal plan is merged into Home; the old `Feature.TODAY` destination, tab and dismiss state are removed |
| Onboarding | Implemented | Three-page value-proposition carousel + goal step + first-session card; the goal is editable in Settings and Home uses the goal plan |
| App Limits | Implemented, beta | Feature-flagged and live; permission cards, rules, NUDGE/PREVENT/open-pause overlays, focus shield; lifecycle/accessibility hardening pending |
| Journal | Implemented | Searchable focus-reflection journal, reachable from Profile |
| Focus session | Implemented | Persistent timer with configurable default duration, pause/resume, end confirmation, optional DND/reminder controls |
| Session complete | Implemented | Sapling completion state with real focus-time, sessions-today, and streak stats |
| Usage permission | Implemented for App Limits | Optional Usage Access with an in-screen explanation; overlay permission is required for interventions; degraded mode and permission sequencing need work |
| Interruption experiment | On hold | Policy and reliability review required; the app-limits gate is the current implementation and is in beta |
| Settings | Implemented | Themed hero (Forest by default), rich profile preview, journey shortcuts, grouped rows, branded sheets |
| Profile | Implemented | Live stats, Focus Tree, quote, achievements, statistics, history, goals |
| Focus Mode settings | Implemented | Duration pills, break controls, quotes, ambient animation, screen-awake, and About card; unsupported sound/schedule rows hidden |
| Missions | Implemented | Live Level/XP, Daily/Weekly/Special/Completed tabs, session-backed progress; weekly target 3, manual self-check missions award 0 XP, daily focus mission uses the planned minutes |
| Mission detail | Implemented | Hero, reward, progress, steps, why-it-matters, manual habit confirmation, Start Focus |
| Progress | Implemented | Shared date-range header; Overview, Focus Time, Streak, Goals; charts, calendar, milestones; weekly 3-session strip first, daily goal in Goals |
| Activity landing | Implemented | Search, categories, featured activity, quick picks, favorites, See all |
| All activities | Implemented | Search, duration/category filters, sorting, result count, favorites, responsive grid |
| Activity details | Implemented | Hero, metrics, instructions, tips, favorite/share, pinned Start activity |
| Activity session | Implemented | Persistent timed session, pause/resume, guidance, cancellation, restore |
| Activity completion | Implemented | Success reveal, real duration, activity streak, Done / Find another |
| Notifications | Implemented | Four permission/feed states, persisted history, category filters, read/delete/clear actions, typed destinations, and empty states |
| Export/delete | Implemented | Local JSON export and confirmed local deletion |
| Empty/error states | Implemented | Shared `EmptyState`, `ErrorState`, `LoadingState` used across core flows |

## 4. Implemented screens

### Login

- Shown only when auth mode is `on_device` or `provider`.
- Email/password fields, sign-in and sign-up, error message, loading state.
- No account is required in `open` mode.

### Home

- Dark emerald forest Home with layered botanical artwork, atmospheric light, a subtle vignette, and
  a darkened lower surface for activity/nav legibility.
- Brand header, date, “Make room for life.” headline, and muted-sage tagline retain their hierarchy;
  notification/profile actions use backdrop-sampled glass circles with ambient rims and shadows.
- The Start Your Break card is the focal point with scenic artwork, emerald depth, a soft lime halo,
  a 4.2-second breathing glow, and a 10-second perimeter light that follows the rounded card.
- Focus-time and streak statistics use backdrop-sampled glass cards with emerald tint, pale rims,
  and green/warm-amber icon accents.
- Activity shortcuts are image-led glass cards with a reflective seam above the footer, duration
  labels, consistent icon containers, horizontal discovery, and existing landing/details behavior.
- Bottom navigation is a floating liquid-glass emerald pill with Home, Missions, Progress, and Settings. It samples the live screen backdrop through `KMPLiquidGlass` for blur, vibrancy, lens refraction, ambient highlights, and inner shadow. Its geometry, routes, equal slot widths, and selected-route source remain unchanged; the selected lime capsule wraps the icon and label with reflective glass edges and a restrained spring.
- Focus time and streak are backed by persisted completed focus sessions.
- Activity shortcuts and See all open the “Try something instead” discovery landing screen.
- The hero duration is loaded from the configured focus default and matches the session started by Start Focus.
- Content scrolls beneath a fixed floating navigation bar; bottom scroll padding keeps final actions reachable.

### Settings

- Full-screen themed hero with back navigation and the Nudgey bell artwork; Forest is the default reference.
- Grouped backdrop-sampled glass cards: Account (rich profile preview), Focus Experience, Your Journey, Personalization, and Data & Privacy. Icon tiles, selection pills, back controls, and dialogs use the same liquid-glass language.
- Appearance and Language use branded choice sheets for System/Forest/Ocean/Ocean Light/Simple Light/Charcoal/Plain Dark and English/Hindi/Spanish.
- Notifications shows permission status, test notification, and a route to system notification settings.
- Do Not Disturb and Keep Me in Focus open focused detail sheets. Data & Privacy provides local JSON export and confirmed deletion; unsupported premium, backgrounds, widgets, and cloud backup are hidden.
- Your Journey links to Achievements, Statistics, Focus History, and Goals. The profile preview opens the full profile.
- About shows auth/telemetry/API details; debug builds add feature flags, telemetry diagnostics, deep-link demo, and sign-out.
- The Settings surface follows the active app theme (Forest, Ocean, White, or Dark).

### Missions

- Full-screen forest header with back navigation, help sheet, and a live Level/XP card.
- Tabs: Daily, Weekly, Special, and Completed. Daily shows today's missions plus weekly and special
  previews; the other tabs focus on their category.
- Daily missions: complete a 25-minute focus session, take a short break, and stay off social apps.
  The two habit missions use a self-check after a completed focus session.
- Weekly missions: complete five focus sessions, hold a three-day streak, and reach 120 focus minutes.
- Special challenge: build a seven-day focus streak for bonus XP.
- Mission detail: reward, progress, step-by-step guidance, why-it-matters card, and Start Focus.
- XP is awarded once per mission cycle only when the criteria are met. Claims and manual habit
  confirmations persist between launches; completed and expired cycles are separated in Completed.
- The current floating nav is intentionally unchanged on the rest of the app; Missions is a full-screen
  experience with its own back navigation.

### Try something instead

- Home activity cards and See all open a full-screen forest activity landing screen.
- Search matches localized activity titles, descriptions, and categories as the query changes.
- Category chips (All, Move, Create, Unwind, Learn, Connect) filter the featured pick and quick picks.
- Featured and quick-pick cards are backed by the real activity catalog and open one shared details route.
- A filter sheet reuses the category control; favorites persist across all screens and launches.
- The landing screen restores its scroll and discovery state when returning from details.

### All activities

- Search reuses the landing field; duration (All, 5, 10, 15+, 30+) and category filters combine.
- Sorting supports Most popular, Shortest duration, Longest duration, Recently added, and Alphabetical.
- The result count, two-column grid, favorites, and empty states reflect the actual filtered catalog.
- Details return to the same search, filters, sort, and list scroll position.
- The filter icon opens a category/duration sheet using the shared controls.

### Activity details and session

- One vertically scrolling details screen covers both supplied scroll states; the top bar pins after scrolling.
- Hero, duration/category, title, description, duration/energy/best-time metrics, and Why it helps.
- Walk instructions use the supplied five steps; tips and category guidance are data-driven.
- Favorite and Android share actions are functional.
- Start activity creates one persisted timed session; repeated taps cannot create duplicates.
- The session screen shows remaining time, a progress ring, concise guidance, pause/resume, and End.
- Timing derives from persisted timestamps and a monotonic in-app anchor; backgrounding and process
  restoration resume the same session.
- Cancelling never records a completed activity. Only a session reaching its duration is completed.

### Activity completion

- Success ring/checkmark animates once per newly completed session.
- Copy matches the approved “Great job!” / “You took a mindful pause” hierarchy.
- Metrics show actual time, completion state, and the real consecutive-day activity streak.
- No mood improvement is claimed because there is no mood check-in.
- Done returns Home; Find another activity returns to the preserved discovery landing.

### Notifications

- Reached from the Home bell as a full-screen destination; the locked floating bottom navigation is
  intentionally unchanged (Home, Missions, Progress, Settings).
- Shared header with back, title, and overflow menu for mark-all-read and confirmed clear-all.
- Permission state comes from Android; no local boolean substitutes for system permission.
- Permission denied + history: animated “Turn on notifications” banner above the persisted feed.
- Permission denied + empty: “Stay in the loop” illustration, three benefits, Enable notifications,
  and Maybe later; permanently denied users get an Open settings path.
- Permission granted + history: All/Reminders/Updates/Tips filters and Today/Yesterday/Earlier groups.
- Permission granted + empty: “All caught up!” illustration and three activity recommendations.
- Notification cards support category icon/label, title, description, relative timestamp, unread
  state, typed action, and an overflow menu for read/unread/delete.
- Category-only empty results show a category-specific message and View all.
- Opening a card marks it read; action destinations are typed and validated before navigation.
- Focus and mindful-activity completions write real records to the in-app history; the history is
  independent of the Android notification tray.
- Permission is rechecked on resume so returning from Android Settings updates the screen.
- Loading, retryable error, empty, multi-state, and category-filtered states are handled without
  fabricated notification counts.

### Activity asset note

The original standalone lifestyle photographs were not included with the supplied composite references.
Activity cards therefore reuse approved Nudgey forest and botanical artwork while preserving the
reference layouts, hierarchy, and interaction model. Replace these images when original exports become
available.

### Focus Mode settings

- Nature hero with back navigation and a backdrop-sampled glass settings canvas.
- Default session duration, short break duration, and long break interval use glass selection pills with a lime glow. Custom values open a glass stepper dialog.
- Short/long break duration and cadence, auto-start break, motivational quotes, ambient animation, and screen stay awake are functional.
- Focus sound and scheduling/end-on-exit controls are hidden until approved audio and scheduler behavior are available.
- Default duration is consumed by the next focus session; motivational quotes are honored on the focus screen.
- The About Focus Mode card closes the page.

### Profile

- Full-bleed forest hero with a large avatar, edit/details affordance, name, and “Stay consistent, keep growing.”
- Live glass stats card: total focus sessions, focus time, current day streak, and best streak.
- Growing Focus Tree glass card with stage, sessions completed in the current level, and a progress bar.
- Glass quote card and journey menu for Achievements, Statistics, Focus History, and Goals.
- Achievements unlock from sessions, focus time, and streak milestones; Statistics includes the last seven days;
  Focus History lists recent sessions; Goals persists a daily session target.
- The profile is reachable from the Home avatar and the Settings profile preview.

### Progress

- Shared forest header, date-range picker (This Week, Last Week, This Month, Last Month), and four tabs.
- Overview: period metric cards, Focus Tree, time/session bar chart, key insights, and quote.
- Focus Time: total/average metrics, Daily/Weekly/Monthly chart, duration-band donut, best focus window,
  longest session, and quote.
- Streak: current/longest/consistency/total streak cards, navigable month calendar, 3/7/14/30/60-day
  milestones, best-day/most-common-time/active-day insights, and quote.
- Goals: daily/weekly/monthly summary cards, filtered goal list, goal categories, goal details, and
  persisted daily goal management. Weekly/monthly targets scale from the saved daily goal.
- All metrics derive from completed focus sessions; nothing is illustrative. Period comparisons use the
  matching previous range, and unavailable comparisons show “No prior data”.
- Charts and goals update from their own filters; tab/date/filter/loading/error state lives in the
  Progress ViewModel. Empty and zero states are rendered without invented values.

### Focus notifications

Four custom notification states extend the Nudgey focus experience:

| State | Content | Actions |
|---|---|---|
| Active | Remaining time, live progress, forest sapling art | Pause, End Session |
| Paused | Frozen time and progress, dimmed sapling | Resume, End Session |
| Completed | Real session summary and sessions-today count, bright sapling | View Progress, Start Another |
| Mindful break | Stacked-stone art and a gentle prompt | Start Focus, Dismiss |

Notifications use theme-aware glass cards, translucent borders, lime/teal accents, the Nudgey app icon,
custom typography, and full-width contextual art. They provide distinct collapsed and expanded
RemoteViews layouts. In-card actions are at least 48dp tall. Pause, resume, and end update the same
persisted session shown in the app. Completion starts the configured short/long break when auto-start
is enabled; otherwise it schedules a reminder using the configured break length. Active and paused
surfaces are tied to the optional ongoing reminder; completion and break reminders are posted when
notification permission is granted.

## 5. Target screens

### S01 Splash

Purpose: brand recognition and initialization.

Elements: full-screen forest leaf background, centered Mindful Pause icon, tagline “A little more
you”, gentle reveal animation.

Behavior: shown on cold start for approximately 1.4 seconds, then routes to onboarding or Today.
Notification permission is requested after the splash, never over it.

States: loading and initialization are covered by keeping the splash visible until the root screen is
ready.

### S01b Value proposition carousel

Status: Implemented, first run only.

Three full-screen illustrated pages. Swipe left/right or tap the left/right side of the screen to
navigate. Semi-transparent arrows hint at side-tap navigation and fade out after five seconds or on
the first interaction. Three dots show the current page. A full-width “Get started” CTA finishes
onboarding and opens Home. Completion is persisted locally; clearing app data replays the carousel.

### S02 Onboarding welcome

Headline: “Take back a little of your time.”

Body: “Small breaks from scrolling can make room for what matters to you.”

Primary CTA: Get started. Secondary: Skip setup. No permission prompt.

### S03 Choose goal

Options: Study, Work, Sleep, Family and friends, General.

Single-select; default General; Continue.

### S04 Set routine

Duration chips: 5, 10, 15, 25, 45 minutes. Default 10.

Optional reminder time; default off.

Primary CTA: Build my routine.

### S05 Today

Greeting, one daily mission, “Start a session”, quick action cards for focus, replacement activities,
progress, and goals.

Progress strip: sessions this week, active days, focus minutes.

First run: welcoming prompt, no fake statistics.

### S06 Focus session

Mission label, countdown, progress ring, pause/resume, end session.

Optional “I need a different activity” action.

Background behavior: timer persists; do not require the screen to stay awake by default.

### S07 Session complete

Headline: “You made space for something else.”

Show completed duration and selected activity. Optional one-tap reflection: calmer / same /
distracted / skip.

Primary CTA: Done. Secondary: choose next mission.

Never show a shame message on early exit.

### S08 Replacement activity picker

Categories: Move, Read, Reset, Connect, Create.

Examples: stretch for two minutes, read two pages, drink water away from the phone, tidy one surface,
message a friend intentionally.

No medical claims. Dismissible.

### S09 Progress

Tabs: Day, Week, Month. Show session count, completion rate, focus time, active days.

Usage-derived insights only when enabled; label the data window and limitations.

### S10 Usage permission explainer

Explain what Android Usage Access reads, why, where it is processed, and how to revoke it.

Actions: Continue to settings; Not now. Core app remains usable after denial.

### S11 Interruption experiment (on hold)

Only if a policy-approved implementation exists. Message: “You planned a pause. What would you like to
do?” Actions: start a short pause, continue to app, edit plan. “Continue to app” must always exist.

### S12 Settings

Goal, session duration, reminder, appearance, usage-insight status, privacy/export/delete, help, and
version.

### S13 Export/delete confirmation

Explain export contents and destination. Delete requires explicit confirmation and returns to the
empty state.

### S14 Empty and error states

- No sessions: “Your first session will show up here.”
- Permission denied: manual sessions still work.
- Reminder unavailable: explain OS restrictions; do not claim guaranteed delivery.
- Storage failure: preserve data where possible and offer retry.

## 6. Interaction rules

- Back from an active session asks whether to continue in the background or end it only if necessary.
- Repeated taps on Start cannot create duplicate sessions.
- Completion is recorded exactly once.
- “Open anyway” never triggers a negative score or punitive copy.
- Permission denial does not block core use.
- Do not prompt for notifications on first launch; ask after the user enables a reminder.
- Charts have textual summaries and are TalkBack accessible.
- Honor reduced-motion settings for progress and completion animations.

## 7. Navigation

Current routes:

- `home`
- `settings`

Deep links:

- `nudgey://home`
- `nudgey://settings`

Target navigation:

- Onboarding -> Today -> Focus session -> Completion -> Today
- Today -> Replacement picker -> Today
- Today -> Progress -> Session detail
- Today -> Settings -> Permission explainer -> system settings -> Settings
- Settings -> Export/delete confirmation

## 8. Copy and tone

- Supportive, concise, non-clinical.
- No “failure”, “cheating”, or “addiction” labels for ordinary behavior.
- Do not claim that Nudgey cures, treats, or guarantees outcomes.
- Use measured language: “focus time completed” unless a valid baseline exists.
- All strings live in `:core:localization`; hardcoded UI text fails CI.
