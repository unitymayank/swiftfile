package com.swiftfile.app.ui.components

import android.media.MediaPlayer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.swiftfile.app.data.FileEntry
import com.swiftfile.app.data.GlassIntensity
import com.swiftfile.app.ui.icons.SwiftIcons
import com.swiftfile.app.ui.theme.LiquidGlassSurface
import com.swiftfile.app.ui.theme.LocalSwiftPalette
import kotlinx.coroutines.delay
import java.util.Locale

private fun formatDuration(ms: Int): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format(Locale.US, "%d:%02d", min, sec)
}

/**
 * Built-in Mini Music Player powered by Android MediaPlayer.
 * Plays audio directly inside SwiftFile without redirecting to any external app.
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
    val palette = LocalSwiftPalette.current
    val track = queue.getOrNull(currentIndex)

    var isPlaying by remember { mutableStateOf(false) }
    var positionMs by remember { mutableIntStateOf(0) }
    var durationMs by remember { mutableIntStateOf(1) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(track?.path) {
        val current = track
        if (current == null) {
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
                    if (currentIndex + 1 < queue.size) {
                        onSelectIndex(currentIndex + 1)
                    } else {
                        isPlaying = false
                        positionMs = 0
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
                try {
                    mp.stop()
                } catch (_: Exception) {
                }
                mp.release()
                if (player === mp) player = null
            }
        }
    }

    LaunchedEffect(player, isPlaying) {
        while (player != null && isPlaying) {
            positionMs = try {
                player?.currentPosition ?: 0
            } catch (_: Exception) {
                0
            }
            delay(250)
        }
    }

    AnimatedVisibility(
        visible = track != null,
        enter = slideInVertically(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(),
        exit = slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { it } + fadeOut(),
        modifier = modifier
    ) {
        if (track == null) return@AnimatedVisibility
        LiquidGlassSurface(
            shape = RoundedCornerShape(22.dp),
            intensity = intensity,
            elevation = 14.dp,
            accentTint = palette.pink,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(palette.pink.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(SwiftIcons.Audio, contentDescription = null, tint = palette.pink, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(10.dp))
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
                            text = "${formatDuration(positionMs)} / ${formatDuration(durationMs)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.labelSecondary
                        )
                    }
                    IconButton(
                        enabled = currentIndex > 0,
                        onClick = { onSelectIndex((currentIndex - 1).coerceAtLeast(0)) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            SwiftIcons.SkipPrev,
                            contentDescription = "Previous",
                            tint = if (currentIndex > 0) palette.label else palette.labelTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            val mp = player ?: return@IconButton
                            if (mp.isPlaying) {
                                mp.pause()
                                isPlaying = false
                            } else {
                                mp.start()
                                isPlaying = true
                            }
                        },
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
                        enabled = currentIndex + 1 < queue.size,
                        onClick = { onSelectIndex((currentIndex + 1).coerceAtMost(queue.lastIndex)) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            SwiftIcons.SkipNext,
                            contentDescription = "Next",
                            tint = if (currentIndex + 1 < queue.size) palette.label else palette.labelTertiary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(30.dp)) {
                        Icon(SwiftIcons.Close, contentDescription = "Close player", tint = palette.labelSecondary, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(2.dp))
                Slider(
                    value = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
                    onValueChange = { frac ->
                        val target = (frac * durationMs).toInt()
                        positionMs = target
                        try {
                            player?.seekTo(target)
                        } catch (_: Exception) {
                        }
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = palette.accent,
                        activeTrackColor = palette.accent,
                        inactiveTrackColor = palette.bgPill
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                )
            }
        }
    }
}
