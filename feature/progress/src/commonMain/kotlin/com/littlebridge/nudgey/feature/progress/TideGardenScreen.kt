package com.littlebridge.nudgey.feature.progress

// theme-allow: garden artwork resolves through theme slots; progress_forest_bg is only the non-Ocean fallback.

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.littlebridge.nudgey.core.designsystem.LocalNudgeyPosture
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.component.NudgeyEmptyState
import com.littlebridge.nudgey.core.designsystem.motionDuration
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.NudgeySharedTransition
import com.littlebridge.nudgey.core.designsystem.component.drawOceanFish
import com.littlebridge.nudgey.core.designsystem.component.nudgeyGlassSurface
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.nudgeySharedElement
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyPalette
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themePainter
import com.littlebridge.nudgey.core.domain.progress.GardenCelebrationStore
import com.littlebridge.nudgey.feature.progress.resources.Res as ProgressRes
import com.littlebridge.nudgey.feature.progress.resources.progress_forest_bg
import com.littlebridge.nudgey.feature.progress.resources.progress_sapling
import com.littlebridge.nudgey.localization.*
import kotlin.math.max
import kotlin.math.sin
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import com.littlebridge.nudgey.core.designsystem.NudgeyArtSize
import com.littlebridge.nudgey.core.designsystem.NudgeyRingWeight
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

private data class GardenStage(
    val title: StringResource,
    val threshold: Int,
    val slot: ThemeAssetSlot,
    val description: StringResource,
)

private val gardenStages = listOf(
    GardenStage(
        Res.string.progress_garden_stage_coral,
        0,
        ThemeAssetSlot.GARDEN_CORAL,
        Res.string.progress_garden_stage_coral_desc,
    ),
    GardenStage(
        Res.string.progress_garden_stage_jellyfish,
        5,
        ThemeAssetSlot.GARDEN_JELLYFISH,
        Res.string.progress_garden_stage_jellyfish_desc,
    ),
    GardenStage(
        Res.string.progress_garden_stage_manta,
        10,
        ThemeAssetSlot.GARDEN_MANTA,
        Res.string.progress_garden_stage_manta_desc,
    ),
    GardenStage(
        Res.string.progress_garden_stage_turtle,
        20,
        ThemeAssetSlot.GARDEN_TURTLE,
        Res.string.progress_garden_stage_turtle_desc,
    ),
)

/** Static bubble layout; allocating this inside the draw lambda churned every frame. */
private val tideGardenBubbles = listOf(
    Triple(0.10f, 0.20f, 5f),
    Triple(0.20f, 0.62f, 3f),
    Triple(0.30f, 0.12f, 2.5f),
    Triple(0.44f, 0.30f, 4f),
    Triple(0.56f, 0.10f, 3f),
    Triple(0.68f, 0.46f, 5f),
    Triple(0.80f, 0.18f, 3f),
    Triple(0.90f, 0.66f, 4f),
    Triple(0.08f, 0.80f, 3f),
    Triple(0.76f, 0.82f, 2.5f),
)

/** Palette-derived, alpha-baked tints. Stable for the life of the theme. */
private data class TideGardenFishColors(
    val body: Color,
    val fin: Color,
    val stripe: Color,
    val eye: Color,
    val pupil: Color,
)

/**
 * The next stage that should celebrate at this level. Coral (threshold 0) is
 * the starting state, not an unlock, and a stage celebrates only once.
 */
internal fun nextGardenCelebrationThreshold(
    sessions: Int,
    lastCelebratedThreshold: Int,
): Int? {
    val unlocked = gardenStages.lastOrNull { it.threshold > 0 && sessions >= it.threshold }
        ?: return null
    return unlocked.threshold.takeIf { lastCelebratedThreshold < it }
}

