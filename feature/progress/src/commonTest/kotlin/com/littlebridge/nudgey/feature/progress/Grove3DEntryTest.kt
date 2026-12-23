package com.littlebridge.nudgey.feature.progress

import kotlin.test.Test
import kotlin.test.assertEquals

class Grove3DEntryTest {

    @Test
    fun worldExtraMatchesActivityContract() {
        assertEquals("grove", grove3DWorldExtra(GardenVariant.GROVE))
        assertEquals("reef", grove3DWorldExtra(GardenVariant.REEF))
        assertEquals("ember", grove3DWorldExtra(GardenVariant.EMBER))
    }
}
