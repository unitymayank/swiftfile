package com.swiftfile.app

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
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
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.swiftfile.app.data.ClipboardMode
import com.swiftfile.app.data.EntryMeta
import com.swiftfile.app.data.FastTransferEngine
import com.swiftfile.app.data.FileCategory
import com.swiftfile.app.data.FileEntry
import com.swiftfile.app.data.SortOrder
import com.swiftfile.app.data.StorageSnapshot
import com.swiftfile.app.data.TransferProgress
import com.swiftfile.app.ui.theme.SwiftFileTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.DateFormat
import java.util.Date
import java.util.Locale

// Hoisted shapes & animation specs to avoid per-frame / per-row allocations
private val ShapeCard = RoundedCornerShape(16.dp)
private val ShapeRow = RoundedCornerShape(14.dp)
private val ShapeBadge = RoundedCornerShape(10.dp)
private val ShapeInput = RoundedCornerShape(14.dp)
private val ShapeDialogInput = RoundedCornerShape(12.dp)
private val ShapePill = RoundedCornerShape(24.dp)
private val ShapeChip = RoundedCornerShape(20.dp)
private val ShapeBreadcrumb = RoundedCornerShape(8.dp)
private val ShapeButton = RoundedCornerShape(14.dp)
private val ShapeDialog = RoundedCornerShape(24.dp)

private val BreadcrumbPadding = PaddingValues(horizontal = 16.dp)
private val ListItemPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp)

private val RowFadeInSpec = spring<Float>(stiffness = Spring.StiffnessMediumLow)
private val RowFadeOutSpec = spring<Float>(stiffness = Spring.StiffnessMedium)
private val RowPlacementSpec = spring<androidx.compose.ui.unit.IntOffset>(
    dampingRatio = 0.85f,
    stiffness = Spring.StiffnessMediumLow
)
private val RowPressSpec = spring<Float>(dampingRatio = 0.8f, stiffness = Spring.StiffnessMedium)
private val StorageFractionSpec = spring<Float>(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow)
private val BannerFadeIn = fadeIn(spring(stiffness = Spring.StiffnessMediumLow))
private val BannerExpand = expandVertically(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow))
private val BannerFadeOut = fadeOut(spring(stiffness = Spring.StiffnessMedium))
private val BannerShrink = shrinkVertically(spring(stiffness = Spring.StiffnessMedium))
private val PillEnter = slideInVertically(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) { it } +
    fadeIn(spring(stiffness = Spring.StiffnessMediumLow))
private val PillExit = slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { it } +
    fadeOut(spring(stiffness = Spring.StiffnessMedium))

private val StringSetSaver = Saver<Set<String>, ArrayList<String>>(
    save = { ArrayList(it) },
    restore = { it.toSet() }
)
private val StringListSaver = Saver<List<String>, ArrayList<String>>(
    save = { ArrayList(it) },
    restore = { it.toList() }
)

private val MIME_FALLBACKS = mapOf(
    "apk" to "application/vnd.android.package-archive",
    "mkv" to "video/x-matroska",
    "flac" to "audio/flac",
    "opus" to "audio/ogg",
    "heic" to "image/heic",
    "heif" to "image/heif",
    "md" to "text/markdown",
    "json" to "application/json",
    "7z" to "application/x-7z-compressed",
    "rar" to "application/vnd.rar",
    "webp" to "image/webp",
    "svg" to "image/svg+xml"
)

private data class BadgeStyle(val bg: Color, val fg: Color)

// Verified WCAG AA (>= 4.5:1) badge colors for both light and dark surfaces (including selected rows)
private val DirBadgeLight = BadgeStyle(Color(0xFF0062C4).copy(alpha = 0.12f), Color(0xFF0062C4))
private val ImgBadgeLight = BadgeStyle(Color(0xFF1B6B22).copy(alpha = 0.12f), Color(0xFF1B6B22))
private val VidBadgeLight = BadgeStyle(Color(0xFF6A1B9A).copy(alpha = 0.12f), Color(0xFF6A1B9A))
private val AudBadgeLight = BadgeStyle(Color(0xFFB04700).copy(alpha = 0.12f), Color(0xFFB04700))
private val ApkBadgeLight = BadgeStyle(Color(0xFF00636B).copy(alpha = 0.12f), Color(0xFF00636B))
private val FileBadgeLight = BadgeStyle(Color(0xFF4A505E).copy(alpha = 0.12f), Color(0xFF4A505E))

