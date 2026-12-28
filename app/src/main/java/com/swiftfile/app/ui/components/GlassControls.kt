package com.swiftfile.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.swiftfile.app.data.GlassIntensity
import com.swiftfile.app.ui.theme.LiquidGlassSurface
import com.swiftfile.app.ui.theme.LocalSwiftPalette
import kotlin.math.roundToInt

/**
 * Native Jetpack Compose translation of the bilalgursen/liquid-glass component grammar:
 * - GlassButton (clear & tinted, press-melt scale, 40dp/48dp row standard)
 * - GlassButtonGroup (one body of glass, plain icon items inside)
 * - GlassSegmentedTabs (travelling liquid glass lens capsule)
 * - GlassSwitch (stretching glossy glass thumb)
 * - GlassToastBanner (floating pill toast with optional Undo action)
 * - ScrollEdgeFade (top/bottom gradient dissolve so content melts beneath glass chrome)
 */

private val Pill = RoundedCornerShape(50)

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    intensity: GlassIntensity,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    tinted: Boolean = false,
    tintColor: Color? = null,
    enabled: Boolean = true,
    height: Dp = 40.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp)
) {
    val palette = LocalSwiftPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessHigh),
        label = "glassBtnScale"
    )
    val resolvedTint = tintColor ?: palette.accentFill
    val fg = when {
        !enabled -> palette.labelTertiary
        tinted -> Color.White
        else -> palette.label
    }

    val shape = Pill
    val bodyModifier = modifier
        .height(height)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            alpha = if (enabled) 1f else 0.55f
        }

    if (tinted && !palette.isEink) {
        val rim = Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.45f), Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.25f))
        )
        Box(
            modifier = bodyModifier
                .shadow(elevation = if (pressed) 2.dp else 6.dp, shape = shape, spotColor = resolvedTint.copy(alpha = 0.4f))
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(resolvedTint.copy(alpha = 0.96f), resolvedTint)
                    )
                )
                .border(0.9.dp, rim, shape)
                .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
                .padding(contentPadding),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(text, style = MaterialTheme.typography.labelLarge, color = fg, maxLines = 1)
            }
        }
    } else {
        LiquidGlassSurface(
            shape = shape,
            intensity = intensity,
            elevation = if (pressed) 1.dp else 4.dp,
            accentTint = if (tinted) resolvedTint else null,
            modifier = bodyModifier
                .clickable(enabled = enabled, interactionSource = interaction, indication = null, onClick = onClick)
        ) {
            Row(
                modifier = Modifier.fillMaxHeight().padding(contentPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = if (tinted && palette.isEink) Color.Black else fg, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(text, style = MaterialTheme.typography.labelLarge, color = if (tinted && palette.isEink) Color.Black else fg, maxLines = 1)
            }
        }
    }
}

/**
 * One body of glass containing related plain icon actions (never glass-on-glass).
 */
@Composable
fun GlassButtonGroup(
    intensity: GlassIntensity,
    modifier: Modifier = Modifier,
    height: Dp = 40.dp,
    content: @Composable RowScope.() -> Unit
) {
    LiquidGlassSurface(
        shape = Pill,
        intensity = intensity,
        elevation = 6.dp,
        modifier = modifier.height(height)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxHeight().padding(horizontal = 4.dp),
            content = content
        )
    }
}

