# Production Readiness Audit

> **Historical snapshot (2026-10).** Some findings and status lines in this audit have since been
> fixed or superseded. For current architecture, product status, testing, and release state, use
> [README.md](../../README.md), [STATUS.md](../../STATUS.md), and
> [Nudgey_Documentation_Pack/](../../Nudgey_Documentation_Pack/).

An honest comparison of this codebase against what production KMP/Android teams do. It separates
**must-haves**, **should-haves**, and **overkills**, flags real risks, and gives an adoption/optimization
plan. Verified against the current workspace (2026-10).

**Verdict:** the *architecture* is strong and above typical sample quality. The *engineering
scaffolding* around it (tests, CI, build conventions, security, release, localization, iOS shell) is
what separates it from a production codebase. Those are mostly additive, not rewrites.

---

## Status update (post-fix)

**Fixed:**
- ✅ Unified state: one `ApiState<T>` (`Idle/Loading/Success/Error`) across data → domain → UI;
  removed the duplicate `Resource`/`UiState` types and `AuthResult`.
- ✅ `AppError` is now an open interface (features can add domain errors); `AuthError` extends it.
- ✅ Token authentication: Ktor Bearer via `TokenProvider`, refresh on `401`, **auto-logout** on
  refresh failure, and `HttpRequestRetry` with exponential backoff.
- ✅ PII: analytics/crash use an opaque id (`AuthIds.opaque`), never the email; demo stub moved out of
  `:core:auth` into `:app`.
- ✅ Security: explicit `INTERNET`, network security config (cleartext denied), auth prefs excluded
  from backup/transfer.
- ✅ Release hygiene: debug telemetry controls gated by `BuildConfig.DEBUG` (`AppEnvironment`);
  removed unwired Settings toggles.
- ✅ Feature flags: typed `Feature` flags with provider seam, offline cache, debug overrides,
  deterministic rollout, allowlists and prerequisites; Home/Settings, deep links, notifications and
  telemetry are runtime-gated; debug override UI in Settings.
- ✅ Localization: Compose Resources catalogs (English/हिन्दी/Español), persisted in-app language picker
  (`LocaleController`/`LocaleProvider`), strings migrated for app/features, localized notifications.
- ✅ First tests: deep-link resolver, `DefaultAuthRepository`, `PostRepositoryImpl` (host tests) + CI
  workflow + `.editorconfig`.

**Still open (P0/P1):** detekt/ktlint, stable AGP + Compose version alignment, secure storage/KDF
hardening, release signing + R8 rules + Baseline Profiles, DB migrations, iOS app
shell/SKIE, paging/offline, SavedStateHandle, consent gate, https App Links, RTL/a11y/adaptive pass.

**Done since the first pass:** build-logic convention plugin (`nudgey.kmp.library`), CI
workflow, `.editorconfig`, environment/base-URL config (`BuildConfig.API_BASE_URL` → `NetworkConfig`),
and a Koin `verify()` graph test across OPEN/ON_DEVICE/PROVIDER.

---

## Scorecard

| Area | Grade | Notes |
|---|---|---|
| Module architecture / dependency direction | **A** | Clean, one-way deps, feature isolation |
| Platform abstraction (interface + DI) | **A-** | No expect/actual; explicit, testable |
| State management (MVVM/StateFlow) | **B+** | Good; two competing state types |
| Networking | **C** | Ktor configured, but no auth, retry, env or error mapping |
| Local persistence | **C** | SQLDelight reactive; no migrations |
| Auth | **B-** | Great seam; not connected to network; demo-grade storage |
| Telemetry | **B** | Good seam + flag; PII risk + always-on Firebase classpath |
| Deep links | **B** | Gated resolver good; custom scheme only, no https App Links |
| Testing | **D** | 1 trivial test; no Koin verify, no UI/screenshot tests |
| Build engineering | **C-** | No convention plugins; 15 modules duplicate config |
| CI/CD | **F** | None |
| Static analysis / lint | **F** | None (detekt/ktlint/editorconfig) |
| Security | **D** | Plain prefs for tokens, backup enabled, PII to analytics |
| Release readiness | **D** | No signing, versioning, baseline profiles, R8 rules |
| Localization / a11y / adaptive | **B / D / F** | Compose Resources + runtime picker; a11y/RTL/adaptive pending |
| iOS deliverable | **C** | Shared code compiles; no runnable app, no interop layer |
| Docs | **A** | README + START_HERE + AUTH + TELEMETRY |

