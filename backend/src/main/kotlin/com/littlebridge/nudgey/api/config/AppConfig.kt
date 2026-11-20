package com.littlebridge.nudgey.api.config

private val defaultDashboardOrigins = listOf(
    "http://localhost:3000",
    "http://127.0.0.1:3000",
    "https://nudgey-littlebridge.web.app",
    "https://nudgey-littlebridge.firebaseapp.com",
)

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
    val dashboardOrigins: List<String> = defaultDashboardOrigins,
) {
    val databaseConfigured: Boolean get() = !databaseUrl.isNullOrBlank()

    init {
        // Dev auth bypasses token verification entirely. It must never be
        // possible to start a production process with that switch enabled.
        if (appEnv.equals("production", ignoreCase = true) && authDevMode) {
            error("AUTH_DEV_MODE must not be enabled when APP_ENV=production")
        }
    }

    companion object {
        fun fromEnv(env: (String) -> String? = System::getenv): AppConfig {
            val appEnv = env("APP_ENV")?.trim()?.ifBlank { null } ?: "dev"
            return AppConfig(
                appEnv = appEnv,
                port = env("PORT")?.toIntOrNull() ?: 8080,
                databaseUrl = normalizeJdbcUrl(env("DATABASE_URL")),
                databaseUser = env("DATABASE_USER")?.takeIf { it.isNotBlank() },
                databasePassword = env("DATABASE_PASSWORD")?.takeIf { it.isNotBlank() },
                databaseMaxPoolSize = env("DATABASE_MAX_POOL_SIZE")?.toIntOrNull()?.coerceIn(1, 20) ?: 5,
                dbMigrateOnStart = env("DB_MIGRATE_ON_START")?.equals("true", ignoreCase = true) == true,
                firebaseProjectId = env("FIREBASE_PROJECT_ID")?.takeIf { it.isNotBlank() },
                firebaseServiceAccount = env("FIREBASE_SERVICE_ACCOUNT_JSON")?.takeIf { it.isNotBlank() },
                firebaseWebApiKey = env("FIREBASE_WEB_API_KEY")?.takeIf { it.isNotBlank() },
                authDevMode = env("AUTH_DEV_MODE")?.equals("true", ignoreCase = true) == true,
                internalJobsToken = env("INTERNAL_JOBS_TOKEN")?.takeIf { it.isNotBlank() },
                supabaseUrl = env("SUPABASE_URL")?.trim()?.trimEnd('/')?.takeIf { it.isNotBlank() },
                supabaseStorageKey = env("SUPABASE_STORAGE_KEY")?.takeIf { it.isNotBlank() },
                exportBucket = env("EXPORT_BUCKET")?.takeIf { it.isNotBlank() } ?: "nudgey-exports",
                publicBaseUrl = env("PUBLIC_BASE_URL")?.trim()?.trimEnd('/')?.takeIf { it.isNotBlank() }
                    ?: "https://nudgey.onrender.com",
                dashboardOrigins = env("DASHBOARD_ORIGINS")
                    ?.split(',')
                    ?.map { it.trim() }
                    ?.filter { it.isNotEmpty() }
                    ?: defaultDashboardOrigins,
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