@Composable
internal fun TideGardenDialog(
    overview: OverviewData,
    onDismiss: () -> Unit,
    onStartFocus: () -> Unit,
) {
    var selectedStageThreshold by rememberSaveable { mutableStateOf<Int?>(null) }
    Dialog(
        onDismissRequest = {
            if (selectedStageThreshold != null) {
                selectedStageThreshold = null
            } else {
                onDismiss()
            }
        },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        TideGardenContent(
            overview = overview,
            selectedStageThreshold = selectedStageThreshold,
            onStageSelected = { selectedStageThreshold = it },
            onDismiss = onDismiss,
            onStartFocus = onStartFocus,
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun TideGardenContent(
    overview: OverviewData,
    selectedStageThreshold: Int?,
    onStageSelected: (Int?) -> Unit,
    onDismiss: () -> Unit,
    onStartFocus: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val sessions = overview.treeSessions
    val target = max(overview.treeTargetSessions, 20)
    val fraction = (sessions.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    val nextStage = gardenStages.firstOrNull { sessions < it.threshold }
    val reduceMotion = rememberReduceMotion()
    // Hold the loop as a State snapshot: consumers read .value inside
    // Canvas/graphicsLayer lambdas, which redraw without recomposing. Under
    // reduced motion the loop is never registered — a frozen phase is enough.
    val bobPhase: State<Float> = if (reduceMotion) {
        rememberUpdatedState(0.25f)
    } else {
        rememberInfiniteTransition(label = "tideGarden").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.ShortLoop,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "tideGardenDrift",
        )
    }
    val celebrationStore = koinInject<GardenCelebrationStore>()
    // Persisted across rotation so the unlock moment is not replayed, but
    // still shown if the process died before it was dismissed.
    var celebrationThreshold by rememberSaveable { mutableStateOf<Int?>(null) }
    val celebrationStage = celebrationThreshold?.let { threshold ->
        gardenStages.firstOrNull { it.threshold == threshold }
    }

    LaunchedEffect(sessions, overview.treeLevel) {
        val threshold = nextGardenCelebrationThreshold(
            sessions = sessions,
            lastCelebratedThreshold = celebrationStore.lastCelebratedThreshold(overview.treeLevel),
        )
        if (threshold != null) {
            // Claim the unlock immediately; the animation is allowed to play once.
            celebrationStore.setLastCelebratedThreshold(overview.treeLevel, threshold)
            celebrationThreshold = threshold
        }
    }

    val selectedStage = gardenStages.firstOrNull { it.threshold == selectedStageThreshold }
    val topScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    val bottomScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    val standardScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        GardenBackdrop(palette)
        SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
            val sharedScope = this
            AnimatedContent(
                targetState = selectedStage,
                transitionSpec = {
                    fadeIn(tween(motionDuration(NudgeyMotion.Fast, reduceMotion))) togetherWith
                        fadeOut(tween(motionDuration(NudgeyMotion.Fast, reduceMotion)))
                },
                label = "gardenStage",
                modifier = Modifier.fillMaxSize(),
            ) { stage ->
                val sharedTransition = NudgeySharedTransition(sharedScope, this)
                if (stage == null) {
                    GardenMainContent(
                        overview = overview,
                        sessions = sessions,
                        target = target,
                        fraction = fraction,
                        nextStage = nextStage,
                        bobPhase = bobPhase,
                        sharedTransition = sharedTransition,
                        onDismiss = onDismiss,
                        onStartFocus = onStartFocus,
                        onStageSelected = onStageSelected,
                        topScroll = topScroll,
                        bottomScroll = bottomScroll,
                        standardScroll = standardScroll,
                    )
                } else {
                    GardenStageDetailScreen(
                        stage = stage,
                        unlocked = sessions >= stage.threshold,
                        remaining = (stage.threshold - sessions).coerceAtLeast(0),
                        sessions = sessions,
                        target = target,
                        sharedTransition = sharedTransition,
                        onDismiss = { onStageSelected(null) },
                    )
                }
            }
        }
    }

    celebrationStage?.let { stage ->
        GardenUnlockCelebration(
            stage = stage,
            onDismiss = { celebrationThreshold = null },
        )
    }
}

@Composable
private fun GardenBackdrop(palette: NudgeyPalette) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(palette.backdropGradient)),
    )
    Image(
        painter = themePainter(ThemeAssetSlot.GARDEN_BACKDROP, ProgressRes.drawable.progress_forest_bg),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().alpha(0.46f),
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.screenOverlayTop.copy(alpha = 0.72f),
                        palette.screenOverlayMid.copy(alpha = 0.58f),
                        palette.screenOverlayBottom.copy(alpha = 0.96f),
                    ),
                ),
            ),
    )
}

