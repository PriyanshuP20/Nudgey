# Nudgey — Production Readiness Audit

**Audit date:** 17 November 2026  
**Audit baseline:** repository `0173110` plus the current uncommitted working tree  
**Scope:** Android/KMP app, backend, marketing website, build/deployment configuration, tests, and documentation  
**Audit rule:** this document is evidence-based. No production source code was changed during the audit.

> **Status update — 21 November 2026:** this is the historical 17 Nov audit. Release signing and
> versioning (REL-01) are resolved: `1.0.0` (`versionCode 3`) is live on Play and tagged `v1.0.0`.
> Staging separation, backup/restore, observability, FCM credentials, and CI remain open as
> post-launch hardening. Current state: `docs/STATUS.md` and `PRODUCTION_REMEDIATION_TRACKER.md`.
>
> **Status update — 29 November 2026:** this audit predates `1.1.0` (`versionCode 5`) and the new
> product surface (premium onboarding, Today code behind a flag, App Limits v1, Journal, sounds,
> streak milestones, Ocean onboarding). Do not use its feature inventory as current. The current
> product/UX/QA/accessibility review is
> [`docs/reviews/2026-11-29-product-ux-audit.md`](docs/reviews/2026-11-29-product-ux-audit.md);
> current state is [`docs/STATUS.md`](docs/STATUS.md). The security/reliability findings below still
> require re-verification against the 1.1.0 code before release decisions.

---

## 1. Executive Summary

### Overall assessment

Nudgey has a genuinely strong product core: a working Android loop (Home, Focus, Activities, Missions, Progress, Profile, Notifications, Settings), a live Ktor/Postgres backend with server-driven content, five real themes, localization, a polished visual system, and a good base of host tests. The architecture is meaningfully better than a prototype.

It is **not production-ready**. The most serious issues are operational and security-related, not missing UI polish:

- The release artifact is **unsigned** and there is no release signing or versioning strategy.
- CI is **disabled** and does not cover the backend, website, release build, lint, or security checks.
- Debug builds point at the **same production backend and Firebase project** as release builds; there is no staging environment.
- Auth sessions/tokens are stored in **plaintext SharedPreferences**.
- Firebase Analytics is enabled with **advertising-ID permissions and no consent gate**.
- Focus-mode foreground service startup and screen wake locks can crash or leak battery/resources.
- The timer’s process-recovery path uses wall-clock timestamps, despite the product rule requiring monotonic timing.
- The website’s current Next.js version is flagged by a known security advisory; the first `next build` aborts with `SecurityFatalError` before a retry succeeds.
- There are **no Compose UI, instrumentation, screenshot, end-to-end, load, or security tests**.
- The backend has no metrics/tracing/alerting, no demonstrated backup/restore or rollback process, and runs as a single free Render instance.

### Release decision

## **NO-GO**

A **limited internal dogfood build** is possible, but this repository should not be submitted to Google Play or used for public traffic until the Phase 0 blockers in §11 are closed. Do not treat a successful debug install or a successful host-test run as release approval.

### What is strong

- Clean KMP module boundaries and one-way dependencies.
- A real, tested core loop rather than placeholder screens.
- Live backend readiness and content endpoints verified on 2026-11-17.
- Five themes, three languages, and a clearly differentiated visual identity.
- 72 Android host tests and 5 backend integration tests passing.
- Website Lighthouse result on the live site: **97 Performance, 100 Accessibility, 100 Best Practices, 100 SEO, CLS 0**.
- Responsive website QA (320/390/desktop) previously passed with no overflow and no broken assets.

---

## 2. Project Inventory and Architecture Overview

### 2.1 Technology stack

| Layer | Actual technology |
|---|---|
| Android/KMP | Kotlin 2.4.21, Compose Multiplatform 1.12.2, Material 3 1.9.0 |
| Build | Gradle 9.6.0 wrapper, AGP **9.6.0-alpha01**, JDK 21 for backend, Java 11 target for Android |
| DI | Koin 4.2.2 |
| Networking | Ktor 3.6.0 (OkHttp on Android, Darwin on iOS), kotlinx.serialization 1.12.0 |
| Persistence | SQLDelight 2.4.1; SharedPreferences/UserDefaults for simple state |
| Auth | Firebase Authentication + Credential Manager; local on-device mode behind a flag |
| Telemetry | Firebase Analytics + Crashlytics behind a build flag and `feature.telemetry` kill switch |
| Background work | WorkManager, foreground service, AlarmManager |
| Backend | Ktor 3.6.0 on JDK 21, HikariCP 7.1.0, PostgreSQL 42.7.14, Flyway 13.12.0, Firebase Admin 9.11.0 |
| Backend hosting | Render free service in Oregon; Supabase PostgreSQL; Dockerfile at repo root |
| Website | Next.js 16.4.3, React 19.3.0, Tailwind 4, static export, Firebase Hosting |
| Testing | JUnit host tests, Ktor test host + embedded PostgreSQL |

### 2.2 Android/KMP modules

`:app` is the Android entry point and Koin graph. Core modules are `:core:common`, `:core:domain`, `:core:network`, `:core:database`, `:core:data`, `:core:designsystem`, `:core:navigation`, `:core:notification`, `:core:auth`, `:core:analytics`, `:core:analytics-firebase`, `:core:featureflags`, and `:core:localization`. Feature modules are `:feature:auth`, `:feature:home`, `:feature:settings`, `:feature:focus`, `:feature:missions`, `:feature:progress`, `:feature:activities`, and `:feature:notifications`.

The backend is a separate standalone Gradle project under `backend/` and is not included in the app’s root Gradle build. The website is a separate Next.js project under `website/`.

### 2.3 Critical workflows inspected

- App startup → splash → value-proposition onboarding → auth restore/anonymous guest → main navigation.
- Focus session start/pause/resume/end, foreground-service notification, completion, breaks, and wall-clock/process recovery.
- Activity discovery → detail → timed session → pause/resume/cancel → completion.
- Missions, progress, profile, notifications, export/delete, and theme/language settings.
- Auth session persistence, token refresh, 401 handling, and guest/account transitions.
- Optional sync: outbox, push/pull, cursor recovery, tombstones, preferences CAS, FCM token registration.
- Backend auth verification, content delivery, sync, mission claims, progress, notifications, exports, deletion, and internal jobs.
- Website static generation, theme switching, accessibility, caching headers, and deployment configuration.

### 2.4 What was actually run

| Check | Result |
|---|---|
| `./gradlew :app:assembleDebug` | ✅ Pass |
| `./gradlew :app:assembleRelease` | ✅ Build pass, but output is **`app-release-unsigned.apk`** |
| `./gradlew testAndroidHostTest --rerun-tasks` | ✅ 72 tests, 0 failures, 0 errors |
| `./gradlew :app:testDebugUnitTest --rerun-tasks` | ✅ 1 test passing |
| `./gradlew :app:lintDebug` | ✅ Completed with **80 warnings, 0 errors** |
| `cd backend && ./gradlew test --rerun-tasks` | ✅ 5 tests, 0 failures, 0 errors |
| `cd website && npm run lint` | ✅ Pass |
| `cd website && npm run build` | ⚠️ First run aborts with `SecurityFatalError`; retry succeeds |
| Website Lighthouse (live) | ✅ 97/100/100/100, CLS 0 |
| Connected device smoke test | ✅ Samsung SM-X115, Android 16/API 36, 800×1340 |

### 2.5 Live backend checks (2026-11-17)

- `GET /v1` → 200, `appEnv: production`
- `GET /v1/healthz` → 200, `dbState: ok`
- `GET /v1/readyz` → 200, `database: ok`, `auth: ok`
- `/v1/content/activities` → 200, revision 1, 10 activities
- `/v1/content/missions` → 200, revision 1
- `/v1/content/quotes` → 200, revision 1, 5 quotes
- `/v1/content/reminder-templates` → 200, revision 1
- `/v1/content/config` → 200, revision 2, all 13 feature flags enabled
- `/v1/me` and `/v1/progress` without a token → 401
- `Authorization: Bearer dev:test` → 401 in production
- `POST /v1/notifications/test` → **403**, dev-only in production

### 2.6 Device evidence

The app was clean-installed and exercised on the connected **Samsung SM-X115**, Android 16/API 36, 800×1340. Cold launch completed in ~2.0 s including a fixed 1.4 s splash. Covered: onboarding, Home, Focus start/pause/resume/end confirmation, Activities list/detail/session/pause/end, Missions, all four Progress tabs, Notifications, Settings/Appearance, all five themes, System light/dark, and Forest persistence after force-stop. No FATAL exception or ANR appeared in the smoke logcat. This verifies functionality; it does **not** establish production safety or release readiness.

### 2.7 Godot-specific audit

**Not applicable.** There is no Godot project, scene, or isometric farming MMO in this repository. No Godot findings are reported.

---

## 3. Production Readiness Scorecard

Scoring: **0 = absent**, **1 = ad-hoc/demo**, **2 = partial with significant gaps**, **3 = usable but not production-hardened**, **4 = production-shaped with minor gaps**, **5 = production-grade with evidence**. “Not Assessed” is used where evidence is insufficient.

| Category | Score | Major gaps | Release risk |
|---|---:|---|---|
| Architecture | 4/5 | Strong modular KMP and backend separation; dead sample pipeline remains; two content repositories rather than one shared cache | Medium |
| Functionality | 4/5 | Core loop works; iOS shell absent; onboarding goal/Today absent; FCM server push incomplete | High |
| Security | 2/5 | Plaintext tokens, no analytics consent, ad-ID permissions, dev-auth config risk, debug receivers, PII in tracked config | Critical |
| Performance | 3/5 | Website strong; no app Macrobenchmark/load tests; 1-second foreground notification updates; 63 MB release APK; forced 1.4 s splash | Medium |
| Reliability | 2/5 | FGS start crash risk, wake-lock leak risk, wall-clock timer recovery, break alarms lost after reboot, update-gate bypass | High |
| UI/UX | 4/5 | Polished visual system and themes; tablet/adaptive layout and reduced-motion support unverified; notification typography warnings | Medium |
| Testing | 2/5 | 72 host + 5 backend tests, but no UI, instrumentation, screenshot, E2E, load, security, or coverage gates | High |
| Deployment | 1/5 | Unsigned release, no Play signing, CI disabled, no staging, direct Render/Firebase production deploys | Critical |
| Observability | 1/5 | Firebase telemetry exists, but no backend metrics/tracing/alerting; release `println` logs; no SLOs | High |
| Scalability | 2/5 | Single free Render instance, in-memory rate limiting, no load tests, no proven HA/backup strategy | High |

**Overall maturity: 2.5 / 5.** The code is good enough to be product-shaped; the release engineering and security controls are not.

---

## 4. Complete Findings Register

