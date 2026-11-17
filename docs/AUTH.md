# Authentication — Modes and Providers

> **Current build:** `nudgey.authMode=provider` with `FirebaseAuthProvider`; guest mode is available.
> `open` and `on_device` remain supported. Current status: [`STATUS.md`](STATUS.md).

The app is built against a **single provider-agnostic seam**. You implement one interface
(`AuthProvider`) for your vendor and bind it in DI. Nothing else changes — the login screen,
session persistence, sign-out, and the auth-gated deep links all keep working.

```
LoginScreen ─► LoginViewModel ─► AuthRepository (authState: StateFlow<AuthState>)
                                     │
                                     ├─ AuthProvider      ← YOUR adapter (Firebase / Cognito / Supabase / custom)
                                     └─ SessionStore      ← platform persistence (SharedPreferences / UserDefaults)
```

Source: [`core/auth`](../core/auth/src/commonMain/kotlin/com/littlebridge/nudgey/core/auth).

---

## Auth modes (one flag)

The whole app's auth behavior is selected by a single flag:
`nudgey.authMode` in [`gradle.properties`](../gradle.properties) (or
`-Pnudgey.authMode=...`).

| Mode | Behavior | `AuthRepository` |
|---|---|---|
| **`open`** (supported fallback) | Open application — **no login screen**, no auth gate. A guest session is always active. A deep link opens directly. | `NoAuthRepository` |
| **`on_device`** | Fully local, offline account stored on the device (first run = create account, then unlock). No backend. | `DefaultAuthRepository` + `LocalAuthProvider` |
| **`provider`** (current) | Remote provider via the `AuthProvider` seam; the shipped adapter is Firebase. | `DefaultAuthRepository` + `FirebaseAuthProvider` |

```properties
# gradle.properties
nudgey.authMode=provider    # open | on_device | provider
```

```bash
./gradlew :app:assembleDebug -Pnudgey.authMode=on_device
```

- **OPEN**: `NoAuthRepository` reports a guest `Authenticated` session, so the root renders the
  main UI immediately; Settings shows "Open access" and hides Sign out.
- **ON_DEVICE**: `LocalAuthProvider` stores one account (salted SHA-256 via Okio) in a platform
  `LocalCredentialsStore` (`SharedPreferences` on Android, `NSUserDefaults` on iOS). Purely offline.
- **PROVIDER**: the shipped Firebase adapter (email/password + Google).

The mode is resolved in [`AppConfig`](../app/src/main/kotlin/com/littlebridge/nudgey/AppConfig.kt)
from `BuildConfig.AUTH_MODE`, and `:core:auth`'s `authModule(mode)` chooses the repository.

---

## The seam

```kotlin
interface AuthProvider {
    val id: String
    suspend fun signIn(email: String, password: String): AuthSession
    suspend fun signUp(displayName: String, email: String, password: String): AuthSession
    suspend fun refresh(session: AuthSession): AuthSession
    suspend fun signOut(session: AuthSession?)
}
```

- Normalize the vendor’s user/tokens into [`AuthSession`](../core/auth/src/commonMain/kotlin/com/littlebridge/nudgey/core/auth/model/AuthSession.kt).
- Throw [`AuthProviderException`](../core/auth/src/commonMain/kotlin/com/littlebridge/nudgey/core/auth/provider/AuthProvider.kt)
  with a typed [`AuthError`](../core/auth/src/commonMain/kotlin/com/littlebridge/nudgey/core/auth/model/AuthError.kt)
  for expected failures (invalid credentials, email in use, weak password, user not found, session expired).
  Anything else is mapped to `AuthError.Unknown`.

`AuthRepository` ([`DefaultAuthRepository`](../core/auth/src/commonMain/kotlin/com/littlebridge/nudgey/core/auth/repository/DefaultAuthRepository.kt))
orchestrates: calls the provider, persists the session via `SessionStore`, and exposes `authState`.
The app root renders `LoginScreen` when `Unauthenticated` and the main app when `Authenticated`.

---

## Swap providers in ONE line

Set `nudgey.authMode=provider`, then choose the provider in
[`app/.../di/AppModules.kt`](../app/src/main/kotlin/com/littlebridge/nudgey/di/AppModules.kt)
(the `AuthMode.PROVIDER ->` branch):

