package com.littlebridge.nudgey.feature.progress

// theme-allow: garden artwork resolves through theme slots; progress_forest_bg is only the non-Ocean fallback.

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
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
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.littlebridge.nudgey.core.designsystem.LocalNudgeyPosture
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.component.LocalNudgeyLowRam
import com.littlebridge.nudgey.core.designsystem.component.NudgeyAmbientField
import com.littlebridge.nudgey.core.designsystem.component.NudgeyEmptyState
import com.littlebridge.nudgey.core.designsystem.motion.LocalNudgeyWorldState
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
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import com.littlebridge.nudgey.core.designsystem.NudgeyArtSize
import com.littlebridge.nudgey.core.designsystem.NudgeyRingWeight
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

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

/**
 * Deterministic rising embers for the Ember garden hero. Allocating this inside
 * the draw lambda would churn every frame, so it stays top-level and static.
 */
private data class GardenEmber(
    val seed: Float,
    val speed: Float,
    val x: Float,
    val sway: Float,
    val sizeDp: Float,
    val phase: Float,
)

private val gardenEmbers = listOf(
    GardenEmber(0.04f, 0.42f, 0.12f, 7f, 1.6f, 0.11f),
    GardenEmber(0.17f, 0.55f, 0.24f, 9f, 2.1f, 0.63f),
    GardenEmber(0.29f, 0.38f, 0.36f, 6f, 1.4f, 0.27f),
    GardenEmber(0.41f, 0.61f, 0.48f, 11f, 2.4f, 0.82f),
    GardenEmber(0.53f, 0.47f, 0.57f, 8f, 1.8f, 0.34f),
    GardenEmber(0.64f, 0.70f, 0.68f, 12f, 2.0f, 0.05f),
    GardenEmber(0.76f, 0.44f, 0.79f, 7f, 1.5f, 0.58f),
    GardenEmber(0.88f, 0.57f, 0.90f, 10f, 2.2f, 0.19f),
    GardenEmber(0.96f, 0.36f, 0.16f, 6f, 1.3f, 0.71f),
    GardenEmber(0.11f, 0.66f, 0.31f, 13f, 2.5f, 0.46f),
    GardenEmber(0.35f, 0.49f, 0.52f, 8f, 1.7f, 0.93f),
    GardenEmber(0.60f, 0.73f, 0.73f, 14f, 2.3f, 0.24f),
    GardenEmber(0.82f, 0.41f, 0.85f, 9f, 1.6f, 0.87f),
    GardenEmber(0.47f, 0.62f, 0.06f, 11f, 2.0f, 0.39f),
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
    val unlocked = gardenStageThresholds.lastOrNull { it > 0 && sessions >= it }
        ?: return null
    return unlocked.takeIf { lastCelebratedThreshold < it }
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
    val theme = nudgeyTheme()
    val variant = gardenVariantFor(theme.id)
    val copy = gardenCopyFor(variant)
    val gardenPaneTitle = stringResource(copy.titleRes)
    val palette = theme.palette
    val sessions = overview.treeSessions
    val target = max(overview.treeTargetSessions, 20)
    // Level progress (sessions/target) drives the ReefHero and the progress card.
    val levelFraction = (sessions.toFloat() / target.toFloat()).coerceIn(0f, 1f)
    // The current stage is the last threshold reached; every stage belongs to
    // the same 0/5/10/20 ladder in both variants.
    val currentStage = copy.stages.lastOrNull { sessions >= it.threshold } ?: copy.stages.first()
    val stageIndex = copy.stages.indexOf(currentStage).coerceAtLeast(0)
    val nextStage = copy.stages.firstOrNull { sessions < it.threshold }
    val nextThreshold = nextStage?.threshold
    // The Grove hero grows within the current stage: 0 at the threshold, 1 at
    // the next unlock. Never pass the level fraction here.
    val withinStage = if (nextThreshold == null || nextThreshold <= currentStage.threshold) {
        1f
    } else {
        (sessions - currentStage.threshold).toFloat() /
            (nextThreshold - currentStage.threshold).toFloat()
    }.coerceIn(0f, 1f)
    val reduceMotion = rememberReduceMotion()
    val lowRam = LocalNudgeyLowRam.current
    // Hold the loop as a State snapshot: consumers read .value inside
    // Canvas/graphicsLayer lambdas, which redraw without recomposing. Under
    // reduced motion or low RAM the loop is never registered — a frozen phase
    // is enough and all values stay visible.
    val bobPhase: State<Float> = if (reduceMotion || lowRam) {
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
        copy.stages.firstOrNull { it.threshold == threshold }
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

    val selectedStage = copy.stages.firstOrNull { it.threshold == selectedStageThreshold }
    val topScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    val bottomScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    val standardScroll = rememberSaveable(saver = ScrollState.Saver) { ScrollState(0) }
    // One requester per trail node, owned for as long as the garden is open, so
    // closing the detail can return focus to the row that opened it.
    val stageFocusRequesters = remember(copy.stages) {
        copy.stages.associate { stage -> stage.threshold to FocusRequester() }
    }
    var restoreFocusThreshold by remember { mutableStateOf<Int?>(null) }
    var lastOpenThreshold by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(selectedStageThreshold) {
        val previous = lastOpenThreshold
        lastOpenThreshold = selectedStageThreshold
        // Works for scrim/close/Continue and the dialog back gesture alike.
        if (selectedStageThreshold == null && previous != null) {
            restoreFocusThreshold = previous
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics { paneTitle = gardenPaneTitle },
    ) {
        GardenBackdrop(palette)
        if (!nudgeyTheme().id.isFire) {
            // EmberlandsScene already owns the volcanic ember field.
            NudgeyAmbientField(modifier = Modifier.matchParentSize())
        }
        SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
            val sharedScope = this
            // One ambient clock feeds every grove medallion in the trail and
            // detail without another infinite transition.
            CompositionLocalProvider(LocalGroveBobPhase provides bobPhase) {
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
                            variant = variant,
                            copy = copy,
                            sessions = sessions,
                            target = target,
                            levelFraction = levelFraction,
                            withinStage = withinStage,
                            stageIndex = stageIndex,
                            nextStage = nextStage,
                            bobPhase = bobPhase,
                            sharedTransition = sharedTransition,
                            onDismiss = onDismiss,
                            onStartFocus = onStartFocus,
                            onStageSelected = onStageSelected,
                            topScroll = topScroll,
                            bottomScroll = bottomScroll,
                            standardScroll = standardScroll,
                            stageFocusRequesters = stageFocusRequesters,
                            restoreFocusThreshold = restoreFocusThreshold,
                            onFocusRestored = { restoreFocusThreshold = null },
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
    }

    celebrationStage?.let { stage ->
        GardenUnlockCelebration(
            stage = stage,
            copy = copy,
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
                modifier = Modifier.semantics { heading() },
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
                    modifier = Modifier.semantics { heading() },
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
                    maxLines = 2,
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
    variant: GardenVariant,
    copy: GardenCopy,
    sessions: Int,
    target: Int,
    levelFraction: Float,
    withinStage: Float,
    stageIndex: Int,
    nextStage: GardenStageCopy?,
    bobPhase: State<Float>,
    sharedTransition: NudgeySharedTransition,
    onDismiss: () -> Unit,
    onStartFocus: () -> Unit,
    onStageSelected: (Int?) -> Unit,
    topScroll: ScrollState,
    bottomScroll: ScrollState,
    standardScroll: ScrollState,
    stageFocusRequesters: Map<Int, FocusRequester>,
    restoreFocusThreshold: Int?,
    onFocusRestored: () -> Unit,
) {
    val posture = LocalNudgeyPosture.current
    val unlockedStages = copy.stages.count { sessions >= it.threshold }
    // The 3D garden extra is the tree ordinal (0..4), never the garden
    // stage index (0..3 further below): overview.treeStage already applies
    // the shipped treeStage(gardenProgressFor(total).level) rule (20
    // sessions per level, capped at ROOTED), and levelFraction together
    // with sessionsUntilNextStage(sessions, target) are the within-tree-
    // stage values this dialog has already computed.
    val sessionsToNextTreeStage = sessionsUntilNextStage(sessions, target)
    if (posture.isTabletop) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                GardenHeader(
                    title = stringResource(copy.titleRes),
                    subtitle = stringResource(copy.subtitleRes),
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
                    GardenHero(
                        variant = variant,
                        sessions = sessions,
                        stageIndex = stageIndex,
                        withinStage = withinStage,
                        treeStage = overview.treeStage,
                        treeWithinStage = levelFraction,
                        sessionsToNext = sessionsToNextTreeStage,
                        bobPhase = bobPhase,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    GardenCrest(
                        copy = copy,
                        currentStreak = overview.currentStreak,
                        unlockedStages = unlockedStages,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                    GardenProgressCard(
                        copy = copy,
                        sessions = sessions,
                        target = target,
                        fraction = levelFraction,
                        nextStage = nextStage,
                        onNextStage = nextStage?.let { stage -> { onStageSelected(stage.threshold) } },
                    )
                    if (sessions == 0) {
                        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                        GardenZeroSessionCard(copy = copy, onStartFocus = onStartFocus)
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
                GardenTrail(
                    copy = copy,
                    variant = variant,
                    sessions = sessions,
                    bobPhase = bobPhase,
                    sharedTransition = sharedTransition,
                    onStageSelected = onStageSelected,
                    stageFocusRequesters = stageFocusRequesters,
                    restoreFocusThreshold = restoreFocusThreshold,
                    onFocusRestored = onFocusRestored,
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
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Cap the reading measure on landscape/wide windows. widthIn must
            // precede fillMaxWidth so the cap is respected.
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                GardenHeader(
                    title = stringResource(copy.titleRes),
                    subtitle = stringResource(copy.subtitleRes),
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
                    GardenHero(
                        variant = variant,
                        sessions = sessions,
                        stageIndex = stageIndex,
                        withinStage = withinStage,
                        treeStage = overview.treeStage,
                        treeWithinStage = levelFraction,
                        sessionsToNext = sessionsToNextTreeStage,
                        bobPhase = bobPhase,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                    GardenCrest(
                        copy = copy,
                        currentStreak = overview.currentStreak,
                        unlockedStages = unlockedStages,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                    GardenProgressCard(
                        copy = copy,
                        sessions = sessions,
                        target = target,
                        fraction = levelFraction,
                        nextStage = nextStage,
                        onNextStage = nextStage?.let { stage -> { onStageSelected(stage.threshold) } },
                    )
                    if (sessions == 0) {
                        Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                        GardenZeroSessionCard(copy = copy, onStartFocus = onStartFocus)
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                    GardenTrail(
                        copy = copy,
                        variant = variant,
                        sessions = sessions,
                        bobPhase = bobPhase,
                        sharedTransition = sharedTransition,
                        onStageSelected = onStageSelected,
                        stageFocusRequesters = stageFocusRequesters,
                        restoreFocusThreshold = restoreFocusThreshold,
                        onFocusRestored = onFocusRestored,
                    )
                    Spacer(modifier = Modifier.height(NudgeySpacing.XXLarge))
                }
            }
        }
    }
}

@Composable
private fun GardenHero(
    variant: GardenVariant,
    sessions: Int,
    stageIndex: Int,
    withinStage: Float,
    treeStage: ProgressTreeStage,
    treeWithinStage: Float,
    sessionsToNext: Int,
    bobPhase: State<Float>,
) {
    // The 3D extras use the tree stage (ordinal 0..4), not the garden stage
    // index (0..3, thresholds 0/5/10/20) the 2D hero art grows within:
    // treeStage arrives already derived from the shipped 20-per-level rule
    // (see GardenMainContent), treeWithinStage is that tree stage's
    // fraction, and sessionsToNext counts to the next tree stage. Presence
    // is the app-root world snapshot, read here so only the hero
    // recomposes when it changes (same read as the Progress ecosystem hero).
    val onEnter3D = rememberGrove3DLauncher(
        stageOrdinal = treeStage.ordinal,
        withinStage = treeWithinStage,
        presence = LocalNudgeyWorldState.current.presence,
        world = variant,
        sessionsToNext = sessionsToNext,
    )
    val enter3DA11yLabel = stringResource(Res.string.progress_garden_enter_3d_a11y)
    // 3D entry is living-variant only. Plain/light/dark themes
    // (LIGHT/DARK/DARK_PLAIN) map to REEF in gardenVariantFor and reach this
    // dialog only via the GARDEN deep link, but must get no 3D entry (spec:
    // plain/light themes get no 3D entry). gardenOpensFromJourney is the
    // existing predicate for exactly the living set (FOREST/FIRE/Ocean incl.
    // OCEAN_LIGHT); ThemeId.isNeutral alone covers only LIGHT/DARK_PLAIN.
    val show3DEntry = gardenOpensFromJourney(nudgeyTheme().id)
    Box(modifier = Modifier.fillMaxWidth()) {
        when (variant) {
            GardenVariant.GROVE -> GroveHeroCard(
                fraction = withinStage,
                stageIndex = stageIndex,
                bobPhase = bobPhase,
            )
            GardenVariant.EMBER -> EmberHero(sessions = sessions, bobPhase = bobPhase)
            GardenVariant.REEF -> ReefHero(sessions = sessions, bobPhase = bobPhase)
        }

        // Bonus tap target over the hero art, below the chip in z-order so
        // the chip stays the primary, discoverable entry into the same
        // garden. Clipped to the shared hero-card shape so the press
        // indication cannot spill past the rounded corners. One wrapper
        // here covers every variant (GroveHeroCard/EmberHero/ReefHero are
        // rendered by this function only), mirroring the Progress hero.
        // matchParentSize (not fillMaxSize): this Box wraps the hero inside
        // a vertically scrolling column, where max height is unbounded and
        // fillMaxSize would collapse the layer to the 48dp minimum touch
        // target instead of the hero height.
        if (show3DEntry) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(NudgeyRadius.XXLarge))
                    .semantics { contentDescription = enter3DA11yLabel }
                    .clickable(
                        role = Role.Button,
                        onClickLabel = enter3DA11yLabel,
                        onClick = onEnter3D,
                    )
                    .testTag("garden_3d_art"),
            )

            Grove3DChip(
                onClick = onEnter3D,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(NudgeySpacing.Large),
            )
        }
    }
}

@Composable
private fun GroveHeroCard(
    fraction: Float,
    stageIndex: Int,
    bobPhase: State<Float>,
) {
    val palette = nudgeyTheme().palette
    val shape = RoundedCornerShape(NudgeyRadius.XXLarge)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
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
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.radialGradient(
                        listOf(
                            palette.accent.copy(alpha = 0.18f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )
        GroveHero(
            fraction = fraction,
            stageIndex = stageIndex,
            bobPhase = bobPhase,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun GardenZeroSessionCard(
    copy: GardenCopy,
    onStartFocus: () -> Unit,
) {
    NudgeyEmptyState(
        title = stringResource(copy.emptyTitleRes),
        body = stringResource(copy.emptyBodyRes),
        slot = ThemeAssetSlot.PROGRESS_SAPLING,
        fallbackArt = ProgressRes.drawable.progress_sapling,
        actionLabel = stringResource(Res.string.home_start_focus),
        onAction = onStartFocus,
        compact = true,
    )
}

/**
 * A compact, merged growth summary under the hero: real streak and unlocked
 * stages. The progress card directly below owns the next-stage text and 48dp
 * action, so the crest does not duplicate that line.
 */
@Composable
private fun GardenCrest(
    copy: GardenCopy,
    currentStreak: Int,
    unlockedStages: Int,
) {
    val palette = nudgeyTheme().palette
    val largeText = LocalDensity.current.fontScale > 1.3f
    val shape = RoundedCornerShape(NudgeyRadius.XLarge)
    val streakLabel = stringResource(Res.string.profile_stat_day_streak)
    val streakValue = progressDayCount(currentStreak)
    val stagesLabel = stringResource(Res.string.progress_garden_stages)
    val stagesValue = "$unlockedStages / ${copy.stages.size}"
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("garden_crest")
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = 0.58f))
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.20f), shape)
            .semantics(mergeDescendants = true) {}
            .padding(NudgeySpacing.Medium),
    ) {
        if (largeText) {
            CrestStat(label = streakLabel, value = streakValue, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(6.dp))
            CrestStat(label = stagesLabel, value = stagesValue, modifier = Modifier.fillMaxWidth())
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CrestStat(label = streakLabel, value = streakValue, modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(30.dp)
                        .background(palette.glassBorderTop.copy(alpha = 0.30f)),
                )
                Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
                CrestStat(label = stagesLabel, value = stagesValue, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CrestStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMid,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * The growth trail: a non-lazy Column so every stage node (and its tag) is
 * composed, with a vine/current line behind the four stage portraits.
 */
@Composable
private fun GardenTrail(
    copy: GardenCopy,
    variant: GardenVariant,
    sessions: Int,
    bobPhase: State<Float>,
    sharedTransition: NudgeySharedTransition,
    onStageSelected: (Int?) -> Unit,
    stageFocusRequesters: Map<Int, FocusRequester>,
    restoreFocusThreshold: Int?,
    onFocusRestored: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val unlockedCount = copy.stages.count { sessions >= it.threshold }
    val currentThreshold = copy.stages.lastOrNull { sessions >= it.threshold }?.threshold
    val nextStage = copy.stages.firstOrNull { sessions < it.threshold }
    // Runs after the trail is composed again, so the originating row exists.
    LaunchedEffect(restoreFocusThreshold) {
        val threshold = restoreFocusThreshold ?: return@LaunchedEffect
        stageFocusRequesters[threshold]?.requestFocus()
        onFocusRestored()
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = NudgeySpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.progress_garden_stages),
            modifier = Modifier
                .weight(1f)
                .semantics { heading() },
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textHigh,
        )
        Text(
            text = "$unlockedCount / ${copy.stages.size}",
            style = MaterialTheme.typography.labelMedium,
            color = palette.textMid,
        )
    }
    Box(modifier = Modifier.fillMaxWidth().testTag("garden_trail")) {
        GardenTrailLine(
            variant = variant,
            modifier = Modifier.matchParentSize(),
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            copy.stages.forEachIndexed { index, stage ->
                GardenTrailNode(
                    stage = stage,
                    unlocked = sessions >= stage.threshold,
                    remaining = (stage.threshold - sessions).coerceAtLeast(0),
                    isCurrent = stage.threshold == currentThreshold,
                    isNext = stage == nextStage,
                    bobPhase = bobPhase,
                    sharedTransition = sharedTransition,
                    focusRequester = stageFocusRequesters[stage.threshold],
                    onClick = { onStageSelected(stage.threshold) },
                )
                if (index != copy.stages.lastIndex) {
                    Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                }
            }
        }
    }
    Spacer(modifier = Modifier.height(10.dp))
    Text(
        text = stringResource(copy.footerRes),
        modifier = Modifier.fillMaxWidth(),
        style = MaterialTheme.typography.labelMedium,
        color = palette.textLow,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun GardenTrailLine(
    variant: GardenVariant,
    modifier: Modifier = Modifier,
) {
    val palette = nudgeyTheme().palette
    val layoutDirection = LocalLayoutDirection.current
    val color = when (variant) {
        GardenVariant.GROVE -> palette.accentSecondary.copy(alpha = 0.34f)
        GardenVariant.EMBER -> palette.accentTertiary.copy(alpha = 0.32f)
        GardenVariant.REEF -> palette.accent.copy(alpha = 0.30f)
    }
    Canvas(modifier = modifier) {
        val anchor = 42.dp.toPx()
        val x = if (layoutDirection == LayoutDirection.Rtl) size.width - anchor else anchor
        val top = 24.dp.toPx()
        val bottom = (size.height - 24.dp.toPx()).coerceAtLeast(top)
        drawLine(
            color = color,
            start = Offset(x, top),
            end = Offset(x, bottom),
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun GardenTrailNode(
    stage: GardenStageCopy,
    unlocked: Boolean,
    remaining: Int,
    isCurrent: Boolean,
    isNext: Boolean,
    bobPhase: State<Float>,
    sharedTransition: NudgeySharedTransition,
    focusRequester: FocusRequester?,
    onClick: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val statusLabel = if (unlocked) {
        stringResource(Res.string.progress_garden_unlocked)
    } else {
        stringResource(Res.string.progress_garden_sessions_to_unlock, remaining)
    }
    val stateLabel = if (isCurrent) {
        "${stringResource(Res.string.progress_garden_current)}, $statusLabel"
    } else {
        statusLabel
    }
    val shape = RoundedCornerShape(NudgeyRadius.Large)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("garden_stage_${stage.threshold}")
            .clip(shape)
            .background(palette.glassTintTop.copy(alpha = if (unlocked) 0.62f else 0.34f))
            .border(
                width = if (isCurrent || isNext) 1.3.dp else 1.dp,
                color = when {
                    isCurrent -> palette.accent.copy(alpha = 0.62f)
                    isNext -> palette.accent.copy(alpha = 0.42f)
                    else -> palette.glassBorderTop.copy(alpha = 0.16f)
                },
                shape = shape,
            )
            .then(
                if (focusRequester != null) {
                    Modifier.focusRequester(focusRequester)
                } else {
                    Modifier
                },
            )
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { stateDescription = stateLabel }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TrailStageArt(
            stage = stage,
            unlocked = unlocked,
            isCurrent = isCurrent,
            bobPhase = bobPhase,
            sharedTransition = sharedTransition,
        )
        Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(stage.titleRes),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (unlocked) palette.textHigh else palette.textMid,
            )
            Text(
                text = statusLabel,
                modifier = Modifier.clearAndSetSemantics {},
                style = MaterialTheme.typography.bodySmall,
                color = if (isNext || isCurrent) palette.accentInk else palette.textMid,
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
private fun TrailStageArt(
    stage: GardenStageCopy,
    unlocked: Boolean,
    isCurrent: Boolean,
    bobPhase: State<Float>,
    sharedTransition: NudgeySharedTransition,
) {
    val palette = nudgeyTheme().palette
    Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
        if (isCurrent) {
            Canvas(modifier = Modifier.matchParentSize()) {
                // Read the ambient snapshot in the draw lambda so the pulse
                // redraws instead of recomposing the whole trail each frame.
                val pulse = 0.5f + 0.5f * sin(bobPhase.value * 6.2832f)
                drawCircle(
                    color = palette.accent.copy(alpha = 0.10f + 0.18f * pulse),
                    radius = size.minDimension * (0.36f + 0.06f * pulse),
                )
            }
        }
        when (val art = stage.art) {
            is GardenStageArt.ProceduralTree -> GroveStageMedallion(
                stageIndex = art.stageIndex,
                unlocked = unlocked,
                size = 52.dp,
                modifier = Modifier.nudgeySharedElement(
                    transition = sharedTransition,
                    key = "garden-stage-${stage.threshold}",
                ),
            )
            is GardenStageArt.Asset -> Image(
                painter = themePainter(art.slot, ProgressRes.drawable.progress_sapling),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(52.dp)
                    .nudgeySharedElement(
                        transition = sharedTransition,
                        key = "garden-stage-${stage.threshold}",
                    )
                    .clip(CircleShape)
                    .alpha(if (unlocked) 1f else 0.38f),
            )
        }
    }
}

@Composable
private fun EmberHero(
    sessions: Int,
    bobPhase: State<Float>,
) {
    val palette = nudgeyTheme().palette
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
        // Warm light pooling up from the basalt floor, not a cool reef halo.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            palette.accent.copy(alpha = 0.10f),
                            palette.accentTertiary.copy(alpha = 0.18f),
                        ),
                    ),
                ),
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read the shared ambient snapshot inside the draw lambda so frames
            // redraw without recomposing the hero (single loop per screen).
            val phase = bobPhase.value
            gardenEmbers.forEach { ember ->
                val travel = (phase * ember.speed + ember.seed) % 1f
                val x = size.width * ember.x +
                    sin((phase * 2f + ember.phase) * 6.2832f) * ember.sway.dp.toPx()
                // Rise from below the card to just past the top edge.
                val y = size.height * (1.04f - travel * 1.12f)
                val radius = ember.sizeDp.dp.toPx()
                val twinkle = 0.5f + 0.5f * sin((phase * 3f + ember.phase) * 6.2832f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.accentGlow.copy(alpha = 0.26f * twinkle),
                            Color.Transparent,
                        ),
                        center = Offset(x, y),
                        radius = radius * 3.4f,
                    ),
                    radius = radius * 3.4f,
                    center = Offset(x, y),
                )
                drawCircle(
                    color = palette.accentTertiary.copy(alpha = 0.58f * twinkle),
                    radius = radius,
                    center = Offset(x, y),
                )
            }
        }

        GardenMedallion(
            slot = ThemeAssetSlot.GARDEN_MANTA,
            size = 196.dp,
            unlocked = sessions >= 10,
            phase = 0.62f,
            bobPhase = bobPhase,
            motion = GardenMedallionMotion.EMBER_RISE,
            modifier = Modifier.align(Alignment.Center).offset(y = (-10).dp),
        )
        GardenMedallion(
            slot = ThemeAssetSlot.GARDEN_JELLYFISH,
            size = NudgeyArtSize.Compact,
            unlocked = sessions >= 5,
            phase = 0.18f,
            bobPhase = bobPhase,
            motion = GardenMedallionMotion.EMBER_RISE,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = NudgeySpacing.XXLarge, end = NudgeySpacing.XLarge),
        )
        GardenMedallion(
            slot = ThemeAssetSlot.GARDEN_TURTLE,
            size = 148.dp,
            unlocked = sessions >= 20,
            phase = 0.84f,
            bobPhase = bobPhase,
            motion = GardenMedallionMotion.EMBER_RISE,
            modifier = Modifier.align(Alignment.BottomEnd).padding(bottom = NudgeySpacing.Large, end = 6.dp),
        )
        GardenMedallion(
            slot = ThemeAssetSlot.GARDEN_CORAL,
            size = 204.dp,
            unlocked = true,
            phase = 0.40f,
            bobPhase = bobPhase,
            motion = GardenMedallionMotion.EMBER_RISE,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 2.dp, bottom = 2.dp),
        )
    }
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
    val lowRam = LocalNudgeyLowRam.current
    val animateLife = !reduceMotion && !lowRam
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
            // frame update triggers a redraw rather than composition. The fish
            // reuse the garden's single ambient phase; the travel math is
            // modulo, so it stays periodic without a second transition.
            val phase = bobPhase.value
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
                        sin((phase * 2f + fish.phase) * 6.2832f) * 0.012f
                    drawOceanFish(
                        center = Offset(
                            x = size.width * tideGardenFishX(fish, phase),
                            y = size.height * lane,
                        ),
                        length = size.width * fish.lengthFraction,
                        bodyColor = colors.body,
                        finColor = colors.fin,
                        stripeColor = colors.stripe,
                        eyeColor = colors.eye,
                        pupilColor = colors.pupil,
                        rotationDegrees = if (fish.movesRight) 0f else 180f,
                        tailPhase = if (!animateLife) {
                            0.9f + index * 1.3f
                        } else {
                            phase * 6.2832f * 42f + index * 1.7f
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

/** How a garden medallion drifts: reef bob vs ember rise-and-sway. */
private enum class GardenMedallionMotion { BOB, EMBER_RISE }

@Composable
private fun GardenMedallion(
    slot: ThemeAssetSlot,
    size: Dp,
    unlocked: Boolean,
    phase: Float,
    bobPhase: State<Float>,
    modifier: Modifier = Modifier,
    motion: GardenMedallionMotion = GardenMedallionMotion.BOB,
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
                    if (!unlocked) {
                        translationX = 0f
                        translationY = 0f
                    } else {
                        when (motion) {
                            GardenMedallionMotion.BOB -> {
                                translationX = 0f
                                translationY = sin((bobPhase.value + phase) * 6.2832f) * 5.dp.toPx()
                            }
                            GardenMedallionMotion.EMBER_RISE -> {
                                translationX = sin((bobPhase.value * 2f + phase) * 6.2832f) * 4.dp.toPx()
                                translationY = sin((bobPhase.value + phase) * 6.2832f) * 3.dp.toPx()
                            }
                        }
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
private fun GardenProgressCard(
    copy: GardenCopy,
    sessions: Int,
    target: Int,
    fraction: Float,
    nextStage: GardenStageCopy?,
    onNextStage: (() -> Unit)?,
) {
    val palette = nudgeyTheme().palette
    val progressLabel = stringResource(Res.string.progress_garden_progress, sessions, target)
    val reduceMotion = rememberReduceMotion()
    val barFraction = fraction.coerceIn(0f, 1f)
    val animationSpec: AnimationSpec<Float> = if (reduceMotion) {
        snap()
    } else {
        nudgeyTween(NudgeyMotion.Emphasized)
    }
    val animatedFraction by animateFloatAsState(
        targetValue = barFraction,
        animationSpec = animationSpec,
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
                text = "${(barFraction * 100).toInt()}%",
                modifier = Modifier.clearAndSetSemantics {},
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
                        stringResource(nextStage.titleRes),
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
                text = stringResource(copy.completeRes),
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMid,
            )
        }
    }
}

@Composable
private fun GardenPill(
    text: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    maxLines: Int = 1,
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
        maxLines = maxLines,
    )
}

@Composable
private fun GardenStageDetailScreen(
    stage: GardenStageCopy,
    unlocked: Boolean,
    remaining: Int,
    sessions: Int,
    target: Int,
    sharedTransition: NudgeySharedTransition,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val detailTitle = stringResource(stage.titleRes)
    val largeText = LocalDensity.current.fontScale > 1.3f
    val cardFocusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { cardFocusRequester.requestFocus() }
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
                .pointerInput(Unit) { detectTapGestures(onTap = { onDismiss() }) },
        )
        BoxWithConstraints(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = NudgeySpacing.XXLarge)
                .fillMaxWidth()
                .widthIn(max = 420.dp),
        ) {
            // Keep the fixed header/close reachable while the body scrolls at
            // 2x font or in a short landscape window.
            val cardMaxHeight = maxHeight * 0.9f
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = cardMaxHeight)
                    .then(cardSurface)
                    .focusRequester(cardFocusRequester)
                    .focusable()
                    .semantics { paneTitle = detailTitle }
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(NudgeySpacing.XLarge),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = detailTitle,
                        modifier = Modifier
                            .weight(1f)
                            .semantics { heading() },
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                ) {
                    when (val art = stage.art) {
                        is GardenStageArt.ProceduralTree -> Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            GroveStageMedallion(
                                stageIndex = art.stageIndex,
                                unlocked = unlocked,
                                size = 190.dp,
                                modifier = Modifier
                                    .nudgeySharedElement(
                                        transition = sharedTransition,
                                        key = "garden-stage-${stage.threshold}",
                                    )
                                    .testTag("garden_stage_art"),
                            )
                        }
                        is GardenStageArt.Asset -> Image(
                            painter = themePainter(art.slot, ProgressRes.drawable.progress_sapling),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .nudgeySharedElement(
                                    transition = sharedTransition,
                                    key = "garden-stage-${stage.threshold}",
                                )
                                .testTag("garden_stage_art"),
                        )
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                    val statusText = if (unlocked) {
                        stringResource(Res.string.progress_garden_unlocked)
                    } else {
                        stringResource(Res.string.progress_garden_sessions_to_unlock, remaining)
                    }
                    val progressText = stringResource(Res.string.progress_garden_progress, sessions, target)
                    if (largeText) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            GardenPill(
                                text = statusText,
                                accent = unlocked,
                                maxLines = 2,
                            )
                            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                            Text(
                                text = progressText,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textMid,
                            )
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GardenPill(
                                text = statusText,
                                accent = unlocked,
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = progressText,
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.textMid,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                    Text(
                        text = stringResource(stage.descriptionRes),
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
    }
}

@Composable
private fun GardenUnlockCelebration(
    stage: GardenStageCopy,
    copy: GardenCopy,
    onDismiss: () -> Unit,
) {
    val palette = nudgeyTheme().palette
    val reduceMotion = rememberReduceMotion()
    val largeText = LocalDensity.current.fontScale > 1.3f
    val artFrame = if (largeText) 190.dp else 260.dp
    val bloom = if (largeText) 150.dp else 230.dp
    val artSize = if (largeText) 160.dp else NudgeyArtSize.Hero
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
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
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
                                modifier = Modifier.size(artFrame),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(bloom)
                                        .background(
                                            Brush.radialGradient(
                                                listOf(
                                                    palette.accent.copy(alpha = 0.34f),
                                                    Color.Transparent,
                                                ),
                                            ),
                                        ),
                                )
                                Box(modifier = Modifier.size(artSize)) {
                                    when (val art = stage.art) {
                                        is GardenStageArt.ProceduralTree -> GroveStageMedallion(
                                            stageIndex = art.stageIndex,
                                            unlocked = true,
                                            size = artSize,
                                            modifier = Modifier.testTag("garden_unlock_art"),
                                        )
                                        is GardenStageArt.Asset -> {
                                            Image(
                                                painter = themePainter(art.slot, ProgressRes.drawable.progress_sapling),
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
                                                    .border(
                                                        NudgeyRingWeight.Heavy,
                                                        palette.accent.copy(alpha = 0.60f),
                                                        CircleShape,
                                                    ),
                                            )
                                        }
                                    }
                                }
                            }
                            Text(
                                text = stringResource(copy.newStageTitleRes),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = palette.accentInk,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(stage.titleRes),
                                modifier = Modifier.semantics { heading() },
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = palette.textHigh,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                            Text(
                                text = stringResource(
                                    copy.unlockBodyRes,
                                    stringResource(stage.titleRes),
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
    }
}
