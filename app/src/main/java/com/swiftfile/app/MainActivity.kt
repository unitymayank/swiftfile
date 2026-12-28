package com.swiftfile.app

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.webkit.MimeTypeMap
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.swiftfile.app.data.AppTab
import com.swiftfile.app.data.ClipboardMode
import com.swiftfile.app.data.EntryMeta
import com.swiftfile.app.data.FastTransferEngine
import com.swiftfile.app.data.FileCategory
import com.swiftfile.app.data.FileEntry
import com.swiftfile.app.data.SortOrder
import com.swiftfile.app.data.StorageBreakdown
import com.swiftfile.app.data.StorageSnapshot
import com.swiftfile.app.data.ThumbnailCache
import com.swiftfile.app.data.TransferProgress
import com.swiftfile.app.ui.icons.SwiftIcons
import com.swiftfile.app.ui.theme.LocalSwiftPalette
import com.swiftfile.app.ui.theme.SwiftFileTheme
import com.swiftfile.app.ui.theme.SwiftPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
        val rootPath = Environment.getExternalStorageDirectory().absolutePath

        setContent {
            SwiftFileTheme {
                SwiftFileApp(initialPath = rootPath)
            }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_RUNNING_LOW) {
            ThumbnailCache.clear()
        }
    }
}

private val ARCHIVE_EXTS = setOf("zip", "rar", "7z", "tar", "gz", "bz2")
private val MIME_FALLBACKS = mapOf(
    "apk" to "application/vnd.android.package-archive",
    "md" to "text/markdown",
    "json" to "application/json",
    "xml" to "text/xml",
    "csv" to "text/csv",
    "mkv" to "video/x-matroska",
    "flac" to "audio/flac",
    "opus" to "audio/opus",
    "7z" to "application/x-7z-compressed",
    "rar" to "application/vnd.rar"
)

private fun hasStorageAccess(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else {
        val read = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        val write = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        } else true
        read && write
    }
}

private fun mimeFor(ext: String): String =
    MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
        ?: MIME_FALLBACKS[ext]
        ?: "*/*"

private suspend fun resolveUri(context: Context, path: String): Uri = withContext(Dispatchers.IO) {
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(path))
}

private fun openFileWithSystem(context: Context, entry: FileEntry, onError: (String) -> Unit) {
    kotlinx.coroutines.MainScope().launch {
        try {
            val uri = resolveUri(context, entry.path)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeFor(entry.extension))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, entry.name).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            onError("No app can open ${entry.name}")
        } catch (_: IllegalArgumentException) {
            onError("Cannot access this file location")
        } catch (_: SecurityException) {
            onError("Permission denied to open file")
        }
    }
}

private fun shareEntries(context: Context, paths: List<String>, onError: (String) -> Unit) {
    kotlinx.coroutines.MainScope().launch {
        val files = paths.map { File(it) }.filter { it.isFile }
        if (files.isEmpty()) {
            onError("Select files to share (folders aren't supported)")
            return@launch
        }
        try {
            val uris = ArrayList<Uri>(files.size)
            for (f in files) uris.add(resolveUri(context, f.absolutePath))

            val intent = if (uris.size == 1) {
                val ext = files.first().extension.lowercase(Locale.ROOT)
                Intent(Intent.ACTION_SEND).apply {
                    type = mimeFor(ext)
                    putExtra(Intent.EXTRA_STREAM, uris.first())
                    clipData = ClipData.newRawUri("file", uris.first())
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } else {
                Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = "*/*"
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                    val clip = ClipData.newRawUri("files", uris.first())
                    for (i in 1 until uris.size) clip.addItem(ClipData.Item(uris[i]))
                    clipData = clip
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
            val chooser = Intent.createChooser(intent, "Share").apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
            onError("Could not share selected files")
        }
    }
}

private data class FileVisual(val icon: ImageVector, val tint: Color, val bg: Color)

private fun fileVisualFor(entry: FileEntry, p: SwiftPalette): FileVisual {
    return when {
        entry.isDirectory -> FileVisual(SwiftIcons.FolderFilled, p.accent, p.accent.copy(alpha = 0.13f))
        entry.extension in FileCategory.IMAGE_EXTS -> FileVisual(SwiftIcons.Image, p.green, p.green.copy(alpha = 0.13f))
        entry.extension in FileCategory.VIDEO_EXTS -> FileVisual(SwiftIcons.Video, p.purple, p.purple.copy(alpha = 0.13f))
        entry.extension in FileCategory.AUDIO_EXTS -> FileVisual(SwiftIcons.Audio, p.pink, p.pink.copy(alpha = 0.13f))
        entry.extension in ARCHIVE_EXTS -> FileVisual(SwiftIcons.Archive, p.orange, p.orange.copy(alpha = 0.14f))
        entry.extension == "apk" -> FileVisual(SwiftIcons.PackageApk, p.teal, p.teal.copy(alpha = 0.14f))
        entry.extension in FileCategory.DOC_EXTS -> FileVisual(SwiftIcons.Document, p.accent, p.accent.copy(alpha = 0.12f))
        else -> FileVisual(SwiftIcons.Document, p.gray, p.gray.copy(alpha = 0.14f))
    }
}

private fun formatShortDate(ms: Long): String {
    if (ms <= 0L) return ""
    val fmt = SimpleDateFormat("d MMM", Locale.US)
    return fmt.format(Date(ms))
}

private fun formatFullDate(ms: Long): String {
    if (ms <= 0L) return "Unknown"
    val fmt = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.US)
    return fmt.format(Date(ms))
}

private fun recentGroupLabel(ms: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = ms }
    val sameYear = now.get(Calendar.YEAR) == target.get(Calendar.YEAR)
    val dayDiff = if (sameYear) now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR) else 999
    return when {
        dayDiff <= 0 -> "Today"
        dayDiff == 1 -> "Yesterday"
        dayDiff in 2..7 -> "This Week"
        else -> "Earlier"
    }
}

private data class QuickLocation(val label: String, val path: String, val icon: ImageVector, val color: Color)

