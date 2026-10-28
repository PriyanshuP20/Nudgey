<p align="center">
  <img src="docs/Nudgey_Exact_Icon_Assets/png/nudgey-mindful-pause-192.png" width="88" alt="Nudgey app icon" />
</p>

<h1 align="center">Nudgey</h1>

<p align="center">
  <strong>A little more you.</strong>
</p>

<p align="center">
  A calm focus and digital-wellbeing companion that turns autopilot scrolling into a small,
  intentional pause.
</p>

<p align="center">
  <a href="#what-nudgey-does">What it does</a> ·
  <a href="#features">Features</a> ·
  <a href="#screens">Screens</a> ·
  <a href="#privacy-and-accessibility">Privacy</a> ·
  <a href="#run-nudgey">Run Nudgey</a>
</p>

---

## What Nudgey does

Nudgey helps you step away from the feed and return to something that matters. Instead of blocking
you or shaming you for scrolling, it offers a small, positive next step: a focus session, a daily
mission, a moment outside, or a gentle reminder to begin again.

The experience is built around a simple loop:

1. **Pause.** Start a focus session and create a little space in your day.
2. **Act.** Complete a small mission or take a mindful break.
3. **Grow.** Earn XP, build a streak, and watch your Focus Tree develop.
4. **Reflect.** Review honest progress and set a goal you can return to tomorrow.

Nudgey is supportive, not restrictive. You can pause, finish early, or start again without judgment.

## Features

### Focus that follows you

- Start a focus session from Home, a mission, or the focus notification.
- Set your default session length, short-break length, and long-break interval.
- Pause, resume, or end a session at any time.
- The timer is persisted across backgrounding and recomposition, so the countdown does not drift.
- Choose whether breaks start automatically, motivational quotes appear, the screen stays awake,
  ambient animation plays, or a session ends with the app.
- Optionally enable **Do Not Disturb** and **Keep Me in Focus** while you work.
- Get a custom ongoing notification with **Pause** and **End Session** actions.
- Finish with a real session summary: focus time, sessions today, and current streak.

### Missions that reward small steps

- Progress through levels and earn XP for completed focus sessions and healthy habits.
- Explore **Daily**, **Weekly**, **Special**, and **Completed** missions.
- Complete missions such as focusing for 25 minutes, taking a short break, staying off social apps,
  building a weekly focus habit, or holding a multi-day streak.
- XP is awarded once per mission cycle; completed and expired missions remain separate.
- Open any mission for its reward, progress, step-by-step guidance, and a direct Start Focus action.

### Progress you can trust

- Review **Overview**, **Focus Time**, **Streak**, and **Goals** in one place.
- Switch between This Week, Last Week, This Month, and Last Month.
- See focus-time and session charts, your Focus Tree, streak calendar, milestones, and goal
  breakdowns.
- Every metric comes from completed focus sessions and your saved daily goal. No numbers are
  invented; when there is no prior data to compare against, Nudgey says so.
- Set a daily session goal and let weekly and monthly targets scale from it.
- Miss a day? Nudgey is built for returning, not for punishment.

### A tree that grows with you

Your profile turns consistency into something visible:

- Live total sessions, focus time, current streak, and best streak.
- A Focus Tree that grows through stages as you put in focused time.
- Achievements, statistics, recent focus history, and daily goals.
- Quick access from the Home avatar or the profile preview in Settings.

### Make Nudgey yours

- A focused, dark forest-inspired Settings space with account, Focus Mode, journey, personalization,
  and data sections.
- Light, dark, or system appearance.
- English, Hindi, and Spanish, switchable instantly without restarting the app.
- Control notification preferences, DND, session length, break behavior, sounds, schedule, and
  reminder options.
- View your profile, goals, focus history, and achievements without leaving the app.

### Mindful notifications

Nudgey's focus notifications are designed to feel like part of the app, not a generic system alert.

