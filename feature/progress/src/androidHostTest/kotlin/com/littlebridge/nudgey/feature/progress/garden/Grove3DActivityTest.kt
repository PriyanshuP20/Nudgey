package com.littlebridge.nudgey.feature.progress.garden

import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.feature.progress.GardenVariant
import com.littlebridge.nudgey.feature.progress.ProgressTreeStage
import com.littlebridge.nudgey.feature.progress.progressTreeStageLabelRes
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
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

    // --- Stage twin (P2): tree ordinal 0..4 over the shipped 5-stage mapping ---

    @Test
    fun twinStage2WithSessionsPointsAtImmediateNextStage3() {
        assertEquals(
            Grove3DStageTwin.UntilNext(stageOrdinal = 2, nextOrdinal = 3, sessionsToNext = 5),
            resolveGrove3DStageTwin(stageOrdinal = 2, sessionsToNext = 5),
        )
    }

    @Test
    fun twinAtExactStageBoundaryCoercesZeroSessionsToOne() {
        // At exact multiples of 20 the shipped math holds the user at 20/20,
        // so sessionsToNext is 0; the twin must read "1 session until <next>"
        // like the Progress hero (remaining.coerceAtLeast(1)), never 0.
        for (ordinal in 0..3) {
            assertEquals(
                Grove3DStageTwin.UntilNext(ordinal, ordinal + 1, sessionsToNext = 1),
                resolveGrove3DStageTwin(stageOrdinal = ordinal, sessionsToNext = 0),
                "ordinal $ordinal",
            )
        }
    }

    @Test
    fun twinStage3WithSessionsPointsAtStage4NotComplete() {
        assertEquals(
            Grove3DStageTwin.UntilNext(stageOrdinal = 3, nextOrdinal = 4, sessionsToNext = 2),
            resolveGrove3DStageTwin(stageOrdinal = 3, sessionsToNext = 2),
        )
    }

    @Test
    fun twinStage4WithSessionsIsComplete() {
        assertEquals(
            Grove3DStageTwin.Complete(stageOrdinal = 4),
            resolveGrove3DStageTwin(stageOrdinal = 4, sessionsToNext = 1),
        )
    }

    @Test
    fun twinWithoutSessionsIsStageOnlyAtEveryOrdinal() {
        assertEquals(Grove3DStageTwin.StageOnly(2), resolveGrove3DStageTwin(2, null))
        assertEquals(Grove3DStageTwin.StageOnly(3), resolveGrove3DStageTwin(3, null))
        // Terminal wording requires sessions supplied even at ordinal 4.
        assertEquals(Grove3DStageTwin.StageOnly(4), resolveGrove3DStageTwin(4, null))
    }

    @Test
    fun twinCoercesOrdinalsAndTreatsNegativeSessionsAsAbsent() {
        assertEquals(Grove3DStageTwin.Complete(4), resolveGrove3DStageTwin(9, 3))
        assertEquals(
            Grove3DStageTwin.UntilNext(0, 1, 4),
            resolveGrove3DStageTwin(-1, 4),
        )
        assertEquals(Grove3DStageTwin.StageOnly(4), resolveGrove3DStageTwin(4, -1))
    }

    @Test
    fun worldMapsToShippedThemeIdentity() {
        assertEquals(ThemeId.FOREST, themeIdForWorld("grove"))
        assertEquals(ThemeId.OCEAN, themeIdForWorld("reef"))
        assertEquals(ThemeId.FIRE, themeIdForWorld("ember"))
        assertEquals(ThemeId.FOREST, themeIdForWorld("nope"))
    }

    @Test
    fun shippedLabelsDistinguishBloomingFromRootedAndNextIsImmediate() {
        // Grove + Reef: ordinal 3 (Blooming-slot) != ordinal 4 (Rooted-slot),
        // and stage 2's "next" is ordinal 3 — never skipped to terminal.
        for (world in listOf("grove", "reef")) {
            val themeId = themeIdForWorld(world)
            assertNotEquals(
                progressTreeStageLabelRes(themeId, ProgressTreeStage.BLOOMING),
                progressTreeStageLabelRes(themeId, ProgressTreeStage.ROOTED),
                world,
            )
            val twin = resolveGrove3DStageTwin(2, 3) as Grove3DStageTwin.UntilNext
            assertEquals(
                progressTreeStageLabelRes(themeId, ProgressTreeStage.BLOOMING),
                progressTreeStageLabelRes(
                    themeId,
                    ProgressTreeStage.entries[twin.nextOrdinal],
                ),
                world,
            )
        }
    }

    @Test
    fun emberShippedMappingMergesBloomingAndRooted() {
        // Shipped FIRE branch: BLOOMING and ROOTED share Everlasting — keep it.
        assertEquals(
            progressTreeStageLabelRes(ThemeId.FIRE, ProgressTreeStage.BLOOMING),
            progressTreeStageLabelRes(ThemeId.FIRE, ProgressTreeStage.ROOTED),
        )
        // ...but the twin decision still treats ordinal 3 as non-terminal.
        assertEquals(
            Grove3DStageTwin.UntilNext(3, 4, 1),
            resolveGrove3DStageTwin(3, 1),
        )
    }

    @Test
    fun jsStringLiteralEscapesQuotesAndControlChars() {
        assertEquals("\"grove\"", jsStringLiteral("grove"))
        assertEquals("\"a\\\"b\\\\c\"", jsStringLiteral("a\"b\\c"))
        assertEquals("\"a\\nb\\u2028c\"", jsStringLiteral("a\nb\u2028c"))
        assertEquals("\"\\u0001\"", jsStringLiteral("\u0001"))
    }
}
