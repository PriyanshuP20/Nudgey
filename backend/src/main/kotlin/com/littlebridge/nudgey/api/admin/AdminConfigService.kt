package com.littlebridge.nudgey.api.admin

import com.littlebridge.nudgey.api.db.Database
import com.littlebridge.nudgey.api.db.bind
import com.littlebridge.nudgey.api.db.epochMillisOrNull
import com.littlebridge.nudgey.api.db.jsonb
import com.littlebridge.nudgey.api.db.queryList
import com.littlebridge.nudgey.api.db.queryOne
import com.littlebridge.nudgey.api.db.update
import com.littlebridge.nudgey.api.db.uuid
import com.littlebridge.nudgey.api.http.ApiException
import com.littlebridge.nudgey.api.http.badRequest
import com.littlebridge.nudgey.api.http.conflict
import com.littlebridge.nudgey.api.http.notFound
import com.littlebridge.nudgey.api.util.Validation
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import java.sql.Connection
import java.time.OffsetDateTime
import java.util.UUID

/**
 * Versioned config administration on top of the existing content payload store.
 * Publish is one transaction: validate -> insert payload -> bump revision ->
 * supersede previous -> write metadata + audit. Rollback republishes a prior
 * payload as a new revision; history is never mutated.
 */
class AdminConfigService(
    private val database: Database,
    private val json: Json,
    private val onPublished: (Int) -> Unit = {},
) {

    fun current(env: String = DEFAULT_ENV): AdminConfigResponse {
        database.requireOperational()
        return database.withConnection { connection -> current(connection, env) }
    }

    fun history(env: String = DEFAULT_ENV, limit: Int = 50): ConfigHistoryResponse {
        database.requireOperational()
        val capped = limit.coerceIn(1, 200)
        return database.withConnection { connection ->
            val items = connection.prepareStatement(
                """
                SELECT revision, env, state, author_uid, notes, created_at, published_at, superseded_at
                FROM config_versions
                WHERE env = ?
                ORDER BY revision DESC
                LIMIT ?
                """.trimIndent(),
            ).bind(env, capped).queryList { rs ->
                ConfigVersionSummary(
                    revision = rs.getInt("revision"),
                    env = rs.getString("env"),
                    state = rs.getString("state"),
                    authorUid = rs.getString("author_uid"),
                    notes = rs.getString("notes"),
                    createdAtEpochMillis = rs.epochMillisOrNull("created_at"),
                    publishedAtEpochMillis = rs.epochMillisOrNull("published_at"),
                    supersededAtEpochMillis = rs.epochMillisOrNull("superseded_at"),
                )
            }
            ConfigHistoryResponse(items)
        }
    }

    fun audit(limit: Int = 100): AuditResponse {
        database.requireOperational()
        val capped = limit.coerceIn(1, 500)
        return database.withConnection { connection ->
            val items = connection.prepareStatement(
                """
                SELECT id, actor_uid, action, entity, entity_id, before, after, created_at
                FROM audit_log
                ORDER BY created_at DESC
                LIMIT ?
                """.trimIndent(),
            ).bind(capped).queryList { rs ->
                AuditEntry(
                    id = rs.getObject("id", UUID::class.java).toString(),
                    actorUid = rs.getString("actor_uid"),
                    action = rs.getString("action"),
                    entity = rs.getString("entity"),
                    entityId = rs.getString("entity_id"),
                    before = rs.getString("before")?.let(json::parseToJsonElement),
                    after = rs.getString("after")?.let(json::parseToJsonElement),
                    createdAtEpochMillis = rs.epochMillisOrNull("created_at"),
                )
            }
            AuditResponse(items)
        }
    }

    fun registry(): RegistryResponse {
        database.requireOperational()
        return database.withConnection { connection ->
            val items = connection.prepareStatement(
                """
                SELECT key, kind, type, constraints, description, platform, introduced_in, removed_in, owner
                FROM flag_registry
                ORDER BY kind, key
                """.trimIndent(),
            ).queryList { it.toRegistryEntry().toResponse() }
            RegistryResponse(items)
        }
    }

    /**
     * Creates or updates a registry entry. `kind` and `type` are immutable for
     * an existing key: published payload validation depends on them, so a type
     * change must be a deliberate remove-and-recreate.
     */
    fun upsertRegistry(
        actorUid: String,
        key: String,
        request: UpsertRegistryEntryRequest,
    ): RegistryEntryResponse {
        val normalizedKey = normalizedRegistryKey(key)
        val kind = request.kind.trim().lowercase()
        if (kind !in REGISTRY_KINDS) {
            badRequest("kind must be one of ${REGISTRY_KINDS.joinToString()}")
        }
        val type = request.type.trim().uppercase()
        if (type !in REGISTRY_TYPES) {
            badRequest("type must be one of ${REGISTRY_TYPES.joinToString()}")
        }
        val entry = RegistryEntry(
            key = normalizedKey,
            kind = kind,
            type = type,
            constraints = request.constraints,
            description = request.description?.trim()?.ifBlank { null },
            platform = request.platform?.trim()?.ifBlank { null },
            introducedIn = request.introducedIn?.trim()?.ifBlank { null },
            removedIn = request.removedIn?.trim()?.ifBlank { null },
            owner = request.owner?.trim()?.ifBlank { null },
        )

        database.requireOperational()
        return database.transaction { connection ->
            val before = registryEntry(connection, normalizedKey)
            if (before != null && (before.kind != kind || before.type != type)) {
                conflict(
                    "Registry key $normalizedKey already exists as ${before.kind}/${before.type}; " +
                        "remove it before changing kind or type",
                )
            }
            connection.prepareStatement(
                """
                INSERT INTO flag_registry
                    (key, kind, type, constraints, description, platform, introduced_in, removed_in, owner, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, now())
                ON CONFLICT (key) DO UPDATE
                SET kind = EXCLUDED.kind,
                    type = EXCLUDED.type,
                    constraints = EXCLUDED.constraints,
                    description = EXCLUDED.description,
                    platform = EXCLUDED.platform,
                    introduced_in = EXCLUDED.introduced_in,
                    removed_in = EXCLUDED.removed_in,
                    owner = EXCLUDED.owner,
                    updated_at = now()
                """.trimIndent(),
            ).bind(
                entry.key,
                entry.kind,
                entry.type,
                connection.jsonb(entry.constraints.toString()),
                entry.description,
                entry.platform,
                entry.introducedIn,
                entry.removedIn,
                entry.owner,
            ).update()
            val after = registryEntry(connection, normalizedKey)
                ?: error("Registry entry missing after upsert")
            writeAudit(
                connection = connection,
                actorUid = actorUid,
                action = "registry.upsert",
                entity = "flag_registry",
                entityId = normalizedKey,
                before = before?.toJson(),
                after = after.toJson(),
            )
            after.toResponse()
        }
    }

    fun revision(revision: Int, env: String = DEFAULT_ENV): AdminConfigResponse {
        database.requireOperational()
        return database.withConnection { connection ->
            val payload = connection.prepareStatement(
                "SELECT payload FROM content_payloads WHERE kind = 'config' AND revision = ?",
            ).bind(revision).queryOne { it.getString("payload") }
                ?: notFound("Config revision $revision does not exist")
            val version = connection.prepareStatement(
                "SELECT state, author_uid, notes, published_at FROM config_versions WHERE env = ? AND revision = ?",
            ).bind(env, revision).queryOne { rs ->
                ConfigVersionSummary(
                    revision = revision,
                    env = env,
                    state = rs.getString("state"),
                    authorUid = rs.getString("author_uid"),
                    notes = rs.getString("notes"),
                    publishedAtEpochMillis = rs.epochMillisOrNull("published_at"),
                )
            }
            AdminConfigResponse(
                revision = revision,
                env = env,
                state = version?.state ?: "published",
                authorUid = version?.authorUid,
                notes = version?.notes,
                publishedAtEpochMillis = version?.publishedAtEpochMillis,
                payload = json.parseToJsonElement(payload).jsonObject,
            )
        }
    }

    fun draft(env: String = DEFAULT_ENV): ConfigDraftEnvelope {
        database.requireOperational()
        return database.withConnection { connection ->
            ConfigDraftEnvelope(readDraft(connection, env)?.toResponse())
        }
    }

    fun saveDraft(
        actorUid: String,
        request: SaveConfigDraftRequest,
        env: String = DEFAULT_ENV,
    ): ConfigDraftResponse {
        database.requireOperational()
        return database.transaction { connection ->
            val currentRevision = currentRevision(connection)
            if (request.expectedRevision != currentRevision) {
                conflict(
                    "Expected config revision ${request.expectedRevision} but the current revision is $currentRevision",
                )
            }
            validatePayload(request.payload, registry(connection))
            val before = readDraft(connection, env)
            connection.prepareStatement(
                """
                INSERT INTO config_drafts (env, payload, base_revision, updated_by, updated_at)
                VALUES (?, ?, ?, ?, now())
                ON CONFLICT (env) DO UPDATE
                SET payload = EXCLUDED.payload,
                    base_revision = EXCLUDED.base_revision,
                    updated_by = EXCLUDED.updated_by,
                    updated_at = now()
                """.trimIndent(),
            ).bind(
                env,
                connection.jsonb(request.payload.toString()),
                request.expectedRevision,
                actorUid,
            ).update()
            val after = readDraft(connection, env)
                ?: error("Config draft missing after save")
            writeAudit(
                connection = connection,
                actorUid = actorUid,
                action = "config.draft.save",
                entity = "config_draft",
                entityId = env,
                before = before?.toJson(),
                after = after.toJson(),
            )
            after.toResponse()
        }
    }

    fun discardDraft(actorUid: String, env: String = DEFAULT_ENV): ConfigDraftEnvelope {
        database.requireOperational()
        return database.transaction { connection ->
            val before = readDraft(connection, env)
            if (before != null) {
                connection.prepareStatement("DELETE FROM config_drafts WHERE env = ?")
                    .bind(env)
                    .update()
                writeAudit(
                    connection = connection,
                    actorUid = actorUid,
                    action = "config.draft.discard",
                    entity = "config_draft",
                    entityId = env,
                    before = before.toJson(),
                    after = null,
                )
            }
            ConfigDraftEnvelope(null)
        }
    }

    fun preview(
        request: PreviewConfigRequest,
        env: String = DEFAULT_ENV,
    ): ConfigPreviewResponse {
        database.requireOperational()
        return database.withConnection { connection ->
            val currentRevision = currentRevision(connection)
            val baseRevision = request.baseRevision ?: currentRevision
            val errors = mutableListOf<String>()
            if (baseRevision != currentRevision) {
                errors += "baseRevision $baseRevision is stale; the published revision is $currentRevision"
            }
            try {
                validatePayload(request.payload, registry(connection))
            } catch (e: ApiException) {
                errors += e.detail
            }
            val currentPayload = connection.prepareStatement(
                """
                SELECT p.payload
                FROM content_revisions c
                JOIN content_payloads p ON p.kind = c.kind AND p.revision = c.revision
                WHERE c.kind = 'config'
                """.trimIndent(),
            ).queryOne { it.getString("payload") }
                ?.let { json.parseToJsonElement(it).jsonObject }
                ?: JsonObject(emptyMap())
            val diff = diffPayload(currentPayload, request.payload)
            ConfigPreviewResponse(
                valid = errors.isEmpty(),
                baseRevision = baseRevision,
                proposedRevision = baseRevision + 1,
                errors = errors,
                diff = diff,
            )
        }
    }

    fun publish(
        actorUid: String,
        request: PublishConfigRequest,
        env: String = DEFAULT_ENV,
    ): AdminConfigResponse {
        database.requireOperational()
        return database.transaction { connection ->
            publishLocked(
                connection = connection,
                actorUid = actorUid,
                env = env,
                expectedRevision = request.expectedRevision,
                payload = request.payload,
                notes = request.notes,
                action = "config.publish",
            )
        }.also { onPublished(it.revision) }
    }

    fun rollback(
        actorUid: String,
        request: RollbackConfigRequest,
        env: String = DEFAULT_ENV,
    ): AdminConfigResponse {
        database.requireOperational()
        if (request.targetRevision == request.expectedRevision) {
            badRequest("targetRevision must differ from the current revision")
        }
        return database.transaction { connection ->
            val targetPayload = connection.prepareStatement(
                "SELECT payload FROM content_payloads WHERE kind = 'config' AND revision = ?",
            ).bind(request.targetRevision).queryOne { it.getString("payload") }
                ?: notFound("Config revision ${request.targetRevision} does not exist")
            publishLocked(
                connection = connection,
                actorUid = actorUid,
                env = env,
                expectedRevision = request.expectedRevision,
                payload = json.parseToJsonElement(targetPayload).jsonObject,
                notes = request.notes ?: "Rollback to revision ${request.targetRevision}",
                action = "config.rollback",
            )
        }.also { onPublished(it.revision) }
    }

    private fun current(connection: Connection, env: String): AdminConfigResponse {
        val (revision, payload) = connection.prepareStatement(
            """
            SELECT c.revision, p.payload
            FROM content_revisions c
            JOIN content_payloads p ON p.kind = c.kind AND p.revision = c.revision
            WHERE c.kind = 'config'
            """.trimIndent(),
        ).queryOne { it.getInt("revision") to it.getString("payload") }
            ?: notFound("Config is not initialized")

        val version = connection.prepareStatement(
            "SELECT state, author_uid, notes, published_at FROM config_versions WHERE env = ? AND revision = ?",
        ).bind(env, revision).queryOne { rs ->
            ConfigVersionSummary(
                revision = revision,
                env = env,
                state = rs.getString("state"),
                authorUid = rs.getString("author_uid"),
                notes = rs.getString("notes"),
                publishedAtEpochMillis = rs.epochMillisOrNull("published_at"),
            )
        }

        return AdminConfigResponse(
            revision = revision,
            env = env,
            state = version?.state ?: "published",
            authorUid = version?.authorUid,
            notes = version?.notes,
            publishedAtEpochMillis = version?.publishedAtEpochMillis,
            payload = json.parseToJsonElement(payload ?: "{}").jsonObject,
        )
    }

    private fun publishLocked(
        connection: Connection,
        actorUid: String,
        env: String,
        expectedRevision: Int,
        payload: JsonObject,
        notes: String?,
        action: String,
    ): AdminConfigResponse {
        val currentRevision = connection.prepareStatement(
            "SELECT revision FROM content_revisions WHERE kind = 'config'",
        ).queryOne { it.getInt("revision") } ?: 0
        if (expectedRevision != currentRevision) {
            conflict(
                "Expected config revision $expectedRevision but the current revision is $currentRevision",
            )
        }

        val registry = registry(connection)
        validatePayload(payload, registry)

        val previousPayload = connection.prepareStatement(
            "SELECT payload FROM content_payloads WHERE kind = 'config' AND revision = ?",
        ).bind(currentRevision).queryOne { it.getString("payload") }

        val newRevision = currentRevision + 1
        connection.prepareStatement(
            "INSERT INTO content_payloads (kind, revision, locales, payload) VALUES ('config', ?, ARRAY['en'], ?)",
        ).bind(newRevision, connection.jsonb(payload.toString())).update()

        connection.prepareStatement(
            "UPDATE content_revisions SET revision = ? WHERE kind = 'config'",
        ).bind(newRevision).update()

        connection.prepareStatement(
            "UPDATE config_versions SET state = 'superseded', superseded_at = now() WHERE env = ? AND state = 'published'",
        ).bind(env).update()

        val versionId = UUID.randomUUID()
        connection.prepareStatement(
            """
            INSERT INTO config_versions (id, revision, env, state, author_uid, notes, published_at)
            VALUES (?, ?, ?, 'published', ?, ?, now())
            """.trimIndent(),
        ).bind(versionId, newRevision, env, actorUid, notes).update()

        connection.prepareStatement(
            """
            INSERT INTO audit_log (id, actor_uid, action, entity, entity_id, before, after)
            VALUES (?, ?, ?, 'config', ?, ?, ?)
            """.trimIndent(),
        ).bind(
            UUID.randomUUID(),
            actorUid,
            action,
            newRevision.toString(),
            previousPayload?.let { connection.jsonb(it) },
            connection.jsonb(payload.toString()),
        ).update()

        // A successful publish consumes any server-side draft for this env.
        connection.prepareStatement("DELETE FROM config_drafts WHERE env = ?").bind(env).update()

        return AdminConfigResponse(
            revision = newRevision,
            env = env,
            state = "published",
            authorUid = actorUid,
            notes = notes,
            publishedAtEpochMillis = OffsetDateTime.now().toInstant().toEpochMilli(),
            payload = payload,
        )
    }

    private fun currentRevision(connection: Connection): Int =
        connection.prepareStatement(
            "SELECT revision FROM content_revisions WHERE kind = 'config'",
        ).queryOne { it.getInt("revision") } ?: 0

    private fun readDraft(connection: Connection, env: String): ConfigDraftRow? =
        connection.prepareStatement(
            """
            SELECT env, payload, base_revision, updated_by, updated_at
            FROM config_drafts
            WHERE env = ?
            """.trimIndent(),
        ).bind(env).queryOne { rs ->
            ConfigDraftRow(
                env = rs.getString("env"),
                payload = json.parseToJsonElement(rs.getString("payload")).jsonObject,
                baseRevision = rs.getInt("base_revision"),
                updatedBy = rs.getString("updated_by"),
                updatedAt = rs.getObject("updated_at", OffsetDateTime::class.java),
            )
        }

    private data class ConfigDraftRow(
        val env: String,
        val payload: JsonObject,
        val baseRevision: Int,
        val updatedBy: String,
        val updatedAt: OffsetDateTime?,
    ) {
        fun toResponse() = ConfigDraftResponse(
            env = env,
            baseRevision = baseRevision,
            updatedBy = updatedBy,
            updatedAtEpochMillis = updatedAt?.toInstant()?.toEpochMilli(),
            payload = payload,
        )

        fun toJson() = buildJsonObject {
            put("baseRevision", baseRevision)
            put("updatedBy", updatedBy)
            put("updatedAt", updatedAt?.toString())
            put("payload", payload)
        }
    }

    private fun writeAudit(
        connection: Connection,
        actorUid: String,
        action: String,
        entity: String,
        entityId: String,
        before: JsonElement?,
        after: JsonElement?,
    ) {
        connection.prepareStatement(
            """
            INSERT INTO audit_log (id, actor_uid, action, entity, entity_id, before, after)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """.trimIndent(),
        ).bind(
            UUID.randomUUID(),
            actorUid,
            action,
            entity,
            entityId,
            before?.let { connection.jsonb(it.toString()) },
            after?.let { connection.jsonb(it.toString()) },
        ).update()
    }

    private fun diffPayload(before: JsonObject, after: JsonObject): List<ConfigDiffEntry> {
        val entries = mutableListOf<ConfigDiffEntry>()
        diffValue(before, after, "", entries)
        return entries
    }

    private fun diffValue(
        before: JsonElement?,
        after: JsonElement?,
        path: String,
        out: MutableList<ConfigDiffEntry>,
    ) {
        if (before is JsonObject && after is JsonObject) {
            (before.keys + after.keys).sorted().forEach { key ->
                diffValue(
                    before = before[key],
                    after = after[key],
                    path = if (path.isEmpty()) key else "$path.$key",
                    out = out,
                )
            }
            return
        }
        if (before == after) return
        val kind = when {
            before == null -> "added"
            after == null -> "removed"
            else -> "changed"
        }
        out += ConfigDiffEntry(
            path = path.ifEmpty { "$" },
            kind = kind,
            before = before,
            after = after,
        )
    }

    private data class RegistryEntry(
        val key: String,
        val kind: String,
        val type: String,
        val constraints: JsonObject,
        val description: String? = null,
        val platform: String? = null,
        val introducedIn: String? = null,
        val removedIn: String? = null,
        val owner: String? = null,
    ) {
        fun toResponse() = RegistryEntryResponse(
            key = key,
            kind = kind,
            type = type,
            description = description,
            platform = platform,
            introducedIn = introducedIn,
            removedIn = removedIn,
            owner = owner,
            constraints = constraints,
        )

        fun toJson() = buildJsonObject {
            put("kind", kind)
            put("type", type)
            put("constraints", constraints)
            put("description", description)
            put("platform", platform)
            put("introducedIn", introducedIn)
            put("removedIn", removedIn)
            put("owner", owner)
        }
    }

    private fun java.sql.ResultSet.toRegistryEntry() = RegistryEntry(
        key = getString("key"),
        kind = getString("kind"),
        type = getString("type"),
        constraints = json.parseToJsonElement(getString("constraints")).jsonObject,
        description = getString("description"),
        platform = getString("platform"),
        introducedIn = getString("introduced_in"),
        removedIn = getString("removed_in"),
        owner = getString("owner"),
    )

    private fun registryEntry(connection: Connection, key: String): RegistryEntry? =
        connection.prepareStatement(
            """
            SELECT key, kind, type, constraints, description, platform, introduced_in, removed_in, owner
            FROM flag_registry
            WHERE key = ?
            """.trimIndent(),
        ).bind(key).queryOne { it.toRegistryEntry() }

    private fun normalizedRegistryKey(raw: String): String {
        val key = raw.trim()
        if (key.isEmpty() || key.length > MAX_REGISTRY_KEY_LENGTH) {
            badRequest("key must be 1-$MAX_REGISTRY_KEY_LENGTH characters")
        }
        if (!key.matches(REGISTRY_KEY_PATTERN)) {
            badRequest("key may contain only letters, digits, dots, underscores, and dashes")
        }
        return key
    }

    private fun registry(connection: Connection): Map<String, RegistryEntry> =
        connection.prepareStatement(
            """
            SELECT key, kind, type, constraints, description, platform, introduced_in, removed_in, owner
            FROM flag_registry
            """.trimIndent(),
        ).queryList { it.toRegistryEntry() }.associateBy { it.key }

    private fun validatePayload(payload: JsonObject, registry: Map<String, RegistryEntry>) {
        val schemaVersion = payload.int("schemaVersion") ?: 1
        if (schemaVersion > SUPPORTED_SCHEMA_VERSION) {
            badRequest("Unsupported config schemaVersion $schemaVersion")
        }

        payload["flags"]?.let { flags ->
            val objectValue = flags as? JsonObject ?: badRequest("flags must be an object")
            objectValue.forEach { (key, value) ->
                if ((value as? JsonPrimitive)?.booleanOrNull == null) {
                    badRequest("flags.$key must be a boolean")
                }
            }
        }

        val rules = payload["rules"] as? JsonArray
        if (payload["rules"] != null && rules == null) badRequest("rules must be an array")
        rules?.forEachIndexed { index, element ->
            val rule = element as? JsonObject ?: badRequest("rules[$index] must be an object")
            validateRule(rule, registry, index)
        }
        rules?.let(::validateRuleCycles)

        payload["values"]?.let { values ->
            val objectValue = values as? JsonObject ?: badRequest("values must be an object")
            objectValue.forEach { (key, element) ->
                val entry = registry[key]
                    ?: badRequest("Unregistered config key $key")
                if (entry.kind != "value") badRequest("$key is not a typed value")
                validateValue(key, element, entry)
            }
        }

        payload["killSwitches"]?.let { switches ->
            val keys = when (switches) {
                is JsonArray -> switches.map { element ->
                    (element as? JsonPrimitive)?.contentOrNull
                        ?: badRequest("killSwitches entries must be strings")
                }
                // Legacy configs store an object map of booleans.
                is JsonObject -> switches.filterValues { (it as? JsonPrimitive)?.booleanOrNull == true }.keys.toList()
                else -> badRequest("killSwitches must be an array or object")
            }
            keys.forEach { key ->
                if (key != "kill.global" && registry[key]?.kind != "flag") {
                    badRequest("Unknown kill switch $key")
                }
            }
        }

        validateUpdatePolicy(payload["updatePolicy"])
        validateMaintenance(payload["maintenance"])
    }

    private fun validateRule(
        rule: JsonObject,
        registry: Map<String, RegistryEntry>,
        index: Int,
    ) {
        val key = (rule["key"] as? JsonPrimitive)?.contentOrNull?.trim()
            ?: badRequest("rules[$index].key is required")
        if (registry[key]?.kind != "flag") badRequest("Unknown feature rule key $key")

        (rule["rollout"] as? JsonPrimitive)?.intOrNull?.let { rollout ->
            if (rollout !in 0..100) badRequest("rules[$index].rollout must be 0..100")
        }
        val min = rule.int("minVersionCode")
        val max = rule.int("maxVersionCode")
        if (min != null && max != null && min > max) {
            badRequest("rules[$index] minVersionCode > maxVersionCode")
        }
        for (arrayKey in listOf("allowlist", "prerequisites", "platforms", "channels")) {
            rule[arrayKey]?.let { value ->
                val array = value as? JsonArray ?: badRequest("rules[$index].$arrayKey must be an array")
                array.forEach {
                    val item = (it as? JsonPrimitive)?.contentOrNull
                        ?: badRequest("rules[$index].$arrayKey entries must be strings")
                    if (arrayKey == "prerequisites" && registry[item]?.kind != "flag") {
                        badRequest("Unknown prerequisite $item")
                    }
                }
            }
        }
        rule["prerequisites"]?.let { prerequisites ->
            (prerequisites as JsonArray).forEach { prerequisite ->
                val keyValue = (prerequisite as JsonPrimitive).contentOrNull
                if (keyValue != null && keyValue.count { it == '.' } > 8) {
                    badRequest("rules[$index] prerequisite key is too long")
                }
            }
        }
    }

    private fun validateRuleCycles(rules: JsonArray) {
        val byKey = rules.mapNotNull { element ->
            val rule = element as? JsonObject ?: return@mapNotNull null
            val key = (rule["key"] as? JsonPrimitive)?.contentOrNull ?: return@mapNotNull null
            key to ((rule["prerequisites"] as? JsonArray)
                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                ?: emptyList())
        }.toMap()

        fun cycleAt(key: String, visiting: MutableSet<String>, done: MutableSet<String>): String? {
            if (key in done) return null
            if (!visiting.add(key)) return key
            byKey[key]?.forEach { prerequisite ->
                if (byKey.containsKey(prerequisite)) {
                    cycleAt(prerequisite, visiting, done)?.let { return it }
                }
            }
            visiting.remove(key)
            done.add(key)
            return null
        }

        byKey.keys.forEach { key ->
            cycleAt(key, mutableSetOf(), mutableSetOf())?.let {
                badRequest("Prerequisite cycle at $it")
            }
        }
    }

    private fun validateValue(key: String, element: JsonElement, entry: RegistryEntry) {
        val primitive = element as? JsonPrimitive
        when (entry.type) {
            "BOOL" -> if (primitive?.booleanOrNull == null) badRequest("$key must be a boolean")
            "INT" -> {
                val value = primitive?.intOrNull ?: badRequest("$key must be an integer")
                val min = entry.constraints.int("min") ?: Int.MIN_VALUE
                val max = entry.constraints.int("max") ?: Int.MAX_VALUE
                if (value !in min..max) badRequest("$key must be within $min..$max")
            }
            "LONG" -> {
                val value = primitive?.longOrNull ?: badRequest("$key must be a long")
                val min = entry.constraints.long("min") ?: Long.MIN_VALUE
                val max = entry.constraints.long("max") ?: Long.MAX_VALUE
                if (value !in min..max) badRequest("$key must be within $min..$max")
            }
            "DOUBLE" -> {
                val value = primitive?.doubleOrNull ?: badRequest("$key must be a number")
                val min = entry.constraints.double("min") ?: Double.NEGATIVE_INFINITY
                val max = entry.constraints.double("max") ?: Double.POSITIVE_INFINITY
                if (value !in min..max) badRequest("$key must be within $min..$max")
            }
            "STRING" -> {
                val value = primitive?.contentOrNull ?: badRequest("$key must be a string")
                val max = entry.constraints.int("maxLength") ?: 1_024
                if (value.length > max) badRequest("$key exceeds maxLength $max")
            }
            "ENUM" -> {
                val value = primitive?.contentOrNull ?: badRequest("$key must be a string")
                val allowed = (entry.constraints["allowed"] as? JsonArray)
                    ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
                    ?: badRequest("$key has no allowed values")
                if (value !in allowed) badRequest("$key must be one of $allowed")
            }
            "STRING_LIST" -> {
                val array = element as? JsonArray ?: badRequest("$key must be a string array")
                val maxItems = entry.constraints.int("maxItems") ?: 50
                val maxLength = entry.constraints.int("maxLength") ?: 200
                if (array.size > maxItems) badRequest("$key exceeds maxItems $maxItems")
                array.forEach {
                    val item = (it as? JsonPrimitive)?.contentOrNull
                        ?: badRequest("$key entries must be strings")
                    if (item.length > maxLength) badRequest("$key entry exceeds maxLength $maxLength")
                }
            }
            "JSON" -> {
                val max = entry.constraints.int("maxChars") ?: 8_192
                if (element.toString().length > max) badRequest("$key exceeds maxChars $max")
            }
            else -> badRequest("Unsupported registry type ${entry.type} for $key")
        }
    }

    private fun validateUpdatePolicy(policy: JsonElement?) {
        val objectValue = policy as? JsonObject ?: return
        listOf("android", "ios").forEach { platform ->
            val platformValue = objectValue[platform] as? JsonObject ?: return@forEach
            val min = platformValue.int("minSupportedVersionCode")
            val soft = platformValue.int("softPromptVersionCode")
            val latest = platformValue.int("latestVersionCode")
            if (min != null && soft != null && min > soft) {
                badRequest("updatePolicy.$platform minSupportedVersionCode > softPromptVersionCode")
            }
            if (soft != null && latest != null && soft > latest) {
                badRequest("updatePolicy.$platform softPromptVersionCode > latestVersionCode")
            }
            if (min != null && latest != null && min > latest) {
                badRequest("updatePolicy.$platform minSupportedVersionCode > latestVersionCode")
            }
            listOf("minSupportedVersion", "softPromptVersion", "latestVersion").forEach { name ->
                (platformValue[name] as? JsonPrimitive)?.contentOrNull
                    ?.takeIf { it.isNotBlank() }
                    ?.let(Validation::semver)
            }
            listOf("storeUrl", "fallbackUrl").forEach { name ->
                (platformValue[name] as? JsonPrimitive)?.contentOrNull
                    ?.takeIf { it.isNotBlank() }
                    ?.let { if (!it.startsWith("https://")) badRequest("updatePolicy.$platform.$name must use https") }
            }
            listOf("title", "message").forEach { name ->
                platformValue[name]?.let { copy ->
                    val copyObject = copy as? JsonObject ?: badRequest("updatePolicy.$platform.$name must be an object")
                    copyObject.forEach { (locale, value) ->
                        if ((value as? JsonPrimitive)?.contentOrNull == null) {
                            badRequest("updatePolicy.$platform.$name.$locale must be a string")
                        }
                    }
                }
            }
            platformValue.int("remindAfterHours")?.let {
                if (it !in 1..720) badRequest("updatePolicy.$platform.remindAfterHours must be 1..720")
            }
            platformValue.int("maxPromptsPerVersion")?.let {
                if (it !in 1..20) badRequest("updatePolicy.$platform.maxPromptsPerVersion must be 1..20")
            }
        }
    }

    private fun validateMaintenance(maintenance: JsonElement?) {
        val objectValue = maintenance as? JsonObject ?: return
        objectValue["enabled"]?.let {
            if ((it as? JsonPrimitive)?.booleanOrNull == null) {
                badRequest("maintenance.enabled must be a boolean")
            }
        }
        objectValue.int("retryAfterSeconds")?.let {
            if (it !in 5..3_600) badRequest("maintenance.retryAfterSeconds must be 5..3600")
        }
        objectValue["message"]?.let { message ->
            val copy = message as? JsonObject ?: badRequest("maintenance.message must be an object")
            copy.forEach { (locale, value) ->
                if ((value as? JsonPrimitive)?.contentOrNull == null) {
                    badRequest("maintenance.message.$locale must be a string")
                }
            }
        }
    }

    private fun JsonObject.int(key: String): Int? =
        (this[key] as? JsonPrimitive)?.intOrNull

    private fun JsonObject.long(key: String): Long? =
        (this[key] as? JsonPrimitive)?.longOrNull

    private fun JsonObject.double(key: String): Double? =
        (this[key] as? JsonPrimitive)?.doubleOrNull

    private companion object {
        const val DEFAULT_ENV = "prod"
        const val SUPPORTED_SCHEMA_VERSION = 1
        const val MAX_REGISTRY_KEY_LENGTH = 128
        val REGISTRY_KEY_PATTERN = Regex("^[A-Za-z0-9._-]+$")
        val REGISTRY_KINDS = setOf("flag", "value")
        val REGISTRY_TYPES = setOf(
            "BOOL",
            "INT",
            "LONG",
            "DOUBLE",
            "STRING",
            "ENUM",
            "STRING_LIST",
            "JSON",
        )
    }
}
