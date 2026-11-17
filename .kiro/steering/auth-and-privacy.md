---
inclusion: fileMatch
fileMatchPattern: "**/core/auth/**,**/core/analytics/**,**/core/analytics-firebase/**,**/NudgeyApp.kt"
---
# Auth & Privacy Steering

## Auth modes (one flag)

`nudgey.authMode` = `open` | `on_device` | `provider` (README / `docs/AUTH.md`).

- `open` → `NoAuthRepository` (guest, no login, no token header).
- `on_device` → `LocalAuthProvider` (offline local account).
- `provider` → remote `AuthProvider`; the shipped adapter is Firebase. The current workspace uses this
  mode.

## Rules

1. **Depend on `AuthRepository`, never on a vendor SDK** in features.
2. **Token handling is automatic.** `AuthRepository` implements `TokenProvider`; the Ktor client loads
   the token, refreshes on `401`, and calls `onAuthenticationLost()` (auto-logout) when refresh fails.
   Do not add `Authorization` headers or refresh loops manually.
3. **All auth I/O returns `ApiState<AuthSession>`**; `AuthError` is an `AppError` subtype.
4. **Never send PII to telemetry.** Use `AuthIds.opaque(email)`; never pass an email, token, or user
   content as an analytics user id / event param / crash key.
5. **Session persistence** goes through `SessionStore` (and `LocalCredentialsStore` for on-device).
   Production must use Keystore/Keychain + a slow KDF (see roadmap) — do not store raw secrets in prefs.
6. **Provider adapters** implement `AuthProvider` and throw `AuthProviderException(AuthError.…)` for
   expected failures; unexpected throwables are mapped to `AuthError.Unknown`.

## Adding a provider

```kotlin
class MyVendorAuthProvider(...) : AuthProvider {
    override val id = "myvendor"
    override suspend fun signIn(email: String, password: String): AuthSession { /* map vendor → AuthSession */ }
    override suspend fun signUp(displayName: String, email: String, password: String): AuthSession { /* … */ }
    override suspend fun refresh(session: AuthSession): AuthSession { /* … */ }
    override suspend fun signOut(session: AuthSession?) { /* … */ }
}

// :app platformModule
single<AuthProvider> {
    when (AppConfig.authMode) {
        AuthMode.PROVIDER -> FirebaseAuthProvider() // shipped; replace for another vendor
        AuthMode.ON_DEVICE -> LocalAuthProvider(get())
        AuthMode.OPEN -> StubAuthProvider() // demo-only fallback
    }
}
```

## Telemetry

- Use `AnalyticsService` / `CrashReporter`; never call vendor SDKs from features.
- `logEvent(name, params)` — names are `snake_case`; params are primitives, no PII.
- `recordException` for non-fatals with `context` keys that are non-sensitive.
- Do not log `app_open` before consent in regions that require opt-in (consent gating is on the roadmap).

## Do / Don't

- ✅ `analytics.logEvent("order_created", mapOf("item_count" to n))`
- ❌ `analytics.logEvent(user.email, …)` or `crashReporter.setUserId(email)`
- ✅ `crashReporter.recordException(t, mapOf("screen" to "checkout"))`
- ❌ logging tokens, passwords, or full API responses
- ✅ `authRepository.signIn(...)` → `ApiState`
- ❌ feature importing `FirebaseAuth` directly
