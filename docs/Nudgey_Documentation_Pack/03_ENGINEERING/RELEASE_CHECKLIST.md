# Release Checklist

Version 2.0 | Nudgey

## 1. Build

- [x] `./gradlew :app:assembleDebug` passes.
- [x] Android host tests pass (`:core:*:testAndroidHostTest`).
- [x] CI builds and runs tests on push/PR.
- [ ] Release build and R8 validation on physical devices.
- [ ] iOS app shell and framework build (requires Xcode).
- [ ] Reproducible version bump policy documented.

## 2. Signing and identity

- [ ] Release keystore created and stored outside the repository.
- [ ] Play App Signing enrolled.
- [ ] `applicationId` confirmed as `com.littlebridge.nudgey`.
- [ ] `versionCode` and `versionName` strategy approved.
- [ ] No secrets, keys, or `local.properties` committed.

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

Current state:

- [x] Launcher PNGs for mdpi through xxxhdpi.
- [x] Round launcher PNGs.
- [x] Android 12+ splash background and icon configured.
- [x] Brand theme and bundled Manrope/Inter fonts.
- [ ] Adaptive icon foreground/background layers, if the exact-artwork constraint is revisited.
- [ ] Monochrome notification icon.
- [ ] Store icon copied out of `docs/Nudgey_Exact_Icon_Assets` before that folder is removed.
- [ ] Screenshot set generated from a real device.

Icon rule: the approved artwork is a complete rounded-square image. Android adaptive icons mask the
silhouette, which would change the approved visual. The current build therefore uses exact PNG
launcher resources. Any adaptive variant requires a separately approved composition.

## 5. Privacy and data

- [ ] Privacy policy matches actual permissions and data flows.
- [ ] Auth/session preferences remain excluded from backup and device transfer.
- [ ] Export format documented and user-controlled.
- [ ] Delete clears sessions, preferences, caches, and scheduled reminders.
- [ ] Firebase is disabled by default (`nudgey.telemetry=none`).
- [ ] If Firebase is enabled, `google-services.json` stays local and is never committed.
- [ ] No usage data or app inventory leaves the device without explicit opt-in.
- [ ] Play Data Safety answers match the shipped binary.

## 6. Product readiness

- [x] Foundation screens and settings exist.
- [ ] Onboarding, focus session, replacement activities, progress, and export/delete implemented.
- [ ] P0 acceptance tests pass.
- [ ] Accessibility review complete.
- [ ] No open critical or high defects.
- [ ] Beta feedback and retention review complete.

The current repository is a foundation release, not a feature-complete Nudgey product release.

## 7. Rollout

- [ ] Internal testing track.
- [ ] Closed testing track.
- [ ] Staged production rollout.
- [ ] Crash-free and ANR monitoring reviewed.
- [ ] Rollback plan documented: halt rollout, ship forward fix, preserve local data.
