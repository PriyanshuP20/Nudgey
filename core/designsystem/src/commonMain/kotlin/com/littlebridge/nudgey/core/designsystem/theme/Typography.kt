package com.littlebridge.nudgey.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.littlebridge.nudgey.core.designsystem.resources.Res
import com.littlebridge.nudgey.core.designsystem.resources.inter_medium
import com.littlebridge.nudgey.core.designsystem.resources.inter_regular
import com.littlebridge.nudgey.core.designsystem.resources.inter_semibold
import com.littlebridge.nudgey.core.designsystem.resources.manrope_bold
import com.littlebridge.nudgey.core.designsystem.resources.manrope_extra_bold
import com.littlebridge.nudgey.core.designsystem.resources.manrope_semibold
import org.jetbrains.compose.resources.Font

@Composable
fun nudgeyTypography(): Typography {
    val manrope = FontFamily(
        Font(Res.font.manrope_extra_bold, FontWeight.ExtraBold),
        Font(Res.font.manrope_bold, FontWeight.Bold),
        Font(Res.font.manrope_semibold, FontWeight.SemiBold),
    )
    val inter = FontFamily(
        Font(Res.font.inter_regular, FontWeight.Normal),
        Font(Res.font.inter_medium, FontWeight.Medium),
        Font(Res.font.inter_semibold, FontWeight.SemiBold),
    )
    return remember(manrope, inter) {
        Typography(
            displayLarge = TextStyle(
                fontFamily = manrope,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 40.sp,
                lineHeight = 46.sp,
                letterSpacing = (-0.5).sp,
            ),
            displayMedium = TextStyle(
                fontFamily = manrope,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 36.sp,
                lineHeight = 42.sp,
                letterSpacing = (-0.4).sp,
            ),
            displaySmall = TextStyle(
                fontFamily = manrope,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                letterSpacing = (-0.3).sp,
            ),
            headlineLarge = TextStyle(
                fontFamily = manrope,
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                lineHeight = 36.sp,
            ),
            headlineMedium = TextStyle(
                fontFamily = manrope,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 34.sp,
            ),
            headlineSmall = TextStyle(
                fontFamily = manrope,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 32.sp,
            ),
            titleLarge = TextStyle(
                fontFamily = manrope,
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
                lineHeight = 28.sp,
            ),
            titleMedium = TextStyle(
                fontFamily = manrope,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
            ),
            titleSmall = TextStyle(
                fontFamily = manrope,
                fontWeight = FontWeight.SemiBold,
                fontSize = 18.sp,
                lineHeight = 24.sp,
            ),
            bodyLarge = TextStyle(
                fontFamily = inter,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp,
            ),
            bodyMedium = TextStyle(
                fontFamily = inter,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
            bodySmall = TextStyle(
                fontFamily = inter,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            ),
            labelLarge = TextStyle(
                fontFamily = inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 20.sp,
            ),
            labelMedium = TextStyle(
                fontFamily = inter,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                lineHeight = 16.sp,
            ),
            labelSmall = TextStyle(
                fontFamily = inter,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ),
        )
    }
}

/**
 * Editorial tablet scale: display/headline and body steps grow modestly so a
 * wide screen reads as a larger canvas rather than a stretched phone. Labels
 * and controls keep their touch-tuned sizes.
 */
fun Typography.forTablet(): Typography = copy(
    displayLarge = displayLarge.copy(fontSize = 44.sp, lineHeight = 50.sp),
    displayMedium = displayMedium.copy(fontSize = 40.sp, lineHeight = 46.sp),
    displaySmall = displaySmall.copy(fontSize = 34.sp, lineHeight = 40.sp),
    headlineLarge = headlineLarge.copy(fontSize = 32.sp, lineHeight = 38.sp),
    headlineMedium = headlineMedium.copy(fontSize = 30.sp, lineHeight = 36.sp),
    headlineSmall = headlineSmall.copy(fontSize = 27.sp, lineHeight = 33.sp),
    titleLarge = titleLarge.copy(fontSize = 23.sp, lineHeight = 29.sp),
    bodyLarge = bodyLarge.copy(fontSize = 17.sp, lineHeight = 26.sp),
    bodyMedium = bodyMedium.copy(fontSize = 15.sp, lineHeight = 22.sp),
)
