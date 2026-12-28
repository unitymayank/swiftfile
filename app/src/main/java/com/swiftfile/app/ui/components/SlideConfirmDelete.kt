package com.swiftfile.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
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
import java.io.File
import kotlin.math.roundToInt

private enum class SlidePhase { IDLE, DRAGGING, COMMITTED, PENDING, SUCCEEDED, FAILED }

/**
 * Liquid Glass Deletion Confirmation with true SlideConfirm gesture.
 *
 * Safety & interaction guarantees:
 *  - Targets are snapshotted when the dialog opens so external selection changes
 *    can never delete unintended files.
 *  - Deletion NEVER fires on tap, pointer-down, or partial drag — the handle must
 *    reach >= 90% of the track width.
 *  - No-teleport drag start: drag delta accumulates relative to the handle's current position.
 *  - Critical damping on commit, underdamped spring return + squash on early release.
 *  - Double-submit guard blocks duplicate triggers while deletion is pending.
 *  - Async result controls dismissal: holds checkmark briefly on success, displays
 *    meaningful error & resets for safe retry on failure.
 */
@Composable
fun SlideConfirmDeleteDialog(
    targets: List<String>,
    useTrash: Boolean,
    trashRetentionDays: Int,
    intensity: GlassIntensity,
    onExecuteDelete: suspend (List<String>) -> String?, // returns null on success, error message on failure
    onCompleted: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    val reducedMotion = palette.motionFeel == MotionFeel.REDUCED || palette.isEink
    val scope = rememberCoroutineScope()

    // Lock the target snapshot for the lifetime of this dialog.
    val lockedTargets = remember { targets.toList() }
    val itemNames = remember(lockedTargets) { lockedTargets.map { File(it).name } }

    var phase by remember { mutableStateOf(SlidePhase.IDLE) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val progress = remember { Animatable(0f) }
    val squash = remember { Animatable(0f) }
    var rawDragPx by remember { mutableFloatStateOf(0f) }

    val isPermanent = !useTrash
    val accentColor = if (isPermanent) palette.red else palette.orange
    val actionTitle = if (isPermanent) "Delete permanently?" else "Move to Trash?"
    val trackLabel = when (phase) {
        SlidePhase.PENDING -> if (isPermanent) "Deleting…" else "Moving to Trash…"
        SlidePhase.SUCCEEDED -> if (isPermanent) "Deleted" else "Moved to Trash"
        SlidePhase.FAILED -> "Slide to retry"
        else -> if (isPermanent) "Slide to delete" else "Slide to move to Trash"
    }

    val triggerCommit: () -> Unit = {
        if (phase != SlidePhase.PENDING && phase != SlidePhase.COMMITTED && phase != SlidePhase.SUCCEEDED) {
            phase = SlidePhase.COMMITTED
            errorMessage = null
            scope.launch {
                if (reducedMotion) progress.snapTo(1f)
                else progress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 420f)
                )
                phase = SlidePhase.PENDING
                val err = try {
                    onExecuteDelete(lockedTargets)
                } catch (e: Exception) {
                    e.message ?: "Deletion failed"
                }
                if (err == null) {
                    phase = SlidePhase.SUCCEEDED
                    delay(if (reducedMotion) 250L else 950L)
                    onCompleted()
                } else {
                    errorMessage = err
                    phase = SlidePhase.FAILED
                    if (reducedMotion) progress.snapTo(0f)
                    else progress.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(dampingRatio = 0.66f, stiffness = 320f)
                    )
                }
            }
        }
    }

    Dialog(
        onDismissRequest = { if (phase != SlidePhase.PENDING && phase != SlidePhase.COMMITTED) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (palette.isDark) 0.54f else 0.34f))
                .clickable(enabled = phase != SlidePhase.PENDING && phase != SlidePhase.COMMITTED) { onDismiss() }
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(28.dp),
                intensity = intensity,
                elevation = 24.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 380.dp)
                    .clickable(enabled = false) {} // consume taps inside dialog surface
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Destructive indicator badge
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.16f))
                            .border(0.8.dp, accentColor.copy(alpha = 0.42f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = SwiftIcons.Trash,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = actionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.label,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(6.dp))

                    val summaryText = when {
                        itemNames.size == 1 -> "“${itemNames.first()}”"
                        itemNames.size == 2 -> "“${itemNames[0]}” and “${itemNames[1]}”"
                        else -> "${itemNames.size} selected items (${itemNames.first()}, …)"
                    }
                    Text(
                        text = summaryText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.label,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = if (isPermanent) {
                            "Permanent action. These item(s) cannot be recovered after deletion."
                        } else {
                            "Recoverable from Trash for $trashRetentionDays days."
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isPermanent) palette.red else palette.labelSecondary,
                        textAlign = TextAlign.Center
                    )

                    AnimatedVisibility(
                        visible = errorMessage != null,
                        enter = fadeIn(tween(150)),
                        exit = fadeOut(tween(120))
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.red.copy(alpha = 0.14f))
                                .border(0.7.dp, palette.red.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.red,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // SlideConfirm Track
                    val density = LocalDensity.current
                    val handleSizeDp = 46.dp
                    val trackPadDp = 4.dp
                    val trackHeightDp = handleSizeDp + trackPadDp * 2

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(trackHeightDp)
                            .graphicsLayer {
                                val sq = squash.value
                                scaleX = 1f + sq * 0.03f
                                scaleY = 1f - sq * 0.04f
                            }
                            .clip(RoundedCornerShape(50))
                            .background(palette.bgPill.copy(alpha = if (palette.isDark) 0.9f else 0.72f))
                            .border(0.9.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(50))
                            .semantics {
                                role = Role.Button
                                contentDescription = trackLabel
                                customActions = listOf(
                                    CustomAccessibilityAction(trackLabel) {
                                        triggerCommit()
                                        true
                                    }
                                )
                            }
                    ) {
                        val maxTravelPx = with(density) { (maxWidth - handleSizeDp - trackPadDp * 2).toPx().coerceAtLeast(1f) }
                        val currentProg = progress.value.coerceIn(0f, 1f)
                        val handleOffsetPx = currentProg * maxTravelPx

                        // Fill wash trailing behind handle (stationary right edge as it unfurls)
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(with(density) { (handleOffsetPx + (handleSizeDp + trackPadDp * 2).toPx()).toDp() })
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            accentColor.copy(alpha = 0.24f + currentProg * 0.56f),
                                            accentColor.copy(alpha = 0.36f + currentProg * 0.60f)
                                        )
                                    )
                                )
                        )

                        // Label fades smoothly as the handle slides past
                        Text(
                            text = trackLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (phase == SlidePhase.SUCCEEDED || phase == SlidePhase.PENDING) Color.White else palette.label,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(start = 26.dp, end = 12.dp)
                                .alpha(
                                    when (phase) {
                                        SlidePhase.PENDING, SlidePhase.SUCCEEDED -> 1f
                                        else -> (1f - currentProg * 1.45f).coerceIn(0f, 1f)
                                    }
                                )
                        )

                        // Draggable Thumb Handle with Arrow -> Checkmark Morph
                        val checkMorph by animateFloatAsState(
                            targetValue = if (phase == SlidePhase.SUCCEEDED) 1f else 0f,
                            animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.72f, stiffness = 340f),
                            label = "arrowCheckMorph"
                        )

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .padding(trackPadDp)
                                .offset { IntOffset(handleOffsetPx.roundToInt(), 0) }
                                .size(handleSizeDp)
                                .clip(CircleShape)
                                .background(accentColor)
                                .border(0.8.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                .pointerInput(phase, maxTravelPx) {
                                    if (phase == SlidePhase.PENDING || phase == SlidePhase.COMMITTED || phase == SlidePhase.SUCCEEDED) {
                                        return@pointerInput
                                    }
                                    detectHorizontalDragGestures(
                                        onDragStart = {
                                            phase = SlidePhase.DRAGGING
                                            rawDragPx = progress.value * maxTravelPx
                                        },
                                        onHorizontalDrag = { change, dragAmount ->
                                            change.consume()
                                            rawDragPx = (rawDragPx + dragAmount).coerceIn(0f, maxTravelPx)
                                            val frac = (rawDragPx / maxTravelPx).coerceIn(0f, 1f)
                                            scope.launch { progress.snapTo(frac) }
                                        },
                                        onDragEnd = {
                                            if (progress.value >= 0.90f) {
                                                triggerCommit()
                                            } else {
                                                phase = SlidePhase.IDLE
                                                scope.launch {
                                                    if (reducedMotion) {
                                                        progress.snapTo(0f)
                                                    } else {
                                                        progress.animateTo(
                                                            targetValue = 0f,
                                                            animationSpec = spring(dampingRatio = 0.62f, stiffness = 340f)
                                                        )
                                                        squash.snapTo(1f)
                                                        squash.animateTo(
                                                            targetValue = 0f,
                                                            animationSpec = spring(dampingRatio = 0.50f, stiffness = 420f)
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        onDragCancel = {
                                            phase = SlidePhase.IDLE
                                            scope.launch {
                                                if (reducedMotion) progress.snapTo(0f)
                                                else progress.animateTo(
                                                    0f,
                                                    spring(dampingRatio = 0.68f, stiffness = 320f)
                                                )
                                            }
                                        }
                                    )
                                }
                        ) {
                            if (phase == SlidePhase.PENDING) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                ArrowToCheckIcon(
                                    morph = checkMorph,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Explicit Cancel button outside the slider
                    TextButton(
                        onClick = onDismiss,
                        enabled = phase != SlidePhase.PENDING && phase != SlidePhase.COMMITTED
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (phase == SlidePhase.PENDING || phase == SlidePhase.COMMITTED) palette.labelTertiary else palette.accentText
                        )
                    }
                }
            }
        }
    }
}

/**
 * Vector morph from right-pointing arrow (morph = 0) to checkmark (morph = 1).
 */
@Composable
private fun ArrowToCheckIcon(
    morph: Float,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        val t = morph.coerceIn(0f, 1f)

        val stroke = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        if (t < 0.99f) {
            val path = Path().apply {
                // Shaft fades toward check baseline
                moveTo((5f + 0.8f * t) * sx, (12f + 1.0f * t) * sy)
                lineTo((18f - 7.8f * t) * sx, (12f + 5.6f * t) * sy)
                // Head becomes check upstroke
                moveTo((12.5f - 2.3f * t) * sx, (6.5f + 11.1f * t) * sy)
                lineTo((18.5f - 0.0f * t) * sx, (12f - 5.2f * t) * sy)
                if (t < 0.5f) {
                    val alphaLine = 1f - t * 2f
                    moveTo(12.5f * sx, 17.5f * sy)
                    lineTo(12.5f * sx + (6f * alphaLine) * sx, 17.5f * sy - (5.5f * alphaLine) * sy)
                }
            }
            drawPath(path = path, color = tint, style = stroke)
        } else {
            val check = Path().apply {
                moveTo(5.8f * sx, 13.0f * sy)
                lineTo(10.2f * sx, 17.6f * sy)
                lineTo(18.5f * sx, 6.8f * sy)
            }
            drawPath(path = check, color = tint, style = stroke)
        }
    }
}
