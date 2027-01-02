package com.littlebridge.nudgey.api.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppConfigTest {
    @Test
    fun `production refuses dev auth mode`() {
        val error = assertFailsWith<IllegalStateException> {
            AppConfig.fromEnv(
                mapOf("APP_ENV" to "production", "AUTH_DEV_MODE" to "true")::get,
            )
        }
        assertTrue(error.message.orEmpty().contains("AUTH_DEV_MODE"))
    }

    @Test
    fun `production is allowed without dev auth mode`() {
        val config = AppConfig.fromEnv(mapOf("APP_ENV" to "production")::get)
        assertEquals("production", config.appEnv)
        assertFalse(config.authDevMode)
    }

    @Test
    fun `non-production may enable dev auth mode`() {
        val config = AppConfig.fromEnv(
            mapOf("APP_ENV" to "dev", "AUTH_DEV_MODE" to "true")::get,
        )
        assertTrue(config.authDevMode)
    }

    @Test
    fun `prod alias refuses dev auth mode`() {
        val error = assertFailsWith<IllegalStateException> {
            AppConfig.fromEnv(mapOf("APP_ENV" to "prod", "AUTH_DEV_MODE" to "true")::get)
        }
        assertTrue(error.message.orEmpty().contains("AUTH_DEV_MODE"))
        assertEquals("production", AppConfig.fromEnv(mapOf("APP_ENV" to "prod")::get).appEnv)
    }

    @Test
    fun `omitted APP_ENV refuses dev auth mode`() {
        val error = assertFailsWith<IllegalStateException> {
            AppConfig.fromEnv(mapOf("AUTH_DEV_MODE" to "true")::get)
        }
        assertTrue(error.message.orEmpty().contains("AUTH_DEV_MODE"))
    }

    @Test
    fun `defaults are safe for local development`() {
        val config = AppConfig.fromEnv { null }
        assertEquals("dev", config.appEnv)
        assertEquals(8080, config.port)
        assertNull(config.databaseUrl)
        assertFalse(config.databaseConfigured)
        assertFalse(config.dbMigrateOnStart)
        assertEquals(5, config.databaseMaxPoolSize)
        assertEquals("nudgey-exports", config.exportBucket)
        assertEquals("https://nudgey.onrender.com", config.publicBaseUrl)
        assertNull(config.internalJobsToken)
    }

    @Test
    fun `environment overrides are parsed and trimmed`() {
        val env = mapOf(
            "APP_ENV" to " production ",
            "PORT" to "9090",
            "DATABASE_URL" to "postgres://user:pass@db.example.com:5432/nudgey",
            "DATABASE_USER" to " api ",
            "DATABASE_PASSWORD" to "secret",
            "DATABASE_MAX_POOL_SIZE" to "25",
            "DB_MIGRATE_ON_START" to "TRUE",
            "FIREBASE_PROJECT_ID" to " project ",
            "FIREBASE_SERVICE_ACCOUNT_JSON" to "{\"type\":\"service_account\"}",
            "FIREBASE_WEB_API_KEY" to " key ",
            "AUTH_DEV_MODE" to "false",
            "INTERNAL_JOBS_TOKEN" to " token ",
            "SUPABASE_URL" to "https://example.supabase.co/",
            "SUPABASE_STORAGE_KEY" to " storage ",
            "EXPORT_BUCKET" to " bucket ",
            "PUBLIC_BASE_URL" to "https://api.example.com/",
        )
        val config = AppConfig.fromEnv(env::get)
        assertEquals("production", config.appEnv)
        assertEquals(9090, config.port)
        assertEquals("jdbc:postgresql://user:pass@db.example.com:5432/nudgey", config.databaseUrl)
        assertTrue(config.databaseConfigured)
        assertEquals("api", config.databaseUser)
        assertEquals("secret", config.databasePassword)
        assertEquals(20, config.databaseMaxPoolSize)
        assertTrue(config.dbMigrateOnStart)
        assertEquals("project", config.firebaseProjectId)
        assertEquals("{\"type\":\"service_account\"}", config.firebaseServiceAccount)
        assertEquals("key", config.firebaseWebApiKey)
        assertEquals("token", config.internalJobsToken)
        assertEquals("https://example.supabase.co", config.supabaseUrl)
        assertEquals("storage", config.supabaseStorageKey)
        assertEquals("bucket", config.exportBucket)
        assertEquals("https://api.example.com", config.publicBaseUrl)
    }

    @Test
    fun `pool size is clamped and blank values fall back`() {
        val low = AppConfig.fromEnv(
            mapOf(
                "APP_ENV" to " ",
                "DATABASE_MAX_POOL_SIZE" to "0",
                "DATABASE_USER" to " ",
                "DATABASE_PASSWORD" to "",
                "FIREBASE_PROJECT_ID" to "",
                "INTERNAL_JOBS_TOKEN" to " ",
                "SUPABASE_URL" to " ",
                "PUBLIC_BASE_URL" to " ",
            )::get,
        )
        assertEquals("dev", low.appEnv)
        assertEquals(1, low.databaseMaxPoolSize)
        assertNull(low.databaseUser)
        assertNull(low.databasePassword)
        assertNull(low.firebaseProjectId)
        assertNull(low.internalJobsToken)
        assertNull(low.supabaseUrl)
        assertEquals("https://nudgey.onrender.com", low.publicBaseUrl)

        val high = AppConfig.fromEnv(mapOf("DATABASE_MAX_POOL_SIZE" to "999")::get)
        assertEquals(20, high.databaseMaxPoolSize)
    }

    @Test
    fun `jdbc urls are normalized across supported forms`() {
        assertNull(AppConfig.normalizeJdbcUrl(null))
        assertNull(AppConfig.normalizeJdbcUrl("   "))
        assertEquals("jdbc:postgresql://localhost:5432/db", AppConfig.normalizeJdbcUrl("jdbc:postgresql://localhost:5432/db"))
        assertEquals("jdbc:postgresql://localhost:5432/db", AppConfig.normalizeJdbcUrl("postgres://localhost:5432/db"))
        assertEquals("jdbc:postgresql://localhost:5432/db", AppConfig.normalizeJdbcUrl("postgresql://localhost:5432/db"))
        assertEquals("jdbc:custom://host/db", AppConfig.normalizeJdbcUrl("jdbc:custom://host/db"))
        assertEquals("jdbc:postgresql://host/db", AppConfig.normalizeJdbcUrl("  postgresql://host/db  "))
    }
}