---

## 1. What is already production-grade (keep)

- Clear module graph with enforced inward dependencies (`core:domain` knows no infra).
- Interface + DI for every platform capability (dispatchers, HTTP engine, DB driver, notifications,
  analytics, auth). Consistent and testable.
- Single-flag configuration (`authMode`, `telemetry`) driven by Gradle → `BuildConfig` → `AppConfig`.
- Gated deep-link resolution (whitelist + `DeepLinkGate`) instead of blind `navigate`.
- Provider seams: `AuthProvider`, `AnalyticsService`, `CrashReporter` — swap vendors without touching callers.
- Version catalog, configuration cache, build cache, parallel builds, non-transitive R.
- Docs are unusually good for a template.

---

## 2. MUST-HAVE (missing; P0)

These are table stakes for shipping.

### 2.1 Tests + DI verification (highest ROI)
Only [`ExampleUnitTest`](../app/src/test/java/com/littlebridge/nudgey/ExampleUnitTest.kt) exists.
- Repository tests (remote + local fakes), use-case tests, ViewModel tests with `StateFlow` + Turbine.
- **Koin `verify()` test** — with mode-dependent graphs this catches runtime crashes before QA.
- `MainDispatcherRule` / `TestDispatchers` via `AppDispatchers`.
- Compose UI tests for `LoginScreen`, `HomeScreen`, `SettingsScreen`.
- Screenshot tests (Roborazzi/Paparazzi) for the design system.

### 2.2 CI/CD
No `.github/`. Add a pipeline running `assembleDebug`, unit tests, `lint`, `detekt`, `ktlintCheck`,
dependency analysis, and (optionally) coverage; cache Gradle; upload artifacts. Run on PR + main.

### 2.3 Build-logic convention plugins
15 modules repeat the same KMP/Compose/Android blocks. Extract `nudgey.kmp.library`,
`.kmp.compose`, `.android.application`, `.android.library`, `.feature`, `.test` in `build-logic/`
(included build). This is the single biggest maintainability win and speeds configuration.

### 2.4 Environment / base-URL configuration
`PostApi` hardcodes `https://jsonplaceholder.typicode.com`. Introduce per-build-type base URLs
(`BuildKonfig`, flavors, or `BuildConfig` fields) + secrets hygiene. Also add `INTERNET` permission
explicitly (currently inherited/implied) and a `network_security_config`.

### 2.5 Connect Auth to the network (**auth is currently decorative**)
No source uses the session token: no `Authorization` header, no `401` refresh (`grep` confirms).
- Ktor `Auth` plugin with `BearerAuthProvider` + `loadTokens`/`refreshTokens`.
- On refresh failure → `AuthRepository.signOut()`.
- Map HTTP status → typed errors (`401/403/404/409/5xx`); today everything collapses to
  `AuthError.Unknown`/`AppError.Network`.

### 2.6 Secure storage + KDF
`SessionStore` uses plain `SharedPreferences`/`NSUserDefaults`; on-device auth uses salted **SHA-256**
(fast, brute-forceable for short PINs).
- Android: Keystore-backed `EncryptedSharedPreferences`/DataStore; iOS: Keychain.
- Replace SHA-256 with PBKDF2/scrypt/Argon2 + per-device secret.
- **`android:allowBackup="true"`** means auth prefs may be cloud-backed — exclude them in
  `data_extraction_rules.xml` / `backup_rules.xml` or disable backup.

### 2.7 PII / consent
`NudgeyApp` calls `analytics.setUserId(session.user.id)`; for stub/local auth the id **is the email**.
- Never send email/PII as analytics user id — use an opaque id.
- Don't log `app_open` before consent in regions that require opt-in; gate telemetry behind consent.

