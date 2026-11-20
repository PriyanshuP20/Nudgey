package com.littlebridge.nudgey.config

import com.littlebridge.nudgey.core.featureflags.Feature
import com.littlebridge.nudgey.core.network.api.nudgey.ContentConfigDto
import com.littlebridge.nudgey.core.network.api.nudgey.FeatureRuleDto
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiFeatureFlagProviderMappingTest {

    @Test
    fun legacyFlagsBecomeRulesWhenNoExplicitRuleExists() {
        val payload = ContentConfigDto(
            revision = 4,
            flags = mapOf(Feature.HOME.key to false, "sync.enable" to false),
        ).toFeatureFlagPayload("\"config-4\"")

        assertEquals(4, payload.revision)
        assertEquals("\"config-4\"", payload.etag)
        assertEquals(false, payload.rules.single { it.key == Feature.HOME.key }.enabled)
        assertEquals(false, payload.rules.single { it.key == Feature.SYNC.key }.enabled)
    }

    @Test
    fun explicitRuleWinsOverLegacyFlag() {
        val payload = ContentConfigDto(
            flags = mapOf(Feature.HOME.key to true),
            rules = listOf(
                FeatureRuleDto(
                    key = Feature.HOME.key,
                    enabled = false,
                    rollout = 25,
                    allowlist = listOf("abc"),
                    prerequisites = listOf(Feature.SETTINGS.key),
                    minVersionCode = 10,
                    maxVersionCode = 20,
                    platforms = listOf("android"),
                    channels = listOf("play"),
                ),
            ),
        ).toFeatureFlagPayload(null)

        val rule = payload.rules.single { it.key == Feature.HOME.key }
        assertEquals(false, rule.enabled)
        assertEquals(25, rule.rolloutPercentage)
        assertEquals(listOf("abc"), rule.allowlist)
        assertEquals(listOf(Feature.SETTINGS.key), rule.prerequisites)
        assertEquals(10, rule.minVersionCode)
        assertEquals(20, rule.maxVersionCode)
        assertEquals(listOf("android"), rule.platforms)
        assertEquals(listOf("play"), rule.channels)
    }

    @Test
    fun valuesAndKillSwitchesAreCarriedThrough() {
        val values: JsonObject = buildJsonObject {
            put("config.focus.defaultMinutes", JsonPrimitive(45))
        }
        val payload = ContentConfigDto(
            schemaVersion = 2,
            revision = 7,
            values = values,
            killSwitches = listOf(Feature.HOME.key),
        ).toFeatureFlagPayload("etag-7")

        assertEquals(2, payload.schemaVersion)
        assertEquals(7, payload.revision)
        assertEquals(values, payload.values)
        assertEquals(setOf(Feature.HOME.key), payload.killSwitches)
    }

    @Test
    fun unknownLegacyFlagsAreIgnored() {
        val payload = ContentConfigDto(
            flags = mapOf("future.something" to true, Feature.HOME.key to true),
        ).toFeatureFlagPayload(null)

        assertNull(payload.rules.firstOrNull { it.key == "future.something" })
        assertNotNull(payload.rules.firstOrNull { it.key == Feature.HOME.key })
        assertTrue(payload.rules.all { Feature.fromKey(it.key) != null || it.key in LEGACY_KEYS })
    }

    private companion object {
        val LEGACY_KEYS = setOf(Feature.SYNC.key, Feature.BACKEND.key)
    }
}
