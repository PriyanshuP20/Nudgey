@file:OptIn(androidx.compose.animation.ExperimentalSharedTransitionApi::class)

package com.littlebridge.nudgey

import androidx.compose.ui.semantics.Role
import com.littlebridge.nudgey.core.designsystem.theme.BorderMist
import com.littlebridge.nudgey.core.designsystem.theme.SoftMint
import androidx.compose.material.icons.filled.Check
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.activity.compose.BackHandler
import android.content.Context
import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.text.font.FontWeight
import com.littlebridge.nudgey.localization.onboarding_goal_build_habit
import com.littlebridge.nudgey.localization.onboarding_goal_build_habit_desc
import com.littlebridge.nudgey.localization.onboarding_goal_continue
import com.littlebridge.nudgey.localization.onboarding_goal_less_focus
import com.littlebridge.nudgey.localization.onboarding_goal_less_focus_desc
import com.littlebridge.nudgey.localization.onboarding_goal_reduce_scrolling
import com.littlebridge.nudgey.localization.onboarding_goal_reduce_scrolling_desc
import com.littlebridge.nudgey.localization.onboarding_goal_skip
import com.littlebridge.nudgey.localization.onboarding_goal_sleep_better
import com.littlebridge.nudgey.localization.onboarding_goal_sleep_better_desc
import com.littlebridge.nudgey.localization.onboarding_goal_subtitle
import com.littlebridge.nudgey.localization.onboarding_goal_title
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySharedTransition
import com.littlebridge.nudgey.core.designsystem.nudgeySharedElement
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.feature.home.FIRST_SESSION_MINUTES
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.MistSurface
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyEmerald
import com.littlebridge.nudgey.core.designsystem.theme.OceanColorScheme
import com.littlebridge.nudgey.core.designsystem.theme.OceanLightColorScheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.WarmCanvas
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.premium_first_session_body
import com.littlebridge.nudgey.localization.premium_first_session_title
import com.littlebridge.nudgey.localization.today_focus_minutes
import com.littlebridge.nudgey.localization.today_start_focus
import com.littlebridge.nudgey.localization.value_prop_back
import com.littlebridge.nudgey.localization.value_prop_cta
import com.littlebridge.nudgey.localization.value_prop_next
import com.littlebridge.nudgey.localization.value_prop_next_page
import com.littlebridge.nudgey.localization.value_prop_previous_page
import com.littlebridge.nudgey.localization.value_prop_skip
import com.littlebridge.nudgey.core.domain.profile.OnboardingGoal
import com.littlebridge.nudgey.localization.value_prop_page_1_description
import com.littlebridge.nudgey.localization.value_prop_page_2_description
import com.littlebridge.nudgey.localization.value_prop_page_3_description
import com.littlebridge.nudgey.localization.value_prop_page_indicator
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import com.littlebridge.nudgey.core.designsystem.NudgeyArtSize
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing

private data class ValueProposition(
    val imageRes: Int,
    val description: StringResource,
)

private val valuePropositionDescriptions = listOf(
    Res.string.value_prop_page_1_description,
    Res.string.value_prop_page_2_description,
    Res.string.value_prop_page_3_description,
)

private fun valuePropositionsFor(themeId: ThemeId): List<ValueProposition> =
    // zip keeps the pager size tied to whichever list is shorter instead of
    // throwing if a future pack ever adds or drops a page.
    valuePropositionArt(themeId).zip(valuePropositionDescriptions) { imageRes, description ->
        ValueProposition(imageRes, description)
    }