```kotlin
single<AuthProvider> {
    when (AppConfig.authMode) {
        AuthMode.ON_DEVICE -> LocalAuthProvider(get())
        AuthMode.PROVIDER -> FirebaseAuthProvider()  // shipped adapter
        AuthMode.OPEN -> StubAuthProvider()          // demo-only fallback
    }
}

// Firebase (already shipped):
// AuthMode.PROVIDER -> FirebaseAuthProvider()

// Supabase (KMP SDK):
// AuthMode.PROVIDER -> SupabaseAuthProvider(get())

// Custom API (Ktor):
// AuthMode.PROVIDER -> CustomApiAuthProvider(get())

// Cognito (per-platform SDKs → see below):
// AuthMode.PROVIDER -> AndroidCognitoAuthProvider(Amplify.Auth)
```

`StubAuthProvider` remains an in-memory demo used only by the `open` fallback; it is not the
current provider. The shipped `FirebaseAuthProvider` supports email/password and Google sign-in.
Sessions persist across launches via `SessionStore`.

---

## Adapter recipes

### 1. Custom REST API (Ktor) — fully multiplatform

Use the existing `:core:network` `HttpClientProvider`. A single `commonMain` implementation works on
Android + iOS.

```kotlin
// :core:auth (commonMain) — or a dedicated :auth:custom module
@Serializable private data class LoginRequest(val email: String, val password: String)
@Serializable private data class LoginResponse(val token: String, val refreshToken: String?, val user: UserDto)
@Serializable private data class UserDto(val id: String, val email: String, val name: String? = null)

class CustomApiAuthProvider(
    private val client: HttpClient,          // from HttpClientProvider.create()
    private val baseUrl: String = "https://api.yourservice.com",
) : AuthProvider {
    override val id = "custom"

    override suspend fun signIn(email: String, password: String): AuthSession {
        val res: LoginResponse = try {
            client.post("$baseUrl/auth/sign-in") {
                contentType(ContentType.Application.Json)
                setBody(LoginRequest(email, password))
            }.body()
        } catch (e: ClientRequestException) {
            throw AuthProviderException(
                if (e.response.status == HttpStatusCode.Unauthorized) AuthError.InvalidCredentials
                else AuthError.Unknown(e),
            )
        } catch (e: IOException) {
            throw AuthProviderException(AuthError.Network(e))
        }
        return res.toSession()
    }

    override suspend fun signUp(displayName: String, email: String, password: String): AuthSession { /* POST /auth/sign-up */ TODO() }
    override suspend fun refresh(session: AuthSession): AuthSession { /* POST /auth/refresh */ return session }
    override suspend fun signOut(session: AuthSession?) { /* POST /auth/sign-out (best effort) */ }
}

private fun LoginResponse.toSession() = AuthSession(
    user = AuthUser(id = user.id, email = user.email, displayName = user.name),
    accessToken = token,
    refreshToken = refreshToken,
)
```

Bind: `single<AuthProvider> { CustomApiAuthProvider(get<HttpClient>()) }` in the platform module
(or expose the provider as the app-facing binding in a small `:core:auth-custom` module).

### 2. Supabase Auth (supabase-kt, multiplatform)

```kotlin
dependencies { implementation("io.github.jan-tennert.supabase:gotrue-kt:<ver>") }

class SupabaseAuthProvider(private val auth: SupabaseAuth) : AuthProvider {
    override val id = "supabase"
    override suspend fun signIn(email: String, password: String): AuthSession =
        auth.signInWith(Email) { this.email = email; this.password = password }.toSession()
    override suspend fun signUp(displayName: String, email: String, password: String): AuthSession =
        auth.signUpWith(Email) { this.email = email; this.password = password }.toSession()
    override suspend fun refresh(session: AuthSession): AuthSession = session // SDK auto-refreshes
    override suspend fun signOut(session: AuthSession?) { auth.signOut() }
}
```

Map `CurrentSessionOrNull`/`UserSession` fields to `AuthSession`. One impl works on both platforms.

### 3. Firebase Auth

Firebase Auth is not Kotlin-Multiplatform native. Two supported shapes:

- **KMP wrapper:** use `dev.gitlive:firebase-auth` (Firebase Kotlin SDK) in `commonMain`:
  ```kotlin
  class FirebaseAuthProvider(private val auth: FirebaseAuth) : AuthProvider {
      override val id = "firebase"
      override suspend fun signIn(email: String, password: String): AuthSession {
          val result = try { auth.signInWithEmailAndPassword(email, password) }
          catch (e: FirebaseAuthException) { throw e.toAuthError() }
          return result.user.toSession(result.user.getIdToken(false)?.token ?: "")
      }
      override suspend fun signUp(displayName: String, email: String, password: String): AuthSession { /* createUserWithEmailAndPassword + updateProfile */ TODO() }
      override suspend fun refresh(session: AuthSession): AuthSession = session // SDK refreshes tokens
      override suspend fun signOut(session: AuthSession?) { auth.signOut() }
  }
  ```
