package com.littlebridge.nudgey.core.designsystem.component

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kashif_e.backdrop.Backdrop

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
    shape: Shape = RoundedCornerShape(26.dp),
    tintTop: Color = Color(0xFF0D2A21).copy(alpha = 0.20f),
    tintBottom: Color = Color(0xFF071A14).copy(alpha = 0.28f),
    fallbackTop: Color = Color(0xFF0D2A21),
    fallbackBottom: Color = Color(0xFF071A14),
    borderBrush: Brush = Brush.verticalGradient(
        listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f)),
    ),
    titleColor: Color = Color(0xFFF8FAF6),
    closeTint: Color = Color(0xFFB7CDBE),
    closeTintTop: Color = Color.White.copy(alpha = 0.10f),
    closeTintBottom: Color = Color.White.copy(alpha = 0.04f),
    textureAlpha: Float = 0.46f,
    content: @Composable ColumnScope.() -> Unit,
) {
    val surface = if (backdrop != null) {
        Modifier.nudgeyGlassSurface(
            backdrop = backdrop,
            shape = shape,
            tintTop = tintTop,
            tintBottom = tintBottom,
            blurRadius = 14.dp,
            lensHeight = 20.dp,
            lensAmount = 28.dp,
            shadowRadius = 20.dp,
            shadowColor = Color.Black.copy(alpha = 0.45f),
            highlightAlpha = 1f,
        )
    } else {
        Modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(fallbackTop, fallbackBottom)),
            )
    }
    val closeSurface = if (backdrop != null) {
        Modifier.nudgeyGlassCircle(
            backdrop = backdrop,
            tintTop = closeTintTop,
            tintBottom = closeTintBottom,
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.06f))
    }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth(0.9f)
                .widthIn(max = 420.dp)
                .then(surface)
                .clip(shape)
                .border(
                    width = 1.dp,
                    brush = borderBrush,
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
                                    fallbackTop.copy(alpha = 0.40f),
                                    fallbackBottom.copy(alpha = 0.50f),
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
                                Color.White.copy(alpha = 0.14f),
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
                    .padding(22.dp),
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
                        color = titleColor,
                    )
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .then(closeSurface)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onDismiss)
                            .semantics { contentDescription = closeContentDescription },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = closeIcon,
                            contentDescription = null,
                            tint = closeTint,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                content()
            }
        }
    }
}
