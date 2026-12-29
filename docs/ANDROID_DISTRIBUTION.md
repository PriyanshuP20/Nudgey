# Android Tag-Based Distribution

**Status:** Implemented and locally verified for build/sign/verify; Google Play publication remains unverified until the credentials, app and Internal Testing track exist.

## Architecture

`.github/workflows/android-distribution.yml` is an independent workflow. It does not replace `.github/workflows/ci.yml`; that workflow gains a small, secretless `ci-scripts` job so the distribution routing, verification and preflight tests run on every pull request instead of only at tag time.

```text
prod-* tag
   │
   ▼
validate ──► build ──► verify ──► upload final artifact
   │                     │
   │                     └──► publish (only prod-release-signed)
   │                                └──► Google Play Internal Testing
   └──► summary (always)
```

Jobs:

1. **validate** — runs routing/verification/preflight tests and the shell wrapper test, checks artifact retention, parses the tag, verifies the tagged commit is on an approved branch, and emits job outputs. Malformed tags fail before any build starts.
2. **build** — validates Firebase/signing inputs, runs unit tests + lint, builds one variant, collects exactly one artifact, uploads a short-lived temporary artifact.
3. **verify** — downloads the temporary artifact, verifies type, package, version, debuggable state, signature and certificate; generates checksums/metadata; uploads the final artifact.
4. **publish** — environment-gated; runs only for `prod-release-signed`; performs a read-only Play preflight and uploads the AAB to Google Play's Internal Testing track (`internal`).
5. **summary** — always runs and distinguishes build, upload, skipped, failed and submitted states.

`prod` is a distribution label over the existing Gradle variants. No Gradle product flavour is created.

## Tag format

```text
<flavour>-<build-type>-<signing>-v<major>.<minor>.<patch>
```

Strict semver, no leading zeros, lowercase components, no extra segments.

Supported matrix:

| Flavour | Build type | Signing | Artifact | Gradle task | GitHub artifact | Play Internal Testing |
|---|---|---|---|---|---|---|
| `prod` | `release` | `signed` | AAB | `:app:bundleRelease` | Yes | **Yes** |
| `prod` | `release` | `unsigned` | APK | `:app:assembleRelease` | Yes | No |
| `prod` | `debug` | `signed` | APK | `:app:assembleDebug` | Yes | No |
| `prod` | `debug` | `unsigned` | APK | `:app:assembleDebug` | Yes | No |

`staging` tags are rejected until a staging configuration and, if required, a real Gradle variant are added.

## Version management

- `versionName` comes from the tag: `prod-release-signed-v1.4.2` → `1.4.2`.
- `versionCode` comes from `nudgey.versionCode` in the **tagged commit's** `gradle.properties`.
  It is a **strictly incremental counter**, not derived from the version name:
  - `1.2.0` → `1002000`
  - the next upload, whatever its version name (`1.3.0`) → `1002001`
  - the upload after that → `1002002`
- Bump the counter by **exactly 1** on the release branch before tagging a new release. The
  distribution workflow reads `origin/main:gradle.properties` and fails a new publish-eligible tag
  unless `nudgey.versionCode` is exactly that previous code + 1.
- Never reuse, lower or skip a code for a new upload: Google Play rejects any upload at or below
  the highest code it has already accepted. Play preflight enforces that independently of the tag
  gate, so a mistaken duplicate cannot be uploaded.
- Once the release is merged into `main`, rerunning or rebuilding the same tag reuses its committed
  code. The workflow detects that the tag commit is already an ancestor of `main` and skips the
  `+1` gate; the deterministic committed file is the source of truth.
- The tag version name must equal `nudgey.versionName` in the same file. The workflow fails before
  building when they disagree.
- Rerunning the same tag produces the same code because the committed file is deterministic. This
  guarantee applies only to tags cut after the counter scheme; do not rebuild pre-1.2.0 tags.
- `minor` and `patch` must stay between `0` and `999`; the counter must be
  `1..2_100_000_000`. Malformed, zero, out-of-range and overflowing values fail closed.