@Composable
private fun GardenHeader(
    title: String,
    subtitle: String,
    level: Int,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val largeText = LocalDensity.current.fontScale > 1.3f
    val levelText = stringResource(Res.string.progress_garden_level, level)
    if (largeText) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.Medium),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                GardenBackButton(onDismiss = onDismiss)
                Spacer(modifier = Modifier.weight(1f))
                GardenPill(text = levelText, accent = true)
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                ),
                color = palette.textHigh,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = NudgeySpacing.XLarge,
                    end = NudgeySpacing.XLarge,
                    top = NudgeySpacing.Medium,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GardenBackButton(onDismiss = onDismiss)
            Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 30.sp,
                    ),
                    color = palette.textHigh,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMid,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            GardenPill(text = levelText, accent = true)
        }
    }
}

@Composable
private fun GardenBackButton(onDismiss: () -> Unit) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(palette.glassTintTop.copy(alpha = 0.30f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.24f), CircleShape)
            .clickable(role = Role.Button, onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(Res.string.settings_back),
            tint = palette.textHigh,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun GardenMainContent(
    overview: OverviewData,
    sessions: Int,
    target: Int,
    fraction: Float,
    nextStage: GardenStage?,
    bobPhase: State<Float>,
    sharedTransition: NudgeySharedTransition,
    onDismiss: () -> Unit,
    onStartFocus: () -> Unit,
    onStageSelected: (Int?) -> Unit,
    topScroll: ScrollState,
    bottomScroll: ScrollState,
    standardScroll: ScrollState,
) {
    val posture = LocalNudgeyPosture.current
    if (posture.isTabletop) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                GardenHeader(
                    title = stringResource(Res.string.progress_garden_title),
                    subtitle = stringResource(Res.string.progress_garden_subtitle),
                    level = overview.treeLevel,
                    onDismiss = onDismiss,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(topScroll)
                        .padding(horizontal = NudgeySpacing.XLarge),
                ) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    ReefHero(sessions = sessions, bobPhase = bobPhase)
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    ReefProgressCard(
                        sessions = sessions,
                        target = target,
                        fraction = fraction,
                        nextStage = nextStage,
                        onNextStage = nextStage?.let { stage -> { onStageSelected(stage.threshold) } },
                    )
                    if (sessions == 0) {
                        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                        GardenZeroSessionCard(onStartFocus = onStartFocus)
                    }
                }
            }
            if (posture.hasHinge) {
                Spacer(modifier = Modifier.height(posture.hingeThickness))
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(bottomScroll)
                    .padding(horizontal = NudgeySpacing.XLarge),
            ) {
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                GardenStagesList(
                    sessions = sessions,
                    nextStage = nextStage,
                    sharedTransition = sharedTransition,
                    onStageSelected = onStageSelected,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            GardenHeader(
                title = stringResource(Res.string.progress_garden_title),
                subtitle = stringResource(Res.string.progress_garden_subtitle),
                level = overview.treeLevel,
                onDismiss = onDismiss,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(top = 10.dp)
                    .verticalScroll(standardScroll)
                    .padding(horizontal = NudgeySpacing.XLarge),
            ) {
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                ReefHero(sessions = sessions, bobPhase = bobPhase)
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                ReefProgressCard(
                    sessions = sessions,
                    target = target,
                    fraction = fraction,
                    nextStage = nextStage,
                    onNextStage = nextStage?.let { stage -> { onStageSelected(stage.threshold) } },
                )
                if (sessions == 0) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    GardenZeroSessionCard(onStartFocus = onStartFocus)
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                GardenStagesList(
                    sessions = sessions,
                    nextStage = nextStage,
                    sharedTransition = sharedTransition,
                    onStageSelected = onStageSelected,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
            }
        }
    }
}

