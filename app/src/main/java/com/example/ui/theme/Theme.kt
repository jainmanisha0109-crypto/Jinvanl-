package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val JinVaniLightColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftSaffronTile,
    onPrimaryContainer = SaffronDeep,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = SoftBeigePill,
    onSecondaryContainer = GoldAccent,
    tertiary = SaffronGradientStart,
    onTertiary = Color.White,
    background = CreamBackground,
    onBackground = InkPrimary,
    surface = CardWhite,
    onSurface = InkPrimary,
    surfaceVariant = CreamSurface,
    onSurfaceVariant = InkSecondary,
    outline = WarmBorder,
    outlineVariant = WarmBorder,
    error = InauspiciousRed,
    onError = Color.White
)

@Composable
fun JinVaniTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JinVaniLightColorScheme,
        typography = JinVaniTypography,
        content = content
    )
}
