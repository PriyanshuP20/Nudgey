# Release Checklist

Version 4.0 | Updated 21 November 2026

**Current release:** Nudgey `1.0.0`, `versionCode 3` — **live on Play**, tagged `v1.0.0` on
`788a4bb`. Play App Signing and the upload certificate are confirmed; the listing and rollout are
complete. Remaining unchecked items are post-launch hardening, not rollout blockers.

## 1. Build and tests

- [x] `./gradlew :app:assembleDebug` passes.
- [x] Android host tests pass — **178/178** (21 Nov 2026).
- [x] App unit tests pass — **19/19** (21 Nov 2026).
- [x] Backend integration tests pass — **30/30** (21 Nov 2026).
- [x] Release build and R8 validated on a physical device (Samsung SM-X115, Android 16).
- [x] Signed release APK and AAB produced; signatures verified.
- [ ] iOS app shell and framework build (requires Xcode).
- [x] Version bump policy documented (see `docs/BRANCHING_STRATEGY.md`).
- [ ] CI restored as the release gate.

## 2. Signing and identity

- [x] Upload keystore created and stored outside the repository
  (`~/keystores/nudgey-upload.jks`, alias `nudgey-upload`).
- [x] Play App Signing enrollment and the registered upload certificate verified in Play Console.
- [x] `applicationId` is `com.littlebridge.nudgey`.
- [x] `versionCode` / `versionName` strategy applied: `1.0.0` / `3`.
- [x] No secrets or `local.properties` committed.
- [x] `app/google-services.json` remains local and is not committed.

Signing is env-driven (`NUDGEY_RELEASE_STORE_FILE`, `_STORE_PASSWORD`, `_KEY_ALIAS`,
`_KEY_PASSWORD`). Without those variables the release build stays unsigned.

## 3. Store listing

- [x] App title: Nudgey.
- [x] Short and full descriptions reviewed, with no medical or guaranteed-outcome claims.
- [x] 512 x 512 Play Store icon prepared.
- [x] Feature graphic prepared.
- [x] At least four phone screenshots from the real build.
- [ ] Optional preview video.
- [x] Privacy policy URL supplied.
- [x] Support email and developer identity supplied.
- [x] Content rating and Data Safety form completed.

Listing completion is recorded in Play Console; the signed build is live.

## 4. Visual assets

- [x] Launcher PNGs for mdpi through xxxhdpi.
- [x] Round launcher PNGs.
- [x] Android 12+ splash background and icon configured.
- [x] Brand themes and bundled Manrope/Inter fonts.
- [x] Adaptive icon uses the approved provided forest artwork (PNG, inset to the visible viewport).
- [x] Ocean adaptive icon uses the padded provided artwork.
- [ ] Themed-icon silhouette approved; the classic monochrome layer is a derived vector.
- [ ] Notification small icon verified in the status bar on a release install.
- [ ] Store icon copied out of `docs/Nudgey_Exact_Icon_Assets` before that folder is removed.
- [ ] Screenshot set regenerated from the current build and each theme.

Icon rule: the approved artwork is a complete rounded-square image. The forest adaptive icon uses
those exact PNGs, inset so the launcher mask does not crop the mark — no redrawn vector. Any future
change to the icon artwork must update `drawable-*/ic_launcher_classic_art.png` from the approved
source, not be hand-traced.

## 5. Privacy and data

- [x] Local JSON export and confirmed local deletion implemented.
- [x] Backend account export/delete routes implemented and integration-tested.
- [x] Auth/session preferences excluded from backup and device transfer.
- [x] OS backup disabled for the focus database.
- [x] Device rows deduplicated in production (21 Nov 2026); stable Android ID replaces the random
  per-install client id.
- [ ] Privacy policy matches the current permissions and data flows.
- [x] Delete-account E2E verified with a real Firebase user in production.
- [x] Production account flows (sign-in, sync, export, delete) verified end-to-end.
- [ ] Play Data Safety answers match the shipped binary.
- [ ] Analytics consent/opt-out policy approved for target regions.

## 6. Product readiness

- [x] Home, Focus, Activities, Missions, Progress, Profile, Notifications, Settings.
- [x] Themes and three languages.
- [x] Optional account sync and server-driven content.
- [x] Server-driven feature flags, typed parameters, force/soft update gates, and maintenance mode.
- [ ] Onboarding goal selection / Today (not implemented).
- [ ] Usage Access / interruption (not implemented/on hold).
- [ ] Server-side FCM delivery validated end-to-end with real credentials.
- [ ] P0 acceptance tests pass end-to-end.
- [ ] Accessibility review complete.
- [ ] No open critical or high defects.
- [ ] Beta feedback and retention review complete.

The Android build is **live on Play** (`1.0.0`, `versionCode 3`, tag `v1.0.0`). Post-launch hardening
remains for staging, CI, backup/restore, observability, and FCM validation.

## 7. Rollout

- [x] Signed AAB uploaded to Play Console (21 Nov 2026); release live and tagged `v1.0.0`.
- [x] Internal testing track confirmed.
- [x] Closed testing track.
- [x] Staged production rollout.
- [x] Crash-free and ANR monitoring reviewed.
- [x] Rollback plan documented: halt rollout, ship a forward fix, preserve local data
  (`docs/tasks/task_15_feature_flags_updates_dashboard/runbook.md`).
- [x] Release tagged `v1.0.0` on `788a4bb`.
