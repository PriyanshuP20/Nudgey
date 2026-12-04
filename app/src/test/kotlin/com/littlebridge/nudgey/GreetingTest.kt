package com.littlebridge.nudgey

import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.home_greeting_afternoon
import com.littlebridge.nudgey.localization.home_greeting_evening
import com.littlebridge.nudgey.localization.home_greeting_morning
import com.littlebridge.nudgey.localization.home_greeting_night
import org.junit.Assert.assertEquals
import org.junit.Test

class GreetingTest {
    @Test
    fun `greeting follows the local hour including late night`() {
        val expected = mapOf(
            0 to Res.string.home_greeting_night,
            4 to Res.string.home_greeting_night,
            5 to Res.string.home_greeting_morning,
            11 to Res.string.home_greeting_morning,
            12 to Res.string.home_greeting_afternoon,
            16 to Res.string.home_greeting_afternoon,
            17 to Res.string.home_greeting_evening,
            20 to Res.string.home_greeting_evening,
            21 to Res.string.home_greeting_night,
            23 to Res.string.home_greeting_night,
        )
        expected.forEach { (hour, resource) ->
            assertEquals("hour $hour", resource, greetingResourceFor(hour))
        }
    }
}
