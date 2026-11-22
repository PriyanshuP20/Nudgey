# 20 — Release Checklist

- [ ] Product sign-off on species thresholds, V1 completed-only credit, and forest-only UI.
- [ ] Merge feature branch into `development`, then `main`; bump versionCode/versionName.
- [ ] Signed AAB/APK with only runtime forest assets; verify asset inventory.
- [ ] Migration 9 on a real pre-feature backup; backfill and rollback tested.
- [ ] Projector integration/idempotency/duplicate/process-death tests.
- [ ] Species selection/celebration scope decided (ship or explicitly defer).
- [ ] Backend/admin scope decided (local-only vs server-authoritative).
- [ ] TalkBack, 200%, RTL, reduced motion, contrast and 1/10/100/1k tree performance pass.
- [ ] Release screenshots and docs updated.
- [ ] Feature flags default off; staged rollout and kill switch verified.
- [ ] Run `./gradlew forestAssetAudit` for the structural report.
- [ ] Art/licence/provenance approval; `./gradlew forestAssetReleaseGate` returns success.
      `:app:bundleRelease` / `:app:assembleRelease` are wired to this gate and must stay blocked until
      production art is approved.
- [ ] 52 runtime prototype assets replaced/approved where released; 447 contracted assets authored
      and classified `APPROVED_PRODUCTION` (see `ART_ASSET_INVENTORY.md`).
- [ ] Store Data Safety/privacy review; no new permissions.
- [ ] Final implementation report updated with actual measurements.

Current state: **not release-ready**; the local feature is functional but the unchecked items above
remain.