private val DirBadgeDark = BadgeStyle(Color(0xFF70B5FF).copy(alpha = 0.18f), Color(0xFF70B5FF))
private val ImgBadgeDark = BadgeStyle(Color(0xFF6CD47A).copy(alpha = 0.18f), Color(0xFF6CD47A))
private val VidBadgeDark = BadgeStyle(Color(0xFFCF96FF).copy(alpha = 0.18f), Color(0xFFCF96FF))
private val AudBadgeDark = BadgeStyle(Color(0xFFFFB067).copy(alpha = 0.18f), Color(0xFFFFB067))
private val ApkBadgeDark = BadgeStyle(Color(0xFF5CE1EC).copy(alpha = 0.18f), Color(0xFF5CE1EC))
private val FileBadgeDark = BadgeStyle(Color(0xFFB8C0CC).copy(alpha = 0.18f), Color(0xFFB8C0CC))

private fun badgeStyleFor(entry: FileEntry, isDark: Boolean): BadgeStyle = when {
    entry.isDirectory -> if (isDark) DirBadgeDark else DirBadgeLight
    entry.extension in FileCategory.IMAGE_EXTS -> if (isDark) ImgBadgeDark else ImgBadgeLight
    entry.extension in FileCategory.VIDEO_EXTS -> if (isDark) VidBadgeDark else VidBadgeLight
    entry.extension in FileCategory.AUDIO_EXTS -> if (isDark) AudBadgeDark else AudBadgeLight
    entry.extension == "apk" -> if (isDark) ApkBadgeDark else ApkBadgeLight
    else -> if (isDark) FileBadgeDark else FileBadgeLight
}

private enum class FloatingPillState { NONE, SELECTION, CLIPBOARD }

private fun resolveMimeType(extension: String): String {
    val ext = extension.lowercase(Locale.ROOT)
    if (ext.isEmpty()) return "*/*"
    return MIME_FALLBACKS[ext]
        ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
        ?: "*/*"
}

private fun validateEntryName(raw: String): String? {
    val clean = raw.trim()
    if (clean.isEmpty()) return "Name cannot be empty"
    if (clean == "." || clean == "..") return "Invalid name"
    for (ch in clean) {
        if (ch < ' ' || ch in "/\\:*?\"<>|") return "Contains invalid character"
    }
    if (clean.toByteArray(Charsets.UTF_8).size > 255) return "Name is too long"
    return null
}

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
}

private fun hasStorageAccess(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Environment.isExternalStorageManager()
    } else {
        val read = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        val write = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        read && write
    }
}

