package com.littlebridge.nudgey

import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.home_greeting_afternoon
import com.littlebridge.nudgey.localization.home_greeting_evening
import com.littlebridge.nudgey.localization.home_greeting_morning
import com.littlebridge.nudgey.localization.home_greeting_night
import org.jetbrains.compose.resources.StringResource

/**
 * Greeting copy is a pure function of the local hour so late-night users do
 * not get "Good evening" at 2 AM, and so the mapping is unit-testable.
 */
internal fun greetingResourceFor(hour: Int): StringResource = when (hour) {
    in 5..11 -> Res.string.home_greeting_morning
    in 12..16 -> Res.string.home_greeting_afternoon
    in 17..20 -> Res.string.home_greeting_evening
    else -> Res.string.home_greeting_night
}
