package com.swiftfile.app

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.KeyEvent
import android.view.WindowManager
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
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.swiftfile.app.data.AdvancedTools
import com.swiftfile.app.data.ApkInfo
import com.swiftfile.app.data.AppPreferences
import com.swiftfile.app.data.AppSettings
import com.swiftfile.app.data.AppTab
import com.swiftfile.app.data.ArchiveEngine
import com.swiftfile.app.data.BatchRenameMode
import com.swiftfile.app.data.CardStyle
import com.swiftfile.app.data.ClipboardMode
import com.swiftfile.app.data.DuplicateGroup
import com.swiftfile.app.data.EntryMeta
import com.swiftfile.app.data.FastTransferEngine
import com.swiftfile.app.data.FileCategory
import com.swiftfile.app.data.FileEntry
import com.swiftfile.app.data.GlassIntensity
import com.swiftfile.app.data.MotionFeel
import com.swiftfile.app.data.SortOrder
import com.swiftfile.app.data.StorageBreakdown
import com.swiftfile.app.data.ThumbnailCache
import com.swiftfile.app.data.TransferProgress
import com.swiftfile.app.data.TrashItem
import com.swiftfile.app.data.TrashManager
import com.swiftfile.app.data.ViewMode
import com.swiftfile.app.ui.components.ArchiveBrowserSheet
import com.swiftfile.app.ui.components.BottomScrollEdgeFade
import com.swiftfile.app.ui.components.CreateArchiveSheet
import com.swiftfile.app.ui.components.GlassButton
import com.swiftfile.app.ui.components.GlassButtonGroup
import com.swiftfile.app.ui.components.GlassButtonGroupItem
import com.swiftfile.app.ui.components.GlassGroupDivider
import com.swiftfile.app.ui.components.GlassSegmentedTabs
import com.swiftfile.app.ui.components.GlassSwitch
import com.swiftfile.app.ui.components.GlassToastData
import com.swiftfile.app.ui.components.GlassToastHost
import com.swiftfile.app.ui.components.HexViewerSheet
import com.swiftfile.app.ui.components.ImageViewerDialog
import com.swiftfile.app.ui.components.MiniMusicPlayerBar
import com.swiftfile.app.ui.components.SeekSearchBar
import com.swiftfile.app.ui.components.SlideConfirmDeleteDialog
import com.swiftfile.app.ui.components.TextEditorSheet
import com.swiftfile.app.ui.icons.SwiftIcons
import com.swiftfile.app.ui.screens.SettingsScreen
import com.swiftfile.app.ui.screens.StorageScreenV3
import com.swiftfile.app.ui.screens.TrashScreen
import com.swiftfile.app.ui.theme.ContentCardSurface
import com.swiftfile.app.ui.theme.DockItem
import com.swiftfile.app.ui.theme.LiquidGlassBackdrop
import com.swiftfile.app.ui.theme.LiquidGlassSlidingDock
import com.swiftfile.app.ui.theme.LiquidGlassSurface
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
        val initialSettings = AppPreferences.load(this)
        FastTransferEngine.chunkBytes = initialSettings.transferBuffer.chunkBytes

        setContent {
            var settings by remember { mutableStateOf(initialSettings) }
            val updateSettings: (AppSettings) -> Unit = { updated ->
                settings = updated
                FastTransferEngine.chunkBytes = updated.transferBuffer.chunkBytes
                AppPreferences.save(this, updated)
            }
            SwiftFileTheme(settings = settings) {
                SwiftFileApp(
                    initialPath = rootPath,
                    settings = settings,
                    onUpdateSettings = updateSettings,
                    onSetKeepScreenOn = { keep ->
                        if (keep) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                )
            }
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
            ThumbnailCache.clear()
        }
    }
}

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
    "rar" to "application/vnd.rar",
    "tar" to "application/x-tar",
    "gz" to "application/gzip"
)

private fun hasStorageAccess(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else {
        val read = ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        val write = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        } else true
        read && write
    }
}

private fun mimeFor(ext: String): String =
    MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext) ?: MIME_FALLBACKS[ext] ?: "*/*"

private suspend fun resolveUri(context: Context, path: String): Uri = withContext(Dispatchers.IO) {
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(path))
}

private fun openFileWithSystem(context: Context, file: File, ext: String, onError: (String) -> Unit) {
    kotlinx.coroutines.MainScope().launch {
        try {
            val uri = resolveUri(context, file.absolutePath)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeFor(ext))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, file.name).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            })
        } catch (_: ActivityNotFoundException) {
            onError("No app can open ${file.name}")
        } catch (_: IllegalArgumentException) {
            onError("Cannot access this file location")
        } catch (_: SecurityException) {
            onError("Permission denied")
        }
    }
}

private fun shareEntries(context: Context, paths: List<String>, onError: (String) -> Unit) {
    kotlinx.coroutines.MainScope().launch {
        val files = paths.map { File(it) }.filter { it.isFile }
        if (files.isEmpty()) {
            onError("Select files to share")
            return@launch
        }
        try {
            val uris = ArrayList<Uri>(files.size)
            for (f in files) uris.add(resolveUri(context, f.absolutePath))
            val intent = if (uris.size == 1) {
                Intent(Intent.ACTION_SEND).apply {
                    type = mimeFor(files.first().extension.lowercase(Locale.ROOT))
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
            context.startActivity(Intent.createChooser(intent, "Share").apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            })
        } catch (_: Exception) {
            onError("Could not share selected files")
        }
    }
}

private fun formatSize(bytes: Long, settings: AppSettings): String {
    if (bytes < 0L) return "Folder"
    val base = settings.sizeFormat.base
    if (bytes < base.toLong()) return "$bytes B"
    val units = if (base == 1024.0) arrayOf("KiB", "MiB", "GiB", "TiB") else arrayOf("KB", "MB", "GB", "TB")
    var v = bytes.toDouble()
    var i = -1
    while (v >= base && i < units.lastIndex) { v /= base; i++ }
    return if (v >= 100.0) "${v.toLong()} ${units[i]}" else String.format(Locale.US, "%.1f %s", v, units[i])
}

private fun formatDate(ms: Long, pattern: String): String =
    if (ms <= 0L) "" else SimpleDateFormat(pattern, Locale.US).format(Date(ms))

private fun formatFullDate(ms: Long): String =
    if (ms <= 0L) "Unknown" else SimpleDateFormat("d MMM yyyy, h:mm a", Locale.US).format(Date(ms))

private fun matchesWildcard(name: String, query: String): Boolean {
    if (!query.contains('*') && !query.contains('?')) return name.contains(query, ignoreCase = true)
    val regex = Regex(
        "^" + Regex.escape(query).replace("\\*", ".*").replace("\\?", ".") + "$",
        RegexOption.IGNORE_CASE
    )
    return regex.containsMatchIn(name)
}

private data class FileVisual(val icon: ImageVector, val tint: Color, val bg: Color)

private fun fileVisualFor(entry: FileEntry, p: SwiftPalette): FileVisual {
    return when {
        entry.isDirectory -> FileVisual(SwiftIcons.FolderFilled, p.folderTint, p.folderTint.copy(alpha = 0.14f))
        entry.extension in FileCategory.IMAGE_EXTS -> FileVisual(SwiftIcons.Image, p.green, p.green.copy(alpha = 0.14f))
        entry.extension in FileCategory.VIDEO_EXTS -> FileVisual(SwiftIcons.Video, p.purple, p.purple.copy(alpha = 0.14f))
        entry.extension in FileCategory.AUDIO_EXTS -> FileVisual(SwiftIcons.Audio, p.pink, p.pink.copy(alpha = 0.14f))
        entry.extension in FileCategory.ARCHIVE_EXTS -> FileVisual(SwiftIcons.Archive, p.orange, p.orange.copy(alpha = 0.14f))
        entry.extension in FileCategory.APK_BUNDLE_EXTS -> FileVisual(SwiftIcons.PackageApk, p.teal, p.teal.copy(alpha = 0.14f))
        entry.extension in FileCategory.DOC_EXTS -> FileVisual(SwiftIcons.Document, p.accent, p.accent.copy(alpha = 0.12f))
        else -> FileVisual(SwiftIcons.Document, p.gray, p.gray.copy(alpha = 0.14f))
    }
}

private fun displayName(entry: FileEntry, showExtensions: Boolean): String {
    if (entry.isDirectory || showExtensions) return entry.name
    val dot = entry.name.lastIndexOf('.')
    return if (dot > 0) entry.name.substring(0, dot) else entry.name
}

private fun recentGroupLabel(ms: Long): String {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = ms }
    val diff = if (now.get(Calendar.YEAR) == target.get(Calendar.YEAR)) now.get(Calendar.DAY_OF_YEAR) - target.get(Calendar.DAY_OF_YEAR) else 999
    return when {
        diff <= 0 -> "Today"
        diff == 1 -> "Yesterday"
        diff in 2..7 -> "This Week"
        else -> "Earlier"
    }
}

private data class QuickLocation(val label: String, val path: String, val icon: ImageVector, val color: Color)

