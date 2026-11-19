package com.littlebridge.nudgey.core.designsystem

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GlassLevelTest {

    @Test
    fun depthOrderingIsPageThenCardThenControl() {
        assertTrue(NudgeyGlassLevel.Page.blurRadius > NudgeyGlassLevel.Card.blurRadius)
        assertTrue(NudgeyGlassLevel.Card.blurRadius > NudgeyGlassLevel.Control.blurRadius)
        assertTrue(NudgeyGlassLevel.Page.shadowRadius > NudgeyGlassLevel.Card.shadowRadius)
        assertTrue(NudgeyGlassLevel.Card.shadowRadius > NudgeyGlassLevel.Control.shadowRadius)
    }

    @Test
    fun pillsStayTighterThanControls() {
        assertTrue(NudgeyGlassLevel.Pill.blurRadius < NudgeyGlassLevel.Control.blurRadius)
        assertEquals(NudgeyGlassLevel.Control.shadowRadius, NudgeyGlassLevel.Pill.shadowRadius)
        assertEquals(0f, NudgeyGlassLevel.Control.sheenAlpha)
        assertTrue(NudgeyGlassLevel.Pill.sheenAlpha > 0f)
    }

    @Test
    fun pageRecipeIsTheDeepestGlass() {
        assertEquals(18.dp, NudgeyGlassLevel.Page.blurRadius)
        assertEquals(22.dp, NudgeyGlassLevel.Page.shadowRadius)
        assertEquals(26.dp, NudgeyGlassLevel.Page.lensHeight)
        assertEquals(34.dp, NudgeyGlassLevel.Page.lensAmount)
    }
}
