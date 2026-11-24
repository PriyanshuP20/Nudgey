package com.littlebridge.nudgey

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.forest.forestStageLabel
import com.littlebridge.nudgey.core.designsystem.forest.forestSpeciesLabel
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.forest.ForestState
import com.littlebridge.nudgey.filament.FilamentForestView
import com.littlebridge.nudgey.filament.ForestTreeSpec
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.forest_back
import com.littlebridge.nudgey.localization.forest_collection
import com.littlebridge.nudgey.localization.forest_lifetime_focus
import com.littlebridge.nudgey.localization.forest_lifetime_focus_minutes
import com.littlebridge.nudgey.localization.forest_lighting
import com.littlebridge.nudgey.localization.forest_recenter
import com.littlebridge.nudgey.localization.forest_tree_count
import com.littlebridge.nudgey.localization.forest_world_title
import com.littlebridge.nudgey.localization.forest_zoom_in
import com.littlebridge.nudgey.localization.forest_zoom_out
import org.jetbrains.compose.resources.stringResource

private enum class FilamentLighting {
    AUTO,
    DAY,
    EVENING,
    NIGHT,
    MORNING;

    fun next(): FilamentLighting = entries[(ordinal + 1) % entries.size]
}

@Composable
fun ForestFilamentScreen(
    state: ForestState,
    onBack: () -> Unit,
    onCollection: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    var forestView by remember { mutableStateOf<FilamentForestView?>(null) }
    var lighting by remember { mutableStateOf(FilamentLighting.AUTO) }
    val sceneTrees = remember(state) {
        state.completed.map { tree ->
            ForestTreeSpec(
                index = tree.index,
                species = tree.species.id,
                stage = "COMPLETE",
                active = false,
            )
        } + ForestTreeSpec(
            index = state.active.index,
            species = state.active.species.id,
            stage = state.active.stage.name,
            active = true,
        )
    }
    val activeStage = state.active.stage.name
    val activeSpecies = state.active.species.id

    DisposableEffect(Unit) {
        onDispose {
            forestView?.release()
            forestView = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF06150E))
            .testTag("forest_world"),
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                FilamentForestView(context).apply {
                    configureForest(sceneTrees, activeStage, activeSpecies)
                    setLightingMode(lighting.name)
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                    forestView = this
                }
            },
            update = {
                it.configureForest(sceneTrees, activeStage, activeSpecies)
                forestView = it
            },
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.34f),
                        0.18f to Color.Transparent,
                        0.80f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.34f),
                    ),
                ),
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilamentSceneControl(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                description = stringResource(Res.string.forest_back),
                onClick = onBack,
            )
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Column {
                Text(
                    text = stringResource(Res.string.forest_world_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textHigh,
                )
                Text(
                    text = stringResource(Res.string.forest_tree_count, state.completed.size + 1),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                )
                Text(
                    text = if (state.totalSeconds >= 3600L) {
                        stringResource(Res.string.forest_lifetime_focus, (state.totalSeconds / 3600L).toInt())
                    } else {
                        stringResource(
                            Res.string.forest_lifetime_focus_minutes,
                            (state.totalSeconds / 60L).toInt(),
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMid,
                )
                Text(
                    text = "${forestSpeciesLabel(state.active.species)} · ${forestStageLabel(state.active.stage)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentInk,
                )
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = NudgeySpacing.Large)
                .clip(RoundedCornerShape(50))
                .background(palette.glassTintTop.copy(alpha = 0.76f))
                .border(1.dp, palette.glassBorderTop.copy(alpha = 0.45f), RoundedCornerShape(50))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilamentSceneControl(
                icon = Icons.Outlined.MyLocation,
                description = stringResource(Res.string.forest_recenter),
                onClick = { forestView?.recenter() },
            )
            FilamentSceneControl(
                icon = Icons.Outlined.Remove,
                description = stringResource(Res.string.forest_zoom_out),
                onClick = { forestView?.zoomBy(1.22f) },
            )
            FilamentSceneControl(
                icon = Icons.Outlined.Add,
                description = stringResource(Res.string.forest_zoom_in),
                onClick = { forestView?.zoomBy(0.82f) },
            )
            FilamentSceneControl(
                icon = Icons.Outlined.GridView,
                description = stringResource(Res.string.forest_collection),
                onClick = onCollection,
            )
            FilamentSceneControl(
                icon = Icons.Outlined.LightMode,
                description = stringResource(Res.string.forest_lighting),
                onClick = {
                    lighting = lighting.next()
                    forestView?.setLightingMode(lighting.name)
                },
            )
        }
    }
}

@Composable
private fun FilamentSceneControl(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(palette.glassTintTop.copy(alpha = 0.72f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.40f), CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = palette.textHigh,
            modifier = Modifier.size(21.dp),
        )
    }
}