@Composable
private fun GardenZeroSessionCard(onStartFocus: () -> Unit) {
    NudgeyEmptyState(
        title = stringResource(Res.string.progress_garden_empty_title),
        body = stringResource(Res.string.progress_garden_empty_body),
        slot = ThemeAssetSlot.PROGRESS_SAPLING,
        fallbackArt = ProgressRes.drawable.progress_sapling,
        actionLabel = stringResource(Res.string.home_start_focus),
        onAction = onStartFocus,
        compact = true,
    )
}

@Composable
private fun GardenStagesList(
    sessions: Int,
    nextStage: GardenStage?,
    sharedTransition: NudgeySharedTransition,
    onStageSelected: (Int?) -> Unit,
) {
    val palette = nudgeyTheme().palette
    Text(
        text = stringResource(Res.string.progress_garden_stages),
        modifier = Modifier.padding(bottom = NudgeySpacing.Small),
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = palette.textHigh,
    )
    gardenStages.forEach { stage ->
        val unlocked = sessions >= stage.threshold
        GardenStageRow(
            stage = stage,
            unlocked = unlocked,
            remaining = (stage.threshold - sessions).coerceAtLeast(0),
            isNext = nextStage == stage,
            sharedTransition = sharedTransition,
            onClick = { onStageSelected(stage.threshold) },
        )
        Spacer(modifier = Modifier.height(NudgeySpacing.Small))
    }
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = stringResource(Res.string.progress_garden_footer),
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.labelMedium,
        color = palette.textLow,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun ReefHero(
    sessions: Int,
    bobPhase: State<Float>,
) {
    val theme = nudgeyTheme()
    val palette = theme.palette
    val isOcean = theme.id.isOcean
    // Theme-derived fish colors are stable across frames, so compute them
    // once per theme instead of once per fish per draw.
    val fishColors = remember(theme) {
        tideGardenFishSchool.map { fish ->
            val body = when (fish.color) {
                TideGardenFishColor.CORAL -> palette.danger
                TideGardenFishColor.AQUA -> lerp(
                    palette.accentSecondary,
                    palette.backdropGradient.first(),
                    0.30f,
                )
                TideGardenFishColor.GOLD -> lerp(
                    palette.accentTertiary,
                    palette.danger,
                    0.25f,
                )
                TideGardenFishColor.TEAL -> lerp(
                    palette.accent,
                    palette.backdropGradient.first(),
                    0.22f,
                )
                TideGardenFishColor.SILVER -> lerp(
                    palette.textHigh,
                    palette.accentSecondary,
                    0.30f,
                )
            }
            val fin = lerp(body, palette.textHigh, 0.15f)
            val stripe = when (fish.color) {
                TideGardenFishColor.CORAL,
                TideGardenFishColor.GOLD,
                -> palette.textHigh
                TideGardenFishColor.AQUA,
                TideGardenFishColor.TEAL,
                TideGardenFishColor.SILVER,
                -> palette.backdropGradient.last()
            }
            // Bake each fish's alpha in once: the draw loop can then pass the
            // exact same colours every frame, so drawOceanFish reuses its
            // cached paints instead of rebuilding them from new Color values.
            TideGardenFishColors(
                body = body.copy(alpha = body.alpha * fish.alpha),
                fin = fin.copy(alpha = fin.alpha * fish.alpha),
                stripe = stripe.copy(alpha = stripe.alpha * fish.alpha * 0.85f),
                eye = palette.textHigh.copy(alpha = palette.textHigh.alpha * fish.alpha),
                pupil = palette.backdropGradient.first().copy(alpha = fish.alpha),
            )
        }
    }
    val bubbleColor = remember(palette) { palette.accent.copy(alpha = 0.24f) }
    val reduceMotion = rememberReduceMotion()
    val schoolPhase: State<Float> = if (reduceMotion) {
        rememberUpdatedState(0.36f)
    } else {
        rememberInfiniteTransition(label = "tideGardenFish").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = NudgeyMotion.Ambient.MaxDrift,
                    easing = NudgeyMotion.Linear,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "tideGardenFishPhase",
        )
    }
    val shape = RoundedCornerShape(NudgeyRadius.XXLarge)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(386.dp)
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.glassTintTop.copy(alpha = 0.50f),
                        palette.glassTintBottom.copy(alpha = 0.86f),
                    ),
                ),
            )
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.26f), shape),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            palette.accent.copy(alpha = 0.18f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Animation snapshots are read here, inside the draw lambda, so a
            // frame update triggers a redraw rather than composition.
            val phase = bobPhase.value
            val school = schoolPhase.value
            tideGardenBubbles.forEachIndexed { index, (x, y, radius) ->
                val rise = if (isOcean) phase else 0f
                val sway = if (isOcean) {
                    sin((phase * 2f + index) * 6.2832f) * 0.012f
                } else {
                    0f
                }
                drawCircle(
                    color = bubbleColor,
                    radius = radius,
                    center = Offset(
                        size.width * (x + sway),
                        size.height * ((y - rise * 0.45f + 1f) % 1f),
                    ),
                )
            }
            if (isOcean) {
                tideGardenFishSchool.forEachIndexed { index, fish ->
                    val colors = fishColors[index]
                    val lane = fish.lane +
                        sin((school * 2f + fish.phase) * 6.2832f) * 0.012f
                    drawOceanFish(
                        center = Offset(
                            x = size.width * tideGardenFishX(fish, school),
                            y = size.height * lane,
                        ),
                        length = size.width * fish.lengthFraction,
                        bodyColor = colors.body,
                        finColor = colors.fin,
                        stripeColor = colors.stripe,
                        eyeColor = colors.eye,
                        pupilColor = colors.pupil,
                        rotationDegrees = if (fish.movesRight) 0f else 180f,
                        tailPhase = if (reduceMotion) {
                            0.9f + index * 1.3f
                        } else {
                            school * 6.2832f * 42f + index * 1.7f
                        },
                    )
                }
            }
        }

        GardenMedallion(
            slot = ThemeAssetSlot.GARDEN_MANTA,
            size = 196.dp,
            unlocked = sessions >= 10,
            phase = 0.62f,
            bobPhase = bobPhase,
            modifier = Modifier.align(Alignment.Center).offset(y = (-10).dp),
        )
        GardenMedallion(
            slot = ThemeAssetSlot.GARDEN_JELLYFISH,
            size = NudgeyArtSize.Compact,
            unlocked = sessions >= 5,
            phase = 0.18f,
            bobPhase = bobPhase,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = NudgeySpacing.XXLarge, end = NudgeySpacing.XLarge),
        )
        GardenMedallion(
            slot = ThemeAssetSlot.GARDEN_TURTLE,
            size = 148.dp,
            unlocked = sessions >= 20,
            phase = 0.84f,
            bobPhase = bobPhase,
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = NudgeySpacing.Large, end = 6.dp),
        )
        GardenMedallion(
            slot = ThemeAssetSlot.GARDEN_CORAL,
            size = 204.dp,
            unlocked = true,
            phase = 0.40f,
            bobPhase = bobPhase,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 2.dp, bottom = 2.dp),
        )
    }
}

