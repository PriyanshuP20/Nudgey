package com.littlebridge.nudgey.core.network.api.nudgey

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals

class NudgeyApiDeletionTest {
    @Test
    fun `delete account returns job status token and status poll sends it`() = runTest {
        var observedStatusToken: String? = null
        val engine = MockEngine { request ->
            val path = request.url.encodedPath
            when {
                request.method == HttpMethod.Delete && path.endsWith("/v1/me") -> respond(
                    content = """{"data":{"jobId":"job-1","statusToken":"status-token-1"}}""",
                    status = HttpStatusCode.Accepted,
                    headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                )
                request.method == HttpMethod.Get && path.endsWith("/v1/me/deletion/job-1") -> {
                    observedStatusToken = request.headers["X-Deletion-Token"]
                    respond(
                        content = """{"data":{"status":"done","requestedAtEpochMillis":123}}""",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
                    )
                }
                else -> error("Unexpected request: ${request.method} $path")
            }
        }
        val client = HttpClient(engine) {
            expectSuccess = true
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true; isLenient = true; encodeDefaults = true })
            }
        }
        try {
            val api = NudgeyApi(client, "https://nudgey.example")
            val started = api.deleteAccount("Deleted from Settings", "idem-key")
            assertEquals("job-1", started.jobId)
            assertEquals("status-token-1", started.statusToken)
            val status = api.deletionStatus(started.jobId, started.statusToken)
            assertEquals("done", status.status)
            assertEquals("status-token-1", observedStatusToken)
        } finally {
            client.close()
        }
    }
}
