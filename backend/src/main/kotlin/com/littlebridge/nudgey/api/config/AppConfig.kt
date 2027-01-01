package com.littlebridge.nudgey.api.config

data class AppConfig(
    val appEnv: String,
    val port: Int,
    val databaseUrl: String?,
    val databaseUser: String?,
    val databasePassword: String?,
    val databaseMaxPoolSize: Int,
    val dbMigrateOnStart: Boolean,
    val firebaseProjectId: String?,
    val firebaseServiceAccount: String?,
    val firebaseWebApiKey: String?,
    val authDevMode: Boolean,
    val internalJobsToken: String?,
    val supabaseUrl: String?,
    val supabaseStorageKey: String?,
    val exportBucket: String,
    val publicBaseUrl: String,
) {
    val databaseConfigured: Boolean get() = !databaseUrl.isNullOrBlank()

    init {
        // Dev auth bypasses token verification entirely. Only explicit dev/test
        // configs may enable it; production/prod/unknown must fail closed.
        if (authDevMode && appEnv != "dev" && appEnv != "test") {
            error("AUTH_DEV_MODE is only allowed when APP_ENV=dev")
        }
    }

    companion object {
        fun normalizeAppEnv(raw: String?): String = when (val value = raw?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }) {
            null -> "dev"
            "prod" -> "production"
            else -> value
        }

        fun fromEnv(env: (String) -> String? = System::getenv): AppConfig {
            val rawEnv = env("APP_ENV")?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
            val appEnv = normalizeAppEnv(rawEnv)
            val authDevMode = env("AUTH_DEV_MODE")?.equals("true", ignoreCase = true) == true
            // Require an explicit APP_ENV=dev to enable dev tokens; an omitted
            // APP_ENV must never silently enable an unauthenticated bypass.
            if (authDevMode && rawEnv != "dev") {
                error("AUTH_DEV_MODE requires APP_ENV=dev")
            }
            return AppConfig(
                appEnv = appEnv,
                port = env("PORT")?.toIntOrNull() ?: 8080,
                databaseUrl = normalizeJdbcUrl(env("DATABASE_URL")),
                databaseUser = env("DATABASE_USER")?.trim()?.takeIf { it.isNotEmpty() },
                databasePassword = env("DATABASE_PASSWORD")?.takeIf { it.isNotEmpty() },
                databaseMaxPoolSize = env("DATABASE_MAX_POOL_SIZE")?.toIntOrNull()?.coerceIn(1, 20) ?: 5,
                dbMigrateOnStart = env("DB_MIGRATE_ON_START")?.equals("true", ignoreCase = true) == true,
                firebaseProjectId = env("FIREBASE_PROJECT_ID")?.trim()?.takeIf { it.isNotEmpty() },
                firebaseServiceAccount = env("FIREBASE_SERVICE_ACCOUNT_JSON")?.trim()?.takeIf { it.isNotEmpty() },
                firebaseWebApiKey = env("FIREBASE_WEB_API_KEY")?.trim()?.takeIf { it.isNotEmpty() },
                authDevMode = authDevMode,
                internalJobsToken = env("INTERNAL_JOBS_TOKEN")?.trim()?.takeIf { it.isNotEmpty() },
                supabaseUrl = env("SUPABASE_URL")?.trim()?.trimEnd('/')?.takeIf { it.isNotBlank() },
                supabaseStorageKey = env("SUPABASE_STORAGE_KEY")?.trim()?.takeIf { it.isNotEmpty() },
                exportBucket = env("EXPORT_BUCKET")?.trim()?.takeIf { it.isNotEmpty() } ?: "nudgey-exports",
                publicBaseUrl = env("PUBLIC_BASE_URL")?.trim()?.trimEnd('/')?.takeIf { it.isNotBlank() }
                    ?: "https://nudgey.onrender.com",
            )
        }

        fun normalizeJdbcUrl(raw: String?): String? {
            val value = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            return when {
                value.startsWith("jdbc:postgresql://") -> value
                value.startsWith("postgres://") -> "jdbc:postgresql://" + value.removePrefix("postgres://")
                value.startsWith("postgresql://") -> "jdbc:postgresql://" + value.removePrefix("postgresql://")
                else -> value
            }
        }
    }
}
