# Android Tag-Based Distribution Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a tag-triggered Android build, verification and distribution workflow that publishes only `prod-release-signed` to Google Play Closed Testing.

**Architecture:** One independent GitHub Actions workflow drives a centralized Python routing table, a CI-only Gradle signing switch, artifact verification scripts, and a separate environment-gated Play publishing job. Existing CI and local builds are untouched.

**Tech Stack:** GitHub Actions, Bash, Python 3 stdlib, Gradle/AGP, Android SDK build-tools, bundletool, Google Play Developer API, `r0adkll/upload-google-play`.

**Spec:** `docs/superpowers/specs/2026-11-28-android-distribution-design.md`

## Global Constraints

- Supported tag format: `<flavour>-<build-type>-<signing>-v<major>.<minor>.<patch>`.
- Only `prod` is supported now. Staging tags must fail.
- Only `prod-release-signed` may produce an AAB or publish.
- Version code: `major*1_000_000 + minor*1_000 + patch`; max `2_100_000_000`.
- Never publish to Production, Open Testing, Internal Testing, or an unconfigured/fallback track.
- Never use signing secrets for unsigned builds.
- Never print or upload secrets.
- Pin third-party actions to commit SHAs.
- Do not push tags or perform a real Play publication during verification.
- Existing CI and local Android Studio builds must keep working.

## Review Focus

- A malformed or injected tag must fail before any shell/Gradle execution.
- `prod-debug-unsigned` must contain no signing certificate, not the debug keystore.
- `prod-debug-signed` must be signed by the committed debug key, not the upload key.
- AAB verification must use `jarsigner`/`keytool`, not `apksigner`.
- Only `prod-release-signed` can satisfy the publish job condition; no track fallback.
- A version code that is not greater than the Play maximum must fail before upload.

---

### Task 1: Central routing and version parsing

**Files:**
- Create: `scripts/ci/android_distribution.py`
- Create: `scripts/ci/tests/test_android_distribution.py`

**Interfaces:**
- Produces: `parse_tag(tag: str) -> Distribution`; `version_code_for(version_name: str) -> int`; `artifact_filename(config: Distribution) -> str`; CLI `parse --tag TAG [--json]`.
- `Distribution` fields: `tag, flavour, build_type, signing, version_name, version_code, artifact_type, gradle_task, package_name, app_slug, publish_eligible, artifact_filename`.

- [ ] Write failing tests for all four valid combinations, exact task/artifact routing, version codes (`1.0.0` → `1000000`, `1.4.2` → `1004002`), and the publish flag only for `prod-release-signed`.
- [ ] Write failing tests for unsupported staging, invalid build type/signing, missing/malformed versions, leading zeros, extra segments, uppercase, wrong order, and shell-injection strings.
- [ ] Run `python3 -m unittest discover -s scripts/ci/tests -v`; expect failures.
- [ ] Implement the centralized `FLAVOURS` table for `prod`, regex validation, version-code encoding, artifact naming, and JSON CLI.
- [ ] Run the tests; expect PASS. Run `python3 -m py_compile scripts/ci/android_distribution.py`.
- [ ] Commit: `feat(ci): add Android distribution tag routing`.

### Task 2: Gradle CI signing switch and version overrides

**Files:**
- Modify: `app/build.gradle.kts`
- Create: `scripts/ci/gradle_ci_build.sh` (testable wrapper for the exact build command)
- Create: `scripts/ci/tests/test_gradle_ci_build.sh` (argument/command tests)

**Interfaces:**
- Gradle properties: `-Pnudgey.ci.signing=signed|unsigned`, `-Pnudgey.ci.buildType=release|debug`, `-Pnudgey.versionName=<x.y.z>`, `-Pnudgey.versionCode=<n>`.
- `gradle_ci_build.sh --task <gradle-task> --build-type <type> --signing <mode> --version-name <x.y.z> --version-code <n>` prints/execes the exact Gradle command.
- Release-signed requires `NUDGEY_RELEASE_STORE_FILE`, `NUDGEY_RELEASE_STORE_PASSWORD`, `NUDGEY_RELEASE_KEY_ALIAS`, `NUDGEY_RELEASE_KEY_PASSWORD`; debug-signed uses `keystores/debug.keystore`; unsigned uses no signing secrets.

