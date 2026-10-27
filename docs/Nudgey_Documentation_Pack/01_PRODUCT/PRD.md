# Product Requirements Document

Version 2.0 | Status: Baseline for Nudgey MVP

## 1. Product summary

Nudgey helps users interrupt unwanted scrolling and replace it with a small intentional action. The
target loop is:

**daily mission -> focus session -> optional replacement activity -> progress review -> return to routine**

The current repository provides the app foundation but not the product loop. See section 4 for the
implementation status of every requirement.

## 2. Goals and non-goals

Goals:

- Low-friction daily use with no account required.
- Reliable focus timer that survives backgrounding and process recreation.
- Practical replacement activities rather than only blocking.
- Trustworthy, local-first progress reporting.
- Accessible UI with scalable text and talkback-friendly semantics.
- A premium, calm visual identity that is consistent across the app.

Non-goals:

- Treating or diagnosing addiction.
- Guaranteeing productivity or a specific amount of time saved.
- Policing user behavior or removing the ability to leave the app.
- Cloud sync, social feeds, public leaderboards, or employer monitoring.
- VPN-based blocking, root access, or device-admin enforcement.

## 3. Personas

### P1: Exam-focused student

Needs a 25–45 minute study block without opening short-form video during breaks. Success means
completed sessions and fewer unwanted app opens.

### P2: Early-career professional

Wants to stop losing evenings to scrolling. Success means an after-work routine and recovery after
missed days.

### P3: Privacy-conscious user

Wants basic focus help without an account or server-side usage history. Success means core features
work offline and local data can be deleted.

## 4. Scope and implementation status

| Capability | Priority | Status | Current repository note |
|---|---|---|---|
| KMP Android/iOS foundation | P0 | Implemented | Shared modules, Compose UI, DI, navigation |
| App shell, theme, localization | P0 | Implemented | Light/dark/system, English/Hindi/Spanish |
| Value proposition carousel | P0 | Implemented | Three pages, swipe/side-tap, dots, hints, CTA to Home |
| Auth modes: open/on-device/provider | P0 | Implemented | Configurable via `nudgey.authMode` |
| Home foundation | P0 | Partial | Nudgey home UI implemented; stats and CTAs are placeholders |
| Settings foundation | P0 | Partial | Appearance, language, notifications, flags, diagnostics |
| Feature flags and deep links | P0 | Implemented | Home/settings gated; `nudgey://home`, `nudgey://settings` |
| Focus timer and session lifecycle | P0 | Planned | Not implemented |
| Onboarding and goal selection | P0 | Planned | Not implemented |
| Daily mission / Today experience | P0 | Planned | Not implemented |
| Replacement activities | P0 | Planned | Not implemented |
| Progress summaries and history | P0 | Planned | Not implemented |
| Export and delete local data | P0 | Planned | Not implemented |
| Local reminders | P1 | Planned | Notification infrastructure exists |
| Usage Access insights | P1 | Planned | Must remain optional and local |
| App interruption/blocking | P2 | On hold | Policy and reliability review required |
| Premium entitlements | P2 | Planned | Data model must remain addable later |

## 5. User stories and acceptance criteria

### Foundation (implemented)

- As a user, I can switch between System, Light, and Dark appearance and the choice persists.
- As a user, I can switch the app language between English, Hindi, and Spanish without a nav reset.
- As a user, I can open Home and Settings and the destinations respect feature flags.
- As a user, deep links only route to allow-listed destinations.

### Onboarding (planned)

- As a new user, I can understand Nudgey in three short screens.
  - Acceptance: skip is available; no account required; text scales; no permission prompt.
- As a new user, I can choose a goal: Study, Work, Sleep, Family/Presence, or General.
  - Acceptance: default General; goal editable in Settings.

### Daily loop (planned)

- As a user, I see one recommended mission and can start it in <= 2 taps.
- As a user, I can start, pause, resume, complete, or end a session early without shame.
- As a user, I can choose a replacement activity from at least three curated options.
- As a user, my session survives backgrounding and process recreation without duplicate completion.

### Progress (planned)

- As a user, I can review day/week/month sessions and completion rate.
- As a user, I can see focus time; “time reclaimed” requires a documented baseline.
- As a user, charts have textual equivalents for accessibility.

### Settings and privacy (partially implemented)

- As a user, I can configure appearance, language, notifications, and diagnostics.
- As a user, I can export or delete my local data. (Planned.)
- As a user, I can read privacy, permission, support, and version details. (Partial.)

## 6. Functional requirements

| ID | Requirement | Priority | Status |
|---|---|---|---|
| FR-01 | Onboarding completion persisted locally | P0 | Planned |
| FR-02 | Goal and default duration editable | P0 | Planned |
| FR-03 | Today shows mission, progress, quick actions | P0 | Planned |
| FR-04 | Timer uses elapsed real time, not decrement-only | P0 | Planned |
| FR-05 | Session lifecycle persisted and idempotent | P0 | Planned |
| FR-06 | Session history stored locally | P0 | Planned |
| FR-07 | Curated replacement activities bundled | P0 | Planned |
| FR-08 | Weekly summary and basic trends | P0 | Planned |
| FR-09 | Reminder scheduling is opt-in | P1 | Planned |
| FR-10 | Usage Access with explanation and fallback | P1 | Planned |
| FR-11 | App interruption experiment | P2 | On hold |
| FR-12 | Premium entitlement abstraction | P2 | Planned |
| FR-13 | Cloud sync/account | Out of scope | Not planned |

## 7. Non-functional requirements

- Startup: measure cold start on a reference mid-range device; target under 2.5 s.
- Reliability: no duplicate session records across lifecycle changes.
- Accessibility: WCAG-inspired contrast, 48 dp targets, TalkBack semantics, font scaling,
  reduced-motion support.
- Privacy: local-first, data minimization, no sale of usage history.
- Offline: MVP core flows work without network.
- Maintainability: domain logic independent of Android UI; repositories hide storage.
- Localization: all user-visible text in `:core:localization` resources.
- Compatibility: minSdk 29; target the current Play requirement at release.
- Performance: no battery-intensive polling; background work only for user-started sessions or
  reminders.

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
- Strings are localized and the CI localization parity check passes.
- Accessibility is reviewed.
- Domain logic has unit tests.
- UI tests cover the main path.
- No secrets are committed.
- Privacy and analytics behavior are documented.
- Relevant docs are updated with the correct status.
