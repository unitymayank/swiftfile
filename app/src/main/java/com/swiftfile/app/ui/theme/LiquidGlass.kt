package com.swiftfile.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.swiftfile.app.data.GlassIntensity
import kotlin.math.roundToInt

/**
 * Apple Liquid Glass (iOS 26 / macOS 26 HIG) functional-layer surface.
 *
 * Strictly for floating chrome: tab dock, action pills, mini player, search bar, transfer banner.
 * Content cards/rows use opaque [ContentCardSurface] so hierarchy stays crisp and readable.
 *
 * Features the uneven 1dp diagonal refraction rim (brightest upper-left, fainter sides,
 * brighter lower-right) + heavier readable 2026 tint + E-Ink monochrome fallback.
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

    if (palette.isEink) {
        Box(
            modifier = modifier
                .clip(shape)
                .background(palette.bgCard)
                .border(1.2.dp, Color.Black, shape),
            content = content
        )
        return
    }

    // Heavier, more legible tint matching Apple's 2026 Liquid Glass refinement
    val baseAlpha = if (palette.isDark) {
        (intensity.darkAlpha + 0.08f).coerceIn(0.56f, 0.96f)
    } else {
        (intensity.lightAlpha + 0.08f).coerceIn(0.64f, 0.98f)
    }

    val topColor = when {
        accentTint != null -> accentTint.copy(alpha = if (palette.isDark) 0.30f else 0.20f)
        palette.isDark -> Color(0xFF2E3038).copy(alpha = (baseAlpha + 0.06f).coerceAtMost(0.98f))
        else -> Color(0xFFFFFFFF).copy(alpha = (baseAlpha + 0.10f).coerceAtMost(0.99f))
    }
    val bottomColor = when {
        accentTint != null -> accentTint.copy(alpha = if (palette.isDark) 0.18f else 0.12f)
        palette.isDark -> Color(0xFF1A1B21).copy(alpha = baseAlpha)
        else -> Color(0xFFF3F5FA).copy(alpha = (baseAlpha * 0.95f).coerceAtLeast(0.58f))
    }

    // Optical uneven diagonal refraction rim with subtle chromatic dispersion shimmer
    val rimBrush = if (palette.isDark) {
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 0.62f),
                0.18f to Color(0xFFB8ECFF).copy(alpha = 0.24f),
                0.42f to Color.White.copy(alpha = 0.08f),
                0.72f to Color.White.copy(alpha = 0.06f),
                0.88f to Color(0xFFFFD8F0).copy(alpha = 0.18f),
                1.0f to Color.White.copy(alpha = 0.36f)
            )
        )
    } else {
        Brush.linearGradient(
            colorStops = arrayOf(
                0.0f to Color.White.copy(alpha = 1.0f),
                0.20f to Color(0xFFD6F2FF).copy(alpha = 0.68f),
                0.44f to Color(0xFF1C1C1E).copy(alpha = 0.07f),
                0.72f to Color(0xFF1C1C1E).copy(alpha = 0.05f),
                0.88f to Color(0xFFFFE6F4).copy(alpha = 0.60f),
                1.0f to Color.White.copy(alpha = 0.88f)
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
                        ambientColor = Color.Black.copy(alpha = if (palette.isDark) 0.52f else 0.11f),
                        spotColor = (accentTint ?: Color.Black).copy(alpha = if (palette.isDark) 0.55f else 0.15f)
                    )
                } else Modifier
            )
            .clip(shape)
            // Primary frosted translucent body
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
            // Convex water-droplet meniscus: bright upper-left crescent + lower-right caustic bounce
            .background(
                Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color.White.copy(alpha = if (palette.isDark) 0.22f else 0.62f),
                        0.20f to Color.White.copy(alpha = if (palette.isDark) 0.07f else 0.20f),
                        0.46f to Color.Transparent,
                        0.78f to Color.Transparent,
                        1.0f to (accentTint ?: Color.White).copy(alpha = if (palette.isDark) 0.14f else 0.34f)
                    )
                )
            )
            .border(width = 1.15.dp, brush = rimBrush, shape = shape),
        content = content
    )
}

/**
 * Opaque content-layer card surface (Apple two-layer model: glass on chrome, never on cards).
 */
