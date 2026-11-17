package com.littlebridge.nudgey.api.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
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
}