@Composable
fun ValuePropositionScreen(
    onContinue: (OnboardingGoal?) -> Unit,
    modifier: Modifier = Modifier,
    sharedTransition: NudgeySharedTransition? = null,
) {
    val context = LocalContext.current
    val theme = nudgeyTheme()
    val palette = theme.palette
    val isOcean = theme.id.isOcean
    val valuePropositions = remember(theme.id) { valuePropositionsFor(theme.id) }
    // Ocean art is a bright sunrise illustration; the default forest near-black
    // still reads on it, but the bottom scrim should take the Ocean deep-water
    // tone instead of tinting the sea green. Ocean Light uses the same art, so
    // it needs the same deep scrim rather than its pale backdrop token.
    val bottomScrim = if (isOcean) OceanColorScheme.background else ForestNight
    // Baked Ocean dots sit at ~61% of the art height. Crop/TopCenter hides them
    // once the window is wider than ~0.75:1 (landscape, split-screen), so fall
    // back to the live pill there instead of losing the progress indicator.
    val configuration = LocalConfiguration.current
    val screenAspect = configuration.screenWidthDp.toFloat() /
        configuration.screenHeightDp.coerceAtLeast(1)
    val showLiveDots = !isOcean || screenAspect > 0.75f
    val lastPage = valuePropositions.lastIndex
    val savedPage = remember { OnboardingPreferences.page(context).coerceIn(0, lastPage) }
    val pagerState = rememberPagerState(
        initialPage = savedPage,
        pageCount = { valuePropositions.size },
    )
    val scope = rememberCoroutineScope()
    val layoutDirection = LocalLayoutDirection.current
    var hintsVisible by rememberSaveable { mutableStateOf(true) }
    var goalStep by rememberSaveable { mutableStateOf(false) }
    var selectedGoal by rememberSaveable { mutableStateOf<OnboardingGoal?>(null) }
    val previousPageLabel = stringResource(Res.string.value_prop_previous_page)
    val nextPageLabel = stringResource(Res.string.value_prop_next_page)

    BackHandler(enabled = goalStep) { goalStep = false }

    // Mutually exclusive: while the goal overlay is open, Back must dismiss
    // it instead of scrolling the pager underneath.
    BackHandler(enabled = !goalStep && pagerState.currentPage > 0) {
        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
    }
    LaunchedEffect(pagerState.settledPage) {
        OnboardingPreferences.setPage(context, pagerState.settledPage)
    }

    var hintsDeadline by rememberSaveable { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        if (!hintsVisible) return@LaunchedEffect
        // An absolute deadline survives rotation; recreation waits out only the
        // remaining time instead of showing the hints for another five seconds.
        val deadline = if (hintsDeadline == 0L) {
            (SystemClock.elapsedRealtime() + 5_000L).also { hintsDeadline = it }
        } else hintsDeadline
        delay((deadline - SystemClock.elapsedRealtime()).coerceAtLeast(0L))
        hintsVisible = false
    }

    LaunchedEffect(pagerState.isScrollInProgress) {
        if (pagerState.isScrollInProgress) {
            hintsVisible = false
        }
    }

    Box(modifier = modifier.fillMaxSize().background(WarmCanvas)) { // theme-allow: onboarding art is brand-light on every theme
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .semantics {
                    customActions = buildList {
                        if (pagerState.currentPage > 0) {
                            add(
                                CustomAccessibilityAction(previousPageLabel) {
                                    hintsVisible = false
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                    }
                                    true
                                },
                            )
                        }
                        if (pagerState.currentPage < valuePropositions.lastIndex) {
                            add(
                                CustomAccessibilityAction(nextPageLabel) {
                                    hintsVisible = false
                                    scope.launch {
                                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                    }
                                    true
                                },
                            )
                        }
                    }
                }
                .pointerInput(valuePropositions.size, layoutDirection) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val up = waitForUpOrCancellation() ?: return@awaitEachGesture
                        if (up.position.y > size.height * 0.82f) return@awaitEachGesture

                        hintsVisible = false
                        val isLeft = down.position.x < size.width / 2f
                        val previousSide = isLeft == (layoutDirection == LayoutDirection.Ltr)
                        val target = if (previousSide) {
                            pagerState.currentPage - 1
                        } else {
                            pagerState.currentPage + 1
                        }
                        if (target in valuePropositions.indices) {
                            scope.launch { pagerState.animateScrollToPage(target) }
                        }
                    }
                },
        ) { page ->
            val proposition = valuePropositions[page]
            Image(
                painter = painterResource(proposition.imageRes),
                contentDescription = stringResource(proposition.description),
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier
                    .fillMaxSize()
                    // Include the actual drawable id so tests catch a pack that
                    // was accidentally wired to the wrong resources.
                    .testTag("onboarding_art_${page + 1}_${proposition.imageRes}"),
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(NudgeyArtSize.Hero)
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        // Ocean art already fades to deep water; a lighter scrim
                        // keeps the reef visible while hiding the extension seam.
                        1f to bottomScrim.copy(alpha = if (isOcean) 0.46f else 0.55f), // theme-allow: brand scrim under the value-prop CTA
                    ),
                ),
        )

        if (isOcean) {
            // The Ocean art starts with dark seaweed at the very top; a light
            // scrim keeps the dark status-bar icons readable without changing
            // the rest of the composition.
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.40f),
                                Color.Transparent,
                            ),
                        ),
                    ),
            )
        }

        // The Ocean pages carry their own dots and a strong CTA; the translucent
        // Forest-style side arrows lose contrast over the bright artwork.
        AnimatedVisibility(
            visible = hintsVisible && !isOcean && pagerState.currentPage > 0,
            modifier = Modifier.align(Alignment.CenterStart).padding(start = NudgeySpacing.Medium),
            enter = fadeIn(nudgeyTween()),
            exit = fadeOut(nudgeyTween()),
        ) {
            PagerArrow(pointsLeft = true)
        }

        AnimatedVisibility(
            visible = hintsVisible && !isOcean && pagerState.currentPage < valuePropositions.lastIndex,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = NudgeySpacing.Medium),
            enter = fadeIn(nudgeyTween()),
            exit = fadeOut(nudgeyTween()),
        ) {
            PagerArrow(pointsLeft = false)
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Small),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(
                    Res.string.value_prop_page_indicator,
                    pagerState.currentPage + 1,
                    valuePropositions.size,
                ),
                style = MaterialTheme.typography.labelMedium,
                color = ForestNight.copy(alpha = 0.72f),
            )
            TextButton(
                onClick = { onContinue(null) },
                modifier = Modifier.testTag("onboarding_skip"),
            ) {
                Text(
                    text = stringResource(Res.string.value_prop_skip),
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestNight,
                )
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = NudgeySpacing.XXLarge, vertical = NudgeySpacing.XLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Ocean pages carry their own progress dots in the baked artwork;
            // drawing the live pill too would show two indicators. Short/wide
            // windows crop the baked dots, so the live pill returns there.
            if (showLiveDots) {
                val indicatorDescription = stringResource(
                    Res.string.value_prop_page_indicator,
                    pagerState.currentPage + 1,
                    valuePropositions.size,
                )
                Row(
                    modifier = Modifier
                        .shadow(
                            elevation = 14.dp,
                            shape = NudgeyRadius.PillShape,
                            ambientColor = Color.Black.copy(alpha = 0.26f),
                            spotColor = Color.Black.copy(alpha = 0.18f),
                        )
                        .clip(NudgeyRadius.PillShape)
                        .background( // theme-allow: indicator pill floats on brand-light onboarding imagery
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.58f),
                                    WarmCanvas.copy(alpha = 0.78f),
                                ),
                            ),
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.62f), NudgeyRadius.PillShape) // theme-allow: light pill rim
                        .padding(horizontal = NudgeySpacing.Medium, vertical = 9.dp)
                        .testTag("onboarding_page_dots")
                        .semantics { contentDescription = indicatorDescription },
                    horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(valuePropositions.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(if (active) 10.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (active) NudgeyEmerald else ForestNight.copy(alpha = 0.22f)), // theme-allow: dots sit on the light onboarding pill
                        )
                    }
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (pagerState.currentPage > 0) {
                    TextButton(
                        onClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage - 1)
                            }
                        },
                        modifier = Modifier.testTag("onboarding_back"),
                    ) {
                        // Ocean's bright page 3 window leaves white text just
                        // under AA; a small dark pill keeps it legible on both
                        // the dark character and the bright window.
                        Box(
                            modifier = if (isOcean) {
                                Modifier
                                    .background(
                                        ForestNight.copy(alpha = 0.55f),
                                        NudgeyRadius.PillShape,
                                    )
                                    .padding(
                                        horizontal = NudgeySpacing.Medium,
                                        vertical = 2.dp,
                                    )
                            } else {
                                Modifier
                            },
                        ) {
                            Text(
                                text = stringResource(Res.string.value_prop_back),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    shadow = if (isOcean) {
                                        Shadow(
                                            color = ForestNight.copy(alpha = 0.72f),
                                            offset = Offset(0f, 1f),
                                            blurRadius = 5f,
                                        )
                                    } else {
                                        null
                                    },
                                ),
                                color = if (isOcean) Color.White else ForestNight,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Button(
                onClick = {
                    if (pagerState.currentPage < valuePropositions.lastIndex) {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        goalStep = true
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp).testTag("onboarding_continue"),
                shape = RoundedCornerShape(NudgeyRadius.Medium),
                border = BorderStroke(1.dp, palette.glassBorderTop.copy(alpha = 0.34f)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.onAccent,
                ),
            ) {
                Text(
                    text = stringResource(
                        if (pagerState.currentPage < valuePropositions.lastIndex) {
                            Res.string.value_prop_next
                        } else {
                            Res.string.value_prop_cta
                        },
                    ),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
        if (goalStep) {
            GoalStep(
                selected = selectedGoal,
                onSelect = { selectedGoal = it },
                onContinue = { onContinue(selectedGoal) },
                onSkip = { onContinue(null) },
                sharedTransition = sharedTransition,
            )
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun GoalStep(
    selected: OnboardingGoal?,
    onSelect: (OnboardingGoal) -> Unit,
    onContinue: () -> Unit,
    onSkip: () -> Unit,
    sharedTransition: NudgeySharedTransition? = null,
) {
    val context = LocalContext.current
    val theme = nudgeyTheme()
    val palette = theme.palette
    val isOcean = theme.id.isOcean
    // The goal step is a brand-light surface even in the dark Ocean theme, so
    // use the light Ocean container/ink pair rather than the dark-surface ink.
    val selectionColor = if (isOcean) OceanLightColorScheme.primaryContainer else SoftMint
    val selectionAccent = if (isOcean) OceanLightColorScheme.primary else NudgeyEmerald
    val ctaColor = if (isOcean) palette.accent else NudgeyEmerald
    val ctaContent = if (isOcean) palette.onAccent else Color.White
    val ink = if (isOcean) OceanLightColorScheme.onBackground else ForestNight
    val inkMuted = ink.copy(alpha = 0.72f)
    val inkFaint = ink.copy(alpha = 0.66f)
    val pageBackground = if (isOcean) {
        Brush.verticalGradient(
            listOf(
                OceanLightColorScheme.background,
                OceanLightColorScheme.surfaceVariant,
            ),
        )
    } else {
        Brush.verticalGradient(
            listOf(
                WarmCanvas,
                MistSurface,
            ),
        )
    }
    val cardColor = if (isOcean) {
        Color.White.copy(alpha = 0.86f)
    } else {
        Color.White.copy(alpha = 0.72f)
    }
    val cardBorder = if (isOcean) OceanLightColorScheme.outlineVariant else BorderMist
    val badgeIcon = if (isOcean) Icons.Outlined.Waves else Icons.Outlined.Eco
    val badgeTint = if (isOcean) OceanLightColorScheme.primary else NudgeyEmerald
    val badgeBackground = if (isOcean) OceanLightColorScheme.primaryContainer else SoftMint
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = NudgeySpacing.XXLarge, vertical = NudgeySpacing.Large)
            .testTag("onboarding_goal_step"),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(badgeBackground),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = null,
                    tint = badgeTint,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            Text(
                text = stringResource(Res.string.onboarding_goal_title),
                style = MaterialTheme.typography.displaySmall,
                color = ink,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Text(
                text = stringResource(Res.string.onboarding_goal_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = inkMuted,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            OnboardingGoal.entries.forEach { goal ->
                val active = goal == selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (active) {
                                Modifier.nudgeySharedElement(sharedTransition, FirstSessionCardKey)
                            } else {
                                Modifier
                            },
                        )
                        .padding(vertical = 5.dp)
                        .clip(RoundedCornerShape(NudgeyRadius.Medium))
                        .background(if (active) selectionColor else cardColor)
                        .border(
                            1.dp,
                            if (active) selectionAccent else cardBorder,
                            RoundedCornerShape(NudgeyRadius.Medium),
                        )
                        .selectable(
                            selected = active,
                            role = Role.RadioButton,
                            onClick = { onSelect(goal) },
                        )
                        .testTag("onboarding_goal_${goal.name.lowercase()}")
                        .padding(NudgeySpacing.Large),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(goal.titleRes()),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = ink,
                        )
                        Text(
                            text = stringResource(goal.descriptionRes()),
                            style = MaterialTheme.typography.bodySmall,
                            color = inkFaint,
                        )
                    }
                    if (active) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = selectionAccent,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = onContinue,
                enabled = selected != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("onboarding_goal_continue"),
                shape = RoundedCornerShape(NudgeyRadius.Medium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ctaColor,
                    contentColor = ctaContent,
                ),
            ) {
                Text(stringResource(Res.string.onboarding_goal_continue))
            }
            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_goal_skip"),
            ) {
                Text(
                    text = stringResource(Res.string.onboarding_goal_skip),
                    color = inkMuted,
                )
            }
        }
    }
}

private const val FirstSessionCardKey = "premium-first-session-card"

/**
 * The single card a user lands on after choosing a goal: it makes the choice
 * concrete, then offers one gentle focus session or an Explore escape hatch.
 * The card shares its bounds with the selected goal row so the two screens read
 * as one choreographed step rather than a navigation jump.
 */
@Composable
fun FirstSessionScreen(
    goal: OnboardingGoal,
    onStart: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    sharedTransition: NudgeySharedTransition? = null,
) {
    val palette = nudgeyTheme().palette
    val haptics = rememberNudgeyHaptics()
    var entered by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
        // Exactly one selection cue for the hand-off from goal to first action.
        haptics.perform(NudgeyHaptic.SELECTION)
    }
    val cardShape = RoundedCornerShape(NudgeyRadius.XLarge)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WarmCanvas) // theme-allow: onboarding art is brand-light on every theme
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("premium_first_session"),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = entered,
            enter = fadeIn(nudgeyTween(NudgeyMotion.Slow)) +
                slideInVertically(nudgeyTween(NudgeyMotion.Slow)) { it / 10 },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NudgeySpacing.XXLarge)
                    .nudgeySharedElement(sharedTransition, FirstSessionCardKey)
                    .nudgeyStaticGlass(
                        shape = cardShape,
                        tintTop = Color.White.copy(alpha = 0.92f),
                        tintBottom = WarmCanvas.copy(alpha = 0.96f),
                        borderBrush = Brush.verticalGradient(
                            listOf(
                                palette.glassBorderTop.copy(alpha = 0.30f),
                                palette.accent.copy(alpha = 0.32f),
                            ),
                        ),
                        shadowRadius = 20.dp,
                        sheenAlpha = 0.08f,
                    )
                    .clip(cardShape)
                    .padding(NudgeySpacing.XXLarge)
                    .testTag("premium_first_session_card"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WbSunny,
                        contentDescription = null,
                        tint = palette.accentInk,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                Text(
                    text = stringResource(Res.string.premium_first_session_title),
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = ForestNight,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                Text(
                    text = stringResource(
                        Res.string.premium_first_session_body,
                        stringResource(goal.titleRes()),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = ForestNight.copy(alpha = 0.76f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                Text(
                    text = stringResource(Res.string.today_focus_minutes, FIRST_SESSION_MINUTES),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.accentInk,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                Button(
                    onClick = onStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("premium_first_session_start"),
                    shape = RoundedCornerShape(NudgeyRadius.Medium),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent,
                    ),
                ) {
                    Text(stringResource(Res.string.today_start_focus))
                }
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("premium_first_session_explore"),
                ) {
                    Text(
                        text = stringResource(Res.string.onboarding_goal_skip),
                        color = ForestNight.copy(alpha = 0.72f),
                    )
                }
            }
        }
    }
}

