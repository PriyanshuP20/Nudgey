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
| Focus session | Implemented | Persistent 25-minute timer, pause/resume, end confirmation, optional DND/reminder controls |
| Session complete | Implemented | Sapling completion state with real focus-time, sessions-today, and streak stats |
| Replacement picker | Planned | Move, Read, Reset, Connect, Create |
| Progress | Planned | Day/week/month summaries |
| Usage permission | Planned | Optional Usage Access explanation |
| Interruption experiment | On hold | Policy and reliability review required |
| Settings | Implemented | Appearance, language, notifications, flags, diagnostics |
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

- Appearance: System, Light, Dark (light is the default).
- Language: English, Hindi, Spanish.
- Notifications: permission status and test notification.
- Deep links: simulate `nudgey://home` through the gated resolver.
- About: auth mode, telemetry mode, API base URL, version.
- Debug: feature-flag overrides and telemetry tests, only meaningful in debug builds.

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
