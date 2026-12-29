package com.littlebridge.nudgey

/**
 * Wave 2 living postcards — ambient alpha for the onboarding homeland
 * postcards. Mirrors the Activities/Missions presence curves: alpha rises
 * with world presence but keeps a 0.25 floor so a first-run screen still
 * feels alive, and is 0 outside living worlds (Fire/plain unchanged).
 * During onboarding the provided world state is the empty default
 * (presence 0), so the floor governs. Pure for host testing.
 */
internal fun onboardingAmbientAlpha(presence: Float, livingWorld: Boolean): Float =
    if (!livingWorld) 0f else 0.25f + 0.55f * presence.coerceIn(0f, 1f)
