package com.swiftfile.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.swiftfile.app.data.ArchiveCreateFormat
import com.swiftfile.app.data.ArchiveEngine
import com.swiftfile.app.data.ArchiveEntryInfo
import com.swiftfile.app.data.FastTransferEngine
import com.swiftfile.app.data.FileEntry
import com.swiftfile.app.data.GlassIntensity
import com.swiftfile.app.ui.icons.SwiftIcons
import com.swiftfile.app.ui.theme.LiquidGlassSurface
import com.swiftfile.app.ui.theme.LocalSwiftPalette
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateArchiveSheet(
    sourcePaths: List<String>,
    outputDir: String,
    intensity: GlassIntensity,
    onDismiss: () -> Unit,
    onResult: (String) -> Unit
) {
    val palette = LocalSwiftPalette.current
    val scope = rememberCoroutineScope()
    val defaultName = remember(sourcePaths) {
        if (sourcePaths.size == 1) File(sourcePaths.first()).nameWithoutExtension.ifEmpty { "archive" }
        else "archive"
    }
    var name by remember { mutableStateOf(defaultName) }
    var format by remember { mutableStateOf(ArchiveCreateFormat.ZIP) }
    var level by remember { mutableIntStateOf(6) }
    var splitMb by remember { mutableLongStateOf(0L) }
    var separatePerFile by remember { mutableStateOf(false) }
    var testAfter by remember { mutableStateOf(true) }
    var deleteSource by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = { if (!busy) onDismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.bgGrouped
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Create Archive (${sourcePaths.size})", style = MaterialTheme.typography.headlineSmall, color = palette.label)

            if (!separatePerFile) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Archive name") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Format selector
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ArchiveCreateFormat.entries.forEach { fmt ->
                    val active = fmt == format
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) palette.accent else palette.bgPill)
                            .clickable { format = fmt }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(fmt.label, style = MaterialTheme.typography.labelMedium, color = if (active) Color.White else palette.label)
                    }
                }
            }

            // Compression level
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Level", style = MaterialTheme.typography.labelMedium, color = palette.labelSecondary, modifier = Modifier.width(44.dp))
                listOf(0 to "Store", 3 to "Fast", 6 to "Normal", 9 to "Max").forEach { (lv, lbl) ->
                    val active = level == lv
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) palette.accent else palette.bgPill)
                            .clickable { level = lv }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else palette.label) }
                }
            }

            // Split volumes
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Split", style = MaterialTheme.typography.labelMedium, color = palette.labelSecondary, modifier = Modifier.width(44.dp))
                listOf(0L to "Off", 10L to "10 MB", 50L to "50 MB", 100L to "100 MB").forEach { (mb, lbl) ->
                    val active = splitMb == mb
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) palette.accent else palette.bgPill)
                            .clickable { splitMb = mb }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (active) Color.White else palette.label) }
                }
            }

            LiquidGlassSurface(shape = RoundedCornerShape(palette.cardRadius), intensity = intensity) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)) {
                    MiniToggle("Separate archive per file", separatePerFile) { separatePerFile = it }
                    MiniToggle("Test archive after creating", testAfter) { testAfter = it }
                    MiniToggle("Delete source files after", deleteSource) { deleteSource = it }
                }
            }

            if (busy) LinearProgressIndicator(color = palette.accent, modifier = Modifier.fillMaxWidth())

            Button(
                enabled = !busy,
                onClick = {
                    busy = true
                    scope.launch {
                        val res = ArchiveEngine.createArchive(
                            sourcePaths = sourcePaths,
                            outputDir = outputDir,
                            archiveName = name,
                            format = format,
                            compressionLevel = level,
                            splitBytes = splitMb * 1024L * 1024L,
                            separatePerFile = separatePerFile,
                            testAfterCreate = testAfter,
                            deleteSourceAfter = deleteSource
                        )
                        busy = false
                        onResult(res.getOrElse { it.message ?: "Archive creation failed" })
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentFill),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Create Archive") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveBrowserSheet(
    archive: FileEntry,
    currentDir: String,
    cacheDir: File,
    intensity: GlassIntensity,
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit,
    onExtracted: () -> Unit,
    onOpenExtractedFile: (File) -> Unit
) {
    val palette = LocalSwiftPalette.current
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf<List<ArchiveEntryInfo>>(emptyList()) }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var loading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var comment by remember { mutableStateOf("") }
    var statusText by remember { mutableStateOf<String?>(null) }

    val loadArchive: () -> Unit = {
        loading = true
        scope.launch {
            val res = ArchiveEngine.listEntries(archive.path)
            res.onSuccess { entries = it; errorMsg = null }
                .onFailure { errorMsg = it.message ?: "Cannot open archive" }
            comment = ArchiveEngine.readComment(archive.path)
            loading = false
        }
    }

    LaunchedEffect(archive.path) { loadArchive() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = palette.bgGrouped
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(archive.name, style = MaterialTheme.typography.titleMedium, color = palette.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        statusText ?: if (loading) "Reading archive…" else "${entries.size} entries · ${FastTransferEngine.formatBytes(archive.sizeBytes)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.labelSecondary
                    )
                }
                TextButton(onClick = {
                    scope.launch {
                        val r = ArchiveEngine.testIntegrity(archive.path)
                        statusText = r.getOrElse { it.message ?: "Test failed" }
                    }
                }) { Text("Test", color = palette.accentText) }
            }

            if (comment.isNotBlank()) {
                Text("Comment: $comment", style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
            }

            if (ArchiveEngine.isSupportedArchive(archive.path)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            scope.launch {
                                val r = ArchiveEngine.extract(archive.path, currentDir, if (selected.isEmpty()) null else selected)
                                onMessage(r.fold({ "Extracted $it file(s)" }, { it.message ?: "Extract failed" }))
                                onExtracted()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accentFill),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) { Text(if (selected.isEmpty()) "Extract Here" else "Extract (${selected.size})", style = MaterialTheme.typography.labelMedium) }

                    Button(
                        onClick = {
                            val folder = File(currentDir, archive.name.substringBeforeLast('.')).absolutePath
                            scope.launch {
                                val r = ArchiveEngine.extract(archive.path, folder, null)
                                onMessage(r.fold({ "Extracted $it file(s) to folder" }, { it.message ?: "Extract failed" }))
                                onExtracted()
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.bgElevated, contentColor = palette.label),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) { Text("To Folder", style = MaterialTheme.typography.labelMedium) }
                }
            }

            if (loading) {
                LinearProgressIndicator(color = palette.accent, modifier = Modifier.fillMaxWidth())
            } else if (errorMsg != null) {
                LiquidGlassSurface(shape = RoundedCornerShape(palette.cardRadius), intensity = intensity) {
                    Text(errorMsg!!, style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary, modifier = Modifier.padding(16.dp))
                }
            } else {
                LazyColumn(modifier = Modifier.height(290.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    lazyItems(entries, key = { it.name }) { item ->
                        val isSel = item.name in selected
                        LiquidGlassSurface(
                            shape = RoundedCornerShape(12.dp),
                            intensity = intensity,
                            accentTint = if (isSel) palette.accent else null,
                            modifier = Modifier.clickable {
                                if (item.isDirectory) return@clickable
                                if (selected.isNotEmpty()) {
                                    selected = if (isSel) selected - item.name else selected + item.name
                                } else {
                                    scope.launch {
                                        val r = ArchiveEngine.extractEntryToCache(archive.path, item.name, cacheDir)
                                        r.onSuccess { onOpenExtractedFile(it) }
                                            .onFailure { onMessage(it.message ?: "Cannot open entry") }
                                    }
                                }
                            }
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (item.isDirectory) SwiftIcons.FolderFilled else SwiftIcons.Document,
                                    contentDescription = null,
                                    tint = if (item.isDirectory) palette.folderTint else palette.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.displayName, style = MaterialTheme.typography.bodyMedium, color = palette.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        if (item.isDirectory) "Folder" else "${FastTransferEngine.formatBytes(item.sizeBytes)} → ${FastTransferEngine.formatBytes(item.compressedSizeBytes)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.labelSecondary
                                    )
                                }
                                if (!item.isDirectory) {
                                    IconButton(onClick = {
                                        selected = if (isSel) selected - item.name else selected + item.name
                                    }, modifier = Modifier.size(28.dp)) {
                                        Icon(
                                            if (isSel) SwiftIcons.CheckCircle else SwiftIcons.CircleOutline,
                                            contentDescription = "Select",
                                            tint = if (isSel) palette.accent else palette.labelTertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val palette = LocalSwiftPalette.current
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = palette.label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = palette.accent))
    }
}
