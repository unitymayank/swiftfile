package com.swiftfile.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.swiftfile.app.data.GlassIntensity
import com.swiftfile.app.data.MotionFeel
import com.swiftfile.app.ui.icons.SwiftIcons
import com.swiftfile.app.ui.theme.LiquidGlassSurface
import com.swiftfile.app.ui.theme.LocalSwiftPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Seek — ONE continuous Liquid Glass morphing search object.
 *
 * Never swaps two separate widgets: the exact same surface expands horizontally
 * from the center out of a 48dp circular icon button into a full rounded pill
 * while keeping height constant (48dp) and the search lens cleanly inset.
 *
 * Interaction & physics highlights:
 *  - Single width spring expanding from center.
 *  - Brief tactile compression beat before opening.
 *  - Subtle pointer/touch magnetism while closed (disabled when expanded).
 *  - Auto-focuses input upon expansion (touch users keep normal soft keyboard access).
 *  - Preserves typed text when unfocused; collapses only when query is empty.
 *  - Escape clears the query and closes the field.
 *  - Separates visual morphing animation from asynchronous [isSearching] state.
 */
@Composable
fun SeekSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    intensity: GlassIntensity,
    isSearching: Boolean = false,
    modifier: Modifier = Modifier
) {
    val palette = LocalSwiftPalette.current
    val reducedMotion = palette.motionFeel == MotionFeel.REDUCED || palette.isEink
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    // Automatically stay expanded if a query is already present.
    var isExpanded by remember { mutableStateOf(query.isNotEmpty()) }
    var isMorphing by remember { mutableStateOf(false) }

    // Brief compression beat before expansion.
    val pressScale = remember { Animatable(1f) }
    // Subtle magnetism offset (px) while closed; strictly 0 when expanded.
    val magnetX = remember { Animatable(0f) }
    val magnetY = remember { Animatable(0f) }

    LaunchedEffect(query) {
        if (query.isNotEmpty() && !isExpanded) {
            isExpanded = true
        }
    }

    val openSearch: () -> Unit = {
        if (!isExpanded && !isMorphing) {
            scope.launch {
                isMorphing = true
                // Zero out magnetism immediately on expansion.
                magnetX.snapTo(0f)
                magnetY.snapTo(0f)
                if (!reducedMotion) {
                    pressScale.animateTo(0.92f, spring(dampingRatio = 0.7f, stiffness = 900f))
                    pressScale.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = 420f))
                }
                isExpanded = true
                delay(if (reducedMotion) 20L else 120L)
                try { focusRequester.requestFocus() } catch (_: Exception) {}
                isMorphing = false
            }
        }
    }

    val closeAndClear: () -> Unit = {
        onQueryChange("")
        focusManager.clearFocus()
        isExpanded = false
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        contentAlignment = Alignment.Center
    ) {
        val collapsedSize = 48.dp
        val expandedWidth = maxWidth.coerceAtLeast(collapsedSize)

        val currentWidth by animateDpAsState(
            targetValue = if (isExpanded) expandedWidth else collapsedSize,
            animationSpec = if (reducedMotion) snap() else spring(
                dampingRatio = if (isExpanded) 0.78f else 0.84f,
                stiffness = if (isExpanded) 290f else 360f
            ),
            label = "seekWidth"
        )

        val widthFraction = ((currentWidth - collapsedSize) / (expandedWidth - collapsedSize).coerceAtLeast(1.dp))
            .coerceIn(0f, 1f)

        val inputAlpha by animateFloatAsState(
            targetValue = if (isExpanded) 1f else 0f,
            animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.9f, stiffness = 360f),
            label = "seekInputAlpha"
        )

        // One continuous Liquid Glass pill — circular when closed, rounded pill when open.
        LiquidGlassSurface(
            shape = RoundedCornerShape(50),
            intensity = intensity,
            elevation = if (isExpanded) 10.dp else 8.dp,
            modifier = Modifier
                .width(currentWidth)
                .height(collapsedSize)
                .offset {
                    IntOffset(
                        if (isExpanded || reducedMotion) 0 else magnetX.value.roundToInt(),
                        if (isExpanded || reducedMotion) 0 else magnetY.value.roundToInt()
                    )
                }
                .graphicsLayer {
                    scaleX = pressScale.value
                    scaleY = pressScale.value
                }
                // Subtle pointer magnetism on desktop/mouse/stylus while closed; disabled when expanded.
                .pointerInput(isExpanded, reducedMotion) {
                    if (isExpanded || reducedMotion) return@pointerInput
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            when (event.type) {
                                PointerEventType.Move -> {
                                    val p = event.changes.firstOrNull()?.position ?: continue
                                    val dx = ((p.x - size.width / 2f) / (size.width / 2f)).coerceIn(-1f, 1f)
                                    val dy = ((p.y - size.height / 2f) / (size.height / 2f)).coerceIn(-1f, 1f)
                                    scope.launch {
                                        magnetX.animateTo(dx * 5f, spring(stiffness = 380f))
                                        magnetY.animateTo(dy * 5f, spring(stiffness = 380f))
                                    }
                                }
                                PointerEventType.Exit -> {
                                    scope.launch {
                                        magnetX.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = 300f))
                                        magnetY.animateTo(0f, spring(dampingRatio = 0.7f, stiffness = 300f))
                                    }
                                }
                                else -> {}
                            }
                        }
                    }
                }
                .then(
                    if (!isExpanded) {
                        Modifier
                            .semantics {
                                role = Role.Button
                                contentDescription = "Open search"
                            }
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = openSearch
                            )
                    } else Modifier
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isExpanded || widthFraction > 0.15f) 14.dp else 0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Fixed lens inset stays anchored seamlessly from circular center to pill left edge
                Box(
                    modifier = if (!isExpanded && widthFraction <= 0.15f) Modifier.fillMaxSize() else Modifier.size(22.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSearching && isExpanded) {
                        CircularProgressIndicator(
                            strokeWidth = 1.8.dp,
                            color = palette.accent,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Icon(
                            imageVector = SwiftIcons.Search,
                            contentDescription = "Search",
                            tint = if (isExpanded) palette.accent else palette.label,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (widthFraction > 0.08f) {
                    Spacer(Modifier.width(9.dp))
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .alpha(inputAlpha),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (query.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.labelSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.label),
                            cursorBrush = SolidColor(palette.accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = { focusManager.clearFocus() }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .onFocusChanged { state ->
                                    // Preserve typed text when clicking away; close ONLY when query is empty.
                                    if (!state.isFocused && query.isEmpty() && isExpanded && !isMorphing) {
                                        isExpanded = false
                                    }
                                }
                                .onPreviewKeyEvent { keyEvent ->
                                    // Escape clears query and collapses Seek back to the circle.
                                    if (keyEvent.key == Key.Escape && keyEvent.type == KeyEventType.KeyDown) {
                                        closeAndClear()
                                        true
                                    } else false
                                }
                        )
                    }

                    if (isExpanded) {
                        IconButton(
                            onClick = closeAndClear,
                            modifier = Modifier
                                .size(30.dp)
                                .alpha(inputAlpha)
                        ) {
                            Icon(
                                imageVector = SwiftIcons.Close,
                                contentDescription = if (query.isNotEmpty()) "Clear search" else "Close search",
                                tint = palette.labelSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
