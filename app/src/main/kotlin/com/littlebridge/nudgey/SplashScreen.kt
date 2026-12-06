package com.littlebridge.nudgey

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.component.ForestAmbientFireflies
import com.littlebridge.nudgey.core.designsystem.LocalReduceMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.motionDuration
import com.littlebridge.nudgey.core.designsystem.component.NudgeyLogo
import com.littlebridge.nudgey.core.designsystem.component.OceanAmbientBubbles
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsScene
import com.littlebridge.nudgey.core.designsystem.component.emberlands.EmberlandsSceneVariant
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
import com.littlebridge.nudgey.core.designsystem.NudgeyArtSize

@Composable
fun NudgeySplashScreen(
    modifier: Modifier = Modifier,
    animateReveal: Boolean = true,
) {
    val reduceMotion = LocalReduceMotion.current
    // Persist that the reveal already ran so rotation recreates the mark at its
    // final opacity instead of replaying the entrance.
    var revealDone by rememberSaveable { mutableStateOf(false) }
    val reveal = remember(animateReveal) {
        Animatable(if (animateReveal && !revealDone && !reduceMotion) 0f else 1f)
    }
    LaunchedEffect(animateReveal, reduceMotion) {
        if (!animateReveal) return@LaunchedEffect
        if (reduceMotion) {
            reveal.snapTo(1f)
            revealDone = true
        } else if (!revealDone) {
            revealDone = true
            reveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = motionDuration(NudgeyMotion.ExtraSlow, reduceMotion),
                ),
            )
        }
    }

    val theme = nudgeyTheme()
    val palette = theme.palette
    val isFire = theme.id.isFire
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
        if (isFire) {
            // Emberlands replaces the flat Fire gradient and carries its own
            // sparse embers, so the splash never stacks a second ember field.
            EmberlandsScene(
                variant = EmberlandsSceneVariant.SPLASH,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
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
        }
        if (theme.id.isOcean) {
            OceanAmbientBubbles(
                modifier = Modifier.matchParentSize(),
                alphaScale = 1f,
            )
        }
        if (theme.id.isForest) {
            ForestAmbientFireflies(
                modifier = Modifier.matchParentSize(),
                alphaScale = 1f,
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp)
                .graphicsLayer {
                    // The system splash icon is transparent; fade the in-app
                    // mark in at its final size instead of rescaling it.
                    alpha = reveal.value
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
                NudgeyLogo(size = NudgeyArtSize.Compact)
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