Severity scale: **Blocker / Critical / High / Medium / Low**. Priority: **P0** (must fix before any release), **P1** (must fix before public launch), **P2** (fix before scale/next release), **P3** (quality/optional).

### REL-01 — Release APK is unsigned and release versioning is not configured

- **Category:** Deployment / Release
- **Severity:** Blocker
- **Priority:** P0
- **Location:** `app/build.gradle.kts:58-66`; `app/build.gradle.kts:40-41`; `app/build/outputs/apk/release/app-release-unsigned.apk`
- **Current behavior:** `assembleRelease` produces `app-release-unsigned.apk`; only a debug signing config is declared. `versionCode = 1`, `versionName = "1.0"`, with no automated bump policy.
- **Expected behavior:** A signed AAB/APK produced by a protected release pipeline, Play App Signing enrollment, and a documented versionCode/versionName policy.
- **Evidence:** `apksigner verify --verbose app/build/outputs/apk/release/app-release-unsigned.apk` returns `DOES NOT VERIFY: Missing META-INF/MANIFEST.MF`. The build log shows `packageRelease` succeeded but no release signing step exists.
- **Root cause:** Release signing was intentionally deferred; the repository contains only `keystores/debug.keystore`.
- **Impact:** The artifact cannot be installed as a production release. No reproducible store update path exists.
- **Recommended fix:** Create a release keystore outside the repo; load it from environment/secret storage; declare a `release` signing config; build and verify an AAB; add version automation and a Play signing runbook.
- **Dependencies:** OPS-01; Play Console access.
- **Effort:** M (1–3 days including console setup and verification).
- **Acceptance criteria:** `bundleRelease` produces a signed AAB whose signer is the Play upload key; `apksigner verify` passes; a dry-run upload to the internal track succeeds.
- **Verification:** `apksigner verify`, Play Console internal-test upload, install on a clean device.
- **Confidence:** Confirmed.

### OPS-01 — CI is disabled and does not cover the full product

- **Category:** Build / Quality / Deployment
- **Severity:** Critical
- **Priority:** P0
- **Location:** `.github/workflows/ci.yml:8-11`, `:24-37`; `website/package.json:5-10`
- **Current behavior:** GitHub Actions runs only on `workflow_dispatch`; push/PR triggers are commented out. The workflow runs `assembleDebug`, a subset of host tests, localization/color/text checks, but does not run the backend suite, website build, release build/signing, Android lint, instrumentation tests, dependency/security scanning, or deployment validation.
- **Expected behavior:** Required checks on every PR and main-branch push, with app, backend, and website jobs; release artifacts produced only by the gated pipeline.
- **Evidence:** `.github/workflows/ci.yml` header says CI is disabled for cost. The test command omits `:feature:activities`, `:feature:missions`, `:feature:progress`, `:feature:notifications`, and `:app:connected...`. `website/package.json` has no `test` script. `backend/` is not referenced by the workflow.
- **Root cause:** CI was disabled during infrastructure churn and not restored.
- **Impact:** Regressions can merge and be released without detection; there is no auditable quality gate.
- **Recommended fix:** Restore push/PR triggers, split app/backend/web jobs, run all host tests and lint, add dependency/security scans, require checks for merge, produce signed release artifacts only in the protected workflow.
- **Dependencies:** REL-01; OPS-03.
- **Effort:** M (1–3 days; longer for signing/secret setup).
- **Acceptance criteria:** A PR with a deliberately failing test cannot merge; main builds all three surfaces; release job requires manual approval and produces signed artifacts.
- **Verification:** Open a failing PR, confirm blocked checks; run the full pipeline on main.
- **Confidence:** Confirmed.

### OPS-02 — Debug builds share the production backend and Firebase project

- **Category:** Security / Reliability / Operations
- **Severity:** Critical
- **Priority:** P0
- **Location:** `gradle.properties:22,27-28`; `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt:142-157`
- **Current behavior:** `nudgey.apiBaseUrl` (debug) and `nudgey.apiBaseUrlRelease` both point to `https://nudgey.onrender.com`; `nudgey.telemetry=firebase`; the debug build also ships Chucker. Debug sessions create real anonymous Firebase users and can write sync/telemetry data to production.
- **Expected behavior:** Debug builds use a separate staging backend/Firebase project, or networking/sync/telemetry are disabled in debug; release keys/projects are isolated.
- **Evidence:** The two API properties are identical. The release and debug signing keys differ but the package ID and backend are the same. The device smoke test performed live sync/content calls against the production service.
- **Root cause:** No environment separation was implemented; the Render service was used for both development and production.
- **Impact:** Test data, anonymous accounts, analytics, and potentially destructive account actions can pollute production; debugging tools may expose live bearer tokens.
- **Recommended fix:** Add staging project/backend and separate build types; disable sync/telemetry by default in debug; never point debug builds at production.
- **Dependencies:** OPS-03; SEC-05.
- **Effort:** M (1–3 days).
- **Acceptance criteria:** A debug build cannot reach production APIs by default; production analytics contains no debug events; debug secrets are separated.
- **Verification:** Inspect BuildConfig for debug/release; capture network traffic and confirm hosts; query production analytics for debug events.
- **Confidence:** Confirmed.

### OPS-03 — No staging, rollback, backup, or high-availability plan for the backend

- **Category:** Deployment / Reliability / Scalability
- **Severity:** High
- **Priority:** P1
- **Location:** `backend/README.md` deployment section; `Dockerfile:1-18`; absence of `render.yaml`/staging config
- **Current behavior:** One Render free service in Oregon auto-deploys from `main`; no staging service, no infrastructure-as-code, no documented backup/restore drill, no rollback procedure, no multi-instance/HA design.
- **Expected behavior:** Separate staging and production environments, versioned deployment config, database backup/restore runbook with a tested restore, and a rollback plan.
- **Evidence:** The README describes a single free Render service and auto-deploy from `main`; the repo contains no `render.yaml` or staging config. Export/deletion code has durable jobs, but there is no backup/DR automation.
- **Root cause:** Infrastructure was optimized for early development, not production operations.
- **Impact:** A bad deploy or database incident can cause extended outage or data loss with no verified recovery path.
- **Recommended fix:** Add IaC, staging and production services, managed Postgres backups, a restore drill, deployment versioning, and a rollback runbook; move off the free tier before public launch.
- **Dependencies:** OPS-01; REL-10.
- **Effort:** L (3–5 days plus operational setup).
- **Acceptance criteria:** A staging deploy and a production rollback are both exercised; a database restore into a staging copy succeeds within the documented RTO.
- **Verification:** Staging deploy, rollback drill, restore drill, backup retention check.
- **Confidence:** Confirmed for absence; backup policy on Supabase requires console validation.

### WEB-01 — Next.js 16.4.3 is flagged by a security advisory and first build aborts

- **Category:** Security / Deployment
- **Severity:** High
- **Priority:** P1 (web release blocker)
- **Location:** `website/package.json:16`; build output; `npm audit`
- **Current behavior:** `npm run build` compiles and exports successfully, then aborts with `Error [SecurityFatalError]: Your version of Next.js is affected by a known security vulnerability.` A retry succeeds with a warning. `npm audit --omit=dev` reports one moderate vulnerability for `next` 16.3.0–16.4.4 (information disclosure across root params when a `use cache` function is called through `unstable_cache()`).
- **Expected behavior:** A supported Next.js version with no known advisories; a deterministic build that produces the same artifact every time.
- **Evidence:** First build log at `/tmp/nudgey-audit-web-build.log`; retry at `/tmp/nudgey-audit-web-build-retry.log`; `npm audit` output. The deployed site was built before this audit and is still serving.
- **Root cause:** Dependency pinned to a vulnerable Next.js patch line; the framework’s security gate intentionally stops the first build.
- **Impact:** The deploy command can fail on a clean machine; the site runs a known-vulnerable framework. Whether this static site’s specific routes are exploitable requires validation.
- **Recommended fix:** Upgrade Next.js to a patched release, re-run build/lint/Lighthouse, and pin the patched version in the lockfile.
- **Dependencies:** None.
- **Effort:** S (upgrade + regression verification).
- **Acceptance criteria:** `npm audit` reports no Next.js advisory; two consecutive clean builds succeed without `SecurityFatalError`; website QA/Lighthouse remain green.
- **Verification:** `npm audit`, clean `npm ci && npm run build` twice, deploy to a preview channel, run QA.
- **Confidence:** Confirmed for the advisory/build behavior; exploitability requires validation.

### SEC-01 — Auth session tokens are stored in plaintext SharedPreferences

- **Category:** Security
- **Severity:** High
- **Priority:** P1
- **Location:** `core/auth/src/androidMain/kotlin/com/littlebridge/nudgey/core/auth/session/SharedPreferencesSessionStore.kt:4-8,16`; `core/auth/src/androidMain/kotlin/com/littlebridge/nudgey/core/auth/local/SharedPreferencesLocalCredentialsStore.kt`
- **Current behavior:** Bearer access/refresh tokens and user profile data are serialized into `nudgey_auth` SharedPreferences with no encryption; the source comment explicitly says to upgrade to EncryptedSharedPreferences/Keystore for production.
- **Expected behavior:** Tokens encrypted at rest with Android Keystore-backed storage; on-device credentials protected by a slow KDF and secure storage.
- **Evidence:** `SessionStore` uses `context.getSharedPreferences(..., MODE_PRIVATE)` and stores a JSON `AuthSession`. The on-device credential store similarly stores a JSON credential record.
- **Root cause:** The initial auth seam used plain preferences and deferred hardening.
- **Impact:** On rooted devices, debug backups, or local compromise, a stolen bearer token grants account access until expiry/revocation. Refresh tokens may extend the window.
- **Recommended fix:** Implement Keystore-backed encrypted session storage, migrate existing sessions, exclude the store from backup/transfer, and add a migration test.
- **Dependencies:** SEC-04.
- **Effort:** M (1–3 days).
- **Acceptance criteria:** Session data is unreadable without Keystore access; migration from plaintext succeeds once; backup rules exclude the encrypted store.
- **Verification:** Inspect storage on a test device; attempt decode without Keystore; migration test.
- **Confidence:** Confirmed.

### SEC-02 — Analytics is enabled without consent and includes advertising-ID permissions