### 2.8 Stable toolchain + version alignment
`AGP 9.6.0-alpha01` + Gradle 9.6 + compileSdk 37 is bleeding edge. Production should pin a **stable**
AGP/Kotlin and upgrade deliberately. Also fix the iOS warning: `navigation-compose 2.10.0` drags
`compose.ui:1.11.0` while the plugin is `1.12.2` — align via constraints (or upgrade navigation).

### 2.9 Localization
All UI strings are hardcoded in Compose. Move to `composeResources/values/strings.xml` + locales;
also fix the untranslated XML `app_name` usage. Required for non-English markets and RTL.

### 2.10 Release readiness
- `release` has no `signingConfig` → unsigned release. Add signing via env/keystore properties.
- Version strategy (versionCode/versionName automation), Play App Signing.
- R8: verify `optimization {}` config, add keep rules for serialization/Ktor/Firebase, test release.
- **Baseline Profiles** + `Macrobenchmark` for startup/jank.

### 2.11 DB migrations
Zero `.sqm` files. Before any schema change, add migrations + schema verification tests. Add indices
for query columns.

### 2.12 Remove demo/debug code from production
`StubAuthProvider` lives in `:core:auth` commonMain; Settings ships "Log analytics event" /
"Record non-fatal error" / sign-out debug affordances. Move the stub to a test/debug source set and
gate debug UI behind `BuildConfig.DEBUG`.

---

## 3. SHOULD-HAVE (P1, scale/quality)

- **Logging**: add Kermit (KMP) with PII redaction + Crashlytics log wiring; remove raw Ktor logging in release.
- **Retry/backoff**: Ktor `HttpRequestRetry` (`retryOnServerErrors`, `exponentialDelay`) + offline detection.
- **Process death**: `SavedStateHandle` in ViewModels; currently none.
- **Pagination/caching**: adding lists needs Paging; add cache TTL + refresh strategy in the repository.
- **Deep links**: add **https App Links** (`assetlinks.json`, `autoVerify`) + iOS Universal Links; keep the
  custom scheme for dev. Add tests for `DefaultDeepLinkResolver` (allow/block/unknown).
- **Notifications**: real iOS impl (UNUserNotificationCenter), permission rationale UI, per-channel config,
  notification permission state observation.
- **Adaptive/a11y**: `WindowSizeClass`, tablet/foldable layouts, min touch targets, content descriptions,
  font scaling, RTL, TalkBack pass.
- **iOS deliverable**: `iosApp` shell + XCFramework + **SKIE** (or KMP-NativeCoroutines) for Flow/suspend
  interop; otherwise iOS is only a compile target.
- **Feature flags / remote config** for staged rollout (beyond Gradle flags).
- **Dependency automation**: Renovate/Dependabot + `dependency-analysis-gradle-plugin` to catch unused deps.
- **Coverage**: Kover with a threshold gate; publish to CI.
- **Debug tooling**: LeakCanary, StrictMode, Chucker/Flipper, layout inspector.
- **Contracts**: OpenAPI/contract tests with the backend; API versioning.
- **Repo hygiene**: `.editorconfig`, `LICENSE`, `CONTRIBUTING`, `SECURITY.md`, CODEOWNERS, PR template.

---

## 4. Doing extra / overkills (trim or gate)

| Item | Assessment | Recommendation |
|---|---|---|
| 15 modules for a starter | High complexity budget | Keep boundaries, but consider merging tiny leaf modules (`notification`, `analytics`) until you have a second consumer |
| `StubAuthProvider` in `:core:auth` | Demo code in production API | Move to `core:auth-test` or `debug`/`androidTest` |
| `:core:analytics-firebase` always on classpath | Ships Firebase SDK + providers even with `telemetry=none` | Conditional include or product flavor so `none` builds are Firebase-free |
| Two state abstractions | `UiState<T>` (unused) + per-screen data classes | Delete `UiState<T>` or standardize on it |
| Two result types | `Resource<T>` + `AuthResult` | Unify (or document when each applies) |
| `DeepLinkGate` | Extra for simple apps | Keep — it's genuinely useful; document as optional |
| On-device auth (salt/hash/codec) | Non-trivial if you don't ship local auth | Keep behind `on_device` flag; ensure it's hardened (2.6) |
| Unused API surface | `PostApi.getPost`, `observePost`, `clear`, `selectById`, `AppError` extension | Remove or use; keep the template honest |
| Debug Settings buttons | Ship in release | Gate by `BuildConfig.DEBUG` |
| Unwired toggles | "Dark mode" / "Notifications" switches do nothing | Wire to theme/notification opt-in or remove |

