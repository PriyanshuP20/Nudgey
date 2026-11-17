package com.littlebridge.nudgey.api.http

import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import kotlinx.serialization.Serializable

/**
 * Process-local golden-signal counters. This is a foundation for a metrics
 * exporter/dashboard; it deliberately avoids unbounded per-request storage.
 */
class MetricsRegistry(
    private val startedAtMillis: Long = System.currentTimeMillis(),
) {
    private val requests = AtomicLong()
    private val errors = AtomicLong()
    private val byStatus = ConcurrentHashMap<Int, AtomicLong>()
    private val routes = ConcurrentHashMap<String, RouteMetrics>()

    fun record(method: String, path: String, status: Int, durationNanos: Long) {
        requests.incrementAndGet()
        if (status >= 500) errors.incrementAndGet()
        byStatus.computeIfAbsent(status) { AtomicLong() }.incrementAndGet()
        val route = normalize(method, path)
        routes.computeIfAbsent(route) { RouteMetrics() }.record(status, durationNanos)
    }

    fun snapshot(): MetricsSnapshot {
        val now = System.currentTimeMillis()
        return MetricsSnapshot(
            requests = requests.get(),
            errors = errors.get(),
            byStatus = byStatus.entries.associate { it.key.toString() to it.value.get() }.toSortedMap(),
            routes = routes.entries
                .map { (route, metrics) -> metrics.snapshot(route) }
                .sortedByDescending { it.requests },
            uptimeSeconds = (now - startedAtMillis) / 1_000,
        )
    }

    private class RouteMetrics {
        private val count = AtomicLong()
        private val failures = AtomicLong()
        private val totalNanos = AtomicLong()
        private val maxNanos = AtomicLong()

        fun record(status: Int, durationNanos: Long) {
            count.incrementAndGet()
            if (status >= 500) failures.incrementAndGet()
            totalNanos.addAndGet(durationNanos)
            maxNanos.accumulateAndGet(durationNanos) { left, right -> maxOf(left, right) }
        }

        fun snapshot(route: String): RouteMetricsSnapshot {
            val total = count.get()
            return RouteMetricsSnapshot(
                route = route,
                requests = total,
                errors = failures.get(),
                avgMillis = if (total == 0L) 0.0 else totalNanos.get().toDouble() / total / 1_000_000.0,
                maxMillis = maxNanos.get().toDouble() / 1_000_000.0,
            )
        }
    }

    companion object {
        private val uuid = Regex("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")

        /** Collapses identifier segments so the route map stays bounded. */
        fun normalize(method: String, path: String): String {
            val normalized = path.split('/').joinToString("/") { segment ->
                when {
                    segment.isEmpty() -> segment
                    uuid.matches(segment) -> ":id"
                    segment.toLongOrNull() != null -> ":id"
                    else -> segment
                }
            }
            return "${method.uppercase()} $normalized"
        }
    }
}

@Serializable
data class MetricsSnapshot(
    val requests: Long,
    val errors: Long,
    val byStatus: Map<String, Long>,
    val routes: List<RouteMetricsSnapshot>,
    val uptimeSeconds: Long,
)

@Serializable
data class RouteMetricsSnapshot(
    val route: String,
    val requests: Long,
    val errors: Long,
    val avgMillis: Double,
    val maxMillis: Double,
)
