package com.littlebridge.nudgey.feature.progress.garden

import com.littlebridge.nudgey.feature.progress.GardenVariant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class Grove3DActivityTest {

    private fun resolve(
        world: String? = null,
        stage: Int? = null,
        within: Float? = null,
        presence: Float? = null,
        reducedMotion: Boolean? = null,
        sessionsToNext: Int? = null,
        platformReducedMotion: Boolean = false,
        qaStage: Int? = null,
        qaWithin: Float? = null,
        qaForceFail: Boolean? = null,
    ): Grove3DParams = resolveGrove3DParams(
        world = world,
        stage = stage,
        within = within,
        presence = presence,
        reducedMotion = reducedMotion,
        sessionsToNext = sessionsToNext,
        platformReducedMotion = platformReducedMotion,
        qaStage = qaStage,
        qaWithin = qaWithin,
        qaForceFail = qaForceFail,
    )

    @Test
    fun defaultsAreGroveStage1Within1Presence03() {
        val params = resolve()
        assertEquals("grove", params.world)
        assertEquals(1, params.stage)
        assertEquals(1f, params.within)
        assertEquals(0.3f, params.presence)
        assertEquals(false, params.reducedMotion)
        assertNull(params.sessionsToNext)
        assertEquals(false, params.forceFail)
    }

    @Test
    fun unknownWorldFallsBackToGrove() {
        assertEquals("grove", resolve(world = "swamp").world)
        assertEquals("reef", resolve(world = "REEF").world)
        assertEquals("ember", resolve(world = "ember").world)
    }

    @Test
    fun stageAndWithinAreClamped() {
        assertEquals(4, resolve(stage = 9).stage)
        assertEquals(0, resolve(stage = -2).stage)
        assertEquals(1f, resolve(within = 1.7f).within)
        assertEquals(0f, resolve(within = -0.5f).within)
        assertEquals(1f, resolve(within = Float.NaN).within)
        assertEquals(0.3f, resolve(presence = Float.POSITIVE_INFINITY).presence)
    }

    @Test
    fun qaExtrasOverrideStageAndWithin() {
        val params = resolve(stage = 1, within = 0.2f, qaStage = 3, qaWithin = 0.75f)
        assertEquals(3, params.stage)
        assertEquals(0.75f, params.within)
    }

    @Test
    fun reducedMotionExtraWinsOverPlatformDefault() {
        assertEquals(true, resolve(platformReducedMotion = true).reducedMotion)
        assertEquals(false, resolve(reducedMotion = false, platformReducedMotion = true).reducedMotion)
        assertEquals(true, resolve(reducedMotion = true).reducedMotion)
    }

    @Test
    fun negativeSessionsToNextIsTreatedAsAbsent() {
        assertNull(resolve(sessionsToNext = -1).sessionsToNext)
        assertEquals(0, resolve(sessionsToNext = 0).sessionsToNext)
        assertEquals(7, resolve(sessionsToNext = 7).sessionsToNext)
    }

    @Test
    fun forceFailOnlyWhenExplicitlyTrue() {
        assertTrue(resolve(qaForceFail = true).forceFail)
        assertEquals(false, resolve(qaForceFail = false).forceFail)
        assertEquals(false, resolve().forceFail)
    }

    @Test
    fun worldMapsToGardenVariant() {
        assertEquals(GardenVariant.GROVE, gardenVariantForWorld("grove"))
        assertEquals(GardenVariant.REEF, gardenVariantForWorld("reef"))
        assertEquals(GardenVariant.EMBER, gardenVariantForWorld("ember"))
        assertEquals(GardenVariant.GROVE, gardenVariantForWorld("nope"))
    }

    @Test
    fun jsStringLiteralEscapesQuotesAndControlChars() {
        assertEquals("\"grove\"", jsStringLiteral("grove"))
        assertEquals("\"a\\\"b\\\\c\"", jsStringLiteral("a\"b\\c"))
        assertEquals("\"a\\nb\\u2028c\"", jsStringLiteral("a\nb\u2028c"))
        assertEquals("\"\\u0001\"", jsStringLiteral("\u0001"))
    }
}
