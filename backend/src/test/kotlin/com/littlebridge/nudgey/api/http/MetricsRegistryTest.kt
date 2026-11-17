package com.littlebridge.nudgey.api.http

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MetricsRegistryTest {
    @Test
    fun `normalizes identifiers to keep the route map bounded`() {
        assertEquals(
            "GET /v1/missions/:id/claim",
            MetricsRegistry.normalize("get", "/v1/missions/2f6c1f0e-8a2b-4c3d-9e4f-123456789abc/claim"),
        )
        assertEquals("GET /v1/items/:id", MetricsRegistry.normalize("GET", "/v1/items/42"))
        assertEquals("GET /v1/content/config", MetricsRegistry.normalize("GET", "/v1/content/config"))
    }

    @Test
    fun `aggregates requests errors and route timings`() {
        val registry = MetricsRegistry()
        registry.record("GET", "/v1/healthz", 200, 2_000_000)
        registry.record("GET", "/v1/healthz", 200, 4_000_000)
        registry.record("GET", "/v1/missions/42/claim", 500, 8_000_000)

        val snapshot = registry.snapshot()

        assertEquals(3, snapshot.requests)
        assertEquals(1, snapshot.errors)
        assertEquals(mapOf("200" to 2L, "500" to 1L), snapshot.byStatus)
        assertEquals(2, snapshot.routes.size)
        val health = snapshot.routes.first { it.route == "GET /v1/healthz" }
        assertEquals(2, health.requests)
        assertEquals(3.0, health.avgMillis)
        assertEquals(4.0, health.maxMillis)
        assertTrue(snapshot.routes.first().requests >= snapshot.routes.last().requests)
    }
}
