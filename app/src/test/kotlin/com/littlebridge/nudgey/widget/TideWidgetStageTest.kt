package com.littlebridge.nudgey.widget

import org.junit.Assert.assertEquals
import org.junit.Test

class TideWidgetStageTest {

    @Test
    fun `widget stage art grows with the week`() {
        assertEquals(WidgetStageArt.SEED, widgetStageArt(null, 0))
        assertEquals(WidgetStageArt.SPROUT, widgetStageArt(null, 1))
        assertEquals(WidgetStageArt.MATURE, widgetStageArt(stageOrdinal = 4, sessionsThisWeek = 1))
    }

    @Test
    fun `widget stage art derived thresholds are 0 1 2 3+`() {
        assertEquals(WidgetStageArt.YOUNG, widgetStageArt(null, 2))
        assertEquals(WidgetStageArt.MATURE, widgetStageArt(null, 3))
        assertEquals(WidgetStageArt.MATURE, widgetStageArt(null, 99))
    }

    @Test
    fun `explicit stage ordinal wins over sessions this week`() {
        assertEquals(WidgetStageArt.SEED, widgetStageArt(stageOrdinal = 0, sessionsThisWeek = 5))
        assertEquals(WidgetStageArt.SPROUT, widgetStageArt(stageOrdinal = 1, sessionsThisWeek = 0))
        assertEquals(WidgetStageArt.YOUNG, widgetStageArt(stageOrdinal = 2, sessionsThisWeek = 0))
        assertEquals(WidgetStageArt.MATURE, widgetStageArt(stageOrdinal = 3, sessionsThisWeek = 0))
    }

    @Test
    fun `widget accent falls back to tide teal when unset`() {
        assertEquals(DEFAULT_WIDGET_ACCENT, widgetAccentOrDefault(0))
        assertEquals(0xFF8FE34A.toInt(), widgetAccentOrDefault(0xFF8FE34A.toInt()))
    }

    @Test
    fun `negative inputs clamp to seed`() {
        assertEquals(WidgetStageArt.SEED, widgetStageArt(null, -3))
        assertEquals(WidgetStageArt.SEED, widgetStageArt(stageOrdinal = -1, sessionsThisWeek = 5))
    }
}