@Composable
fun ContentCardSurface(
    shape: Shape,
    modifier: Modifier = Modifier,
    elevation: Dp = 0.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalSwiftPalette.current
    Box(
        modifier = modifier
            .then(
                if (elevation > 0.dp && !palette.isEink) {
                    Modifier.shadow(
                        elevation = elevation,
                        shape = shape,
                        ambientColor = Color.Black.copy(alpha = if (palette.isDark) 0.35f else 0.06f),
                        spotColor = Color.Black.copy(alpha = if (palette.isDark) 0.40f else 0.08f)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(palette.bgCard)
            .then(
                if (palette.isEink) Modifier.border(1.dp, Color.Black, shape)
                else Modifier
            ),
        content = content
    )
}

/**
 * Subtle ambient ground behind chrome so Liquid Glass surfaces read with depth.
 */
@Composable
fun LiquidGlassBackdrop(
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalSwiftPalette.current
    if (palette.isEink) {
        Box(modifier = Modifier.background(Color.White), content = content)
        return
    }
    val orbA = palette.accent.copy(alpha = if (palette.isAmoled) 0.06f else if (palette.isDark) 0.12f else 0.07f)
    val orbB = palette.purple.copy(alpha = if (palette.isAmoled) 0.04f else if (palette.isDark) 0.08f else 0.05f)

    Box(
        modifier = Modifier
            .background(palette.bgGrouped)
            .background(Brush.radialGradient(listOf(orbA, Color.Transparent), radius = 1000f))
            .background(Brush.verticalGradient(listOf(Color.Transparent, orbB))),
        content = content
    )
}

/**
 * Data item for the sliding Apple Liquid Glass Dock.
 */
data class DockItem<T>(
    val value: T,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon
)

/**
 * Apple iOS 26 sliding Liquid Glass bottom dock.
 * Tap or drag/slide horizontally across the dock while the luminous lens capsule tracks
 * your finger with spring physics and haptic ticks.
 */
@Composable
fun <T> LiquidGlassSlidingDock(
    items: List<DockItem<T>>,
    selectedValue: T,
    intensity: GlassIntensity,
    onSelect: (T) -> Unit,
    onTick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSwiftPalette.current
    val density = LocalDensity.current
    val selectedIndex = items.indexOfFirst { it.value == selectedValue }.coerceAtLeast(0)

    var isDragging by remember { mutableStateOf(false) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var lastHapticIndex by remember { mutableIntStateOf(selectedIndex) }

    val pillShape = RoundedCornerShape(50)

    LiquidGlassSurface(
        shape = pillShape,
        intensity = intensity,
        elevation = 16.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 5.dp)
        ) {
            val itemCount = items.size.coerceAtLeast(1)
            val totalWidthPx = with(density) { maxWidth.toPx() }
            val slotWidthPx = totalWidthPx / itemCount

            val targetX = if (isDragging) {
                (dragX - slotWidthPx / 2f).coerceIn(0f, (totalWidthPx - slotWidthPx).coerceAtLeast(0f))
            } else {
                selectedIndex * slotWidthPx
            }

            val animatedX by animateFloatAsState(
                targetValue = targetX,
                animationSpec = spring(
                    dampingRatio = if (isDragging) 0.72f else 0.78f,
                    stiffness = if (isDragging) Spring.StiffnessHigh else Spring.StiffnessMediumLow
                ),
                label = "dockCapsuleX"
            )
            val capsuleScale by animateFloatAsState(
                targetValue = if (isDragging) 1.07f else 1.0f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
                label = "dockCapsuleScale"
            )
            val capsuleGlowAlpha by animateFloatAsState(
                targetValue = if (isDragging) 0.26f else 0.14f,
                animationSpec = tween(160),
                label = "dockCapsuleGlow"
            )

            Box(
                modifier = Modifier
                    .offset { IntOffset(animatedX.roundToInt(), 0) }
                    .width(maxWidth / itemCount)
                    .fillMaxHeight()
                    .graphicsLayer {
                        scaleX = capsuleScale
                        scaleY = capsuleScale
                    }
                    .clip(pillShape)
                    .background(
                        Brush.verticalGradient(
                            if (palette.isEink) {
                                listOf(Color(0xFFE0E0E0), Color(0xFFD0D0D0))
                            } else {
                                listOf(
                                    Color.White.copy(alpha = if (palette.isDark) 0.20f else 0.90f),
                                    palette.accent.copy(alpha = capsuleGlowAlpha)
                                )
                            }
                        )
                    )
                    .border(
                        width = if (palette.isEink) 1.dp else 0.8.dp,
                        color = if (palette.isEink) Color.Black else Color.White.copy(alpha = if (palette.isDark) 0.34f else 0.92f),
                        shape = pillShape
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(items, slotWidthPx) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                dragX = offset.x
                                lastHapticIndex = selectedIndex
                            },
                            onDragEnd = {
                                val idx = (dragX / slotWidthPx).toInt().coerceIn(0, itemCount - 1)
                                isDragging = false
                                onSelect(items[idx].value)
                            },
                            onDragCancel = { isDragging = false },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                dragX = change.position.x.coerceIn(0f, totalWidthPx)
                                val hoveredIdx = (dragX / slotWidthPx).toInt().coerceIn(0, itemCount - 1)
                                if (hoveredIdx != lastHapticIndex) {
                                    lastHapticIndex = hoveredIdx
                                    onTick()
                                    onSelect(items[hoveredIdx].value)
                                }
                            }
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items.forEachIndexed { idx, item ->
                    val isSelected = idx == selectedIndex
                    val fg by animateColorAsState(
                        targetValue = if (isSelected) palette.accent else palette.labelSecondary,
                        animationSpec = tween(160),
                        label = "dockFg"
                    )
                    val iconSize by animateDpAsState(
                        targetValue = if (isSelected && isDragging) 22.dp else if (isSelected) 20.dp else 19.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "dockIconSize"
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(pillShape)
                            .semantics {
                                this.selected = isSelected
                                contentDescription = item.label
                            }
                            .clickable(role = Role.Tab) {
                                onTick()
                                onSelect(item.value)
                            }
                    ) {
                        Icon(
                            imageVector = if (isSelected) item.selectedIcon else item.icon,
                            contentDescription = null,
                            tint = fg,
                            modifier = Modifier.size(iconSize)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = fg,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