- **Category:** Privacy / Security / Compliance
- **Severity:** High
- **Priority:** P1
- **Location:** `gradle.properties:22`; `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt:145,152-155`; `app/build/intermediates/merged_manifests/release/processReleaseManifest/AndroidManifest.xml:22-24`; `app/build.gradle.kts:157-161`
- **Current behavior:** The current build uses `nudgey.telemetry=firebase`; `app_open` is logged at startup and user IDs are set without an analytics consent flow. The release merged manifest contains `com.google.android.gms.permission.AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`, and `ACCESS_ADSERVICES_AD_ID` from Firebase Analytics.
- **Expected behavior:** An explicit consent/opt-in policy for analytics, no advertising-ID collection for a wellbeing app that does not serve ads, and a Data Safety declaration matching the binary.
- **Evidence:** `GatedTelemetry` only checks `Feature.TELEMETRY` (a remote flag), not user consent. The release merged manifest lists the ad permissions. No consent screen/preference was found in the app.
- **Root cause:** Telemetry was treated as a build/runtime switch rather than a privacy decision.
- **Impact:** Potential Play Data Safety mismatch, regulatory/privacy exposure, and user distrust for a privacy-first product.
- **Recommended fix:** Add an explicit consent gate with a documented default, disable Analytics until consent, remove ad-ID permissions if not needed, and align the privacy policy/Data Safety form.
- **Dependencies:** SEC-06.
- **Effort:** M (1–3 days plus legal review).
- **Acceptance criteria:** A fresh install sends no analytics/advertising identifiers before consent; Data Safety and policy text match; release manifest contains no unnecessary ad permissions.
- **Verification:** Proxy/network capture on fresh install, manifest inspection, policy review.
- **Confidence:** Confirmed.

### SEC-03 — Production does not fail closed when dev auth is enabled

- **Category:** Security / Configuration
- **Severity:** High
- **Priority:** P1
- **Location:** `backend/src/main/kotlin/com/littlebridge/nudgey/api/config/AppConfig.kt:37`; `backend/src/main/kotlin/com/littlebridge/nudgey/api/auth/Auth.kt:89-90`
- **Current behavior:** `AUTH_DEV_MODE=true` enables `DevTokenVerifier`, which accepts `dev:` bearer tokens. No startup check prevents this when `APP_ENV=production`.
- **Expected behavior:** The server refuses to start, or refuses unauthenticated/dev auth, when dev mode is enabled in a production environment.
- **Evidence:** `AppConfig` reads the flag without environment validation; `AuthService.buildVerifier` returns `DevTokenVerifier` before checking the production environment. Live production currently rejects `dev:test` (verified 401), so the risk is configuration drift rather than current exposure.
- **Root cause:** Dev convenience flag lacks a production guard.
- **Impact:** A misconfigured deploy could grant anyone who knows the convention full authenticated access.
- **Recommended fix:** Fail startup when `APP_ENV=production && AUTH_DEV_MODE=true`; emit a high-severity audit log; add a configuration test.
- **Dependencies:** OPS-01.
- **Effort:** S.
- **Acceptance criteria:** A production config with dev mode exits non-zero; production integration test asserts 401 for `dev:` tokens.
- **Verification:** Start backend with prod + dev mode in a test container; assert refusal; run auth tests.
- **Confidence:** Confirmed (current production is safe; config guard absent).

### SEC-04 — Most authenticated routes do not check token revocation

- **Category:** Security
- **Severity:** Medium
- **Priority:** P2
- **Location:** `backend/src/main/kotlin/com/littlebridge/nudgey/api/auth/Auth.kt:102-114`; `backend/src/main/kotlin/com/littlebridge/nudgey/api/RouteSupport.kt:13`
- **Current behavior:** `authUser(services)` defaults `checkRevoked = false`. Only export/deletion and feedback use `checkRevoked = true`; sync, account, progress, missions, and notification routes accept a valid token even if the Firebase account was disabled/revoked until token expiry.
- **Expected behavior:** Revocation checking on sensitive writes and account data; documented decision for high-volume reads.
- **Evidence:** Route calls use the default; `AuthService.verify` passes `false` to Firebase unless requested.
- **Root cause:** Performance/cost trade-off without a documented policy.
- **Impact:** Stolen/revoked tokens retain access for up to the token lifetime on most routes.
- **Recommended fix:** Enable revocation checks on all writes and account data; cache revocation results briefly if needed; document the token policy.
- **Dependencies:** SEC-01.
- **Effort:** S/M.
- **Acceptance criteria:** A revoked Firebase token is rejected on sync/account/notification writes; revocation checks do not break load targets.
- **Verification:** Integration test with a revoked token against each protected route.
- **Confidence:** Confirmed by code inspection.

### SEC-05 — Debug builds expose exported control receivers and a token-logging traffic inspector

- **Category:** Security / Debug hygiene
- **Severity:** Medium
- **Priority:** P2
- **Location:** `app/src/debug/AndroidManifest.xml:4-14`; `app/src/main/kotlin/com/littlebridge/nudgey/tools/ChuckerNetworkTooling.kt:10-21`
- **Current behavior:** The debug variant exports `FocusNotificationPreviewReceiver` and `SyncDebugReceiver` without permissions. The debug Chucker inspector intentionally does not redact `Authorization` headers and stores traffic on-device for a week.
- **Expected behavior:** Debug-only controls are present only in internal builds, protected from other apps, and never included in a distributed debug APK.
- **Evidence:** `android:exported="true"` on both receivers; the Chucker comment explicitly says bearer tokens are readable. The current test install is a debug build.
- **Root cause:** Debug conveniences were not isolated from distributable artifacts.
- **Impact:** Any app on the device can send a debug broadcast to trigger sync/auth/data operations while the debug build is installed; tokens may be exposed to a local inspector.
- **Recommended fix:** Gate the receivers behind `android:permission` or a debug build-only package, remove token visibility unless explicitly needed, and never distribute debug builds outside the team.
- **Dependencies:** OPS-02.
- **Effort:** S.
- **Acceptance criteria:** Release APK has no debug receivers; debug receivers require a signature/team permission; Chucker redacts auth headers by default.
- **Verification:** `aapt2 dump xmltree` on debug and release, broadcast from a second app, inspect Chucker.
- **Confidence:** Confirmed.

### SEC-06 — Personal support email remains in a tracked Firebase config and an archived document

- **Category:** Privacy / Configuration
- **Severity:** Medium
- **Priority:** P2
- **Location:** `firebase.json:11`; `docs/archive/tasks/task_7/instruction.md:36`
- **Current behavior:** The tracked root `firebase.json` has `supportEmail: "priyanshupatel007@gmail.com"`; the archived task-7 instruction also contains the personal address. The product’s Privacy Policy and current website use `littlebridge.team@gmail.com`.
- **Expected behavior:** All support/contact surfaces use the team address; personal email is removed from tracked config and release artifacts.
- **Evidence:** `git grep` finds the personal address in `firebase.json:11` and the archived task file. The privacy page and website source use the team address.
- **Root cause:** Earlier personal configuration was not scrubbed when the support email changed.
- **Impact:** Privacy/brand inconsistency; the personal address may be exposed in repository history and generated Firebase config.
- **Recommended fix:** Replace the address, rotate if it was used for public support, and scrub the archived doc or mark it clearly redacted.
- **Dependencies:** SEC-02.
- **Effort:** S.
- **Acceptance criteria:** No personal address in tracked source/config; all support links resolve to the team address.
- **Verification:** `git grep`, Firebase config inspection, link check.
- **Confidence:** Confirmed.

### SEC-07 — On-device auth uses a fast SHA-256 KDF and a fake bearer token

- **Category:** Security / Auth modes
- **Severity:** Medium
- **Priority:** P2
- **Location:** `core/auth/src/commonMain/kotlin/com/littlebridge/nudgey/core/auth/local/PasswordHasher.kt`; `LocalAuthProvider.kt:70-77`
- **Current behavior:** The `on_device` mode hashes passwords with salted SHA-256 (source says “demo-grade”) and creates `accessToken = "local-access-${email}"`; that value is then used by the shared network client as a bearer token.
- **Expected behavior:** Slow KDF (PBKDF2/scrypt/Argon2) with Keystore/Keychain storage, and no fake token sent to remote APIs in offline mode.
- **Evidence:** SHA-256 source comment and `sessionFor` token construction. The network client attaches any nonblank access token to requests.
- **Root cause:** On-device auth is a demo seam, not a production credential system.
- **Impact:** Offline credentials are easier to brute-force if the device is compromised; on-device mode may send an email-derived token to the backend, causing 401 noise and potential PII in debug logs.
- **Recommended fix:** Use a slow KDF and secure storage; bind network behavior to the auth mode and skip remote calls in on-device mode.
- **Dependencies:** SEC-01.
- **Effort:** M.
- **Acceptance criteria:** On-device credentials use a slow KDF; no remote token is sent in offline mode; mode-specific integration test passes.
- **Verification:** KDF unit test, network capture in on-device mode, migration test.
- **Confidence:** Confirmed (mode not active in current provider build).

### SEC-08 — Google sign-in handles cancellation but not other Credential Manager exceptions

- **Category:** Security / Reliability / Auth
- **Severity:** Medium
- **Priority:** P2
- **Location:** `app/src/main/kotlin/com/littlebridge/nudgey/auth/GoogleSignInClient.kt:31-43`
- **Current behavior:** `idToken()` catches only `GetCredentialCancellationException`; any `NoCredentialException`, provider error, or other `GetCredentialException` can propagate. The lint report explicitly flags the missing `NoCredentialException` handling.
- **Expected behavior:** All expected Credential Manager failures are mapped to a typed auth error and shown as a recoverable message.
- **Evidence:** The catch block contains only `GetCredentialCancellationException`; lint reports `CredentialManagerMisuse`.
- **Root cause:** Error mapping was implemented for cancellation only.
- **Impact:** A user with no configured Google account can hit an unhandled exception instead of a useful sign-in error.
- **Recommended fix:** Catch `GetCredentialException`/`NoCredentialException`, map to `AuthError`, and add a UI test for “no credential”.
- **Dependencies:** None.
- **Effort:** S.
- **Acceptance criteria:** No-account and provider-error paths show localized errors; no uncaught exception in logcat.
- **Verification:** Device test on a device/simulator with no Google account; unit test the mapper.
- **Confidence:** Confirmed.

### SEC-09 — Release builds write operational data with raw `println`

- **Category:** Security / Observability
- **Severity:** Medium
- **Priority:** P2
- **Location:** `core/data/src/commonMain/kotlin/com/littlebridge/nudgey/core/data/sync/SyncCoordinator.kt:124,146,152,176,194,234,243,293,300,407`; `app/src/main/kotlin/com/littlebridge/nudgey/push/NudgeyMessagingService.kt:32`; `core/data/.../ActivityContentRepositoryImpl.kt:74`
- **Current behavior:** Sync status, push-token state, session counts, notification totals, and push notification titles are printed to `System.out` in production code. Some messages include backend error text and notification content.
- **Expected behavior:** Structured logging with levels, redaction, and release gating; no user content or token-adjacent data in release logs.
- **Evidence:** Source contains multiple `println` calls in `core:data` and `:app`; the push service logs `title=$title`.
- **Root cause:** Debug print statements were used as tracing and never replaced.
- **Impact:** Logcat/log aggregation can expose usage and notification content; release debugging is unstructured and noisy.
- **Recommended fix:** Replace with a logger facade that is debug-only for verbose logs, redacts content, and routes warnings to Crashlytics/backend telemetry.
- **Dependencies:** OBS-01.
- **Effort:** S.
- **Acceptance criteria:** Release logcat contains no user content, email, token, or sync payload; structured logs are available for operations.
- **Verification:** Release build logcat inspection after a full workflow.
- **Confidence:** Confirmed.