- **Per-platform SDK:** if you prefer the official SDKs, implement `AuthProvider` twice —
  `AndroidFirebaseAuthProvider` (androidMain) and `IosFirebaseAuthProvider` (iosMain) — and bind the
  platform-appropriate one. The `AuthProvider` contract is identical, so callers are untouched.

### 4. AWS Cognito

Cognito SDKs (Amplify) are platform-specific, so use the **per-platform adapter** approach:
`AndroidCognitoAuthProvider : AuthProvider` in `androidMain` (Amplify Auth / SDK `InitiateAuth`),
`IosCognitoAuthProvider : AuthProvider` in `iosMain` (Amplify Swift). Both return the same
`AuthSession`; bind the one that matches the app shell. If you have a backend that wraps Cognito,
the Custom REST recipe above works from `commonMain` for both platforms.

---

## Session storage (harden for production)

`SessionStore` persists the session so users stay signed in:

- **Android:** [`SharedPreferencesSessionStore`](../core/auth/src/androidMain/kotlin/com/littlebridge/nudgey/core/auth/session/SharedPreferencesSessionStore.kt)
- **iOS:** [`UserDefaultsSessionStore`](../core/auth/src/iosMain/kotlin/com/littlebridge/nudgey/core/auth/session/UserDefaultsSessionStore.kt)

The **on-device** account lives separately in `LocalCredentialsStore` (same platform stores) as a
salted SHA-256 verifier. Both stores serialize via their codec objects.

For production, back both with **EncryptedSharedPreferences / Keystore** (Android) and **Keychain**
(iOS), and use a slow KDF (PBKDF2/scrypt/Argon2) for the passcode.

```kotlin
// app/.../di/AppModules.kt
single<SessionStore> { EncryptedSessionStore(androidContext()) }   // your hardened impl
```

---

## Token auth, auto-refresh & auto-logout (wired)

`AuthRepository` implements `TokenProvider` (from `:core:common`), so the network layer never imports
the auth module:

```kotlin
interface TokenProvider {
    fun accessToken(): String?
    suspend fun refreshAccessToken(): String?
    suspend fun onAuthenticationLost()
}
```

`:core:network` installs Ktor **Bearer** auth:
- `loadTokens` → `TokenProvider.accessToken()` (no header in `OPEN` mode).
- on `401` → `refreshAccessToken()` once; the original request is retried automatically.
- if refresh returns `null` → `onAuthenticationLost()` → `DefaultAuthRepository.signOut()` →
  `AuthState.Unauthenticated` → the app root shows `LoginScreen` (**auto-logout**).

Transient failures are retried separately with `HttpRequestRetry` (`retryOnServerErrors`, exponential
backoff, network exceptions). Analytics/Crashlytics receive an **opaque** user id
(`AuthIds.opaque(email)`), never the raw email.

---

## Auth-gated navigation (already wired)

- The app root shows `LoginScreen` for `Unauthenticated` and the main `NavHost` for `Authenticated`
  (`AuthState.Unknown` shows a loader during restore).
- **Deep links are inherently gated:** `DeepLinkController` stores the pending target, but only the
  authenticated `MainScaffold` consumes it. A `nudgey://settings` link received while signed out is
  applied right after sign-in.
- Need finer gating (roles, email verification)? Deny in the `DeepLinkGate` / a custom
  `DeepLinkResolver` bound in `navigationModule`.

---

## Testing

Because the seam is an interface, tests use a fake provider and a fake store — no network or vendor SDK:

```kotlin
class FakeAuthProvider : AuthProvider {
    override val id = "fake"
    override suspend fun signIn(email: String, password: String) =
        AuthSession(AuthUser("1", email), accessToken = "t")
    override suspend fun signUp(displayName: String, email: String, password: String) = signIn(email, password)
    override suspend fun refresh(session: AuthSession) = session
    override suspend fun signOut(session: AuthSession?) = Unit
}

val testModule = module {
    single<AuthProvider> { FakeAuthProvider() }
    single<SessionStore> { InMemorySessionStore() }
    single<AppDispatchers> { TestDispatchers() }
    single<AuthRepository> { DefaultAuthRepository(get(), get(), get()) }
}
```

---

## Checklist to go live

1. Pick a mode via `nudgey.authMode` (`open` / `on_device` / `provider`).
2. For `provider`, implement `AuthProvider` for your vendor and bind it (the `PROVIDER` branch).
3. Harden `SessionStore` + `LocalCredentialsStore` (EncryptedSharedPreferences / Keychain, slow KDF).
4. Verify token refresh against your backend (401 → refresh → retry, then logout on failure).
5. Gate sensitive deep links/features by role if needed (`DeepLinkGate`).
6. Remove the demo `StubAuthProvider` binding.
