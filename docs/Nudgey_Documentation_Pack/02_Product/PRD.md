# Product Requirements Document (PRD)
## Unscroll Android MVP
**Version:** 1.0 | **Date:** 27 October 2026

## 1. Product summary
Unscroll helps users interrupt unwanted scrolling and replace it with small intentional actions. The core loop is: choose a mission → start a short focus session → optionally complete a replacement activity → review progress → return to a routine.

## 2. Goals / non-goals
Goals: low-friction daily use; reliable focus timer; practical alternatives; trustworthy local-first insights; accessible UI; measurable beta.
Non-goals: treat addiction, guarantee productivity, police user behavior, block all phone use, replace therapy, or require cloud accounts.

## 3. Personas
### P1: Exam-focused student
Wants 25–45 minute study sessions; often opens Reels during a break. Success: completes planned sessions and sees fewer unwanted app opens.
### P2: Early-career professional
Wants to stop losing evenings to scrolling. Success: uses a routine after work and can recover after missed days.
### P3: Privacy-conscious user
Wants basic focus help without account creation or sending usage history to a server. Success: core features work offline and data can be deleted.

## 4. Jobs to be done
- When I notice I am scrolling automatically, help me pause and choose what to do instead.
- When I plan a focus block, help me stay with it without making my phone unusable.
- When I miss a day, help me restart without shame.
- When I review progress, show what is measured and what is estimated.

## 5. MVP user stories and acceptance criteria
### Onboarding
- US-01: As a new user, I can understand the product in three short screens.
  - AC: Skip is available; no account is required; text is scalable and screen-reader labeled.
- US-02: I can choose a goal: Study, Work, Sleep, Family/Presence, or General.
  - AC: Goal can be changed in Settings; default is General.
- US-03: I can choose a daily target and reminder, or skip.
  - AC: Reminder permission is not requested until user enables a reminder and OS permission is needed.
### Daily mission / home
- US-04: I see one recommended mission and can start it.
  - AC: Start action reachable in <= 2 taps; no network dependency.
- US-05: I can select a replacement activity.
  - AC: At least three curated options; optional and non-judgmental.
### Focus session
- US-06: I can start, pause, resume, complete, or end a session early.
  - AC: Remaining time survives process recreation using monotonic/elapsed realtime semantics; completed session recorded once.
- US-07: I can leave the app during a session.
  - AC: Session state remains accurate when returning; do not falsely claim the phone is blocked.
- US-08: I can cancel without shame.
  - AC: Confirm only if meaningful progress would be lost; early exit is recorded separately from completion.
### Progress
- US-09: I can review day/week/month progress.
  - AC: Display session count, completion rate, and duration; charts have text equivalents.
- US-10: I can see time reclaimed only if there is a valid baseline.
  - AC: Otherwise label as “focus time completed” or “estimated”; document calculation.
### Usage insights / blocking (optional)
- US-11: I can opt into usage insights.
  - AC: Explain Usage Access, purpose, data processed, and how to revoke it before opening system settings.
- US-12: I can select distracting apps for an interruption experiment.
  - AC: User explicitly selects apps; no app launch blocking until permission and policy review pass; “Open anyway” path always available.
### Settings/privacy
- US-13: I can configure duration, theme, reminders, and goal.
- US-14: I can export or delete my local data.
- US-15: I can read privacy, permissions, support, and version details.

## 6. Functional requirements
| ID | Requirement | Priority |
|---|---|---|
| FR-01 | Onboarding completion persisted locally | P0 |
| FR-02 | Goal, daily target, session duration editable | P0 |
| FR-03 | Home shows mission, progress, quick actions | P0 |
| FR-04 | Focus timer uses reliable elapsed time, not decrement-only counter | P0 |
| FR-05 | Session lifecycle persisted and idempotent | P0 |
| FR-06 | Session history stored locally | P0 |
| FR-07 | Curated replacement activity library included in app | P0 |
| FR-08 | Weekly summary and basic trends | P0 |
| FR-09 | Reminder scheduling is opt-in | P1 |
| FR-10 | Usage Access integration with explanation and fallback | P1 |
| FR-11 | App interruption/blocking | P2 / experiment only |
| FR-12 | Premium entitlements abstraction | P2 |
| FR-13 | Cloud sync/account | Out of scope |

## 7. Non-functional requirements
- Startup: cold start target <2.5s on reference mid-range device; measure, do not assume.
- Reliability: no duplicate session records on lifecycle changes.
- Accessibility: WCAG-inspired contrast, 48dp targets, TalkBack semantics, dynamic font scaling, reduced-motion support.
- Privacy: local-first, data minimization, no account requirement, no sale/sharing of app-usage history.
- Offline: all MVP core flows work offline.
- Maintainability: domain logic independent of Android UI; repositories abstract storage and usage stats.
- Localization: all user-visible text in resources; initial language English, Hindi-ready.
- Compatibility: proposed minSdk 26; choose targetSdk to meet current Play requirements at release. Validate exact policy at release time.
- Performance: avoid persistent background work unless user starts a session or reminder; no battery-intensive polling.

## 8. Information architecture
- Onboarding: Welcome → Goal → Routine/Duration → Home
- Main navigation: Today, Progress, Settings
- Today: daily mission, quick start, replacement activity, recent progress
- Session: countdown, selected mission, pause/resume/end
- Completion: summary, optional reflection, return home
- Progress: daily/weekly/monthly, session history, distracting-app insights if enabled
- Settings: goal, duration, reminder, usage permission, privacy/export/delete, about

## 9. Business rules
- One session has a UUID; lifecycle updates must be idempotent.
- “Completed” requires elapsed duration >= configured threshold (default 80%); threshold is configurable in domain policy and clearly documented.
- Early exit remains a valid recorded attempt, not a failure.
- Streak counts local calendar days with >=1 completed session; timezone changes recalculate day grouping but never duplicate sessions.
- No baseline means no “time saved” claim.
- Session timer uses elapsed realtime and recalculates remaining duration on resume.
- If user changes system time, session timing must use monotonic elapsed time where possible.
- User can opt out of analytics; analytics events must not include app names, package names, free-text reflection, or precise behavioral timelines by default.

## 10. Event taxonomy (analytics optional / consent-based)
Events: onboarding_started, onboarding_completed, mission_viewed, session_started, session_paused, session_resumed, session_completed, session_ended_early, replacement_activity_selected, reminder_enabled, usage_insights_opted_in, usage_permission_granted, usage_permission_revoked, export_requested, data_deleted.
Properties: app_version, OS major, goal category, duration bucket, source screen. Never send installed app inventory, package names, reflection text, or raw usage records.
Local-only analytics is acceptable during early prototype. Remote analytics requires privacy disclosure, consent strategy, SDK review, and Play Data Safety alignment.

## 11. Acceptance / Definition of Done
Feature is done when acceptance criteria pass, loading/empty/error states exist, strings are localized, accessibility is reviewed, unit tests cover domain logic, UI tests cover main path, no secrets are committed, privacy and analytics behavior is documented, and relevant docs are updated.
