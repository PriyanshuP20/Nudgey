package com.littlebridge.nudgey.feature.auth

import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GoogleTokenRequestTest {

    @Test
    fun `timeout is an error and never a user cancellation`() = runTest {
        var errors = 0
        val result = requestGoogleToken(
            onRequestGoogleIdToken = {
                delay(10_000)
                "token"
            },
            onError = { errors++ },
            timeoutMs = 1_000,
        )

        assertEquals(GoogleTokenResult.Error, result)
        assertEquals(1, errors)
    }

    @Test
    fun `a dismissed prompt stays a cancellation`() = runTest {
        var errors = 0
        val result = requestGoogleToken(
            onRequestGoogleIdToken = { null },
            onError = { errors++ },
        )

        assertEquals(GoogleTokenResult.Cancelled, result)
        assertEquals(0, errors)
    }

    @Test
    fun `a credential failure is reported once`() = runTest {
        var errors = 0
        val result = requestGoogleToken(
            onRequestGoogleIdToken = { error("credential failed") },
            onError = { errors++ },
        )

        assertEquals(GoogleTokenResult.Error, result)
        assertEquals(1, errors)
    }

    @Test
    fun `a token is passed through`() = runTest {
        var errors = 0
        val result = requestGoogleToken(
            onRequestGoogleIdToken = { "id-token" },
            onError = { errors++ },
        )

        assertEquals(GoogleTokenResult.Token("id-token"), result)
        assertEquals(0, errors)
    }
}
