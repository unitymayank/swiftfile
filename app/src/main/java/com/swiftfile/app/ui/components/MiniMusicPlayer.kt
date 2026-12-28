package com.swiftfile.app.ui.components

import android.graphics.Bitmap
import android.media.MediaPlayer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.swiftfile.app.data.FileEntry
import com.swiftfile.app.data.GlassIntensity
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

/**
 * Refined Apple Music-inspired Mini Music Player with expandable Full-Screen mode.
 * Plays audio directly inside SwiftFile with embedded cover art, seek slider, shuffle, and repeat.
 */
@Composable
fun MiniMusicPlayerBar(
    queue: List<FileEntry>,
    currentIndex: Int,
    intensity: GlassIntensity,
    onSelectIndex: (Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalSwiftPalette.current
    val track = queue.getOrNull(currentIndex)

    var expanded by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffle by remember { mutableStateOf(false) }
    var repeatOne by remember { mutableStateOf(false) }
    var positionMs by remember { mutableIntStateOf(0) }
    var durationMs by remember { mutableIntStateOf(1) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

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

    val togglePlay: () -> Unit = {
        val mp = player
        if (mp != null) {
            try {
                if (mp.isPlaying) {
                    mp.pause()
                    isPlaying = false
                } else {
                    mp.start()
                    isPlaying = true
                }
            } catch (_: Exception) {
            }
        }
    }

    DisposableEffect(track?.path) {
        val current = track
        if (current == null) {
            expanded = false
            onDispose { }
        } else {
            val mp = MediaPlayer()
            try {
                mp.setDataSource(current.path)
                mp.setOnPreparedListener {
                    durationMs = it.duration.coerceAtLeast(1)
                    it.start()
                    isPlaying = true
                }
                mp.setOnCompletionListener {
                    if (repeatOne) {
                        try {
                            it.seekTo(0)
                            it.start()
                            positionMs = 0
                            isPlaying = true
                        } catch (_: Exception) {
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
                isPlaying = false
            }
            onDispose {
                try { mp.stop() } catch (_: Exception) {}
                mp.release()
                if (player === mp) player = null
            }
        }
    }

    LaunchedEffect(player, isPlaying) {
        while (player != null && isPlaying) {
            positionMs = try { player?.currentPosition ?: 0 } catch (_: Exception) { 0 }
            delay(250)
        }
    }

    // Floating Liquid Glass Mini Bar
    AnimatedVisibility(
        visible = track != null && !expanded,
        enter = slideInVertically(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(),
        exit = slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { it } + fadeOut(),
        modifier = modifier
    ) {
        if (track == null) return@AnimatedVisibility
        val progress = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        LiquidGlassSurface(
            shape = RoundedCornerShape(20.dp),
            intensity = intensity,
            elevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true }
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(
                                Brush.linearGradient(listOf(palette.pink.copy(alpha = 0.85f), palette.purple.copy(alpha = 0.85f)))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = artwork
                        if (bmp != null) {
                            Image(bmp.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                        } else {
                            Icon(SwiftIcons.Audio, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.name.substringBeforeLast('.'),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatDuration(positionMs)} / ${formatDuration(durationMs)} · Tap to expand",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.labelSecondary,
                            maxLines = 1
                        )
                    }
                    IconButton(
                        onClick = togglePlay,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(palette.accent)
                    ) {
                        Icon(
                            if (isPlaying) SwiftIcons.Pause else SwiftIcons.Play,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        enabled = currentIndex + 1 < queue.size || shuffle,
                        onClick = skipNext,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            SwiftIcons.SkipNext,
                            contentDescription = "Next",
                            tint = if (currentIndex + 1 < queue.size || shuffle) palette.label else palette.labelTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(30.dp)) {
                        Icon(SwiftIcons.Close, contentDescription = "Close", tint = palette.labelSecondary, modifier = Modifier.size(16.dp))
                    }
                }
                // Thin progress hairline along bottom edge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .background(palette.bgPill)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(2.5.dp)
                            .background(palette.accent)
                    )
                }
            }
        }
    }

    // Full-Screen Apple Music-Style Liquid Glass Player
    if (track != null && expanded) {
        val artScale by animateFloatAsState(
            targetValue = if (isPlaying) 1.0f else 0.90f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
            label = "artScale"
        )
        val remainingMs = (durationMs - positionMs).coerceAtLeast(0)
        val folderName = remember(track.path) { File(track.path).parentFile?.name ?: "Storage" }

        Dialog(
            onDismissRequest = { expanded = false },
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
                    // Header bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { expanded = false }) {
                            Icon(SwiftIcons.ChevronDown, contentDescription = "Collapse", tint = palette.label, modifier = Modifier.size(26.dp))
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Now playing", style = MaterialTheme.typography.labelMedium, color = palette.labelSecondary)
                            Text("Track ${currentIndex + 1} of ${queue.size}", style = MaterialTheme.typography.labelSmall, color = palette.labelTertiary)
                        }
                        IconButton(onClick = { expanded = false; onClose() }) {
                            Icon(SwiftIcons.Close, contentDescription = "Stop & close", tint = palette.labelSecondary, modifier = Modifier.size(22.dp))
                        }
                    }

                    Spacer(Modifier.weight(1f))

                    // Large Album Art with Play/Pause breathing scale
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

                    // Track title & subtitle
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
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
                            text = "$folderName · ${track.extension.uppercase(Locale.ROOT)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.labelSecondary
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Scrubbable Slider
                    Slider(
                        value = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
                        onValueChange = { frac ->
                            val target = (frac * durationMs).toInt()
                            positionMs = target
                            try { player?.seekTo(target) } catch (_: Exception) {}
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = palette.label,
                            activeTrackColor = palette.label,
                            inactiveTrackColor = palette.bgPill
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(formatDuration(positionMs), style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
                        Text("-${formatDuration(remainingMs)}", style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
                    }

                    Spacer(Modifier.height(18.dp))

                    // Liquid Glass Transport Controls Capsule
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
                                enabled = currentIndex > 0,
                                onClick = { onSelectIndex((currentIndex - 1).coerceAtLeast(0)) }
                            ) {
                                Icon(
                                    SwiftIcons.SkipPrev,
                                    contentDescription = "Previous",
                                    tint = if (currentIndex > 0) palette.label else palette.labelTertiary,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            IconButton(
                                onClick = togglePlay,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent)
                            ) {
                                Icon(
                                    if (isPlaying) SwiftIcons.Pause else SwiftIcons.Play,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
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
