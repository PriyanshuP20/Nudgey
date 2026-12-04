package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kashif_e.backdrop.Backdrop
import com.littlebridge.nudgey.core.designsystem.NudgeyGlassLevel
import com.littlebridge.nudgey.core.designsystem.NudgeyMotion
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius
import com.littlebridge.nudgey.core.designsystem.motionDuration
import com.littlebridge.nudgey.core.designsystem.rememberReduceMotion
import com.littlebridge.nudgey.core.designsystem.theme.nudgeyTheme
import com.littlebridge.nudgey.core.designsystem.NudgeySpacing
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch

/**
 * Shared glass dialog shell for the feature modules.
 *
 * A dialog lives in a separate window and cannot reliably sample the page backdrop,
 * so pass the screen [Backdrop] for tint/lens/shadow plus a [texture] painter from the
 * screen's background artwork. The texture is blurred behind the content to preserve
 * the glass read without capturing the dialog itself.
 */
@Composable
fun NudgeyGlassDialog(
    title: String,
    onDismiss: () -> Unit,
    closeContentDescription: String,
    closeIcon: ImageVector,
    modifier: Modifier = Modifier,
    backdrop: Backdrop? = null,
    texture: Painter? = null,
    shape: Shape = RoundedCornerShape(NudgeyRadius.XXLarge),
    tintTop: Color = Color.Unspecified,
    tintBottom: Color = Color.Unspecified,
    fallbackTop: Color = Color.Unspecified,
    fallbackBottom: Color = Color.Unspecified,
    borderBrush: Brush? = null,
    titleColor: Color = Color.Unspecified,
    closeTint: Color = Color.Unspecified,
    closeTintTop: Color = Color.Unspecified,
    closeTintBottom: Color = Color.Unspecified,
    textureAlpha: Float = 0.46f,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = nudgeyTheme().palette
    val resolvedTintTop = if (tintTop == Color.Unspecified) palette.glassTintTop else tintTop
    val resolvedTintBottom = if (tintBottom == Color.Unspecified) palette.glassTintBottom else tintBottom
    val resolvedFallbackTop = if (fallbackTop == Color.Unspecified) palette.glassOverlaySolid else fallbackTop
    val resolvedFallbackBottom = if (fallbackBottom == Color.Unspecified) palette.glassTintBottom else fallbackBottom
    val resolvedBorderBrush = borderBrush ?: Brush.verticalGradient(
        listOf(palette.glassBorderTop, palette.glassBorderBottom),
    )
    val resolvedTitleColor = if (titleColor == Color.Unspecified) palette.textHigh else titleColor
    val resolvedCloseTint = if (closeTint == Color.Unspecified) palette.textMid else closeTint
    val resolvedCloseTintTop = if (closeTintTop == Color.Unspecified) palette.textHigh.copy(alpha = 0.10f) else closeTintTop
    val resolvedCloseTintBottom = if (closeTintBottom == Color.Unspecified) palette.textHigh.copy(alpha = 0.04f) else closeTintBottom
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = resolvedTintTop,
            tintBottom = resolvedTintBottom,
            level = NudgeyGlassLevel.Page,
            shadowColor = Color.Black.copy(alpha = 0.45f),
        )
    } else {
        Modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(resolvedFallbackTop, resolvedFallbackBottom)),
            )
    }
    val closeSurface = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = resolvedCloseTintTop,
            tintBottom = resolvedCloseTintBottom,
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(resolvedCloseTintTop)
    }
    val reduceMotion = rememberReduceMotion()
    val enterDuration = motionDuration(NudgeyMotion.Standard, reduceMotion)
    val exitDuration = motionDuration(NudgeyMotion.Fast, reduceMotion)
    val dialogScale = remember { Animatable(0.92f) }
    val dialogAlpha = remember { Animatable(0f) }
    val scaleState = dialogScale.asState()
    val alphaState = dialogAlpha.asState()
    LaunchedEffect(Unit) {
        if (reduceMotion) {
            dialogScale.snapTo(1f)
            dialogAlpha.snapTo(1f)
        } else {
            val jobs = listOf(
                launch { dialogScale.animateTo(1f, tween(enterDuration, easing = NudgeyMotion.EnterEasing)) },
                launch { dialogAlpha.animateTo(1f, tween(enterDuration)) },
            )
            jobs.joinAll()
        }
    }
    val scope = rememberCoroutineScope()
    var dismissing by remember { mutableStateOf(false) }
    val requestDismiss: () -> Unit = {
        // Back/scrim and the close button share one exit path; the guard keeps
        // a second back press from calling onDismiss twice.
        if (!dismissing) {
            dismissing = true
            scope.launch {
                if (reduceMotion) {
                    dialogScale.snapTo(0.92f)
                    dialogAlpha.snapTo(0f)
                } else {
                    val jobs = listOf(
                        launch { dialogScale.animateTo(0.92f, tween(exitDuration, easing = NudgeyMotion.ExitEasing)) },
                        launch { dialogAlpha.animateTo(0f, tween(exitDuration)) },
                    )
                    jobs.joinAll()
                }
                onDismiss()
            }
        }
    }
    Dialog(
        onDismissRequest = requestDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = modifier
                .graphicsLayer {
                    scaleX = scaleState.value
                    scaleY = scaleState.value
                    alpha = alphaState.value
                }
                .fillMaxWidth(0.9f)
                .widthIn(max = 420.dp)
                .then(surface)
                .clip(shape)
                .border(
                    width = 1.dp,
                    brush = resolvedBorderBrush,
                    shape = shape,
                ),
        ) {
            if (texture != null) {
                Image(
                    painter = texture,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = textureAlpha,
                    modifier = Modifier
                        .matchParentSize()
                        .blur(radius = 18.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    resolvedFallbackTop.copy(alpha = 0.40f),
                                    resolvedFallbackBottom.copy(alpha = 0.50f),
                                ),
                            ),
                        ),
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.14f), // theme-allow: glass sheen highlight is white by design
                                Color.Transparent,
                            ),
                            center = Offset.Zero,
                            radius = 500f,
                        ),
                    ),
            )
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(NudgeySpacing.XXLarge),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 21.sp,
                        ),
                        color = resolvedTitleColor,
                    )
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("dialog_close")
                            .clickable(role = Role.Button, onClick = requestDismiss)
                            .semantics { contentDescription = closeContentDescription },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .then(closeSurface)
                                .clip(CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = closeIcon,
                                contentDescription = null,
                                tint = resolvedCloseTint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(NudgeySpacing.Large))
                content()
            }
        }
    }
}
