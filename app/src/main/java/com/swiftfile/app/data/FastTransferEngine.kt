package com.swiftfile.app.data

import android.os.StatFs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.file.DirectoryIteratorException
import java.nio.file.Files
import java.nio.file.InvalidPathException
import java.nio.file.LinkOption
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.attribute.BasicFileAttributes
import java.util.Locale

/**
 * Zero-copy, low-RAM file operations engine.
 *
 * - Directory listing and stat work run strictly on [Dispatchers.IO] to prevent ANRs.
 * - File copy uses [java.nio.channels.FileChannel.transferTo] (backed by Linux `sendfile` on Android)
 *   in 4 MB chunks with cooperative coroutine cancellation, direct-buffer fallback, and zero heap buffer churn.
 * - Move attempts an atomic same-filesystem rename first before falling back to verified copy + delete.
 */
object FastTransferEngine {

    @Volatile
    var chunkBytes: Long = 4L * 1024L * 1024L // Configurable from Settings (2 / 4 / 8 MB)
    private const val FALLBACK_BUFFER_BYTES: Int = 256 * 1024 // 256 KB direct buffer
    private const val PROGRESS_INTERVAL_NS: Long = 100_000_000L // 100 ms throttle
    private const val MAX_SEARCH_RESULTS = 500
    private const val SEARCH_BATCH_SIZE = 24
    private const val MAX_SEARCH_DEPTH = 16
    private const val MAX_DIRS_VISITED = 20_000
    private const val MAX_NAME_BYTES = 255

    private val SIZE_UNITS = arrayOf("KB", "MB", "GB", "TB")

    private fun extractExtension(name: String, isDir: Boolean): String {
        if (isDir) return ""
        val dot = name.lastIndexOf('.')
        if (dot <= 0 || dot >= name.lastIndex) return ""
        return name.substring(dot + 1).lowercase(Locale.ROOT)
    }

    private fun isValidEntryName(name: String): Boolean {
        if (name.isEmpty() || name == "." || name == "..") return false
        for (i in 0 until name.length) {
            val ch = name[i]
            if (ch.code < 0x20 || ch == '/' || ch == '\\' || ch == ':' ||
                ch == '*' || ch == '?' || ch == '"' || ch == '<' || ch == '>' || ch == '|'
            ) {
                return false
            }
        }
        return name.toByteArray(Charsets.UTF_8).size <= MAX_NAME_BYTES
    }

    private fun truncateUtf8(text: String, maxBytes: Int): String {
        if (maxBytes <= 0) return ""
        val bytes = text.toByteArray(Charsets.UTF_8)
        if (bytes.size <= maxBytes) return text
        var end = maxBytes
        // Back up off UTF-8 continuation bytes (10xxxxxx) to stay on a codepoint boundary.
        while (end > 0 && (bytes[end].toInt() and 0xC0) == 0x80) {
            end--
        }
        return String(bytes, 0, end, Charsets.UTF_8)
    }

    private fun isSameFileSafe(a: Path, b: Path): Boolean {
        return try {
            Files.exists(a, LinkOption.NOFOLLOW_LINKS) &&
                Files.exists(b, LinkOption.NOFOLLOW_LINKS) &&
                Files.isSameFile(a, b)
        } catch (_: Exception) {
            false
        }
    }

