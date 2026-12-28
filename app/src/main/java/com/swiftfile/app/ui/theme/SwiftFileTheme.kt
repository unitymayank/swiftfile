package com.swiftfile.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Semantic Apple HIG-inspired tokens from apple-design/references/tokens.md.
 * Keeps contrast >= 4.5:1 for all text while matching iOS Files surfaces.
 */
@Immutable
data class SwiftPalette(
    val isDark: Boolean,
    val bgGrouped: Color,
    val bgCard: Color,
    val bgElevated: Color,
    val bgPill: Color,
    val separator: Color,
    val label: Color,
    val labelSecondary: Color,
    val labelTertiary: Color,
    val accent: Color,
    val accentFill: Color,
    val accentText: Color,
    val folderBlue: Color,
    val green: Color,
    val orange: Color,
    val purple: Color,
    val teal: Color,
    val pink: Color,
    val red: Color,
    val redFill: Color,
    val gray: Color,
    val tabBarSurface: Color,
    val tabBarBorder: Color,
    val tabActiveBg: Color
)

private val LightPalette = SwiftPalette(
    isDark = false,
    bgGrouped = Color(0xFFF2F2F7),
    bgCard = Color(0xFFFFFFFF),
    bgElevated = Color(0xFFFFFFFF),
    bgPill = Color(0x1F787880),       // ~12% fill
    separator = Color(0x283C3C43),    // hairline inset divider
    label = Color(0xFF000000),
    labelSecondary = Color(0xBA3C3C43), // 73% >= 4.5:1 on white
    labelTertiary = Color(0x4D3C3C43),  // chevrons only
    accent = Color(0xFF007AFF),
    accentFill = Color(0xFF0071EC),
    accentText = Color(0xFF0062CE),
    folderBlue = Color(0xFF34AADC),
    green = Color(0xFF34C759),
    orange = Color(0xFFFF9500),
    purple = Color(0xFFAF52DE),
    teal = Color(0xFF30B0C7),
    pink = Color(0xFFFF2D55),
    red = Color(0xFFFF3B30),
    redFill = Color(0xFFDE332A),
    gray = Color(0xFF8E8E93),
    tabBarSurface = Color(0xEBFFFFFF),
    tabBarBorder = Color(0x1A000000),
    tabActiveBg = Color(0x18007AFF)
)

private val DarkPalette = SwiftPalette(
    isDark = true,
    bgGrouped = Color(0xFF000000),
    bgCard = Color(0xFF1C1C1E),
    bgElevated = Color(0xFF2C2C2E),
    bgPill = Color(0x3D787880),
    separator = Color(0x66545458),
    label = Color(0xFFFFFFFF),
    labelSecondary = Color(0x99EBEBF5), // 60% >= 4.5:1 on dark card
    labelTertiary = Color(0x4DEBEBF5),
    accent = Color(0xFF0A84FF),
    accentFill = Color(0xFF0974DF),
    accentText = Color(0xFF3F9EFF),
    folderBlue = Color(0xFF5AC8FA),
    green = Color(0xFF30D158),
    orange = Color(0xFFFF9F0A),
    purple = Color(0xFFBF5AF2),
    teal = Color(0xFF40C8E0),
    pink = Color(0xFFFF375F),
    red = Color(0xFFFF453A),
    redFill = Color(0xFFD83B31),
    gray = Color(0xFF8E8E93),
    tabBarSurface = Color(0xE81C1C1E),
    tabBarBorder = Color(0x26FFFFFF),
    tabActiveBg = Color(0x290A84FF)
)

val LocalSwiftPalette = staticCompositionLocalOf { LightPalette }

private val LightColors = lightColorScheme(
    primary = Color(0xFF0071EC),
    onPrimary = Color.White,
    background = Color(0xFFF2F2F7),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFE5E5EA),
    onSurfaceVariant = Color(0xBA3C3C43),
    outlineVariant = Color(0x283C3C43),
    error = Color(0xFFDE332A),
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF0A84FF),
    onPrimary = Color.White,
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF1C1C1E),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF2C2C2E),
    onSurfaceVariant = Color(0x99EBEBF5),
    outlineVariant = Color(0x66545458),
    error = Color(0xFFFF453A),
    onError = Color.White
)

private val SwiftTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 32.sp,
        lineHeight = 38.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.6).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = (-0.1).sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 13.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun SwiftFileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    CompositionLocalProvider(LocalSwiftPalette provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = SwiftTypography,
            content = content
        )
    }
}
