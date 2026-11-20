package com.littlebridge.nudgey.api.content

import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.util.ApiTime
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

class ContentService(
    private val database: Database,
    private val json: Json,
    private val repository: ContentRepository = ContentRepository(json),
) {
    fun bootstrap(): BootstrapResponse {
        database.requireOperational()
        return database.withConnection { connection ->
            val revisions = repository.revisions(connection)
            BootstrapResponse(
                revisions = RevisionBundle(
                    activities = revisions["activities"] ?: 0,
                    missions = revisions["missions"] ?: 0,
                    quotes = revisions["quotes"] ?: 0,
                    reminderTemplates = revisions["reminder_templates"] ?: 0,
                    config = revisions["config"] ?: 0,
                ),
                serverTimeEpochMillis = ApiTime.nowMillis(),
            )
        }
    }

    fun activities(category: String?, energy: String?, durationBand: String?): Pair<ContentListResponse, String> {
        database.requireOperational()
        return database.withConnection { connection ->
            val (revision, items) = repository.array(connection, "activities")
            val filtered = items.filter { item ->
                val categoryValue = item["category"]?.jsonPrimitive?.content
                val energyValue = item["energy"]?.jsonPrimitive?.content
                val duration = item["durationMinutes"]?.jsonPrimitive?.int ?: 0
                (category.isNullOrBlank() || categoryValue == category.uppercase()) &&
                    (energy.isNullOrBlank() || energyValue == energy.uppercase()) &&
                    (durationBand.isNullOrBlank() || durationMatches(durationBand, duration))
            }
            ContentListResponse(revision, filtered) to etag("activities", revision)
        }
    }

    fun missions(): Pair<ContentListResponse, String> {
        database.requireOperational()
        return list("missions", "missions")
    }

    fun quotes(): Pair<ContentListResponse, String> {
        database.requireOperational()
        return list("quotes", "quotes")
    }

    fun reminderTemplates(): Pair<ContentListResponse, String> {
        database.requireOperational()
        return list("reminder_templates", "reminder-templates")
    }

    fun config(): Pair<JsonObject, String> {
        database.requireOperational()
        return database.withConnection { connection ->
            val (revision, payload) = repository.config(connection)
            val body = buildJsonObject {
                put("revision", revision)
                payload.forEach { (key, value) -> put(key, value) }
            }
            body to etag("config", revision)
        }
    }

    fun activityExists(activityId: String): Boolean {
        database.requireOperational()
        return database.withConnection { connection -> repository.hasActivity(connection, activityId) }
    }

    private fun list(kind: String, etagName: String): Pair<ContentListResponse, String> =
        database.withConnection { connection ->
            val (revision, items) = repository.array(connection, kind)
            ContentListResponse(revision, items) to etag(etagName, revision)
        }

    fun etagMatches(header: String?, etag: String): Boolean {
        val normalizedEtag = etag.removePrefix("W/")
        return header?.split(',')
            ?.map { it.trim().removePrefix("W/") }
            ?.any { it == normalizedEtag || it == "*" } == true
    }

    private fun etag(kind: String, revision: Int): String = "\"$kind-$revision\""

    private fun durationMatches(band: String, minutes: Int): Boolean = when (band.lowercase()) {
        "short" -> minutes <= 10
        "medium" -> minutes in 11..20
        "long" -> minutes > 20
        else -> false
    }
}
