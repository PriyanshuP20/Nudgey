# Nudgey — Firebase Authentication (Email + Google + Guest)

Wire the app's existing vendor-neutral auth seam in `core/auth` to Firebase
Authentication, backed by the Firebase project `littlebridge-nudgey`. The
architecture already anticipates this (`AuthProvider` seam, `AuthMode.PROVIDER`,
`StubAuthProvider` placeholder) — this task supplies the real Firebase adapter
plus the Google/guest flows and the build plumbing.

Date: 2026-10-29

## Locked decisions

- Sign-in methods: **Email/Password + Google + Anonymous (guest)** — all free on
  the Spark plan.
- Guest behavior: silent anonymous sign-in on first launch when
  `authMode=provider`; a guest later signing in with Google/email upgrades the
  same Firebase identity via `linkWithCredential` (preserves UID/data).
- Build gating: a **separate `nudgey.auth` Gradle property** (`none | firebase`),
  decoupled from `nudgey.telemetry`. Auth must work with telemetry off.
- Scope: **Android only.** `core/auth` `iosMain` keeps its stubs out of scope.
- Do not break `open` and `on_device` modes; the vendor-neutral seam and its
  models stay provider-agnostic.

## Current state (pre-verified, do not redo)

- Firebase project `littlebridge-nudgey` (number `1050204676395`), account
  `littlebridge.team@gmail.com` signed in; the OpenCode Firebase MCP server is
  connected and has tools available.
- Sign-in providers **enabled in console**: Email/Password, Google, Anonymous.
- Debug keystore fingerprints **registered** on app
  `1:1050204676395:android:43256e57dff0719c4c656e` (SHA-1
  `bf67fbc0…5c08`, SHA-256 `5ceaa0f3…5cb6`).
- `app/google-services.json` is current: `oauth_client` contains the Android
  client bound to the debug SHA and the **web client**
  `1050204676395-ksoct1utosj6fjsou6g6jui5l2inbpl9.apps.googleusercontent.com`
  (generates the `default_web_client_id` resource; verified via
  `:app:processDebugGoogleServices`).
- Existing auth stack (do not redesign): `core/auth` —
  `AuthRepository`/`DefaultAuthRepository`/`NoAuthRepository` (Koin
  `authModule(mode)`), `AuthProvider` seam + `LocalAuthProvider` +
  `AuthProviderException(error)`, models `AuthUser`/`AuthSession`/`AuthError`,
  `SessionStore` (backed by `nudgey_auth.xml`, already excluded from Android
  backups), `AppDispatchers`. App: `AuthMode` from `BuildConfig.AUTH_MODE`
  (`nudgey.authMode`, default `open`); `AppModules.kt` binds
  `PROVIDER → StubAuthProvider()`; `feature/auth` has
  `LoginScreen`/`LoginViewModel` (email/password only).
- Telemetry pattern to mirror: `core/analytics-firebase` + `GatedCrashReporter`
  in `AppModules.kt`; Firebase deps declared with
  `implementation(platform(libs.firebase.bom))` in androidMain.

## Phase 1 — Gradle plumbing

1. `gradle.properties` / CLI: add `nudgey.auth` (`none` default). In
   `app/build.gradle.kts`, add a build config field `AUTH_BACKEND` alongside the
   existing `AUTH_MODE`/`TELEMETRY` fields (same pattern).
2. Decouple plugin gating: the `com.google.gms.google-services` plugin currently
   applies only when `nudgey.telemetry=firebase`
   (`app/build.gradle.kts:14-17`). Change to also apply when `nudgey.auth=firebase`
   (`firebaseAuthEnabled = providers.gradleProperty("nudgey.auth").orNull == "firebase"`,
   applied when `firebaseTelemetryEnabled || firebaseAuthEnabled`). Crashlytics
   stays telemetry-gated only.
3. `gradle/libs.versions.toml` additions:
   - `firebase-auth = { group = "com.google.firebase", name = "firebase-auth" }`
     (under the existing BOM `35.1.0`)
   - `androidx-credentials` + `credentials-play-services-auth` (androidx 1.3.x)
   - `googleid = { group = "com.google.android.libraries.identity.googleid", name = "googleid" }`
