package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import com.littlebridge.nudgey.core.designsystem.NudgeyRadius

val NudgeyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(NudgeyRadius.Medium),
    medium = RoundedCornerShape(NudgeyRadius.Large),
    large = RoundedCornerShape(NudgeyRadius.XLarge),
    extraLarge = RoundedCornerShape(NudgeyRadius.XXLarge),
)
