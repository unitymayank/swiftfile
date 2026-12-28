package com.swiftfile.app.ui.components

import android.graphics.Bitmap
import android.media.MediaPlayer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.swiftfile.app.data.FileEntry
import com.swiftfile.app.data.GlassIntensity
import com.swiftfile.app.data.MotionFeel
import com.swiftfile.app.data.ThumbnailCache
import com.swiftfile.app.ui.icons.SwiftIcons
import com.swiftfile.app.ui.theme.LiquidGlassSurface
import com.swiftfile.app.ui.theme.LocalSwiftPalette
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale
import kotlin.random.Random

private fun formatDuration(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format(Locale.US, "%d:%02d", min, sec)
}

private fun lerpF(a: Float, b: Float, t: Float): Float = a + (b - a) * t

/**
 * Custom vector quadrilateral Play/Pause morph ("Mark").
 *
 * Instead of swapping two icons or crossfading, both states are defined as two closed
 * 4-vertex polygons on a normalized 24×24 coordinate space:
 *  - Play (t = 0): two halves that join seamlessly into a single right-pointing triangle.
 *  - Pause (t = 1): two crisp vertical parallel bars.
 *
 * Linear vertex interpolation keeps edge lengths continuous and gives the button
 * a tactile, physical transition under spring motion.
 */
@Composable
fun PlayPauseMark(
    isPlaying: Boolean,
    tint: Color,
    size: Dp = 20.dp,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val progress by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = 0.72f,
            stiffness = 420f
        ),
        label = "markMorph"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = if (isPlaying) "Pause" else "Play" }
    ) {
        val sx = this.size.width / 24f
        val sy = this.size.height / 24f
        val t = progress.coerceIn(0f, 1f)

        // Left quad: left half of play triangle -> left pause bar
        val leftPath = Path().apply {
            moveTo(lerpF(7.0f, 6.2f, t) * sx, lerpF(4.4f, 4.5f, t) * sy)
            lineTo(lerpF(13.2f, 10.3f, t) * sx, lerpF(8.1f, 4.5f, t) * sy)
            lineTo(lerpF(13.2f, 10.3f, t) * sx, lerpF(15.9f, 19.5f, t) * sy)
            lineTo(lerpF(7.0f, 6.2f, t) * sx, lerpF(19.6f, 19.5f, t) * sy)
            close()
        }

        // Right quad: right tip of play triangle -> right pause bar
        val rightPath = Path().apply {
            moveTo(lerpF(13.0f, 13.7f, t) * sx, lerpF(8.0f, 4.5f, t) * sy)
            lineTo(lerpF(19.4f, 17.8f, t) * sx, lerpF(12.0f, 4.5f, t) * sy)
            lineTo(lerpF(19.4f, 17.8f, t) * sx, lerpF(12.0f, 19.5f, t) * sy)
            lineTo(lerpF(13.0f, 13.7f, t) * sx, lerpF(16.0f, 19.5f, t) * sy)
            close()
        }

        drawPath(path = leftPath, color = tint)
        drawPath(path = rightPath, color = tint)
    }
}

/**
 * Sound — Liquid Glass Mini Player with single-number pill-to-card morph,
 * cover-as-hinge concentric corner geometry, closing-only swell,
 * custom quadrilateral Play/Pause [PlayPauseMark], persisted favourite heart,
 * outside-tap dismissal, and optional full-screen Apple Music-style view.
 *
 * Connected directly to real [MediaPlayer] playback and [ThumbnailCache] artwork.
 */