4. New module `core/auth-firebase` mirroring `core/analytics-firebase`:
   include in `settings.gradle.kts`, namespace
   `com.littlebridge.nudgey.core.auth.firebase`, use the project's KMP library
   convention plugin, `commonMain` stays thin (interface only), Firebase
   implementation under `androidMain` with `implementation(platform(libs.firebase.bom))`
   + `implementation(libs.firebase.auth)` + credentials/googleid deps.
   Does NOT depend on `core/auth` implementation — use `api`/`implementation`
   on `core/auth` as the existing conventions dictate (check how
   `core/analytics-firebase` depends on `core/analytics`).

## Phase 2 — Seam extensions in `core/auth` (commonMain, vendor-neutral)

1. `AuthProvider` += `suspend fun signInWithGoogle(idToken: String): AuthSession`
   and `suspend fun signInAnonymously(): AuthSession`.
2. `LocalAuthProvider` and the app's `StubAuthProvider` implement both by
   throwing `AuthProviderException(AuthError.Unknown(UnsupportedOperationException("…")))`
   — never silently fall back.
3. `AuthUser` += `isAnonymous: Boolean` (default `false` for compatibility).
4. New interface `SocialSignInLauncher` in `core/auth`: launches the interactive
   Google account picker and returns the Google `idToken`
   (`suspend fun launchIdToken(activityContext: Context): String?` in
   `androidMain`; define the commonMain interface so feature code stays
   platform-free). Concrete Credential Manager impl lives in the future Phase 3
   DI wiring, not in `core/auth`.
5. `DefaultAuthRepository.restore()` hardening: instead of trusting the persisted
   snapshot, attempt `provider.refresh(session)` on a non-null snapshot and drop
   to `AuthState.Unauthenticated` if it throws `AuthProviderException`. Keep the
   `sessionStore` failure-tolerance semantics (log/no-crash on `runCatching`).
6. Guest bootstrap: extend `DefaultAuthRepository.restore()` so that when there
   is no persisted session and the bound provider reports guest support
   (`provider id == "firebase"`), it silently calls
   `provider.signInAnonymously()` and persists the result. Add a small
   `val supportsGuest: Boolean get() = false` on `AuthProvider` so local/stub
   providers stay out of the path. Update `commonTest` fixtures accordingly.

## Phase 3 — `FirebaseAuthProvider` (androidMain, `core/auth-firebase`)

Implement `AuthProvider` (`id = "firebase"`) against `com.google.firebase.auth`:

| Method | Firebase call | Notes |
|---|---|---|
| `signIn` | `signInWithEmailAndPassword` | map `FirebaseUser` → `AuthUser` |
| `signUp` | `createUserWithEmailAndPassword` → `updateProfile(displayName)` | display name after creation |
| `signInWithGoogle` | `signInWithCredential(GoogleAuthProvider.getCredential(idToken, null))` | token comes from `SocialSignInLauncher` |
| `signInAnonymously` | `signInAnonymously()` | `isAnonymous = true` |
| `refresh` | `currentUser.getIdToken(true)` | only if `currentUser` matches the session's uid, else throw; `expiresAtEpochSeconds` from `GetTokenResult.expirationTimestamp` |
| `signOut` | `FirebaseAuth.getInstance().signOut()` | Firebase persists its own session across process restarts; snapshot restore (Phase 2) revalidates against it |

Error mapping (FirebaseAuthException codes → `AuthError`):
`WRONG_PASSWORD` / `INVALID_CREDENTIAL` / `USER_NOT_FOUND` / `INVALID_EMAIL` /
`NO_SUCH_DOCUMENT`-unrelated → `InvalidCredentials`;
`EMAIL_ALREADY_IN_USE`… exact codes → `EmailInUse`; `WEAK_PASSWORD` →
`WeakPassword`; `NETWORK_ERROR` / `TOO_MANY_REQUESTS` transient → `Network`;
everything else → `Unknown`. `signUp` with the current Firebase API surface may
need `signInWithCredential(EmailAuthProvider)` fallback for display-name-before
creation — prefer the simple create-then-updateProfile path.

