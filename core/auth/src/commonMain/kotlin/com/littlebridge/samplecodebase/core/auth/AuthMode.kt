package com.littlebridge.samplecodebase.core.auth

/**
 * How authentication behaves for the whole app. Selected by a single flag in the
 * app (see `AppConfig` / `samplecodebase.authMode`).
 */
enum class AuthMode {
    /** Open application: no login, no auth gate. A guest session is always active. */
    OPEN,

    /** Fully local, on-device authentication. Accounts live only on this device. */
    ON_DEVICE,

    /** Remote provider via the pluggable AuthProvider seam (Firebase/Cognito/Supabase/custom). */
    PROVIDER,
}
