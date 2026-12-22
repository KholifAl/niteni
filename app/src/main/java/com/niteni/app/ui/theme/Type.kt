package com.niteni.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val NiteniSerifFamily = FontFamily.Serif
val NiteniSansFamily = FontFamily.SansSerif

val NiteniTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = NiteniSerifFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
        color = NiteniInk
    ),
    headlineLarge = TextStyle(
        fontFamily = NiteniSerifFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp,
        color = NiteniInk
    ),
    headlineMedium = TextStyle(
        fontFamily = NiteniSerifFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp,
        color = NiteniInk
    ),
    headlineSmall = TextStyle(
        fontFamily = NiteniSerifFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp,
        color = NiteniInk
    ),
    titleLarge = TextStyle(
        fontFamily = NiteniSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
        fontFeatureSettings = "tnum",
        color = NiteniInk
    ),
    titleMedium = TextStyle(
        fontFamily = NiteniSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.1).sp,
        fontFeatureSettings = "tnum",
        color = NiteniInk
    ),
    titleSmall = TextStyle(
        fontFamily = NiteniSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum",
        color = NiteniInk
    ),
    bodyLarge = TextStyle(
        fontFamily = NiteniSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = NiteniInk
    ),
    bodyMedium = TextStyle(
        fontFamily = NiteniSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = NiteniInkSecondary
    ),
    bodySmall = TextStyle(
        fontFamily = NiteniSansFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = NiteniInkMuted
    ),
    labelLarge = TextStyle(
        fontFamily = NiteniSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum",
        color = NiteniInk
    ),
    labelMedium = TextStyle(
        fontFamily = NiteniSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum",
        color = NiteniInkSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = NiteniSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp,
        fontFeatureSettings = "tnum",
        color = NiteniInkMuted
    )
)
