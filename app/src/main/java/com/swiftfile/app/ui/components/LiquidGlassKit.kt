package com.swiftfile.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.swiftfile.app.data.GlassIntensity
import com.swiftfile.app.data.MotionFeel
import com.swiftfile.app.ui.icons.SwiftIcons
import com.swiftfile.app.ui.theme.LiquidGlassSurface
import com.swiftfile.app.ui.theme.LocalSwiftPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Native Jetpack Compose counterparts for the full bilalgursen/liquid-glass component kit.
 *
 * Already provided in sibling files:
 *  - GlassButton, GlassButtonGroup, GlassSegmentedTabs (GlassTabs), GlassSwitch, GlassToastHost -> GlassControls.kt
 *  - LiquidGlassSurface / ContentCardSurface (GlassCard), LiquidGlassSlidingDock (GlassTabBar) -> LiquidGlass.kt
 *  - SlideConfirmDeleteDialog (GlassSlideToConfirm) -> SlideConfirmDelete.kt
 *  - SeekSearchBar (GlassSearch) -> SeekSearchBar.kt
 *
 * Provided here:
 *  - GlassActionButton (droplet-merge async button: idle -> pending -> success)
 *  - GlassBadge (compact single-word flowing glass pill)
 *  - GlassCheckbox (tactile spring tick box)
 *  - GlassRangeSlider (styled Liquid Glass range slider)
 *  - GlassInput (text field with clear button & inline validation error)
 *  - GlassAccordionItem (expandable glass card pill)
 *  - GlassSelect (dropdown glass selector)
 *  - GlassPopover (floating glass card with close control)
 *  - GlassDialog (Apple HIG-ordered alert/form dialog)
 */

enum class ActionButtonState { IDLE, PENDING, SUCCESS }

/**
 * GlassActionButton — signature droplet-merge async button from liquid-glass.
 *
 * While idle, the trailing icon floats as a separated satellite droplet beside the pill.
 * When pressed, the droplet smoothly merges into the main body while [onAction] runs,
 * shows a spinner, transitions to a checkmark + [successLabel], and splits back apart
 * after [resetAfterMs].
 */
