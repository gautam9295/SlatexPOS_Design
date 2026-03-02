package com.slatex.pos.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.slatex.pos.R

// Set of Material typography styles to start with
//private val appFontFamily = FontFamily.SansSerif

val appFontFamily = FontFamily(
    Font(R.font.sf_ui_display_ultralight, FontWeight.ExtraLight),
    Font(R.font.sf_ui_display_thin, FontWeight.Thin),
    Font(R.font.sf_ui_display_light, FontWeight.Light),
    Font(R.font.sf_ui_display_medium, FontWeight.Normal),
    Font(R.font.sf_ui_display_medium, FontWeight.Medium),
    Font(R.font.sf_ui_display_semibold, FontWeight.SemiBold),
    Font(R.font.sf_ui_display_bold, FontWeight.Bold),
    Font(R.font.sf_ui_display_heavy, FontWeight.ExtraBold), // or Black
    Font(R.font.sf_ui_display_black, FontWeight.Black)
)

@Composable
private fun scaledSp(value: Int): Float {
    val scale = LocalScaleFactor.current
    return value * scale
}


//val Typography = Typography().withAppFont()
//
//fun Typography.withAppFont() = Typography(
//    displayLarge = displayLarge.copy(fontFamily = appFontFamily),
//    displayMedium = displayMedium.copy(fontFamily = appFontFamily),
//    displaySmall = displaySmall.copy(fontFamily = appFontFamily),
//
//    headlineLarge = headlineLarge.copy(fontFamily = appFontFamily),
//    headlineMedium = headlineMedium.copy(fontFamily = appFontFamily),
//    headlineSmall = headlineSmall.copy(fontFamily = appFontFamily),
//
//    titleLarge = titleLarge.copy(fontFamily = appFontFamily),
//    titleMedium = titleMedium.copy(fontFamily = appFontFamily),
//    titleSmall = titleSmall.copy(fontFamily = appFontFamily),
//
//    bodyLarge = bodyLarge.copy(fontFamily = appFontFamily),
//    bodyMedium = bodyMedium.copy(fontFamily = appFontFamily),
//    bodySmall = bodySmall.copy(fontFamily = appFontFamily),
//
//    labelLarge = labelLarge.copy(fontFamily = appFontFamily),
//    labelMedium = labelMedium.copy(fontFamily = appFontFamily),
//    labelSmall = labelSmall.copy(fontFamily = appFontFamily),
//)

val Typography: Typography
    @Composable get() {

        return Typography(

            // Display
            displayLarge = Typography().displayLarge.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(57).sp,
                lineHeight = scaledSp(64).sp
            ),
            displayMedium = Typography().displayMedium.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(45).sp,
                lineHeight = scaledSp(52).sp
            ),
            displaySmall = Typography().displaySmall.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(36).sp,
                lineHeight = scaledSp(44).sp
            ),

            // Headline
            headlineLarge = Typography().headlineLarge.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(32).sp,
                lineHeight = scaledSp(40).sp
            ),
            headlineMedium = Typography().headlineMedium.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(28).sp,
                lineHeight = scaledSp(36).sp
            ),
            headlineSmall = Typography().headlineSmall.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(24).sp,
                lineHeight = scaledSp(32).sp
            ),

            // Title
            titleLarge = Typography().titleLarge.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(22).sp,
                lineHeight = scaledSp(28).sp
            ),
            titleMedium = Typography().titleMedium.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(16).sp,
                lineHeight = scaledSp(24).sp,
                letterSpacing = 0.15.sp
            ),
            titleSmall = Typography().titleSmall.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(14).sp,
                lineHeight = scaledSp(20).sp,
                letterSpacing = 0.1.sp
            ),

            // Body
            bodyLarge = Typography().bodyLarge.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(16).sp,
                lineHeight = scaledSp(24).sp,
                letterSpacing = 0.5.sp
            ),
            bodyMedium = Typography().bodyMedium.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(14).sp,
                lineHeight = scaledSp(20).sp,
                letterSpacing = 0.25.sp
            ),
            bodySmall = Typography().bodySmall.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(12).sp,
                lineHeight = scaledSp(16).sp,
                letterSpacing = 0.4.sp
            ),

            // Label
            labelLarge = Typography().labelLarge.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(14).sp,
                lineHeight = scaledSp(20).sp,
                letterSpacing = 0.1.sp
            ),
            labelMedium = Typography().labelMedium.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(12).sp,
                lineHeight = scaledSp(16).sp,
                letterSpacing = 0.5.sp
            ),
            labelSmall = Typography().labelSmall.copy(
                fontFamily = appFontFamily,
                fontSize = scaledSp(11).sp,
                lineHeight = scaledSp(16).sp,
                letterSpacing = 0.5.sp
            ),
        )
    }