Guest → Google upgrade: expose
`suspend fun linkWithCredential(idToken: String): AuthSession` on
`FirebaseAuthProvider` (and add `linkGoogle` to `AuthProvider` seam only if
trivial to keep vendor-neutral); it calls
`currentUser.linkWithCredential(GoogleAuthProvider.getCredential(...))` when a
guest is signed in, else defers to normal `signInWithGoogle`.

Also add the Credential Manager piece inside the same module (`androidMain`):
`CredentialManager` + `GetGoogleIdOption(serverClientId = from the
`default_web_client_id` resource via `androidContext().getString(...)`,
`filterByAuthorizedAccounts(false)`) inside a `CredentialRequest`; bound in DI as
`SocialSignInLauncher`.

## Phase 4 — DI + UI

1. `AppModules.kt`: bind `AuthProvider` by composing
   `AppConfig.authMode` + the new `AppConfig.authBackend`:
   `PROVIDER + firebase → FirebaseAuthProvider()`; other combos keep current
   bindings. Bind `SocialSignInLauncher` (androidMain impl) and thread it into
   `feature/auth`. Keep `TokenProvider` wiring unchanged (already
   `get<AuthRepository>()`).
2. `AppConfig`: add `authBackend` derived from `BuildConfig.AUTH_BACKEND`
   (same `.entries.firstOrNull` parse style, default none).
3. `feature/auth`: add a **Continue with Google** button to `LoginScreen`
   (Compose, existing Material/theming conventions; hidden for
   `on_device`/`open`), a guest-visible hint is unnecessary — guests are
   transparent. Wire a `signInWithGoogle()` in `LoginViewModel` (launcher →
   idToken → repository; add `signInWithGoogle(idToken)` to `AuthRepository` +
   implementations mirroring `signIn`).
4. Strings via `core/localization` (`Res.string.auth_*`, follow existing
   `.strings.xml` patterns in all supported locales present today).
5. Verify the app shell navigation gate: `authState` routing exists for
   `Unauthenticated → Login` — confirm guests (`Authenticated(isAnonymous)`)
   are routed to Home, and the settings/profile surface can later expose
   "upgrade" (out of scope here; do not build upgrade UI beyond login screen
   Google button).

## Phase 5 — Tests + verification

1. Unit tests: Firebase error-code → `AuthError` mapping table (fakes over the
   exceptions), `DefaultAuthRepository` guest bootstrap + restore-revalidation
   behavior, DI binding for each `authMode × authBackend` combo.
2. Manual matrix: fresh install (silent guest) → email sign-up → restart
   (restore revalidates) → sign out → Google sign-in (first-time chooser:
   `filterByAuthorizedAccounts=false`) → link Google to a guest identity →
   airplane-mode sign-in attempt → revoke from console then restart.
3. MCP cross-check: after a live sign-up/sign-in, use the connected Firebase MCP
   `auth_get_users` to confirm the user landed in Authentication for
   `littlebridge-nudgey`.
4. Config integrity: `./gradlew :app:processDebugGoogleServices` stays green with
   both `-Pnudgey.auth=firebase -Pnudgey.telemetry=none` and the all-Firebase
   combo. A `telemetry=none, auth=none` build must produce no Firebase-dependent
   runtime calls (NoOp bindings).

## Constraints

- Never crash on absent Firebase initialization: google-services plugin ensures
  `FirebaseApp.initializeApp` runs when the plugin applies; when
  `auth=none`/binding falls back, no Firebase SDK call may execute.
- Keep all provider/vendor types inside `core/auth-firebase` (`androidMain`);
  nothing in `core/auth`, `feature/auth`, or app-side code may import Firebase.
- Follow module/DI/logging conventions exactly as in `core/analytics-firebase`
  and `AppModules.kt`.
