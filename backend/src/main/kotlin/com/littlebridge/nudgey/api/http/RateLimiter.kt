package com.littlebridge.nudgey.api.http

import io.ktor.http.HttpHeaders
import io.ktor.server.application.ApplicationCall
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

data class RateDecision(
    val allowed: Boolean,
    val limit: Int,
    val remaining: Int,
    val resetEpochSeconds: Long,
)

class RateLimiter {
    private val buckets = ConcurrentHashMap<String, Bucket>()

    fun hit(key: String, limit: Int, windowSeconds: Long): RateDecision {
        val now = Instant.now().epochSecond
        val bucket = buckets.computeIfAbsent(key) { Bucket(now, 0) }
        synchronized(bucket) {
            if (now >= bucket.resetAt) {
                bucket.resetAt = now + windowSeconds
                bucket.count = 0
            }
            bucket.count++
            val remaining = (limit - bucket.count).coerceAtLeast(0)
            return RateDecision(
                allowed = bucket.count <= limit,
                limit = limit,
                remaining = remaining,
                resetEpochSeconds = bucket.resetAt,
            )
        }
    }

    private data class Bucket(var resetAt: Long, var count: Int)
}

suspend fun ApplicationCall.enforceRate(
    limiter: RateLimiter,
    userId: String,
    bucket: String,
    limit: Int,
    windowSeconds: Long,
) {
    val decision = limiter.hit("$userId:$bucket", limit, windowSeconds)
    response.headers.append("X-RateLimit-Limit", decision.limit.toString())
    response.headers.append("X-RateLimit-Remaining", decision.remaining.toString())
    response.headers.append("X-RateLimit-Reset", decision.resetEpochSeconds.toString())
    if (!decision.allowed) {
        val retryAfter = (decision.resetEpochSeconds - Instant.now().epochSecond).coerceAtLeast(1)
        response.headers.append(HttpHeaders.RetryAfter, retryAfter.toString())
        throw ApiException(
            io.ktor.http.HttpStatusCode.TooManyRequests,
            "E-RATE-LIMITED",
            "Too many requests",
            "Retry after $retryAfter seconds.",
        )
    }
}