### REL-02 — Focus foreground-service startup can throw an uncaught exception

- **Category:** Reliability / Android platform
- **Severity:** High
- **Priority:** P1
- **Location:** `app/src/main/kotlin/com/littlebridge/nudgey/focus/FocusSessionService.kt:44-45,133-143`; `app/src/main/AndroidManifest.xml:50-55`
- **Current behavior:** `onStartCommand` calls `startForegroundSafely` directly; the helper does not catch `SecurityException`, `ForegroundServiceStartNotAllowedException`, or notification-permission-related failures. `FocusViewModel` catches failures only around `startFocusReminder()`, not around the service’s own start path.
- **Expected behavior:** Foreground-service start failures are caught, mapped to a user-visible error, and never crash the process; the app degrades to an in-app timer.
- **Evidence:** The service starts a special-use FGS from a user action but has no try/catch around `startForeground`/`ServiceCompat.startForeground`. Android 12+ restricts background FGS starts; targetSdk is 37.
- **Root cause:** Foreground-service lifecycle edge cases were not hardened.
- **Impact:** A focus session can crash the app on restrictive devices/background starts, losing perceived reliability at the core moment.
- **Recommended fix:** Wrap start in try/catch, validate notification permission/state first, return a typed failure to the ViewModel, and add a foreground-service instrumentation test.
- **Dependencies:** SEC-02 (notification permission).
- **Effort:** S/M.
- **Acceptance criteria:** Starting focus with denied notifications or from a restricted background path does not crash; a clear fallback message appears.
- **Verification:** Device tests with permission denied and background start restrictions on API 31+.
- **Confidence:** Strongly Suspected (code path confirmed; exact exception depends on OS state).

### REL-03 — Screen wake lock has no timeout and release is not guaranteed

- **Category:** Reliability / Battery / Performance
- **Severity:** High
- **Priority:** P1
- **Location:** `app/src/main/kotlin/com/littlebridge/nudgey/focus/AndroidFocusSystemController.kt:119-127`
- **Current behavior:** A deprecated `SCREEN_BRIGHT_WAKE_LOCK` is acquired without a timeout; if acquisition fails or the composable lifecycle leaves unexpectedly, `release()` may not be reached. Lint reports both `WakelockTimeout` and `Wakelock` warnings.
- **Expected behavior:** Bounded wake-lock usage with guaranteed release in `finally`/lifecycle cleanup, and no silent battery drain after a crash/navigation.
- **Evidence:** `wakeLock.acquire()` has no timeout; reference counting is disabled; release is only in the else branch. Lint `Wakelock` and `WakelockTimeout` warnings in `app/build/reports/lint-results-debug.txt`.
- **Root cause:** Lifecycle cleanup relies on a single code path.
- **Impact:** Battery drain, device heat, and a stuck screen after a focus session if the app is killed or the screen path exits abnormally.
- **Recommended fix:** Use `SCREEN_BRIGHT_WAKE_LOCK` with a bounded timeout equal to the remaining session, acquire/release in a lifecycle-aware wrapper with `try/finally`, and test process death.
- **Dependencies:** REL-02.
- **Effort:** S.
- **Acceptance criteria:** No wake lock survives focus completion/exit/process death; lint warnings resolved; battery test shows no held lock.
- **Verification:** `dumpsys power` before/after sessions, lint, process-death test.
- **Confidence:** Confirmed.

### REL-04 — Timer recovery uses wall-clock time, violating monotonic-timer rules

- **Category:** Correctness / Reliability
- **Severity:** Medium
- **Priority:** P1
- **Location:** `feature/focus/src/commonMain/kotlin/com/littlebridge/nudgey/feature/focus/session/FocusSessionManager.kt:43-49`
- **Current behavior:** While the process is alive, remaining time uses `elapsedRealtimeMillis`; on `restore()` after process death it computes `(endsAtEpochMillis - clock.epochMillis())`. A wall-clock change (manual time change, timezone-independent clock sync, device clock correction) can make a session appear longer/shorter or complete early/late.
- **Expected behavior:** The product rule says monotonic elapsed time must be authoritative; recovery should use persisted monotonic anchors where possible, or clamp/reconcile with a documented policy and tests.
- **Evidence:** `restore()` uses `clock.epochMillis()`; the class KDoc claims wall-clock changes cannot drift. No test was found for wall-clock jumps.
- **Root cause:** Persistence uses wall-clock timestamps because monotonic clocks do not survive reboot.
- **Impact:** Incorrect session duration/completion, potentially corrupt streaks and focus statistics after clock changes.
- **Recommended fix:** Persist both wall-clock and elapsed anchors, detect implausible deltas, clamp to duration, and add tests for forward/backward clock changes and process death.
- **Dependencies:** None.
- **Effort:** M.
- **Acceptance criteria:** Changing the device clock by ±1 hour during a paused session does not change remaining time beyond the documented policy; tests pass.
- **Verification:** Unit tests with fake clocks; device test with manual time change and force-stop.
- **Confidence:** Confirmed by code inspection.

### REL-05 — Break reminders are not rescheduled after reboot and may be delayed

- **Category:** Reliability / Notifications
- **Severity:** Medium
- **Priority:** P2
- **Location:** `app/src/main/kotlin/com/littlebridge/nudgey/focus/AndroidFocusSystemController.kt:132-153`; `app/src/main/AndroidManifest.xml`
- **Current behavior:** `scheduleBreakReminder` uses `AlarmManager.setAndAllowWhileIdle` with an RTC alarm. No boot receiver/reschedule path exists; the alarm may be lost on reboot. `setAndAllowWhileIdle` is not exact and can be delayed.
- **Expected behavior:** Reminders survive reboot or explicitly state they do not; use an exact/flexible policy appropriate to the user promise.
- **Evidence:** No `RECEIVE_BOOT_COMPLETED` receiver or startup reschedule of the break alarm was found in the app manifest/source (the permission appears only via libraries).
- **Root Cause:** Reminder persistence was designed for the current process, not device lifecycle.
- **Impact:** Users miss promised breaks after reboot/Doze; trust in reminders degrades.
- **Recommended fix:** Persist next reminder time, reschedule on boot/app start, use exact alarms only with product justification/permission, and add a boot test.
- **Dependencies:** REL-03.
- **Effort:** M.
- **Acceptance criteria:** A scheduled break survives reboot and fires within the documented window; no permission crash.
- **Verification:** Device reboot test, Doze test.
- **Confidence:** Confirmed by code/absence; runtime delay requires validation.

### REL-06 — Update gate is bypassable offline and relies on versionName/store URL

- **Category:** Reliability / Security / Release
- **Severity:** Medium
- **Priority:** P2
- **Location:** `app/src/main/kotlin/com/littlebridge/nudgey/update/UpdateGate.kt:54,56-59,118-119`; `core/data/src/commonMain/kotlin/com/littlebridge/nudgey/core/data/content/BackendUpdatePolicyRepository.kt:25-34`
- **Current behavior:** `UpdateGate` returns when `policy == null` (offline/failure), so a force-update policy is bypassed on a fresh offline start. Policy is fetched only at startup and not cached. `storeUrl` can be empty, making the update button a no-op. Comparison uses `VERSION_NAME`, not versionCode/semver with build metadata.
- **Expected behavior:** A last-known policy is cached; forced update behavior is explicit offline; store URL has a fallback; version comparison is documented and testable.
- **Evidence:** `val value = policy ?: return`; no policy persistence; button opens `value.storeUrl` directly; compareVersions parses dotted ints from versionName.
- **Root cause:** Task-13 update gate shipped without an offline policy cache.
- **Impact:** Users can avoid mandatory security updates by staying offline; broken store links block upgrades.
- **Recommended fix:** Cache the last validated policy, provide Play Store fallback URL, compare versionCode + versionName, and add tests for offline/corrupt policy.
- **Dependencies:** None.
- **Effort:** M.
- **Acceptance criteria:** A previously fetched force-update policy remains enforced offline; empty store URL falls back safely; version tests pass.
- **Verification:** Unit tests with cached/offline policy; device test in airplane mode.
- **Confidence:** Confirmed.

### REL-07 — Remote flags/content/policy refresh only once at app startup

- **Category:** Reliability / Feature flags
- **Severity:** Medium
- **Priority:** P2
- **Location:** `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt:142-149`
- **Current behavior:** `featureFlags.refresh()`, content refresh, and update-policy refresh run once in `LaunchedEffect(Unit)`. A long-lived app does not pick up a server kill switch, content revision, or update policy until restart.
- **Expected behavior:** Refresh on resume/connectivity or a bounded interval, with cached fallback and no UI jank.
- **Evidence:** One `LaunchedEffect(Unit)` contains all four refreshes; no WorkManager/lifecycle refresh call was found.
- **Root cause:** Refresh was implemented for launch, not a live app.
- **Impact:** Remote kill switches and content changes are unreliable in real time; incident response is delayed.
- **Recommended fix:** Refresh on foreground/resume with a minimum interval, and on network reconnect; keep last-known-good data.
- **Dependencies:** REL-06.
- **Effort:** S/M.
- **Acceptance criteria:** A flag/config change reaches a foregrounded app within the documented interval without restart; no request storm.
- **Verification:** Change a staging flag while app is open; observe within interval; count requests.
- **Confidence:** Confirmed.

### REL-08 — `/v1/healthz` reports database “ok” from configuration, not readiness

- **Category:** Observability / Backend reliability
- **Severity:** Medium
- **Priority:** P2
- **Location:** `backend/src/main/kotlin/com/littlebridge/nudgey/api/Application.kt:99-106`
- **Current behavior:** `healthz` sets `dbState = if (services.database.configured) "ok" else "not_configured"`; it does not ping or check schema readiness. `/v1/readyz` does the real check.
- **Expected behavior:** Liveness and readiness have clear semantics; `healthz` should not claim DB health when the schema is unavailable, or it should be explicitly process-only.
- **Evidence:** Health code uses `configured` only; `Database.ready()` exists but is used only by readiness.
- **Root cause:** Health response semantics were simplified.
- **Impact:** External monitors can report a healthy service while data routes fail.
- **Recommended fix:** Either rename/document `healthz` as process-only or include `schemaReady`/ping; add tests for degraded DB.
- **Dependencies:** OBS-01.
- **Effort:** S.
- **Acceptance criteria:** Health/readiness semantics are documented; a DB outage produces a degraded readiness result and is never reported as fully healthy.
- **Verification:** Stop/pause DB in staging; inspect endpoints.
- **Confidence:** Confirmed.

