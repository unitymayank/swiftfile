package com.swiftfile.app.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.swiftfile.app.data.FileEntry
import com.swiftfile.app.data.GlassIntensity
import com.swiftfile.app.ui.icons.SwiftIcons
import com.swiftfile.app.ui.theme.LiquidGlassSurface
import com.swiftfile.app.ui.theme.LocalSwiftPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.nio.charset.Charset
import java.util.Locale

/**
 * Full-screen built-in Image Viewer with pinch-to-zoom, pan, double-tap zoom, and prev/next navigation.
 */
@Composable
fun ImageViewerDialog(
    images: List<FileEntry>,
    startIndex: Int,
    onDismiss: () -> Unit
) {
    var index by remember { mutableIntStateOf(startIndex.coerceIn(0, (images.size - 1).coerceAtLeast(0))) }
    val current = images.getOrNull(index) ?: return
    var bitmap by remember(current.path) { mutableStateOf<Bitmap?>(null) }

    var scale by remember(current.path) { mutableFloatStateOf(1f) }
    var offset by remember(current.path) { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        val next = (scale * zoomChange).coerceIn(1f, 5f)
        scale = next
        offset = if (next > 1f) offset + panChange else Offset.Zero
    }

    LaunchedEffect(current.path) {
        bitmap = withContext(Dispatchers.IO) {
            try {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(current.path, opts)
                var sample = 1
                while (maxOf(opts.outWidth, opts.outHeight) / sample > 2048) sample *= 2
                BitmapFactory.decodeFile(current.path, BitmapFactory.Options().apply { inSampleSize = sample })
            } catch (_: Exception) {
                null
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(current.path) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.5f
                                }
                            }
                        )
                    }
                    .transformable(state = transformState),
                contentAlignment = Alignment.Center
            ) {
                bitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = current.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = offset.x
                                translationY = offset.y
                            }
                    )
                }
            }

            // Top bar
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(SwiftIcons.ChevronLeft, contentDescription = "Close", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(current.name, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${index + 1} of ${images.size}", color = Color.White.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
                }
            }

            // Bottom prev/next controls
            if (images.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    IconButton(
                        enabled = index > 0,
                        onClick = { index-- },
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.16f))
                    ) { Icon(SwiftIcons.SkipPrev, contentDescription = "Previous", tint = Color.White) }
                    IconButton(
                        enabled = index + 1 < images.size,
                        onClick = { index++ },
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.16f))
                    ) { Icon(SwiftIcons.SkipNext, contentDescription = "Next", tint = Color.White) }
                }
            }
        }
    }
}