@Composable
private fun GardenMedallion(
    slot: ThemeAssetSlot,
    size: Dp,
    unlocked: Boolean,
    phase: Float,
    bobPhase: State<Float>,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val ringColor = palette.accent.copy(alpha = if (unlocked) 0.58f else 0.24f)
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        // Soft halo plus a page-matched disc keep the circular art from
        // reading as a sticker on the glass card.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            palette.accent.copy(alpha = if (unlocked) 0.20f else 0.08f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(palette.screenOverlayBottom.copy(alpha = 0.20f)),
        )
        Image(
            painter = themePainter(slot, ProgressRes.drawable.progress_sapling),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .alpha(if (unlocked) 1f else 0.16f)
                .graphicsLayer {
                    translationY = if (unlocked) {
                        sin((bobPhase.value + phase) * 6.2832f) * 5.dp.toPx()
                    } else {
                        0f
                    }
                },
        )
        Box(
            modifier = Modifier
                .fillMaxSize(0.97f)
                .border(
                    width = if (unlocked) NudgeyRingWeight.Emphasized else NudgeyRingWeight.Thin,
                    color = ringColor,
                    shape = CircleShape,
                ),
        )
        if (!unlocked) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(palette.glassTintTop.copy(alpha = 0.72f))
                    .border(1.dp, palette.glassBorderTop.copy(alpha = 0.24f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = stringResource(Res.string.progress_garden_locked),
                    tint = palette.textMid,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
    }
}

