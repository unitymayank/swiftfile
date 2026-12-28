package com.swiftfile.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Clean, high-contrast semantic palette inspired by Apple HIG foundations
private val LightColors = lightColorScheme(
    primary = Color(0xFF0066CC),          // ≥ 5.5:1 on white
    onPrimary = Color.White,
    background = Color(0xFFF6F7F9),
    onBackground = Color(0xFF141619),     // ≥ 16:1
    surface = Color.White,
    onSurface = Color(0xFF141619),
    surfaceVariant = Color(0xFFECEEF2),
    onSurfaceVariant = Color(0xFF525866), // ≥ 6.4:1 on white
    outlineVariant = Color(0xFFDDE1E8),
    error = Color(0xFFC62828)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF4DA3FF),
    onPrimary = Color(0xFF001C3A),
    background = Color(0xFF0E1014),
    onBackground = Color(0xFFF2F4F8),
    surface = Color(0xFF161920),
    onSurface = Color(0xFFF2F4F8),
    surfaceVariant = Color(0xFF222630),
    onSurfaceVariant = Color(0xFFA0A7B4),
    outlineVariant = Color(0xFF2C313D),
    error = Color(0xFFFF6B6B)
)

@Composable
fun SwiftFileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
