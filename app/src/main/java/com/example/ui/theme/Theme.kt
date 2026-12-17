package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MatiksDarkColorScheme = darkColorScheme(
    primary = MatiksLime,
    onPrimary = MatiksOnLime,
    primaryContainer = MatiksSurfaceElevated,
    onPrimaryContainer = MatiksLime,
    secondary = MatiksYellow,
    onSecondary = MatiksOnLime,
    secondaryContainer = MatiksSurfaceHigh,
    onSecondaryContainer = MatiksYellow,
    tertiary = MatiksCyan,
    onTertiary = MatiksOnLime,
    background = MatiksBg,
    onBackground = MatiksTextPrimary,
    surface = MatiksSurface,
    onSurface = MatiksTextPrimary,
    surfaceVariant = MatiksSurfaceElevated,
    onSurfaceVariant = MatiksTextSecondary,
    surfaceContainerLow = MatiksSurface,
    surfaceContainer = MatiksSurfaceElevated,
    surfaceContainerHigh = MatiksSurfaceHigh,
    outline = MatiksBorder,
    outlineVariant = MatiksBorder,
    error = MatiksCoral,
    onError = MatiksTextPrimary
)

val MatiksShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MatiksTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MatiksDarkColorScheme,
        typography = MatiksTypography,
        shapes = MatiksShapes,
        content = content
    )
}