---

## 5. Latent bugs / inconsistencies to fix now

1. **Auth token never used** (2.5) — users "sign in" but requests are anonymous.
2. **PII to analytics** (2.7) — email as user id.
3. **Backup may exfiltrate sessions** (2.6) — `allowBackup=true` + plain prefs.
4. **Compose version mismatch on iOS** — `ui:1.11.0` vs `1.12.2` (warning today, risk tomorrow).
5. **`HomeViewModel` refresh errors are swallowed** when cached posts exist (no banner/snackbar).
6. **`SettingsUiState.notificationsEnabled`** is decorative.
7. **`AppError` is `sealed`** → feature modules cannot add error cases; consider an interface or an
   `Unknown(cause, code)` carrier.
8. **`NoAuthRepository.signIn/up`** return failures that can never surface — fine, but dead UI in OPEN.
9. **Deep-link custom scheme** is triggerable by any app; prefer verified https links for sensitive routes.
10. **No `INTERNET` permission declared** (works via merged manifest today; declare explicitly).

---

## 6. Optimization plan

**Build**
- Convention plugins (2.3) → fewer recompilations, consistent config.
- `dependency-analysis` plugin; prune unused deps.
- Keep configuration cache/parallel/caching (already on); add remote build cache in CI.
- Prune KMP targets you don't ship; consider `iosSimulatorArm64` only for dev.
- Replace deprecated `compose.*` accessors with direct coordinates when CMP stabilizes the new DSL.

**Runtime**
- Baseline Profiles + Startup Profile; measure with Macrobenchmark.
- R8 full mode (default on AGP 8+; verify not disabled) + resource shrinking.
- Lazy-init expensive singletons (Koin `createdAtStart = false`), move Firebase init off startup.
- `SavedStateHandle`, avoid main-thread I/O, StrictMode in debug.

**Network**
- `Auth` + `HttpRequestRetry`, connection pooling, timeouts (already), ETag/cache, typed error mapping.
- Consider `kotlinx-serialization` unknown-key handling (already) + contract tests.

**Storage**
- Indices + migrations + WAL; paginate SQLDelight queries; encrypt sensitive columns.

**Security**
- Encrypted storage (2.6), network security config, optional certificate pinning, no secrets in VCS,
  `google-services.json` handling policy, ProGuard/R8 rules, Play Integrity if needed.

---

## 7. How to import / adopt / optimize

### A. New app from this template
1. Clone → rename package/appId (`settings.gradle.kts`, `app/build.gradle.kts`, package refactor).
2. Set flags: `authMode=open|on_device|provider`, `telemetry=none|firebase`.
3. Delete sample `feature:home` / `feature:settings` (and their includes/DI/nav/deep links).
4. **Do P0 first** (tests/CI/build-logic/env/security/localization/release) before writing product code.
5. Add your domain in `:core:domain` → data in `:core:data` → UI in a new `:feature:*`.
6. Add telemetry `google-services.json` only when enabling Firebase.

### B. Retrofit into an existing app (strangler)
1. Start with pure modules: `:core:common` + `:core:domain` (no Android deps).
2. Introduce `:core:network` / `:core:database` adapters around your existing clients.
3. Move one vertical slice at a time into `:feature:*`; keep old screens until parity.
4. Adopt the interface+DI pattern for new platform services; don't rewrite `expect/actual` code en masse.
5. Add CI + tests **per slice** so migrations are safe.

