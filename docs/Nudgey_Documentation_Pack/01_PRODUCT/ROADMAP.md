# Roadmap

This roadmap separates the executable foundation that exists today from the Nudgey product loop that
is still planned.

## Current baseline

Implemented:

- Kotlin Multiplatform app foundation for Android and iOS shared code.
- Modular Clean Architecture with Compose Multiplatform.
- Koin dependency injection and platform service interfaces.
- Authentication modes: open, on-device, provider.
- Home/settings navigation with feature flags.
- Theme system with the Nudgey visual identity.
- Localization for English, Hindi, and Spanish.
- Local notifications, gated deep links, optional Firebase telemetry.
- SQLDelight and Ktor demo data flow.
- Android host tests and CI.

Not implemented:

- Onboarding and goal selection.
- Focus timer and session lifecycle.
- Daily mission and replacement activities.
- Progress, streaks, and session history.
- Export/delete of local product data.
- Usage Access and interruption experiments.

## Phase 0 — Brand and foundation

Status: Implemented.

Exit criteria:

- Nudgey package and app name everywhere.
- KMP build, CI, and host tests green.
- Brand theme, fonts, launcher icons, and splash configured.
- Documentation rewritten for Nudgey.

## Phase 1 — Domain, timer, and persistence

Status: Planned.

Deliverables:

- Domain models and repository contracts for sessions and preferences.
- Monotonic timer state machine with pause/resume and lifecycle reconciliation.
- SQLDelight schema, migrations, and DAO tests.
- Local preferences store for goal, duration, and reminders.
- Idempotent session completion.

Exit criteria:

- Timer/domain tests pass.
- No UI dependencies in domain.
- Duplicate completion and process death are covered by tests.

## Phase 2 — Core product loop

Status: Planned.

Deliverables:

- Onboarding and goal selection.
- Today screen with one mission and quick actions.
- Focus session screen with pause/resume/end and completion.
- Replacement activity picker with curated content.
- Session persistence and recovery.

Exit criteria:

- Main path works offline.
- No duplicate active sessions.
- Early exit is supportive and recorded separately.

## Phase 3 — Progress and privacy controls

Status: Planned.

Deliverables:

- Day/week/month summaries.
- Streak policy and accessible chart summaries.
- Settings for goal, duration, reminders, and appearance.
- Export and delete local data.
- Reminder opt-in and notification permission flow.

Exit criteria:

- Delete removes sessions, preferences, caches, and pending reminders.
- Empty states and error states work.
- Export format is documented and user-controlled.

## Phase 4 — Optional insights

Status: Planned.

Deliverables:

- Usage Access explainer before opening system settings.
- Local UsageStatsManager adapter behind a feature flag.
- Manual fallback when permission is denied or revoked.

Exit criteria:

- Permission denial never blocks core use.
- No raw usage data leaves the device.
- Policy and Play Data Safety review complete.

## Phase 5 — Quality and beta

Status: Planned.

Deliverables:

- Compose UI tests and migration tests.
- TalkBack, font scaling, contrast, rotation, and process-death checks.
- Device/OEM matrix including a low-memory device.
- Closed beta with 100–200 users.
- Crash-free and retention review.

Exit criteria:

- All P0 tests pass.
- No open critical or high defects.
- Privacy disclosures match the binary.

## Phase 6 — Launch

Status: Planned.

Deliverables:

- Signed app bundle and Play App Signing.
- Store listing, screenshots, feature graphic, and privacy policy.
- Data Safety form and content rating.
- Staged rollout and rollback plan.

Exit criteria:

- Release checklist signed off.
- Store assets generated from the real build.
- No blocking policy or legal issues.

## Next five engineering tickets

1. Add session domain models and timer tests.
2. Add SQLDelight session schema and migration.
3. Wire the timer state machine to a `SessionViewModel`.
4. Build the Today and Session screens against the new domain.
5. Add repository-level idempotency and process-recreation tests.