- [ ] Write the failing shell test asserting the wrapper emits the expected task and property arguments and rejects unknown modes.
- [ ] Add the CI signing switch: validate `nudgey.ci.signing` and `nudgey.ci.buildType`; set release `signingConfig` to the release config for signed, `null` for unsigned; set debug `signingConfig` to the debug config for signed, `null` for unsigned; explicit `isDebuggable` true/false.
- [ ] Ensure local builds without these properties behave exactly as before.
- [ ] Generate a throwaway keystore with `keytool`, export the four `NUDGEY_RELEASE_*` env vars, and run `./gradlew :app:assembleDebug :app:bundleRelease -Pnudgey.ci.signing=signed -Pnudgey.ci.buildType=debug -Pnudgey.versionName=1.1.0 -Pnudgey.versionCode=1001000`.
- [ ] Run unsigned debug/release builds with `-Pnudgey.ci.signing=unsigned` and verify with `apksigner verify` that they have no signer certificate.
- [ ] Run the wrapper tests. Commit: `feat(ci): add CI-only Android signing switch`.

### Task 3: Artifact collection

**Files:**
- Create: `scripts/ci/collect_android_artifact.py`
- Create: `scripts/ci/tests/test_collect_android_artifact.py`

**Interfaces:**
- `find_artifact(outputs_dir: Path, artifact_type: str) -> Path` returns exactly one `.apk`/`.aab` under the Gradle outputs or raises.
- CLI `--outputs <dir> --type apk|aab --dest <file>` copies and prints the destination.

- [ ] Write failing tests with temporary directories: one artifact succeeds, zero fails, two of the same type fail, an APK requested when only an AAB exists fails.
- [ ] Implement recursive discovery, exclusion of `*-unsigned` naming assumptions (type is derived from content, not filename), and exact-one enforcement.
- [ ] Run tests; commit: `feat(ci): collect exactly one distribution artifact`.

### Task 4: Artifact verification

**Files:**
- Create: `scripts/ci/verify_android_artifact.py`
- Create: `scripts/ci/tests/test_verify_android_artifact.py`

**Interfaces:**
- CLI: `--artifact`, `--type apk|aab`, `--signing signed|unsigned`, `--package`, `--version-name`, `--version-code`, `--debuggable true|false`, `--expected-cert-sha256` (optional), `--apksigner`, `--aapt2`, `--jarsigner`, `--keytool`, `--bundletool`, `--output-json`.
- Produces a JSON report with `verified`, `artifact_type`, `package`, `version_name`, `version_code`, `debuggable`, `signing`, `cert_sha256`, `sha256`, `size`.

- [ ] Write failing parser tests for `apksigner --print-certs`, `aapt2 dump badging`, `keytool -printcert -jarfile`, and `bundletool dump manifest` fixtures.
- [ ] Implement APK path: `apksigner verify --print-certs` for signed; for unsigned, require a structurally valid APK, no `META-INF/*.RSA|DSA|EC`, and `apksigner` reporting missing signature; parse package/version/debuggable with `aapt2`.
- [ ] Implement AAB path: `bundletool validate`, `jarsigner -verify`, `keytool -printcert -jarfile`, `bundletool dump manifest`; never use `apksigner` for AAB.
- [ ] Compare expected package/version/debuggable/signing/certificate; generate SHA-256 and JSON metadata.
- [ ] Run tests; commit: `feat(ci): verify signed and unsigned Android artifacts`.

### Task 5: Google Play preflight

**Files:**
- Create: `scripts/ci/play_preflight.py`
- Create: `scripts/ci/tests/test_play_preflight.py`

**Interfaces:**
- CLI: `--package`, `--track`, `--version-code`, `--base-url` (test), token from `GOOGLE_PLAY_ACCESS_TOKEN`.
- Produces JSON: `eligible`, `package`, `track`, `max_version_code`, `requested_version_code`.

- [ ] Write failing tests using a local HTTP fixture: track found with lower max code passes; missing track fails; max code >= requested fails; forbidden tracks fail; 401/403 fail; 429/5xx retry boundedly.
- [ ] Implement create-edit → list tracks → find target → compare max version code → delete edit in `finally`; no publication calls.
- [ ] Run tests; commit: `feat(ci): add Google Play publication preflight`.

### Task 6: Workflow validate/build/verify/upload

**Files:**
- Create: `.github/workflows/android-distribution.yml`
- Create: `scripts/ci/tests/test_workflow_contract.py`

