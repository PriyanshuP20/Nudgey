# Roadmap

Updated 17 November 2026. Current implementation and verification details live in
[`../../STATUS.md`](../../STATUS.md).

## Current baseline

Implemented on Android:

- Kotlin Multiplatform foundation, Compose UI, Koin DI, navigation, feature flags, localization
- System / Forest / Ocean / White / Dark themes with persisted selection
- Value-proposition carousel, Home, Focus (breaks, completion, DND), Activities, Missions, Progress,
  Profile, Notifications, Settings
- Local SQLDelight persistence, migrations, favorites, session history, goals, export/delete
- Firebase auth (email/password, Google), guest handling, session persistence, token refresh
- Optional account sync, local outbox, WorkManager periodic sync
- Live backend: content revisions, feature flags, update policy, account/sync/progress/export routes
- English, Hindi, Spanish
- 72 Android host tests and 5 backend integration tests passing

Not shipped:

- Runnable iOS app shell and iOS notification bridge
- Server-side FCM delivery without a Firebase service account
- Onboarding goal selection and a separate Today destination
- Usage Access insights and app interruption experiments
- Premium, backgrounds, widgets, cloud backup
- Play rollout beyond the uploaded `1.0.0` build

## Now — release hardening

1. Confirm Play App Signing and the registered upload certificate; promote the uploaded `1.0.0` build through the Play tracks.
2. Verify Firebase Auth providers in the console (Email/Password + Anonymous).
3. Restore CI as the release gate: Android build/tests, backend tests, lint, localization checks.
4. Create a staging backend/Firebase environment so debug builds stop pointing at production.
5. Decide on onboarding goal selection / Today, or remove those commitments from product docs.
6. Decide whether activity completions feed focus stats/missions/progress.
7. Verify production account flows (sign-in, sync, export, delete) with a real Firebase user.
8. Re-run the full instrumentation suite on an unlocked SM-X115 and record the result.

## Next — product completeness

- General reminder scheduling and Android 13 permission onboarding.
- Expand production notification events beyond focus/activity completion.
- iOS app shell + `UNUserNotificationCenter` bridge.
- Server-side push credentials or an explicit local-only notification scope.
- Accessibility and adaptive-layout pass for tablet/foldable and 320 dp.
- HTTPS App Links and share links.
- Content/admin tooling and localized server payloads.

## Later — optional expansion

- Usage Access insights (local-only, opt-in).
- Interruption/blocking experiment (policy and reliability review first).
- Premium entitlement abstraction.
- Widgets/quick actions, backgrounds, music, cloud backup/restore.
- Cross-device mission XP/history restore.

## Phase history (completed)

- **Phase 0 — Brand and foundation:** complete.
- **Phase 1 — Domain, timer, persistence:** complete.
- **Phase 2 — Core product loop:** complete on Android.
- **Phase 3 — Progress and privacy controls:** complete for local export/delete and progress.
- **Phase 4 — Optional insights:** not started.
- **Phase 5 — Quality and beta:** partially complete; device QA and UI/screenshot tests remain.
- **Phase 6 — Launch:** in progress. Release signing and version automation are done; `1.0.0` (`versionCode 3`) is signed and uploaded to Play Console. Play rollout, staging, backup/restore, monitoring, and CI gates remain.
