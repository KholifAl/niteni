package com.niteni.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val NiteniLightColorScheme = lightColorScheme(
    primary = NiteniInk,
    onPrimary = NiteniCanvas,
    primaryContainer = NiteniSurfaceSubtle,
    onPrimaryContainer = NiteniInk,
    secondary = NiteniIncome,
    onSecondary = NiteniSurface,
    secondaryContainer = NiteniIncomeSoft,
    onSecondaryContainer = NiteniIncome,
    tertiary = NiteniExpense,
    onTertiary = NiteniSurface,
    tertiaryContainer = NiteniExpenseSoft,
    onTertiaryContainer = NiteniExpense,
    background = NiteniCanvas,
    onBackground = NiteniInk,
    surface = NiteniSurface,
    onSurface = NiteniInk,
    surfaceVariant = NiteniSurfaceSubtle,
    onSurfaceVariant = NiteniInkSecondary,
    outline = NiteniBorder,
    outlineVariant = NiteniDivider,
    error = NiteniDanger,
    onError = NiteniSurface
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