- Do not use the GitHub run number as the version code.

### How we got to 1002000

The listing switched from manual small codes to the counter at 1.2.0:

| Release | Code | Source |
|---|---|---|
| 1.0.0 | 1, 2, 3 | manual uploads (historical) |
| 1.0.1 | 4 | manual upload |
| 1.1.0 | 5 | manual upload |
| 1.2.0 | 1,002,000 | first counter tag build |
| 1.3.0 (next) | 1,002,001 | release-branch **+1** bump |

The highest code committed for release is `1,002,000` (1.2.0). Play rejects any upload at or below
the highest code it has already accepted, so confirm the actual Play maximum in the Console before
the next upload; do not assume the repository value is the accepted floor. The next upload is
therefore `1,002,001`, then `1,002,002`, and so on. The version name and the counter are
independent: a `1.3.0` release still takes the next counter value, not a name-derived encoding. A
literal `1,2,3...` sequence is only possible with a new Play listing (new `applicationId`), which
loses the existing install base.

Server-driven update gates and feature-flag version bounds are numeric. When the counter changes,
publish the matching `minSupportedVersionCode` / `latestVersionCode` in the update policy.

## Required GitHub secrets

Store credentials as environment secrets on the environments named below. Repository-level secrets also work, but separate environments give a clearer permission boundary.

| Secret | Used by | Purpose |
|---|---|---|
| `NUDGEY_RELEASE_STORE_BASE64` | `android-signing` / build | Base64-encoded upload keystore (JKS or PKCS12) |
| `NUDGEY_RELEASE_STORE_PASSWORD` | `android-signing` / build | Keystore password |
| `NUDGEY_RELEASE_KEY_ALIAS` | `android-signing` / build | Upload key alias |
| `NUDGEY_RELEASE_KEY_PASSWORD` | `android-signing` / build | Upload key password |
| `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON` | `google-play-internal-testing` / publish | Play Developer API service-account JSON |
| `GOOGLE_SERVICES_JSON` | `android-signing` and `artifact-builds` (or repository-level) / build | Real Firebase Android config for distribution artifacts |

The existing Gradle release-signing env names are reused:

```text
NUDGEY_RELEASE_STORE_FILE
NUDGEY_RELEASE_STORE_PASSWORD
NUDGEY_RELEASE_KEY_ALIAS
NUDGEY_RELEASE_KEY_PASSWORD
```

The workflow decodes `NUDGEY_RELEASE_STORE_BASE64` into `$RUNNER_TEMP` and sets `NUDGEY_RELEASE_STORE_FILE` for Gradle. The temporary keystore is removed even when the build fails.

**Debug-signed exception:** `prod-debug-signed` uses the committed `keystores/debug.keystore`, because the Firebase OAuth client is registered against that certificate. It does not consume the upload keystore. `prod-debug-unsigned` overrides debug signing and contains no certificate.

The debug keystore is public. A `prod-debug-signed` APK is debuggable and anyone can produce a same-package APK with the same signature, so treat these artifacts as internal test builds only. Do not install them on devices that also receive production uploads, and do not describe them as release-signed.

## Required GitHub variables

| Variable | Example | Notes |
|---|---|---|
| `GOOGLE_PLAY_PACKAGE_NAME` | `com.littlebridge.nudgey` | Must match the artifact and Play app |
| `GOOGLE_PLAY_TRACK` | `internal` | Must be `internal` (Play Internal testing). Any other track — `production`, `beta`/`open`, or a closed-testing track such as `alpha` — is rejected |
| `ANDROID_UPLOAD_CERT_SHA256` | uppercase SHA-256 of the upload certificate | Required for `prod-release-signed` |
| `ANDROID_ARTIFACT_RETENTION_DAYS` | `30` | Defaults to 30 if unset |

The upload certificate fingerprint is public, not a secret.

## GitHub environments and plan limitations

If your plan supports protected environments, create:

