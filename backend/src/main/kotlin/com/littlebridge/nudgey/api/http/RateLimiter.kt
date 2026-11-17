package com.littlebridge.nudgey.api.http

import io.ktor.http.HttpHeaders
import io.ktor.server.application.ApplicationCall
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

data class RateDecision(
    val allowed: Boolean,
    val limit: Int,
    val remaining: Int,
    val resetEpochSeconds: Long,
)

/**
 * Process-local fixed-window rate limiter.
 *
 * Buckets are bounded and idle buckets are evicted so anonymous traffic cannot
 * grow memory without limit. This is still per instance: a multi-instance
 * deployment needs a shared store or edge limiter (tracked separately).
 */
class RateLimiter(
    private val maxBuckets: Int = DEFAULT_MAX_BUCKETS,
    private val idleTtlSeconds: Long = DEFAULT_IDLE_TTL_SECONDS,
    private val clock: () -> Long = { Instant.now().epochSecond },
) {
    init {
        require(maxBuckets > 0) { "maxBuckets must be positive" }
        require(idleTtlSeconds > 0) { "idleTtlSeconds must be positive" }
    }

    private val buckets = ConcurrentHashMap<String, Bucket>()
    private val hits = AtomicLong()

    @Volatile
    private var nextSweepAt = 0L

    fun hit(key: String, limit: Int, windowSeconds: Long): RateDecision {
        require(limit > 0) { "limit must be positive" }
        require(windowSeconds > 0) { "windowSeconds must be positive" }
        val now = clock()
        val bucket = buckets.computeIfAbsent(key) { Bucket(resetAt = now, count = 0, lastSeenAt = now) }
        if (buckets.size > maxBuckets || now >= nextSweepAt || hits.incrementAndGet() % SWEEP_EVERY == 0L) {
            evict(now)
        }
        synchronized(bucket) {
            if (now >= bucket.resetAt) {
                bucket.resetAt = now + windowSeconds
                bucket.count = 0
            }
            bucket.count++
            bucket.lastSeenAt = now
            val remaining = (limit - bucket.count).coerceAtLeast(0)
            return RateDecision(
                allowed = bucket.count <= limit,
                limit = limit,
                remaining = remaining,
                resetEpochSeconds = bucket.resetAt,
            )
        }
    }

    internal fun bucketCount(): Int = buckets.size

    private fun evict(now: Long) {
        nextSweepAt = now + minOf(idleTtlSeconds, MAX_SWEEP_INTERVAL_SECONDS)
        buckets.entries.removeIf { (_, bucket) -> now - bucket.lastSeenAt > idleTtlSeconds }
        val excess = buckets.size - maxBuckets
        if (excess <= 0) return
        // Least-recently-seen buckets go first. This is best-effort under
        // concurrent inserts but keeps the map from growing without bound.
        buckets.entries
            .sortedBy { it.value.lastSeenAt }
            .take(excess)
            .forEach { (key, bucket) -> buckets.remove(key, bucket) }
    }

    private data class Bucket(
        var resetAt: Long,
        var count: Int,
        @Volatile var lastSeenAt: Long,
    )

    private companion object {
        const val DEFAULT_MAX_BUCKETS = 10_000
        const val DEFAULT_IDLE_TTL_SECONDS = 3_600L
        const val SWEEP_EVERY = 256L
        const val MAX_SWEEP_INTERVAL_SECONDS = 300L
    }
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
