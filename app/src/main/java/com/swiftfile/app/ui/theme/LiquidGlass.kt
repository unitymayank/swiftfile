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
 * Enhanced Apple Liquid Glass surface (iOS 26 style):
 * - Multi-stop translucent luminosity fill
 * - Crisp top-edge specular rim refraction highlight
 * - Optional vibrant inner sheen when elevated
 * - Automatically switches to crisp monochrome border on E-Ink theme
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

    val baseAlpha = if (palette.isDark) intensity.darkAlpha else intensity.lightAlpha

    val topColor = when {
        accentTint != null -> accentTint.copy(alpha = if (palette.isDark) 0.32f else 0.22f)
        palette.isDark -> Color(0xFF34353E).copy(alpha = (baseAlpha + 0.12f).coerceAtMost(0.98f))
        else -> Color(0xFFFFFFFF).copy(alpha = (baseAlpha + 0.18f).coerceAtMost(0.99f))
    }
    val midColor = when {
        accentTint != null -> accentTint.copy(alpha = if (palette.isDark) 0.20f else 0.14f)
        palette.isDark -> Color(0xFF1D1E25).copy(alpha = baseAlpha)
        else -> Color(0xFFF9FAFE).copy(alpha = (baseAlpha * 0.96f).coerceAtLeast(0.42f))
    }
    val bottomColor = when {
        accentTint != null -> accentTint.copy(alpha = if (palette.isDark) 0.14f else 0.09f)
        palette.isDark -> Color(0xFF14151B).copy(alpha = (baseAlpha - 0.04f).coerceAtLeast(0.36f))
        else -> Color(0xFFEDF0F8).copy(alpha = (baseAlpha * 0.90f).coerceAtLeast(0.38f))
    }

    val borderBrush = if (palette.isDark) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.14f)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = 0.98f),
                Color(0xFF1C1C1E).copy(alpha = 0.06f),
                Color(0xFF1C1C1E).copy(alpha = 0.11f)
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
                        ambientColor = Color.Black.copy(alpha = if (palette.isDark) 0.55f else 0.12f),
                        spotColor = (accentTint ?: Color.Black).copy(alpha = if (palette.isDark) 0.55f else 0.16f)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(topColor, midColor, bottomColor)))
            .border(width = 0.9.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

/**
 * Rich ambient backdrop so Liquid Glass refraction reads with real depth.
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
    val orbA = palette.accent.copy(alpha = if (palette.isAmoled) 0.09f else if (palette.isDark) 0.16f else 0.11f)
    val orbB = palette.purple.copy(alpha = if (palette.isAmoled) 0.06f else if (palette.isDark) 0.11f else 0.08f)
    val orbC = palette.teal.copy(alpha = if (palette.isAmoled) 0.05f else if (palette.isDark) 0.09f else 0.07f)

    Box(
        modifier = Modifier
            .background(palette.bgGrouped)
            .background(Brush.radialGradient(listOf(orbA, Color.Transparent), radius = 1050f))
            .background(Brush.verticalGradient(listOf(Color.Transparent, orbB, orbC))),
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
 * Apple iOS 26-inspired sliding Liquid Glass bottom dock.
 * Users can tap OR smoothly slide/drag their finger horizontally across the dock
 * while a luminous Liquid Glass lens capsule tracks their finger with spring physics.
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
        elevation = 18.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(66.dp)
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
                animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMedium),
                label = "dockCapsuleScale"
            )
            val capsuleGlowAlpha by animateFloatAsState(
                targetValue = if (isDragging) 0.30f else 0.16f,
                animationSpec = tween(160),
                label = "dockCapsuleGlow"
            )

            // Sliding Liquid Glass lens capsule behind active tab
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
                                    Color.White.copy(alpha = if (palette.isDark) 0.20f else 0.85f),
                                    palette.accent.copy(alpha = capsuleGlowAlpha)
                                )
                            }
                        )
                    )
                    .border(
                        width = if (palette.isEink) 1.dp else 0.8.dp,
                        color = if (palette.isEink) Color.Black else Color.White.copy(alpha = if (palette.isDark) 0.35f else 0.9f),
                        shape = pillShape
                    )
            )

            // Interactive row supporting both tap & smooth horizontal slide/scrub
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
                            onDragCancel = {
                                isDragging = false
                            },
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
                        targetValue = if (isSelected && isDragging) 23.dp else if (isSelected) 21.dp else 19.dp,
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
