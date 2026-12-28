package com.swiftfile.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.swiftfile.app.data.GlassIntensity

/**
 * Apple Liquid Glass-inspired surface helper.
 *
 * Renders a layered translucent glass material with:
 * - Luminosity-tinted gradient fill (responds smoothly to light/dark/AMOLED)
 * - Crisp top-edge specular rim highlight (1dp light refraction feel)
 * - Subtle outer shadow for floating depth
 *
 * Uses zero heavy offscreen blur passes on lists so scrolling stays locked at 60/120 fps
 * with minimal GPU/RAM overhead.
 */
@Composable
fun LiquidGlassSurface(
    shape: Shape,
    intensity: GlassIntensity,
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    accentTint: Color? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalSwiftPalette.current
    val baseAlpha = if (palette.isDark) intensity.darkAlpha else intensity.lightAlpha

    val topColor = when {
        accentTint != null -> accentTint.copy(alpha = if (palette.isDark) 0.28f else 0.20f)
        palette.isDark -> Color(0xFF28282C).copy(alpha = (baseAlpha + 0.08f).coerceAtMost(0.98f))
        else -> Color(0xFFFFFFFF).copy(alpha = (baseAlpha + 0.12f).coerceAtMost(0.99f))
    }
    val bottomColor = when {
        accentTint != null -> accentTint.copy(alpha = if (palette.isDark) 0.16f else 0.11f)
        palette.isDark -> Color(0xFF16161A).copy(alpha = baseAlpha)
        else -> Color(0xFFF6F7FB).copy(alpha = (baseAlpha * 0.94f).coerceAtLeast(0.42f))
    }

    val borderBrush = if (palette.isDark) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.10f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.92f),
                Color(0xFF1C1C1E).copy(alpha = 0.06f),
                Color(0xFF1C1C1E).copy(alpha = 0.09f)
            )
        )
    }

    Box(
        modifier = modifier
            .then(
                if (elevation > 0.dp) {
                    Modifier.shadow(
                        elevation = elevation,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = if (palette.isDark) 0.45f else 0.10f),
                        spotColor = Color.Black.copy(alpha = if (palette.isDark) 0.55f else 0.14f)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            .border(width = 0.8.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

/**
 * Ambient soft color backdrop inspired by iOS 26 Liquid Glass so translucent surfaces
 * catch subtle depth & color as you navigate between sections.
 */
@Composable
fun LiquidGlassBackdrop(
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalSwiftPalette.current
    val orbA = palette.accent.copy(alpha = if (palette.isAmoled) 0.07f else if (palette.isDark) 0.11f else 0.08f)
    val orbB = palette.purple.copy(alpha = if (palette.isAmoled) 0.05f else if (palette.isDark) 0.08f else 0.06f)
    val orbC = palette.teal.copy(alpha = if (palette.isAmoled) 0.04f else if (palette.isDark) 0.07f else 0.05f)

    Box(
        modifier = Modifier
            .background(palette.bgGrouped)
            .background(
                Brush.radialGradient(
                    colors = listOf(orbA, Color.Transparent),
                    radius = 900f
                )
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.Transparent, orbB, orbC)
                )
            ),
        content = content
    )
}
