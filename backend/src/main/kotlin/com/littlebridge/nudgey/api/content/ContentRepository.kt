package com.littlebridge.nudgey.api.content

import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.json
import com.littlebridge.nudgey.api.db.queryList
import com.littlebridge.nudgey.api.db.queryOne
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import java.sql.Connection

class ContentRepository(private val json: Json) {
    fun revisions(connection: Connection): Map<String, Int> =
        connection.prepareStatement("SELECT kind, revision FROM content_revisions")
            .queryList { it.getString("kind") to it.getInt("revision") }
            .toMap()

    fun revision(connection: Connection, kind: String): Int? =
        connection.prepareStatement("SELECT revision FROM content_revisions WHERE kind = ?")
            .bind(kind).queryOne { it.getInt("revision") }

    fun payload(connection: Connection, kind: String, revision: Int): String? =
        connection.prepareStatement(
            "SELECT payload FROM content_payloads WHERE kind = ? AND revision = ?",
        ).bind(kind, revision).queryOne { it.json("payload") }

    fun array(connection: Connection, kind: String): Pair<Int, List<JsonObject>> {
        val revision = revision(connection, kind) ?: return 0 to emptyList()
        val raw = payload(connection, kind, revision) ?: return revision to emptyList()
        val items = json.parseToJsonElement(raw).jsonArray.map { it.jsonObject }
        return revision to items
    }

    fun config(connection: Connection): Pair<Int, JsonObject> {
        val revision = revision(connection, "config") ?: return 0 to JsonObject(emptyMap())
        val raw = payload(connection, "config", revision) ?: return revision to JsonObject(emptyMap())
        return revision to json.parseToJsonElement(raw).jsonObject
    }

    fun hasActivity(connection: Connection, activityId: String): Boolean {
        val (_, items) = array(connection, "activities")
        return items.any { it["id"]?.toString()?.trim('"') == activityId }
    }

    fun activityIds(connection: Connection): Set<String> {
        val (_, items) = array(connection, "activities")
        return items.mapNotNull { it["id"]?.toString()?.trim('"') }.toSet()
    }
}