- `android-signing` — required reviewers / tag restrictions; holds the `NUDGEY_RELEASE_*` secrets. Only signed release builds use it.
- `google-play-internal-testing` — required reviewers; holds `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON`. Only the publish job uses it.
- `artifact-builds` — used by unsigned and debug-signed builds. No signing or Play secrets.

Restrict deployments in each environment to tags matching `prod-*` and the appropriate maintainers.

**Private repository on GitHub Free:** required reviewers and environment protection rules are not available. The workflow may still run with repository-level secrets, but there is no approval gate. In that case:

- Restrict repository write/admin access to trusted release maintainers. Repository write access is the release authority.
- Keep `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON` out of repository secrets if you want a human gate; use Play Console manual upload or managed publishing instead.
- Alternatively, use Play Console **managed publishing** or upload with `status: draft` and promote manually.
- Do not describe the run as reviewer-approved; the summary only reports build/verification/publication state.

The repository's current private Free configuration has all secrets at repository level and no protected environments.

## Keystore preparation

Encode the existing upload keystore (never commit it):

```bash
# macOS
base64 -i "$HOME/keystores/nudgey-upload.jks" | pbcopy

# Linux
base64 -w 0 "$HOME/keystores/nudgey-upload.jks"
```

Paste the result into `NUDGEY_RELEASE_STORE_BASE64`. JKS and PKCS12 are supported by the Gradle signing config. Verify the alias and password locally:

```bash
keytool -list -keystore "$HOME/keystores/nudgey-upload.jks" \
  -storepass "$NUDGEY_RELEASE_STORE_PASSWORD" \
  -alias "$NUDGEY_RELEASE_KEY_ALIAS"
```

## Google Play service account

1. Enable **Google Play Android Developer API** in Google Cloud.
2. Create a service account and JSON key. Do not grant broad project roles.
3. In Play Console → **Users and permissions**, invite the service account.
4. Grant only the app-level permission **Release to testing tracks** for `com.littlebridge.nudgey`. Do not grant production release permissions.
5. Store the raw JSON in `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON` on the `google-play-internal-testing` environment.
6. Confirm the app already exists in Play Console and the Internal testing track (`internal`) is active. The workflow never creates or promotes a production track.

The publish job obtains a short-lived OAuth token from the service-account JSON for the read-only preflight, then hands the temporary credentials file created by the official auth action to the pinned Play upload action. It also checks that `GOOGLE_PLAY_PACKAGE_NAME` exactly matches the verified artifact package. The preflight creates a temporary Play edit, reads tracks/releases, verifies the track and current maximum version code, and deletes the edit. It never commits an edit.

## Internal testing track

The workflow publishes only to Google Play's built-in **Internal testing** track (`internal`). Set the repository variable `GOOGLE_PLAY_TRACK` to `internal`; it is not inferred and there is no fallback. The preflight rejects any other value before calling the Play API:

- `production`
- `beta` (Open Testing)
- `open` / `open-testing`
- closed-testing tracks such as `alpha` or a custom track ID

If the `internal` track is missing from the Play response, the preflight fails before upload. The release uses `status: completed`; the workflow reports **submitted**, not tester-available. Confirm tester availability in Play Console.

## Local build commands

Signed release AAB (with a throwaway or real keystore):

```bash
export NUDGEY_RELEASE_STORE_FILE="$PWD/build/ci-verification/ci-test.jks"
export NUDGEY_RELEASE_STORE_PASSWORD=testpass
export NUDGEY_RELEASE_KEY_ALIAS=nudgey-test
export NUDGEY_RELEASE_KEY_PASSWORD=testpass
./gradlew :app:bundleRelease \
  -Pnudgey.ci.signing=signed -Pnudgey.ci.buildType=release \
  -Pnudgey.versionName=1.2.1 -Pnudgey.versionCode=1002001
```

Unsigned release APK:

```bash
./gradlew :app:assembleRelease \
  -Pnudgey.ci.signing=unsigned -Pnudgey.ci.buildType=release \
  -Pnudgey.versionName=1.2.1 -Pnudgey.versionCode=1002001
```

Signed debug APK (uses the repository debug keystore):

```bash
./gradlew :app:assembleDebug \
  -Pnudgey.ci.signing=signed -Pnudgey.ci.buildType=debug \
  -Pnudgey.versionName=1.2.1 -Pnudgey.versionCode=1002001
```

Unsigned debug APK:

```bash
./gradlew :app:assembleDebug \
  -Pnudgey.ci.signing=unsigned -Pnudgey.ci.buildType=debug \
  -Pnudgey.versionName=1.2.1 -Pnudgey.versionCode=1002001
```

Without the CI properties and without `NUDGEY_RELEASE_*` in the environment, local Android Studio and Gradle behaviour is unchanged. If those four environment variables are exported, a plain `assembleRelease` still signs with that keystore, as it did before this workflow existed; unset them for an unsigned local release.

Unsigned APKs are structural verification artifacts, not installable builds: Android rejects them at install time. Signed debug APKs use the same application ID as a Play installation, so installing one over a Play build fails with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`; uninstall the Play build first or use a separate test device.

## Artifact naming

```text
nudgey-<flavour>-<build-type>-<signing>-v<version>.<aab|apk>
```

Examples:

```text
nudgey-prod-release-signed-v1.1.0.aab
nudgey-prod-release-unsigned-v1.1.0.apk
nudgey-prod-debug-signed-v1.1.0.apk
nudgey-prod-debug-unsigned-v1.1.0.apk
```

The workflow rejects zero or multiple matching artifacts. The app has no APK splits; the language bundle split is disabled and does not produce multiple APKs.

Each final artifact bundle contains (when available):

- the APK/AAB;
- `SHA256SUMS`;
- `metadata.json`;
- `verification.json`;
- `build-info.json`;
- `mapping.txt`;
- `native-debug-symbols.zip`;
- lint reports.

The temporary unverified artifact has one-day retention; the final artifact defaults to 30 days.

`mapping.txt` can be large for a minified release (over 100 MB in this project). It is kept in the GitHub artifact and passed to Play for deobfuscation when present. Confirm the Play deobfuscation-file limit before the first publication; if it is too large, adjust the Play upload inputs rather than dropping the mapping from the GitHub artifact.

## Artifact verification

APK:

```bash
apksigner verify --print-certs path/to/app.apk
aapt2 dump badging path/to/app.apk
```

Unsigned APK expected:

```text
DOES NOT VERIFY
ERROR: Missing META-INF/MANIFEST.MF
```

Release APKs must not contain `application-debuggable`; debug APKs must. Signed APKs must match the expected upload certificate (release) or the committed debug certificate (debug). Unsigned APKs must have no signature certificate.

AAB:

```bash
bundletool validate --bundle=path/to/app.aab
bundletool dump manifest --bundle=path/to/app.aab
jarsigner -verify path/to/app.aab
keytool -printcert -jarfile path/to/app.aab
```

Do not use `apksigner` on an AAB. The verifier compares the AAB certificate fingerprint with `ANDROID_UPLOAD_CERT_SHA256`.

## Release commands

Use only after the commit is reviewed, the version is not already published, and the release branch/version policy is satisfied.

```bash
# Signed release AAB + Internal Testing publication
git tag prod-release-signed-v1.1.0
git push origin prod-release-signed-v1.1.0

# Unsigned release APK only
git tag prod-release-unsigned-v1.1.0
git push origin prod-release-unsigned-v1.1.0

# Signed debug APK only
git tag prod-debug-signed-v1.1.0
git push origin prod-debug-signed-v1.1.0