private val CardShape16 = RoundedCornerShape(16.dp)
private val TileShape14 = RoundedCornerShape(14.dp)
private val PillShape = RoundedCornerShape(50)
private val QuickSpring = spring<Float>(dampingRatio = 0.82f, stiffness = Spring.StiffnessMedium)
private val GentleSpring = spring<Float>(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun SwiftFileApp(initialPath: String) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val palette = LocalSwiftPalette.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var hasAccess by remember { mutableStateOf(hasStorageAccess(context)) }
    val legacyPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { hasAccess = hasStorageAccess(context) }

    var resumedOnce by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasAccess = hasStorageAccess(context)
                if (resumedOnce) refreshTick++
                resumedOnce = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (!hasAccess) {
        StoragePermissionScreen(
            onGrantClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    try {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                        )
                    } catch (_: Exception) {
                        try {
                            context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                        } catch (_: Exception) {
                            Toast.makeText(context, "Enable All Files Access in Settings", Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    legacyPermLauncher.launch(
                        arrayOf(
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE
                        )
                    )
                }
            }
        )
        return
    }

    var activeTab by rememberSaveable { mutableStateOf(AppTab.BROWSE) }
    var currentPath by rememberSaveable { mutableStateOf(initialPath) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sortOrder by rememberSaveable { mutableStateOf(SortOrder.NAME) }
    var sortAscending by rememberSaveable { mutableStateOf(true) }
    var selectedCategory by rememberSaveable { mutableStateOf(FileCategory.ALL) }
    var showHidden by rememberSaveable { mutableStateOf(false) }
    var isGridView by rememberSaveable { mutableStateOf(false) }

    var entries by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var searchResults by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var recentFiles by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var storageBreakdown by remember { mutableStateOf(StorageBreakdown(scanning = true)) }

    var selectedPaths by rememberSaveable { mutableStateOf(ArrayList<String>()) }
    var clipboardPaths by rememberSaveable { mutableStateOf(ArrayList<String>()) }
    var clipboardMode by rememberSaveable { mutableStateOf(ClipboardMode.COPY) }

    var transfer by remember { mutableStateOf(TransferProgress()) }
    var transferJob by remember { mutableStateOf<Job?>(null) }

    var isDirLoading by remember { mutableStateOf(true) }
    var isSearchLoading by remember { mutableStateOf(false) }
    var isRecentsLoading by remember { mutableStateOf(true) }

    // Sheets & Dialogs
    var showOptionsSheet by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var infoEntry by remember { mutableStateOf<FileEntry?>(null) }
    var infoMeta by remember { mutableStateOf(EntryMeta()) }

    val selectedSet = remember(selectedPaths) { selectedPaths.toSet() }
    val isAtRoot = currentPath == initialPath
    val parentPath = remember(currentPath) { File(currentPath).parent }
    val folderTitle = remember(currentPath, initialPath) {
        if (currentPath == initialPath) "Files" else File(currentPath).name.ifEmpty { "Storage" }
    }

    val quickLocations = remember(initialPath, palette) {
        listOf(
            QuickLocation("Downloads", "$initialPath/Download", SwiftIcons.Download, palette.accent),
            QuickLocation("Camera", "$initialPath/DCIM", SwiftIcons.Image, palette.green),
            QuickLocation("Pictures", "$initialPath/Pictures", SwiftIcons.Image, palette.purple),
            QuickLocation("Documents", "$initialPath/Documents", SwiftIcons.Document, palette.orange),
            QuickLocation("Music", "$initialPath/Music", SwiftIcons.Audio, palette.pink),
            QuickLocation("Movies", "$initialPath/Movies", SwiftIcons.Video, palette.teal)
        ).filter { File(it.path).exists() }
    }

    val breadcrumbs = remember(currentPath, initialPath) {
        buildList {
            add("Storage" to initialPath)
            if (currentPath.startsWith(initialPath) && currentPath != initialPath) {
                val rel = currentPath.removePrefix(initialPath).trimStart(File.separatorChar)
                var acc = initialPath
                for (segment in rel.split(File.separatorChar)) {
                    if (segment.isEmpty()) continue
                    acc = "$acc${File.separator}$segment"
                    add(segment to acc)
                }
            }
        }
    }

    // Load current directory
    LaunchedEffect(currentPath, sortOrder, sortAscending, showHidden, refreshTick) {
        isDirLoading = true
        try {
            entries = FastTransferEngine.listDirectory(currentPath, sortOrder, showHidden, sortAscending)
        } finally {
            isDirLoading = false
        }
    }

    // Debounced streaming recursive search
    LaunchedEffect(currentPath, showHidden, refreshTick) {
        snapshotFlow { searchQuery.trim() }
            .debounce(120)
            .distinctUntilChanged()
            .collectLatest { q ->
                if (q.isEmpty()) {
                    searchResults = emptyList()
                    isSearchLoading = false
                } else {
                    isSearchLoading = true
                    try {
                        FastTransferEngine.fastSearch(currentPath, q, showHidden).collect { batch ->
                            searchResults = batch
                        }
                    } finally {
                        isSearchLoading = false
                    }
                }
            }
    }

    // Load Recents when tab is opened
    LaunchedEffect(activeTab, refreshTick) {
        if (activeTab == AppTab.RECENTS) {
            isRecentsLoading = true
            try {
                recentFiles = FastTransferEngine.listRecentFiles(initialPath, limit = 80)
            } finally {
                isRecentsLoading = false
            }
        }
    }

    // Stream Storage breakdown when tab is opened
    LaunchedEffect(activeTab, refreshTick) {
        if (activeTab == AppTab.STORAGE) {
            FastTransferEngine.scanStorageBreakdown(initialPath).collect { bd ->
                storageBreakdown = bd
            }
        }
    }

    // Load metadata for Info sheet
    LaunchedEffect(infoEntry) {
        val target = infoEntry
        if (target != null) {
            infoMeta = FastTransferEngine.readEntryMeta(target.path)
        }
    }

    val visibleEntries = remember(entries, searchResults, searchQuery, selectedCategory) {
        val base = if (searchQuery.isBlank()) entries else searchResults
        if (selectedCategory == FileCategory.ALL) base else base.filter { selectedCategory.matches(it) }
    }

    val toggleSelect: (String) -> Unit = { path ->
        selectedPaths = if (path in selectedSet) {
            ArrayList(selectedPaths.filter { it != path })
        } else {
            ArrayList(selectedPaths + path)
        }
    }

    BackHandler(enabled = selectedPaths.isNotEmpty() || (activeTab == AppTab.BROWSE && !isAtRoot && parentPath != null) || activeTab != AppTab.BROWSE) {
        when {
            selectedPaths.isNotEmpty() -> selectedPaths = ArrayList()
            activeTab == AppTab.BROWSE && !isAtRoot && parentPath != null -> {
                currentPath = parentPath
                selectedCategory = FileCategory.ALL
                searchQuery = ""
            }
            activeTab != AppTab.BROWSE -> activeTab = AppTab.BROWSE
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgGrouped)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 860.dp)
                .align(Alignment.TopCenter)
        ) {
            // Live Transfer Banner
            AnimatedVisibility(
                visible = transfer.active,
                enter = fadeIn(GentleSpring) + expandVertically(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)),
                exit = fadeOut(QuickSpring) + shrinkVertically(spring(stiffness = Spring.StiffnessMedium))
            ) {
                Surface(
                    shape = CardShape16,
                    color = palette.bgCard,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (transfer.isMove) SwiftIcons.Move else SwiftIcons.Copy,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${if (transfer.isMove) "Moving" else "Copying"} ${transfer.fileName} (${transfer.filesDone}/${transfer.totalFiles})",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (transfer.bytesPerSecond > 0L) {
                                Text(
                                    text = "${FastTransferEngine.formatBytes(transfer.bytesPerSecond)}/s",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.accentText
                                )
                                Spacer(Modifier.width(10.dp))
                            }
                            Text(
                                text = "Stop",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.red,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        transferJob?.cancel()
                                        transfer = TransferProgress()
                                        refreshTick++
                                    }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { transfer.fraction },
                            color = palette.accent,
                            trackColor = palette.bgPill,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(PillShape)
                        )
                    }
                }
            }

            // Tab content with smooth Apple-like crossfade
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    fadeIn(tween(200)) togetherWith fadeOut(tween(160))
                },
                label = "tabTransition",
                modifier = Modifier.weight(1f)
            ) { tab ->
                when (tab) {
                    AppTab.BROWSE -> BrowseScreen(
                        folderTitle = folderTitle,
                        isAtRoot = isAtRoot,
                        breadcrumbs = breadcrumbs,
                        currentPath = currentPath,
                        searchQuery = searchQuery,
                        onSearchChange = { searchQuery = it },
                        selectedCategory = selectedCategory,
                        onCategorySelect = { selectedCategory = it },
                        quickLocations = quickLocations,
                        entries = visibleEntries,
                        selectedSet = selectedSet,
                        isGridView = isGridView,
                        isLoading = isDirLoading || isSearchLoading,
                        hasFloatingBar = selectedPaths.isNotEmpty() || clipboardPaths.isNotEmpty(),
                        onNavigateUp = {
                            if (parentPath != null) {
                                currentPath = parentPath
                                selectedCategory = FileCategory.ALL
                                searchQuery = ""
                            }
                        },
                        onNavigateTo = { path ->
                            currentPath = path
                            selectedCategory = FileCategory.ALL
                            searchQuery = ""
                            selectedPaths = ArrayList()
                        },
                        onToggleGrid = { isGridView = !isGridView },
                        onNewFolder = { showNewFolderDialog = true },
                        onOpenOptions = { showOptionsSheet = true },
                        onCancelSelection = { selectedPaths = ArrayList() },
                        onSelectAll = {
                            selectedPaths = if (selectedPaths.size == visibleEntries.size) {
                                ArrayList()
                            } else {
                                ArrayList(visibleEntries.map { it.path })
                            }
                        },
                        onEntryClick = { entry ->
                            if (selectedSet.isNotEmpty()) {
                                toggleSelect(entry.path)
                            } else if (entry.isDirectory) {
                                currentPath = entry.path
                                searchQuery = ""
                                selectedCategory = FileCategory.ALL
                            } else {
                                openFileWithSystem(context, entry) { msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onEntryLongClick = { entry ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            toggleSelect(entry.path)
                        }
                    )

                    AppTab.RECENTS -> RecentsScreen(
                        files = recentFiles,
                        isLoading = isRecentsLoading,
                        selectedSet = selectedSet,
                        onRefresh = { refreshTick++ },
                        onEntryClick = { entry ->
                            if (selectedSet.isNotEmpty()) toggleSelect(entry.path)
                            else openFileWithSystem(context, entry) { msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        },
                        onEntryLongClick = { entry ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            toggleSelect(entry.path)
                        }
                    )

                    AppTab.STORAGE -> StorageScreen(
                        breakdown = storageBreakdown,
                        onRefresh = { refreshTick++ },
                        onOpenCategory = { cat ->
                            currentPath = initialPath
                            selectedCategory = cat
                            searchQuery = ""
                            activeTab = AppTab.BROWSE
                        }
                    )
                }
            }
        }

        // Floating functional bottom layer: Selection / Clipboard Pill + Apple Tab Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Contextual floating action bar (Selection OR Clipboard)
            val showSelectionBar = selectedPaths.isNotEmpty()
            val showClipboardBar = !showSelectionBar && clipboardPaths.isNotEmpty() && !transfer.active

            AnimatedVisibility(
                visible = showSelectionBar || showClipboardBar,
                enter = slideInVertically(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)) { it / 2 } + fadeIn(tween(180)),
                exit = slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { it / 2 } + fadeOut(tween(140))
            ) {
                Surface(
                    shape = PillShape,
                    color = palette.tabBarSurface,
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .border(0.75.dp, palette.tabBarBorder, PillShape)
                ) {
                    if (showSelectionBar) {
                        Row(
                            modifier = Modifier
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            ActionPillItem(SwiftIcons.Copy, "Copy", palette.label) {
                                clipboardPaths = ArrayList(selectedPaths)
                                clipboardMode = ClipboardMode.COPY
                                selectedPaths = ArrayList()
                            }
                            ActionPillItem(SwiftIcons.Move, "Move", palette.label) {
                                clipboardPaths = ArrayList(selectedPaths)
                                clipboardMode = ClipboardMode.MOVE
                                selectedPaths = ArrayList()
                            }
                            ActionPillItem(SwiftIcons.Share, "Share", palette.label) {
                                val paths = selectedPaths.toList()
                                shareEntries(context, paths) { msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            }
                            if (selectedPaths.size == 1) {
                                val single = visibleEntries.firstOrNull { it.path == selectedPaths.first() }
                                    ?: recentFiles.firstOrNull { it.path == selectedPaths.first() }
                                ActionPillItem(SwiftIcons.Info, "Info", palette.label) {
                                    if (single != null) infoEntry = single
                                }
                                ActionPillItem(SwiftIcons.Edit, "Rename", palette.label) {
                                    showRenameDialog = true
                                }
                            }
                            ActionPillItem(SwiftIcons.Trash, "Delete", palette.red) {
                                showDeleteConfirm = true
                            }
                        }
                    } else if (showClipboardBar) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${clipboardPaths.size} ${if (clipboardMode == ClipboardMode.MOVE) "to move" else "copied"}",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.label
                            )
                            Button(
                                onClick = {
                                    if (transfer.active) return@Button
                                    val itemsToTransfer = clipboardPaths.toList()
                                    val isMove = clipboardMode == ClipboardMode.MOVE
                                    clipboardPaths = ArrayList()
                                    activeTab = AppTab.BROWSE
                                    transferJob = scope.launch {
                                        var lastFailed = 0
                                        var lastErr: String? = null
                                        try {
                                            FastTransferEngine.transferBatch(
                                                sourcePaths = itemsToTransfer,
                                                targetDirPath = currentPath,
                                                move = isMove
                                            ).collect { p ->
                                                transfer = p
                                                lastFailed = p.failedCount
                                                lastErr = p.lastError
                                            }
                                            val msg = if (lastFailed > 0) {
                                                lastErr ?: "$lastFailed item(s) failed"
                                            } else {
                                                if (isMove) "Moved successfully" else "Copied successfully"
                                            }
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        } catch (_: Exception) {
                                            // Cancelled
                                        } finally {
                                            transfer = TransferProgress()
                                            refreshTick++
                                        }
                                    }
                                },
                                shape = PillShape,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentFill),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(SwiftIcons.Paste, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Paste here", style = MaterialTheme.typography.labelMedium)
                            }
                            IconButton(
                                onClick = { clipboardPaths = ArrayList() },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    SwiftIcons.Close,
                                    contentDescription = "Clear clipboard",
                                    tint = palette.labelSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Floating Apple-style 3-tab pill navigation bar
            Surface(
                shape = PillShape,
                color = palette.tabBarSurface,
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .border(0.75.dp, palette.tabBarBorder, PillShape)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AppTab.entries.forEach { tab ->
                        val isSelected = tab == activeTab
                        val icon = when (tab) {
                            AppTab.RECENTS -> SwiftIcons.Clock
                            AppTab.BROWSE -> if (isSelected) SwiftIcons.FolderFilled else SwiftIcons.FolderOutline
                            AppTab.STORAGE -> SwiftIcons.Storage
                        }
                        val fg by animateColorAsState(
                            targetValue = if (isSelected) palette.accent else palette.labelSecondary,
                            animationSpec = tween(180),
                            label = "tabTint"
                        )
                        val bg by animateColorAsState(
                            targetValue = if (isSelected) palette.tabActiveBg else Color.Transparent,
                            animationSpec = tween(180),
                            label = "tabBg"
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(PillShape)
                                .background(bg)
                                .semantics {
                                    this.selected = isSelected
                                    contentDescription = tab.label
                                }
                                .clickable(role = Role.Tab) {
                                    activeTab = tab
                                    selectedPaths = ArrayList()
                                }
                                .padding(vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(21.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = fg,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }

    // Sort & View Bottom Sheet
    if (showOptionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showOptionsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.bgGrouped
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "View Options",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.label
                )

                // View mode segmented card
                Surface(shape = CardShape16, color = palette.bgCard) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SheetSegment("List", SwiftIcons.ListView, !isGridView, Modifier.weight(1f)) {
                            isGridView = false
                        }
                        SheetSegment("Grid", SwiftIcons.GridView, isGridView, Modifier.weight(1f)) {
                            isGridView = true
                        }
                    }
                }

                // Sort options grouped card
                Text(
                    text = "SORT BY",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.labelSecondary,
                    modifier = Modifier.padding(start = 12.dp)
                )
                Surface(shape = CardShape16, color = palette.bgCard) {
                    Column {
                        SortOrder.entries.forEachIndexed { idx, order ->
                            val isCurrent = sortOrder == order
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isCurrent) sortAscending = !sortAscending
                                        else {
                                            sortOrder = order
                                            sortAscending = (order == SortOrder.NAME)
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = order.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.label,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isCurrent) {
                                    Text(
                                        text = if (sortAscending) "Asc ↑" else "Desc ↓",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.accentText
                                    )
                                }
                            }
                            if (idx < SortOrder.entries.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = palette.separator,
                                    modifier = Modifier.padding(start = 16.dp)
                                )
                            }
                        }
                    }
                }

                // Show Hidden + Refresh
                Surface(shape = CardShape16, color = palette.bgCard) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showHidden = !showHidden }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Show hidden files",
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.label,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(
                                checked = showHidden,
                                onCheckedChange = { showHidden = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = palette.green)
                            )
                        }
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = palette.separator,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    refreshTick++
                                    showOptionsSheet = false
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(SwiftIcons.Refresh, contentDescription = null, tint = palette.accent, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(12.dp))
                            Text("Refresh folder", style = MaterialTheme.typography.bodyLarge, color = palette.accentText)
                        }
                    }
                }
            }
        }
    }

    // File Info / Properties Bottom Sheet
    infoEntry?.let { entry ->
        ModalBottomSheet(
            onDismissRequest = { infoEntry = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = palette.bgGrouped
        ) {
            FileInfoSheetContent(
                entry = entry,
                meta = infoMeta,
                onCopyPath = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("path", entry.path))
                    Toast.makeText(context, "Path copied", Toast.LENGTH_SHORT).show()
                },
                onOpen = {
                    infoEntry = null
                    if (entry.isDirectory) {
                        currentPath = entry.path
                        activeTab = AppTab.BROWSE
                    } else {
                        openFileWithSystem(context, entry) { msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onShare = {
                    infoEntry = null
                    shareEntries(context, listOf(entry.path)) { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onRename = {
                    infoEntry = null
                    selectedPaths = arrayListOf(entry.path)
                    showRenameDialog = true
                },
                onDelete = {
                    infoEntry = null
                    selectedPaths = arrayListOf(entry.path)
                    showDeleteConfirm = true
                }
            )
        }
    }

    if (showNewFolderDialog) {
        TextInputDialog(
            title = "New folder",
            initialText = "",
            selectStem = false,
            confirmLabel = "Create",
            placeholder = "Folder name",
            onDismiss = { showNewFolderDialog = false },
            onConfirm = { name ->
                showNewFolderDialog = false
                scope.launch {
                    val ok = FastTransferEngine.createFolder(currentPath, name)
                    if (!ok) Toast.makeText(context, "Could not create folder", Toast.LENGTH_SHORT).show()
                    refreshTick++
                }
            }
        )
    }

    if (showRenameDialog && selectedPaths.size == 1) {
        val targetPath = selectedPaths.first()
        val currentName = remember(targetPath) { File(targetPath).name }
        TextInputDialog(
            title = "Rename",
            initialText = currentName,
            selectStem = true,
            confirmLabel = "Save",
            placeholder = "New name",
            onDismiss = { showRenameDialog = false },
            onConfirm = { newName ->
                showRenameDialog = false
                scope.launch {
                    val ok = FastTransferEngine.renameEntry(targetPath, newName)
                    if (!ok) Toast.makeText(context, "Could not rename item", Toast.LENGTH_SHORT).show()
                    selectedPaths = ArrayList()
                    refreshTick++
                }
            }
        )
    }

    if (showDeleteConfirm && selectedPaths.isNotEmpty()) {
        val singleName = if (selectedPaths.size == 1) File(selectedPaths.first()).name else null
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = palette.bgElevated,
            title = {
                Text(
                    if (singleName != null) "Delete \"$singleName\"?" else "Delete ${selectedPaths.size} items?",
                    color = palette.label
                )
            },
            text = { Text("This action cannot be undone.", color = palette.labelSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    val toDelete = selectedPaths.toList()
                    showDeleteConfirm = false
                    selectedPaths = ArrayList()
                    scope.launch {
                        var failed = 0
                        toDelete.forEach { if (!FastTransferEngine.deleteEntry(File(it))) failed++ }
                        if (failed > 0) Toast.makeText(context, "$failed item(s) could not be deleted", Toast.LENGTH_SHORT).show()
                        refreshTick++
                    }
                }) { Text("Delete", color = palette.red, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel", color = palette.accentText) }
            }
        )
    }
}

@Composable
private fun BrowseScreen(
    folderTitle: String,
    isAtRoot: Boolean,
    breadcrumbs: List<Pair<String, String>>,
    currentPath: String,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: FileCategory,
    onCategorySelect: (FileCategory) -> Unit,
    quickLocations: List<QuickLocation>,
    entries: List<FileEntry>,
    selectedSet: Set<String>,
    isGridView: Boolean,
    isLoading: Boolean,
    hasFloatingBar: Boolean,
    onNavigateUp: () -> Unit,
    onNavigateTo: (String) -> Unit,
    onToggleGrid: () -> Unit,
    onNewFolder: () -> Unit,
    onOpenOptions: () -> Unit,
    onCancelSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onEntryClick: (FileEntry) -> Unit,
    onEntryLongClick: (FileEntry) -> Unit
) {
    val palette = LocalSwiftPalette.current
    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    val crumbScroll = rememberScrollState()
    val bottomClearance = if (hasFloatingBar) 168.dp else 104.dp

    LaunchedEffect(breadcrumbs.size) {
        crumbScroll.animateScrollTo(crumbScroll.maxValue)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Apple Files Large Navigation Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isAtRoot && selectedSet.isEmpty()) {
                IconButton(onClick = onNavigateUp, modifier = Modifier.size(40.dp)) {
                    Icon(SwiftIcons.ChevronLeft, contentDescription = "Back", tint = palette.accent)
                }
            }
            Text(
                text = if (selectedSet.isEmpty()) folderTitle else "${selectedSet.size} selected",
                style = MaterialTheme.typography.displaySmall,
                color = palette.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = if (!isAtRoot && selectedSet.isEmpty()) 0.dp else 4.dp)
            )
            if (selectedSet.isNotEmpty()) {
                TextButton(onClick = onSelectAll) {
                    Text(
                        if (selectedSet.size == entries.size && entries.isNotEmpty()) "None" else "All",
                        color = palette.accentText
                    )
                }
                TextButton(onClick = onCancelSelection) {
                    Text("Done", color = palette.accentText, fontWeight = FontWeight.SemiBold)
                }
            } else {
                IconButton(onClick = onNewFolder) {
                    Icon(SwiftIcons.PlusFolder, contentDescription = "New folder", tint = palette.accent, modifier = Modifier.size(22.dp))
                }
                IconButton(onClick = onToggleGrid) {
                    Icon(
                        if (isGridView) SwiftIcons.ListView else SwiftIcons.GridView,
                        contentDescription = if (isGridView) "List view" else "Grid view",
                        tint = palette.accent,
                        modifier = Modifier.size(21.dp)
                    )
                }
                IconButton(onClick = onOpenOptions) {
                    Icon(SwiftIcons.MoreHoriz, contentDescription = "View options", tint = palette.accent, modifier = Modifier.size(23.dp))
                }
            }
        }

        // Breadcrumb trail (when inside a subfolder)
        AnimatedVisibility(visible = !isAtRoot) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(crumbScroll)
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                breadcrumbs.forEachIndexed { idx, (label, path) ->
                    val current = path == currentPath
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (current) palette.label else palette.accentText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = !current) { onNavigateTo(path) }
                            .padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                    if (idx < breadcrumbs.lastIndex) {
                        Icon(
                            SwiftIcons.ChevronRight,
                            contentDescription = null,
                            tint = palette.labelTertiary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Apple-style rounded pill Search Field
        AppleSearchBar(
            query = searchQuery,
            onQueryChange = onSearchChange,
            placeholder = if (isAtRoot) "Search all files" else "Search in $folderTitle",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        // Category pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FileCategory.entries.forEach { cat ->
                val active = cat == selectedCategory
                val bg by animateColorAsState(if (active) palette.accent else palette.bgCard, tween(160), label = "catBg")
                val fg by animateColorAsState(if (active) Color.White else palette.label, tween(160), label = "catFg")
                Box(
                    modifier = Modifier
                        .clip(PillShape)
                        .background(bg)
                        .clickable(role = Role.Tab) { onCategorySelect(cat) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(cat.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = fg)
                }
            }
        }

        // Reserved thin loading indicator
        Box(modifier = Modifier.fillMaxWidth().height(2.dp)) {
            if (isLoading) {
                LinearProgressIndicator(
                    color = palette.accent,
                    trackColor = Color.Transparent,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Content area (List ↔ Grid smooth crossfade)
        AnimatedContent(
            targetState = isGridView,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
            label = "viewModeTransition",
            modifier = Modifier.weight(1f)
        ) { grid ->
            if (!isLoading && entries.isEmpty()) {
                EmptyStateView(
                    icon = if (searchQuery.isNotBlank()) SwiftIcons.Search else SwiftIcons.FolderOutline,
                    title = when {
                        searchQuery.isNotBlank() -> "No Results"
                        selectedCategory != FileCategory.ALL -> "No ${selectedCategory.label}"
                        else -> "Empty Folder"
                    },
                    subtitle = when {
                        searchQuery.isNotBlank() -> "Try another file name or clear your search."
                        selectedCategory != FileCategory.ALL -> "No ${selectedCategory.label.lowercase()} found in this location."
                        else -> "Tap + to create a folder or paste items here."
                    }
                )
            } else if (grid) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Adaptive(minSize = 104.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomClearance),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (isAtRoot && searchQuery.isBlank() && selectedCategory == FileCategory.ALL && quickLocations.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "quick_locs_grid") {
                            QuickLocationsGrid(quickLocations, onNavigateTo)
                        }
                    }
                    gridItems(
                        items = entries,
                        key = { it.path },
                        contentType = { if (it.isDirectory) 0 else 1 }
                    ) { entry ->
                        FileGridTile(
                            entry = entry,
                            selected = entry.path in selectedSet,
                            selectionMode = selectedSet.isNotEmpty(),
                            modifier = Modifier.animateItem(),
                            onClick = { onEntryClick(entry) },
                            onLongClick = { onEntryLongClick(entry) }
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomClearance),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (isAtRoot && searchQuery.isBlank() && selectedCategory == FileCategory.ALL && quickLocations.isNotEmpty()) {
                        item(key = "quick_locs_list", contentType = 99) {
                            QuickLocationsGrid(quickLocations, onNavigateTo)
                            Spacer(Modifier.height(16.dp))
                            Text(
                                text = "ALL FILES",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.labelSecondary,
                                modifier = Modifier.padding(start = 12.dp, bottom = 6.dp)
                            )
                        }
                    }
                    itemsIndexed(
                        items = entries,
                        key = { _, it -> it.path },
                        contentType = { _, it -> if (it.isDirectory) 0 else 1 }
                    ) { index, entry ->
                        val isFirst = index == 0
                        val isLast = index == entries.lastIndex
                        val shape = when {
                            isFirst && isLast -> CardShape16
                            isFirst -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                            isLast -> RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                            else -> RoundedCornerShape(0.dp)
                        }
                        FileListRow(
                            entry = entry,
                            shape = shape,
                            showDivider = !isLast,
                            selected = entry.path in selectedSet,
                            selectionMode = selectedSet.isNotEmpty(),
                            modifier = Modifier.animateItem(),
                            onClick = { onEntryClick(entry) },
                            onLongClick = { onEntryLongClick(entry) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickLocationsGrid(
    locations: List<QuickLocation>,
    onSelect: (String) -> Unit
) {
    val palette = LocalSwiftPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "FAVORITES",
            style = MaterialTheme.typography.labelSmall,
            color = palette.labelSecondary,
            modifier = Modifier.padding(start = 12.dp)
        )
        locations.chunked(2).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { loc ->
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, QuickSpring, label = "locScale")
                    Surface(
                        shape = CardShape16,
                        color = palette.bgCard,
                        modifier = Modifier
                            .weight(1f)
                            .graphicsLayer { scaleX = scale; scaleY = scale }
                            .clickable(interactionSource = interaction, indication = null) { onSelect(loc.path) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(loc.color.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(loc.icon, contentDescription = null, tint = loc.color, modifier = Modifier.size(19.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = loc.label,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RecentsScreen(
    files: List<FileEntry>,
    isLoading: Boolean,
    selectedSet: Set<String>,
    onRefresh: () -> Unit,
    onEntryClick: (FileEntry) -> Unit,
    onEntryLongClick: (FileEntry) -> Unit
) {
    val palette = LocalSwiftPalette.current
    val grouped = remember(files) { files.groupBy { recentGroupLabel(it.lastModifiedMs) } }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recents",
                style = MaterialTheme.typography.displaySmall,
                color = palette.label,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onRefresh) {
                Icon(SwiftIcons.Refresh, contentDescription = "Refresh recents", tint = palette.accent, modifier = Modifier.size(21.dp))
            }
        }

        if (isLoading && files.isEmpty()) {
            LinearProgressIndicator(color = palette.accent, modifier = Modifier.fillMaxWidth().height(2.dp))
        }

        if (!isLoading && files.isEmpty()) {
            EmptyStateView(
                icon = SwiftIcons.Clock,
                title = "No Recent Files",
                subtitle = "Files you download, capture, or save will appear here."
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                grouped.forEach { (header, groupItems) ->
                    item(key = "hdr_$header", contentType = 99) {
                        Text(
                            text = header.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.labelSecondary,
                            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp)
                        )
                    }
                    itemsIndexed(
                        items = groupItems,
                        key = { _, it -> "rec_${it.path}" },
                        contentType = { _, _ -> 1 }
                    ) { idx, entry ->
                        val isFirst = idx == 0
                        val isLast = idx == groupItems.lastIndex
                        val shape = when {
                            isFirst && isLast -> CardShape16
                            isFirst -> RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                            isLast -> RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)
                            else -> RoundedCornerShape(0.dp)
                        }
                        FileListRow(
                            entry = entry,
                            shape = shape,
                            showDivider = !isLast,
                            selected = entry.path in selectedSet,
                            selectionMode = selectedSet.isNotEmpty(),
                            onClick = { onEntryClick(entry) },
                            onLongClick = { onEntryLongClick(entry) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StorageScreen(
    breakdown: StorageBreakdown,
    onRefresh: () -> Unit,
    onOpenCategory: (FileCategory) -> Unit
) {
    val palette = LocalSwiftPalette.current
    val total = breakdown.snapshot.totalBytes.coerceAtLeast(1L)
    val used = breakdown.snapshot.usedBytes
    val free = breakdown.snapshot.freeBytes

    val rows = remember(breakdown, palette) {
        listOf(
            Triple(FileCategory.IMAGES, breakdown.imagesBytes, palette.green),
            Triple(FileCategory.VIDEO, breakdown.videoBytes, palette.purple),
            Triple(FileCategory.AUDIO, breakdown.audioBytes, palette.pink),
            Triple(FileCategory.DOCS, breakdown.docsBytes, palette.accent),
            Triple(FileCategory.APKS, breakdown.apksBytes, palette.teal)
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Storage",
                    style = MaterialTheme.typography.displaySmall,
                    color = palette.label,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRefresh) {
                    Icon(SwiftIcons.Refresh, contentDescription = "Rescan storage", tint = palette.accent, modifier = Modifier.size(21.dp))
                }
            }
        }

        // Apple-style segmented Storage Overview Card
        item(key = "overview") {
            Surface(shape = CardShape16, color = palette.bgCard, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("On My Device", style = MaterialTheme.typography.titleMedium, color = palette.label)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${FastTransferEngine.formatBytes(used)} of ${FastTransferEngine.formatBytes(total)} used",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.labelSecondary
                            )
                        }
                        Text(
                            text = "${FastTransferEngine.formatBytes(free)} free",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.accentText
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Multi-segment animated storage bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(18.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(palette.bgPill),
                        horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                    ) {
                        rows.forEach { (_, bytes, color) ->
                            val frac = (bytes.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
                            if (frac > 0.008f) {
                                Box(
                                    modifier = Modifier
                                        .weight(frac)
                                        .fillMaxHeight()
                                        .background(color)
                                )
                            }
                        }
                        val otherFrac = (breakdown.otherBytes.toDouble() / total.toDouble()).toFloat().coerceIn(0f, 1f)
                        if (otherFrac > 0.008f) {
                            Box(
                                modifier = Modifier
                                    .weight(otherFrac)
                                    .fillMaxHeight()
                                    .background(palette.gray)
                            )
                        }
                        val freeFrac = (free.toDouble() / total.toDouble()).toFloat().coerceIn(0.01f, 1f)
                        Spacer(modifier = Modifier.weight(freeFrac))
                    }

                    if (breakdown.scanning) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Scanning files… (${breakdown.fileCount} indexed)",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.labelSecondary
                        )
                    } else {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "${breakdown.fileCount} files scanned in shared storage",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.labelSecondary
                        )
                    }
                }
            }
        }

        // Category breakdown grouped list
        item(key = "categories_card") {
            Column {
                Text(
                    text = "CATEGORIES",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.labelSecondary,
                    modifier = Modifier.padding(start = 12.dp, bottom = 6.dp)
                )
                Surface(shape = CardShape16, color = palette.bgCard, modifier = Modifier.fillMaxWidth()) {
                    Column {
                        rows.forEachIndexed { idx, (cat, bytes, color) ->
                            val icon = when (cat) {
                                FileCategory.IMAGES -> SwiftIcons.Image
                                FileCategory.VIDEO -> SwiftIcons.Video
                                FileCategory.AUDIO -> SwiftIcons.Audio
                                FileCategory.DOCS -> SwiftIcons.Document
                                FileCategory.APKS -> SwiftIcons.PackageApk
                                FileCategory.ALL -> SwiftIcons.FolderFilled
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenCategory(cat) }
                                    .padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(color.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                                }
                                Spacer(Modifier.width(14.dp))
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.label,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = FastTransferEngine.formatBytes(bytes),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = palette.labelSecondary
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(SwiftIcons.ChevronRight, contentDescription = null, tint = palette.labelTertiary, modifier = Modifier.size(16.dp))
                            }
                            if (idx < rows.lastIndex) {
                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = palette.separator,
                                    modifier = Modifier.padding(start = 66.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileListRow(
    entry: FileEntry,
    shape: RoundedCornerShape,
    showDivider: Boolean,
    selected: Boolean,
    selectionMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.985f else 1f, QuickSpring, label = "rowScale")
    val rowBg = if (selected) palette.accent.copy(alpha = 0.11f) else palette.bgCard
    val visual = remember(entry.isDirectory, entry.extension, palette) { fileVisualFor(entry, palette) }

    Surface(
        shape = shape,
        color = rowBg,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FileThumbnailOrIcon(entry = entry, visual = visual, size = 44.dp, corner = 11.dp)

                Spacer(Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        color = palette.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    val metaText = remember(entry.sizeBytes, entry.lastModifiedMs, entry.isDirectory) {
                        val date = formatShortDate(entry.lastModifiedMs)
                        if (entry.isDirectory) date.ifEmpty { "Folder" }
                        else "${FastTransferEngine.formatBytes(entry.sizeBytes)}  ·  $date"
                    }
                    Text(
                        text = metaText,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.labelSecondary,
                        maxLines = 1
                    )
                }

                Spacer(Modifier.width(8.dp))

                if (selectionMode) {
                    Icon(
                        imageVector = if (selected) SwiftIcons.CheckCircle else SwiftIcons.CircleOutline,
                        contentDescription = if (selected) "Selected" else "Not selected",
                        tint = if (selected) palette.accent else palette.labelTertiary,
                        modifier = Modifier.size(24.dp)
                    )
                } else if (entry.isDirectory) {
                    Icon(
                        imageVector = SwiftIcons.ChevronRight,
                        contentDescription = null,
                        tint = palette.labelTertiary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            if (showDivider) {
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = palette.separator,
                    modifier = Modifier.padding(start = 72.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileGridTile(
    entry: FileEntry,
    selected: Boolean,
    selectionMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, QuickSpring, label = "tileScale")
    val visual = remember(entry.isDirectory, entry.extension, palette) { fileVisualFor(entry, palette) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(TileShape14)
            .background(if (selected) palette.accent.copy(alpha = 0.12f) else Color.Transparent)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(TileShape14)
                .background(palette.bgCard),
            contentAlignment = Alignment.Center
        ) {
            FileThumbnailOrIcon(entry = entry, visual = visual, size = 74.dp, corner = 14.dp, fillGrid = true)
            if (selectionMode) {
                Icon(
                    imageVector = if (selected) SwiftIcons.CheckCircle else SwiftIcons.CircleOutline,
                    contentDescription = null,
                    tint = if (selected) palette.accent else Color.White,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(22.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = entry.name,
            style = MaterialTheme.typography.labelMedium,
            color = palette.label,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FileThumbnailOrIcon(
    entry: FileEntry,
    visual: FileVisual,
    size: Dp,
    corner: Dp,
    fillGrid: Boolean = false
) {
    val canThumb = !entry.isDirectory && ThumbnailCache.supports(entry.extension)
    var bitmap by remember(entry.path, entry.lastModifiedMs) {
        mutableStateOf<Bitmap?>(if (canThumb) ThumbnailCache.getCached(entry.path, entry.lastModifiedMs) else null)
    }

    LaunchedEffect(entry.path, entry.lastModifiedMs, canThumb) {
        if (canThumb && bitmap == null) {
            bitmap = ThumbnailCache.load(entry.path, entry.extension, entry.lastModifiedMs)
        }
    }

    val shape = RoundedCornerShape(corner)
    Box(
        modifier = (if (fillGrid) Modifier.fillMaxSize() else Modifier.size(size))
            .clip(shape)
            .background(if (bitmap != null) Color.Transparent else visual.bg),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(targetState = bitmap, animationSpec = tween(180), label = "thumbFade") { bmp ->
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = entry.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = null,
                    tint = visual.tint,
                    modifier = Modifier.size(if (fillGrid) 38.dp else 24.dp)
                )
            }
        }
    }
}

@Composable
private fun AppleSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalSwiftPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(palette.bgPill)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = SwiftIcons.Search,
            contentDescription = null,
            tint = palette.labelSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(placeholder, style = MaterialTheme.typography.bodyLarge, color = palette.labelSecondary)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.label),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    SwiftIcons.Close,
                    contentDescription = "Clear search",
                    tint = palette.labelSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ActionPillItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
    }
}

@Composable
private fun SheetSegment(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) palette.accent else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) Color.White else palette.label, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else palette.label
        )
    }
}

@Composable
private fun FileInfoSheetContent(
    entry: FileEntry,
    meta: EntryMeta,
    onCopyPath: () -> Unit,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    val visual = remember(entry.isDirectory, entry.extension, palette) { fileVisualFor(entry, palette) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FileThumbnailOrIcon(entry = entry, visual = visual, size = 68.dp, corner = 18.dp)
        Spacer(Modifier.height(12.dp))
        Text(
            text = entry.name,
            style = MaterialTheme.typography.titleMedium,
            color = palette.label,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(16.dp))

        // Quick action row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            InfoQuickAction(if (entry.isDirectory) "Open" else "Open", SwiftIcons.FolderOutline, palette.accent, Modifier.weight(1f), onOpen)
            if (!entry.isDirectory) {
                InfoQuickAction("Share", SwiftIcons.Share, palette.accent, Modifier.weight(1f), onShare)
            }
            InfoQuickAction("Rename", SwiftIcons.Edit, palette.accent, Modifier.weight(1f), onRename)
            InfoQuickAction("Delete", SwiftIcons.Trash, palette.red, Modifier.weight(1f), onDelete)
        }

        Spacer(Modifier.height(16.dp))

        Surface(shape = CardShape16, color = palette.bgCard, modifier = Modifier.fillMaxWidth()) {
            Column {
                InfoRow("Type", if (entry.isDirectory) "Folder" else entry.extension.uppercase(Locale.ROOT).ifEmpty { "File" })
                HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 16.dp))
                InfoRow(
                    if (entry.isDirectory) "Items" else "Size",
                    if (entry.isDirectory) (if (meta.childCount >= 0) "${meta.childCount} items" else "—")
                    else FastTransferEngine.formatBytes(entry.sizeBytes)
                )
                HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 16.dp))
                InfoRow("Modified", formatFullDate(entry.lastModifiedMs))
                HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 16.dp))
                InfoRow(
                    "Access",
                    buildString {
                        append(if (meta.readable) "Read" else "No read")
                        if (meta.writable) append(" · Write")
                    }
                )
                HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onCopyPath)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Path", style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
                        Text(entry.path, style = MaterialTheme.typography.bodyMedium, color = palette.label, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Copy", style = MaterialTheme.typography.labelLarge, color = palette.accentText)
                }
            }
        }
    }
}

@Composable
private fun InfoQuickAction(
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.bgCard,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 11.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = tint)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val palette = LocalSwiftPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = palette.label)
    }
}

@Composable
private fun EmptyStateView(icon: ImageVector, title: String, subtitle: String) {
    val palette = LocalSwiftPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(palette.bgPill),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = palette.labelSecondary, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = palette.label)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary, textAlign = TextAlign.Center)
    }
}

@Composable
private fun StoragePermissionScreen(onGrantClick: () -> Unit) {
    val palette = LocalSwiftPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bgGrouped)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = palette.bgCard,
            modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(SwiftIcons.FolderFilled, contentDescription = null, tint = palette.accent, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(18.dp))
                Text("Welcome to SwiftFile", style = MaterialTheme.typography.headlineSmall, color = palette.label, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text(
                    "Grant storage access to browse, preview, search, and transfer files at full native speed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.labelSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onGrantClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentFill),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Allow File Access", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun TextInputDialog(
    title: String,
    initialText: String,
    selectStem: Boolean,
    confirmLabel: String,
    placeholder: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val palette = LocalSwiftPalette.current
    val focusRequester = remember { FocusRequester() }
    val initRange = remember(initialText, selectStem) {
        if (selectStem && initialText.isNotEmpty()) {
            val dot = initialText.lastIndexOf('.')
            val end = if (dot > 0) dot else initialText.length
            TextRange(0, end)
        } else {
            TextRange(initialText.length)
        }
    }
    var value by remember { mutableStateOf(TextFieldValue(initialText, initRange)) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.bgElevated,
        title = { Text(title, color = palette.label) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                placeholder = { Text(placeholder) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (value.text.isNotBlank()) onConfirm(value.text.trim())
                }),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        },
        confirmButton = {
            TextButton(
                enabled = value.text.isNotBlank(),
                onClick = { onConfirm(value.text.trim()) }
            ) {
                Text(confirmLabel, color = palette.accentText, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = palette.labelSecondary)
            }
        }
    )
}
