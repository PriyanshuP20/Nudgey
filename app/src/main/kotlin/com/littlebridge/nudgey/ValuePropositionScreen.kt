package com.littlebridge.nudgey

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.nudgeyTween
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.NudgeyEmerald
import com.littlebridge.nudgey.core.designsystem.theme.WarmCanvas
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.value_prop_cta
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

private val valuePropositions = listOf(
    ValueProposition(R.drawable.nudgey_value_prop_1, Res.string.value_prop_page_1_description),
    ValueProposition(R.drawable.nudgey_value_prop_2, Res.string.value_prop_page_2_description),
    ValueProposition(R.drawable.nudgey_value_prop_3, Res.string.value_prop_page_3_description),
)

@Composable
fun ValuePropositionScreen(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { valuePropositions.size })
    val scope = rememberCoroutineScope()
    var hintsVisible by rememberSaveable { mutableStateOf(true) }
    val palette = nudgeyTheme().palette

    LaunchedEffect(Unit) {
        delay(5_000)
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
                .pointerInput(valuePropositions.size) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val up = waitForUpOrCancellation() ?: return@awaitEachGesture
                        if (up.position.y > size.height * 0.82f) return@awaitEachGesture

                        hintsVisible = false
                        val target = if (down.position.x < size.width / 2f) {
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
                modifier = Modifier.fillMaxSize(),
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
                        1f to ForestNight.copy(alpha = 0.55f), // theme-allow: brand scrim under the value-prop CTA
                    ),
                ),
        )

        AnimatedVisibility(
            visible = hintsVisible && pagerState.currentPage > 0,
            modifier = Modifier.align(Alignment.CenterStart).padding(start = NudgeySpacing.Medium),
            enter = fadeIn(nudgeyTween()),
            exit = fadeOut(nudgeyTween()),
        ) {
            PagerArrow(pointsLeft = true)
        }

        AnimatedVisibility(
            visible = hintsVisible && pagerState.currentPage < valuePropositions.lastIndex,
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = NudgeySpacing.Medium),
            enter = fadeIn(nudgeyTween()),
            exit = fadeOut(nudgeyTween()),
        ) {
            PagerArrow(pointsLeft = false)
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = NudgeySpacing.XXLarge, vertical = NudgeySpacing.XLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val indicatorDescription = stringResource(
                Res.string.value_prop_page_indicator,
                pagerState.currentPage + 1,
                valuePropositions.size,
            )
            Row(
                modifier = Modifier
                    .shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(50),
                        ambientColor = Color.Black.copy(alpha = 0.26f),
                        spotColor = Color.Black.copy(alpha = 0.18f),
                    )
                    .clip(RoundedCornerShape(50))
                    .background( // theme-allow: indicator pill floats on brand-light onboarding imagery
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.58f),
                                WarmCanvas.copy(alpha = 0.78f),
                            ),
                        ),
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.62f), RoundedCornerShape(50)) // theme-allow: light pill rim
                    .padding(horizontal = NudgeySpacing.Medium, vertical = 9.dp)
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
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth().height(56.dp).testTag("onboarding_continue"),
                shape = RoundedCornerShape(NudgeyRadius.Medium),
                border = BorderStroke(1.dp, palette.glassBorderTop.copy(alpha = 0.34f)),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = palette.onAccent,
                ),
            ) {
                Text(
                    text = stringResource(Res.string.value_prop_cta),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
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
            imageVector = if (pointsLeft) Icons.Default.KeyboardArrowLeft else Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.textHigh,
            modifier = Modifier.size(28.dp),
        )
    }
}
