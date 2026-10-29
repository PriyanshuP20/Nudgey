package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.theme.DeepSurface
import com.littlebridge.nudgey.core.designsystem.theme.ElectricLime
import com.littlebridge.nudgey.core.designsystem.theme.ForestNight
import com.littlebridge.nudgey.core.designsystem.theme.WarmCanvas

/** Shared glass snackbar host used above the floating navigation bar. */
@Composable
fun NudgeyGlassSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(18.dp),
) {
    SnackbarHost(
        hostState = hostState,
        modifier = modifier,
    ) { data ->
        Snackbar(
            snackbarData = data,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = shape,
                    ambientColor = Color.Black.copy(alpha = 0.30f),
                    spotColor = Color.Black.copy(alpha = 0.30f),
                )
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            DeepSurface.copy(alpha = 0.92f),
                            ForestNight.copy(alpha = 0.96f),
                        ),
                    ),
                )
                .border(1.dp, Color.White.copy(alpha = 0.16f), shape),
            shape = shape,
            containerColor = Color.Transparent,
            contentColor = WarmCanvas,
            actionColor = ElectricLime,
            dismissActionContentColor = WarmCanvas.copy(alpha = 0.72f),
        )
    }
}
