package com.littlebridge.nudgey.core.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.resources.Res
import com.littlebridge.nudgey.core.designsystem.resources.nudgey_logo
import com.littlebridge.nudgey.core.designsystem.theme.ThemeAssetSlot
import com.littlebridge.nudgey.core.designsystem.theme.themePainter

@Composable
fun NudgeyLogo(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    Image(
        painter = themePainter(ThemeAssetSlot.LOGO, Res.drawable.nudgey_logo),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(percent = 24)),
    )
}
