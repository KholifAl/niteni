package com.niteni.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NiteniLightColorScheme = lightColorScheme(
    primary = NiteniMaroon,
    onPrimary = Color.White,
    primaryContainer = NiteniMaroonSoft,
    onPrimaryContainer = NiteniMaroon,
    secondary = NiteniApricot,
    onSecondary = NiteniInk,
    secondaryContainer = NiteniApricotSoft,
    onSecondaryContainer = NiteniInk,
    tertiary = NiteniIncome,
    onTertiary = Color.White,
    tertiaryContainer = NiteniIncomeSoft,
    onTertiaryContainer = NiteniIncome,
    background = NiteniCanvas,
    onBackground = NiteniInk,
    surface = NiteniSurface,
    onSurface = NiteniInk,
    surfaceVariant = NiteniSurfaceSubtle,
    onSurfaceVariant = NiteniInkSecondary,
    outline = NiteniBorder,
    outlineVariant = NiteniDivider,
    error = NiteniDanger,
    onError = Color.White
)

@Composable
fun NiteniTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NiteniLightColorScheme,
        typography = NiteniTypography,
        shapes = NiteniShapes,
        content = content
    )
}