@Composable
fun GlassActionButton(
    label: String,
    pendingLabel: String,
    successLabel: String,
    intensity: GlassIntensity,
    onAction: suspend () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = SwiftIcons.Refresh,
    resetAfterMs: Long = 1800L,
    height: Dp = 40.dp
) {
    val palette = LocalSwiftPalette.current
    val reducedMotion = palette.motionFeel == MotionFeel.REDUCED || palette.isEink
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf(ActionButtonState.IDLE) }

    val merged = state != ActionButtonState.IDLE
    val dropletGap by animateDpAsState(
        targetValue = if (merged) 0.dp else 6.dp,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.70f, stiffness = 360f),
        label = "actionDropletGap"
    )
    val dropletSize by animateDpAsState(
        targetValue = if (merged) 0.dp else height,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.72f, stiffness = 360f),
        label = "actionDropletSize"
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && state == ActionButtonState.IDLE) 0.95f else 1f,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.7f, stiffness = 700f),
        label = "actionScale"
    )

    val trigger: () -> Unit = {
        if (state == ActionButtonState.IDLE) {
            state = ActionButtonState.PENDING
            scope.launch {
                try {
                    onAction()
                    state = ActionButtonState.SUCCESS
                    if (resetAfterMs > 0L) {
                        delay(resetAfterMs)
                        state = ActionButtonState.IDLE
                    }
                } catch (_: Exception) {
                    state = ActionButtonState.IDLE
                }
            }
        }
    }

    Row(
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale },
        verticalAlignment = Alignment.CenterVertically
    ) {
        val pillTint = when (state) {
            ActionButtonState.SUCCESS -> palette.green
            ActionButtonState.PENDING -> palette.accent
            ActionButtonState.IDLE -> null
        }

        LiquidGlassSurface(
            shape = RoundedCornerShape(50),
            intensity = intensity,
            elevation = if (pressed) 2.dp else 8.dp,
            accentTint = pillTint,
            modifier = Modifier
                .height(height)
                .clickable(
                    enabled = state == ActionButtonState.IDLE,
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = trigger
                )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                AnimatedContent(
                    targetState = state,
                    transitionSpec = {
                        if (reducedMotion) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                        else fadeIn(tween(160)) togetherWith fadeOut(tween(120))
                    },
                    label = "actionContent"
                ) { st ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        when (st) {
                            ActionButtonState.IDLE -> {
                                Text(label, style = MaterialTheme.typography.labelLarge, color = palette.label, maxLines = 1)
                            }
                            ActionButtonState.PENDING -> {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = palette.accent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(pendingLabel, style = MaterialTheme.typography.labelLarge, color = palette.label, maxLines = 1)
                            }
                            ActionButtonState.SUCCESS -> {
                                Icon(SwiftIcons.Check, contentDescription = null, tint = palette.green, modifier = Modifier.size(16.dp))
                                Text(successLabel, style = MaterialTheme.typography.labelLarge, color = palette.green, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        if (dropletGap > 0.dp) Spacer(Modifier.width(dropletGap))
        if (dropletSize > 1.dp) {
            LiquidGlassSurface(
                shape = CircleShape,
                intensity = intensity,
                elevation = if (pressed) 2.dp else 8.dp,
                modifier = Modifier
                    .size(dropletSize)
                    .clickable(
                        enabled = state == ActionButtonState.IDLE,
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Button,
                        onClick = trigger
                    )
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = label, tint = palette.label, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

/**
 * GlassBadge — compact single-word flowing glass status pill.
 */
@Composable
fun GlassBadge(
    text: String,
    intensity: GlassIntensity,
    modifier: Modifier = Modifier,
    tint: Color? = null
) {
    val palette = LocalSwiftPalette.current
    LiquidGlassSurface(
        shape = RoundedCornerShape(50),
        intensity = intensity,
        accentTint = tint,
        elevation = 2.dp,
        modifier = modifier.height(22.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 9.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = tint ?: palette.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * GlassCheckbox — tactile spring-animated checkbox matching the Liquid Glass palette.
 */
@Composable
fun GlassCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    size: Dp = 22.dp
) {
    val palette = LocalSwiftPalette.current
    val bg by animateColorAsState(
        targetValue = if (checked) palette.accent else palette.bgPill,
        animationSpec = tween(140),
        label = "chkBg"
    )
    val scale by animateFloatAsState(
        targetValue = if (checked) 1f else 0.94f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 480f),
        label = "chkScale"
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clickable(role = Role.Checkbox) { onCheckedChange(!checked) }
            .padding(vertical = 4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(RoundedCornerShape(7.dp))
                .background(bg)
                .border(
                    width = 1.dp,
                    color = if (checked) palette.accent else palette.separator,
                    shape = RoundedCornerShape(7.dp)
                )
        ) {
            if (checked) {
                Icon(SwiftIcons.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.68f))
            }
        }
        if (label != null) {
            Spacer(Modifier.width(10.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = palette.label)
        }
    }
}

/**
 * GlassRangeSlider — clean Liquid Glass range slider.
 */
@Composable
fun GlassRangeSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0
) {
    val palette = LocalSwiftPalette.current
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        steps = steps,
        colors = SliderDefaults.colors(
            thumbColor = palette.accent,
            activeTrackColor = palette.accent,
            inactiveTrackColor = palette.bgPill
        ),
        modifier = modifier
    )
}

/**
 * GlassInput — pill-shaped Liquid Glass text field with clear button & inline validation message.
 */
@Composable
fun GlassInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    intensity: GlassIntensity,
    modifier: Modifier = Modifier,
    errorMessage: String? = null
) {
    val palette = LocalSwiftPalette.current
    Column(modifier = modifier) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(16.dp),
            intensity = intensity,
            accentTint = if (errorMessage != null) palette.red else null,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp)
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty()) {
                        Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary, maxLines = 1)
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.label),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (value.isNotEmpty()) {
                    IconButton(onClick = { onValueChange("") }, modifier = Modifier.size(28.dp)) {
                        Icon(SwiftIcons.Close, contentDescription = "Clear", tint = palette.labelSecondary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.labelSmall,
                color = palette.red,
                modifier = Modifier.padding(start = 12.dp, top = 4.dp)
            )
        }
    }
}

/**
 * GlassAccordionItem — pill that smoothly expands into a Liquid Glass card.
 */
@Composable
fun GlassAccordionItem(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    intensity: GlassIntensity,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalSwiftPalette.current
    LiquidGlassSurface(
        shape = RoundedCornerShape(20.dp),
        intensity = intensity,
        elevation = 4.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = palette.label, modifier = Modifier.weight(1f))
                Icon(
                    imageVector = if (expanded) SwiftIcons.ChevronDown else SwiftIcons.ChevronRight,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = palette.labelSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(spring(dampingRatio = 0.82f, stiffness = 320f)) + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp), content = content)
            }
        }
    }
}

/**
 * GlassSelect — clear/frosted Liquid Glass dropdown selector.
 */
@Composable
fun <T> GlassSelect(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    intensity: GlassIntensity,
    modifier: Modifier = Modifier
) {
    val palette = LocalSwiftPalette.current
    var open by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(50),
            intensity = intensity,
            elevation = 4.dp,
            modifier = Modifier
                .height(44.dp)
                .clickable { open = true }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(label(selected), style = MaterialTheme.typography.labelLarge, color = palette.label)
                Spacer(Modifier.width(8.dp))
                Icon(SwiftIcons.ChevronDown, contentDescription = "Open options", tint = palette.labelSecondary, modifier = Modifier.size(16.dp))
            }
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            containerColor = palette.bgElevated
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = {
                        Text(
                            label(opt),
                            fontWeight = if (opt == selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (opt == selected) palette.accent else palette.label
                        )
                    },
                    onClick = {
                        open = false
                        onSelect(opt)
                    }
                )
            }
        }
    }
}

/**
 * GlassDialog — Apple HIG-ordered Liquid Glass alert dialog (Cancel first, main action trailing).
 */
@Composable
fun GlassDialog(
    title: String,
    message: String?,
    confirmLabel: String,
    cancelLabel: String = "Cancel",
    destructive: Boolean = false,
    intensity: GlassIntensity,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (palette.isDark) 0.50f else 0.30f))
                .clickable(onClick = onDismiss)
                .padding(horizontal = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(26.dp),
                intensity = intensity,
                elevation = 20.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {}
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.label)
                    if (!message.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(message, style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary)
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismiss) {
                            Text(cancelLabel, color = palette.accentText)
                        }
                        Spacer(Modifier.width(8.dp))
                        GlassButton(
                            text = confirmLabel,
                            onClick = onConfirm,
                            intensity = intensity,
                            tinted = true,
                            tintColor = if (destructive) palette.redFill else palette.accentFill
                        )
                    }
                }
            }
        }
    }
}
