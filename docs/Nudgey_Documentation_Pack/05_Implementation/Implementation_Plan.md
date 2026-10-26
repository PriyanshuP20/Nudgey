# Implementation Plan and Work Breakdown
## Unscroll MVP | Solo-developer friendly

## Phase 0 — Project setup
- Create Android Studio project using Kotlin + Compose + Material 3.
- Configure applicationId, version catalog, minSdk 26, current target SDK at release, build types.
- Set up Git, formatting/lint, unit test and UI test source sets.
- Create theme tokens and navigation.
**Exit:** clean debug build and CI build succeed.

## Phase 1 — Domain and persistence
- Implement domain models, repository interfaces, use cases.
- Create Room entities, DAO, database and migration tests.
- Create DataStore preferences repository.
- Implement Clock abstraction and timer state machine.
**Exit:** timer/domain tests pass; no UI dependencies in domain.

## Phase 2 — Core UX
- Implement onboarding and goal selection.
- Implement Today screen and curated activity list.
- Implement session screen with pause/resume/early end/completion.
- Add session persistence and process-recreation reconciliation.
**Exit:** main user path works offline and duplicate completion is impossible.

## Phase 3 — Progress and settings
- Implement daily/weekly/monthly summaries.
- Implement streak policy and accessible textual chart summaries.
- Implement settings, reminder opt-in, export/delete.
**Exit:** deletion clears all local data and schedules; empty states work.

## Phase 4 — Optional usage insights
- Add pre-permission explainer and UsageStatsManager adapter.
- Show last-updated time and data limitations.
- Keep feature behind a feature flag until QA and policy review pass.
**Exit:** permission denied does not break app; no raw app usage leaves device.

## Phase 5 — Quality
- Unit, integration, Compose UI and migration tests.
- TalkBack, font scaling, contrast, dark mode, rotations, process death.
- Device/OEM test matrix; battery and performance checks.
**Exit:** P0 tests pass and no critical/high defects remain.

## Phase 6 — Beta and launch
- Recruit 100–200 beta testers.
- Instrument consent-based minimal events or use local cohort logs.
- Review D1/D7/D30 retention and interview churned users.
- Complete store listing and privacy/policy forms.
**Exit:** release gate approved; no misleading claims.

## Suggested tickets
| ID | Task | Estimate | Dependency |
|---|---|---:|---|
| U-001 | Project and theme setup | 0.5d | — |
| U-002 | Domain models/use cases | 1d | U-001 |
| U-003 | Room/DataStore | 1.5d | U-002 |
| U-004 | Timer state machine | 1.5d | U-002 |
| U-005 | Onboarding | 1d | U-001 |
| U-006 | Today screen | 1.5d | U-002 |
| U-007 | Session UI/lifecycle | 2d | U-003,U-004 |
| U-008 | Completion/replacement activity | 1d | U-007 |
| U-009 | Progress summaries | 1.5d | U-003 |
| U-010 | Settings/reminders | 1.5d | U-003 |
| U-011 | Export/delete | 1d | U-003 |
| U-012 | Usage insights (optional) | 2d | U-010 |
| U-013 | QA/accessibility/device matrix | 3d | U-005..U-012 |
| U-014 | Store assets/release | 2d | U-013 |
Estimates are engineering planning estimates, not a guarantee. Add buffer for device/OEM and policy review.
