# Product Requirements Document

Version 3.0 | Updated 17 November 2026 | Status: As-built Nudgey product baseline

## 1. Product summary

Nudgey helps users interrupt unwanted scrolling and replace it with a small intentional action. The
core loop is:

**daily mission -> focus session -> optional replacement activity -> progress review -> return to routine**

The loop is implemented on Android. The backend is live, themes and localization are shipped, and
optional account sync is available. Remaining product gaps are listed in the status column below and
in [`../../STATUS.md`](../../STATUS.md).

## 2. Goals and non-goals

Goals:

- Low-friction daily use with no account required.
- Reliable focus timer that survives backgrounding and process recreation.
- Practical replacement activities rather than only blocking.
- Trustworthy, local-first progress reporting.
- Accessible UI with scalable text and TalkBack-friendly semantics.
- A calm visual identity that can switch between System, Forest, Ocean, White, and Dark.
- Optional account sync and server-driven content without making the core loop network-dependent.

Non-goals:

- Treating or diagnosing addiction.
- Guaranteeing productivity or a specific amount of time saved.
- Policing user behavior or removing the ability to leave the app.
- Social feeds, public leaderboards, or employer monitoring.
- VPN-based blocking, root access, or device-admin enforcement.
- A premium entitlement system in this release.

## 3. Personas

### P1: Exam-focused student

Needs a 25–45 minute study block without opening short-form video during breaks. Success means
completed sessions and fewer unwanted app opens.

### P2: Early-career professional

Wants to stop losing evenings to scrolling. Success means an after-work routine and recovery after
missed days.

### P3: Privacy-conscious user

Wants basic focus help without an account or server-side usage history. Success means core features
work offline and local data can be exported or deleted.

## 4. Scope and implementation status

| Capability | Priority | Status | Current repository note |
|---|---|---|---|
| KMP Android/iOS foundation | P0 | Implemented | Shared modules, Compose UI, DI, navigation; iOS shell absent |
| App shell, themes, localization | P0 | Implemented | System/Forest/Ocean/Ocean Light/Simple Light/Charcoal/Plain Dark; English/Hindi/Spanish |
| Value proposition carousel | P0 | Implemented | Three pages, swipe/side-tap, dots, hints, CTA |
| Auth modes: open/on-device/provider | P0 | Implemented | Current build uses Firebase `provider`; guest mode available |
| Home | P0 | Implemented | Live focus/streak stats, Start Focus, activity discovery |
| Settings | P0 | Implemented | Appearance, language, notifications, Focus Mode, data controls |
| Feature flags and deep links | P0 | Implemented | Remote flags from `/v1/content/config`; limited deep-link allowlist |
| Focus timer and session lifecycle | P0 | Implemented | Persistent timer, pause/resume, breaks, completion, DND controls |
| Onboarding goal selection | P0 | Partial | Value carousel implemented; goal selection/Today not implemented |
| Daily mission / Today experience | P0 | Partial | Missions screen implemented; separate Today destination absent |
| Replacement activities | P0 | Implemented | Search, filters, favorites, details, timed sessions, completion |
| Progress summaries and history | P0 | Implemented | Overview, Focus Time, Streak, Goals, profile history |
| Export and delete local data | P0 | Implemented | Local JSON export and confirmed deletion |
| Local reminders | P1 | Partial | Android notifications and focus reminders exist; general scheduling deferred |
| Usage Access insights | P1 | Planned | Must remain optional and local |
| App interruption/blocking | P2 | On hold | Policy and reliability review required |
| Premium entitlements | P2 | Planned | Not implemented; surfaces hidden |
| Backend content/sync | P1 | Implemented | Activities, missions, quotes, reminders, config, optional account sync |
| Server-side push | P1 | Partial | Requires Firebase service account; test route dev-only |

## 5. User stories and acceptance criteria

### Foundation (implemented)

- As a user, I can switch between System, Forest, Ocean, White, and Dark appearance and the choice
  persists.
- As a user, I can switch the app language between English, Hindi, and Spanish without a nav reset.
- As a user, I can open Home and Settings and destinations respect feature flags.
- As a user, deep links only route to allow-listed destinations.

### Onboarding (partial)

- As a new user, I can understand Nudgey in three short screens. ✅ Implemented.
  - Acceptance: text scales; no account required; no permission prompt.
- As a new user, I can choose a goal: Study, Work, Sleep, Family/Presence, or General. ❌ Not implemented.
  - Acceptance: default General; goal editable in Settings.