### C. Reuse across repos
- **Template repo** (recommended for a starter): keep it canonical + Renovate.
- **Included build / published artifacts**: convert `core:*` to published Maven modules or a composite
  build; `build-logic` as an included build shared via Git submodule/artifact.
- Avoid copy-paste drift: version the template and document upgrade steps in `docs/`.

---

## 8. Phased roadmap

**Phase 0 — before any product work (1–2 weeks)**
- Stable toolchain + version alignment
- Convention plugins (`build-logic`)
- CI (build/test/lint/detekt/ktlint) + Koin verify + core unit tests
- Env/base URL config + explicit INTERNET permission
- Secure storage + backup rules + PII/consent fix
- Remove demo/debug code from release
- DB migrations baseline

**Phase 1 — first release (2–4 weeks)**
- Auth↔network (Bearer + refresh + typed errors)
- Localization (Compose resources) + a11y pass
- Release signing + R8 rules + Baseline Profiles
- Logging (Kermit) + retry/backoff
- Deep-link App Links + resolver tests
- Compose UI + screenshot tests

**Phase 2 — scale (ongoing)**
- iOS app shell + SKIE + XCFramework
- Pagination/caching, offline-first, SavedStateHandle
- Adaptive layouts (tablets/foldables), feature flags
- Kover thresholds, dependency analysis, Renovate
- Macrobenchmark + ANR/perf monitoring

---

## 9. First 10 PRs (concrete)

1. `build-logic` convention plugins for KMP/Compose/Android modules.
2. GitHub Actions: `assembleDebug`, `test`, `lint`, `detekt`, `ktlint`.
3. Koin `verify()` test + `TestDispatchers` + first repository/ViewModel tests (Turbine).
4. `AppConfig`: environment base URLs (BuildKonfig) + `INTERNET` + `network_security_config`.
5. Encrypted `SessionStore`/`LocalCredentialsStore` + PBKDF2 + backup exclusions.
6. Analytics: opaque user id + consent gate; stop sending email.
7. Ktor `Auth` (Bearer + refresh) + `HttpRequestRetry` + HTTP→typed error mapping.
8. Compose resources for all strings + one extra locale + RTL check.
9. Remove `StubAuthProvider` from `core:auth`; gate debug Settings UI behind `BuildConfig.DEBUG`.
10. Release: signing config, R8 keep rules, `assembleRelease` smoke test, Baseline Profile module.

---

## 10. References

- Kotlin Multiplatform — recommended project structure: <https://kotlinlang.org/docs/multiplatform/multiplatform-project-recommended-structure.html>
- Android — common modularization patterns: <https://developer.android.com/topic/modularization/patterns>
- Gradle — convention plugins / structuring builds: <https://docs.gradle.org/current/userguide/implementing_gradle_plugins_convention.html>
- Now in Android `build-logic`: <https://github.com/android/nowinandroid/tree/main/build-logic>
- Koin testing / `verify()`: <https://insert-koin.io/docs/reference/koin-test/verify>
- Compose Multiplatform UI testing: <https://kotlinlang.org/docs/multiplatform/compose-test.html>
- Ktor Bearer auth / token refresh: <https://ktor.io/docs/bearer-client.html>
- Ktor request retry: <https://ktor.io/docs/client-request-retry.html>
- R8 full mode: <https://developer.android.com/topic/performance/app-optimization/full-mode>
- Baseline Profiles: <https://developer.android.com/topic/performance/baselineprofiles/overview>
- OWASP MAS — network security config: <https://mas.owasp.org/MASTG/knowledge/android/MASVS-NETWORK/MASTG-KNOW-0014/>
- Compose Multiplatform resources/localization: <https://kotlinlang.org/docs/multiplatform/compose-localize-strings.html>
- SKIE / KMP-NativeCoroutines: <https://skie.touchlab.co/> · <https://github.com/rickclephas/KMP-NativeCoroutines>
- Kermit (KMP logging): <https://kermit.touchlab.co/>
- Kover (coverage): <https://kotlin.github.io/kotlinx-kover/gradle-plugin>
