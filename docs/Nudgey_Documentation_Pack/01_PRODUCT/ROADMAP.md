# Roadmap

Updated 29 November 2026. Current implementation and verification details live in
[`../../STATUS.md`](../../STATUS.md); the dated product/UX findings are in
[`../../reviews/2026-11-29-product-ux-audit.md`](../../reviews/2026-11-29-product-ux-audit.md).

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
- 1.1.0 development work: premium onboarding, goal-based Today code, Journal, focus sounds,
  streak milestones, Ocean/Ocean Light onboarding art, themed goal step, App Limits v1
- 72 Android host tests and 5 backend integration tests passing (21 Nov baseline; targeted suites
  re-run 29 Nov)

Not shipped / not live:

- Runnable iOS app shell and iOS notification bridge
- Server-side FCM delivery without a Firebase service account
- Today is built but `Feature.TODAY` is off in the live config (rev 9); the goal is not editable and
  Home does not use the goal plan
- App Limits is built and live (`feature.app_gate=true`) but is beta; hard-gate/overlay lifecycle and
  accessibility hardening are pending
- Usage Access insights outside App Limits and app interruption experiments
- Premium, backgrounds, cloud backup; the tide widget is shipped

## Now — product/UX (2026-11-29 audit)

The smallest coherent release is **“First Three”**; see the audit for evidence and trade-offs.

1. Make the goal promise real: goal editor, goal-aware first session (10/15/25), Home uses the
   goal-based plan; remove the Today tab (merge into Home) and the dismiss state.
2. Make the guest truly local; create an anonymous/cloud identity only on explicit opt-in; do not
   start sync before that.
3. Frame progress weekly (3 sessions/week), not a 4/day ring; keep a daily target optional (1–2).
4. Add one opt-in daily reminder after the first completed session, with permission at that moment.
5. Move App Limits to beta: default NUDGE, sequential permissions, global off, honest PREVENT,
   scrollable/modal overlay, reboot/DND/unknown-usage/permission-revocation fixes.
6. Fix accessibility blockers: goal-step scroll/modal, Forest Back/CTA contrast, onboarding baked
   English, overlay 200%/RTL/TalkBack.
7. Remove dead surfaces (`HomeCheckInCard`, `TideGardenScreen`), reduce dialogs, and add
   consent-gated activation/retention events.
8. Update docs and status pages; keep the dated audit as the product source of truth.

## Now — post-launch hardening

1. Create a staging backend/Firebase environment so debug builds stop pointing at production.
2. Restore CI as the release gate: Android build/tests, backend tests, lint, localization checks.
3. Rehearse backup/restore and rollback; add alert routing and trace export.
4. Validate server-side FCM delivery end-to-end.
5. Decide on onboarding goal selection / Today, or remove those commitments from product docs.
6. Decide whether activity completions feed focus stats/missions/progress.
7. Re-run the full instrumentation suite on an unlocked SM-X115 and record the result.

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
- **Phase 6 — Launch:** complete. `1.0.0` (`versionCode 3`) is live on Play, tagged `v1.0.0`. Post-launch hardening: staging, CI, backup/restore, observability, FCM validation.
