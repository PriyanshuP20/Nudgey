package com.littlebridge.samplecodebase.core.network.api

import com.littlebridge.samplecodebase.core.network.dto.PostDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

/** Declarative definition of the remote API surface. */
class PostApi(
    private val client: HttpClient,
    private val baseUrl: String,
) {
    suspend fun getPosts(): List<PostDto> =
        client.get("$baseUrl/posts").body()
}
