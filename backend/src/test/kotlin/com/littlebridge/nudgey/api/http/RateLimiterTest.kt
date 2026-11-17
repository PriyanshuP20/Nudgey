package com.littlebridge.nudgey.api.http

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RateLimiterTest {
    @Test
    fun `allows up to the limit then rejects until the window resets`() {
        var now = 1_000L
        val limiter = RateLimiter(clock = { now })

        repeat(3) { attempt ->
            val decision = limiter.hit("user:route", limit = 3, windowSeconds = 60)
            assertTrue(decision.allowed, "attempt ${attempt + 1} should be allowed")
        }
        val limited = limiter.hit("user:route", limit = 3, windowSeconds = 60)
        assertFalse(limited.allowed)
        assertEquals(0, limited.remaining)

        now += 61
        assertTrue(limiter.hit("user:route", limit = 3, windowSeconds = 60).allowed)
    }

    @Test
    fun `keeps independent buckets per key`() {
        var now = 10L
        val limiter = RateLimiter(clock = { now })

        limiter.hit("a", limit = 1, windowSeconds = 60)
        assertFalse(limiter.hit("a", limit = 1, windowSeconds = 60).allowed)
        assertTrue(limiter.hit("b", limit = 1, windowSeconds = 60).allowed)
    }

    @Test
    fun `evicts idle buckets`() {
        var now = 0L
        val limiter = RateLimiter(maxBuckets = 10, idleTtlSeconds = 10, clock = { now })

        limiter.hit("a", limit = 1, windowSeconds = 600)
        limiter.hit("b", limit = 1, windowSeconds = 600)
        assertEquals(2, limiter.bucketCount())

        now += 11
        limiter.hit("c", limit = 1, windowSeconds = 600)

        assertEquals(1, limiter.bucketCount())
    }

    @Test
    fun `bucket count stays bounded under unique-key churn`() {
        var now = 0L
        val limiter = RateLimiter(maxBuckets = 10, clock = { now })

        repeat(100) { index ->
            now += 1
            limiter.hit("anonymous-$index", limit = 5, windowSeconds = 60)
        }

        assertTrue(limiter.bucketCount() <= 10, "bucket count was ${limiter.bucketCount()}")
    }
}