### REL-09 — Rate limiter is per-instance, in-memory, and never evicts buckets

- **Category:** Security / Scalability
- **Severity:** Medium
- **Priority:** P2
- **Location:** `backend/src/main/kotlin/com/littlebridge/nudgey/api/http/RateLimiter.kt:15-20`
- **Current behavior:** Limits are stored in a process-local `ConcurrentHashMap`; buckets are never removed. A restart resets all limits; multiple instances do not share limits; unique user/bucket keys grow memory indefinitely.
- **Expected behavior:** Shared, bounded rate limiting (Redis/Postgres or edge proxy) with eviction and documented per-IP/per-user policy.
- **Evidence:** Source uses `ConcurrentHashMap` with no eviction; AppServices constructs one limiter per process.
- **Root cause:** Single-instance development assumption.
- **Impact:** Abuse protection is weak under restart/scaling; memory can grow with anonymous account churn.
- **Recommended fix:** Move limits to a shared store or an upstream edge; bound TTL/evict; add IP-level limits for public endpoints and tests.
- **Dependencies:** OPS-03.
- **Effort:** M/L.
- **Acceptance criteria:** Limits survive instance restart if required by policy; multiple instances enforce one limit; memory is bounded under synthetic user churn.
- **Verification:** Load test across two instances; memory profile; restart test.
- **Confidence:** Confirmed.

### REL-10 — Durable export/deletion jobs can remain failed without automatic recovery

- **Category:** Reliability / Data lifecycle
- **Severity:** Medium
- **Priority:** P2
- **Location:** `backend/src/main/kotlin/com/littlebridge/nudgey/api/lifecycle/DeletionService.kt:24-40,74-95,141-160`; `ExportService.kt:26-38,101-125`
- **Current behavior:** Jobs run in-process; `resumePending()` only resumes `purging_db`/`deleting_firebase`; failed jobs require operator attention. Export jobs resume only when status is `queued`. A server restart during a job can leave a failed/expired state with no automatic retry.
- **Expected behavior:** Durable retry with bounded attempts/backoff, idempotent resume, and alerting for terminal failures.
- **Evidence:** Deletion comments say `pending` jobs need the caller’s token and are resumed by the next DELETE; failed jobs are not auto-retried. Export `process` catches and marks failed.
- **Root cause:** Durable jobs were implemented in-process without a worker/retry service.
- **Impact:** Account deletion/export can remain incomplete, creating compliance and user-trust risk.
- **Recommended fix:** Add an outbox/queue worker, retry policy, dead-letter state, operator alerts, and an E2E deletion/export test.
- **Dependencies:** OPS-03; OBS-01.
- **Effort:** L.
- **Acceptance criteria:** A killed server resumes both export and deletion correctly; failed jobs alert; an account deletion reaches `done` with data purged.
- **Verification:** Kill the service mid-job; restart; observe recovery; run E2E deletion/export.
- **Confidence:** Confirmed by code inspection.

### OBS-01 — No backend metrics, tracing, or alerting; telemetry is app-only

- **Category:** Observability / Operations
- **Severity:** High
- **Priority:** P1
- **Location:** `backend/src/main/kotlin/com/littlebridge/nudgey/api/Application.kt:58-66`; repo-wide absence of metrics/alerting config
- **Current behavior:** The backend uses Ktor CallLogging and a `/healthz`/`/readyz` endpoint. There are no Prometheus/OpenTelemetry metrics, request tracing, error-rate dashboards, latency percentiles, or alert routes. App Crashlytics/Analytics are not tied to backend SLOs.
- **Expected behavior:** Golden signals (latency, traffic, errors, saturation), structured request IDs, alerting thresholds, and a runbook for backend incidents.
- **Evidence:** Only `CallLogging` and logs were found; no metrics library/exporters or alert config in `backend/`.
- **Root cause:** Observability was deferred beyond launch readiness.
- **Impact:** Outages, sync failures, and database degradation are discovered by users, not operators.
- **Recommended fix:** Add OpenTelemetry/metrics, structured JSON logs with redaction, dashboards/alerts for readiness/error/latency/queue/database, and an on-call runbook.
- **Dependencies:** OPS-03.
- **Effort:** M/L.
- **Acceptance criteria:** Dashboards show traffic/error/latency/saturation; a staged failure alerts within the target window; logs carry request IDs.
- **Verification:** Inject 5xx/latency/db failure in staging; confirm alerts.
- **Confidence:** Confirmed.

### TEST-01 — No UI, instrumentation, screenshot, or end-to-end tests

- **Category:** Testing / Release confidence
- **Severity:** High
- **Priority:** P1
- **Location:** Repository test tree; `app/src/androidTest` absent; only host tests under `src/commonTest`/`src/androidHostTest`
- **Current behavior:** Automated coverage is host unit/integration-style only: 72 Android host tests and 5 backend integration tests. There are no Compose UI tests, screenshot tests, instrumentation tests, or device E2E tests for onboarding, focus, activities, sync, notifications, auth, or theme switching.
- **Expected behavior:** Critical user journeys have automated UI/E2E coverage on at least one API level, with screenshot/regression checks for themes.
- **Evidence:** `find app core feature -path '*/src/androidTest/*'` returned no tests. Theme/manual device smoke was performed, but only one device and one session.
- **Root cause:** Test investment focused on domain correctness and not UI/release flows.
- **Impact:** Regressions in navigation, permissions, notifications, and themes can reach release undetected.
- **Recommended fix:** Add Compose UI tests for launch/onboarding/focus/activities/theme/system bars, instrumentation tests for permissions/notifications, and a device matrix in CI.
- **Dependencies:** OPS-01.
- **Effort:** L.
- **Acceptance criteria:** CI runs critical-flow UI/E2E tests on API 29/33/36; a deliberate navigation regression fails the suite.
- **Verification:** Run the suite on emulator/device; introduce a temporary regression.
- **Confidence:** Confirmed.

### TEST-02 — No coverage, performance, load, security, or migration gates

- **Category:** Testing / Performance / Security
- **Severity:** High
- **Priority:** P1
- **Location:** `build.gradle.kts`, `settings.gradle.kts`, `app/build.gradle.kts`, `.github/workflows/ci.yml`
- **Current behavior:** No Kover/Jacoco coverage threshold, no Macrobenchmark/baseline profile gate, no backend load test, no dependency/security scan, no migration test gate beyond the backend integration suite.
- **Expected behavior:** Coverage floor, startup/jank/frame budgets, API load/soak tests, dependency scanning, secret scanning, and migration verification in CI.
- **Evidence:** No coverage/benchmark/security plugins are configured; CI has no such steps; release build generated baseline profiles but no macrobenchmark verification.
- **Root cause:** Quality investment stopped at unit tests and one manual Lighthouse pass.
- **Impact:** Performance regressions, dependency vulnerabilities, and migration failures are invisible until production.
- **Recommended fix:** Add Kover thresholds, Macrobenchmark, k6/Gatling backend load tests, dependency/secret scanning, and migration tests; publish reports.
- **Dependencies:** OPS-01.
- **Effort:** L.
- **Acceptance criteria:** PRs fail on coverage drop/performance budget/security advisory; a load test meets documented p95 goals.
- **Verification:** CI on a failing/regressed branch; staging load test.
- **Confidence:** Confirmed.

### TEST-03 — Lint reports 80 warnings, including accessibility and resource issues

- **Category:** Quality / Accessibility
- **Severity:** Medium
- **Priority:** P2
- **Location:** `app/build/reports/lint-results-debug.xml`; representative source locations
- **Current behavior:** `:app:lintDebug` passes with 80 warnings and 0 errors. Notable warnings: `WakelockTimeout`/`Wakelock` (`AndroidFocusSystemController.kt`), missing `NoCredentialException` (`GoogleSignInClient.kt`), small notification text 9.5–10sp (`notification_focus_*.xml`), RTL padding asymmetry, launcher icon shape/round-icon duplication, missing Spanish plural `many`, debug exported receivers, and unused/legacy resources.
- **Expected behavior:** Lint warnings triaged to zero or an explicit baseline; accessibility and RTL issues fixed.
- **Evidence:** Lint report counts 80 warnings, 0 errors; specific IDs/lines in the report.
- **Root cause:** Lint is not enforced in CI and warnings accumulated.
- **Impact:** Accessibility and notification polish issues ship; some warnings mask real reliability defects (wakelock/credential).
- **Recommended fix:** Fix high-signal warnings, set a warning baseline for the rest, and fail CI on new warnings.
- **Dependencies:** OPS-01.
- **Effort:** M.
- **Acceptance criteria:** No P1 lint warnings; baseline documented; CI fails on new warnings.
- **Verification:** Re-run lint and compare baseline.
- **Confidence:** Confirmed.

### TEST-04 — Bleeding-edge AGP/compileSdk toolchain increases release risk

- **Category:** Build / Maintainability
- **Severity:** Medium
- **Priority:** P2
- **Location:** `gradle/libs.versions.toml:2`; `app/build.gradle.kts:32-39`; `gradle/wrapper/gradle-wrapper.properties`
- **Current behavior:** AGP `9.6.0-alpha01`, Gradle 9.6.0, compile/target SDK 37. Lint reports newer Gradle/AGP patch versions and several outdated dependencies.
- **Expected behavior:** Stable AGP/Gradle/toolchain pinned for release, with deliberate upgrades and compatibility testing.
- **Evidence:** Version catalog and lint `AndroidGradlePluginVersion` warnings.
- **Root cause:** The project uses current alpha tooling to access new APIs.
- **Impact:** Build instability, plugin incompatibility, and support risk near release.
- **Recommended fix:** Pin a stable AGP/Gradle combination, run a clean build/test matrix, and document upgrade policy.
- **Dependencies:** OPS-01.
- **Effort:** M.
- **Acceptance criteria:** Release builds reproducibly with a stable toolchain; no alpha warnings in the release gate.
- **Verification:** Clean build and release test on a clean machine.
- **Confidence:** Confirmed.

### UX-01 — No adaptive/tablet/foldable layout or reduced-motion verification

