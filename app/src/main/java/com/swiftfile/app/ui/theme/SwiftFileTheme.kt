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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.swiftfile.app.data.AccentOption
import com.swiftfile.app.data.AppSettings
import com.swiftfile.app.data.CardStyle
import com.swiftfile.app.data.CornerStyle
import com.swiftfile.app.data.MotionFeel
import com.swiftfile.app.data.RowDensity
import com.swiftfile.app.data.ThemeMode

@Immutable
data class SwiftPalette(
    val isDark: Boolean,
    val isAmoled: Boolean,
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
    val tabActiveBg: Color,
    val cardCornerDp: Int,
    val iconCornerDp: Int,
    val rowVerticalPadDp: Int,
    val rowIconSizeDp: Int,
    val cardStyle: CardStyle,
    val motionFeel: MotionFeel
) {
    val cardRadius get() = cardCornerDp.dp
    val iconRadius get() = iconCornerDp.dp
}

private fun buildPalette(settings: AppSettings, systemDark: Boolean): SwiftPalette {
    val isDark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
    }
    val isAmoled = settings.themeMode == ThemeMode.AMOLED
    val accent = Color(if (isDark) settings.accent.darkHex else settings.accent.lightHex)
    val accentFill = if (isDark) accent else Color(
        when (settings.accent) {
            AccentOption.BLUE -> 0xFF0071EC
            AccentOption.INDIGO -> 0xFF4F46E5
            AccentOption.PURPLE -> 0xFF9333EA
            AccentOption.PINK -> 0xFFE11D48
            AccentOption.ORANGE -> 0xFFC25900
            AccentOption.GREEN -> 0xFF15803D
        }
    )
    val accentText = if (isDark) accent else accentFill

    return if (isDark) {
        SwiftPalette(
            isDark = true,
            isAmoled = isAmoled,
            bgGrouped = if (isAmoled) Color(0xFF000000) else Color(0xFF0B0B0F),
            bgCard = if (isAmoled) Color(0xFF121214) else Color(0xFF1C1C1E),
            bgElevated = if (isAmoled) Color(0xFF1C1C1F) else Color(0xFF2C2C2E),
            bgPill = Color(0x3D787880),
            separator = Color(0x5E545458),
            label = Color(0xFFFFFFFF),
            labelSecondary = Color(0x9EEBEBF5),
            labelTertiary = Color(0x4DEBEBF5),
            accent = accent,
            accentFill = accentFill,
            accentText = accentText,
            green = Color(0xFF30D158),
            orange = Color(0xFFFF9F0A),
            purple = Color(0xFFBF5AF2),
            teal = Color(0xFF40C8E0),
            pink = Color(0xFFFF375F),
            red = Color(0xFFFF453A),
            redFill = Color(0xFFD83B31),
            gray = Color(0xFF8E8E93),
            tabBarSurface = if (isAmoled) Color(0xEE141416) else Color(0xEB1C1C1E),
            tabBarBorder = Color(0x28FFFFFF),
            tabActiveBg = accent.copy(alpha = 0.18f),
            cardCornerDp = settings.cornerStyle.cardDp,
            iconCornerDp = settings.cornerStyle.iconDp,
            rowVerticalPadDp = settings.rowDensity.verticalPadDp,
            rowIconSizeDp = settings.rowDensity.iconSizeDp,
            cardStyle = settings.cardStyle,
            motionFeel = settings.motionFeel
        )
    } else {
        SwiftPalette(
            isDark = false,
            isAmoled = false,
            bgGrouped = Color(0xFFF2F2F7),
            bgCard = Color(0xFFFFFFFF),
            bgElevated = Color(0xFFFFFFFF),
            bgPill = Color(0x1F787880),
            separator = Color(0x283C3C43),
            label = Color(0xFF000000),
            labelSecondary = Color(0xBA3C3C43),
            labelTertiary = Color(0x4D3C3C43),
            accent = accent,
            accentFill = accentFill,
            accentText = accentText,
            green = Color(0xFF34C759),
            orange = Color(0xFFFF9500),
            purple = Color(0xFFAF52DE),
            teal = Color(0xFF30B0C7),
            pink = Color(0xFFFF2D55),
            red = Color(0xFFFF3B30),
            redFill = Color(0xFFDE332A),
            gray = Color(0xFF8E8E93),
            tabBarSurface = Color(0xF0FFFFFF),
            tabBarBorder = Color(0x18000000),
            tabActiveBg = accent.copy(alpha = 0.12f),
            cardCornerDp = settings.cornerStyle.cardDp,
            iconCornerDp = settings.cornerStyle.iconDp,
            rowVerticalPadDp = settings.rowDensity.verticalPadDp,
            rowIconSizeDp = settings.rowDensity.iconSizeDp,
            cardStyle = settings.cardStyle,
            motionFeel = settings.motionFeel
        )
    }
}

val LocalSwiftPalette = staticCompositionLocalOf {
    buildPalette(AppSettings(), systemDark = false)
}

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
    settings: AppSettings = AppSettings(),
    content: @Composable () -> Unit
) {
    val palette = buildPalette(settings, isSystemInDarkTheme())
    val colors = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            background = palette.bgGrouped,
            onBackground = palette.label,
            surface = palette.bgCard,
            onSurface = palette.label,
            surfaceVariant = palette.bgElevated,
            onSurfaceVariant = palette.labelSecondary,
            outlineVariant = palette.separator,
            error = palette.red,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = palette.accentFill,
            onPrimary = Color.White,
            background = palette.bgGrouped,
            onBackground = palette.label,
            surface = palette.bgCard,
            onSurface = palette.label,
            surfaceVariant = palette.bgPill,
            onSurfaceVariant = palette.labelSecondary,
            outlineVariant = palette.separator,
            error = palette.redFill,
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalSwiftPalette provides palette) {
        MaterialTheme(
            colorScheme = colors,
            typography = SwiftTypography,
            content = content
        )
    }
}