private suspend fun openFileWithSystem(context: Context, entry: FileEntry) {
    val authority = "${context.packageName}.fileprovider"
    val prepared = withContext(Dispatchers.IO) {
        val file = File(entry.path)
        if (!file.exists() || !file.canRead()) {
            return@withContext Result.failure<Pair<Uri, String>>(SecurityException("unreadable"))
        }
        try {
            val uri = FileProvider.getUriForFile(context, authority, file)
            val mime = resolveMimeType(entry.extension)
            Result.success(uri to mime)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    val (uri, mime) = prepared.getOrElse { err ->
        val msg = when (err) {
            is IllegalArgumentException -> "Cannot share this file location"
            is SecurityException -> "File is not accessible"
            else -> "No app can open this file"
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, mime)
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, entry.name).apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No app can open this file", Toast.LENGTH_SHORT).show()
    } catch (_: SecurityException) {
        Toast.makeText(context, "Permission denied to open this file", Toast.LENGTH_SHORT).show()
    }
}

private suspend fun shareFilesWithSystem(context: Context, paths: List<String>) {
    val authority = "${context.packageName}.fileprovider"
    val urisAndTypes = withContext(Dispatchers.IO) {
        val uris = ArrayList<Uri>(paths.size)
        val mimes = HashSet<String>()
        var skippedDirs = 0
        for (p in paths) {
            val f = File(p)
            if (f.isDirectory) {
                skippedDirs++
                continue
            }
            if (!f.exists() || !f.canRead()) continue
            runCatching {
                val uri = FileProvider.getUriForFile(context, authority, f)
                uris.add(uri)
                val dot = f.name.lastIndexOf('.')
                val ext = if (dot > 0 && dot < f.name.lastIndex) f.name.substring(dot + 1) else ""
                mimes.add(resolveMimeType(ext))
            }
        }
        Triple(uris, mimes, skippedDirs)
    }
    val (uris, mimes, skippedDirs) = urisAndTypes
    if (uris.isEmpty()) {
        val msg = if (skippedDirs > 0) "Folders cannot be shared directly" else "No readable files to share"
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        return
    }
    val commonMime = if (mimes.size == 1) mimes.first() else "*/*"
    try {
        val intent = if (uris.size == 1) {
            Intent(Intent.ACTION_SEND).apply {
                type = commonMime
                putExtra(Intent.EXTRA_STREAM, uris[0])
                clipData = ClipData.newRawUri(null, uris[0])
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            val clip = ClipData.newRawUri(null, uris[0]).apply {
                for (i in 1 until uris.size) addItem(ClipData.Item(uris[i]))
            }
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = commonMime
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                clipData = clip
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        val chooser = Intent.createChooser(intent, "Share").apply {
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No app available to share", Toast.LENGTH_SHORT).show()
    } catch (_: SecurityException) {
        Toast.makeText(context, "Permission denied to share files", Toast.LENGTH_SHORT).show()
    }
}

@OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)
@Composable
fun SwiftFileApp(initialPath: String) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasAccess by remember { mutableStateOf(hasStorageAccess(context)) }
    val legacyPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        hasAccess = hasStorageAccess(context)
    }

    // Re-check permission whenever returning from system Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasAccess = hasStorageAccess(context)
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
                        val intent = Intent(
                            Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    } catch (_: Exception) {
                        try {
                            context.startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
                        } catch (_: Exception) {
                            Toast.makeText(context, "Could not open storage settings", Toast.LENGTH_SHORT).show()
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

    var currentPath by rememberSaveable { mutableStateOf(initialPath) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sortOrder by rememberSaveable { mutableStateOf(SortOrder.NAME) }
    var sortAscending by rememberSaveable { mutableStateOf(true) }
    var selectedCategory by rememberSaveable { mutableStateOf(FileCategory.ALL) }
    var showHidden by rememberSaveable { mutableStateOf(false) }
    var refreshTick by remember { mutableIntStateOf(0) }

    var entries by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var searchResults by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var selectedPaths by rememberSaveable(stateSaver = StringSetSaver) { mutableStateOf(emptySet()) }
    var clipboardPaths by rememberSaveable(stateSaver = StringListSaver) { mutableStateOf(emptyList()) }
    var clipboardMode by rememberSaveable { mutableStateOf(ClipboardMode.COPY) }
    var storageSnapshot by remember { mutableStateOf(StorageSnapshot()) }
    var transfer by remember { mutableStateOf(TransferProgress()) }
    var transferJob by remember { mutableStateOf<Job?>(null) }
    var isDirLoading by remember { mutableStateOf(true) }
    var isSearchLoading by remember { mutableStateOf(false) }
    val isLoading = isDirLoading || isSearchLoading

    // Dialog states
    var showNewFolderDialog by rememberSaveable { mutableStateOf(false) }
    var showRenameDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    var showInfoDialog by rememberSaveable { mutableStateOf(false) }

    // Refresh directory & storage snapshot when returning from another app
    DisposableEffect(lifecycleOwner) {
        var resumedOnce = false
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (resumedOnce) {
                    refreshTick++
                } else {
                    resumedOnce = true
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val listState = rememberLazyListState()
    val breadcrumbState = rememberLazyListState()
    val parentPath = remember(currentPath) { File(currentPath).parent }
    val folderTitle = remember(currentPath, initialPath) {
        if (currentPath == initialPath) "Files"
        else File(currentPath).name.ifEmpty { "Storage" }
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

    LaunchedEffect(breadcrumbs.size) {
        if (breadcrumbs.isNotEmpty()) {
            breadcrumbState.animateScrollToItem(breadcrumbs.lastIndex)
        }
    }

    LaunchedEffect(currentPath, sortOrder, sortAscending, showHidden, refreshTick) {
        isDirLoading = true
        try {
            storageSnapshot = FastTransferEngine.readStorageSnapshot(currentPath)
            entries = FastTransferEngine.listDirectory(currentPath, sortOrder, showHidden, sortAscending)
        } finally {
            isDirLoading = false
        }
    }

    LaunchedEffect(currentPath, showHidden, refreshTick) {
        snapshotFlow { searchQuery.trim() }
            .debounce(120)
            .distinctUntilChanged()
            .collectLatest { q ->
                if (q.isEmpty()) {
                    searchResults = emptyList()
                    isSearchLoading = false
                    return@collectLatest
                }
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

    val visibleEntries = remember(entries, searchResults, searchQuery, selectedCategory) {
        val base = if (searchQuery.isBlank()) entries else searchResults
        if (selectedCategory == FileCategory.ALL) base
        else base.filter { selectedCategory.matches(it) }
    }

    BackHandler(enabled = selectedPaths.isNotEmpty() || (parentPath != null && currentPath != initialPath)) {
        if (selectedPaths.isNotEmpty()) {
            selectedPaths = emptySet()
        } else if (parentPath != null) {
            currentPath = parentPath
            selectedCategory = FileCategory.ALL
        }
    }

    val showStorageCard = storageSnapshot.totalBytes > 0L && LocalConfiguration.current.screenHeightDp >= 500
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val pillState = when {
        selectedPaths.isNotEmpty() -> FloatingPillState.SELECTION
        clipboardPaths.isNotEmpty() && !transfer.active -> FloatingPillState.CLIPBOARD
        else -> FloatingPillState.NONE
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (selectedPaths.isEmpty()) folderTitle else "${selectedPaths.size} selected",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    if (selectedPaths.isNotEmpty()) {
                        val allSelected = visibleEntries.isNotEmpty() && selectedPaths.size >= visibleEntries.size
                        TextButton(onClick = {
                            selectedPaths = if (allSelected) {
                                emptySet()
                            } else {
                                visibleEntries.mapTo(HashSet(visibleEntries.size)) { it.path }
                            }
                        }) {
                            Text(if (allSelected) "None" else "All")
                        }
                        TextButton(onClick = { selectedPaths = emptySet() }) {
                            Text("Cancel")
                        }
                    } else {
                        TextButton(
                            onClick = { showNewFolderDialog = true },
                            modifier = Modifier.semantics { contentDescription = "New folder" }
                        ) {
                            Text("New")
                        }
                        TextButton(
                            onClick = {
                                val next = SortOrder.entries[(sortOrder.ordinal + 1) % SortOrder.entries.size]
                                sortOrder = next
                                sortAscending = (next == SortOrder.NAME)
                            },
                            modifier = Modifier.semantics {
                                stateDescription = "Sorted by ${sortOrder.label}, ${if (sortAscending) "ascending" else "descending"}. Tap to change sort field."
                            }
                        ) {
                            Text(sortOrder.label)
                        }
                        TextButton(
                            onClick = { sortAscending = !sortAscending },
                            modifier = Modifier.semantics {
                                contentDescription = if (sortAscending) "Sort ascending" else "Sort descending"
                            }
                        ) {
                            Text(if (sortAscending) "↑" else "↓")
                        }
                        TextButton(
                            onClick = { showHidden = !showHidden },
                            modifier = Modifier.semantics {
                                stateDescription = if (showHidden) "Hidden files shown" else "Hidden files hidden"
                            }
                        ) {
                            Text(
                                text = "Hidden",
                                color = if (showHidden) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
            ) {
                // Isolated transfer banner so progress ticks don't recompose the entire list screen
                TransferBanner(
                    transferProvider = { transfer },
                    onCancel = { transferJob?.cancel() }
                )

                // O(1) StatFs Storage Meter Card (auto-hidden in compact landscape / split-screen)
                if (showStorageCard) {
                    StorageMeterCard(
                        snapshot = storageSnapshot,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                // Interactive Breadcrumb Bar
                LazyRow(
                    state = breadcrumbState,
                    contentPadding = BreadcrumbPadding,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(
                        items = breadcrumbs,
                        key = { it.second },
                        contentType = { 0 }
                    ) { (label, path) ->
                        val isCurrent = path == currentPath
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .clip(ShapeBreadcrumb)
                                    .clickable(enabled = !isCurrent) {
                                        currentPath = path
                                        selectedPaths = emptySet()
                                        searchQuery = ""
                                    }
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isCurrent) MaterialTheme.colorScheme.onBackground
                                    else MaterialTheme.colorScheme.primary
                                )
                            }
                            if (!isCurrent) {
                                Text(
                                    text = "›",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .padding(horizontal = 2.dp)
                                        .clearAndSetSemantics {}
                                )
                            }
                        }
                    }
                }

                // Search bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search files and folders") },
                    singleLine = true,
                    shape = ShapeInput,
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            TextButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.semantics { contentDescription = "Clear search" }
                            ) {
                                Text("×", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )

                // Category quick-filter pills (plain horizontalScroll Row for fixed 6 items)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FileCategory.entries.forEach { cat ->
                        val active = cat == selectedCategory
                        Box(
                            modifier = Modifier
                                .heightIn(min = 44.dp)
                                .clip(ShapeChip)
                                .clickable { selectedCategory = cat }
                                .semantics {
                                    selected = active
                                    role = Role.Tab
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = ShapeChip,
                                color = if (active) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = cat.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                // Slim reserved loading slot (no layout jump when loading starts/stops)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                ) {
                    if (isLoading) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxSize())
                    }
                }

                if (!isLoading && visibleEntries.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = when {
                                searchQuery.isNotBlank() -> "No matching files"
                                selectedCategory != FileCategory.ALL -> "No ${selectedCategory.label.lowercase(Locale.ROOT)} here"
                                else -> "This folder is empty"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(8.dp))
                        when {
                            searchQuery.isNotBlank() -> {
                                TextButton(onClick = { searchQuery = "" }) {
                                    Text("Clear search")
                                }
                            }
                            selectedCategory != FileCategory.ALL -> {
                                TextButton(onClick = { selectedCategory = FileCategory.ALL }) {
                                    Text("Show all")
                                }
                            }
                            else -> {
                                TextButton(onClick = { showNewFolderDialog = true }) {
                                    Text("New folder")
                                }
                            }
                        }
                    }
                } else {
                    val listBottomPad = navBarBottom + if (pillState != FloatingPillState.NONE) 96.dp else 16.dp
                    val contentPadding = remember(listBottomPad) {
                        if (listBottomPad == 16.dp) ListItemPadding
                        else PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = listBottomPad)
                    }
                    LazyColumn(
                        state = listState,
                        contentPadding = contentPadding,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = visibleEntries,
                            key = { it.path },
                            contentType = { if (it.isDirectory) 0 else 1 }
                        ) { entry ->
                            FileRow(
                                entry = entry,
                                isSelected = { entry.path in selectedPaths },
                                modifier = Modifier.animateItem(
                                    fadeInSpec = RowFadeInSpec,
                                    fadeOutSpec = RowFadeOutSpec,
                                    placementSpec = RowPlacementSpec
                                ),
                                onClick = {
                                    if (selectedPaths.isNotEmpty()) {
                                        selectedPaths = if (entry.path in selectedPaths) {
                                            selectedPaths - entry.path
                                        } else {
                                            selectedPaths + entry.path
                                        }
                                    } else if (entry.isDirectory) {
                                        currentPath = entry.path
                                        searchQuery = ""
                                        selectedCategory = FileCategory.ALL
                                    } else {
                                        scope.launch { openFileWithSystem(context, entry) }
                                    }
                                },
                                onLongClick = {
                                    selectedPaths = if (entry.path in selectedPaths) {
                                        selectedPaths - entry.path
                                    } else {
                                        selectedPaths + entry.path
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Single AnimatedContent so selection & clipboard pills never collide
            AnimatedContent(
                targetState = pillState,
                transitionSpec = { PillEnter togetherWith PillExit },
                label = "floatingPill",
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(bottom = 16.dp, start = 16.dp, end = 16.dp)
            ) { state ->
                when (state) {
                    FloatingPillState.SELECTION -> {
                        Surface(
                            shape = ShapePill,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = {
                                    clipboardPaths = selectedPaths.toList()
                                    clipboardMode = ClipboardMode.COPY
                                    selectedPaths = emptySet()
                                }) { Text("Copy") }

                                TextButton(onClick = {
                                    clipboardPaths = selectedPaths.toList()
                                    clipboardMode = ClipboardMode.MOVE
                                    selectedPaths = emptySet()
                                }) { Text("Move") }

                                TextButton(onClick = {
                                    val paths = selectedPaths.toList()
                                    selectedPaths = emptySet()
                                    scope.launch { shareFilesWithSystem(context, paths) }
                                }) { Text("Share") }

                                if (selectedPaths.size == 1) {
                                    TextButton(onClick = { showInfoDialog = true }) { Text("Info") }
                                    TextButton(onClick = { showRenameDialog = true }) { Text("Rename") }
                                }

                                TextButton(onClick = { showDeleteConfirm = true }) {
                                    Text("Delete", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                    FloatingPillState.CLIPBOARD -> {
                        Surface(
                            shape = ShapePill,
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 6.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${clipboardPaths.size} ready to ${if (clipboardMode == ClipboardMode.MOVE) "move" else "copy"}",
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                TextButton(onClick = {
                                    if (transferJob?.isActive == true) return@TextButton
                                    val itemsToTransfer = clipboardPaths
                                    val isMove = clipboardMode == ClipboardMode.MOVE
                                    clipboardPaths = emptyList()
                                    transferJob = scope.launch {
                                        var last = TransferProgress()
                                        var cancelled = false
                                        var failed = false
                                        try {
                                            if (isMove) {
                                                val allSameParent = withContext(Dispatchers.IO) {
                                                    val targetCanon = runCatching { File(currentPath).canonicalPath }.getOrNull()
                                                    targetCanon != null && itemsToTransfer.all { p ->
                                                        runCatching { File(p).parentFile?.canonicalPath == targetCanon }.getOrDefault(false)
                                                    }
                                                }
                                                if (allSameParent) {
                                                    Toast.makeText(context, "Already in this folder", Toast.LENGTH_SHORT).show()
                                                    return@launch
                                                }
                                            }
                                            FastTransferEngine.transferBatch(
                                                sourcePaths = itemsToTransfer,
                                                targetDirPath = currentPath,
                                                move = isMove
                                            ).collect { progress ->
                                                last = progress
                                                transfer = progress
                                            }
                                        } catch (_: CancellationException) {
                                            cancelled = true
                                        } catch (e: Exception) {
                                            failed = true
                                            Toast.makeText(
                                                context,
                                                e.message ?: "Transfer failed",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        } finally {
                                            transfer = TransferProgress()
                                            transferJob = null
                                            refreshTick++
                                        }
                                        if (!cancelled && !failed) {
                                            val msg = when {
                                                last.failedCount > 0 -> last.lastError
                                                    ?: "${last.failedCount} item(s) failed"
                                                isMove -> "Moved ${last.filesDone} item(s)"
                                                else -> "Copied ${last.filesDone} item(s)"
                                            }
                                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }) {
                                    Text("Paste here", fontWeight = FontWeight.SemiBold)
                                }
                                TextButton(onClick = { clipboardPaths = emptyList() }) {
                                    Text("Clear", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    FloatingPillState.NONE -> Unit
                }
            }
        }
    }

    if (showNewFolderDialog) {
        TextInputDialog(
            title = "New folder",
            initialText = "",
            confirmLabel = "Create",
            placeholder = "Folder name",
            selectStem = false,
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
        val isDir = remember(targetPath, entries, searchResults) {
            entries.firstOrNull { it.path == targetPath }?.isDirectory
                ?: searchResults.firstOrNull { it.path == targetPath }?.isDirectory
                ?: false
        }
        TextInputDialog(
            title = "Rename",
            initialText = currentName,
            confirmLabel = "Rename",
            placeholder = "New name",
            selectStem = !isDir,
            onDismiss = { showRenameDialog = false },
            onConfirm = { newName ->
                showRenameDialog = false
                scope.launch {
                    val ok = FastTransferEngine.renameEntry(targetPath, newName)
                    if (!ok) Toast.makeText(context, "Could not rename item", Toast.LENGTH_SHORT).show()
                    selectedPaths = emptySet()
                    refreshTick++
                }
            }
        )
    }

    if (showInfoDialog && selectedPaths.size == 1) {
        val targetPath = selectedPaths.first()
        val entry = remember(targetPath, entries, searchResults) {
            entries.firstOrNull { it.path == targetPath }
                ?: searchResults.firstOrNull { it.path == targetPath }
        }
        if (entry != null) {
            FileInfoDialog(
                entry = entry,
                onDismiss = { showInfoDialog = false }
            )
        } else {
            showInfoDialog = false
        }
    }

    if (showDeleteConfirm && selectedPaths.isNotEmpty()) {
        val count = selectedPaths.size
        val singleName = remember(selectedPaths) {
            if (selectedPaths.size == 1) File(selectedPaths.first()).name else null
        }
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text(
                    if (singleName != null) "Delete \"$singleName\"?"
                    else "Delete $count items?"
                )
            },
            text = { Text("This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    val toDelete = selectedPaths.toList()
                    showDeleteConfirm = false
                    selectedPaths = emptySet()
                    scope.launch {
                        var failed = 0
                        toDelete.forEach { path ->
                            if (!FastTransferEngine.deleteEntry(File(path))) {
                                failed++
                            }
                        }
                        if (failed > 0) {
                            Toast.makeText(
                                context,
                                "Could not delete $failed item(s)",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        refreshTick++
                    }
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun TransferBanner(
    transferProvider: () -> TransferProgress,
    onCancel: () -> Unit
) {
    val transfer = transferProvider()
    AnimatedVisibility(
        visible = transfer.active,
        enter = BannerFadeIn + BannerExpand,
        exit = BannerFadeOut + BannerShrink
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${if (transfer.isMove) "Moving" else "Copying"} ${transfer.fileName} (${transfer.filesDone}/${transfer.totalFiles})",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (transfer.bytesPerSecond > 0L) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${FastTransferEngine.formatBytes(transfer.bytesPerSecond)}/s",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    TextButton(
                        onClick = onCancel,
                        modifier = Modifier.heightIn(min = 44.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                LinearProgressIndicator(
                    progress = { transferProvider().fraction },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun StorageMeterCard(
    snapshot: StorageSnapshot,
    modifier: Modifier = Modifier
) {
    val animatedFractionState = animateFloatAsState(
        targetValue = snapshot.usedFraction,
        animationSpec = StorageFractionSpec,
        label = "storageFraction"
    )
    val usedText = remember(snapshot.usedBytes) { FastTransferEngine.formatBytes(snapshot.usedBytes) }
    val freeText = remember(snapshot.freeBytes) { FastTransferEngine.formatBytes(snapshot.freeBytes) }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val fillColor = MaterialTheme.colorScheme.primary

    Surface(
        shape = ShapeCard,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Device storage",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "$freeText free",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .semantics {
                        progressBarRangeInfo = ProgressBarRangeInfo(snapshot.usedFraction, 0f..1f)
                        contentDescription = "Storage usage: $usedText used, $freeText free"
                    }
                    .drawBehind {
                        val radius = CornerRadius(size.height / 2f, size.height / 2f)
                        drawRoundRect(color = trackColor, cornerRadius = radius)
                        val fillWidth = (size.width * animatedFractionState.value).coerceIn(0f, size.width)
                        if (fillWidth > 0f) {
                            drawRoundRect(
                                color = fillColor,
                                size = Size(fillWidth, size.height),
                                cornerRadius = radius
                            )
                        }
                    }
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "$usedText used",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StoragePermissionScreen(onGrantClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = ShapeDialog,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "SwiftFile",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Allow storage access to browse, search, copy, and move your files at full speed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onGrantClick,
                    shape = ShapeButton,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Allow access")
                }
            }
        }
    }
}

@Composable
private fun FileInfoDialog(
    entry: FileEntry,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var meta by remember(entry.path) { mutableStateOf<EntryMeta?>(null) }

    LaunchedEffect(entry.path) {
        meta = FastTransferEngine.readEntryMeta(entry.path)
    }

    val modifiedText = remember(entry.lastModifiedMs) {
        if (entry.lastModifiedMs > 0L) {
            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(entry.lastModifiedMs))
        } else "Unknown"
    }
    val sizeText = remember(entry.sizeBytes) {
        "${FastTransferEngine.formatBytes(entry.sizeBytes)} (${entry.sizeBytes} bytes)"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = entry.name,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Type: ${if (entry.isDirectory) "Folder" else if (entry.extension.isNotEmpty()) entry.extension.uppercase(Locale.ROOT) else "File"}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = if (entry.isDirectory) {
                        val count = meta?.childCount
                        if (count != null && count >= 0) "Items: $count" else "Items: …"
                    } else "Size: $sizeText",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "Modified: $modifiedText",
                    style = MaterialTheme.typography.bodySmall
                )
                meta?.let { m ->
                    val flags = buildList {
                        if (m.readable) add("Readable")
                        if (m.writable) add("Writable")
                        if (m.hidden) add("Hidden")
                    }.joinToString(", ").ifEmpty { "Restricted" }
                    Text(
                        text = "Access: $flags",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    text = "Path: ${entry.path}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                clipboardManager.setText(AnnotatedString(entry.path))
                Toast.makeText(context, "Path copied", Toast.LENGTH_SHORT).show()
            }) {
                Text("Copy path")
            }
        }
    )
}

@Composable
private fun TextInputDialog(
    title: String,
    initialText: String,
    confirmLabel: String,
    placeholder: String,
    selectStem: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val initialSelection = remember(initialText, selectStem) {
        if (selectStem && initialText.isNotEmpty()) {
            val dot = initialText.lastIndexOf('.')
            val end = if (dot > 0) dot else initialText.length
            TextRange(0, end)
        } else {
            TextRange(initialText.length)
        }
    }
    var fieldValue by rememberSaveable(initialText, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(initialText, initialSelection))
    }
    val error = remember(fieldValue.text) {
        if (fieldValue.text.isEmpty()) null else validateEntryName(fieldValue.text)
    }
    val canSubmit = fieldValue.text.isNotBlank() && error == null

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = fieldValue,
                onValueChange = { fieldValue = it },
                placeholder = { Text(placeholder) },
                singleLine = true,
                isError = error != null,
                supportingText = if (error != null) {
                    { Text(error) }
                } else null,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = { if (canSubmit) onConfirm(fieldValue.text.trim()) }
                ),
                shape = ShapeDialogInput,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
            )
        },
        confirmButton = {
            TextButton(
                enabled = canSubmit,
                onClick = { onConfirm(fieldValue.text.trim()) }
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FileRow(
    entry: FileEntry,
    isSelected: () -> Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = RowPressSpec,
        label = "rowPressScale"
    )

    val surfaceColor = MaterialTheme.colorScheme.surface
    val isDark = surfaceColor.luminance() < 0.5f
    val primaryColor = MaterialTheme.colorScheme.primary
    val selectedBg = primaryColor.copy(alpha = if (isDark) 0.22f else 0.14f)
    val badgeStyle = badgeStyleFor(entry, isDark)
    val badgeLabel = remember(entry.isDirectory, entry.extension) {
        when {
            entry.isDirectory -> "DIR"
            entry.extension.isNotEmpty() -> entry.extension.take(3).uppercase(Locale.ROOT)
            else -> "FILE"
        }
    }
    val sizeText = remember(entry.sizeBytes) {
        FastTransferEngine.formatBytes(entry.sizeBytes)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(ShapeRow)
            .drawBehind {
                val sel = isSelected()
                drawRect(if (sel) selectedBg else surfaceColor)
                if (sel) {
                    val strokePx = 1.5.dp.toPx()
                    val r = 14.dp.toPx()
                    drawRoundRect(
                        color = primaryColor,
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = strokePx)
                    )
                }
            }
            .semantics {
                selected = isSelected()
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClickLabel = if (entry.isDirectory) "Open folder" else "Open file",
                onLongClickLabel = "Toggle selection",
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .sizeIn(minWidth = 40.dp, minHeight = 40.dp)
                .clip(ShapeBadge)
                .background(badgeStyle.bg)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = badgeLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = badgeStyle.fg,
                maxLines = 1,
                softWrap = false
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.name,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sizeText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}