- **Category:** UI/UX / Accessibility
- **Severity:** Medium
- **Priority:** P2
- **Location:** `app/src/main/kotlin/com/littlebridge/nudgey/NudgeyApp.kt` (fixed phone composition); feature screens; no `WindowSizeClass` usage found
- **Current behavior:** UI is a single responsive phone composition. On the 800×1340 tablet, the app runs but does not use an adaptive two-pane/large-screen layout. Infinite animations exist in Home/Focus/bottom nav/loaders; no explicit reduced-motion or animator-scale verification was found.
- **Expected behavior:** Window-size-class layouts for tablet/foldable, plus reduced-motion behavior and font-scale review.
- **Evidence:** No `WindowSizeClass`/adaptive layout references; screenshots from the tablet show phone-shaped content. Infinite transitions are present in `HomeFocusEffects.kt`, `FocusScreen.kt`, and `NudgeyBottomNavigationBar.kt`.
- **Root cause:** Product was designed Android-first for phone dimensions.
- **Impact:** Poor large-screen usability; accessibility users may not get a reduced-motion experience.
- **Recommended fix:** Add adaptive navigation/layouts, test at 320/600/840+ widths, respect `MotionDurationScale`/reduce-motion, and add screenshot/a11y tests.
- **Dependencies:** TEST-01.
- **Effort:** M.
- **Acceptance criteria:** Tablet layout uses space intentionally; reduced-motion mode disables/shortens infinite effects; 320dp remains usable.
- **Verification:** Tablet/foldable/emulator screenshots, TalkBack/font-scale pass, reduced-motion test.
- **Confidence:** Confirmed by code/device observation.

### FEAT-01 — iOS has shared targets but no runnable app or notification bridge

- **Category:** Missing feature / Platform
- **Severity:** High
- **Priority:** P1 if iOS is part of launch; otherwise P2
- **Location:** `core/notification/src/iosMain/kotlin/com/littlebridge/nudgey/core/notification/IosNotificationService.kt`; no `iosApp` target in repo
- **Current behavior:** `IosNotificationService` has no-op `ensureChannel`, `notify`, and `areNotificationsEnabled = false`; there is no runnable iOS app shell. Shared targets compile conceptually, but no iOS UI/notification permission path exists.
- **Expected behavior:** If iOS is a supported product, ship an app shell with notification permission, deep links, and store configuration; otherwise remove iOS from launch claims.
- **Evidence:** The iOS service is explicitly a stub; docs/README describe Android as the runnable target.
- **Root cause:** iOS was treated as shared-code-only during this phase.
- **Impact:** The product cannot be presented as cross-platform; iOS users cannot use it.
- **Recommended fix:** Build the iOS shell or explicitly scope the release to Android in product/store copy.
- **Dependencies:** None.
- **Effort:** XL.
- **Acceptance criteria:** A runnable iOS app handles auth, notifications, themes, and deep links; or product docs/store listing explicitly say Android-only.
- **Verification:** Xcode build, device smoke, notification permission test.
- **Confidence:** Confirmed.

### FEAT-02 — Onboarding goal selection and a Today experience are absent

- **Category:** Missing feature
- **Severity:** Medium
- **Priority:** P2
- **Location:** `app/src/main/kotlin/com/littlebridge/nudgey/ValuePropositionScreen.kt`; `docs/Nudgey_Documentation_Pack/01_PRODUCT/PRD.md`; `docs/STATUS.md`
- **Current behavior:** Onboarding is a three-page value-proposition carousel with a CTA; there is no goal selection, routine setup, or separate Today destination. Home/Missions cover part of the intended daily loop.
- **Expected behavior:** If goal/Today remains in the product promise, implement it; otherwise remove those commitments from docs and store copy.
- **Evidence:** `ValuePropositionScreen` contains only pager pages and CTA; PRD marks goal/Today as partial/planned.
- **Root cause:** Product scope was reduced during implementation; docs were not fully aligned.
- **Impact:** User activation/personalization promise is incomplete; docs may overclaim.
- **Recommended fix:** Implement a short goal step and Today surface, or formally de-scope and update PRD/roadmap/store copy.
- **Dependencies:** None.
- **Effort:** M (goal) / L (Today).
- **Acceptance criteria:** Either a goal is persisted and used by Home/Missions, or docs/store listing no longer promise it.
- **Verification:** Onboarding/restart test; docs review.
- **Confidence:** Confirmed.

### FEAT-03 — Activity completions are not integrated into focus stats, Missions, or Progress

- **Category:** Missing integration / Product correctness
- **Severity:** Medium
- **Priority:** P2
- **Location:** `core/database/.../Focus.sq` vs `.../Activities.sq`; `FocusStatsCalculator`; `ActivitySessionManager`; `docs/STATUS.md`
- **Current behavior:** Focus and activity sessions are stored in separate tables and surfaced separately. Activity completion contributes to an activity streak but not focus time, focus sessions, Missions, or the main Progress metrics.
- **Expected behavior:** Either a documented separation with clearly labeled metrics, or a unified “intentional time” model that updates all relevant surfaces.
- **Evidence:** Separate SQL tables and separate stats paths; the status docs explicitly list this as an open product decision.
- **Root cause:** Activity work and focus metrics evolved independently.
- **Impact:** Users may not understand why completing a mindful activity does not count toward visible progress/missions.
- **Recommended fix:** Decide the product rule; if unified, add an activity-to-progress projection and idempotent sync; if separate, label the UI and docs clearly.
- **Dependencies:** None.
- **Effort:** M.
- **Acceptance criteria:** Every metric’s scope is explicit in UI and docs; if unified, activity completion updates the chosen metrics exactly once.
- **Verification:** Product acceptance test with one focus and one activity completion.
- **Confidence:** Confirmed.

### FEAT-04 — Production notification coverage is limited to focus/activity completion and server announcements

- **Category:** Missing feature / Notifications
- **Severity:** Medium
- **Priority:** P2
- **Location:** `feature/focus/.../FocusViewModel.kt:599`; `feature/activities/.../ActivitySessionViewModel.kt:181`; `core/data/.../SyncCoordinator.kt:390`; notification event code search
- **Current behavior:** Local history writes are tied to focus completion, activity completion, and synced announcements. General reminder/scheduling events, milestone notifications, and other product events are not generated.
- **Expected behavior:** A documented event matrix and coverage for every promised notification type, or explicit scope reduction.
- **Evidence:** Code search shows only those `notificationHistory.add` sites; docs/STATUS lists limited event coverage.
- **Root cause:** Notification center shipped before the full event taxonomy.
- **Impact:** The notification feature can look empty or under-deliver relative to product promises.
- **Recommended fix:** Define the event matrix, implement missing generators, and add tests for deduplication/read state.
- **Dependencies:** FEAT-05.
- **Effort:** M.
- **Acceptance criteria:** Every promised notification type produces exactly one history record and the expected tray behavior.
- **Verification:** Event matrix E2E test.
- **Confidence:** Confirmed by code inspection.

### FEAT-05 — Server-side FCM delivery is not fully operational

- **Category:** Missing feature / Notifications / Operations
- **Severity:** High
- **Priority:** P2
- **Location:** `backend/src/main/kotlin/com/littlebridge/nudgey/api/notifications/NotificationRoutes.kt:38-39`; `PushSender.kt:20-24`; `backend/README.md`
- **Current behavior:** `POST /v1/notifications/test` is dev-only and returns 403 in production. FCM delivery requires `FIREBASE_SERVICE_ACCOUNT_JSON`; without it, push sends return 503. The current production service’s push readiness is not exposed by `/v1/readyz`.
- **Expected behavior:** Configure service-account credentials, expose push readiness, verify delivery to a real device, and provide an ops runbook.
- **Evidence:** Live test route returned 403; source gates FCM on service-account config; README documents the dependency.
- **Root cause:** Push credentials were not part of the production readiness gate.
- **Impact:** Remote announcements/reminders may not reach devices; the notification selling point is incomplete.
- **Recommended fix:** Add the Render secret, verify FCM on a physical device, include push health in readiness/alerting, and document token/subject handling.
- **Dependencies:** OPS-03; SEC-06.
- **Effort:** M (plus ops).
- **Acceptance criteria:** A production test announcement reaches a registered device; readiness reports push configuration; no service-account secrets in repo.
- **Verification:** Live device delivery test, readiness check, secret scan.
- **Confidence:** Confirmed for route gating; push credential state requires Render console validation.

### ARCH-01 — Dead sample Post/HomeViewModel pipeline remains wired into DI

- **Category:** Technical debt / Architecture
- **Severity:** Low
- **Priority:** P3
- **Location:** `core/network/src/commonMain/.../NetworkModule.kt:19`; `core/data/.../PostRepositoryImpl.kt`; `feature/home/.../HomeViewModel.kt`; `HomeModule.kt`
- **Current behavior:** A legacy `PostApi` (base URL + `/posts`), SQLDelight `post` table, repository/usecase, and `HomeViewModel` remain registered in Koin, but no production screen references `HomeViewModel`. It is dead code with a network path that does not match the Nudgey backend.
- **Expected behavior:** Remove the sample pipeline or isolate it in test fixtures.
- **Evidence:** `HomeViewModel` only referenced by its own DI module; `PostApi` is bound in `NetworkModule`; no screen uses it.
- **Root cause:** Sample template code was not removed after the real Home landed.
- **Impact:** Confusion, unused dependencies/tests, and a misleading network surface.
- **Recommended fix:** Delete the dead pipeline and its test, or move it to a test source set.
- **Dependencies:** None.
- **Effort:** S.
- **Acceptance criteria:** No production DI binding or screen references the sample Post pipeline; tests still pass.
- **Verification:** `grep` for references, full test suite.
- **Confidence:** Confirmed.

### WEB-02 — Website security headers lack CSP/HSTS in repository configuration

- **Category:** Security / Web
- **Severity:** Medium
- **Priority:** P2
- **Location:** `website/firebase.json:8-20`
- **Current behavior:** Headers include `X-Content-Type-Options`, `X-Frame-Options`, `Referrer-Policy`, and `Permissions-Policy`, but no `Content-Security-Policy` or explicit `Strict-Transport-Security` header. Firebase Hosting may add HSTS at the edge, but it is not in repo configuration.
- **Expected behavior:** Explicit CSP (or documented framework-generated policy) and HSTS verified at the edge; no unsafe inline script expansion.
- **Evidence:** Header config has no CSP/HSTS entries. The site uses inline theme/bootstrap scripts and Next.js runtime scripts, so a CSP requires nonces/hashes or a documented exception.
- **Root cause:** Hosting headers were added for basic security but not a full web hardening pass.
- **Impact:** XSS/phishing/mixed-content defense-in-depth is weaker; HSTS behavior depends on host defaults.
- **Recommended fix:** Add a tested CSP compatible with Next static export, verify HSTS at the edge, and add a header regression test.
- **Dependencies:** WEB-01.
- **Effort:** M.
- **Acceptance criteria:** Production responses include the intended CSP/HSTS; site and theme switching still work; a header test fails on regression.
- **Verification:** `curl -I`, browser console/CSP report, QA suite.
- **Confidence:** Confirmed for missing repo config; HSTS edge behavior requires validation.