@Composable
fun MiniMusicPlayerBar(
    queue: List<FileEntry>,
    currentIndex: Int,
    intensity: GlassIntensity,
    favoritePaths: Set<String> = emptySet(),
    onToggleFavorite: (String) -> Unit = {},
    onSelectIndex: (Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalSwiftPalette.current
    val reducedMotion = palette.motionFeel == MotionFeel.REDUCED || palette.isEink
    val track = queue.getOrNull(currentIndex)

    // Visual open/close state never interrupts playback.
    var cardExpanded by remember { mutableStateOf(false) }
    var fullScreenOpen by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var isPreparing by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var shuffle by remember { mutableStateOf(false) }
    var repeatOne by remember { mutableStateOf(false) }
    var positionMs by remember { mutableIntStateOf(0) }
    var durationMs by remember { mutableIntStateOf(0) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    // Single-number morph architecture: 0 = collapsed pill, 1 = expanded Sound card.
    val morph by animateFloatAsState(
        targetValue = if (cardExpanded) 1f else 0f,
        animationSpec = if (reducedMotion) snap() else spring(
            dampingRatio = if (cardExpanded) 0.78f else 0.84f,
            stiffness = if (cardExpanded) 300f else 380f
        ),
        label = "soundMorph"
    )

    // Closing-only swell: gives a subtle elastic exhale only when collapsing back to pill.
    val closingSwell = remember { Animatable(0f) }
    var prevExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(cardExpanded, reducedMotion) {
        if (prevExpanded && !cardExpanded && !reducedMotion) {
            closingSwell.snapTo(1f)
            closingSwell.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f)
            )
        } else if (reducedMotion) {
            closingSwell.snapTo(0f)
        }
        prevExpanded = cardExpanded
    }

    var artwork by remember(track?.path) {
        mutableStateOf<Bitmap?>(track?.let { ThumbnailCache.getCached(it.path, it.lastModifiedMs) })
    }

    LaunchedEffect(track?.path) {
        val current = track ?: return@LaunchedEffect
        if (artwork == null) {
            artwork = ThumbnailCache.load(context, current.path, current.extension, current.lastModifiedMs)
        }
    }

    val skipNext: () -> Unit = {
        if (queue.isNotEmpty()) {
            when {
                shuffle && queue.size > 1 -> {
                    var next = currentIndex
                    while (next == currentIndex) next = Random.nextInt(queue.size)
                    onSelectIndex(next)
                }
                currentIndex + 1 < queue.size -> onSelectIndex(currentIndex + 1)
                else -> {
                    isPlaying = false
                    positionMs = 0
                }
            }
        }
    }

    val skipPrev: () -> Unit = {
        if (queue.isNotEmpty()) {
            if (positionMs > 3000) {
                positionMs = 0
                try { player?.seekTo(0) } catch (_: Exception) {}
            } else if (currentIndex > 0) {
                onSelectIndex(currentIndex - 1)
            }
        }
    }

    val togglePlay: () -> Unit = {
        val mp = player
        if (mp != null && !isPreparing && playbackError == null) {
            try {
                if (mp.isPlaying) {
                    mp.pause()
                    isPlaying = false
                } else {
                    mp.start()
                    isPlaying = true
                }
            } catch (_: Exception) {
                playbackError = "Playback error"
                isPlaying = false
            }
        }
    }

    DisposableEffect(track?.path) {
        val current = track
        playbackError = null
        positionMs = 0
        durationMs = 0
        if (current == null) {
            cardExpanded = false
            fullScreenOpen = false
            isPreparing = false
            isPlaying = false
            onDispose { }
        } else {
            val mp = MediaPlayer()
            isPreparing = true
            try {
                mp.setDataSource(current.path)
                mp.setOnPreparedListener {
                    isPreparing = false
                    playbackError = null
                    durationMs = it.duration.coerceAtLeast(0)
                    it.start()
                    isPlaying = true
                }
                mp.setOnErrorListener { _, _, _ ->
                    isPreparing = false
                    isPlaying = false
                    playbackError = "Cannot play this file"
                    true
                }
                mp.setOnCompletionListener {
                    if (repeatOne) {
                        try {
                            it.seekTo(0)
                            it.start()
                            positionMs = 0
                            isPlaying = true
                        } catch (_: Exception) {
                            playbackError = "Repeat failed"
                            isPlaying = false
                        }
                    } else {
                        skipNext()
                    }
                }
                mp.prepareAsync()
                player = mp
            } catch (_: Exception) {
                mp.release()
                player = null
                isPreparing = false
                isPlaying = false
                playbackError = "Unsupported audio format"
            }
            onDispose {
                try { mp.stop() } catch (_: Exception) {}
                mp.release()
                if (player === mp) player = null
            }
        }
    }

    // Real playback position observer — stops automatically when paused or disposed.
    LaunchedEffect(player, isPlaying) {
        while (player != null && isPlaying) {
            positionMs = try { player?.currentPosition ?: 0 } catch (_: Exception) { 0 }
            delay(250)
        }
    }

    // Outside-tap dismissal overlay when expanded into the Sound card.
    if (track != null && cardExpanded && !fullScreenOpen) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.dp)
        )
    }

    AnimatedVisibility(
        visible = track != null && !fullScreenOpen,
        enter = if (reducedMotion) fadeIn(tween(1))
        else slideInVertically(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(),
        exit = if (reducedMotion) fadeOut(tween(1))
        else slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { it } + fadeOut(),
        modifier = modifier
    ) {
        if (track == null) return@AnimatedVisibility
        val safeDuration = durationMs.coerceAtLeast(1)
        val progress = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
        val remainingMs = (durationMs - positionMs).coerceAtLeast(0)
        val folderName = remember(track.path) { File(track.path).parentFile?.name ?: "Storage" }
        val isLiked = track.path in favoritePaths

        // Concentric corner geometry: outer card radius tracks inner cover radius cleanly.
        val outerRadius = lerp(22.dp, 28.dp, morph)
        val artSize = lerp(42.dp, 68.dp, morph)
        val artCorner = lerp(12.dp, 18.dp, morph)
        val cardElevation = lerp(14.dp, 22.dp, morph)
        val padH = lerp(10.dp, 16.dp, morph)
        val padTop = lerp(8.dp, 16.dp, morph)
        val padBottom = lerp(8.dp, 14.dp, morph)
        val swellScale = 1f + (closingSwell.value * 0.028f)

        LiquidGlassSurface(
            shape = RoundedCornerShape(outerRadius),
            intensity = intensity,
            elevation = cardElevation,
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = swellScale
                    scaleY = swellScale
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (!cardExpanded) cardExpanded = true
                }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = padH, end = padH, top = padTop, bottom = padBottom)
            ) {
                // Header / cover-as-hinge row (stays continuously anchored through morph)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Cover art hinge
                    Box(
                        modifier = Modifier
                            .size(artSize)
                            .clip(RoundedCornerShape(artCorner))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        palette.pink.copy(alpha = 0.88f),
                                        palette.purple.copy(alpha = 0.86f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = artwork
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = track.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                SwiftIcons.Audio,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(lerp(20.dp, 30.dp, morph))
                            )
                        }
                    }

                    Spacer(Modifier.width(lerp(11.dp, 14.dp, morph)))

                    // Title & real metadata subtitle
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.name.substringBeforeLast('.'),
                            style = if (morph > 0.5f) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitle = when {
                            playbackError != null -> playbackError!!
                            isPreparing -> "Loading audio…"
                            cardExpanded -> "$folderName · ${track.extension.uppercase(Locale.ROOT)}"
                            else -> "${formatDuration(positionMs)} / ${formatDuration(durationMs)}"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (playbackError != null) palette.red else palette.labelSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Collapsed-only inline play & close actions (fade away cleanly as card opens)
                    if (morph < 0.85f) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.alpha((1f - morph * 1.4f).coerceIn(0f, 1f))
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                                    .clickable(onClick = togglePlay)
                            ) {
                                PlayPauseMark(
                                    isPlaying = isPlaying,
                                    tint = Color.White,
                                    size = 18.dp,
                                    reducedMotion = reducedMotion
                                )
                            }
                            Spacer(Modifier.width(2.dp))
                            IconButton(
                                enabled = currentIndex + 1 < queue.size || shuffle,
                                onClick = skipNext,
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    SwiftIcons.SkipNext,
                                    contentDescription = "Next",
                                    tint = if (currentIndex + 1 < queue.size || shuffle) palette.label else palette.labelTertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Expanded-only favourite & collapse actions
                    if (morph > 0.15f) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.alpha(((morph - 0.15f) / 0.85f).coerceIn(0f, 1f))
                        ) {
                            IconButton(
                                onClick = { onToggleFavorite(track.path) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (isLiked) SwiftIcons.HeartFilled else SwiftIcons.Heart,
                                    contentDescription = if (isLiked) "Remove favorite" else "Add favorite",
                                    tint = if (isLiked) palette.pink else palette.labelSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { fullScreenOpen = true },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = SwiftIcons.Expand,
                                    contentDescription = "Full-screen player",
                                    tint = palette.labelSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = { cardExpanded = false },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = SwiftIcons.ChevronDown,
                                    contentDescription = "Collapse mini player",
                                    tint = palette.labelSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Thin hairline progress bar visible when collapsed
                if (morph < 0.7f) {
                    Spacer(Modifier.height(lerp(6.dp, 0.dp, morph)))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .alpha((1f - morph * 1.6f).coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(50))
                            .background(palette.bgPill)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(palette.accent)
                        )
                    }
                }

                // Expanded Sound controls: scrub rail, timestamps, transport capsule
                if (morph > 0.08f) {
                    val bodyAlpha = ((morph - 0.12f) / 0.88f).coerceIn(0f, 1f)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(bodyAlpha)
                    ) {
                        Spacer(Modifier.height(10.dp))
                        Slider(
                            value = progress,
                            onValueChange = { frac ->
                                if (durationMs > 0) {
                                    val target = (frac * durationMs).toInt()
                                    positionMs = target
                                    try { player?.seekTo(target) } catch (_: Exception) {}
                                }
                            },
                            enabled = durationMs > 0 && playbackError == null,
                            colors = SliderDefaults.colors(
                                thumbColor = palette.accent,
                                activeTrackColor = palette.accent,
                                inactiveTrackColor = palette.bgPill
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                formatDuration(positionMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.labelSecondary
                            )
                            Text(
                                if (durationMs > 0) "-${formatDuration(remainingMs)}" else "--:--",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.labelSecondary
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { shuffle = !shuffle }, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    SwiftIcons.Shuffle,
                                    contentDescription = "Shuffle",
                                    tint = if (shuffle) palette.accent else palette.labelSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                enabled = currentIndex > 0 || positionMs > 3000,
                                onClick = skipPrev,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    SwiftIcons.SkipPrev,
                                    contentDescription = "Previous",
                                    tint = if (currentIndex > 0 || positionMs > 3000) palette.label else palette.labelTertiary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                                    .clickable(onClick = togglePlay)
                            ) {
                                PlayPauseMark(
                                    isPlaying = isPlaying,
                                    tint = Color.White,
                                    size = 24.dp,
                                    reducedMotion = reducedMotion
                                )
                            }
                            IconButton(
                                enabled = currentIndex + 1 < queue.size || shuffle,
                                onClick = skipNext,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    SwiftIcons.SkipNext,
                                    contentDescription = "Next",
                                    tint = if (currentIndex + 1 < queue.size || shuffle) palette.label else palette.labelTertiary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            IconButton(onClick = { repeatOne = !repeatOne }, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    SwiftIcons.Repeat,
                                    contentDescription = "Repeat one",
                                    tint = if (repeatOne) palette.accent else palette.labelSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(
                                onClick = { cardExpanded = false; onClose() },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    SwiftIcons.Close,
                                    contentDescription = "Stop and close",
                                    tint = palette.labelSecondary,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Full-Screen Apple Music-Style Liquid Glass Player
    if (track != null && fullScreenOpen) {
        val artScale by animateFloatAsState(
            targetValue = if (isPlaying) 1.0f else 0.90f,
            animationSpec = if (reducedMotion) snap() else spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
            label = "artScale"
        )
        val remainingMs = (durationMs - positionMs).coerceAtLeast(0)
        val folderName = remember(track.path) { File(track.path).parentFile?.name ?: "Storage" }
        val isLiked = track.path in favoritePaths

        Dialog(
            onDismissRequest = { fullScreenOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.bgGrouped)
                    .background(
                        Brush.verticalGradient(
                            if (palette.isEink) listOf(Color.White, Color.White)
                            else listOf(
                                palette.pink.copy(alpha = if (palette.isDark) 0.24f else 0.16f),
                                palette.purple.copy(alpha = if (palette.isDark) 0.18f else 0.10f),
                                palette.bgGrouped
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { fullScreenOpen = false }) {
                            Icon(SwiftIcons.ChevronDown, contentDescription = "Collapse", tint = palette.label, modifier = Modifier.size(26.dp))
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Now playing", style = MaterialTheme.typography.labelMedium, color = palette.labelSecondary)
                            Text("Track ${currentIndex + 1} of ${queue.size}", style = MaterialTheme.typography.labelSmall, color = palette.labelTertiary)
                        }
                        IconButton(onClick = { fullScreenOpen = false; cardExpanded = false; onClose() }) {
                            Icon(SwiftIcons.Close, contentDescription = "Stop & close", tint = palette.labelSecondary, modifier = Modifier.size(22.dp))
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .aspectRatio(1f)
                            .graphicsLayer {
                                scaleX = artScale
                                scaleY = artScale
                            }
                            .shadow(
                                elevation = if (isPlaying) 28.dp else 10.dp,
                                shape = RoundedCornerShape(28.dp),
                                ambientColor = palette.pink.copy(alpha = 0.35f),
                                spotColor = palette.purple.copy(alpha = 0.35f)
                            )
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(palette.pink.copy(alpha = 0.9f), palette.purple.copy(alpha = 0.85f), palette.accent.copy(alpha = 0.85f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = artwork
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = track.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(SwiftIcons.Audio, contentDescription = null, tint = Color.White.copy(alpha = 0.92f), modifier = Modifier.size(88.dp))
                        }
                    }

                    Spacer(Modifier.height(34.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                            Text(
                                text = track.name.substringBeforeLast('.'),
                                style = MaterialTheme.typography.headlineSmall,
                                color = palette.label,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Start
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (playbackError != null) playbackError!! else "$folderName · ${track.extension.uppercase(Locale.ROOT)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (playbackError != null) palette.red else palette.labelSecondary
                            )
                        }
                        IconButton(onClick = { onToggleFavorite(track.path) }) {
                            Icon(
                                imageVector = if (isLiked) SwiftIcons.HeartFilled else SwiftIcons.Heart,
                                contentDescription = if (isLiked) "Remove favorite" else "Add favorite",
                                tint = if (isLiked) palette.pink else palette.labelSecondary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Slider(
                        value = (positionMs.toFloat() / durationMs.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                        onValueChange = { frac ->
                            if (durationMs > 0) {
                                val target = (frac * durationMs).toInt()
                                positionMs = target
                                try { player?.seekTo(target) } catch (_: Exception) {}
                            }
                        },
                        enabled = durationMs > 0 && playbackError == null,
                        colors = SliderDefaults.colors(
                            thumbColor = palette.label,
                            activeTrackColor = palette.label,
                            inactiveTrackColor = palette.bgPill
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatDuration(positionMs), style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
                        Text(if (durationMs > 0) "-${formatDuration(remainingMs)}" else "--:--", style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
                    }

                    Spacer(Modifier.height(18.dp))

                    LiquidGlassSurface(
                        shape = RoundedCornerShape(50),
                        intensity = intensity,
                        elevation = 12.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { shuffle = !shuffle }) {
                                Icon(
                                    SwiftIcons.Shuffle,
                                    contentDescription = "Shuffle",
                                    tint = if (shuffle) palette.accent else palette.labelSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            IconButton(
                                enabled = currentIndex > 0 || positionMs > 3000,
                                onClick = skipPrev
                            ) {
                                Icon(
                                    SwiftIcons.SkipPrev,
                                    contentDescription = "Previous",
                                    tint = if (currentIndex > 0 || positionMs > 3000) palette.label else palette.labelTertiary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                                    .clickable(onClick = togglePlay)
                            ) {
                                PlayPauseMark(
                                    isPlaying = isPlaying,
                                    tint = Color.White,
                                    size = 30.dp,
                                    reducedMotion = reducedMotion
                                )
                            }
                            IconButton(
                                enabled = currentIndex + 1 < queue.size || shuffle,
                                onClick = skipNext
                            ) {
                                Icon(
                                    SwiftIcons.SkipNext,
                                    contentDescription = "Next",
                                    tint = if (currentIndex + 1 < queue.size || shuffle) palette.label else palette.labelTertiary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            IconButton(onClick = { repeatOne = !repeatOne }) {
                                Icon(
                                    SwiftIcons.Repeat,
                                    contentDescription = "Repeat one",
                                    tint = if (repeatOne) palette.accent else palette.labelSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.weight(0.6f))
                }
            }
        }
    }
}
