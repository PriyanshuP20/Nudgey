package com.littlebridge.nudgey

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.component.NudgeyLogo
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.BackdropSlot
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.ThemeId
import com.littlebridge.nudgey.core.designsystem.theme.ThemedBackdrop
import com.littlebridge.nudgey.core.designsystem.theme.WarmCanvas
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.theme.themedBackdrop
import com.littlebridge.nudgey.localization.Res
import com.littlebridge.nudgey.localization.splash_tagline
import org.jetbrains.compose.resources.stringResource
import kotlin.math.sin

@Composable
fun NudgeySplashScreen(
    modifier: Modifier = Modifier,
    animateReveal: Boolean = true,
) {
    val reveal = remember(animateReveal) { Animatable(if (animateReveal) 0f else 1f) }
    LaunchedEffect(animateReveal) {
        if (animateReveal) {
            reveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            )
        }
    }

    val theme = nudgeyTheme()
    val palette = theme.palette
    val backdrop = themedBackdrop(
        BackdropSlot.SPLASH,
        painterResource(R.drawable.nudgey_splash_background),
    )
    val forestArtwork = theme.id == ThemeId.FOREST
    val chromeTop = if (forestArtwork) Color.White.copy(alpha = 0.16f) else palette.glassBorderTop // theme-allow: forest artwork chrome, byte-identical
    val chromeBottom = if (forestArtwork) ForestNight.copy(alpha = 0.34f) else palette.glassTintBottom // theme-allow: forest artwork chrome, byte-identical
    val chromeBorder = if (forestArtwork) Color.White.copy(alpha = 0.26f) else palette.glassBorderTop // theme-allow: forest artwork chrome, byte-identical
    val taglineColor = if (forestArtwork) WarmCanvas else palette.textHigh // theme-allow: forest artwork chrome, byte-identical

    Box(modifier = modifier.fillMaxSize()) {
        when (backdrop) {
            is ThemedBackdrop.Artwork -> {
                Image(
                    painter = backdrop.painter,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.5f to Color.Transparent,
                                1f to palette.screenOverlayBottom,
                            ),
                        ),
                )
            }
            is ThemedBackdrop.Gradient -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(backdrop.colors)),
            )
        }
        if (theme.id == ThemeId.OCEAN) {
            OceanSplashBubbles(modifier = Modifier.matchParentSize())
        }
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    alpha = reveal.value
                    val scale = 0.92f + (0.08f * reveal.value)
                    scaleX = scale
                    scaleY = scale
                },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .shadow(28.dp, RoundedCornerShape(44.dp))
                    .clip(RoundedCornerShape(44.dp))
                    .background(
                        Brush.radialGradient(
                            listOf(
                                chromeTop,
                                chromeBottom,
                            ),
                        ),
                    )
                    .border(1.dp, chromeBorder, RoundedCornerShape(44.dp)),
                contentAlignment = Alignment.Center,
            ) {
                NudgeyLogo(size = 132.dp)
            }
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = stringResource(Res.string.splash_tagline),
                color = taglineColor,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private data class SplashBubble(
    val x: Float,
    val radius: Float,
    val phase: Float,
)

private val splashBubbles = listOf(
    SplashBubble(0.10f, 9f, 0.05f),
    SplashBubble(0.18f, 4f, 0.42f),
    SplashBubble(0.27f, 6f, 0.74f),
    SplashBubble(0.34f, 3f, 0.22f),
    SplashBubble(0.63f, 5f, 0.58f),
    SplashBubble(0.72f, 8f, 0.12f),
    SplashBubble(0.79f, 4f, 0.66f),
    SplashBubble(0.88f, 6f, 0.34f),
    SplashBubble(0.93f, 3f, 0.86f),
    SplashBubble(0.06f, 5f, 0.62f),
    SplashBubble(0.55f, 3f, 0.90f),
    SplashBubble(0.45f, 2f, 0.50f),
)

@Composable
private fun OceanSplashBubbles(modifier: Modifier = Modifier) {
    val reduceMotion = rememberReduceMotion()
    val transition = rememberInfiniteTransition(label = "oceanSplashBubbles")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "oceanSplashRise",
    )
    Canvas(modifier = modifier) {
        val phase = if (reduceMotion) 0.42f else progress
        splashBubbles.forEach { bubble ->
            val rise = (phase + bubble.phase) % 1f
            val x = size.width * bubble.x + sin((rise * 6.28f) + bubble.phase * 6.28f) * 14f
            val y = size.height * (1.08f - rise * 1.16f)
            val center = Offset(x, y)
            drawCircle(
                color = Color(0xFF8BFFF2).copy(alpha = 0.07f),
                radius = bubble.radius,
                center = center,
            )
            drawCircle(
                color = Color(0xFF8BFFF2).copy(alpha = 0.20f),
                radius = bubble.radius,
                center = center,
                style = Stroke(width = 1.2.dp.toPx()),
            )
        }
    }
}