**Interfaces:**
- Trigger: `push.tags: ['prod-*']`.
- Validate outputs: `flavour, build_type, signing, version_name, version_code, artifact_type, gradle_task, publish_eligible, package_name, app_slug, artifact_filename`.
- Build output: temporary artifact name `nudgey-unverified-<tag>`.
- Verify output: final artifact name, size, SHA-256, cert SHA-256, verified.

- [ ] Write failing contract tests asserting the workflow has only tag triggers, no `pull_request`/branch push triggers, the expected job IDs, pinned action SHAs, and `if` conditions preventing publish unless `prod-release-signed`.
- [ ] Implement validate job: checkout, Python tests, parse tag via env (never raw shell interpolation), emit outputs to `$GITHUB_OUTPUT`.
- [ ] Implement build job: checkout, Java 21, Gradle setup, `GOOGLE_SERVICES_JSON`; prepare signing only for release-signed; run `:app:testDebugUnitTest`, `testAndroidHostTest`, `:app:lintDebug`; run the selected Gradle task with version/signing properties; collect the artifact; upload temporary artifact.
- [ ] Implement verify job: download temp artifact, run verification with SDK tools/bundletool, generate metadata/SHA, upload final artifact with configured retention.
- [ ] Run `python3 -m unittest discover -s scripts/ci/tests -v`; run actionlint; commit: `feat(ci): add Android distribution build and verification workflow`.

### Task 7: Workflow publish and summary

**Files:**
- Modify: `.github/workflows/android-distribution.yml`
- Create: `scripts/ci/tests/test_publish_contract.py`

**Interfaces:**
- Publish job: `environment: google-play-closed-testing`, `needs: [validate, verify]`, condition on `publish_eligible == 'true'` and verify success; concurrency `google-play-<package>-<track>` with `cancel-in-progress: false`.
- Uses pinned `google-github-actions/auth` and `r0adkll/upload-google-play`; service account only in this job.
- Summary job: `if: always()`, writes tag, commit, route, versions, package, artifact, size, SHA-256, cert fingerprint, gate results, publish status, track, download location.

- [ ] Write failing contract tests: publish job requires the environment, has no production track allowance, references the service account only there, and summary runs on failure.
- [ ] Implement auth → preflight → upload; `status: completed`, track from `GOOGLE_PLAY_CLOSED_TRACK`, no fallback; report “submitted to Closed Testing; review/availability unverified.”
- [ ] Implement summary with explicit PASS/FAIL/SKIPPED/UNVERIFIED labels.
- [ ] Run contract tests/actionlint; commit: `feat(ci): publish eligible AAB to Play Closed Testing`.

### Task 8: Documentation and release commands

**Files:**
- Create: `docs/ANDROID_DISTRIBUTION.md`
- Modify: `docs/README.md` (link)

- [ ] Document architecture, triggers, tag matrix, secrets/variables, keystore Base64, Play service account, track setup, environments, version codes, artifact naming, verification, failures, reruns, rollback, future staging, security, and copy-paste tag commands for all four combinations.
- [ ] Add the docs index link.
- [ ] Commit: `docs: document Android tag distribution`.

### Task 9: Integration verification and independent review

**Files:**
- Create: `build/ui-verification/...`? No; verification artifacts under `build/android-distribution-verification/`.

- [ ] Run `python3 -m unittest discover -s scripts/ci/tests -v`, `python3 -m py_compile`, `bash -n`/shellcheck on shell scripts, and actionlint.
- [ ] Build all four local combinations where credentials permit with a throwaway keystore; verify APK/AAB signatures, package/version/debuggable, unsigned status, AAB with `jarsigner`/`bundletool`.
- [ ] Do **not** push tags or publish to Play.
- [ ] Dispatch independent reviews: `android-engineer` (Gradle/signing), `devops-engineer` (workflow), `security-auditor` (secrets/permissions), `test-engineer` (tests), `pr-reviewer` (whole diff). Fix verified findings.
- [ ] Final report with verified vs unverified items and exact release commands.

## Self-Review

- Spec coverage: tag parsing, routing, Gradle, signing, artifacts, verification, Play gating, secrets, security, concurrency, summary, docs and tests each have a task.
- No real Play publication or tag push is planned during verification.
- Interfaces are named once and reused.
- The `prod` mapping is explicit; staging is rejected until configured.