private fun OnboardingGoal.titleRes(): StringResource = when (this) {
    OnboardingGoal.LESS_FOCUS -> Res.string.onboarding_goal_less_focus
    OnboardingGoal.BUILD_HABIT -> Res.string.onboarding_goal_build_habit
    OnboardingGoal.SLEEP_BETTER -> Res.string.onboarding_goal_sleep_better
    OnboardingGoal.REDUCE_SCROLLING -> Res.string.onboarding_goal_reduce_scrolling
}

private fun OnboardingGoal.descriptionRes(): StringResource = when (this) {
    OnboardingGoal.LESS_FOCUS -> Res.string.onboarding_goal_less_focus_desc
    OnboardingGoal.BUILD_HABIT -> Res.string.onboarding_goal_build_habit_desc
    OnboardingGoal.SLEEP_BETTER -> Res.string.onboarding_goal_sleep_better_desc
    OnboardingGoal.REDUCE_SCROLLING -> Res.string.onboarding_goal_reduce_scrolling_desc
}

@Composable
private fun PagerArrow(pointsLeft: Boolean) {
    val palette = nudgeyTheme().palette
    Box(
        modifier = Modifier
            .size(44.dp)
            .shadow(
                elevation = 12.dp,
                shape = CircleShape,
                ambientColor = Color.Black.copy(alpha = 0.30f),
                spotColor = Color.Black.copy(alpha = 0.22f),
            )
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.glassBorderTop.copy(alpha = 0.16f),
                        palette.glassOverlaySolid.copy(alpha = 0.42f),
                    ),
                ),
            )
            .border(1.dp, palette.glassBorderTop.copy(alpha = 0.28f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (pointsLeft) {
                Icons.AutoMirrored.Filled.KeyboardArrowLeft
            } else {
                Icons.AutoMirrored.Filled.KeyboardArrowRight
            },
            contentDescription = null,
            tint = palette.textHigh,
            modifier = Modifier.size(28.dp),
        )
    }
}
