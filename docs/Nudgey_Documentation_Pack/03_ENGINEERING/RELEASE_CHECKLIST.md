# Release Checklist

Version 3.0 | Updated 17 November 2026

## 1. Build and tests

- [x] `./gradlew :app:assembleDebug` passes.
- [x] Android host tests pass (`./gradlew testAndroidHostTest --rerun-tasks` — 72/72).
- [x] Backend integration tests pass (`cd backend && ./gradlew test --rerun-tasks` — 5/5).
- [ ] Release build and R8 validation on physical devices.
- [ ] iOS app shell and framework build (requires Xcode).
- [ ] Reproducible version bump policy documented.
- [ ] CI restored as the release gate.

## 2. Signing and identity

- [ ] Release keystore created and stored outside the repository.
- [ ] Play App Signing enrolled.
- [x] `applicationId` is `com.littlebridge.nudgey`.
- [ ] `versionCode` and `versionName` strategy approved (currently `1` / `1.0`).
- [x] No secrets or `local.properties` committed.
- [ ] `app/google-services.json` remains local and is not committed.

## 3. Store listing

- [ ] App title: Nudgey.
- [ ] Short and full descriptions reviewed, with no medical or guaranteed-outcome claims.
- [ ] 512 x 512 Play Store icon prepared.
- [ ] Feature graphic prepared.
- [ ] At least four phone screenshots from the real build.
- [ ] Optional preview video.
- [ ] Privacy policy URL supplied.
- [ ] Support email and developer identity supplied.
- [ ] Content rating and Data Safety form completed.

## 4. Visual assets

- [x] Launcher PNGs for mdpi through xxxhdpi.
- [x] Round launcher PNGs.
- [x] Android 12+ splash background and icon configured.
- [x] Brand themes (System/Forest/Ocean/White/Dark) and bundled Manrope/Inter fonts.
- [ ] Adaptive icon foreground/background layers, if the exact-artwork constraint is revisited.
- [ ] Monochrome notification icon.
- [ ] Store icon copied out of `docs/Nudgey_Exact_Icon_Assets` before that folder is removed.
- [ ] Screenshot set regenerated from the current build and each theme.

Icon rule: the approved artwork is a complete rounded-square image. Android adaptive icons mask the
silhouette, which would change the approved visual. The current build uses exact PNG launcher
resources. Any adaptive variant requires a separately approved composition.

## 5. Privacy and data

- [x] Local JSON export and confirmed local deletion implemented.
- [x] Backend account export/delete routes implemented and integration-tested.
- [x] Auth/session preferences excluded from backup and device transfer.
- [x] OS backup disabled for the focus database.
- [ ] Privacy policy matches the current permissions and data flows.
- [ ] Delete-account E2E verified with a real Firebase user in production.
- [ ] Play Data Safety answers match the shipped binary.
- [ ] Analytics consent/opt-out policy approved for target regions.

## 6. Product readiness

- [x] Home, Focus, Activities, Missions, Progress, Profile, Notifications, Settings.
- [x] Themes and three languages.
- [x] Optional account sync and server-driven content.
- [ ] Onboarding goal selection / Today (not implemented).
- [ ] Usage Access / interruption (not implemented/on hold).
- [ ] Server-side FCM delivery (service account required) or local-only scope documented.
- [ ] P0 acceptance tests pass end-to-end.
- [ ] Accessibility review complete.
- [ ] No open critical or high defects.
- [ ] Beta feedback and retention review complete.

The current Android build is a feature-complete core app, but **not a signed store release**. Debug
builds are the current installable artifacts.

## 7. Rollout

- [ ] Internal testing track.
- [ ] Closed testing track.
- [ ] Staged production rollout.
- [ ] Crash-free and ANR monitoring reviewed.
- [ ] Rollback plan documented: halt rollout, ship forward fix, preserve local data.