| State | What it shows | Actions |
|---|---|---|
| Active | Remaining time, progress, sapling artwork | Pause, End Session |
| Paused | Frozen time and progress, dimmed sapling | Resume, End Session |
| Completed | Real session summary and today's sessions | View Progress, Start Another |
| Mindful break | A gentle prompt and stacked-stone artwork | Start Focus, Dismiss |

Actions update the same session shown in the app. Completion can schedule a gentle break reminder,
and the active/paused surfaces are tied to the optional ongoing notification.

## Screens

| Home | Focus | Missions |
|:---:|:---:|:---:|
| <img src="docs/screenshots/home.png" width="240" alt="Nudgey Home screen with focus card, stats, and floating navigation" /> | <img src="docs/screenshots/focus_in_progress.png" width="240" alt="Nudgey focus timer in progress" /> | <img src="docs/screenshots/missions.png" width="240" alt="Nudgey Missions screen with level, XP, and daily missions" /> |

| Progress | Profile | Settings |
|:---:|:---:|:---:|
| <img src="docs/screenshots/progress_overview.png" width="240" alt="Nudgey Progress overview with charts and Focus Tree" /> | <img src="docs/screenshots/profile.png" width="240" alt="Nudgey Profile screen with Focus Tree and achievements" /> | <img src="docs/screenshots/settings.png" width="240" alt="Nudgey Settings screen with dark forest styling" /> |

<p align="center">
  <img src="docs/screenshots/notification_focus_active.png" width="300" alt="Nudgey active focus notification" />
  <img src="docs/screenshots/notification_mindful_break.png" width="300" alt="Nudgey mindful break notification" />
</p>

More screens and the screenshot registry live in [`docs/screenshots/`](docs/screenshots/).

## Privacy and accessibility

- **Local-first by default.** Core focus sessions and progress are stored on the device. An account is
  optional; the default app mode is open and does not require sign-in.
- **No social pressure.** There are no public leaderboards, social feeds, or shame-based streak
  penalties.
- **Measured, not exaggerated.** Focus time comes from completed sessions; Nudgey does not claim
  invented “time saved.”
- **Accessible interactions.** Large touch targets, readable contrast, scalable text, TalkBack labels,
  and reduced-motion support are part of the design.
- **Theme and language choices.** Light, dark, and system appearance; English, Hindi, and Spanish.
- **Your controls.** DND, ongoing focus reminders, and notification permissions stay opt-in.

## Current status

Nudgey is under active development. The Android app is the primary runnable target, with shared
Kotlin Multiplatform code that also targets iOS.

Implemented today:

- Home and the value-proposition carousel
- Focus timer, break flow, completion summary, DND, and custom focus notifications
- Missions, XP, levels, rewards, and mission details
- Progress, charts, streak calendar, goals, and Focus Tree
- Profile, achievements, statistics, and focus history
- Settings, Focus Mode preferences, themes, and three languages

Home's offline activity shortcuts are currently previews; the full guided activity experiences are
next. Some Settings surfaces, such as premium, backup, and widgets, open informational previews while
their underlying services are still being built.

## Run Nudgey

Open the project in Android Studio, or install the debug build on a connected device:

```bash
./gradlew :app:installDebug
```

Build the APK:

```bash
./gradlew :app:assembleDebug
```

## Documentation

- [Product requirements](docs/Nudgey_Documentation_Pack/01_PRODUCT/PRD.md)
- [Product brief](docs/Nudgey_Documentation_Pack/01_PRODUCT/PRODUCT_BRIEF.md)
- [UX/UI specification](docs/Nudgey_Documentation_Pack/02_DESIGN/UX_UI_SPEC.md)
- [Brand system](docs/Nudgey_Documentation_Pack/02_DESIGN/BRAND_SYSTEM.md)
- [Screenshot registry](docs/screenshots/README.md)
- [Documentation home](docs/README.md)

---

<p align="center"><strong>A little more you.</strong></p>
