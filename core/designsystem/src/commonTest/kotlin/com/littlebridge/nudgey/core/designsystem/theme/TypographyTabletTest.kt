package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.unit.sp
import kotlin.test.Test
import kotlin.test.assertEquals

class TypographyTabletTest {

    @Test
    fun `tablet scale grows display and body steps but keeps labels`() {
        val base = Typography()
        val tablet = base.forTablet()

        assertEquals(44.sp, tablet.displayLarge.fontSize)
        assertEquals(40.sp, tablet.displayMedium.fontSize)
        assertEquals(34.sp, tablet.displaySmall.fontSize)
        assertEquals(32.sp, tablet.headlineLarge.fontSize)
        assertEquals(17.sp, tablet.bodyLarge.fontSize)
        assertEquals(15.sp, tablet.bodyMedium.fontSize)
        assertEquals(base.labelLarge, tablet.labelLarge)
        assertEquals(base.labelSmall, tablet.labelSmall)
    }
}
