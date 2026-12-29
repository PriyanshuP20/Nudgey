package com.littlebridge.nudgey.core.designsystem.component.emberlands

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EmberlandsStyleTest {

    @Test
    fun `phoenix stage maps one to one to the five progress stages`() {
        assertEquals(PhoenixStage.EGG, PhoenixStage.fromStageIndex(0))
        assertEquals(PhoenixStage.HATCHLING, PhoenixStage.fromStageIndex(1))
        assertEquals(PhoenixStage.YOUNG, PhoenixStage.fromStageIndex(2))
        assertEquals(PhoenixStage.GROWING, PhoenixStage.fromStageIndex(3))
        assertEquals(PhoenixStage.EVOLVED, PhoenixStage.fromStageIndex(4))
        assertEquals(PhoenixStage.EGG, PhoenixStage.fromStageIndex(-2))
        assertEquals(PhoenixStage.EVOLVED, PhoenixStage.fromStageIndex(99))
    }

    @Test
    fun `the world ships five distinct fire spirit personalities`() {
        assertEquals(5, EmberSpiritVariant.entries.size)
        assertEquals(5, EmberSpiritVariant.entries.map { it.personality }.toSet().size)
        assertTrue(EmberSpiritVariant.entries.all { it.personality.name.isNotBlank() })
    }

    @Test
    fun `the world covers every hero surface and four rare creatures`() {
        assertEquals(9, EmberlandsSceneVariant.entries.size)
        assertEquals(4, EmberlandsCreature.entries.size)
    }
}