@Composable
private fun ReefProgressCard(
    sessions: Int,
    target: Int,
    fraction: Float,
    nextStage: GardenStage?,
    onNextStage: (() -> Unit)?,
) {
    val palette = nudgeyTheme().palette
    val progressLabel = stringResource(Res.string.progress_garden_progress, sessions, target)
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = nudgeyTween(NudgeyMotion.Emphasized),
        label = "reefProgress",
    )
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = 0.62f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.22f), shape)
            .padding(NudgeySpacing.Large),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(Res.string.progress_garden_progress, sessions, target),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.textHigh,
            )
            Text(
                text = "${(animatedFraction * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = palette.accentInk,
            )
        }
        Spacer(modifier = Modifier.height(9.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(NudgeyRadius.PillShape)
                .background(palette.glassBorderTop.copy(alpha = 0.20f))
                .semantics {
                    contentDescription = progressLabel
                    progressBarRangeInfo = ProgressBarRangeInfo(animatedFraction, 0f..1f)
                },
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .clip(NudgeyRadius.PillShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(palette.accent, palette.accentSecondary),
                        ),
                    ),
            )
        }
        Spacer(modifier = Modifier.height(9.dp))
        if (nextStage != null && onNextStage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClick = onNextStage),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(
                        Res.string.progress_garden_next,
                        stringResource(nextStage.title),
                        nextStage.threshold,
                    ),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMid,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(Res.string.progress_garden_view_stage),
                    tint = palette.accentInk,
                    modifier = Modifier.size(20.dp),
                )
            }
        } else {
            Text(
                text = stringResource(Res.string.progress_garden_complete),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
        }
    }
}

