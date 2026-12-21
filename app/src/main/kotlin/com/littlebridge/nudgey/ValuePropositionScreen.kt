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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Waves
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Forest
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import android.app.Activity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.NudgeyHaptic
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.NudgeySharedTransition
import com.littlebridge.nudgey.core.designsystem.nudgeySharedElement
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsSigilVector
import com.littlebridge.nudgey.core.designsystem.component.NudgeyAmbientField
import com.littlebridge.nudgey.core.designsystem.component.nudgeyStaticGlass
import com.littlebridge.nudgey.core.designsystem.motion.LocalNudgeyWorldState
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.rememberNudgeyHaptics
import com.littlebridge.nudgey.feature.home.firstSessionMinutes
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.MistSurface
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyEmerald
import com.littlebridge.nudgey.core.designsystem.theme.OceanColorScheme
import com.littlebridge.nudgey.core.designsystem.theme.OceanLightColorScheme
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.firstSessionArtPainter
import com.littlebridge.nudgey.core.designsystem.theme.themePainterOrNull
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.WarmCanvas
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.auth_continue_guest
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
    val isFire = theme.id.isFire
    val valuePropositions = remember(theme.id) { valuePropositionsFor(theme.id) }
    // Ocean art is a bright sunrise illustration; the default forest near-black
    // still reads on it, but the bottom scrim should take the Ocean deep-water
    // tone instead of tinting the sea green. Ocean Light uses the same art, so
    // it needs the same deep scrim rather than its pale backdrop token. Ember's
    // pages are dark volcanic art and scrim into their own background.
    val bottomScrim = when {
        isFire -> theme.material.background
        isOcean -> OceanColorScheme.background
        else -> ForestNight
    }
    // Baked Ocean dots sit at ~61% of the art height. Crop/TopCenter hides them
    // once the window is wider than ~0.75:1 (landscape, split-screen), so fall
    // back to the live pill there instead of losing the progress indicator.
    val configuration = LocalConfiguration.current
    val screenAspect = configuration.screenWidthDp.toFloat() /
        configuration.screenHeightDp.coerceAtLeast(1)
    // Ember pages carry no baked chrome, so the live dots are always required.
    val showLiveDots = isFire || !isOcean || screenAspect > 0.75f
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isFire) theme.material.background else WarmCanvas),
    ) { // theme-allow: onboarding art is brand-light on every theme except Ember's dark pack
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
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(proposition.imageRes),
                    // Ember pages carry the promise as live text below; do not
                    // announce the same paragraph twice.
                    contentDescription = if (isFire) {
                        null
                    } else {
                        stringResource(proposition.description)
                    },
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier
                        .fillMaxSize()
                        // Include the actual drawable id so tests catch a pack
                        // that was accidentally wired to the wrong resources.
                        .testTag("onboarding_art_${page + 1}_${proposition.imageRes}"),
                )
                // Wave 2 living postcards: the homeland's ambient field drifts
                // over the postcard art (living worlds only; Fire pages keep
                // their art-only treatment). Decorative only — the pager,
                // page persistence, and art tag above are untouched.
                val postcardAlpha = onboardingAmbientAlpha(
                    presence = LocalNudgeyWorldState.current.presence,
                    livingWorld = theme.id.isForest || isOcean,
                )
                if (postcardAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("onboarding_postcard_presence_${page + 1}"),
                    ) {
                        NudgeyAmbientField(
                            modifier = Modifier.fillMaxSize(),
                            alphaScale = postcardAlpha,
                        )
                    }
                }
                if (isFire) {
                    // Ember pages are art-only (no baked headline), so the live,
                    // localized promise renders over the near-black top area.
                    // No scrim is needed: the art's upper third is near-black.
                    Text(
                        text = stringResource(proposition.description),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                        ),
                        color = palette.textHigh,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(
                                start = 32.dp,
                                end = 32.dp,
                                top = 104.dp,
                            )
                            // ~34 characters per line at headlineSmall; the
                            // left cap keeps the copy column readable on tablets.
                            .widthIn(max = 340.dp)
                            .testTag("onboarding_fire_copy_${page + 1}"),
                    )
                }
            }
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
        // Forest-style side arrows lose contrast over the bright artwork. Ember
        // keeps its arrows visible because the dark art has no baked chrome.
        AnimatedVisibility(
            visible = (isFire || hintsVisible) && !isOcean && pagerState.currentPage > 0,
            modifier = Modifier.align(Alignment.CenterStart).padding(start = NudgeySpacing.Medium),
            enter = fadeIn(nudgeyTween()),
            exit = fadeOut(nudgeyTween()),
        ) {
            PagerArrow(pointsLeft = true)
        }

        AnimatedVisibility(
            visible = (isFire || hintsVisible) && !isOcean &&
                pagerState.currentPage < valuePropositions.lastIndex,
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
                color = if (isFire) palette.textMid else ForestNight.copy(alpha = 0.72f),
            )
            TextButton(
                onClick = { onContinue(null) },
                modifier = Modifier.testTag("onboarding_skip"),
            ) {
                Text(
                    text = stringResource(Res.string.value_prop_skip),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isFire) palette.textHigh else ForestNight,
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
                                    if (isFire) {
                                        palette.glassTintTop.copy(alpha = 0.82f)
                                    } else {
                                        Color.White.copy(alpha = 0.58f)
                                    },
                                    if (isFire) {
                                        palette.glassTintBottom.copy(alpha = 0.88f)
                                    } else {
                                        WarmCanvas.copy(alpha = 0.78f)
                                    },
                                ),
                            ),
                        )
                        .border(
                            1.dp,
                            if (isFire) {
                                palette.glassBorderTop.copy(alpha = 0.30f)
                            } else {
                                Color.White.copy(alpha = 0.62f) // theme-allow: light pill rim
                            },
                            NudgeyRadius.PillShape,
                        )
                        .padding(horizontal = NudgeySpacing.Medium, vertical = 9.dp)
                        .testTag("onboarding_page_dots")
                        // The visible page counter already announces this for
                        // Ember; keep the dots decorative there.
                        .then(
                            if (isFire) {
                                Modifier
                            } else {
                                Modifier.semantics {
                                    contentDescription = indicatorDescription
                                }
                            },
                        ),
                    horizontalArrangement = Arrangement.spacedBy(NudgeySpacing.Small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(valuePropositions.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .size(if (active) 10.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        active && isFire -> palette.accent
                                        active -> NudgeyEmerald
                                        isFire -> palette.textFaint
                                        else -> ForestNight.copy(alpha = 0.22f) // theme-allow: dots sit on the light onboarding pill
                                    },
                                ),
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
                        // the dark character and the bright window. Ember's dark
                        // art gets the same treatment from its palette.
                        val backPill = when {
                            isOcean -> ForestNight.copy(alpha = 0.55f)
                            isFire -> palette.glassOverlaySolid.copy(alpha = 0.62f)
                            else -> null
                        }
                        Box(
                            modifier = if (backPill != null) {
                                Modifier
                                    .background(backPill, NudgeyRadius.PillShape)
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
                                color = when {
                                    isOcean -> Color.White
                                    isFire -> palette.textHigh
                                    else -> ForestNight
                                },
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            val ctaText = stringResource(
                if (pagerState.currentPage < valuePropositions.lastIndex) {
                    Res.string.value_prop_next
                } else {
                    Res.string.value_prop_cta
                },
            )
            val ctaShape = RoundedCornerShape(NudgeyRadius.Medium)
            val onCtaClick: () -> Unit = {
                if (pagerState.currentPage < valuePropositions.lastIndex) {
                    scope.launch {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    }
                } else {
                    goalStep = true
                }
            }
            if (isFire) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(ctaShape)
                        .background(Brush.horizontalGradient(palette.actionGradient))
                        .border(
                            1.dp,
                            palette.glassBorderTop.copy(alpha = 0.34f),
                            ctaShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Button(
                        onClick = onCtaClick,
                        modifier = Modifier.fillMaxSize().testTag("onboarding_continue"),
                        shape = ctaShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = palette.onAccent,
                        ),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text(text = ctaText, style = MaterialTheme.typography.labelLarge)
                    }
                }
            } else {
                Button(
                    onClick = onCtaClick,
                    modifier = Modifier.fillMaxWidth().height(56.dp).testTag("onboarding_continue"),
                    shape = ctaShape,
                    border = BorderStroke(1.dp, palette.glassBorderTop.copy(alpha = 0.34f)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent,
                    ),
                ) {
                    Text(text = ctaText, style = MaterialTheme.typography.labelLarge)
                }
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
    val theme = nudgeyTheme()
    val palette = theme.palette
    val isOcean = theme.id.isOcean
    val isFire = theme.id.isFire
    val backdrop = themePainterOrNull(ThemeAssetSlot.UPDATE_HERO)
    val ink = when {
        isOcean -> ForestNight
        isFire -> palette.textHigh
        else -> Color.White
    }
    val inkMuted = ink.copy(alpha = 0.74f)
    val inkFaint = ink.copy(alpha = 0.62f)
    // theme-allow: onboarding art is a full-bleed illustration that needs a
    // theme-specific contrast scrim independent of the app palette. Ember uses
    // its own background with a warm ember tint so the light ink stays readable.
    val scrim = when {
        isOcean -> Brush.verticalGradient(
            listOf(
                Color(0xD2EAFBFF),
                Color(0xD2D8F5F2),
                Color(0x669FDDE8),
            ),
        )
        isFire -> Brush.verticalGradient(
            listOf(
                theme.material.background.copy(alpha = 0.42f),
                palette.accentSecondary.copy(alpha = 0.10f),
                theme.material.background.copy(alpha = 0.92f),
            ),
        )
        else -> Brush.verticalGradient(
            listOf(
                Color(0x5C102419),
                Color(0x992A5C36),
                Color(0xD90C2513),
            ),
        )
    }
    val cardColor = when {
        isOcean -> Color.White.copy(alpha = 0.78f)
        isFire -> palette.glassTintTop.copy(alpha = 0.62f)
        else -> Color(0x554B7C4F)
    }
    val selectedColor = when {
        isOcean -> Color.White.copy(alpha = 0.92f)
        isFire -> palette.accent.copy(alpha = 0.22f)
        else -> Color(0x7BA3D68C)
    }
    val cardBorder = when {
        isOcean -> Color.White.copy(alpha = 0.85f)
        isFire -> palette.glassBorderTop.copy(alpha = 0.32f)
        else -> Color(0x8E8EC389)
    }
    val accent = when {
        isOcean -> OceanLightColorScheme.primary
        isFire -> palette.accent
        else -> Color(0xFFBFE39E)
    }
    val iconBadge = when {
        isOcean -> Color.White.copy(alpha = 0.72f)
        isFire -> palette.accent.copy(alpha = 0.20f)
        else -> Color(0x468EC389)
    }
    val iconTint = when {
        isOcean -> OceanLightColorScheme.primary
        isFire -> palette.accentInk
        else -> Color(0xFFE4F6D8)
    }
    val ctaDisabledContainer = when {
        isOcean -> Color.White.copy(alpha = 0.66f)
        isFire -> palette.glassOverlaySolid.copy(alpha = 0.55f)
        else -> Color(0x99A9C08A)
    }
    val ctaDisabledContent = when {
        isOcean -> ForestNight.copy(alpha = 0.38f)
        isFire -> palette.textFaint
        else -> Color.White.copy(alpha = 0.56f)
    }

    // Goal-step art is edge-to-edge: Ocean is a light surface, every other
    // theme is dark. MainActivity cannot know the overlay is open, so own the
    // status-bar polarity here and restore it when the goal step closes.
    val view = LocalView.current
    DisposableEffect(isOcean) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previous = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = isOcean
        onDispose {
            if (previous != null) controller.isAppearanceLightStatusBars = previous
        }
    }

    Box(modifier = Modifier.fillMaxSize().testTag("onboarding_goal_step")) {
        backdrop?.let { painter ->
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier.fillMaxSize().testTag("onboarding_goal_backdrop"),
                contentScale = ContentScale.Crop,
            )
        }
        Box(modifier = Modifier.fillMaxSize().background(scrim))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = NudgeySpacing.XXLarge, vertical = NudgeySpacing.Large),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        when {
                            isOcean -> Color(0xFF12889B)
                            isFire -> palette.accent.copy(alpha = 0.22f)
                            else -> Color(0xFFCDEB9D)
                        },
                    )
                    .testTag("onboarding_goal_app_icon"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = when {
                        isOcean -> Icons.Outlined.Waves
                        isFire -> EmberlandsSigilVector
                        else -> Icons.Outlined.Eco
                    },
                    contentDescription = null,
                    tint = when {
                        isOcean -> Color.White
                        isFire -> palette.accentInk
                        else -> Color(0xFF1B5E20)
                    },
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            Text(
                text = stringResource(Res.string.onboarding_goal_title),
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                ),
                color = ink,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.Small))
            Text(
                text = stringResource(Res.string.onboarding_goal_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = inkMuted,
            )
            Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
            // The goal list scrolls independently so 200% text and long
            // locales never push the Continue CTA off-screen.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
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
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(NudgeyRadius.Large))
                        .background(if (active) selectedColor else cardColor)
                        .border(
                            1.dp,
                            if (active) accent else cardBorder,
                            RoundedCornerShape(NudgeyRadius.Large),
                        )
                        .selectable(
                            selected = active,
                            role = Role.RadioButton,
                            onClick = { onSelect(goal) },
                        )
                        .testTag("onboarding_goal_${goal.name.lowercase()}")
                        .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Medium),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(iconBadge)
                            // Wave 2 first seed: selecting a goal rings its
                            // badge (living worlds only; draw-only, so the
                            // row layout and both goal tags are unchanged).
                            .then(
                                if (active && (theme.id.isForest || isOcean)) {
                                    Modifier.border(2.dp, accent, RoundedCornerShape(16.dp))
                                } else {
                                    Modifier
                                },
                            )
                            .testTag("onboarding_goal_art_${goal.name.lowercase()}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = goalMotif(goal, isOcean, isFire),
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(44.dp)
                            .background(cardBorder),
                    )
                    Spacer(modifier = Modifier.width(NudgeySpacing.Medium))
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
                            tint = accent,
                        )
                    }
                }
            }
            }
            Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
            val goalCtaShape = RoundedCornerShape(percent = 50)
            if (isFire && selected != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(goalCtaShape)
                        .background(Brush.horizontalGradient(palette.actionGradient)),
                    contentAlignment = Alignment.Center,
                ) {
                    Button(
                        onClick = onContinue,
                        enabled = true,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("onboarding_goal_continue"),
                        shape = goalCtaShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = palette.onAccent,
                        ),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text(stringResource(Res.string.onboarding_goal_continue))
                    }
                }
            } else {
                Button(
                    onClick = onContinue,
                    enabled = selected != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("onboarding_goal_continue"),
                    shape = goalCtaShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (selected == null) ctaDisabledContainer else accent,
                        contentColor = when {
                            selected == null -> ctaDisabledContent
                            isOcean -> OceanLightColorScheme.onPrimary
                            else -> ForestNight
                        },
                        disabledContainerColor = ctaDisabledContainer,
                        disabledContentColor = ctaDisabledContent,
                    ),
                ) {
                    Text(stringResource(Res.string.onboarding_goal_continue))
                }
            }
            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_goal_skip"),
            ) {
                Text(
                    text = stringResource(Res.string.onboarding_goal_skip),
                    color = ink,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

private fun goalMotif(
    goal: OnboardingGoal,
    isOcean: Boolean,
    isFire: Boolean,
) = when (goal) {
    OnboardingGoal.LESS_FOCUS -> when {
        isOcean -> Icons.Outlined.Waves
        isFire -> EmberlandsSigilVector
        else -> Icons.Outlined.Spa
    }
    OnboardingGoal.BUILD_HABIT -> when {
        isFire -> EmberlandsSigilVector
        else -> Icons.Outlined.Eco
    }
    OnboardingGoal.SLEEP_BETTER -> Icons.Outlined.DarkMode
    OnboardingGoal.REDUCE_SCROLLING -> when {
        isOcean -> Icons.Outlined.WaterDrop
        isFire -> EmberlandsSigilVector
        else -> Icons.Outlined.Forest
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
    val theme = nudgeyTheme()
    val palette = theme.palette
    val isOcean = theme.id.isOcean
    val isFire = theme.id.isFire
    val haptics = rememberNudgeyHaptics()
    var entered by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
        // Exactly one selection cue for the hand-off from goal to first action.
        haptics.perform(NudgeyHaptic.SELECTION)
    }
    val cardShape = RoundedCornerShape(NudgeyRadius.XXLarge)
    val art = firstSessionArtPainter()

    // Brand-light onboarding art on Forest/Ocean; Ember's backdrop is dark
    // volcanic art, so its card flips to volcanic glass with light ink.
    // theme-allow: onboarding art is intentionally theme-owned, not palette-owned.
    val ink = if (isFire) palette.textHigh else ForestNight
    val inkMuted = if (isFire) palette.textMid else ForestNight.copy(alpha = 0.72f)
    val badgeContainer = when {
        isFire -> palette.accent.copy(alpha = 0.20f)
        isOcean -> Color(0xFFCFF3F1)
        else -> Color(0xFFE4F3D4)
    }
    val badgeTint = when {
        isFire -> palette.accentInk
        isOcean -> Color(0xFF0B7F77)
        else -> Color(0xFF3F8F2E)
    }
    val minutesContainer = when {
        isFire -> palette.accent.copy(alpha = 0.16f)
        isOcean -> Color(0xFFD3F2F0)
        else -> Color(0xFFE6F4D8)
    }
    val minutesInk = when {
        isFire -> palette.accentInk
        isOcean -> Color(0xFF0B7F77)
        else -> Color(0xFF3F8F2E)
    }
    val ctaContainer = when {
        isFire -> Brush.horizontalGradient(palette.actionGradient)
        isOcean -> Brush.horizontalGradient(listOf(Color(0xFF159E96), Color(0xFF0B837C)))
        else -> Brush.horizontalGradient(listOf(Color(0xFF8BE04E), Color(0xFF6FCF33)))
    }
    val ctaContent = when {
        isFire -> palette.onAccent
        isOcean -> Color.White
        else -> Color(0xFF12200D)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("premium_first_session"),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = art,
            contentDescription = null,
            modifier = Modifier.fillMaxSize().testTag("first_session_backdrop"),
            contentScale = ContentScale.Crop,
        )
        AnimatedVisibility(
            visible = entered,
            enter = fadeIn(nudgeyTween(NudgeyMotion.Slow)) +
                slideInVertically(nudgeyTween(NudgeyMotion.Slow)) { it / 10 },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NudgeySpacing.XXLarge)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .nudgeySharedElement(sharedTransition, FirstSessionCardKey)
                    .nudgeyStaticGlass(
                        shape = cardShape,
                        tintTop = if (isFire) {
                            palette.glassTintTop
                        } else {
                            Color.White.copy(alpha = 0.78f)
                        },
                        tintBottom = if (isFire) {
                            palette.glassTintBottom
                        } else {
                            Color.White.copy(alpha = 0.62f)
                        },
                        borderBrush = if (isFire) {
                            Brush.verticalGradient(
                                listOf(
                                    palette.glassBorderTop,
                                    palette.glassBorderBottom,
                                ),
                            )
                        } else {
                            Brush.verticalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.85f),
                                    if (isOcean) Color(0xFF9FD9D4).copy(alpha = 0.55f)
                                    else Color(0xFFBEE0A6).copy(alpha = 0.55f),
                                ),
                            )
                        },
                        shadowRadius = if (isFire) 28.dp else 24.dp,
                        shadowColor = if (isFire) {
                            palette.accent.copy(alpha = 0.18f)
                        } else {
                            Color.Black.copy(alpha = 0.24f)
                        },
                        sheenAlpha = if (isFire) 0.06f else 0.10f,
                    )
                    .clip(cardShape)
                    .padding(horizontal = NudgeySpacing.XLarge, vertical = NudgeySpacing.XXLarge)
                    .testTag("premium_first_session_card"),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(badgeContainer)
                        // Wave 2 ring preview: a quiet ring around the badge
                        // previews the focus ring to come (living worlds
                        // only; decorative, no semantics — the real timer
                        // ring keeps its locked TalkBack contract elsewhere).
                        .then(
                            if (theme.id.isForest || isOcean) {
                                Modifier.border(2.dp, badgeTint.copy(alpha = 0.55f), CircleShape)
                            } else {
                                Modifier
                            },
                        )
                        .then(
                            if (isFire) {
                                Modifier.testTag("first_session_fire_badge")
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isFire) {
                            EmberlandsSigilVector
                        } else {
                            Icons.Outlined.WbSunny
                        },
                        contentDescription = null,
                        tint = badgeTint,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                Text(
                    text = stringResource(Res.string.premium_first_session_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = ink,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Small))
                Text(
                    text = stringResource(
                        Res.string.premium_first_session_body,
                        stringResource(goal.titleRes()),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = inkMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(NudgeySpacing.Medium))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(minutesContainer)
                        .padding(horizontal = NudgeySpacing.Large, vertical = NudgeySpacing.Small),
                ) {
                    Text(
                        text = stringResource(Res.string.today_focus_minutes, firstSessionMinutes(goal)),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = minutesInk,
                        modifier = Modifier.testTag("onboarding_first_session_minutes"),
                    )
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.XLarge))
                val firstSessionShape = RoundedCornerShape(percent = 50)
                if (isFire) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clip(firstSessionShape)
                            .background(ctaContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Button(
                            onClick = onStart,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("premium_first_session_start"),
                            shape = firstSessionShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = ctaContent,
                            ),
                            contentPadding = PaddingValues(0.dp),
                        ) {
                            Text(
                                stringResource(Res.string.today_start_focus),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = onStart,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("premium_first_session_start"),
                        shape = firstSessionShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = ctaContent,
                        ),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(firstSessionShape)
                                .background(ctaContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                stringResource(Res.string.today_start_focus),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                            )
                        }
                    }
                }
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("premium_first_session_explore"),
                ) {
                    Text(
                        text = stringResource(Res.string.auth_continue_guest),
                        color = inkMuted,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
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