### Daily loop (implemented)

- As a user, I see missions and can start one in ≤ 2 taps. ✅
- As a user, I can start, pause, resume, complete, or end a session early without shame. ✅
- As a user, I can choose a replacement activity from the curated library. ✅
- As a user, my session survives backgrounding and process recreation without duplicate completion. ✅

### Progress (implemented)

- As a user, I can review day/week/month sessions and completion rate. ✅
- As a user, I can see focus time; “time reclaimed” requires a documented baseline. ✅
- As a user, charts have textual equivalents for accessibility. Partial.

### Settings and privacy (implemented)

- As a user, I can configure appearance, language, notifications, focus behavior, and diagnostics. ✅
- As a user, I can export or delete my local data. ✅
- As a user, I can read privacy, permission, support, and version details. ✅

## 6. Functional requirements

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-01 | Onboarding completion persisted locally | P0 | Partial — carousel only |
| FR-02 | Goal and default duration editable | P0 | Partial — duration yes; goal no |
| FR-03 | Today shows mission, progress, quick actions | P0 | Partial — Home/Missions cover most, no Today route |
| FR-04 | Timer uses elapsed real time, not decrement-only | P0 | Implemented |
| FR-05 | Session lifecycle persisted and idempotent | P0 | Implemented |
| FR-06 | Session history stored locally | P0 | Implemented |
| FR-07 | Curated replacement activities bundled | P0 | Implemented (server-driven with bundled fallback) |
| FR-08 | Weekly summary and basic trends | P0 | Implemented |
| FR-09 | Reminder scheduling is opt-in | P1 | Partial — local focus reminders; general scheduler deferred |
| FR-10 | Usage Access with explanation and fallback | P1 | Planned |
| FR-11 | App interruption experiment | P2 | On hold |
| FR-12 | Premium entitlement abstraction | P2 | Planned |
| FR-13 | Optional account sync | P1 | Implemented for authenticated users |

## 7. Non-functional requirements

- Startup: measure cold start on a reference mid-range device; target under 2.5 s.
- Reliability: no duplicate session records across lifecycle changes.
- Accessibility: WCAG-inspired contrast, 48 dp targets, TalkBack semantics, font scaling,
  reduced-motion support.
- Privacy: local-first, data minimization, no sale of usage history.
- Offline: core flows work without network; server content has a cached/bundled fallback.
- Maintainability: domain logic independent of Android UI; repositories hide storage.
- Localization: all user-visible text in `:core:localization` resources.
- Compatibility: minSdk 29; target the current Play requirement at release.
- Performance: no battery-intensive polling; background work only for user-started sessions,
  sync, or reminders.

## 8. Business rules

- A session has a UUID; lifecycle updates are idempotent.
- “Completed” requires elapsed active duration >= 80% of planned duration.
- Early exit is a recorded attempt, not a failure.
- Streaks count local calendar days with at least one completed session.
- Catch-up after missed days must not punish the user.
- A timer uses monotonic elapsed time; changing wall-clock time must not create phantom duration.
- No baseline means no “time saved” claim.
- Analytics never include installed-app inventory, package names, raw usage timelines, or reflection
  text.
- Blocking is never P0; “open anyway” remains available if an interruption experiment ships.

## 9. Analytics taxonomy (optional, consent-based)

The current build uses Firebase Analytics with the `feature.telemetry` kill switch. The full event
taxonomy below is the target, not evidence that every event is emitted today.

Events:

`onboarding_started`, `onboarding_completed`, `mission_viewed`, `session_started`, `session_paused`,
`session_resumed`, `session_completed`, `session_ended_early`, `replacement_activity_selected`,
`reminder_enabled`, `usage_insights_opted_in`, `usage_permission_granted`,
`usage_permission_revoked`, `export_requested`, `data_deleted`.

Allowed properties: app version, OS major version, goal category, duration bucket, source screen.
Prohibited: app inventory, package names, reflection text, raw usage records, precise behavioral
timelines.

Remote analytics requires privacy disclosure, consent strategy, SDK review, and Play Data Safety
alignment.

## 10. Definition of done

A feature is complete when:

- Acceptance criteria pass.
- Loading, empty, and error states exist.
- Strings are localized and the localization parity check passes.
- Accessibility is reviewed.
- Domain logic has unit tests.
- UI tests cover the main path where practical.
- No secrets are committed.
- Privacy and analytics behavior are documented.
- Relevant docs are updated with the correct status.
