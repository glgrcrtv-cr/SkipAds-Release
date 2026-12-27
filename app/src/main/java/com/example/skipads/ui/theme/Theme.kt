package com.example.skipads.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SkipAdsColorScheme = lightColorScheme(
    primary = Violet700,
    onPrimary = Color.White,
    primaryContainer = Violet50,
    onPrimaryContainer = Violet800,
    secondary = Teal700,
    onSecondary = Color.White,
    secondaryContainer = Teal50,
    onSecondaryContainer = Teal800,
    tertiary = Amber700,
    onTertiary = Color.White,
    tertiaryContainer = Amber50,
    onTertiaryContainer = Amber800,
    background = Slate50,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate200,
    outlineVariant = Slate100,
    error = Red700,
    onError = Color.White,
    errorContainer = Red50,
    onErrorContainer = Red800,
)

private val SkipAdsShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun SkipAdsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SkipAdsColorScheme,
        typography = SkipAdsTypography,
        shapes = SkipAdsShapes,
        content = content,
    )
}