/**
 * Built-in Text/Code Editor with line numbers, in-file search, charset switcher, and Save.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextEditorSheet(
    entry: FileEntry,
    intensity: GlassIntensity,
    onDismiss: () -> Unit,
    onSaved: (String) -> Unit
) {
    val palette = LocalSwiftPalette.current
    val scope = rememberCoroutineScope()
    val charsets = listOf("UTF-8", "ISO-8859-1", "UTF-16")
    var charsetName by remember { mutableStateOf("UTF-8") }
    var text by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var isLoaded by remember { mutableStateOf(false) }

    LaunchedEffect(entry.path, charsetName) {
        isLoaded = false
        text = withContext(Dispatchers.IO) {
            try {
                val cs = Charset.forName(charsetName)
                val file = File(entry.path)
                val cap = minOf(file.length(), 128L * 1024L).toInt()
                val buf = ByteArray(cap)
                FileInputStream(file).use { input ->
                    var off = 0
                    while (off < cap) {
                        val r = input.read(buf, off, cap - off)
                        if (r <= 0) break
                        off += r
                    }
                    String(buf, 0, off, cs)
                }
            } catch (_: Exception) {
                ""
            }
        }
        isLoaded = true
    }

    val matchCount = remember(text, search) {
        val q = search.trim()
        if (q.isEmpty()) 0 else Regex(Regex.escape(q), RegexOption.IGNORE_CASE).findAll(text).count()
    }
    val lineCount = remember(text) { text.count { it == '\n' } + 1 }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.bgGrouped
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.name, style = MaterialTheme.typography.titleMedium, color = palette.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("$lineCount lines · $charsetName", style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
                }
                TextButton(onClick = {
                    val idx = (charsets.indexOf(charsetName) + 1) % charsets.size
                    charsetName = charsets[idx]
                }) { Text(charsetName, color = palette.accentText) }
                Button(
                    onClick = {
                        scope.launch {
                            val ok = withContext(Dispatchers.IO) {
                                try {
                                    File(entry.path).writeText(text, Charset.forName(charsetName))
                                    true
                                } catch (_: Exception) {
                                    false
                                }
                            }
                            onSaved(if (ok) "Saved ${entry.name}" else "Failed to save")
                            if (ok) onDismiss()
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentFill),
                    modifier = Modifier.height(34.dp)
                ) { Text("Save", style = MaterialTheme.typography.labelMedium) }
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search in file") },
                trailingIcon = {
                    if (search.isNotBlank()) Text("$matchCount", style = MaterialTheme.typography.labelSmall, color = palette.accentText, modifier = Modifier.padding(end = 10.dp))
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            LiquidGlassSurface(
                shape = RoundedCornerShape(14.dp),
                intensity = intensity,
                modifier = Modifier.fillMaxWidth().height(340.dp)
            ) {
                if (isLoaded) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        val nums = remember(lineCount) {
                            (1..minOf(lineCount, 4000)).joinToString("\n")
                        }
                        Text(
                            text = nums,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                            color = palette.labelTertiary,
                            modifier = Modifier.padding(end = 10.dp)
                        )
                        BasicTextField(
                            value = text,
                            onValueChange = { text = it },
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = FontFamily.Monospace,
                                color = palette.label
                            ),
                            cursorBrush = SolidColor(palette.accent),
                            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())
                        )
                    }
                }
            }
        }
    }
}

/**
 * Built-in read-only HEX Viewer with offset column, hex bytes, ASCII preview, and Go-to-Offset.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HexViewerSheet(
    entry: FileEntry,
    intensity: GlassIntensity,
    onDismiss: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    var bytes by remember { mutableStateOf(ByteArray(0)) }
    var jumpInput by remember { mutableStateOf("") }

    LaunchedEffect(entry.path) {
        bytes = withContext(Dispatchers.IO) {
            try {
                val file = File(entry.path)
                val cap = minOf(file.length(), 64L * 1024L).toInt()
                val buf = ByteArray(cap)
                FileInputStream(file).use { input ->
                    var off = 0
                    while (off < cap) {
                        val r = input.read(buf, off, cap - off)
                        if (r <= 0) break
                        off += r
                    }
                }
                buf
            } catch (_: Exception) {
                ByteArray(0)
            }
        }
    }

    val rows = remember(bytes) {
        val rowCount = (bytes.size + 7) / 8
        List(rowCount) { rowIdx ->
            val start = rowIdx * 8
            val end = minOf(start + 8, bytes.size)
            val hex = StringBuilder()
            val ascii = StringBuilder()
            for (i in start until end) {
                val b = bytes[i].toInt() and 0xFF
                hex.append(String.format(Locale.US, "%02X ", b))
                ascii.append(if (b in 32..126) b.toChar() else '.')
            }
            String.format(Locale.US, "%05X  %-24s %s", start, hex.toString(), ascii.toString())
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.bgGrouped
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("HEX · ${entry.name}", style = MaterialTheme.typography.titleMedium, color = palette.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Showing first ${bytes.size} bytes", style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = jumpInput,
                    onValueChange = { jumpInput = it },
                    placeholder = { Text("Go to hex offset (e.g. 1A0)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = {
                    val off = jumpInput.trim().removePrefix("0x").toIntOrNull(16) ?: return@TextButton
                    val rowIdx = (off / 8).coerceIn(0, (rows.size - 1).coerceAtLeast(0))
                    scope.launch { listState.animateScrollToItem(rowIdx) }
                }) { Text("Jump", color = palette.accentText, fontWeight = FontWeight.SemiBold) }
            }
            LiquidGlassSurface(
                shape = RoundedCornerShape(14.dp),
                intensity = intensity,
                modifier = Modifier.fillMaxWidth().height(320.dp)
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().padding(12.dp)
                ) {
                    itemsIndexed(rows) { _, line ->
                        Text(
                            text = line,
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
                            color = palette.label,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