@Composable
fun GlassButtonGroupItem(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    tint: Color? = null,
    enabled: Boolean = true
) {
    val palette = LocalSwiftPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.86f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessHigh),
        label = "gbgScale"
    )
    val bgAlpha by animateFloatAsState(if (pressed) 0.14f else 0f, tween(90), label = "gbgBg")

    Box(
        modifier = Modifier
            .size(34.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(palette.label.copy(alpha = bgAlpha))
            .semantics { contentDescription = description }
            .clickable(enabled = enabled, interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (!enabled) palette.labelTertiary else (tint ?: palette.label),
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
fun GlassGroupDivider() {
    val palette = LocalSwiftPalette.current
    Box(
        modifier = Modifier
            .width(0.6.dp)
            .height(18.dp)
            .background(palette.separator)
    )
}

/**
 * Travelling Liquid Glass lens segmented control (GlassTabs).
 */
@Composable
fun <T> GlassSegmentedTabs(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 36.dp
) {
    val palette = LocalSwiftPalette.current
    val density = LocalDensity.current
    val selectedIndex = options.indexOf(selected).coerceAtLeast(0)
    val count = options.size.coerceAtLeast(1)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(Pill)
            .background(palette.bgPill)
            .padding(3.dp)
    ) {
        val totalPx = with(density) { maxWidth.toPx() }
        val slotPx = totalPx / count
        val targetX = selectedIndex * slotPx
        val animX by animateFloatAsState(
            targetValue = targetX,
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow),
            label = "segLensX"
        )

        // Bright glass lens thumb travelling behind the active segment
        Box(
            modifier = Modifier
                .offset { IntOffset(animX.roundToInt(), 0) }
                .width(maxWidth / count)
                .fillMaxHeight()
                .shadow(
                    elevation = if (palette.isEink) 0.dp else 3.dp,
                    shape = Pill,
                    ambientColor = Color.Black.copy(alpha = 0.12f)
                )
                .clip(Pill)
                .background(
                    if (palette.isEink) Color(0xFF000000)
                    else if (palette.isDark) Color(0xFF3A3C46)
                    else Color.White
                )
                .then(
                    if (!palette.isEink) {
                        Modifier.border(
                            0.6.dp,
                            Color.White.copy(alpha = if (palette.isDark) 0.25f else 0.9f),
                            Pill
                        )
                    } else Modifier
                )
        )

        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            options.forEachIndexed { idx, opt ->
                val isSel = idx == selectedIndex
                val fg by animateColorAsState(
                    targetValue = when {
                        palette.isEink && isSel -> Color.White
                        isSel -> palette.label
                        else -> palette.labelSecondary
                    },
                    animationSpec = tween(140),
                    label = "segTabFg"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(Pill)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(opt) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label(opt),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Medium,
                        color = fg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Tactile Apple Liquid Glass toggle switch whose thumb stretches when pressed and springs across.
 */
@Composable
fun GlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSwiftPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val trackColor by animateColorAsState(
        targetValue = if (checked) palette.accent else palette.bgPill,
        animationSpec = tween(180),
        label = "swTrack"
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (pressed) 30.dp else 24.dp,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessHigh),
        label = "swThumbW"
    )
    val thumbOffset by animateDpAsState(
        targetValue = when {
            checked && pressed -> 17.dp
            checked -> 23.dp
            else -> 3.dp
        },
        animationSpec = spring(dampingRatio = 0.76f, stiffness = Spring.StiffnessMediumLow),
        label = "swThumbX"
    )

    Box(
        modifier = modifier
            .width(50.dp)
            .height(30.dp)
            .clip(Pill)
            .background(trackColor)
            .then(
                if (palette.isEink) Modifier.border(1.2.dp, Color.Black, Pill)
                else Modifier.border(0.6.dp, Color.White.copy(alpha = if (checked) 0.35f else 0.14f), Pill)
            )
            .clickable(interactionSource = interaction, indication = null, role = Role.Switch) {
                onCheckedChange(!checked)
            },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(thumbWidth)
                .height(24.dp)
                .shadow(if (palette.isEink) 0.dp else 3.dp, Pill)
                .clip(Pill)
                .background(if (palette.isEink && checked) Color.White else Color.White)
                .border(0.5.dp, Color.Black.copy(alpha = if (palette.isEink) 1f else 0.06f), Pill)
        )
    }
}

/**
 * Floating Liquid Glass Toast with optional one-tap Undo button (replaces harsh Android Toast boxes).
 */
data class GlassToastData(
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null
)

@Composable
fun GlassToastHost(
    toast: GlassToastData?,
    intensity: GlassIntensity,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSwiftPalette.current
    AnimatedVisibility(
        visible = toast != null,
        enter = slideInVertically(spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)) { -it } + fadeIn(tween(180)),
        exit = slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { -it } + fadeOut(tween(140)),
        modifier = modifier
    ) {
        val current = toast ?: return@AnimatedVisibility
        LiquidGlassSurface(
            shape = Pill,
            intensity = intensity,
            elevation = 14.dp,
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .clickable(onClick = onDismiss)
        ) {
            Row(
                modifier = Modifier.padding(start = 18.dp, end = if (current.actionLabel != null) 8.dp else 18.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = current.message,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (current.actionLabel != null && current.onAction != null) {
                    TextButton(
                        onClick = {
                            current.onAction.invoke()
                            onDismiss()
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            current.actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.accentText
                        )
                    }
                }
            }
        }
    }
}

/**
 * Smooth gradient fade band so scrolling list content dissolves under the Liquid Glass dock.
 */
@Composable
fun BottomScrollEdgeFade(modifier: Modifier = Modifier) {
    val palette = LocalSwiftPalette.current
    if (palette.isEink) return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.Transparent,
                        palette.bgGrouped.copy(alpha = 0.72f),
                        palette.bgGrouped.copy(alpha = 0.94f)
                    )
                )
            )
    )
}
