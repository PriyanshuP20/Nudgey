# Android Tag-Based Distribution — Design

**Date:** 2026-11-28
**Status:** Approved
**Branch:** `feature/android-distribution`

## Intent

Add an independent, tag-triggered Android distribution pipeline that builds, verifies, uploads and — only for the single eligible combination — publishes to Google Play Closed Testing. Existing CI, branch flow and local Android Studio workflows must keep working.

## Repository facts

- Single `:app` Android application module; no product flavours.
- Application ID: `com.littlebridge.nudgey`.
- Debug signing uses the committed `keystores/debug.keystore` (Firebase OAuth is bound to that certificate).
- Release signing reads `NUDGEY_RELEASE_STORE_FILE`, `NUDGEY_RELEASE_STORE_PASSWORD`, `NUDGEY_RELEASE_KEY_ALIAS`, `NUDGEY_RELEASE_KEY_PASSWORD`; absent credentials produce an unsigned release.
- Version name/code come from `nudgey.versionName` / `nudgey.versionCode` in `gradle.properties`; `:app` already reads both.
- Firebase config uses the existing `GOOGLE_SERVICES_JSON` secret in CI.
- Existing CI is `.github/workflows/ci.yml`; no Play publisher is configured.

## Decisions

### `prod` stays a distribution label

No Gradle flavour is added. The routing table maps `prod` to the existing `bundleRelease`, `assembleRelease` and `assembleDebug` tasks. This preserves all existing task names, test tasks, local variants and CI. The existing `ci.yml` gains a small, secretless job that runs the new script tests on pull requests; it is additive, not a replacement. Future `staging` is rejected until it has an explicit config entry and, if needed, a real Gradle flavour.

### Signing

- `prod-release-signed`: decode the production upload keystore from `NUDGEY_RELEASE_STORE_BASE64` into `$RUNNER_TEMP`, then set the existing `NUDGEY_RELEASE_*` env vars. Fail before Gradle if any signing secret is missing.
- `prod-debug-signed`: keep the committed, approved debug keystore. It is intentionally separate because the Firebase OAuth client is registered against its SHA-1.
- `prod-release-unsigned` / `prod-debug-unsigned`: set Gradle `-Pnudgey.ci.signing=unsigned`; the build types set `signingConfig = null`. No signing secrets are exposed or decoded.
- Local builds without CI properties retain today's behaviour: debug uses the debug keystore; release uses the env signing config when present, otherwise unsigned.

### Version code

`versionName` comes from the tag. `versionCode = major*1_000_000 + minor*1_000 + patch`; `minor` and `patch` are bounded to `0..999` so the mapping is injective, and the code must be positive and at most `2_100_000_000`. Malformed, leading-zero, out-of-range or oversized versions fail. The first tag-built upload jumps above the existing small Play codes; this transition and its effect on manual uploads/server version gates are documented in `docs/ANDROID_DISTRIBUTION.md`. Reruns of the same tag are idempotent; Google Play rejects a version code that is not greater than the published maximum. A Play API preflight checks the configured track and current maximum before upload.

### Publishing

Only `prod-release-signed` produces an AAB and is publish-eligible. The publish job uses a pinned `r0adkll/upload-google-play` action, the official Play API for a read-only preflight, and the `google-play-closed-testing` environment. The track comes from `GOOGLE_PLAY_CLOSED_TRACK`; `production`, `beta` (open testing), `internal` and `open` values are rejected. Publication never promotes to another track. Tester availability is not claimed; the summary reports “submitted” unless a later verification proves otherwise.

### Workflow shape

`.github/workflows/android-distribution.yml` triggers on `prod-*` tags only:

1. **validate** — run parser/verifier/preflight/wrapper tests, verify the tagged commit is on `main`, `development` or the matching `release/X.Y.Z` branch, parse the tag, emit job outputs.
2. **build** — prepare config/signing, run unit tests + lint, build the selected variant.
3. **verify** — download the temporary artifact, verify type/signature/package/version/debuggable/checksum, emit final artifact + metadata.
4. **upload** — final GitHub Actions artifact (implemented in verify after validation).
5. **publish** — only for eligible AAB; Play API preflight then upload to Closed Testing.
6. **summary** — always runs; reports every gate honestly.

### Artifact rules

- `prod-release-signed` → AAB only.
- All other combinations → APK only.
- No duplicate APK/AAB generation.
- No GitHub Releases.
- Artifacts: `nudgey-<flavour>-<buildType>-<signing>-v<version>.<ext>`, SHA-256, metadata JSON, mapping/native symbols/test/lint reports when present.

## Non-goals

- No staging flavour, no production/internal/open-track publishing, no Play promotion.
- No GitHub Releases.
- No changes to existing CI beyond keeping it independent.
- No real Play publication during implementation.

## Manual prerequisites

GitHub environments `android-signing` and `google-play-closed-testing`; signing secrets; `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON`; `GOOGLE_SERVICES_JSON`; variables `GOOGLE_PLAY_PACKAGE_NAME`, `GOOGLE_PLAY_CLOSED_TRACK`, `ANDROID_UPLOAD_CERT_SHA256`, `ANDROID_ARTIFACT_RETENTION_DAYS`. These are documented in `docs/ANDROID_DISTRIBUTION.md`.