@Composable
private fun GardenStageRow(
    stage: GardenStage,
    unlocked: Boolean,
    remaining: Int,
    isNext: Boolean,
    sharedTransition: NudgeySharedTransition?,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val statusLabel = if (unlocked) {
        stringResource(Res.string.progress_garden_unlocked)
    } else {
        stringResource(Res.string.progress_garden_sessions_to_unlock, remaining)
    }
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("garden_stage_${stage.threshold}")
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = if (unlocked) 0.62f else 0.34f))
            .border(
                width = if (isNext) 1.3.dp else 1.dp,
                color = if (isNext) palette.accent.copy(alpha = 0.55f) else palette.glassBorderTop.copy(alpha = 0.16f),
                shape = shape,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { stateDescription = statusLabel }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = themePainter(stage.slot, ProgressRes.drawable.progress_sapling),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .nudgeySharedElement(sharedTransition, "garden-stage-${stage.threshold}")
                .clip(CircleShape)
                .alpha(if (unlocked) 1f else 0.38f),
        )
        Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(stage.title),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (unlocked) palette.textHigh else palette.textMid,
            )
            Text(
                text = if (unlocked) {
                    stringResource(Res.string.progress_garden_unlocked)
                } else {
                    stringResource(Res.string.progress_garden_sessions_to_unlock, remaining)
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (isNext) palette.accentInk else palette.textLow,
            )
        }
        Icon(
            imageVector = if (unlocked) Icons.Filled.Check else Icons.Outlined.Lock,
            contentDescription = null,
            tint = if (unlocked) palette.accentInk else palette.textLow,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun GardenPill(
    text: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    val palette = nudgeyTheme().palette
    Text(
        text = text,
        modifier = modifier
            .clip(NudgeyRadius.PillShape)
            .background(if (accent) palette.accent else palette.glassTintTop.copy(alpha = 0.72f))
            .border(
                width = 1.dp,
                color = if (accent) palette.accent else palette.glassBorderTop.copy(alpha = 0.24f),
                shape = NudgeyRadius.PillShape,
            )
            .padding(horizontal = NudgeySpacing.Medium, vertical = 6.dp),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = if (accent) palette.onAccent else palette.textHigh,
        maxLines = 1,
    )
}

@Composable
private fun GardenStageDetailScreen(
    stage: GardenStage,
    unlocked: Boolean,
    remaining: Int,
    sessions: Int,
    target: Int,
    sharedTransition: NudgeySharedTransition,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val backdrop = LocalProgressGlassBackdrop.current
    val shape = NudgeyRadius.XXLargeShape
    val cardSurface = if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = palette.glassTintTop.copy(alpha = 0.20f),
            tintBottom = palette.glassTintBottom.copy(alpha = 0.28f),
            border = BorderStroke(1.dp, palette.glassBorderTop),
        )
    } else {
        Modifier.nudgeyStaticGlass(
            shape = shape,
            tintTop = palette.glassOverlaySolid,
            tintBottom = palette.glassTintBottom,
            borderBrush = Brush.verticalGradient(
                listOf(palette.glassBorderTop, palette.glassBorderBottom),
            ),
            shadowRadius = 20.dp,
        )
    }

    Box(modifier = Modifier.fillMaxSize().testTag("garden_stage_overlay")) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(onClick = onDismiss),
        )
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = NudgeySpacing.XXLarge)
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .then(cardSurface)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .padding(NudgeySpacing.XLarge),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(stage.title),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.textHigh,
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onDismiss)
                        .testTag("garden_stage_close"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(Res.string.settings_close),
                        tint = palette.textMid,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Image(
                painter = themePainter(stage.slot, ProgressRes.drawable.progress_sapling),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .nudgeySharedElement(sharedTransition, "garden-stage-${stage.threshold}")
                    .testTag("garden_stage_art"),
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            Row(verticalAlignment = Alignment.CenterVertically) {
                GardenPill(
                    text = if (unlocked) {
                        stringResource(Res.string.progress_garden_unlocked)
                    } else {
                        stringResource(Res.string.progress_garden_sessions_to_unlock, remaining)
                    },
                    accent = unlocked,
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = stringResource(Res.string.progress_garden_progress, sessions, target),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMid,
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            Text(
                text = stringResource(stage.description),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                color = palette.textMid,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            ProgressDialogAction(
                label = stringResource(Res.string.progress_garden_continue),
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun GardenUnlockCelebration(
    stage: GardenStage,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    // The unlock moment must play once per process, not again after rotation.
    var revealed by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { revealed = true }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(palette.backdropGradient))
                .testTag("garden_unlock_celebration"),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = themePainter(ThemeAssetSlot.GARDEN_BACKDROP, ProgressRes.drawable.progress_forest_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().alpha(0.34f),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.screenOverlayTop.copy(alpha = 0.55f),
                                palette.screenOverlayBottom.copy(alpha = 0.92f),
                            ),
                        ),
                    ),
            )
            AnimatedVisibility(
                visible = revealed,
                enter = fadeIn(tween(durationMillis = motionDuration(NudgeyMotion.Standard, reduceMotion))) +
                    scaleIn(
                        initialScale = 0.88f,
                        animationSpec = tween(durationMillis = motionDuration(NudgeyMotion.Slow, reduceMotion)),
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = NudgeySpacing.XXLarge),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier.size(260.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(230.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            palette.accent.copy(alpha = 0.34f),
                                            Color.Transparent,
                                        ),
                                    ),
                                ),
                        )
                        Box(modifier = Modifier.size(NudgeyArtSize.Hero)) {
                            Image(
                                painter = themePainter(stage.slot, ProgressRes.drawable.progress_sapling),
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .testTag("garden_unlock_art"),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize(0.97f)
                                    .border(NudgeyRingWeight.Heavy, palette.accent.copy(alpha = 0.60f), CircleShape),
                            )
                        }
                    }
                    Text(
                        text = stringResource(Res.string.progress_garden_new_stage_title),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = palette.accentInk,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(stage.title),
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textHigh,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                    Text(
                        text = stringResource(
                            Res.string.progress_garden_unlock_body,
                            stringResource(stage.title),
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                        color = palette.textMid,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                    ProgressDialogAction(
                        label = stringResource(Res.string.progress_garden_continue),
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}