### WEB-03 — Website exposes four themes while the app ships five

- **Category:** Product consistency / UX
- **Severity:** Low
- **Priority:** P3
- **Location:** `website/src/lib/app-theme.ts`; `website/README.md:84-86`; `docs/STATUS.md`
- **Current behavior:** The app ships System, Forest, Ocean, White, and Dark; the website exposes System, Forest, White, and Dark. Ocean screenshots are not captured/added.
- **Expected behavior:** Website and app theme sets match if the site is the theme showcase.
- **Evidence:** App Appearance dialog and `ThemeId.kt` include Ocean; website theme choices omit it; website README documents the gap.
- **Root cause:** Ocean was added to the app after the website theme pass.
- **Impact:** Users cannot experience the newest theme on the marketing site; the “match the app” claim is incomplete.
- **Recommended fix:** Capture Ocean screens at 1080×2400, add Ocean to website tokens/screenshots, and verify System/Ocean/White/Dark.
- **Dependencies:** Ocean art/screenshot capture.
- **Effort:** M.
- **Acceptance criteria:** Website theme switcher lists System/Forest/Ocean/White/Dark and every phone screenshot matches; axe/Lighthouse remain green.
- **Verification:** Theme path checks, screenshot dimensions, Lighthouse.
- **Confidence:** Confirmed.

### WEB-04 — Marketing website source is not under version control

- **Category:** Deployment / Reproducibility
- **Severity:** High
- **Priority:** P1
- **Location:** repository root; `website/` (untracked)
- **Current behavior:** The entire Next.js website — source, public assets, QA scripts, and configuration — exists only as untracked files in the working directory. `git status --short -- website` returns `?? website/`, and no branch or remote contains a `website/` tree.
- **Expected behavior:** Website source is tracked, reviewed through pull requests, and deployable from a clean clone or CI runner.
- **Evidence:** `git status --short -- website` → `?? website/`; `git ls-tree -d --name-only main website`, `origin/main`, and `fixes/2026-11-04` all return no entry; `git check-ignore -v website/package.json` reports it is not ignored.
- **Root cause:** The website was developed alongside the app but never added to Git.
- **Impact:** No history, code review, or rollback for the live marketing site; losing the machine loses the site; CI cannot build it; the deployed site cannot be reproduced from the repository.
- **Recommended fix:** Add `website/` to version control with `node_modules/`, `.next/`, and `out/` excluded, commit a baseline, and deploy only from a clean checkout or CI job.
- **Dependencies:** OPS-01.
- **Effort:** S.
- **Acceptance criteria:** A clean clone contains the website source; `npm ci && npm run build` succeeds from that clone; deployment runs from CI or a clean checkout.
- **Verification:** Fresh clone into a temporary directory, build, compare output with the live deployment.
- **Confidence:** Confirmed.

---

## 5. Missing Features and Implementation Gaps

### 5.1 Actual incomplete functionality

| Gap | Status | Evidence | Release impact |
|---|---|---|---|
| iOS app shell and notification bridge | Missing | `IosNotificationService` no-op; no `iosApp` | Cross-platform claim false |
| Server-side FCM delivery | Partial | Service account required; test route dev-only | Push announcements not dependable |
| Onboarding goal selection / Today | Missing/partial | Carousel only; no goal route | Activation/personalization promise incomplete |
| Usage Access insights | Missing | No usage permission flow in current app | Optional insight promise incomplete |
| Full notification event coverage | Partial | Only focus/activity completions + synced announcements | Notification center can under-deliver |
| Activity-to-focus metric integration | Undecided | Separate tables/stats | User confusion about progress |
| Premium/backgrounds/widgets/cloud backup | Not implemented | Surfaces hidden/absent | Optional/future; not release blockers unless promised |
| HTTPS App Links/share links | Partial | Custom `nudgey://` only; limited allowlist | Growth/share flows incomplete |

These are **not all defects**. Some are deliberate scope choices. The product/store copy must not promise them until shipped.

### 5.2 Optional/future features (not blockers)

- Premium entitlements
- Backgrounds and widgets
- Cloud backup/restore (local export/delete exists)
- Music feature
- Usage Access insights and interruption experiments
- Full iOS parity
- Ocean theme on the website

### 5.3 Documentation mismatch risk

Product docs were recently updated to distinguish implemented/partial/planned work, but the PRD still contains goal/Today requirements and optional premium items. Keep the status table synchronized with `docs/STATUS.md`; do not treat the PRD as a shipped-feature list.

---

## 6. Security and Data Integrity Assessment

### Positive controls found

- HTTPS-only network security config; cleartext traffic disabled (`network_security_config.xml`).
- Backup disabled (`android:allowBackup="false"`) and auth/session preferences excluded from backup/transfer rules.
- No production release keystore or `google-services.json` tracked; `app/google-services.json` is ignored.
- Backend verifies Firebase ID tokens and currently rejects `dev:` tokens in production (verified).
- Backend uses parameterized SQL in inspected repositories; no obvious SQL injection from string concatenation was found.
- Sync has operation-level idempotency, schema-version rejection, payload limits, and transactional application.
- Account export/delete routes use revocation checks and rate limits.
- No social feed or public leaderboard; local-first core.

### Required controls before release

1. Encrypt session tokens at rest and use Keystore/Keychain.
2. Add an analytics consent gate and remove advertising-ID permissions unless explicitly required.
3. Fail closed if `AUTH_DEV_MODE=true` in production.
4. Check token revocation on sensitive writes and account data.
5. Replace the in-memory rate limiter with a bounded/shared service or edge protection.
6. Remove the personal support email from tracked config/archive.
7. Ensure debug builds never point at production or ship debug receivers/inspectors.
8. Add a CSP/HSTS verification pass for the website and upgrade Next.js.
9. Revalidate Play Data Safety and privacy policy against the final release manifest.

**Data integrity:** The local SQLDelight migrations and backend transaction/idempotency design are generally sound. The main integrity risks are timer wall-clock recovery, deletion/export background-job failure, and the split activity/focus accounting model.

---

## 7. Performance and Scalability Assessment

### Android

- Release APK is **63 MB** (debug 141 MB); no AAB was produced in the audit because release signing is absent. Language splitting is disabled to support in-app language switching, which increases size.
- Cold launch on the SM-X115 took ~2.0 s including a fixed **1.4 s** splash (`SPLASH_DURATION_MS = 1_400`). The splash adds perceived startup latency regardless of auth/content readiness.
- The focus foreground service updates its notification every **1 second** while running (`FocusSessionService.ACTIVE_REFRESH_MILLIS`), and every 2 s while paused. This is functional but battery/CPU-heavy for long sessions.
- No Macrobenchmark, frame-jank, startup, memory, or battery benchmark exists in the repository.
- Infinite animations exist in Home, Focus, bottom navigation, and loaders; no reduced-motion/perf budget gate is configured.

### Backend

- Single Render free instance; no load test, no autoscaling evidence, no latency SLO. Free-tier cold starts are a known operational risk.
- `/v1/content/*` queries the database per request; no ETag/If-None-Match in the app repository (the API supports an ETag but the client does not send/store it) and no response caching evidence.
- Rate limiting is process-local and unbounded (REL-09).
- Sync batches are capped at 512 KB/100 operations; good.
- DB indexes exist on sessions, feed, claims, devices, and export jobs; good baseline.
- No metrics/tracing/alerting means scalability is unmeasured, not proven.

### Website

- Live Lighthouse: **97 Performance / 100 Accessibility / 100 Best Practices / 100 SEO**, CLS 0. This is a strong result.
- Static export is simple and cacheable, but `images.unoptimized` means no responsive image optimization at build time; asset size and number of phone screenshots should be budgeted.
- Next.js security advisory/build gate is the immediate web release risk (WEB-01).
- No automated performance budget or CI check exists; Lighthouse was run manually.

**Performance budgets to add:** cold start p95 < 2.5 s without artificial splash, frame jank < 1% on core screens, focus-service CPU/battery budget, API p95 latency and error rate, web LCP < 2.5 s and CLS < 0.1.

---

## 8. Technical Debt and Maintainability

- **Dead sample pipeline:** `PostApi`, `PostRepository`, `HomeViewModel`, and the `post` SQL table remain wired but unused; `PostApi` calls `/posts` on the Nudgey base URL. (ARCH-01)
- **Two content repositories:** Activities and static content (missions/quotes) maintain separate caches and refresh paths; a single revisioned content cache would reduce duplicate GETs and drift.
- **Server content localization:** Announcement sync reads `copy["en"]` only; fallback/localized payload behavior needs explicit policy.
- **Duplicate/legacy notification channel:** `sample_general` is still the channel ID in `AndroidNotificationService` and the manifest metadata; rename/migrate before store release.
- **Legacy no-op system-bar composable:** `FocusSystemBars` is kept as an empty composable; delete call sites.
- **Debug code in production source:** `StubAuthProvider` and sample Home demo actions remain in main source; move to test/debug source sets where possible.
- **Raw print logging:** `println` statements in production modules (SEC-09) should be replaced by a logger facade.
- **Bleeding-edge toolchain:** AGP alpha, SDK 37, Kotlin 2.4.21; lock-step upgrades are required.
- **Documentation drift:** The docs were updated during this audit, but product claims still need a status owner; the archived task records are historical and must not be used as current specs.
- **No dependency automation:** Lint reports many outdated dependencies; no Renovate/Dependabot configuration was found.

---

## 9. Testing and Coverage Gaps

### What exists

- **72 Android host tests** across auth, data, navigation, feature flags, localization, designsystem, activities, focus, and notifications.
- **5 backend integration tests** with embedded PostgreSQL covering migrations/content, auth serialization/sync, content revisions, notifications/internal jobs, and account deletion.
- **One app unit test** (`ExampleUnitTest`).
- Manual website QA scripts and a live Lighthouse pass.

### What is missing

- Compose UI tests for navigation, onboarding, theme switching, dialogs, and form validation.
- Instrumentation tests for notification permission, foreground service, DND, alarms, and deep links.
- Screenshot tests across Forest/Ocean/White/Dark and font scales.
- End-to-end sync tests between a real/emulated app and a staging backend.
- Backend load/soak tests, concurrency/race tests beyond the current integration flow, and security tests.
- Migration/upgrade tests from the previous released schema.
- Coverage reporting and thresholds.
- A CI gate that actually runs the full suite on PRs.
- Website automated tests; package scripts contain no `test` command.

**Release confidence:** Unit/host coverage is a good foundation, but the absence of UI/E2E/performance/security gates means the release cannot be approved on test evidence alone.

---

## 10. Production Release Blockers

