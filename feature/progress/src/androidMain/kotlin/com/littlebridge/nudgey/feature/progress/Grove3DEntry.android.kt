package com.littlebridge.nudgey.feature.progress

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.feature.progress.garden.Grove3DActivity

/**
 * Android entry into the 3D garden: starts [Grove3DActivity] with the
 * bridge extras. The Activity clamps and defaults every value, so this
 * actual only forwards the latest composition values; reduced motion is
 * the resolved Compose value (app preference combined with the platform
 * setting), matching the Activity's platform fallback.
 */
@Composable
internal actual fun rememberGrove3DLauncher(
    stageOrdinal: Int,
    withinStage: Float,
    presence: Float,
    world: GardenVariant,
    sessionsToNext: Int,
): () -> Unit {
    val context = LocalContext.current
    val reducedMotion = rememberReduceMotion()
    val latestStageOrdinal = rememberUpdatedState(stageOrdinal)
    val latestWithinStage = rememberUpdatedState(withinStage)
    val latestPresence = rememberUpdatedState(presence)
    val latestWorld = rememberUpdatedState(grove3DWorldExtra(world))
    val latestSessionsToNext = rememberUpdatedState(sessionsToNext)
    val latestReducedMotion = rememberUpdatedState(reducedMotion)
    return remember(context) {
        {
            context.startActivity(
                Intent(context, Grove3DActivity::class.java).apply {
                    putExtra(Grove3DActivity.EXTRA_WORLD, latestWorld.value)
                    putExtra(Grove3DActivity.EXTRA_STAGE, latestStageOrdinal.value)
                    putExtra(Grove3DActivity.EXTRA_WITHIN, latestWithinStage.value)
                    putExtra(Grove3DActivity.EXTRA_PRESENCE, latestPresence.value)
                    putExtra(Grove3DActivity.EXTRA_REDUCED_MOTION, latestReducedMotion.value)
                    putExtra(Grove3DActivity.EXTRA_SESSIONS_TO_NEXT, latestSessionsToNext.value)
                },
            )
        }
    }
}
