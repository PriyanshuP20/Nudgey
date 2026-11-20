# Nudgey — Release Readiness Report

**Date:** 17 November 2026 · TEST-01a evidence added 18 November 2026
**Baseline:** `0173110` + existing uncommitted working tree
**Reference documents:** `PRODUCTION_READINESS_AUDIT.md`, `PRODUCTION_REMEDIATION_TRACKER.md`

> **Status update — 21 November 2026:** Nudgey `1.0.0` (`versionCode 3`) is signed with the upload
> key (`~/keystores/nudgey-upload.jks`), live on Play, and tagged `v1.0.0`. **REL-01 is closed.**
> The other blockers below — staging separation, backup/restore, observability, FCM credentials,
> UI/E2E gates, CI — still apply as post-launch hardening. The recommendation in this report is the
> historical 17 Nov assessment; current state lives in `docs/STATUS.md`.

## 1. Recommendation

# **NO-GO** for a public production release

The remediation closed the highest-risk application defects that were actionable without external credentials or product decisions. The app builds, the automated suite passes, the website upgrade is verified, and on-device auth storage is now encrypted.

The release is still blocked by external and structural gaps that code changes alone cannot close:

1. **No signed release artifact or Play signing path** (REL-01).
2. **No staging backend/Firebase project; debug builds still point at production** (OPS-02).
3. **No backup/restore, rollback, or high-availability plan** (OPS-03).
4. **Critical-flow UI coverage is partial** — 40 standard instrumentation tests cover onboarding, focus, activity, accessibility targets/preferences, landscape Home/Focus, two-pane Settings/Progress/Missions, theme/icon preferences, notification undo, Tide Garden details, predictive back, soundscape playback/volume, layout, and completion; 5 opt-in adaptive tests also pass. Automated runtime-permission transitions and screenshot regression are still missing (TEST-01/TEST-02).
5. **No backend dashboards, trace export, or alert routing** (OBS-01); the local `/v1/metrics` foundation now exists.
6. **Server-side FCM delivery is unverified** (FEAT-05).

A **limited internal dogfood build** can proceed only if it is clearly labelled, uses non-production data, and is not distributed through the Play Store.

**Remediation status:** 15 verified, 13 implemented, 0 pending, 7 blocked, 3 deferred out of 38 audit findings.

## 2. What was verified during remediation

| Finding | Result | Evidence |
|---|---|---|
| WEB-01 | VERIFIED | Two consecutive Next.js 16.4.6 builds pass; zero `SecurityFatalError`; `npm audit --omit=dev` reports 0 |
| WEB-02 | VERIFIED | Hosting emulator served HSTS + CSP; headless Chrome passed theme switching/reload with no console or HTTP errors |
| SEC-01 | VERIFIED | Android Keystore AES-GCM; on-device `nudgey_auth.xml` shows `v1:` ciphertext; legacy plaintext migrated on read |
| SEC-03 | VERIFIED | Backend refuses production + `AUTH_DEV_MODE`; 3 new tests |
| SEC-05 | VERIFIED | Debug receivers require `DUMP`; Chucker redacts auth/cookie headers; release manifest has no debug receivers |
| SEC-06 | VERIFIED | No personal support email remains in tracked source/config |
| SEC-09 | VERIFIED | No production `println` remains; `AppLog` facade added |
| REL-04 | VERIFIED | Monotonic recovery anchor + boot id; 3 new clock-jump/reboot tests |
| REL-06 | VERIFIED | Cached update policy; 8 new tests |
| REL-08 | VERIFIED | `/healthz` reports real DB state; integration test |
| REL-09 | VERIFIED | Rate limiter bounded with TTL/LRU eviction; 4 new tests. Shared cross-instance store remains blocked |
| ARCH-01 | VERIFIED | Dead Post pipeline and SQLDelight database removed; full build/tests pass |
| SEC-07 | VERIFIED | PBKDF2-HMAC-SHA256, legacy verifier upgrade, no synthetic bearer token |
| TEST-04 | VERIFIED | Stable AGP 9.5.1; full suite and lint pass |
| REL-10 | IMPLEMENTED | Bounded job retries with due-time sweep; kill/restart injection not run |
| OBS-01 | PARTIAL / EXTERNAL | `/v1/metrics` golden signals added; dashboards/alert routing need a provider |
| TEST-01 | IMPLEMENTED | 40 standard + 5 opt-in adaptive tests (45 total) pass on SM-X115 (onboarding/focus/activity/accessibility/landscape Home+Focus + two-pane Settings/Progress/Missions/theme+icon preferences/notification undo/Tide Garden/layout/completion); plus 157 Android/KMP host tests for permission state, auth linking, activity completion, celebration thresholds, and timer progression. Automated runtime permission transitions and screenshot regression still missing |
| TEST-02 | IMPLEMENTED | PR dependency review, k6 load smoke, backend JaCoCo gate, website audit; coverage floor/soak still missing |
| UX-01 | IMPLEMENTED | Reduced motion honoured across all infinite decorative animations; tablet layout still missing |

