package com.littlebridge.nudgey.feature.forest

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import com.littlebridge.nudgey.core.designsystem.component.NudgeyIconButton
import com.littlebridge.nudgey.core.designsystem.component.nudgeyFocusRing
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.forest.forestStageLabel
import com.littlebridge.nudgey.core.designsystem.forest.forestSpeciesLabel
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.domain.forest.ForestStage
import com.littlebridge.nudgey.core.domain.forest.ForestSummary
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.forest_back
import com.littlebridge.nudgey.localization.forest_growing_title
import com.littlebridge.nudgey.localization.forest_minutes_to_go
import com.littlebridge.nudgey.localization.forest_my_forest
import com.littlebridge.nudgey.localization.forest_sessions_to_go
import com.littlebridge.nudgey.localization.forest_stage_rail
import com.littlebridge.nudgey.localization.forest_start_focus
import com.littlebridge.nudgey.localization.home_forest_minutes
import com.littlebridge.nudgey.localization.home_forest_next
import com.littlebridge.nudgey.localization.home_forest_sessions
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GrowingTreeScreen(
    summary: ForestSummary,
    painter: Painter,
    onBack: () -> Unit,
    onStartFocus: () -> Unit,
    onMyForest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(palette.backdropGradient)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = NudgeySpacing.XLarge)
                .padding(top = NudgeySpacing.Small, bottom = NudgeySpacing.XXLarge)
                .testTag("forest_growing"),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                NudgeyIconButton(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(Res.string.forest_back),
                    onClick = onBack,
                    tint = palette.textHigh,
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(Res.string.forest_my_forest),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(role = Role.Button, onClick = onMyForest)
                        .padding(horizontal = NudgeySpacing.Medium, vertical = 8.dp),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.accentInk,
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            Text(
                text = stringResource(
                    Res.string.forest_growing_title,
                    forestSpeciesLabel(summary.species),
                ),
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
            )
            Text(
                text = forestStageLabel(summary.stage),
                style = MaterialTheme.typography.titleMedium,
                color = palette.accentInk,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(236.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    palette.accent.copy(alpha = 0.16f),
                                    palette.accent.copy(alpha = 0.02f),
                                ),
                            ),
                        ),
                )
                Box(
                    modifier = Modifier
                        .size(236.dp)
                        .clipToBounds(),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painter,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0.5f, 0.92f)
                                val scale = forestArtScale(summary.stage)
                                scaleX = scale
                                scaleY = scale
                            },
                    )
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .nudgeyStaticGlass(
                        shape = RoundedCornerShape(NudgeyRadius.XLarge),
                        tintTop = palette.glassTintTop.copy(alpha = 0.56f),
                        tintBottom = palette.glassTintBottom.copy(alpha = 0.62f),
                        borderBrush = Brush.verticalGradient(
                            listOf(palette.glassBorderTop, palette.glassBorderBottom),
                        ),
                        shadowRadius = 12.dp,
                        sheenAlpha = palette.glassSheen.alpha,
                    )
                    .padding(NudgeySpacing.Large),
            ) {
                Text(
                    text = stringResource(Res.string.forest_stage_rail),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMid,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
                    verticalArrangement = Arrangement.spacedBy(NudgeySpacing.XSmall),
                ) {
                    ForestStage.entries.forEach { stage ->
                        val current = stage == summary.stage
                        Row(
                            modifier = Modifier
                                .heightIn(min = 36.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (current) palette.accent.copy(alpha = 0.20f)
                                    else palette.glassTintTop.copy(alpha = 0.28f),
                                )
                                .border(
                                    1.dp,
                                    if (current) palette.accent.copy(alpha = 0.55f)
                                    else palette.glassBorderTop,
                                    RoundedCornerShape(50),
                                )
                                .padding(horizontal = NudgeySpacing.Small, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = forestStageLabel(stage),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (current) palette.accentInk else palette.textMid,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                Text(
                    text = stringResource(
                        Res.string.home_forest_sessions,
                        summary.sessions.toInt(),
                        summary.targetSessions.toInt(),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textHigh,
                )
                Spacer(modifier = Modifier.height(5.dp))
                ForestProgressBar(
                    progress = if (summary.targetSessions == 0L) 0f else {
                        summary.sessions.toFloat() / summary.targetSessions.toFloat()
                    },
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                Text(
                    text = stringResource(
                        Res.string.home_forest_minutes,
                        (summary.seconds / 60L).toInt(),
                        (summary.targetSeconds / 60L).toInt(),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textHigh,
                )
                Spacer(modifier = Modifier.height(5.dp))
                ForestProgressBar(
                    progress = if (summary.targetSeconds == 0L) 0f else {
                        summary.seconds.toFloat() / summary.targetSeconds.toFloat()
                    },
                )
                summary.nextStage?.let { next ->
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                    Text(
                        text = stringResource(Res.string.home_forest_next, forestStageLabel(next)),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.accentInk,
                    )
                    if (summary.nextStageRemainingSessions > 0) {
                        Text(
                            text = stringResource(
                                Res.string.forest_sessions_to_go,
                                summary.nextStageRemainingSessions.toInt(),
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMid,
                        )
                    }
                    if (summary.nextStageRemainingSeconds > 0) {
                        Text(
                            text = stringResource(
                                Res.string.forest_minutes_to_go,
                                (summary.nextStageRemainingSeconds / 60L).toInt(),
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMid,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Large))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(palette.accent, palette.accentSecondary)))
                    .nudgeyFocusRing(RoundedCornerShape(50))
                    .clickable(role = Role.Button, onClick = onStartFocus)
                    .testTag("forest_start_focus"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(Res.string.forest_start_focus),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.onAccent,
                )
            }
        }
    }
}