    suspend fun listDirectory(
        directoryPath: String,
        sortOrder: SortOrder,
        showHidden: Boolean = false,
        ascending: Boolean = (sortOrder == SortOrder.NAME),
        foldersFirst: Boolean = true
    ): List<FileEntry> = withContext(Dispatchers.IO) {
        val dirPath = try {
            Paths.get(directoryPath)
        } catch (_: InvalidPathException) {
            return@withContext emptyList()
        }

        val entries = ArrayList<FileEntry>(64)
        val stream = try {
            Files.newDirectoryStream(dirPath)
        } catch (_: Exception) {
            return@withContext emptyList()
        }

        try {
            stream.use { ds ->
                for (path in ds) {
                    currentCoroutineContext().ensureActive()
                    val name = path.fileName?.toString() ?: continue
                    if (!showHidden && name.startsWith('.')) continue

                    val attrs = try {
                        Files.readAttributes(path, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
                    } catch (_: Exception) {
                        null
                    }
                    val isDir = when {
                        attrs == null -> false
                        attrs.isSymbolicLink -> try {
                            Files.isDirectory(path)
                        } catch (_: Exception) {
                            false
                        }
                        else -> attrs.isDirectory
                    }
                    val sizeBytes = when {
                        isDir -> -1L
                        attrs == null -> 0L
                        attrs.isSymbolicLink -> try {
                            if (Files.exists(path)) Files.size(path) else 0L
                        } catch (_: Exception) {
                            0L
                        }
                        else -> attrs.size()
                    }
                    val lastModMs = when {
                        attrs == null -> 0L
                        attrs.isSymbolicLink -> try {
                            if (Files.exists(path)) Files.getLastModifiedTime(path).toMillis() else 0L
                        } catch (_: Exception) {
                            0L
                        }
                        else -> attrs.lastModifiedTime().toMillis()
                    }

                    entries.add(
                        FileEntry(
                            path = path.toString(),
                            name = name,
                            isDirectory = isDir,
                            sizeBytes = sizeBytes,
                            lastModifiedMs = lastModMs,
                            extension = extractExtension(name, isDir)
                        )
                    )
                }
            }
        } catch (_: DirectoryIteratorException) {
            // Return whatever entries were read before iteration failed
        } catch (_: SecurityException) {
            // Return whatever entries were read before permission failed
        } catch (_: IOException) {
            // Return whatever entries were read before I/O failed
        }

        val baseComparator = Comparator<FileEntry> { a, b ->
            when (sortOrder) {
                SortOrder.NAME -> {
                    val cmp = a.name.compareTo(b.name, ignoreCase = true)
                    if (ascending) cmp else -cmp
                }
                SortOrder.SIZE -> {
                    val cmp = a.sizeBytes.compareTo(b.sizeBytes)
                    if (cmp != 0) if (ascending) cmp else -cmp else a.name.compareTo(b.name, ignoreCase = true)
                }
                SortOrder.DATE -> {
                    val cmp = a.lastModifiedMs.compareTo(b.lastModifiedMs)
                    if (cmp != 0) if (ascending) cmp else -cmp else a.name.compareTo(b.name, ignoreCase = true)
                }
                SortOrder.TYPE -> {
                    val cmp = a.extension.compareTo(b.extension, ignoreCase = true)
                    if (cmp != 0) if (ascending) cmp else -cmp else a.name.compareTo(b.name, ignoreCase = true)
                }
            }
        }
        val comparator = if (foldersFirst) {
            compareBy<FileEntry> { !it.isDirectory }.then(baseComparator)
        } else {
            baseComparator
        }
        entries.sortWith(comparator)
        entries
    }

    /**
     * Copies a single file using [java.nio.channels.FileChannel.transferTo] with a direct-buffer
     * fallback. Must be called from a background dispatcher such as [Dispatchers.IO].
     */
    private suspend fun copyFileChannel(
        source: File,
        destination: File,
        onProgress: (suspend (copied: Long, total: Long, bytesPerSec: Long) -> Unit)? = null
    ): Long {
        val total = source.length().coerceAtLeast(0L)
        if (isSameFileSafe(source.toPath(), destination.toPath())) {
            onProgress?.invoke(total, total, 0L)
            return total
        }

        destination.parentFile?.let { parent ->
            if (!parent.exists() && !parent.mkdirs()) {
                throw IOException("Cannot create directory: ${parent.path}")
            }
        }

        val startNs = System.nanoTime()
        var lastEmitNs = startNs
        var copied = 0L

        try {
            FileInputStream(source).use { fis ->
                FileOutputStream(destination).use { fos ->
                    val src = fis.channel
                    val dst = fos.channel
                    var fallbackBuffer: ByteBuffer? = null

                    while (copied < total) {
                        currentCoroutineContext().ensureActive()
                        val remaining = total - copied
                        val chunk = minOf(remaining, chunkBytes)

                        val transferred = try {
                            src.transferTo(copied, chunk, dst)
                        } catch (_: IOException) {
                            0L
                        }

                        if (transferred > 0L) {
                            copied += transferred
                        } else {
                            // Fallback if the underlying filesystem returns 0 or throws IOException for transferTo
                            val buf = fallbackBuffer ?: ByteBuffer.allocateDirect(FALLBACK_BUFFER_BYTES)
                                .also { fallbackBuffer = it }
                            buf.clear()
                            val read = src.read(buf, copied)
                            if (read <= 0) {
                                throw IOException("Unexpected EOF copying ${source.name} ($copied/$total)")
                            }
                            buf.flip()
                            while (buf.hasRemaining()) {
                                currentCoroutineContext().ensureActive()
                                val written = dst.write(buf)
                                if (written <= 0) {
                                    throw IOException("Zero-byte write to ${destination.name}")
                                }
                            }
                            copied += read
                        }

                        if (onProgress != null) {
                            val nowNs = System.nanoTime()
                            if (copied >= total || nowNs - lastEmitNs >= PROGRESS_INTERVAL_NS) {
                                lastEmitNs = nowNs
                                val elapsedSec = ((nowNs - startNs) / 1_000_000_000.0).coerceAtLeast(0.001)
                                onProgress(copied, total, (copied / elapsedSec).toLong())
                            }
                        }
                    }
                }
            }
        } catch (t: Throwable) {
            try {
                destination.delete()
            } catch (_: Exception) {
            }
            throw t
        }

        if (total == 0L) {
            onProgress?.invoke(0L, 0L, 0L)
        }
        return copied
    }

    /**
     * Streams a file copy with [java.nio.channels.FileChannel.transferTo] for minimal RAM usage and high throughput.
     */
    fun copyFile(source: File, destination: File): Flow<TransferProgress> = flow {
        val total = source.length().coerceAtLeast(0L)
        val copied = copyFileChannel(source, destination) { bytesCopied, totalBytes, bps ->
            emit(
                TransferProgress(
                    active = bytesCopied < totalBytes,
                    fileName = source.name,
                    bytesCopied = bytesCopied,
                    totalBytes = totalBytes,
                    bytesPerSecond = bps
                )
            )
        }

        emit(
            TransferProgress(
                active = false,
                fileName = source.name,
                bytesCopied = copied,
                totalBytes = total,
                bytesPerSecond = 0L
            )
        )
    }.flowOn(Dispatchers.IO)

    suspend fun moveFile(source: File, destination: File): Boolean = withContext(Dispatchers.IO) {
        if (isSameFileSafe(source.toPath(), destination.toPath())) return@withContext true

        destination.parentFile?.let { parent ->
            if (!parent.exists() && !parent.mkdirs()) return@withContext false
        }
        if (source.renameTo(destination)) return@withContext true

        val total = source.length().coerceAtLeast(0L)
        try {
            val copied = copyFileChannel(source, destination)
            if (copied == total) {
                source.delete()
            } else {
                destination.delete()
                false
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            destination.delete()
            false
        }
    }

    /**
     * Ultra-fast, low-RAM recursive file search.
     *
     * - Uses an explicit [ArrayDeque] and [Files.newDirectoryStream] with [LinkOption.NOFOLLOW_LINKS]
     *   to prevent symlink cycles, duplicates, and heap array allocations.
     * - Caps depth at [MAX_SEARCH_DEPTH], visited directories at [MAX_DIRS_VISITED], and results
     *   at [MAX_SEARCH_RESULTS].
     * - Sorts final matches by relevance tier (exact -> prefix -> substring).
     */
    fun fastSearch(
        rootPath: String,
        query: String,
        showHidden: Boolean = false
    ): Flow<List<FileEntry>> = channelFlow {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            send(emptyList())
            return@channelFlow
        }

        val root = try {
            Paths.get(rootPath)
        } catch (_: InvalidPathException) {
            send(emptyList())
            return@channelFlow
        }

        // Fast-path: run up to 4 parallel workers on multicore devices using a lock-free queue
        val queue = java.util.concurrent.ConcurrentLinkedQueue<Pair<Path, Int>>()
        val results = java.util.Collections.synchronizedList(ArrayList<FileEntry>(minOf(64, MAX_SEARCH_RESULTS)))
        val dirsVisited = java.util.concurrent.atomic.AtomicInteger(0)
        val resultCount = java.util.concurrent.atomic.AtomicInteger(0)
        val activeWorkers = java.util.concurrent.atomic.AtomicInteger(0)
        val lastEmitMs = java.util.concurrent.atomic.AtomicLong(0L)
        val skipNames = setOf(".thumbnails", ".cache", "node_modules")

        queue.add(root to 0)

        val workerCount = minOf(4, Runtime.getRuntime().availableProcessors().coerceAtLeast(2))
        val emitMutex = kotlinx.coroutines.sync.Mutex()
        var firstBatchEmitted = false

        kotlinx.coroutines.coroutineScope {
            val jobs = List(workerCount) {
                launch(Dispatchers.IO) {
                    while (resultCount.get() < MAX_SEARCH_RESULTS && dirsVisited.get() < MAX_DIRS_VISITED) {
                        currentCoroutineContext().ensureActive()
                        val item = queue.poll()
                        if (item == null) {
                            if (activeWorkers.get() == 0) break
                            kotlinx.coroutines.yield()
                            continue
                        }
                        activeWorkers.incrementAndGet()
                        try {
                            val (dir, depth) = item
                            if (dirsVisited.incrementAndGet() > MAX_DIRS_VISITED) continue

                            val stream = try {
                                Files.newDirectoryStream(dir)
                            } catch (_: Exception) {
                                continue
                            }

                            try {
                                stream.use { ds ->
                                    for (path in ds) {
                                        currentCoroutineContext().ensureActive()
                                        if (resultCount.get() >= MAX_SEARCH_RESULTS) break
                                        val fileName = path.fileName?.toString() ?: continue
                                        if (!showHidden && fileName.startsWith('.')) continue
                                        if (!showHidden && fileName in skipNames) continue
                                        if (depth == 1 && fileName == "data" && dir.fileName?.toString() == "Android") continue
                                        if (depth == 1 && fileName == "obb" && dir.fileName?.toString() == "Android") continue

                                        val attrs = try {
                                            Files.readAttributes(path, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
                                        } catch (_: Exception) {
                                            null
                                        } ?: continue

                                        if (attrs.isSymbolicLink) continue
                                        val isDir = attrs.isDirectory
                                        if (isDir && depth < MAX_SEARCH_DEPTH && dirsVisited.get() + queue.size < MAX_DIRS_VISITED) {
                                            queue.add(path to (depth + 1))
                                        }

                                        if (fileName.contains(trimmed, ignoreCase = true)) {
                                            val newCount = resultCount.incrementAndGet()
                                            if (newCount <= MAX_SEARCH_RESULTS) {
                                                results.add(
                                                    FileEntry(
                                                        path = path.toString(),
                                                        name = fileName,
                                                        isDirectory = isDir,
                                                        sizeBytes = if (isDir) -1L else attrs.size(),
                                                        lastModifiedMs = attrs.lastModifiedTime().toMillis(),
                                                        extension = extractExtension(fileName, isDir)
                                                    )
                                                )
                                                val now = System.currentTimeMillis()
                                                val shouldEmit = (!firstBatchEmitted && newCount >= 8) ||
                                                    (now - lastEmitMs.get() >= 90L && newCount % SEARCH_BATCH_SIZE == 0)
                                                if (shouldEmit && emitMutex.tryLock()) {
                                                    try {
                                                        firstBatchEmitted = true
                                                        lastEmitMs.set(now)
                                                        val snapshot = synchronized(results) { results.toList() }
                                                        trySend(snapshot)
                                                    } finally {
                                                        emitMutex.unlock()
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } catch (_: DirectoryIteratorException) {
                                continue
                            } catch (_: SecurityException) {
                                continue
                            } catch (_: IOException) {
                                continue
                            }
                        } finally {
                            activeWorkers.decrementAndGet()
                        }
                    }
                }
            }
            jobs.forEach { it.join() }
        }

        val finalList = synchronized(results) { results.toMutableList() }
        if (finalList.size > 1) {
            finalList.sortWith { a, b ->
                val rankA = searchRank(a.name, trimmed)
                val rankB = searchRank(b.name, trimmed)
                if (rankA != rankB) return@sortWith rankA.compareTo(rankB)
                if (a.isDirectory != b.isDirectory) return@sortWith if (a.isDirectory) -1 else 1
                a.name.compareTo(b.name, ignoreCase = true)
            }
        }

        send(finalList)
    }.flowOn(Dispatchers.IO)

    private fun searchRank(name: String, query: String): Int = when {
        name.equals(query, ignoreCase = true) -> 0
        name.startsWith(query, ignoreCase = true) -> 1
        else -> 2
    }

    /**
     * Deletes a file, symlink, or directory tree iteratively without following symlinks.
     */
    private suspend fun deletePathIterative(root: Path): Boolean {
        if (!Files.exists(root, LinkOption.NOFOLLOW_LINKS)) return false
        if (Files.isSymbolicLink(root) || !Files.isDirectory(root, LinkOption.NOFOLLOW_LINKS)) {
            return try {
                Files.deleteIfExists(root)
            } catch (_: IOException) {
                false
            } catch (_: SecurityException) {
                false
            }
        }

        val scanQueue = ArrayDeque<Path>(32)
        val dirsPostOrder = ArrayDeque<Path>(32)
        var allDeleted = true
        scanQueue.add(root)

        while (scanQueue.isNotEmpty()) {
            currentCoroutineContext().ensureActive()
            val dir = scanQueue.removeFirst()
            dirsPostOrder.addLast(dir)

            val stream = try {
                Files.newDirectoryStream(dir)
            } catch (_: Exception) {
                allDeleted = false
                continue
            }

            try {
                stream.use { ds ->
                    for (child in ds) {
                        currentCoroutineContext().ensureActive()
                        if (!Files.isSymbolicLink(child) && Files.isDirectory(child, LinkOption.NOFOLLOW_LINKS)) {
                            scanQueue.add(child)
                        } else {
                            val ok = try {
                                Files.deleteIfExists(child)
                            } catch (_: IOException) {
                                false
                            } catch (_: SecurityException) {
                                false
                            }
                            if (!ok) allDeleted = false
                        }
                    }
                }
            } catch (_: DirectoryIteratorException) {
                allDeleted = false
            } catch (_: SecurityException) {
                allDeleted = false
            } catch (_: IOException) {
                allDeleted = false
            }
        }

        while (dirsPostOrder.isNotEmpty()) {
            currentCoroutineContext().ensureActive()
            val dir = dirsPostOrder.removeLast()
            val ok = try {
                Files.deleteIfExists(dir)
            } catch (_: IOException) {
                false
            } catch (_: SecurityException) {
                false
            }
            if (!ok) allDeleted = false
        }

        return allDeleted
    }

    suspend fun deleteEntry(target: File): Boolean = withContext(Dispatchers.IO) {
        deletePathIterative(target.toPath())
    }

    suspend fun createFolder(parentPath: String, name: String): Boolean = withContext(Dispatchers.IO) {
        val clean = name.trim()
        if (!isValidEntryName(clean)) return@withContext false
        val dir = File(parentPath, clean)
        if (Files.exists(dir.toPath(), LinkOption.NOFOLLOW_LINKS)) return@withContext false
        dir.mkdir()
    }

    /**
     * Creates an empty file with any name and extension (e.g. `notes.md`, `app.py`, `data.custom`, `.env`).
     * Returns the created [FileEntry] on success, or `null` if invalid or already exists.
     */
    suspend fun createFile(parentPath: String, name: String): FileEntry? = withContext(Dispatchers.IO) {
        val clean = name.trim()
        if (!isValidEntryName(clean)) return@withContext null
        val file = File(parentPath, clean)
        if (Files.exists(file.toPath(), LinkOption.NOFOLLOW_LINKS)) return@withContext null
        try {
            if (file.createNewFile()) {
                FileEntry(
                    path = file.absolutePath,
                    name = file.name,
                    isDirectory = false,
                    sizeBytes = 0L,
                    lastModifiedMs = file.lastModified(),
                    extension = extractExtension(file.name, false)
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun renameEntry(sourcePath: String, newName: String): Boolean = withContext(Dispatchers.IO) {
        val clean = newName.trim()
        if (!isValidEntryName(clean)) return@withContext false
        val src = File(sourcePath)
        val parent = src.parentFile ?: return@withContext false
        if (src.name == clean) return@withContext true

        val dst = File(parent, clean)
        val isCaseOnly = src.name.equals(clean, ignoreCase = true) && src.name != clean
        if (!isCaseOnly && Files.exists(dst.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            return@withContext false
        }

        if (isCaseOnly) {
            var tmp = File(parent, ".sf_rn_${System.nanoTime()}")
            var attempt = 0
            while (Files.exists(tmp.toPath(), LinkOption.NOFOLLOW_LINKS) && attempt < 5) {
                tmp = File(parent, ".sf_rn_${System.nanoTime()}_$attempt")
                attempt++
            }
            if (!src.renameTo(tmp)) return@withContext false
            if (tmp.renameTo(dst)) return@withContext true
            tmp.renameTo(src)
            return@withContext false
        }

        src.renameTo(dst)
    }

    /**
     * Computes a collision-free destination file in [targetDir], respecting symlinks and
     * the 255-byte UTF-8 filename limit. Must be called on a background thread.
     */
    internal fun uniqueDestination(targetDir: File, sourceName: String): File {
        var candidate = File(targetDir, sourceName)
        if (!Files.exists(candidate.toPath(), LinkOption.NOFOLLOW_LINKS)) return candidate

        val dot = sourceName.lastIndexOf('.')
        val base = if (dot > 0) sourceName.substring(0, dot) else sourceName
        val ext = if (dot > 0) sourceName.substring(dot) else ""
        val extBytes = ext.toByteArray(Charsets.UTF_8).size
        var index = 1

        while (Files.exists(candidate.toPath(), LinkOption.NOFOLLOW_LINKS)) {
            val suffix = " ($index)"
            val allowedBaseBytes = (MAX_NAME_BYTES - extBytes - suffix.toByteArray(Charsets.UTF_8).size).coerceAtLeast(1)
            val safeBase = truncateUtf8(base, allowedBaseBytes)
            candidate = File(targetDir, "$safeBase$suffix$ext")
            index++
        }
        return candidate
    }

    suspend fun readStorageSnapshot(path: String): StorageSnapshot = withContext(Dispatchers.IO) {
        try {
            val stat = StatFs(path)
            StorageSnapshot(
                totalBytes = stat.totalBytes,
                freeBytes = stat.availableBytes
            )
        } catch (_: Exception) {
            StorageSnapshot()
        }
    }

    /**
     * Reads lightweight entry metadata on [Dispatchers.IO] for the Info dialog.
     */
    suspend fun readEntryMeta(path: String): EntryMeta = withContext(Dispatchers.IO) {
        val file = File(path)
        val nioPath = try {
            Paths.get(path)
        } catch (_: InvalidPathException) {
            return@withContext EntryMeta()
        }

        val isDir = !Files.isSymbolicLink(nioPath) && Files.isDirectory(nioPath, LinkOption.NOFOLLOW_LINKS)
        val childCount = if (isDir) {
            try {
                var count = 0
                Files.newDirectoryStream(nioPath).use { ds ->
                    for (ignored in ds) {
                        currentCoroutineContext().ensureActive()
                        count++
                    }
                }
                count
            } catch (_: Exception) {
                -1
            }
        } else {
            -1
        }

        EntryMeta(
            readable = file.canRead(),
            writable = file.canWrite(),
            hidden = file.name.startsWith('.'),
            childCount = childCount
        )
    }

    /**
     * Streams a recursive copy or atomic move for a batch of files/folders into [targetDirPath].
     */
    fun transferBatch(
        sourcePaths: List<String>,
        targetDirPath: String,
        move: Boolean
    ): Flow<TransferProgress> = flow {
        val targetDir = File(targetDirPath)
        val targetDirCanon = try {
            targetDir.canonicalPath
        } catch (_: IOException) {
            targetDir.absolutePath
        }
        val totalFiles = sourcePaths.size
        var filesDone = 0
        var failedCount = 0
        var lastError: String? = null

        for (srcPath in sourcePaths) {
            currentCoroutineContext().ensureActive()
            val src = File(srcPath)
            val srcNio = try {
                src.toPath()
            } catch (e: InvalidPathException) {
                failedCount++
                lastError = "Invalid path: ${src.name}"
                filesDone++
                continue
            }

            if (!Files.exists(srcNio, LinkOption.NOFOLLOW_LINKS)) {
                failedCount++
                lastError = "Missing: ${src.name}"
                filesDone++
                continue
            }

            // Moving an item into its own parent folder is a no-op (do not rename to "name (1)").
            if (move) {
                val parentCanon = try {
                    src.parentFile?.canonicalPath
                } catch (_: IOException) {
                    null
                }
                if (parentCanon != null && parentCanon == targetDirCanon) {
                    filesDone++
                    emit(
                        TransferProgress(
                            active = filesDone < totalFiles,
                            fileName = src.name,
                            bytesCopied = 1L,
                            totalBytes = 1L,
                            filesDone = filesDone,
                            totalFiles = totalFiles,
                            isMove = true,
                            failedCount = failedCount,
                            lastError = lastError
                        )
                    )
                    continue
                }
            }

            val dst = uniqueDestination(targetDir, src.name)
            val isSymlink = Files.isSymbolicLink(srcNio)
            val isDir = !isSymlink && Files.isDirectory(srcNio, LinkOption.NOFOLLOW_LINKS)

            // Prevent moving/copying a folder into itself or a descendant.
            if (isDir) {
                val isSelfOrDescendant = try {
                    val srcCanon = src.canonicalPath
                    val dstCanon = dst.canonicalPath
                    dstCanon == srcCanon || dstCanon.startsWith(srcCanon + File.separator)
                } catch (_: IOException) {
                    false
                }
                if (isSelfOrDescendant) {
                    failedCount++
                    lastError = "Cannot transfer folder into itself: ${src.name}"
                    filesDone++
                    continue
                }
            }

            try {
                if (move && src.renameTo(dst)) {
                    filesDone++
                    emit(
                        TransferProgress(
                            active = filesDone < totalFiles,
                            fileName = src.name,
                            bytesCopied = 1L,
                            totalBytes = 1L,
                            filesDone = filesDone,
                            totalFiles = totalFiles,
                            isMove = true,
                            failedCount = failedCount,
                            lastError = lastError
                        )
                    )
                    continue
                }

                if (isDir) {
                    val dirFailures = copyDirectoryIterative(src, dst) { fileName, copied, total, bps ->
                        emit(
                            TransferProgress(
                                active = true,
                                fileName = fileName,
                                bytesCopied = copied,
                                totalBytes = total,
                                bytesPerSecond = bps,
                                filesDone = filesDone,
                                totalFiles = totalFiles,
                                isMove = move,
                                failedCount = failedCount,
                                lastError = lastError
                            )
                        )
                    }
                    if (dirFailures > 0) {
                        failedCount += dirFailures
                        lastError = "Failed to copy $dirFailures item(s) in ${src.name}"
                    } else if (move && !deletePathIterative(srcNio)) {
                        failedCount++
                        lastError = "Could not remove original folder: ${src.name}"
                    }
                    filesDone++
                    emit(
                        TransferProgress(
                            active = filesDone < totalFiles,
                            fileName = src.name,
                            bytesCopied = 1L,
                            totalBytes = 1L,
                            filesDone = filesDone,
                            totalFiles = totalFiles,
                            isMove = move,
                            failedCount = failedCount,
                            lastError = lastError
                        )
                    )
                } else {
                    val totalBytes = src.length().coerceAtLeast(0L)
                    val copied = copyFileChannel(src, dst) { bytesCopied, total, bps ->
                        emit(
                            TransferProgress(
                                active = true,
                                fileName = src.name,
                                bytesCopied = bytesCopied,
                                totalBytes = total,
                                bytesPerSecond = bps,
                                filesDone = filesDone,
                                totalFiles = totalFiles,
                                isMove = move,
                                failedCount = failedCount,
                                lastError = lastError
                            )
                        )
                    }
                    if (move && copied == totalBytes && !src.delete()) {
                        failedCount++
                        lastError = "Could not remove original: ${src.name}"
                    }
                    filesDone++
                    emit(
                        TransferProgress(
                            active = filesDone < totalFiles,
                            fileName = src.name,
                            bytesCopied = copied,
                            totalBytes = totalBytes,
                            filesDone = filesDone,
                            totalFiles = totalFiles,
                            isMove = move,
                            failedCount = failedCount,
                            lastError = lastError
                        )
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failedCount++
                lastError = e.message ?: "Failed: ${src.name}"
                filesDone++
            }
        }

        emit(
            TransferProgress(
                active = false,
                filesDone = filesDone,
                totalFiles = totalFiles,
                isMove = move,
                failedCount = failedCount,
                lastError = lastError
            )
        )
    }.flowOn(Dispatchers.IO)

    /**
     * Copies a directory tree iteratively without following symlinks.
     * Returns the number of failed entries (0 means complete success).
     */
    private suspend fun copyDirectoryIterative(
        srcRoot: File,
        dstRoot: File,
        onFileProgress: (suspend (fileName: String, copied: Long, total: Long, bytesPerSec: Long) -> Unit)? = null
    ): Int {
        val queue = ArrayDeque<Pair<File, File>>(32)
        val visited = HashSet<String>()
        var failures = 0

        try {
            visited.add(srcRoot.canonicalPath)
        } catch (_: IOException) {
            // Best-effort cycle guard
        }
        queue.add(srcRoot to dstRoot)

        while (queue.isNotEmpty()) {
            currentCoroutineContext().ensureActive()
            val (srcDir, dstDir) = queue.removeFirst()

            if (!dstDir.exists() && !dstDir.mkdirs()) {
                failures++
                continue
            }

            val stream = try {
                Files.newDirectoryStream(srcDir.toPath())
            } catch (_: Exception) {
                failures++
                continue
            }

            try {
                stream.use { ds ->
                    for (path in ds) {
                        currentCoroutineContext().ensureActive()
                        if (Files.isSymbolicLink(path)) continue

                        val child = path.toFile()
                        val childDst = File(dstDir, child.name)
                        if (Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS)) {
                            val canon = try {
                                child.canonicalPath
                            } catch (_: IOException) {
                                null
                            }
                            if (canon != null && !visited.add(canon)) continue
                            queue.add(child to childDst)
                        } else {
                            try {
                                copyFileChannel(child, childDst) { copied, total, bps ->
                                    onFileProgress?.invoke(child.name, copied, total, bps)
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (_: Exception) {
                                failures++
                            }
                        }
                    }
                }
            } catch (_: DirectoryIteratorException) {
                failures++
            } catch (_: SecurityException) {
                failures++
            } catch (_: IOException) {
                failures++
            }
        }

        return failures
    }

    /**
     * Collects up to [limit] most recently modified non-hidden files using iterative BFS
     * and skipping Android/data/obb restricted directories to stay fast and low-RAM.
     */
    suspend fun listRecentFiles(
        rootPath: String,
        limit: Int = 80
    ): List<FileEntry> = withContext(Dispatchers.IO) {
        val root = try {
            Paths.get(rootPath)
        } catch (_: InvalidPathException) {
            return@withContext emptyList()
        }
        val queue = ArrayDeque<Pair<Path, Int>>(64)
        queue.add(root to 0)
        // Keep a bounded list sorted by newest first when trimming
        val collected = ArrayList<FileEntry>(limit * 2)
        var dirsVisited = 0

        while (queue.isNotEmpty() && dirsVisited < 4000) {
            currentCoroutineContext().ensureActive()
            val (dir, depth) = queue.removeFirst()
            dirsVisited++
            val dirName = dir.fileName?.toString() ?: ""
            if (depth > 0 && (dirName.startsWith('.') || dirName == "Android")) continue

            try {
                Files.newDirectoryStream(dir).use { ds ->
                    for (path in ds) {
                        currentCoroutineContext().ensureActive()
                        val name = path.fileName?.toString() ?: continue
                        if (name.startsWith('.')) continue
                        if (Files.isSymbolicLink(path)) continue

                        val attrs = try {
                            Files.readAttributes(path, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
                        } catch (_: Exception) {
                            continue
                        }

                        if (attrs.isDirectory) {
                            if (depth < 8 && name != "Android") queue.add(path to (depth + 1))
                        } else if (attrs.isRegularFile) {
                            val dot = name.lastIndexOf('.')
                            val ext = if (dot > 0 && dot < name.length - 1) {
                                name.substring(dot + 1).lowercase(Locale.ROOT)
                            } else {
                                ""
                            }
                            collected.add(
                                FileEntry(
                                    path = path.toString(),
                                    name = name,
                                    isDirectory = false,
                                    sizeBytes = attrs.size(),
                                    lastModifiedMs = attrs.lastModifiedTime().toMillis(),
                                    extension = ext
                                )
                            )
                            if (collected.size >= limit * 4) {
                                collected.sortByDescending { it.lastModifiedMs }
                                collected.subList(limit, collected.size).clear()
                            }
                        }
                    }
                }
            } catch (_: DirectoryIteratorException) {
                continue
            } catch (_: SecurityException) {
                continue
            } catch (_: IOException) {
                continue
            }
        }

        collected.sortByDescending { it.lastModifiedMs }
        if (collected.size > limit) collected.subList(0, limit).toList() else collected
    }

    /**
     * Streams a real category-by-category storage breakdown using fast iterative BFS.
     */
    fun scanStorageBreakdown(rootPath: String): Flow<StorageBreakdown> = flow {
        val snapshot = readStorageSnapshot(rootPath)
        emit(StorageBreakdown(snapshot = snapshot, scanning = true))

        val root = try {
            Paths.get(rootPath)
        } catch (_: InvalidPathException) {
            emit(StorageBreakdown(snapshot = snapshot, scanning = false))
            return@flow
        }

        var images = 0L
        var video = 0L
        var audio = 0L
        var docs = 0L
        var apks = 0L
        var other = 0L
        var count = 0
        var dirsVisited = 0
        var lastEmitMs = System.currentTimeMillis()

        val queue = ArrayDeque<Pair<Path, Int>>(64)
        queue.add(root to 0)

        while (queue.isNotEmpty() && dirsVisited < 12000) {
            currentCoroutineContext().ensureActive()
            val (dir, depth) = queue.removeFirst()
            dirsVisited++

            try {
                Files.newDirectoryStream(dir).use { ds ->
                    for (path in ds) {
                        currentCoroutineContext().ensureActive()
                        val name = path.fileName?.toString() ?: continue
                        if (Files.isSymbolicLink(path)) continue

                        val attrs = try {
                            Files.readAttributes(path, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
                        } catch (_: Exception) {
                            continue
                        }

                        if (attrs.isDirectory) {
                            if (depth < 12 && name != "Android") {
                                queue.add(path to (depth + 1))
                            }
                        } else if (attrs.isRegularFile) {
                            val size = attrs.size()
                            count++
                            val dot = name.lastIndexOf('.')
                            val ext = if (dot > 0 && dot < name.length - 1) {
                                name.substring(dot + 1).lowercase(Locale.ROOT)
                            } else {
                                ""
                            }
                            when {
                                ext in FileCategory.IMAGE_EXTS -> images += size
                                ext in FileCategory.VIDEO_EXTS -> video += size
                                ext in FileCategory.AUDIO_EXTS -> audio += size
                                ext in FileCategory.DOC_EXTS -> docs += size
                                ext == "apk" -> apks += size
                                else -> other += size
                            }
                        }
                    }
                }
            } catch (_: DirectoryIteratorException) {
                continue
            } catch (_: SecurityException) {
                continue
            } catch (_: IOException) {
                continue
            }

            val now = System.currentTimeMillis()
            if (now - lastEmitMs >= 160L) {
                lastEmitMs = now
                emit(
                    StorageBreakdown(
                        snapshot = snapshot,
                        imagesBytes = images,
                        videoBytes = video,
                        audioBytes = audio,
                        docsBytes = docs,
                        apksBytes = apks,
                        otherBytes = other,
                        fileCount = count,
                        scanning = true
                    )
                )
            }
        }

        emit(
            StorageBreakdown(
                snapshot = snapshot,
                imagesBytes = images,
                videoBytes = video,
                audioBytes = audio,
                docsBytes = docs,
                apksBytes = apks,
                otherBytes = other,
                fileCount = count,
                scanning = false
            )
        )
    }.flowOn(Dispatchers.IO)

    /**
     * Streams all files matching [category] recursively under [rootPath] using
     * fast iterative BFS. Emits progressive sorted snapshots so the UI stays
     * responsive and shows results immediately instead of only the current folder.
     */
    fun scanCategoryFiles(
        rootPath: String,
        category: FileCategory,
        showHidden: Boolean = false,
        sortOrder: SortOrder = SortOrder.DATE,
        ascending: Boolean = false,
        maxResults: Int = 2500
    ): Flow<List<FileEntry>> = flow {
        if (category == FileCategory.ALL) {
            emit(emptyList())
            return@flow
        }

        val root = try {
            Paths.get(rootPath)
        } catch (_: InvalidPathException) {
            emit(emptyList())
            return@flow
        }

        val results = ArrayList<FileEntry>(128)
        val queue = ArrayDeque<Pair<Path, Int>>(64)
        queue.add(root to 0)
        var dirsVisited = 0
        var lastEmitMs = System.currentTimeMillis()

        fun sortedCopy(): List<FileEntry> {
            val cmp = when (sortOrder) {
                SortOrder.NAME -> Comparator<FileEntry> { a, b -> a.name.compareTo(b.name, ignoreCase = true) }
                SortOrder.SIZE -> Comparator<FileEntry> { a, b -> a.sizeBytes.compareTo(b.sizeBytes) }
                SortOrder.DATE -> Comparator<FileEntry> { a, b -> a.lastModifiedMs.compareTo(b.lastModifiedMs) }
                SortOrder.TYPE -> Comparator<FileEntry> { a, b ->
                    val c = a.extension.compareTo(b.extension, ignoreCase = true)
                    if (c != 0) c else a.name.compareTo(b.name, ignoreCase = true)
                }
            }
            return results.sortedWith(if (ascending) cmp else cmp.reversed())
        }

        while (queue.isNotEmpty() && dirsVisited < 12000 && results.size < maxResults) {
            currentCoroutineContext().ensureActive()
            val (dir, depth) = queue.removeFirst()
            dirsVisited++

            try {
                Files.newDirectoryStream(dir).use { ds ->
                    for (path in ds) {
                        currentCoroutineContext().ensureActive()
                        if (results.size >= maxResults) break
                        val name = path.fileName?.toString() ?: continue
                        if (!showHidden && name.startsWith('.')) continue
                        if (Files.isSymbolicLink(path)) continue

                        val attrs = try {
                            Files.readAttributes(path, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
                        } catch (_: Exception) {
                            continue
                        }

                        if (attrs.isDirectory) {
                            if (depth < 12 && name != "Android" && name != ".swiftfile_trash") {
                                queue.add(path to (depth + 1))
                            }
                        } else if (attrs.isRegularFile) {
                            val dot = name.lastIndexOf('.')
                            val ext = if (dot > 0 && dot < name.length - 1) {
                                name.substring(dot + 1).lowercase(Locale.ROOT)
                            } else ""
                            val entry = FileEntry(
                                name = name,
                                path = path.toString(),
                                isDirectory = false,
                                sizeBytes = attrs.size(),
                                lastModifiedMs = attrs.lastModifiedTime().toMillis(),
                                extension = ext
                            )
                            if (category.matches(entry)) {
                                results.add(entry)
                            }
                        }
                    }
                }
            } catch (_: DirectoryIteratorException) {
                continue
            } catch (_: SecurityException) {
                continue
            } catch (_: IOException) {
                continue
            }

            val now = System.currentTimeMillis()
            if (now - lastEmitMs >= 140L) {
                lastEmitMs = now
                emit(sortedCopy())
            }
        }

        emit(sortedCopy())
    }.flowOn(Dispatchers.IO)

    fun formatBytes(bytes: Long): String {
        if (bytes < 0L) return "Folder"
        if (bytes < 1024L) return "$bytes B"
        var value = bytes.toDouble()
        var unitIdx = -1
        while (value >= 1024.0 && unitIdx < SIZE_UNITS.lastIndex) {
            value /= 1024.0
            unitIdx++
        }
        return if (value >= 100.0) {
            "${value.toLong()} ${SIZE_UNITS[unitIdx]}"
        } else {
            String.format(Locale.US, "%.1f %s", value, SIZE_UNITS[unitIdx])
        }
    }
}