**Automated suite:** 180 tests, 0 failures, 0 errors, 0 skipped (4 app unit, 157 Android/KMP host, 19 backend) plus **40 standard + 5 opt-in adaptive instrumentation tests** (45 total) on the SM-X115.
**Android lint:** 67 warnings, 0 errors (baseline 80 warnings, 0 errors).
**Release artifact:** `app-release-unsigned.apk`, 63 MB; `apksigner verify` → `DOES NOT VERIFY`. The env-driven signing path was separately verified with a throwaway keystore (`CN=Nudgey Test`, valid V2 signer), then the throwaway key and artifact were deleted.
**Device:** Samsung SM-X115, Android 16/API 36 — install, launch, no FATAL/ANR; encrypted session confirmed.

## 3. Remaining release blockers

### 3.1 P0 — must close before any store submission

| ID | Blocker | Why it still blocks |
|---|---|---|
| REL-01 | **External:** Unsigned release / no Play signing | No production keystore or Play Console access; the env-driven signing path was verified with a throwaway key, but a Play-signed AAB was not produced |
| OPS-02 | **External:** Debug builds use the production backend/Firebase | Requires a staging project; not created here |
| TEST-01 | Critical-flow UI coverage partial | 40 standard + 5 opt-in adaptive tests cover launch, onboarding, focus, activity, accessibility/preferences, landscape Home/Focus, two-pane Settings/Progress/Missions, theme/icon preferences, notification undo, Tide Garden details, layout, and completion; 130%/200% large text is device-verified; runtime permission transitions and screenshot regression still have no device suite |
| TEST-02 | Partial coverage/perf/load/security gates | PR dependency review, k6 smoke, lint/tests exist; no coverage floor, Macrobenchmark, or backend soak |

### 3.2 P1 — required before public traffic

| ID | Blocker | Why it still blocks |
|---|---|---|
| OPS-03 | **External:** No staging, backups, restore drill, rollback, or HA | Requires Render/Supabase access and a deliberate operations budget |
| OBS-01 | **External:** No monitoring dashboards/alerting | Local `/v1/metrics` now exists; a provider, alert routing, and runbook do not |
| FEAT-05 | **External:** FCM delivery unverified | Requires `FIREBASE_SERVICE_ACCOUNT_JSON` on Render and a real device test |
| WEB-04 | ~~Website not under version control~~ **Fixed locally** | Tracked on `main` (101 files); push/deploy still external |
| SEC-02 | Analytics consent opt-in path not network-verified | Default-off and manifest are verified; provider-level capture after opt-in needs a production Firebase project |
| SEC-04 | Revoked-token behaviour not integration-tested | Requires a real Firebase user/token; route policy is implemented |
| REL-02/03/05 | Platform restriction/reboot paths not exercised on-device | Code/build/manifest verified; device-state tests remain |
| WEB-04 | ~~Website not under version control~~ **Fixed locally** | `website/` is tracked on `main` and the Ocean build is deployed |

### 3.3 P2/P3 — pending or deferred by scope

- FEAT-04 notification taxonomy (product decision).
- UX-01 tablet/foldable adaptive layout (reduced-motion handling now implemented).
- FEAT-02 onboarding goal/Today and FEAT-03 activity-progress integration (product decisions).
- FEAT-01 (iOS shell) is **externally blocked**: no Xcode install, Apple account, or iOS device.

## 4. Residual risk assessment

| Area | Risk after remediation | Rationale |
|---|---|---|
| Auth at rest | Medium | Encrypted on Android; iOS Keychain still absent; Keystore loss forces sign-out |
| Privacy | Medium | Collection defaults off and ad-ID permissions removed; opt-in telemetry not provider-verified |
| Focus reliability | Medium | Crash guard, bounded wake lock, monotonic recovery, boot receiver added; device-state paths untested |
| Backend correctness | Medium | Integration suite green; revocation and FCM unverified; jobs lack durable retries |
| Observability | Medium/High | `/v1/metrics` exposes golden signals locally, but there are no dashboards, trace export, or alerts; incidents are still user-discovered |
| Release integrity | High | No signed artifact, staging, or rollback |
| Web | Low | Ocean-first site deployed; build/lint, live QA, and CSP/HSTS verified at the Firebase edge |
| Test confidence | Medium | Strong host/backend coverage; no UI/E2E/load/security gates |

## 5. Conditions for a future GO

1. Produce a signed AAB with the Play upload key and upload it to the internal track.
2. Provision staging backend/Firebase; confirm debug builds cannot reach production.
3. Execute and document a database restore, a production rollback, and an FCM delivery on a physical device.
4. Add critical-flow UI/instrumentation tests to CI (onboarding, focus, activity, theme, notification permission).
5. Add backend metrics/alerts with a tested failure injection.
6. Keep the website build and CSP/HSTS checks in CI, and redeploy the Ocean build with each release.
7. Re-run this report’s checks from a clean clone with the release keystore present.

Until then: **NO-GO**, internal dogfood only.

## 6. Repository state

- No commit, tag, or production deployment was made during remediation.
- All fixes are in the working tree alongside the pre-existing uncommitted theme/docs work.
- No secrets, keystores, or production credentials were added to the repository.
- The isolated Next.js worktree (`chore/next-security-upgrade`) is no longer needed for the main checkout; the verified upgrade files were applied to `website/`.
