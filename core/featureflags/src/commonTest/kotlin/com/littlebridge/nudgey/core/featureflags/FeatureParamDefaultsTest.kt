package com.littlebridge.nudgey.core.featureflags

import kotlin.test.Test
import kotlin.test.assertEquals

class FeatureParamDefaultsTest {

    @Test
    fun `home daily goal defaults to one session`() {
        assertEquals(1, FeatureParams.HOME_DAILY_GOAL.defaultValue)
    }
}