| ID | Blocker | Why it blocks release |
|---|---|---|
| REL-01 | Unsigned release artifact / no signing/versioning | Cannot ship to Play or produce a trusted update |
| OPS-01 | CI disabled/incomplete | No enforced regression or release gate |
| OPS-02 | Debug builds share production backend/Firebase | Production data/analytics pollution and live-token exposure |
| SEC-01 | Plaintext auth tokens | Bearer credentials unprotected at rest |
| SEC-02 | No analytics consent + ad-ID permissions | Privacy/compliance exposure and Data Safety mismatch |
| REL-02 | Uncaught foreground-service start | Core focus flow can crash under Android restrictions |
| REL-03 | Unbounded/leaked screen wake lock | Battery drain and stuck-screen reliability risk |
| OPS-03 | No staging/backups/rollback | No safe production operations or recovery |
| WEB-01 | Next.js security advisory/build gate | Website deploy can fail on a clean build; known vulnerability |
| WEB-04 | Website source is untracked | No review, reproducibility, or rollback for the live marketing site |
| TEST-01 | No UI/E2E/instrumentation tests | Critical journeys have no release regression gate |

**Conditional release position:** The above must be closed for a public release. A private dogfood build can proceed only if it is clearly labeled, uses a separate environment, and excludes production account data.

---

## 11. Prioritized Remediation Roadmap

### Phase 0 — Release blockers

**Prerequisites:** release signing access, staging project, CI budget/runner, security review owner.

**Order:**
1. REL-01 — release signing, AAB, versioning.
2. OPS-02 — staging/prod separation; disable production from debug.
3. OPS-01 — restore CI and block merges on app/backend/web checks.
4. SEC-01 — encrypted token storage.
5. SEC-02 — analytics consent and ad-ID decision.
6. REL-02/REL-03 — foreground-service and wake-lock hardening.
7. OPS-03 — staging, backups, restore/rollback drill.
8. WEB-01 — upgrade Next.js and verify the web deploy.
9. TEST-01 — critical-flow UI/E2E tests.

**Deliverables:** signed AAB, staging environment, green required checks, encrypted auth storage, consent screen, hardened focus service, web upgrade, and a tested restore/rollback.

**Exit criteria:** All Phase 0 IDs closed with verification evidence; a release candidate can be built and installed from the protected pipeline; no P0/P1 security issues remain.

### Phase 1 — Core stability and correctness

1. REL-04 — monotonic timer recovery and clock-jump tests.
2. SEC-04 — revocation policy on sensitive routes.
3. REL-09 — bounded/shared rate limiting.
4. REL-06/REL-07 — cached update policy and foreground refresh.
5. REL-08 — health/readiness semantics.
6. REL-10 — durable export/deletion retries and alerts.
7. SEC-06/SEC-07/SEC-08/SEC-09 — PII scrub, KDF, Google error handling, structured logging.
8. TEST-03 — fix high-signal lint/accessibility warnings.

**Exit criteria:** No data-loss/clock-drift/security bypass on the core path; lint baseline clean; backend failure modes observable.

### Phase 2 — Production hardening

1. OBS-01 — metrics, tracing, dashboards, alerting, on-call runbook.
2. OPS-03 — HA/scaling decision; move off free tier if public.
3. FEAT-05 — FCM service account and production delivery test.
4. WEB-02 — CSP/HSTS and header regression tests.
5. UX-01 — adaptive/tablet/foldable and reduced-motion pass.
6. TEST-02 — coverage/performance/load/security gates.
7. TEST-04 — stable AGP/Gradle upgrade.
8. FEAT-04 — notification event matrix.

**Exit criteria:** SLOs met in staging under load; alerts fire on injected failures; web headers verified; accessible layouts verified on tablet and 320 dp.

### Phase 3 — Quality and scalability

1. ARCH-01 — remove dead sample code.
2. Consolidate content repositories and caching.
3. Migrate/rename notification channel (`sample_general`).
4. Release-size and asset-budget work (AAB, language/resource split policy, WebP/art budget).
5. Multi-instance rate limiting/edge protection and database scaling plan.
6. Remove legacy no-op/debug-only code from main source sets.
7. Expand UI/screenshot/migration tests.

**Exit criteria:** Maintainability and scale debt reduced; no dead sample network path; repeatable load tests.

### Phase 4 — Optional enhancements

- Premium/backgrounds/widgets/cloud backup.
- Full iOS parity.
- Ocean theme on the website.
- Music feature, richer notification actions, content admin tooling.

These should not block release.

---

## 12. Production Readiness Checklist

### Development and build

- [x] Debug build succeeds.
- [x] Release build succeeds.
- [ ] Release artifact is signed.
- [ ] VersionCode/versionName policy automated.
- [ ] Debug/release environments are isolated.
- [x] KMP module graph compiles.
- [ ] Website source is tracked in Git.
- [ ] Stable AGP/Gradle/toolchain pinned.

### Testing

- [x] 72 Android host tests pass.
- [x] 5 backend integration tests pass.
- [x] App unit test passes.
- [ ] Compose UI tests exist.
- [ ] Instrumentation/E2E tests exist.
- [ ] Screenshot tests exist for all themes.
- [ ] Coverage thresholds exist.
- [ ] Load/soak tests exist.
- [ ] Security/dependency scans exist.
- [x] Website lint passes.
- [ ] Website build is deterministic (first build currently aborts on security gate).
- [ ] Website automated test suite exists.
- [ ] CI runs app/backend/web checks on PRs.

### Security and privacy

- [ ] Auth tokens encrypted at rest.
- [ ] Analytics consent gate exists.
- [ ] Advertising-ID permissions removed or justified.
- [ ] Dev auth fails closed in production.
- [ ] Revocation checks cover sensitive routes.
- [ ] Rate limiting is shared/bounded.
- [ ] Personal email removed from tracked config/archive.
- [ ] Debug receivers/inspector excluded from distributed builds.
- [x] HTTPS-only network config.
- [x] OS backup disabled/excluded for auth data.
- [ ] Website CSP/HSTS verified.
- [ ] Play Data Safety/privacy policy match final binary.

### Reliability and operations

- [ ] Staging environment exists.
- [ ] Backups and restore drill pass.
- [ ] Rollback runbook tested.
- [ ] Backend metrics/tracing/alerting exist.
- [ ] Export/deletion jobs retry and alert.
- [ ] Break reminders survive reboot.
- [ ] Timer clock-jump behavior verified.
- [ ] Foreground-service/wake-lock failure paths verified.
- [ ] FCM production delivery verified.
- [ ] On-call/runbook ownership assigned.

### UX and accessibility

- [x] Five themes work on device.
- [x] System follows OS light/dark.
- [x] Core phone flows pass device smoke.
- [ ] Tablet/foldable layout reviewed.
- [ ] Reduced-motion behavior verified.
- [ ] TalkBack/font-scale/RTL pass complete.
- [ ] Notification typography/RTL warnings resolved.
- [ ] Website and app theme sets match.

### Release decision

- [ ] All Phase 0 blockers closed.
- [x] Release candidate signed, uploaded, and live on Play (`1.0.0`, code 3, tag `v1.0.0`).
- [ ] Crash-free/ANR and backend SLO review complete.
- [ ] Go/no-go sign-off recorded.

---

## 13. Caveats, Assumptions, and Unknowns

1. **Dirty working tree:** the audit ran against commit `0173110` plus substantial uncommitted app, theme, documentation, and website changes. Results reflect the working tree, not a clean release commit.
2. **No production Firebase user test:** authenticated sync/export/deletion were validated by the backend integration suite and code inspection, not with a real Firebase user on the production service. The device was in guest mode.
3. **FCM credentials unknown:** Render environment secrets and Firebase service-account status were not accessible; `/v1/notifications/test` is dev-only in production. Server push is therefore **partial/unverified**.
4. **No Xcode/iOS run:** iOS is shared-target only; no Xcode build or device test was possible.
5. **No load/soak/security testing:** results describe code/config and small integration tests, not production-scale behavior.
6. **Device coverage:** one Samsung SM-X115 (Android 16/API 36); earlier captures used an LG Wing (Android 13). API 29/30, low-memory, and OEM battery-kill behavior were not tested.
7. **Website:** build was run locally; deployment was not attempted. First build aborted on the Next security gate, retry succeeded. HSTS behavior at the Firebase edge was not verified.
8. **No Play/Render console access:** Play signing, Data Safety, FGS declaration, backup policy, and Render metrics/alerts are external unknowns.
9. **Lint is static:** 80 warnings are Android lint output, not runtime reproduction; wakelock/credential warnings are treated as likely defects until tested.
10. **Godot:** not applicable; no Godot project was found.

---

## 14. Final Recommendations

The fastest path to a credible production release is:

1. **Make release artifacts trustworthy:** signing, versioning, protected CI, and a staged rollout.
2. **Separate environments:** staging backend/Firebase, debug builds that cannot touch production data, and clean analytics.
3. **Harden the auth boundary:** encrypted token storage, production dev-auth fail-closed, revocation policy, and removal of debug receivers/token readers from distributable builds.
4. **Make focus mode failure-proof:** guard foreground-service starts, bound/release wake locks, and make timer recovery monotonic.
5. **Add release evidence:** UI/E2E/theme tests, load/security gates, lint baseline, and backend metrics/alerting.
6. **Close the privacy gap:** analytics consent, remove ad-ID permissions, scrub personal contact data, and align Data Safety.
7. **Fix the web supply chain:** upgrade Next.js, verify a deterministic build, add CSP/HSTS checks, and add website CI.
8. **Decide the product scope honestly:** either ship onboarding goal/Today, activity-progress integration, FCM, and iOS, or remove those promises from store copy and the PRD.

**Final verdict: NO-GO for public production release.** The core Android product is promising and testable; the release infrastructure, auth-at-rest security, privacy posture, and operational readiness are not yet at a production standard.

---

*Audit generated from repository inspection, build/test execution, live backend probes, device smoke testing, and website build/lint/Lighthouse evidence. No source code was changed by this audit.*

---

## Audit addendum — 17 November 2026 (post-audit verification)

- **WEB-04 discovered after the main pass:** `website/` is untracked on every branch. The finding above was added to the register, blocker list, and checklist.
- **Next.js upgrade verified in isolation:** an upgrade from 16.4.3 to 16.4.6, plus `eslint-config-next` 16.4.3 → 16.4.6, was executed on branch `chore/next-security-upgrade` in a separate Git worktree. `npm ci`, two consecutive `npm run build` runs, and `npm run lint` all pass; neither build emits `SecurityFatalError`; `npm audit --omit=dev` reports **0 vulnerabilities**. The dev-only audit still reports 7 moderate advisories through `eslint-config-next → typescript-eslint → minimatch`, with no runtime exposure.
- **WEB-01 remains open in the main checkout:** the verified upgrade has **not** been applied to the primary working directory. Do not treat the main site as patched until those changes are merged and the deployment is rebuilt.