private val PillShape = RoundedCornerShape(50)

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun SwiftFileApp(
    initialPath: String,
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val palette = LocalSwiftPalette.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val motionDuration = when (palette.motionFeel) {
        MotionFeel.SNAPPY -> 170
        MotionFeel.SMOOTH -> 270
        MotionFeel.REDUCED -> 55
    }
    val offsetSpring = when (palette.motionFeel) {
        MotionFeel.SNAPPY -> spring<IntOffset>(dampingRatio = 0.88f, stiffness = Spring.StiffnessHigh)
        MotionFeel.SMOOTH -> spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
        MotionFeel.REDUCED -> tween(50)
    }

    var hasAccess by remember { mutableStateOf(hasStorageAccess(context)) }
    val legacyPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        hasAccess = hasStorageAccess(context)
    }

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
        StoragePermissionScreen(settings.glassIntensity) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                try {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${context.packageName}")))
                } catch (_: Exception) {
                    try { context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) }
                    catch (_: Exception) { Toast.makeText(context, "Enable All Files Access in Settings", Toast.LENGTH_LONG).show() }
                }
            } else {
                legacyPermLauncher.launch(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE))
            }
        }
        return
    }

    var activeTab by rememberSaveable { mutableStateOf(settings.defaultTab) }
    var currentPath by rememberSaveable { mutableStateOf(initialPath) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sortOrder by rememberSaveable { mutableStateOf(SortOrder.NAME) }
    var sortAscending by rememberSaveable { mutableStateOf(true) }
    var selectedCategory by rememberSaveable { mutableStateOf(FileCategory.ALL) }
    var viewMode by rememberSaveable { mutableStateOf(settings.defaultViewMode) }

    var entries by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var searchResults by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var categoryResults by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var isCategoryLoading by remember { mutableStateOf(false) }
    var showBottomSearch by remember { mutableStateOf(false) }
    var recentFiles by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var trashItems by remember { mutableStateOf<List<TrashItem>>(emptyList()) }
    var storageBreakdown by remember { mutableStateOf(StorageBreakdown(scanning = true)) }
    var cacheBytes by remember { mutableIntStateOf(0) }

    var selectedPaths by rememberSaveable { mutableStateOf(ArrayList<String>()) }
    var clipboardPaths by rememberSaveable { mutableStateOf(ArrayList<String>()) }
    var clipboardMode by rememberSaveable { mutableStateOf(ClipboardMode.COPY) }

    var transfer by remember { mutableStateOf(TransferProgress()) }
    var transferJob by remember { mutableStateOf<Job?>(null) }

    // Keep screen on during long transfers
    LaunchedEffect(transfer.active, settings.keepScreenOn) {
        onSetKeepScreenOn(transfer.active && settings.keepScreenOn)
    }

    // Built-in Mini Music Player state
    var audioQueue by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var audioIndex by remember { mutableIntStateOf(-1) }

    // Built-in Viewers state
    var imageViewerData by remember { mutableStateOf<Pair<List<FileEntry>, Int>?>(null) }
    var textEditorEntry by remember { mutableStateOf<FileEntry?>(null) }
    var hexViewerEntry by remember { mutableStateOf<FileEntry?>(null) }

    // Archive Sheets
    var showCreateArchive by remember { mutableStateOf(false) }
    var archiveToBrowse by remember { mutableStateOf<FileEntry?>(null) }

    // Other Sheets & Dialogs
    var showOptionsSheet by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showNewFileDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showBatchRenameSheet by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var infoEntry by remember { mutableStateOf<FileEntry?>(null) }
    var infoMeta by remember { mutableStateOf(EntryMeta()) }
    var infoApk by remember { mutableStateOf<ApkInfo?>(null) }
    var infoHash by remember { mutableStateOf<String?>(null) }
    var infoHashing by remember { mutableStateOf(false) }

    // Smart Tools Sheets
    var showDuplicatesSheet by remember { mutableStateOf(false) }
    var dupGroups by remember { mutableStateOf<List<DuplicateGroup>>(emptyList()) }
    var dupScanning by remember { mutableStateOf(false) }
    var showLargeFilesSheet by remember { mutableStateOf(false) }
    var largeFiles by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var largeScanning by remember { mutableStateOf(false) }
    var showEmptyFoldersSheet by remember { mutableStateOf(false) }
    var emptyFolders by remember { mutableStateOf<List<String>>(emptyList()) }
    var emptyScanning by remember { mutableStateOf(false) }

    var isDirLoading by remember { mutableStateOf(true) }
    var isSearchLoading by remember { mutableStateOf(false) }
    var isRecentsLoading by remember { mutableStateOf(true) }

    val selectedSet = remember(selectedPaths) { selectedPaths.toSet() }
    val isAtRoot = currentPath == initialPath
    val parentPath = remember(currentPath) { File(currentPath).parent }
    val folderTitle = remember(currentPath, initialPath) {
        if (currentPath == initialPath) "Files" else File(currentPath).name.ifEmpty { "Storage" }
    }

    val quickLocations = remember(initialPath, palette, settings.pinnedFolders) {
        val defaults = listOf(
            QuickLocation("Downloads", "$initialPath/Download", SwiftIcons.Download, palette.accent),
            QuickLocation("Camera", "$initialPath/DCIM", SwiftIcons.Image, palette.green),
            QuickLocation("Pictures", "$initialPath/Pictures", SwiftIcons.Image, palette.purple),
            QuickLocation("Documents", "$initialPath/Documents", SwiftIcons.Document, palette.orange),
            QuickLocation("Music", "$initialPath/Music", SwiftIcons.Audio, palette.pink),
            QuickLocation("Movies", "$initialPath/Movies", SwiftIcons.Video, palette.teal)
        ).filter { File(it.path).exists() }
        val pinned = settings.pinnedFolders.filter { File(it).isDirectory }
            .map { QuickLocation(File(it).name.ifEmpty { "Folder" }, it, SwiftIcons.StarFilled, palette.orange) }
        (pinned + defaults).distinctBy { it.path }
    }

    val breadcrumbs = remember(currentPath, initialPath) {
        buildList {
            add("Storage" to initialPath)
            if (currentPath.startsWith(initialPath) && currentPath != initialPath) {
                val rel = currentPath.removePrefix(initialPath).trimStart(File.separatorChar)
                var acc = initialPath
                for (seg in rel.split(File.separatorChar)) {
                    if (seg.isEmpty()) continue
                    acc = "$acc${File.separator}$seg"
                    add(seg to acc)
                }
            }
        }
    }

    val hapticTick: () -> Unit = {
        if (settings.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    val visibleEntries = remember(entries, searchResults, categoryResults, searchQuery, selectedCategory, sortOrder, sortAscending, settings.foldersFirst) {
        val raw = if (searchQuery.isBlank()) {
            if (selectedCategory == FileCategory.ALL) entries else categoryResults
        } else {
            val q = searchQuery.trim()
            if (q.contains('*') || q.contains('?')) {
                val base = if (selectedCategory == FileCategory.ALL) entries else categoryResults
                base.filter { matchesWildcard(it.name, q) }
            } else {
                searchResults
            }
        }
        val filtered = if (selectedCategory == FileCategory.ALL) raw else raw.filter { selectedCategory.matches(it) }
        if (sortOrder == SortOrder.TYPE && (searchQuery.isNotBlank() || selectedCategory == FileCategory.ALL)) {
            val cmp = Comparator<FileEntry> { a, b ->
                val c = a.extension.compareTo(b.extension, ignoreCase = true)
                val r = if (c != 0) c else a.name.compareTo(b.name, ignoreCase = true)
                if (sortAscending) r else -r
            }
            filtered.sortedWith(if (settings.foldersFirst) compareBy<FileEntry> { !it.isDirectory }.then(cmp) else cmp)
        } else filtered
    }

    val openEntry: (FileEntry) -> Unit = { entry ->
        when {
            entry.isDirectory -> {
                currentPath = entry.path
                searchQuery = ""
                selectedCategory = FileCategory.ALL
            }
            entry.extension in FileCategory.AUDIO_EXTS -> {
                val list = visibleEntries.filter { !it.isDirectory && it.extension in FileCategory.AUDIO_EXTS }
                val idx = list.indexOfFirst { it.path == entry.path }
                audioQueue = if (idx >= 0) list else listOf(entry)
                audioIndex = if (idx >= 0) idx else 0
            }
            entry.extension in FileCategory.IMAGE_EXTS -> {
                val imgs = visibleEntries.filter { !it.isDirectory && it.extension in FileCategory.IMAGE_EXTS }
                val idx = imgs.indexOfFirst { it.path == entry.path }
                imageViewerData = (if (idx >= 0) imgs else listOf(entry)) to idx.coerceAtLeast(0)
            }
            ArchiveEngine.isKnownArchiveFormat(entry.extension) -> {
                archiveToBrowse = entry
            }
            entry.extension in AdvancedTools.TEXT_PREVIEW_EXTS && entry.sizeBytes in 0..(2L * 1024L * 1024L) -> {
                textEditorEntry = entry
            }
            else -> {
                openFileWithSystem(context, File(entry.path), entry.extension) { msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    var activeToast by remember { mutableStateOf<GlassToastData?>(null) }
    LaunchedEffect(activeToast) {
        if (activeToast != null) {
            kotlinx.coroutines.delay(if (activeToast?.actionLabel != null) 4000L else 2200L)
            activeToast = null
        }
    }

    val performDelete: (List<String>, Boolean) -> Unit = { targets, forcePermanent ->
        scope.launch {
            var failed = 0
            val trashed = mutableListOf<TrashItem>()
            for (p in targets) {
                if (settings.useTrash && !forcePermanent) {
                    val item = TrashManager.moveToTrash(initialPath, p)
                    if (item != null) trashed.add(item) else failed++
                } else {
                    if (!FastTransferEngine.deleteEntry(File(p))) failed++
                }
            }
            activeToast = when {
                failed > 0 -> GlassToastData("$failed item(s) failed")
                trashed.isNotEmpty() -> GlassToastData(
                    message = "Moved ${trashed.size} item(s) to Trash",
                    actionLabel = "Undo",
                    onAction = {
                        scope.launch {
                            trashed.forEach { TrashManager.restore(initialPath, it) }
                            refreshTick++
                        }
                    }
                )
                else -> GlassToastData("Deleted ${targets.size} item(s)")
            }
            refreshTick++
        }
    }

    LaunchedEffect(currentPath, sortOrder, sortAscending, settings.showHidden, settings.foldersFirst, refreshTick) {
        isDirLoading = true
        try {
            val engineSort = if (sortOrder == SortOrder.TYPE) SortOrder.NAME else sortOrder
            entries = FastTransferEngine.listDirectory(currentPath, engineSort, settings.showHidden, sortAscending, settings.foldersFirst)
        } finally {
            isDirLoading = false
        }
    }

    LaunchedEffect(currentPath, selectedCategory, sortOrder, sortAscending, settings.showHidden, refreshTick) {
        if (selectedCategory == FileCategory.ALL) {
            categoryResults = emptyList()
            isCategoryLoading = false
        } else {
            isCategoryLoading = true
            try {
                FastTransferEngine.scanCategoryFiles(
                    rootPath = currentPath,
                    category = selectedCategory,
                    showHidden = settings.showHidden,
                    sortOrder = sortOrder,
                    ascending = sortAscending
                ).collect { categoryResults = it }
            } finally {
                isCategoryLoading = false
            }
        }
    }

    LaunchedEffect(currentPath, settings.showHidden, settings.globalSearch, refreshTick) {
        snapshotFlow { searchQuery.trim() }
            .debounce(110)
            .distinctUntilChanged()
            .collectLatest { q ->
                if (q.isEmpty() || q.contains('*') || q.contains('?')) {
                    searchResults = emptyList()
                    isSearchLoading = false
                } else {
                    isSearchLoading = true
                    try {
                        val root = if (settings.globalSearch) initialPath else currentPath
                        FastTransferEngine.fastSearch(root, q, settings.showHidden).collect { searchResults = it }
                    } finally { isSearchLoading = false }
                }
            }
    }

    LaunchedEffect(activeTab, refreshTick, settings.trashRetention) {
        when (activeTab) {
            AppTab.RECENTS -> {
                isRecentsLoading = true
                try { recentFiles = FastTransferEngine.listRecentFiles(initialPath, limit = 80) }
                finally { isRecentsLoading = false }
            }
            AppTab.TRASH -> {
                trashItems = TrashManager.listTrash(initialPath, settings.trashRetention.days)
            }
            AppTab.STORAGE -> {
                FastTransferEngine.scanStorageBreakdown(initialPath).collect { storageBreakdown = it }
            }
            AppTab.SETTINGS -> cacheBytes = ThumbnailCache.cacheSizeBytes()
            AppTab.BROWSE -> Unit
        }
    }

    LaunchedEffect(infoEntry) {
        infoHash = null
        infoHashing = false
        infoApk = null
        infoEntry?.let { e ->
            infoMeta = FastTransferEngine.readEntryMeta(e.path)
            if (e.extension == "apk") infoApk = ThumbnailCache.readApkInfo(context, e.path)
        }
    }

    val toggleSelect: (String) -> Unit = { path ->
        selectedPaths = if (path in selectedSet) ArrayList(selectedPaths.filter { it != path }) else ArrayList(selectedPaths + path)
    }

    val dockItems = remember(palette) {
        listOf(
            DockItem(AppTab.RECENTS, "Recents", SwiftIcons.Clock),
            DockItem(AppTab.BROWSE, "Browse", SwiftIcons.FolderOutline, SwiftIcons.FolderFilled),
            DockItem(AppTab.TRASH, "Trash", SwiftIcons.Trash),
            DockItem(AppTab.STORAGE, "Storage", SwiftIcons.Storage)
        )
    }

    BackHandler(enabled = selectedPaths.isNotEmpty() || (activeTab == AppTab.BROWSE && !isAtRoot && parentPath != null) || activeTab != AppTab.BROWSE) {
        when {
            selectedPaths.isNotEmpty() -> selectedPaths = ArrayList()
            activeTab == AppTab.BROWSE && !isAtRoot && parentPath != null -> {
                currentPath = parentPath; selectedCategory = FileCategory.ALL; searchQuery = ""
            }
            activeTab != AppTab.BROWSE -> activeTab = AppTab.BROWSE
        }
    }

    LiquidGlassBackdrop {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .widthIn(max = 920.dp)
                    .align(Alignment.TopCenter)
            ) {
                // Live Liquid Glass Transfer Banner
                AnimatedVisibility(
                    visible = transfer.active,
                    enter = fadeIn(tween(motionDuration)) + expandVertically(),
                    exit = fadeOut(tween(motionDuration)) + shrinkVertically()
                ) {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(palette.cardRadius),
                        intensity = settings.glassIntensity,
                        elevation = 4.dp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(if (transfer.isMove) SwiftIcons.Move else SwiftIcons.Copy, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "${if (transfer.isMove) "Moving" else "Copying"} ${transfer.fileName} (${transfer.filesDone}/${transfer.totalFiles})",
                                    style = MaterialTheme.typography.labelLarge, color = palette.label, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                                )
                                if (transfer.bytesPerSecond > 0L) {
                                    Text("${formatSize(transfer.bytesPerSecond, settings)}/s", style = MaterialTheme.typography.labelMedium, color = palette.accentText)
                                    Spacer(Modifier.width(10.dp))
                                }
                                Text(
                                    "Stop", style = MaterialTheme.typography.labelLarge, color = palette.red,
                                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable {
                                        transferJob?.cancel(); transfer = TransferProgress(); refreshTick++
                                    }.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            LinearProgressIndicator(progress = { transfer.fraction }, color = palette.accent, trackColor = palette.bgPill, modifier = Modifier.fillMaxWidth().height(5.dp).clip(PillShape))
                        }
                    }
                }

                // Ultra-smooth directional section transitions
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        val forward = targetState.ordinal >= initialState.ordinal
                        if (palette.motionFeel == MotionFeel.REDUCED) {
                            fadeIn(tween(60)) togetherWith fadeOut(tween(50))
                        } else {
                            (slideInHorizontally(offsetSpring) { if (forward) it / 5 else -it / 5 } +
                                fadeIn(tween(motionDuration)) +
                                scaleIn(initialScale = 0.98f, animationSpec = tween(motionDuration))) togetherWith
                                (slideOutHorizontally(offsetSpring) { if (forward) -it / 7 else it / 7 } +
                                    fadeOut(tween((motionDuration * 0.65f).toInt())) +
                                    scaleOut(targetScale = 0.98f, animationSpec = tween(motionDuration)))
                        }
                    },
                    label = "tabTransition",
                    modifier = Modifier.weight(1f)
                ) { tab ->
                    when (tab) {
                        AppTab.RECENTS -> RecentsScreenV4(
                            files = recentFiles,
                            isLoading = isRecentsLoading,
                            selectedSet = selectedSet,
                            settings = settings,
                            onRefresh = { refreshTick++ },
                            onEntryClick = { if (selectedSet.isNotEmpty()) toggleSelect(it.path) else openEntry(it) },
                            onEntryLongClick = { hapticTick(); toggleSelect(it.path) }
                        )

                        AppTab.BROWSE -> BrowseScreenV4(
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
                            viewMode = viewMode,
                            isLoading = isDirLoading || isSearchLoading || isCategoryLoading,
                            hasBottomOverlay = selectedPaths.isNotEmpty() || clipboardPaths.isNotEmpty() || audioIndex >= 0,
                            settings = settings,
                            onNavigateUp = {
                                if (parentPath != null) { currentPath = parentPath; selectedCategory = FileCategory.ALL; searchQuery = "" }
                            },
                            onNavigateTo = { path ->
                                currentPath = path; selectedCategory = FileCategory.ALL; searchQuery = ""; selectedPaths = ArrayList()
                            },
                            onCycleView = {
                                viewMode = ViewMode.entries[(viewMode.ordinal + 1) % ViewMode.entries.size]
                            },
                            onNewFolder = { showNewFolderDialog = true },
                            onNewFile = { showNewFileDialog = true },
                            onOpenOptions = { showOptionsSheet = true },
                            onCancelSelection = { selectedPaths = ArrayList() },
                            onInvertSelection = {
                                selectedPaths = ArrayList(visibleEntries.map { it.path }.filter { it !in selectedSet })
                            },
                            onSelectAll = {
                                selectedPaths = if (selectedPaths.size == visibleEntries.size) ArrayList() else ArrayList(visibleEntries.map { it.path })
                            },
                            onEntryClick = { if (selectedSet.isNotEmpty()) toggleSelect(it.path) else openEntry(it) },
                            onEntryLongClick = { hapticTick(); toggleSelect(it.path) }
                        )

                        AppTab.TRASH -> TrashScreen(
                            items = trashItems,
                            settings = settings,
                            onRestore = { item ->
                                scope.launch {
                                    val ok = TrashManager.restore(initialPath, item)
                                    Toast.makeText(context, if (ok) "Restored ${item.originalName}" else "Restore failed", Toast.LENGTH_SHORT).show()
                                    refreshTick++
                                }
                            },
                            onDeleteForever = { item ->
                                scope.launch {
                                    TrashManager.deleteForever(initialPath, item)
                                    refreshTick++
                                }
                            },
                            onEmptyAll = {
                                scope.launch {
                                    val n = TrashManager.emptyTrash(initialPath)
                                    Toast.makeText(context, "Permanently deleted $n item(s)", Toast.LENGTH_SHORT).show()
                                    refreshTick++
                                }
                            }
                        )

                        AppTab.STORAGE -> StorageScreenV3(
                            breakdown = storageBreakdown,
                            settings = settings,
                            onRefresh = { refreshTick++ },
                            onOpenCategory = { cat ->
                                currentPath = initialPath; selectedCategory = cat; searchQuery = ""; activeTab = AppTab.BROWSE
                            },
                            onOpenDuplicates = {
                                showDuplicatesSheet = true; dupScanning = true
                                scope.launch { try { dupGroups = AdvancedTools.findDuplicates(initialPath) } finally { dupScanning = false } }
                            },
                            onOpenLargeFiles = {
                                showLargeFilesSheet = true; largeScanning = true
                                scope.launch { try { largeFiles = AdvancedTools.findLargeFiles(initialPath) } finally { largeScanning = false } }
                            },
                            onSweepEmptyFolders = {
                                showEmptyFoldersSheet = true; emptyScanning = true
                                scope.launch { try { emptyFolders = AdvancedTools.findEmptyFolders(initialPath) } finally { emptyScanning = false } }
                            }
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            settings = settings,
                            cacheBytes = cacheBytes,
                            onUpdate = onUpdateSettings,
                            onClearCache = {
                                ThumbnailCache.clear(); cacheBytes = 0
                                Toast.makeText(context, "Thumbnail cache cleared", Toast.LENGTH_SHORT).show()
                            },
                            onResetAppearance = {
                                onUpdateSettings(
                                    AppSettings(
                                        defaultTab = settings.defaultTab,
                                        defaultViewMode = settings.defaultViewMode,
                                        showHidden = settings.showHidden,
                                        foldersFirst = settings.foldersFirst,
                                        confirmDelete = settings.confirmDelete,
                                        useTrash = settings.useTrash,
                                        trashRetention = settings.trashRetention,
                                        globalSearch = settings.globalSearch,
                                        keepScreenOn = settings.keepScreenOn,
                                        transferBuffer = settings.transferBuffer,
                                        pinnedFolders = settings.pinnedFolders
                                    )
                                )
                                Toast.makeText(context, "Appearance reset", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }
            }

            // Smooth scroll edge dissolve beneath the Liquid Glass dock
            BottomScrollEdgeFade(
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Floating Liquid Glass Toast (with Undo support)
            GlassToastHost(
                toast = activeToast,
                intensity = settings.glassIntensity,
                onDismiss = { activeToast = null },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 12.dp)
            )

            // Floating Functional Layer: Mini Music Player + Contextual Pill + Sliding Liquid Glass Dock
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MiniMusicPlayerBar(
                    queue = audioQueue,
                    currentIndex = audioIndex,
                    intensity = settings.glassIntensity,
                    favoritePaths = settings.favoriteAudioPaths,
                    onToggleFavorite = { path ->
                        val nextFavs = if (path in settings.favoriteAudioPaths) {
                            settings.favoriteAudioPaths - path
                        } else {
                            settings.favoriteAudioPaths + path
                        }
                        val updated = settings.copy(favoriteAudioPaths = nextFavs)
                        onUpdateSettings(updated)
                    },
                    onSelectIndex = { audioIndex = it },
                    onClose = { audioIndex = -1; audioQueue = emptyList() },
                    modifier = Modifier.widthIn(max = 520.dp)
                )

                val showSelectionBar = selectedPaths.isNotEmpty()
                val showClipboardBar = !showSelectionBar && clipboardPaths.isNotEmpty() && !transfer.active

                AnimatedVisibility(
                    visible = showSelectionBar || showClipboardBar,
                    enter = slideInVertically(offsetSpring) { it / 2 } + fadeIn(tween(180)),
                    exit = slideOutVertically(offsetSpring) { it / 2 } + fadeOut(tween(130))
                ) {
                    LiquidGlassSurface(shape = PillShape, intensity = settings.glassIntensity, elevation = 14.dp) {
                        if (showSelectionBar) {
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                ActionPillItem(SwiftIcons.Copy, "Copy", palette.label) {
                                    clipboardPaths = ArrayList(selectedPaths); clipboardMode = ClipboardMode.COPY; selectedPaths = ArrayList()
                                }
                                ActionPillItem(SwiftIcons.Move, "Move", palette.label) {
                                    clipboardPaths = ArrayList(selectedPaths); clipboardMode = ClipboardMode.MOVE; selectedPaths = ArrayList()
                                }
                                ActionPillItem(SwiftIcons.Archive, "Zip", palette.orange) { showCreateArchive = true }
                                ActionPillItem(SwiftIcons.Share, "Share", palette.label) {
                                    shareEntries(context, selectedPaths.toList()) { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                                }
                                if (selectedPaths.size == 1) {
                                    val single = visibleEntries.firstOrNull { it.path == selectedPaths.first() }
                                        ?: recentFiles.firstOrNull { it.path == selectedPaths.first() }
                                    ActionPillItem(SwiftIcons.Info, "Info", palette.label) { if (single != null) infoEntry = single }
                                    ActionPillItem(SwiftIcons.Edit, "Rename", palette.label) { showRenameDialog = true }
                                    if (single != null && !single.isDirectory) {
                                        ActionPillItem(SwiftIcons.CodeHexFallback, "HEX", palette.teal) { hexViewerEntry = single }
                                    }
                                } else {
                                    ActionPillItem(SwiftIcons.Edit, "Batch", palette.label) { showBatchRenameSheet = true }
                                }
                                ActionPillItem(SwiftIcons.Trash, "Delete", palette.red) {
                                    if (settings.confirmDelete) showDeleteConfirm = true
                                    else { val t = selectedPaths.toList(); selectedPaths = ArrayList(); performDelete(t, false) }
                                }
                            }
                        } else if (showClipboardBar) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("${clipboardPaths.size} ${if (clipboardMode == ClipboardMode.MOVE) "to move" else "copied"}", style = MaterialTheme.typography.labelLarge, color = palette.label)
                                Button(
                                    onClick = {
                                        if (transfer.active) return@Button
                                        val items = clipboardPaths.toList()
                                        val isMove = clipboardMode == ClipboardMode.MOVE
                                        clipboardPaths = ArrayList()
                                        activeTab = AppTab.BROWSE
                                        transferJob = scope.launch {
                                            var lastFailed = 0
                                            var lastErr: String? = null
                                            try {
                                                FastTransferEngine.transferBatch(items, currentPath, isMove).collect { p ->
                                                    transfer = p; lastFailed = p.failedCount; lastErr = p.lastError
                                                }
                                                val msg = if (lastFailed > 0) (lastErr ?: "$lastFailed failed")
                                                else if (isMove) "Moved successfully" else "Copied successfully"
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            } catch (_: Exception) {
                                            } finally { transfer = TransferProgress(); refreshTick++ }
                                        }
                                    },
                                    shape = PillShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentFill),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(SwiftIcons.Paste, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Paste", style = MaterialTheme.typography.labelMedium)
                                }
                                IconButton(onClick = { clipboardPaths = ArrayList() }, modifier = Modifier.size(30.dp)) {
                                    Icon(SwiftIcons.Close, "Clear", tint = palette.labelSecondary, modifier = Modifier.size(17.dp))
                                }
                            }
                        }
                    }
                }

                // Expandable bottom-right Seek search pill
                AnimatedVisibility(
                    visible = showBottomSearch || searchQuery.isNotEmpty(),
                    enter = slideInVertically(offsetSpring) { it / 2 } + fadeIn(tween(180)),
                    exit = slideOutVertically(offsetSpring) { it / 2 } + fadeOut(tween(130))
                ) {
                    SeekSearchBar(
                        query = searchQuery,
                        onQueryChange = { q ->
                            searchQuery = q
                            if (activeTab != AppTab.BROWSE && q.isNotEmpty()) activeTab = AppTab.BROWSE
                        },
                        placeholder = if (settings.globalSearch) "Search all (* wildcard supported)" else "Search $folderTitle (*.pdf, *)",
                        intensity = settings.glassIntensity,
                        isSearching = isSearchLoading,
                        modifier = Modifier.widthIn(max = 520.dp)
                    )
                }

                // Apple iOS 26 bottom row: 4-tab Sliding Liquid Glass Dock + circular Search droplet on bottom right
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassSlidingDock(
                        items = dockItems,
                        selectedValue = if (activeTab == AppTab.SETTINGS) AppTab.BROWSE else activeTab,
                        intensity = settings.glassIntensity,
                        onSelect = { tab ->
                            activeTab = tab
                            selectedPaths = ArrayList()
                            showBottomSearch = false
                        },
                        onTick = hapticTick,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassSurface(
                        shape = CircleShape,
                        intensity = settings.glassIntensity,
                        elevation = 16.dp,
                        accentTint = if (showBottomSearch || searchQuery.isNotEmpty()) palette.accent else null,
                        modifier = Modifier
                            .size(64.dp)
                            .clickable(role = Role.Button) {
                                hapticTick()
                                if (activeTab != AppTab.BROWSE) activeTab = AppTab.BROWSE
                                if (showBottomSearch && searchQuery.isEmpty()) {
                                    showBottomSearch = false
                                } else {
                                    showBottomSearch = true
                                }
                            }
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (showBottomSearch && searchQuery.isEmpty()) SwiftIcons.Close else SwiftIcons.Search,
                                contentDescription = "Search",
                                tint = if (showBottomSearch || searchQuery.isNotEmpty()) palette.accent else palette.label,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            // Floating Top-Right Liquid Glass Settings Droplet
            LiquidGlassSurface(
                shape = CircleShape,
                intensity = settings.glassIntensity,
                elevation = 12.dp,
                accentTint = if (activeTab == AppTab.SETTINGS) palette.accent else null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 8.dp, end = 14.dp)
                    .size(44.dp)
                    .clickable(role = Role.Button) {
                        hapticTick()
                        activeTab = if (activeTab == AppTab.SETTINGS) AppTab.BROWSE else AppTab.SETTINGS
                        selectedPaths = ArrayList()
                    }
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (activeTab == AppTab.SETTINGS) SwiftIcons.Close else SwiftIcons.Settings,
                        contentDescription = if (activeTab == AppTab.SETTINGS) "Close settings" else "Settings",
                        tint = if (activeTab == AppTab.SETTINGS) palette.accent else palette.label,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }

    // Built-in Viewers
    imageViewerData?.let { (imgs, idx) ->
        ImageViewerDialog(images = imgs, startIndex = idx, onDismiss = { imageViewerData = null })
    }
    textEditorEntry?.let { entry ->
        TextEditorSheet(entry = entry, intensity = settings.glassIntensity, onDismiss = { textEditorEntry = null }) { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show(); refreshTick++
        }
    }
    hexViewerEntry?.let { entry ->
        HexViewerSheet(entry = entry, intensity = settings.glassIntensity, onDismiss = { hexViewerEntry = null })
    }

    // Archive Sheets
    if (showCreateArchive && selectedPaths.isNotEmpty()) {
        CreateArchiveSheet(
            sourcePaths = selectedPaths.toList(),
            outputDir = currentPath,
            intensity = settings.glassIntensity,
            onDismiss = { showCreateArchive = false }
        ) { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            selectedPaths = ArrayList()
            refreshTick++
        }
    }
    archiveToBrowse?.let { arc ->
        ArchiveBrowserSheet(
            archive = arc,
            currentDir = currentPath,
            cacheDir = context.cacheDir,
            intensity = settings.glassIntensity,
            onDismiss = { archiveToBrowse = null },
            onMessage = { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() },
            onExtracted = { refreshTick++ },
            onOpenExtractedFile = { f ->
                openFileWithSystem(context, f, f.extension.lowercase(Locale.ROOT)) { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
            }
        )
    }

    // View Options Bottom Sheet
    if (showOptionsSheet) {
        ModalBottomSheet(onDismissRequest = { showOptionsSheet = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = palette.bgGrouped) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("View Options", style = MaterialTheme.typography.headlineSmall, color = palette.label)
                ContentCardSurface(shape = RoundedCornerShape(palette.cardRadius), elevation = 1.dp) {
                    Box(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                        GlassSegmentedTabs(
                            options = ViewMode.entries,
                            selected = viewMode,
                            label = { it.label },
                            onSelect = { viewMode = it }
                        )
                    }
                }
                Text("Sort by", style = MaterialTheme.typography.titleMedium, color = palette.label, modifier = Modifier.padding(start = 6.dp))
                ContentCardSurface(shape = RoundedCornerShape(palette.cardRadius), elevation = 1.dp) {
                    Column {
                        SortOrder.entries.forEachIndexed { idx, order ->
                            val isCur = sortOrder == order
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable {
                                    if (isCur) sortAscending = !sortAscending else { sortOrder = order; sortAscending = (order == SortOrder.NAME) }
                                }.padding(horizontal = 16.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(order.label, style = MaterialTheme.typography.bodyLarge, color = palette.label, modifier = Modifier.weight(1f))
                                if (isCur) Text(if (sortAscending) "Asc ↑" else "Desc ↓", style = MaterialTheme.typography.labelLarge, color = palette.accentText)
                            }
                            if (idx < SortOrder.entries.lastIndex) HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 16.dp))
                        }
                    }
                }
                ContentCardSurface(shape = RoundedCornerShape(palette.cardRadius), elevation = 1.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onUpdateSettings(settings.copy(showHidden = !settings.showHidden)) }.padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Show hidden files", style = MaterialTheme.typography.bodyLarge, color = palette.label, modifier = Modifier.weight(1f))
                        GlassSwitch(checked = settings.showHidden, onCheckedChange = { onUpdateSettings(settings.copy(showHidden = it)) })
                    }
                }
            }
        }
    }

    // File Info Sheet (with APK Details, SHA-256 Checksum & Pin Favorite)
    infoEntry?.let { entry ->
        val isPinned = entry.path in settings.pinnedFolders
        ModalBottomSheet(onDismissRequest = { infoEntry = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = palette.bgGrouped) {
            FileInfoSheetContentV4(
                entry = entry,
                meta = infoMeta,
                apkInfo = infoApk,
                settings = settings,
                isPinned = isPinned,
                sha256 = infoHash,
                hashing = infoHashing,
                onTogglePin = {
                    val next = if (isPinned) settings.pinnedFolders - entry.path else settings.pinnedFolders + entry.path
                    onUpdateSettings(settings.copy(pinnedFolders = next))
                    Toast.makeText(context, if (isPinned) "Removed from Favorites" else "Pinned to Favorites", Toast.LENGTH_SHORT).show()
                },
                onComputeHash = {
                    if (!infoHashing) { infoHashing = true; scope.launch { infoHash = AdvancedTools.computeSha256(entry.path); infoHashing = false } }
                },
                onCopyText = { label, text ->
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText(label, text))
                    Toast.makeText(context, "$label copied", Toast.LENGTH_SHORT).show()
                },
                onOpen = {
                    infoEntry = null
                    openEntry(entry)
                },
                onShare = {
                    infoEntry = null
                    shareEntries(context, listOf(entry.path)) { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
                },
                onHex = {
                    infoEntry = null
                    hexViewerEntry = entry
                },
                onRename = { infoEntry = null; selectedPaths = arrayListOf(entry.path); showRenameDialog = true },
                onDelete = { infoEntry = null; selectedPaths = arrayListOf(entry.path); showDeleteConfirm = true }
            )
        }
    }

    if (showBatchRenameSheet && selectedPaths.size >= 2) {
        BatchRenameSheet(selectedPaths.toList(), settings.glassIntensity, { showBatchRenameSheet = false }) { mode, a1, a2 ->
            val targets = selectedPaths.toList(); showBatchRenameSheet = false; selectedPaths = ArrayList()
            scope.launch {
                val (ok, fail) = AdvancedTools.batchRename(targets, mode, a1, a2)
                Toast.makeText(context, "Renamed $ok file(s)" + if (fail > 0) " ($fail failed)" else "", Toast.LENGTH_SHORT).show()
                refreshTick++
            }
        }
    }

    // Smart Tools Sheets
    if (showDuplicatesSheet) {
        ModalBottomSheet(onDismissRequest = { showDuplicatesSheet = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = palette.bgGrouped) {
            val totalReclaim = remember(dupGroups) { dupGroups.sumOf { it.reclaimableBytes } }
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Duplicate Finder", style = MaterialTheme.typography.headlineSmall, color = palette.label)
                        Text(if (dupScanning) "Scanning SHA-256…" else "${dupGroups.size} groups · ${formatSize(totalReclaim, settings)} reclaimable", style = MaterialTheme.typography.labelMedium, color = palette.labelSecondary)
                    }
                    if (!dupScanning && dupGroups.isNotEmpty()) {
                        Button(onClick = {
                            val copies = dupGroups.flatMap { it.files.drop(1).map { f -> f.path } }
                            showDuplicatesSheet = false; performDelete(copies, false)
                        }, colors = ButtonDefaults.buttonColors(containerColor = palette.redFill), shape = PillShape, modifier = Modifier.height(34.dp)) {
                            Text("Clean Copies", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                if (dupScanning) LinearProgressIndicator(color = palette.accent, modifier = Modifier.fillMaxWidth())
                else if (dupGroups.isEmpty()) Text("No duplicates found!", style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary)
                else LazyColumn(modifier = Modifier.height(300.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    lazyItems(dupGroups, key = { it.hashPrefix + it.sizeBytes }) { g ->
                        LiquidGlassSurface(shape = RoundedCornerShape(palette.cardRadius), intensity = settings.glassIntensity) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${g.files.size} copies · ${formatSize(g.sizeBytes, settings)} (#${g.hashPrefix})", style = MaterialTheme.typography.labelMedium, color = palette.accentText)
                                g.files.forEachIndexed { idx, f ->
                                    Text((if (idx == 0) "Keep: " else "Copy: ") + f.name, style = MaterialTheme.typography.bodyMedium, color = if (idx == 0) palette.green else palette.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLargeFilesSheet) {
        ModalBottomSheet(onDismissRequest = { showLargeFilesSheet = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = palette.bgGrouped) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Large Files (10 MB+)", style = MaterialTheme.typography.headlineSmall, color = palette.label)
                if (largeScanning) LinearProgressIndicator(color = palette.accent, modifier = Modifier.fillMaxWidth())
                else if (largeFiles.isEmpty()) Text("No large files found.", style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary)
                else LazyColumn(modifier = Modifier.height(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    lazyItems(largeFiles, key = { it.path }) { f ->
                        LiquidGlassSurface(shape = RoundedCornerShape(palette.cardRadius), intensity = settings.glassIntensity) {
                            Row(modifier = Modifier.fillMaxWidth().clickable { openEntry(f) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(f.name, style = MaterialTheme.typography.bodyMedium, color = palette.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(formatSize(f.sizeBytes, settings), style = MaterialTheme.typography.labelSmall, color = palette.orange)
                                }
                                IconButton(onClick = { performDelete(listOf(f.path), false); largeFiles = largeFiles.filter { it.path != f.path } }) {
                                    Icon(SwiftIcons.Trash, "Delete", tint = palette.red, modifier = Modifier.size(19.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEmptyFoldersSheet) {
        ModalBottomSheet(onDismissRequest = { showEmptyFoldersSheet = false }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = palette.bgGrouped) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Empty Folders", style = MaterialTheme.typography.headlineSmall, color = palette.label, modifier = Modifier.weight(1f))
                    if (!emptyScanning && emptyFolders.isNotEmpty()) {
                        Button(onClick = {
                            val r = emptyFolders; showEmptyFoldersSheet = false; performDelete(r, true)
                        }, colors = ButtonDefaults.buttonColors(containerColor = palette.redFill), shape = PillShape, modifier = Modifier.height(34.dp)) {
                            Text("Sweep All (${emptyFolders.size})", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                if (emptyScanning) LinearProgressIndicator(color = palette.accent, modifier = Modifier.fillMaxWidth())
                else if (emptyFolders.isEmpty()) Text("No empty folders found.", style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary)
                else LazyColumn(modifier = Modifier.height(280.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    lazyItems(emptyFolders, key = { it }) { p ->
                        LiquidGlassSurface(shape = RoundedCornerShape(palette.cardRadius), intensity = settings.glassIntensity) {
                            Text(p, style = MaterialTheme.typography.labelMedium, color = palette.label, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(12.dp))
                        }
                    }
                }
            }
        }
    }

    if (showNewFolderDialog) {
        TextInputDialog("New folder", "", false, "Create", "Folder name", { showNewFolderDialog = false }) { name ->
            showNewFolderDialog = false
            scope.launch {
                val ok = FastTransferEngine.createFolder(currentPath, name)
                if (!ok) Toast.makeText(context, "Could not create folder", Toast.LENGTH_SHORT).show()
                refreshTick++
            }
        }
    }

    if (showNewFileDialog) {
        TextInputDialog("New file", "", false, "Create", "e.g. notes.md, script.py, data.custom", { showNewFileDialog = false }) { name ->
            showNewFileDialog = false
            scope.launch {
                val created = FastTransferEngine.createFile(currentPath, name)
                if (created == null) {
                    Toast.makeText(context, "Could not create file (invalid name or exists)", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Created ${created.name}", Toast.LENGTH_SHORT).show()
                    refreshTick++
                    textEditorEntry = created
                }
            }
        }
    }

    if (showRenameDialog && selectedPaths.size == 1) {
        val targetPath = selectedPaths.first()
        val currentName = remember(targetPath) { File(targetPath).name }
        TextInputDialog("Rename", currentName, true, "Save", "New name", { showRenameDialog = false }) { newName ->
            showRenameDialog = false
            scope.launch {
                val ok = FastTransferEngine.renameEntry(targetPath, newName)
                if (!ok) Toast.makeText(context, "Could not rename item", Toast.LENGTH_SHORT).show()
                selectedPaths = ArrayList(); refreshTick++
            }
        }
    }

    if (showDeleteConfirm && selectedPaths.isNotEmpty()) {
        SlideConfirmDeleteDialog(
            targets = selectedPaths.toList(),
            useTrash = settings.useTrash,
            trashRetentionDays = settings.trashRetention.days,
            intensity = settings.glassIntensity,
            onExecuteDelete = { targets ->
                var failed = 0
                val trashed = mutableListOf<TrashItem>()
                for (p in targets) {
                    if (settings.useTrash) {
                        val item = TrashManager.moveToTrash(initialPath, p)
                        if (item != null) trashed.add(item) else failed++
                    } else {
                        if (!FastTransferEngine.deleteEntry(File(p))) failed++
                    }
                }
                if (failed > 0) {
                    "$failed of ${targets.size} item(s) could not be deleted. Check permissions and retry."
                } else {
                    activeToast = if (trashed.isNotEmpty()) {
                        GlassToastData(
                            message = "Moved ${trashed.size} item(s) to Trash",
                            actionLabel = "Undo",
                            onAction = {
                                scope.launch {
                                    trashed.forEach { TrashManager.restore(initialPath, it) }
                                    refreshTick++
                                }
                            }
                        )
                    } else {
                        GlassToastData("Deleted ${targets.size} item(s)")
                    }
                    null
                }
            },
            onCompleted = {
                showDeleteConfirm = false
                selectedPaths = ArrayList()
                refreshTick++
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

private val SwiftIcons.CodeHexFallback: ImageVector
    get() = SwiftIcons.Layers

@Composable
private fun BrowseScreenV4(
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
    viewMode: ViewMode,
    isLoading: Boolean,
    hasBottomOverlay: Boolean,
    settings: AppSettings,
    onNavigateUp: () -> Unit,
    onNavigateTo: (String) -> Unit,
    onCycleView: () -> Unit,
    onNewFolder: () -> Unit,
    onNewFile: () -> Unit,
    onOpenOptions: () -> Unit,
    onCancelSelection: () -> Unit,
    onInvertSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onEntryClick: (FileEntry) -> Unit,
    onEntryLongClick: (FileEntry) -> Unit
) {
    val palette = LocalSwiftPalette.current
    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    val crumbScroll = rememberScrollState()
    val bottomPad = if (hasBottomOverlay) 196.dp else 112.dp

    LaunchedEffect(breadcrumbs.size) { crumbScroll.animateScrollTo(crumbScroll.maxValue) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 64.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isAtRoot && selectedSet.isEmpty()) {
                IconButton(onClick = onNavigateUp, modifier = Modifier.size(40.dp)) {
                    Icon(SwiftIcons.ChevronLeft, "Back", tint = palette.accent)
                }
            }
            Text(
                if (selectedSet.isEmpty()) folderTitle else "${selectedSet.size} selected",
                style = MaterialTheme.typography.displaySmall,
                color = palette.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(start = if (!isAtRoot && selectedSet.isEmpty()) 0.dp else 4.dp)
            )
            if (selectedSet.isNotEmpty()) {
                TextButton(onClick = onInvertSelection) { Text("Invert", color = palette.accentText) }
                TextButton(onClick = onSelectAll) { Text(if (selectedSet.size == entries.size && entries.isNotEmpty()) "None" else "All", color = palette.accentText) }
                TextButton(onClick = onCancelSelection) { Text("Done", color = palette.accentText, fontWeight = FontWeight.SemiBold) }
            } else {
                GlassButtonGroup(intensity = settings.glassIntensity) {
                    GlassButtonGroupItem(SwiftIcons.PlusFile, "New file", onNewFile)
                    GlassGroupDivider()
                    GlassButtonGroupItem(SwiftIcons.PlusFolder, "New folder", onNewFolder)
                    GlassGroupDivider()
                    GlassButtonGroupItem(
                        if (viewMode == ViewMode.GRID || viewMode == ViewMode.GALLERY) SwiftIcons.ListView else SwiftIcons.GridView,
                        "Switch view",
                        onCycleView
                    )
                    GlassGroupDivider()
                    GlassButtonGroupItem(SwiftIcons.MoreHoriz, "Options", onOpenOptions)
                }
            }
        }

        AnimatedVisibility(visible = !isAtRoot) {
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(crumbScroll).padding(horizontal = 16.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                breadcrumbs.forEachIndexed { idx, (label, path) ->
                    val cur = path == currentPath
                    Text(
                        label, style = MaterialTheme.typography.labelMedium, fontWeight = if (cur) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (cur) palette.label else palette.accentText,
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(enabled = !cur) { onNavigateTo(path) }.padding(horizontal = 4.dp, vertical = 6.dp)
                    )
                    if (idx < breadcrumbs.lastIndex) Icon(SwiftIcons.ChevronRight, null, tint = palette.labelTertiary, modifier = Modifier.size(14.dp))
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FileCategory.entries.forEach { cat ->
                val active = cat == selectedCategory
                LiquidGlassSurface(shape = PillShape, intensity = settings.glassIntensity, accentTint = if (active) palette.accent else null, modifier = Modifier.clickable(role = Role.Tab) { onCategorySelect(cat) }) {
                    Text(cat.label, style = MaterialTheme.typography.labelMedium, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium, color = if (active) palette.accentText else palette.label, modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp))
                }
            }
        }

        Box(Modifier.fillMaxWidth().height(2.dp)) {
            if (isLoading) LinearProgressIndicator(color = palette.accent, trackColor = Color.Transparent, modifier = Modifier.fillMaxSize())
        }

        AnimatedContent(
            targetState = viewMode,
            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(140)) },
            label = "viewMode",
            modifier = Modifier.weight(1f)
        ) { vm ->
            if (!isLoading && entries.isEmpty()) {
                EmptyStateViewV4(SwiftIcons.FolderOutline, if (searchQuery.isNotBlank()) "No Results" else "Empty Folder", if (searchQuery.isNotBlank()) "Try another pattern (e.g. *.jpg)." else "Tap + to create a folder or paste items here.")
            } else if (vm == ViewMode.GRID || vm == ViewMode.GALLERY) {
                val minTile = if (vm == ViewMode.GALLERY) 152.dp else 102.dp
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Adaptive(minSize = minTile),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPad),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (isAtRoot && searchQuery.isBlank() && selectedCategory == FileCategory.ALL && quickLocations.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }, key = "ql_g") {
                            QuickLocationsGridV4(quickLocations, settings.glassIntensity, onNavigateTo)
                        }
                    }
                    gridItems(entries, key = { it.path }, contentType = { if (it.isDirectory) 0 else 1 }) { entry ->
                        FileGridTileV4(entry, settings, entry.path in selectedSet, selectedSet.isNotEmpty(), Modifier.animateItem(), { onEntryClick(entry) }, { onEntryLongClick(entry) })
                    }
                }
            } else {
                val compact = vm == ViewMode.COMPACT
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPad),
                    verticalArrangement = if (settings.cardStyle == CardStyle.ELEVATED) Arrangement.spacedBy(8.dp) else Arrangement.spacedBy(0.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (isAtRoot && searchQuery.isBlank() && selectedCategory == FileCategory.ALL && quickLocations.isNotEmpty()) {
                        item(key = "ql_l", contentType = 99) {
                            QuickLocationsGridV4(quickLocations, settings.glassIntensity, onNavigateTo)
                            Spacer(Modifier.height(14.dp))
                            Text("All files", style = MaterialTheme.typography.titleMedium, color = palette.label, modifier = Modifier.padding(start = 6.dp, bottom = 8.dp))
                        }
                    }
                    itemsIndexed(entries, key = { _, it -> it.path }, contentType = { _, it -> if (it.isDirectory) 0 else 1 }) { idx, entry ->
                        val r = palette.cardRadius
                        val shape = when {
                            settings.cardStyle == CardStyle.ELEVATED -> RoundedCornerShape(r)
                            settings.cardStyle == CardStyle.MINIMAL -> RoundedCornerShape(0.dp)
                            idx == 0 && idx == entries.lastIndex -> RoundedCornerShape(r)
                            idx == 0 -> RoundedCornerShape(topStart = r, topEnd = r)
                            idx == entries.lastIndex -> RoundedCornerShape(bottomStart = r, bottomEnd = r)
                            else -> RoundedCornerShape(0.dp)
                        }
                        FileListRowV4(entry, settings, shape, settings.showDividers && settings.cardStyle != CardStyle.ELEVATED && idx < entries.lastIndex, compact, entry.path in selectedSet, selectedSet.isNotEmpty(), Modifier.animateItem(), { onEntryClick(entry) }, { onEntryLongClick(entry) })
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickLocationsGridV4(locations: List<QuickLocation>, intensity: GlassIntensity, onSelect: (String) -> Unit) {
    val palette = LocalSwiftPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("FAVORITES", style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary, modifier = Modifier.padding(start = 12.dp))
        locations.chunked(2).forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { loc ->
                    val interaction = remember { MutableInteractionSource() }
                    val pressed by interaction.collectIsPressedAsState()
                    val scale by animateFloatAsState(if (pressed) 0.965f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "qlScale")
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(palette.cardRadius),
                        intensity = intensity,
                        elevation = 2.dp,
                        modifier = Modifier.weight(1f).graphicsLayer { scaleX = scale; scaleY = scale }.clickable(interactionSource = interaction, indication = null) { onSelect(loc.path) }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(palette.iconRadius)).background(loc.color.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                                Icon(loc.icon, null, tint = loc.color, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(loc.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = palette.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RecentsScreenV4(
    files: List<FileEntry>,
    isLoading: Boolean,
    selectedSet: Set<String>,
    settings: AppSettings,
    onRefresh: () -> Unit,
    onEntryClick: (FileEntry) -> Unit,
    onEntryLongClick: (FileEntry) -> Unit
) {
    val palette = LocalSwiftPalette.current
    val grouped = remember(files) { files.groupBy { recentGroupLabel(it.lastModifiedMs) } }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Recents", style = MaterialTheme.typography.displaySmall, color = palette.label, modifier = Modifier.weight(1f))
            IconButton(onClick = onRefresh) { Icon(SwiftIcons.Refresh, "Refresh", tint = palette.accent, modifier = Modifier.size(21.dp)) }
        }
        if (isLoading && files.isEmpty()) LinearProgressIndicator(color = palette.accent, modifier = Modifier.fillMaxWidth().height(2.dp))
        if (!isLoading && files.isEmpty()) EmptyStateViewV4(SwiftIcons.Clock, "No Recent Files", "Recently saved photos, downloads, and audio appear here.")
        else LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 140.dp), modifier = Modifier.fillMaxSize()) {
            grouped.forEach { (header, groupItems) ->
                item(key = "rh_$header", contentType = 99) {
                    Text(header.uppercase(Locale.US), style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary, modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp))
                }
                itemsIndexed(groupItems, key = { _, it -> "r_${it.path}" }, contentType = { _, _ -> 1 }) { idx, entry ->
                    val r = palette.cardRadius
                    val shape = when {
                        idx == 0 && idx == groupItems.lastIndex -> RoundedCornerShape(r)
                        idx == 0 -> RoundedCornerShape(topStart = r, topEnd = r)
                        idx == groupItems.lastIndex -> RoundedCornerShape(bottomStart = r, bottomEnd = r)
                        else -> RoundedCornerShape(0.dp)
                    }
                    FileListRowV4(entry, settings, shape, settings.showDividers && idx < groupItems.lastIndex, false, entry.path in selectedSet, selectedSet.isNotEmpty(), Modifier, { onEntryClick(entry) }, { onEntryLongClick(entry) })
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileListRowV4(
    entry: FileEntry,
    settings: AppSettings,
    shape: RoundedCornerShape,
    showDivider: Boolean,
    compact: Boolean,
    selected: Boolean,
    selectionMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && palette.motionFeel != MotionFeel.REDUCED) 0.982f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "rowScale")
    val visual = remember(entry.isDirectory, entry.extension, palette) { fileVisualFor(entry, palette) }
    val rowBg = when {
        selected -> palette.accent.copy(alpha = 0.14f)
        settings.cardStyle == CardStyle.MINIMAL -> Color.Transparent
        else -> palette.bgCard
    }
    val vPad = if (compact) 6.dp else palette.rowVerticalPadDp.dp
    val iconSz = if (compact) 32.dp else palette.rowIconSizeDp.dp

    Surface(
        shape = shape, color = rowBg, shadowElevation = if (settings.cardStyle == CardStyle.ELEVATED) 2.dp else 0.dp,
        modifier = modifier.fillMaxWidth().graphicsLayer { scaleX = scale; scaleY = scale }
            .combinedClickable(interactionSource = interaction, indication = null, onClick = onClick, onLongClick = onLongClick)
    ) {
        Column {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = vPad), verticalAlignment = Alignment.CenterVertically) {
                FileThumbOrIconV4(entry, visual, iconSz, palette.iconRadius, settings.showThumbnails)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(displayName(entry, settings.showExtensions), style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = palette.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (!compact && settings.showMetadata) {
                        Spacer(Modifier.height(2.dp))
                        val date = formatDate(entry.lastModifiedMs, settings.dateFormat.pattern)
                        val metaText = if (entry.isDirectory) date.ifEmpty { "Folder" } else "${formatSize(entry.sizeBytes, settings)}  ·  $date"
                        Text(metaText, style = MaterialTheme.typography.labelMedium, color = palette.labelSecondary, maxLines = 1)
                    }
                }
                Spacer(Modifier.width(8.dp))
                if (selectionMode) {
                    Icon(if (selected) SwiftIcons.CheckCircle else SwiftIcons.CircleOutline, null, tint = if (selected) palette.accent else palette.labelTertiary, modifier = Modifier.size(22.dp))
                } else if (entry.isDirectory) {
                    Icon(SwiftIcons.ChevronRight, null, tint = palette.labelTertiary, modifier = Modifier.size(16.dp))
                }
            }
            if (showDivider) HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = iconSz + 26.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileGridTileV4(
    entry: FileEntry,
    settings: AppSettings,
    selected: Boolean,
    selectionMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && palette.motionFeel != MotionFeel.REDUCED) 0.96f else 1f, spring(stiffness = Spring.StiffnessMedium), label = "tileScale")
    val visual = remember(entry.isDirectory, entry.extension, palette) { fileVisualFor(entry, palette) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale }.clip(RoundedCornerShape(palette.cardRadius))
            .background(if (selected) palette.accent.copy(alpha = 0.14f) else Color.Transparent)
            .combinedClickable(interactionSource = interaction, indication = null, onClick = onClick, onLongClick = onLongClick)
            .padding(5.dp)
    ) {
        LiquidGlassSurface(shape = RoundedCornerShape(palette.cardRadius), intensity = settings.glassIntensity, modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
            FileThumbOrIconV4(entry, visual, 74.dp, palette.iconRadius, settings.showThumbnails, fillGrid = true)
            if (selectionMode) Icon(if (selected) SwiftIcons.CheckCircle else SwiftIcons.CircleOutline, null, tint = if (selected) palette.accent else Color.White, modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(22.dp))
        }
        Spacer(Modifier.height(5.dp))
        Text(displayName(entry, settings.showExtensions), style = MaterialTheme.typography.labelMedium, color = palette.label, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

@Composable
private fun FileThumbOrIconV4(entry: FileEntry, visual: FileVisual, size: Dp, corner: Dp, showThumbs: Boolean, fillGrid: Boolean = false) {
    val context = LocalContext.current
    val canThumb = showThumbs && !entry.isDirectory && ThumbnailCache.supports(entry.extension)
    var bitmap by remember(entry.path, entry.lastModifiedMs, canThumb) {
        mutableStateOf<Bitmap?>(if (canThumb) ThumbnailCache.getCached(entry.path, entry.lastModifiedMs) else null)
    }
    LaunchedEffect(entry.path, entry.lastModifiedMs, canThumb) {
        if (canThumb && bitmap == null) bitmap = ThumbnailCache.load(context, entry.path, entry.extension, entry.lastModifiedMs)
    }
    Box(
        modifier = (if (fillGrid) Modifier.fillMaxSize() else Modifier.size(size)).clip(RoundedCornerShape(corner)).background(if (bitmap != null) Color.Transparent else visual.bg),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(targetState = bitmap, animationSpec = tween(180), label = "thumbFade") { bmp ->
            if (bmp != null) Image(bmp.asImageBitmap(), entry.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            else Icon(visual.icon, null, tint = visual.tint, modifier = Modifier.size(if (fillGrid) 38.dp else 22.dp))
        }
    }
}

@Composable
private fun AppleSearchBarV4(query: String, onQueryChange: (String) -> Unit, placeholder: String, intensity: GlassIntensity, modifier: Modifier = Modifier) {
    val palette = LocalSwiftPalette.current
    LiquidGlassSurface(shape = RoundedCornerShape(14.dp), intensity = intensity, modifier = modifier.fillMaxWidth().height(42.dp)) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(SwiftIcons.Search, null, tint = palette.labelSecondary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                BasicTextField(value = query, onValueChange = onQueryChange, singleLine = true, textStyle = MaterialTheme.typography.bodyLarge.copy(color = palette.label), cursorBrush = SolidColor(palette.accent), modifier = Modifier.fillMaxWidth())
            }
            if (query.isNotEmpty()) IconButton(onClick = { onQueryChange("") }, modifier = Modifier.size(28.dp)) {
                Icon(SwiftIcons.Close, "Clear", tint = palette.labelSecondary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun FileInfoSheetContentV4(
    entry: FileEntry,
    meta: EntryMeta,
    apkInfo: ApkInfo?,
    settings: AppSettings,
    isPinned: Boolean,
    sha256: String?,
    hashing: Boolean,
    onTogglePin: () -> Unit,
    onComputeHash: () -> Unit,
    onCopyText: (String, String) -> Unit,
    onOpen: () -> Unit,
    onShare: () -> Unit,
    onHex: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalSwiftPalette.current
    val visual = remember(entry.isDirectory, entry.extension, palette) { fileVisualFor(entry, palette) }
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        FileThumbOrIconV4(entry, visual, 68.dp, 18.dp, settings.showThumbnails)
        Spacer(Modifier.height(10.dp))
        Text(entry.name, style = MaterialTheme.typography.titleMedium, color = palette.label, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoQuickAction("Open", SwiftIcons.FolderOutline, palette.accent, settings.glassIntensity, Modifier.weight(1f), onOpen)
            if (entry.isDirectory) InfoQuickAction(if (isPinned) "Unpin" else "Pin", if (isPinned) SwiftIcons.StarFilled else SwiftIcons.StarOutline, palette.orange, settings.glassIntensity, Modifier.weight(1f), onTogglePin)
            else {
                InfoQuickAction("Share", SwiftIcons.Share, palette.accent, settings.glassIntensity, Modifier.weight(1f), onShare)
                InfoQuickAction("HEX", SwiftIcons.Layers, palette.teal, settings.glassIntensity, Modifier.weight(1f), onHex)
            }
            InfoQuickAction("Rename", SwiftIcons.Edit, palette.accent, settings.glassIntensity, Modifier.weight(1f), onRename)
            InfoQuickAction("Delete", SwiftIcons.Trash, palette.red, settings.glassIntensity, Modifier.weight(1f), onDelete)
        }
        Spacer(Modifier.height(12.dp))
        LiquidGlassSurface(shape = RoundedCornerShape(palette.cardRadius), intensity = settings.glassIntensity, modifier = Modifier.fillMaxWidth()) {
            Column {
                InfoRow("Type", if (entry.isDirectory) "Folder" else entry.extension.uppercase(Locale.ROOT).ifEmpty { "File" })
                HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 16.dp))
                InfoRow(if (entry.isDirectory) "Items" else "Size", if (entry.isDirectory) (if (meta.childCount >= 0) "${meta.childCount} items" else "—") else formatSize(entry.sizeBytes, settings))
                HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 16.dp))
                InfoRow("Modified", formatFullDate(entry.lastModifiedMs))
                if (apkInfo != null) {
                    HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 16.dp))
                    InfoRow("Package", apkInfo.packageName)
                    HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 16.dp))
                    InfoRow("Version", "${apkInfo.versionName} (${apkInfo.versionCode}) · API ${apkInfo.minSdk}+")
                }
                if (!entry.isDirectory) {
                    HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 16.dp))
                    Row(modifier = Modifier.fillMaxWidth().clickable { if (sha256 != null) onCopyText("SHA-256", sha256) else onComputeHash() }.padding(horizontal = 16.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SHA-256", style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
                            Text(when { hashing -> "Computing…"; sha256 != null -> sha256.take(24) + "…"; else -> "Tap to verify" }, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = if (sha256 != null) FontFamily.Monospace else FontFamily.Default), color = palette.label)
                        }
                        Text(if (sha256 != null) "Copy" else "Verify", style = MaterialTheme.typography.labelLarge, color = palette.accentText)
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = palette.separator, modifier = Modifier.padding(start = 16.dp))
                Row(modifier = Modifier.fillMaxWidth().clickable { onCopyText("Path", entry.path) }.padding(horizontal = 16.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BatchRenameSheet(paths: List<String>, glassIntensity: GlassIntensity, onDismiss: () -> Unit, onApply: (BatchRenameMode, String, String) -> Unit) {
    val palette = LocalSwiftPalette.current
    var mode by remember { mutableStateOf(BatchRenameMode.PREFIX) }
    var arg1 by remember { mutableStateOf("") }
    var arg2 by remember { mutableStateOf("") }
    val sampleOriginal = remember(paths) { File(paths.first()).name }
    val samplePreview = AdvancedTools.previewBatchName(sampleOriginal, mode, arg1, arg2, 0)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = palette.bgGrouped) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Batch Rename (${paths.size})", style = MaterialTheme.typography.headlineSmall, color = palette.label)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BatchRenameMode.entries.forEach { m ->
                    val act = m == mode
                    Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).background(if (act) palette.accent else palette.bgPill).clickable { mode = m }.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(m.label, style = MaterialTheme.typography.labelMedium, color = if (act) Color.White else palette.label)
                    }
                }
            }
            OutlinedTextField(value = arg1, onValueChange = { arg1 = it }, label = { Text(when (mode) { BatchRenameMode.PREFIX -> "Prefix"; BatchRenameMode.SUFFIX -> "Suffix"; BatchRenameMode.REPLACE -> "Find"; BatchRenameMode.NUMBER -> "Base name" }) }, singleLine = true, modifier = Modifier.fillMaxWidth())
            if (mode == BatchRenameMode.REPLACE) OutlinedTextField(value = arg2, onValueChange = { arg2 = it }, label = { Text("Replace with") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            LiquidGlassSurface(shape = RoundedCornerShape(palette.cardRadius), intensity = glassIntensity, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("LIVE PREVIEW", style = MaterialTheme.typography.labelSmall, color = palette.labelSecondary)
                    Text("$sampleOriginal  →  $samplePreview", style = MaterialTheme.typography.bodyMedium, color = palette.accentText, maxLines = 2)
                }
            }
            Button(onClick = { onApply(mode, arg1, arg2) }, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = palette.accentFill), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Rename ${paths.size} Items")
            }
        }
    }
}

@Composable
private fun ActionPillItem(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 6.dp)) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
    }
}

@Composable
private fun InfoQuickAction(label: String, icon: ImageVector, tint: Color, intensity: GlassIntensity, modifier: Modifier = Modifier, onClick: () -> Unit) {
    LiquidGlassSurface(shape = RoundedCornerShape(14.dp), intensity = intensity, modifier = modifier.clickable(onClick = onClick)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
            Icon(icon, null, tint = tint, modifier = Modifier.size(19.dp))
            Spacer(Modifier.height(3.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val palette = LocalSwiftPalette.current
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = palette.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun EmptyStateViewV4(icon: ImageVector, title: String, subtitle: String) {
    val palette = LocalSwiftPalette.current
    Column(modifier = Modifier.fillMaxSize().padding(36.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Box(modifier = Modifier.size(64.dp).clip(RoundedCornerShape(18.dp)).background(palette.bgPill), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = palette.labelSecondary, modifier = Modifier.size(30.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = palette.label)
        Spacer(Modifier.height(6.dp))
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary, textAlign = TextAlign.Center)
    }
}

@Composable
private fun StoragePermissionScreen(glassIntensity: GlassIntensity, onGrantClick: () -> Unit) {
    val palette = LocalSwiftPalette.current
    LiquidGlassBackdrop {
        Box(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(28.dp), contentAlignment = Alignment.Center) {
            LiquidGlassSurface(shape = RoundedCornerShape(28.dp), intensity = glassIntensity, elevation = 10.dp, modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp)) {
                Column(modifier = Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(72.dp).clip(RoundedCornerShape(20.dp)).background(palette.accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                        Icon(SwiftIcons.FolderFilled, null, tint = palette.accent, modifier = Modifier.size(40.dp))
                    }
                    Spacer(Modifier.height(18.dp))
                    Text("Welcome to SwiftFile", style = MaterialTheme.typography.headlineSmall, color = palette.label, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(10.dp))
                    Text("100% offline file manager with zero internet permission, Liquid Glass UI, built-in music player, viewers, and archive tools.", style = MaterialTheme.typography.bodyMedium, color = palette.labelSecondary, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(24.dp))
                    GlassButton(
                        text = "Allow File Access",
                        onClick = onGrantClick,
                        intensity = glassIntensity,
                        tinted = true,
                        height = 50.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun TextInputDialog(title: String, initialText: String, selectStem: Boolean, confirmLabel: String, placeholder: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val palette = LocalSwiftPalette.current
    val focusRequester = remember { FocusRequester() }
    val initRange = remember(initialText, selectStem) {
        if (selectStem && initialText.isNotEmpty()) {
            val dot = initialText.lastIndexOf('.')
            TextRange(0, if (dot > 0) dot else initialText.length)
        } else TextRange(initialText.length)
    }
    var value by remember { mutableStateOf(TextFieldValue(initialText, initRange)) }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss, containerColor = palette.bgElevated,
        title = { Text(title, color = palette.label) },
        text = {
            OutlinedTextField(
                value = value, onValueChange = { value = it }, placeholder = { Text(placeholder) },
                singleLine = true, shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (value.text.isNotBlank()) onConfirm(value.text.trim()) }),
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
            )
        },
        confirmButton = { TextButton(enabled = value.text.isNotBlank(), onClick = { onConfirm(value.text.trim()) }) { Text(confirmLabel, color = palette.accentText, fontWeight = FontWeight.SemiBold) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = palette.labelSecondary) } }
    )
}