# Unsigned debug APK only
git tag prod-debug-unsigned-v1.1.0
git push origin prod-debug-unsigned-v1.1.0
```

Tags must be unique. Deleting and re-pushing a tag is not a supported retry mechanism.

### Branch validation

The validate job fetches `main`, `development` and `release/*`, then requires the tagged commit to be contained in an approved branch:

- **Publish-eligible tags** (`prod-release-signed-vX.Y.Z`) must be on `origin/main` or the exact `origin/release/X.Y.Z` branch.
- **Artifact-only tags** may also be on `origin/development`.

A tag on a feature branch, an unmerged commit, an unrelated release branch, or a detached commit fails before the build starts. Branch containment is not a substitute for review: also use repository tag rulesets and protected branches so only release maintainers can create `prod-*` tags.

## Downloading artifacts

From the workflow run:

```bash
gh run download <run-id> -n nudgey-distribution-release-signed-v1.1.0
```

Or open the run URL shown in the summary and download the artifact. The summary lists the final artifact name, size, SHA-256 and signing certificate; the final artifact bundle is the verified one.

## Reruns and recovery

- Artifact uploads use `overwrite: true` with deterministic per-run names, so re-running failed jobs in the same workflow run can replace the artifact. A partial re-run of `verify` does not rebuild the APK/AAB; it re-downloads the one-day temporary artifact. Re-run **all jobs** to rebuild after the temporary artifact has expired.
- If the Play upload succeeded but a later step failed, re-running the workflow will likely fail the preflight because the version code already exists. Inspect the Play Console track/release state before retrying; do not re-run `publish` blindly.
- If the Play upload may have succeeded, do not blindly retry. Check the track in Play Console and the workflow summary.
- GitHub concurrency prevents simultaneous runs for the same tag and serializes publication per package/track, but it is not a durable FIFO release queue. A pending run may be replaced; verify the actual Play state.
- Build/verification artifacts are uploaded before publication; a publication failure does not delete the artifact.

## Rollback

Google Play does not allow deleting a published version code. To recover:

1. Halt the release in Play Console if it is rolling out.
2. Publish a new, higher version code if a corrective release is needed.
3. Never attempt to reuse a version code or promote this workflow to production.
4. Delete or restrict the affected GitHub environment/secrets if credentials are suspected compromised; rotate the upload key and service account separately.

## Future staging

Add a `staging` entry to `scripts/ci/android_distribution.py` only when a staging Gradle variant/application ID exists. Set `publish_eligible` false by default. Do not create a staging Play track or grant publishing automatically. Add staging signing/secrets and a separate environment if needed.

## Common failures

| Failure | Cause / action |
|---|---|
| Tag does not match | Use `<flavour>-<release|debug>-<signed|unsigned>-vMAJOR.MINOR.PATCH` |
| Unsupported flavour | Only `prod` is configured |
| Version code is not previous + 1 | A new publish tag must set `nudgey.versionCode` to `origin/main`'s code + 1. An already-merged tag rerun reuses its committed code instead. |
| Version code not greater than Play maximum | The upload is duplicate or lower than Play's highest accepted code; preflight refuses it. Inspect the Play track before retrying. |
| `minor`/`patch` above 999 | Use a version within the supported range (`0..999`); see Version management |
| Tag not on an approved branch | Move the tag to `main`, `development` or the matching `release/X.Y.Z` branch |
| Track not present | Fix `GOOGLE_PLAY_TRACK` (must be `internal`); no fallback |
| `GOOGLE_SERVICES_JSON` missing | Add it to `android-signing` and `artifact-builds`, or as a repository secret |
| Missing signing secret | Add the `NUDGEY_RELEASE_*` environment secrets |
| Invalid artifact retention | Set `ANDROID_ARTIFACT_RETENTION_DAYS` to a positive integer |
| Keystore/password/alias failure | Re-encode the keystore, verify alias/password locally |
| Certificate mismatch | Check `ANDROID_UPLOAD_CERT_SHA256` against the upload certificate |
| Unsigned APK has a signer | Check the `nudgey.ci.signing=unsigned` property and build type override |
| AAB validation failed | Inspect `bundletool validate`/`jarsigner` output; do not bypass |
| Play API 401/403 | Check service-account Play Console permissions and environment secret |
| Play API 429/5xx | Preflight retries boundedly; check Play Console state before rerunning |
| Website/CI failure on an unrelated workflow | This workflow is independent; fix the other workflow separately |

## Security notes

- Only `prod-release-signed` is publish-eligible; the publish job has an explicit fail-closed condition.
- The service-account JSON is available only to the publish job/environment.
- The official auth action creates a temporary credentials file; the Play upload action receives that file path, not a second copy of the JSON.
- The publish job compares `GOOGLE_PLAY_PACKAGE_NAME` with the verified artifact package; a mismatch fails before upload.
- `ANDROID_UPLOAD_CERT_SHA256` is checked before the release build, so a missing verification fingerprint fails before expensive compilation.
- Unsigned and debug-signed jobs never decode the upload keystore.
- The keystore is decoded only after unit tests/lint, into `$RUNNER_TEMP` with `umask 077`, and its passwords are supplied only to the Gradle build step (not exported to later steps). It is deleted in an `always()` cleanup step.
- `app/google-services.json` is written for the build and removed in cleanup; it is never uploaded.
- All third-party actions are pinned to commit SHAs and jobs use `ubuntu-24.04` with explicit timeouts.
- `GOOGLE_PLAY_PACKAGE_NAME`, `GOOGLE_PLAY_TRACK` and `ANDROID_UPLOAD_CERT_SHA256` are repository variables, not secrets. They are maintainer-controlled security inputs: restrict repository admin/variable access and tag creation. The package is also compared with the verified artifact, and the preflight accepts only the `internal` track.
- The tag is validated by Python and passed through environment variables; it is never interpolated directly into shell commands.
- The Play preflight runs with `bash`/`pipefail`, asserts `eligible: true`, and must succeed before the upload step.
- The publish job re-checks the downloaded artifact's SHA-256 and `metadata.json` before uploading it.
- Release builds use `--no-build-cache` so a cached task output cannot substitute for a rebuild of the tagged commit.
- Use repository tag rulesets to restrict who can create/push `prod-*` tags, and environment protection rules for `android-signing`/`google-play-internal-testing`.
- Do not add production, open-testing or closed-testing track publishing to this workflow; only `internal` is accepted.
- Do not push release tags or perform a real Play publication during development verification.

## Known plan limitation

This repository is private on GitHub Free. Required reviewers, protected branches, rulesets and tag protection are unavailable. A `prod-*` tag can be created by any collaborator with write access, and workflow changes on that tag run with repository secrets. Restrict write access and treat the GitHub account/token as the release credential. If a native approval gate is required, use a public repository, GitHub Enterprise, or an external release process.

## Known repository-level limitation

The distribution build runs `:app:testDebugUnitTest`, `testAndroidHostTest` and `:app:lintDebug`. It does not duplicate `ci.yml`'s localization-key, themed-colour and hardcoded-text checks. At the time of implementation those checks fail on `development` because of pre-existing missing translations, one raw colour and three hardcoded strings. Cut publish tags from a green `main` or release commit; fix those checks separately rather than weakening them or making the distribution workflow bypass its own quality gate.

## Verification status

Verified locally:

- 112 Python tests covering tag routing, version-code bounds, merged-tag reruns, artifact collection, APK/AAB verification (including negative identity/certificate paths), Play preflight retries/cleanup, Gradle property contracts, and workflow contracts.
- Gradle unsigned debug/release builds; no signing certificate.
- Gradle signed debug with the committed debug key.
- Gradle signed release AAB with a throwaway key; `jarsigner`, `keytool` and `bundletool` verification.
- The shell build wrapper rejects invalid task/build-type/signing combinations.
- `actionlint` on both workflows.

Not verified (requires manual setup/credentials):

- Real Google Play service-account access, app/track configuration, review, and tester availability.
- Real production upload keystore in GitHub secrets.
- A real `prod-*` tag run and Play internal testing submission.
- Full connected-device regression on the distribution artifact.
