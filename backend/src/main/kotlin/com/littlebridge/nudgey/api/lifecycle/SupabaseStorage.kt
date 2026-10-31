package com.littlebridge.nudgey.api.lifecycle

import com.littlebridge.nudgey.api.config.AppConfig
import org.slf4j.LoggerFactory
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

class SupabaseStorage(private val config: AppConfig) {
    private val log = LoggerFactory.getLogger(SupabaseStorage::class.java)
    private val client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()

    val configured: Boolean
        get() = !config.supabaseUrl.isNullOrBlank() && !config.supabaseStorageKey.isNullOrBlank()

    fun upload(path: String, body: ByteArray): Boolean {
        val base = config.supabaseUrl ?: return false
        val key = config.supabaseStorageKey ?: return false
        return try {
            val request = HttpRequest.newBuilder()
                .uri(URI.create("$base/storage/v1/object/${config.exportBucket}/$path"))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer $key")
                .header("Content-Type", "application/json")
                .header("x-upsert", "true")
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build()
            val response = client.send(request, HttpResponse.BodyHandlers.ofString())
            if (response.statusCode() !in 200..299) {
                log.warn("Supabase upload returned {}: {}", response.statusCode(), response.body().take(300))
            }
            response.statusCode() in 200..299
        } catch (t: Throwable) {
            log.warn("Supabase upload failed: {}", t.message)
            false
        }
    }

    fun delete(path: String): Boolean {
        val base = config.supabaseUrl ?: return false
        val key = config.supabaseStorageKey ?: return false
        return try {
            val request = HttpRequest.newBuilder()
                .uri(URI.create("$base/storage/v1/object/${config.exportBucket}/$path"))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer $key")
                .DELETE()
                .build()
            val response = client.send(request, HttpResponse.BodyHandlers.ofString())
            response.statusCode() in 200..299 || response.statusCode() == 404
        } catch (t: Throwable) {
            log.warn("Supabase delete failed: {}", t.message)
            false
        }
    }

    fun signedUrl(path: String, expiresInSeconds: Long = 86_400): String? {
        val base = config.supabaseUrl ?: return null
        val key = config.supabaseStorageKey ?: return null
        return try {
            val body = """{"expiresIn":$expiresInSeconds}"""
            val request = HttpRequest.newBuilder()
                .uri(URI.create("$base/storage/v1/object/sign/${config.exportBucket}/$path"))
                .timeout(Duration.ofSeconds(30))
                .header("Authorization", "Bearer $key")
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build()
            val response = client.send(request, HttpResponse.BodyHandlers.ofString())
            if (response.statusCode() !in 200..299) {
                log.warn("Supabase sign returned {}: {}", response.statusCode(), response.body().take(300))
                return null
            }
            val signed = Regex("\"signedURL\"\\s*:\\s*\"([^\"]+)\"")
                .find(response.body())?.groupValues?.getOrNull(1)?.replace("\\/", "/")
                ?: return null
            if (signed.startsWith("http")) signed else "$base/storage/v1$signed"
        } catch (t: Throwable) {
            log.warn("Supabase sign failed: {}", t.message)
            null
        }
    }
}
