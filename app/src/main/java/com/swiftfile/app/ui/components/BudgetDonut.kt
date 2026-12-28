package com.swiftfile.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.swiftfile.app.data.FastTransferEngine
import com.swiftfile.app.data.FileCategory
import com.swiftfile.app.data.GlassIntensity
import com.swiftfile.app.data.MotionFeel
import com.swiftfile.app.data.StorageBreakdown
import com.swiftfile.app.ui.theme.LiquidGlassSurface
import com.swiftfile.app.ui.theme.LocalSwiftPalette
import java.util.Locale
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class DonutSlice(
    val id: String,
    val label: String,
    val bytes: Long,
    val color: Color,
    val monoShade: Color,
    val category: FileCategory? = null
)

private data class ArcSegment(
    val slice: DonutSlice,
    val startDeg: Float,
    val sweepDeg: Float,
    val midRad: Double,
    val fraction: Float
)

/**
 * BudgetDonut — Storage Preview adapted for SwiftFile's real device storage.
 *
 * Preserves the signature features of the reference design:
 *  - Animated vector donut ring with crisp stroke geometry and zero-safe guards.
 *  - Flat / 3D visual mode with spring-interpolated vertical wall extrusion.
 *  - Colour / Mono tonal mode toggle.
 *  - Tappable slices with spring radial lift along each slice's bisecting angle.
 *  - Rolling number readout in the donut hole.
 *  - Staggered entrance sweep honoring reduced-motion & E-Ink preferences.
 *  - Liquid Glass card chrome using existing [LocalSwiftPalette] design tokens.
 *
 * Honestly distinguishes StatFs device capacity (used / free / total) from
 * scanned shared-storage category totals so system/app data is never mislabelled.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StorageBudgetDonutCard(
    breakdown: StorageBreakdown,
    intensity: GlassIntensity,
    onOpenCategory: (FileCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalSwiftPalette.current
    val reducedMotion = palette.motionFeel == MotionFeel.REDUCED || palette.isEink

    var is3D by remember { mutableStateOf(true) }
    var isMono by remember { mutableStateOf(palette.isEink) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var entered by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(Unit) {
        if (!reducedMotion) entered = true
    }

    val totalDeviceBytes = breakdown.snapshot.totalBytes.coerceAtLeast(0L)
    val usedDeviceBytes = breakdown.snapshot.usedBytes.coerceAtLeast(0L)
    val freeDeviceBytes = breakdown.snapshot.freeBytes.coerceAtLeast(0L)

    // Real category totals from FastTransferEngine.scanStorageBreakdown
    val rawSlices = remember(breakdown, palette) {
        val baseInk = palette.label
        listOf(
            DonutSlice("images", "Images", breakdown.imagesBytes.coerceAtLeast(0L), palette.green, baseInk.copy(alpha = 0.92f), FileCategory.IMAGES),
            DonutSlice("video", "Video", breakdown.videoBytes.coerceAtLeast(0L), palette.purple, baseInk.copy(alpha = 0.74f), FileCategory.VIDEO),
            DonutSlice("audio", "Audio", breakdown.audioBytes.coerceAtLeast(0L), palette.pink, baseInk.copy(alpha = 0.58f), FileCategory.AUDIO),
            DonutSlice("docs", "Documents", breakdown.docsBytes.coerceAtLeast(0L), palette.accent, baseInk.copy(alpha = 0.44f), FileCategory.DOCS),
            DonutSlice("apks", "APKs", breakdown.apksBytes.coerceAtLeast(0L), palette.teal, baseInk.copy(alpha = 0.32f), FileCategory.APKS),
            DonutSlice("other", "Other files", breakdown.otherBytes.coerceAtLeast(0L), palette.orange, baseInk.copy(alpha = 0.22f), null)
        )
    }

    val scannedTotalBytes = rawSlices.sumOf { it.bytes }
    val unindexedBytes = (usedDeviceBytes - scannedTotalBytes).coerceAtLeast(0L)
    val hasValidDeviceData = totalDeviceBytes > 0L

    // Only draw positive slices to prevent degenerate 0-sweep arcs or NaN angles.
    val visibleSlices = remember(rawSlices) { rawSlices.filter { it.bytes > 0L } }
    val chartDenominator = scannedTotalBytes.coerceAtLeast(1L).toDouble()

    val gapDeg = if (visibleSlices.size > 1) 2.2f else 0f
    val totalGapDeg = gapDeg * visibleSlices.size
    val usableSweep = (360f - totalGapDeg).coerceAtLeast(1f)

    val segments = remember(visibleSlices, chartDenominator) {
        var cursor = -90f
        visibleSlices.map { slice ->
            val frac = (slice.bytes.toDouble() / chartDenominator).toFloat().coerceIn(0f, 1f)
            val sweep = (frac * usableSweep).coerceAtLeast(0.5f)
            val midRad = Math.toRadians((cursor + sweep / 2f).toDouble())
            val seg = ArcSegment(slice, cursor, sweep, midRad, frac)
            cursor += sweep + gapDeg
            seg
        }
    }

    val enterSweep by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.80f, stiffness = 95f),
        label = "donutEnter"
    )
    val depthFactor by animateFloatAsState(
        targetValue = if (is3D && !palette.isEink) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.78f, stiffness = 240f),
        label = "donutDepth"
    )

    // Precompute per-slice radial lift springs so selection feels physical & immediate.
    val lifts = segments.map { seg ->
        val lift by animateFloatAsState(
            targetValue = if (selectedId == seg.slice.id) 1f else 0f,
            animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.72f, stiffness = 360f),
            label = "lift_${seg.slice.id}"
        )
        lift
    }

    val selectedSlice = rawSlices.firstOrNull { it.id == selectedId }
    val centerTitle = selectedSlice?.label ?: "Indexed"
    val centerValueBytes = selectedSlice?.bytes ?: scannedTotalBytes
    val centerSub = when {
        breakdown.scanning -> "Scanning…"
        !hasValidDeviceData -> "Unavailable"
        selectedSlice != null -> {
            val pct = if (scannedTotalBytes > 0L) (selectedSlice.bytes * 100.0 / scannedTotalBytes) else 0.0
            String.format(Locale.US, "%.1f%% of indexed", pct)
        }
        scannedTotalBytes == 0L -> "No files found"
        else -> "${breakdown.fileCount} files"
    }

    val cardShape = RoundedCornerShape(palette.cardRadius)

    LiquidGlassSurface(
        shape = cardShape,
        intensity = intensity,
        elevation = 10.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header with Flat/3D & Colour/Mono pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "On My Device",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.label
                    )
                    Text(
                        text = if (hasValidDeviceData) {
                            "${FastTransferEngine.formatBytes(usedDeviceBytes)} of ${FastTransferEngine.formatBytes(totalDeviceBytes)} used"
                        } else {
                            "Storage metrics unavailable"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.labelSecondary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ModePill(
                        label = if (is3D) "3D" else "Flat",
                        active = is3D,
                        enabled = !palette.isEink,
                        onClick = { is3D = !is3D }
                    )
                    ModePill(
                        label = if (isMono) "Mono" else "Color",
                        active = !isMono,
                        enabled = !palette.isEink,
                        onClick = { isMono = !isMono }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Animated Donut Ring + Rolling Center Readout
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .size(210.dp)
                        .pointerInput(segments, depthFactor) {
                            detectTapGestures { offset ->
                                if (segments.isEmpty()) return@detectTapGestures
                                val cx = size.width / 2f
                                val cy = size.height / 2f - (10f * depthFactor)
                                val dx = offset.x - cx
                                val dy = offset.y - cy
                                val scaleY = 1f - 0.24f * depthFactor
                                val adjDy = dy / scaleY.coerceAtLeast(0.4f)
                                val dist = hypot(dx, adjDy)
                                val minDim = minOf(size.width, size.height).toFloat()
                                val outerR = minDim * 0.46f
                                val innerR = minDim * 0.24f
                                if (dist in innerR..outerR) {
                                    var angle = Math.toDegrees(atan2(adjDy.toDouble(), dx.toDouble())).toFloat()
                                    if (angle < -90f) angle += 360f
                                    val hit = segments.firstOrNull { seg ->
                                        val end = seg.startDeg + seg.sweepDeg
                                        angle in seg.startDeg..end
                                    }
                                    selectedId = if (hit != null && selectedId != hit.slice.id) hit.slice.id else null
                                } else {
                                    selectedId = null
                                }
                            }
                        }
                ) {
                    val strokeWidth = size.minDimension * 0.165f
                    val diameter = size.minDimension - strokeWidth - 22.dp.toPx()
                    val baseTopLeft = Offset(
                        x = (size.width - diameter) / 2f,
                        y = (size.height - diameter) / 2f - (8.dp.toPx() * depthFactor)
                    )
                    val ringHeight = diameter * (1f - 0.24f * depthFactor)
                    val ringSize = Size(diameter, ringHeight)
                    val wallSteps = if (depthFactor > 0.04f) 14 else 0
                    val maxWallPx = 15.dp.toPx() * depthFactor

                    if (segments.isEmpty()) {
                        // Graceful empty / loading placeholder ring
                        drawArc(
                            color = palette.bgPill,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = baseTopLeft,
                            size = ringSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                        return@Canvas
                    }

                    // 3D cylindrical extrusion wall layers drawn back-to-front
                    if (wallSteps > 0) {
                        for (layer in wallSteps downTo 1) {
                            val layerFrac = layer.toFloat() / wallSteps.toFloat()
                            val layerOffsetY = maxWallPx * layerFrac
                            val shade = (0.34f + 0.18f * (1f - layerFrac))
                            segments.forEachIndexed { idx, seg ->
                                val liftPx = lifts[idx] * 9.dp.toPx()
                                val ox = cos(seg.midRad).toFloat() * liftPx
                                val oy = sin(seg.midRad).toFloat() * liftPx * (1f - 0.24f * depthFactor)
                                val baseCol = if (isMono) seg.slice.monoShade else seg.slice.color
                                val wallCol = lerp(baseCol, Color.Black, shade)
                                    .copy(alpha = if (selectedId == null || selectedId == seg.slice.id) 0.92f else 0.35f)
                                val sweep = (seg.sweepDeg * enterSweep).coerceAtLeast(0.1f)
                                drawArc(
                                    color = wallCol,
                                    startAngle = seg.startDeg,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = Offset(baseTopLeft.x + ox, baseTopLeft.y + oy + layerOffsetY),
                                    size = ringSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                )
                            }
                        }
                    }

                    // Top face arcs
                    segments.forEachIndexed { idx, seg ->
                        val liftPx = lifts[idx] * 9.dp.toPx()
                        val ox = cos(seg.midRad).toFloat() * liftPx
                        val oy = sin(seg.midRad).toFloat() * liftPx * (1f - 0.24f * depthFactor)
                        val baseCol = if (isMono) seg.slice.monoShade else seg.slice.color
                        val faceAlpha = when {
                            selectedId == null -> 1f
                            selectedId == seg.slice.id -> 1f
                            else -> 0.36f
                        }
                        val sweep = (seg.sweepDeg * enterSweep).coerceAtLeast(0.1f)
                        drawArc(
                            color = baseCol.copy(alpha = faceAlpha),
                            startAngle = seg.startDeg,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(baseTopLeft.x + ox, baseTopLeft.y + oy),
                            size = ringSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                    }
                }

                // Rolling number readout inside the donut hole
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(bottom = (if (is3D && !palette.isEink) 14.dp else 0.dp))
                ) {
                    Text(
                        text = centerTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.labelSecondary,
                        maxLines = 1
                    )
                    AnimatedContent(
                        targetState = if (hasValidDeviceData) FastTransferEngine.formatBytes(centerValueBytes) else "—",
                        transitionSpec = {
                            if (reducedMotion) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                            else (slideInVertically { it / 2 } + fadeIn(tween(180))) togetherWith
                                (slideOutVertically { -it / 2 } + fadeOut(tween(140)))
                        },
                        label = "rollingStorageNumber"
                    ) { valueText ->
                        Text(
                            text = valueText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.label,
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        text = centerSub,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.labelTertiary,
                        maxLines = 1
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Interactive category legend pills
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rawSlices.forEach { slice ->
                    val isSelected = selectedId == slice.id
                    val dotColor = if (isMono) slice.monoShade else slice.color
                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) dotColor.copy(alpha = 0.20f) else palette.bgPill.copy(alpha = 0.65f),
                        animationSpec = tween(160),
                        label = "chipBg"
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(chipBg)
                            .border(
                                width = if (isSelected) 1.dp else 0.5.dp,
                                color = if (isSelected) dotColor.copy(alpha = 0.7f) else palette.separator,
                                shape = RoundedCornerShape(50)
                            )
                            .clickable {
                                if (isSelected && slice.category != null) {
                                    onOpenCategory(slice.category)
                                } else {
                                    selectedId = if (isSelected) null else slice.id
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${slice.label} · ${FastTransferEngine.formatBytes(slice.bytes)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = palette.label
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Honest capacity summary row separating StatFs free/used vs scanned files
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val footnote = when {
                    breakdown.scanning -> "Scanning shared storage… (${breakdown.fileCount} files)"
                    !hasValidDeviceData -> "Device storage stats unavailable"
                    unindexedBytes > 0L -> "Includes ${FastTransferEngine.formatBytes(unindexedBytes)} system/app data outside shared storage"
                    else -> "${breakdown.fileCount} files indexed in shared storage"
                }
                Text(
                    text = footnote,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.labelSecondary,
                    modifier = Modifier.weight(1f)
                )
                if (hasValidDeviceData) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${FastTransferEngine.formatBytes(freeDeviceBytes)} free",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.accentText
                    )
                }
            }
        }
    }
}

@Composable
private fun ModePill(
    label: String,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    val bg by animateColorAsState(
        targetValue = if (active) palette.accent.copy(alpha = 0.20f) else palette.bgPill.copy(alpha = 0.7f),
        animationSpec = tween(150),
        label = "modePillBg"
    )
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = if (!enabled) palette.labelTertiary else if (active) palette.accentText else palette.labelSecondary,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .border(
                width = 0.7.dp,
                color = if (active && enabled) palette.accent.copy(alpha = 0.55f) else palette.separator,
                shape = RoundedCornerShape(50)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}
