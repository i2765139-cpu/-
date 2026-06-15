package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = MinimalPrimary,
    secondary = MinimalSecondary,
    tertiary = MinimalTertiary,
    background = MinimalBg,
    surface = MinimalSurface,
    surfaceVariant = MinimalSurfaceVariant,
    outline = MinimalBorder,
    onPrimary = Color.White,
    onSecondary = MinimalDeepPurple,
    onTertiary = MinimalDeepPurple,
    onBackground = MinimalTextPrimary,
    onSurface = MinimalTextPrimary,
    onSurfaceVariant = MinimalTextSecondary,
    error = MinimalError
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Clean Minimalism design emphasizes the light paper aesthetic
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
