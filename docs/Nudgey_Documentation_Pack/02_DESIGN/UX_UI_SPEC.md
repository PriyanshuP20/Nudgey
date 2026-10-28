# UX / UI Specification

Version 2.0 | Nudgey

## 1. Experience principles

1. Calm, not guilt-inducing.
2. One primary action per screen.
3. Explain permissions at the moment of need.
4. Celebrate attempts and progress, not perfection.
5. Avoid addictive mechanics: no public leaderboards, punitive streak loss, random rewards, or
   infinite content.
6. Respect Android navigation, font scaling, TalkBack, and reduced motion.

## 2. Design tokens

All visual tokens are defined in [BRAND_SYSTEM.md](BRAND_SYSTEM.md). The Compose theme in
`:core:designsystem` is the implementation source of truth.

## 3. Screen status

| Screen | Status | Notes |
|---|---|---|
| Splash | Implemented | Full-screen leaf background, centered Mindful Pause icon, “A little more you” |
| Value proposition carousel | Implemented | Three full-screen pages, swipe or side-tap navigation, hints, dots, CTA |
| Login | Implemented | Visible in `on_device` or `provider` auth modes |
| Home | Implemented | Nudgey home UI with live focus-time/streak stats; hero duration and activity CTAs remain placeholders |
| Today | Planned | Daily mission, quick actions, progress strip |
| Onboarding | Planned | Welcome, goal, routine |
| Focus session | Implemented | Persistent timer with configurable default duration, pause/resume, end confirmation, optional DND/reminder controls |
| Session complete | Implemented | Sapling completion state with real focus-time, sessions-today, and streak stats |
| Replacement picker | Planned | Move, Read, Reset, Connect, Create |
| Progress | Planned | Day/week/month summaries |
| Usage permission | Planned | Optional Usage Access explanation |
| Interruption experiment | On hold | Policy and reliability review required |
| Settings | Implemented | Dark forest hero, rich profile preview, journey shortcuts, grouped rows, branded sheets |
| Profile | Implemented | Live stats, Focus Tree, quote, achievements, statistics, history, goals |
| Focus Mode settings | Implemented | Duration pills, custom values, sounds, behavior toggles, schedule, About card |
| Missions | Implemented | Live Level/XP, Daily/Weekly/Special/Completed tabs, session-backed progress, rewards |
| Mission detail | Implemented | Hero, reward, progress, steps, why-it-matters, manual habit confirmation, Start Focus |
| Progress | Implemented | Shared date-range header; Overview, Focus Time, Streak, Goals; charts, calendar, milestones, goals |
| Export/delete | Planned | Explicit confirmation and local deletion |
| Empty/error states | Partial | Shared `EmptyState`, `ErrorState`, `LoadingState` exist |

## 4. Implemented screens

### Login

- Shown only when auth mode is `on_device` or `provider`.
- Email/password fields, sign-in and sign-up, error message, loading state.
- No account is required in `open` mode.

### Home

- Implemented to the Nudgey home design: brand header, date, headline, hero focus card, focus-time
  and streak stats, and four activity shortcuts.
- The hero card uses the supplied Nudgey landscape artwork with a forest gradient.
- Bottom navigation is a floating pill with Home, Missions, Progress, and Settings.
- Focus time and streak are backed by persisted completed focus sessions.
- The hero duration and activity shortcuts remain placeholders and show a “coming soon” message.
- Content scrolls beneath a fixed floating navigation bar; bottom scroll padding keeps final actions reachable.

### Settings

- Full-screen dark forest hero with back navigation and the Nudgey bell artwork.
- Grouped glass cards: Account (rich profile preview and premium), Focus Experience, Your Journey, Personalization, and Data & Privacy.
- Appearance and Language use branded choice sheets for System/Light/Dark and English/Hindi/Spanish.
- Notifications shows permission status, test notification, and a route to system notification settings.
- Do Not Disturb, Keep Me in Focus, premium, privacy, backup, and widgets open focused detail sheets.
- Your Journey links to Achievements, Statistics, Focus History, and Goals. The profile preview opens the full profile.
- About shows auth/telemetry/API details; debug builds add feature flags, telemetry diagnostics, deep-link demo, and sign-out.
- The Settings surface remains a dark, branded page even when the app-wide theme is light.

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

### Focus Mode settings

- Nature hero with back navigation and a glass settings canvas.
- Default session duration, short break duration, and long break interval use selectable pills with a lime glow. Custom values open a branded stepper sheet.
- Focus sound opens Forest/Rain/Ocean/None; Schedule opens Off/Every day/Weekdays.
- Auto start break, motivational quotes, ambient animation, screen stay awake, scheduled start, and end-on-exit are persisted toggles.
- Default duration is consumed by the next focus session; motivational quotes are honored on the focus screen.
- The About Focus Mode card closes the page.

### Profile

- Full-bleed forest hero with a large avatar, edit/details affordance, name, and “Stay consistent, keep growing.”
- Live stats card: total focus sessions, focus time, current day streak, and best streak.
- Growing Focus Tree card with stage, sessions completed in the current level, and a progress bar.
- Quote card and journey menu for Achievements, Statistics, Focus History, and Goals.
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

Notifications use dark forest-glass cards, translucent borders, lime accents, the Nudgey app icon,
custom typography, and full-width contextual art. They provide distinct collapsed and expanded
RemoteViews layouts. In-card actions are at least 48dp tall. Pause, resume, and end update the same
persisted session shown in the app. Completion schedules a mindful-break reminder after ten minutes.
Active and paused surfaces are tied to the optional ongoing reminder; completion and break reminders
are posted when notification permission is granted.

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
