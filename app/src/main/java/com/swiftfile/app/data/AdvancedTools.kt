package com.swiftfile.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.IOException
import java.nio.file.DirectoryIteratorException
import java.nio.file.Files
import java.nio.file.InvalidPathException
import java.nio.file.LinkOption
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.attribute.BasicFileAttributes
import java.security.MessageDigest
import java.util.Locale

/**
 * Advanced, low-RAM file manager utilities:
 * - 3-stage SHA-256 Duplicate Finder (size -> 4KB head -> full stream hash)
 * - Large File Cleaner
 * - Empty Folder Sweeper
 * - Streaming SHA-256 Integrity Checksum
 * - Safe capped In-App Text/Code Quick Look
 * - Batch Rename Engine with live preview
 */
object AdvancedTools {

    private const val MAX_SCAN_DIRS = 10_000
    private const val MAX_DEPTH = 12
    private const val HEAD_HASH_BYTES = 4 * 1024
    private const val STREAM_BUF_BYTES = 64 * 1024

    val TEXT_PREVIEW_EXTS = setOf(
        "txt", "md", "json", "xml", "csv", "log", "ini", "cfg", "conf",
        "kt", "java", "py", "js", "ts", "html", "css", "yml", "yaml", "sh", "toml", "properties", "sql"
    )

    private fun extOf(name: String): String {
        val dot = name.lastIndexOf('.')
        return if (dot > 0 && dot < name.length - 1) name.substring(dot + 1).lowercase(Locale.ROOT) else ""
    }

    private fun bytesToHex(bytes: ByteArray): String {
        val hex = CharArray(bytes.size * 2)
        val chars = "0123456789abcdef"
        for (i in bytes.indices) {
            val v = bytes[i].toInt() and 0xFF
            hex[i * 2] = chars[v ushr 4]
            hex[i * 2 + 1] = chars[v and 0x0F]
        }
        return String(hex)
    }

    private fun hashFileStream(path: String, maxBytes: Long = Long.MAX_VALUE): String? {
        return try {
            val md = MessageDigest.getInstance("SHA-256")
            val buf = ByteArray(STREAM_BUF_BYTES)
            var remaining = maxBytes
            FileInputStream(path).use { input ->
                while (remaining > 0L) {
                    val toRead = minOf(buf.size.toLong(), remaining).toInt()
                    val read = input.read(buf, 0, toRead)
                    if (read <= 0) break
                    md.update(buf, 0, read)
                    remaining -= read
                }
            }
            bytesToHex(md.digest())
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Computes full streaming SHA-256 hash on [Dispatchers.IO].
     */
    suspend fun computeSha256(path: String): String? = withContext(Dispatchers.IO) {
        hashFileStream(path, Long.MAX_VALUE)
    }

    /**
     * Reads up to [maxBytes] (default 64 KB) for instant, safe Quick Look text previews.
     */
    suspend fun readTextPreview(path: String, maxBytes: Int = 64 * 1024): Pair<String, Boolean> =
        withContext(Dispatchers.IO) {
            try {
                val file = File(path)
                val truncated = file.length() > maxBytes.toLong()
                val buf = ByteArray(minOf(file.length().coerceAtLeast(0L), maxBytes.toLong()).toInt())
                var offset = 0
                FileInputStream(file).use { input ->
                    while (offset < buf.size) {
                        val read = input.read(buf, offset, buf.size - offset)
                        if (read <= 0) break
                        offset += read
                    }
                }
                String(buf, 0, offset, Charsets.UTF_8) to truncated
            } catch (_: Exception) {
                "Unable to preview this file." to false
            }
        }

    /**
     * 3-stage duplicate finder minimizing disk I/O and RAM:
     * 1. Bucket files by exact sizeBytes (ignores unique sizes & 0-byte files).
     * 2. Hash first 4 KB only for size-collision buckets.
     * 3. Full SHA-256 only when head hashes collide.
     */
    suspend fun findDuplicates(rootPath: String, maxGroups: Int = 60): List<DuplicateGroup> =
        withContext(Dispatchers.IO) {
            val root = try {
                Paths.get(rootPath)
            } catch (_: InvalidPathException) {
                return@withContext emptyList()
            }

            val bySize = HashMap<Long, MutableList<FileEntry>>()
            val queue = ArrayDeque<Pair<Path, Int>>(64)
            queue.add(root to 0)
            var dirsVisited = 0

            while (queue.isNotEmpty() && dirsVisited < MAX_SCAN_DIRS) {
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
                            if (name.startsWith('.') || Files.isSymbolicLink(path)) continue

                            val attrs = try {
                                Files.readAttributes(path, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
                            } catch (_: Exception) {
                                continue
                            }

                            if (attrs.isDirectory) {
                                if (depth < MAX_DEPTH && name != "Android") queue.add(path to (depth + 1))
                            } else if (attrs.isRegularFile) {
                                val size = attrs.size()
                                if (size >= 1024L) { // Skip tiny/empty files
                                    val entry = FileEntry(
                                        path = path.toString(),
                                        name = name,
                                        isDirectory = false,
                                        sizeBytes = size,
                                        lastModifiedMs = attrs.lastModifiedTime().toMillis(),
                                        extension = extOf(name)
                                    )
                                    bySize.getOrPut(size) { ArrayList(2) }.add(entry)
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

            val groups = ArrayList<DuplicateGroup>()
            for ((size, candidates) in bySize) {
                if (candidates.size < 2) continue
                currentCoroutineContext().ensureActive()

                val byHead = HashMap<String, MutableList<FileEntry>>()
                for (c in candidates) {
                    val h = hashFileStream(c.path, HEAD_HASH_BYTES.toLong()) ?: continue
                    byHead.getOrPut(h) { ArrayList(2) }.add(c)
                }

                for ((_, headMatches) in byHead) {
                    if (headMatches.size < 2) continue
                    val byFull = HashMap<String, MutableList<FileEntry>>()
                    for (c in headMatches) {
                        currentCoroutineContext().ensureActive()
                        val full = hashFileStream(c.path, Long.MAX_VALUE) ?: continue
                        byFull.getOrPut(full) { ArrayList(2) }.add(c)
                    }
                    for ((hash, matches) in byFull) {
                        if (matches.size >= 2) {
                            matches.sortByDescending { it.lastModifiedMs }
                            groups.add(DuplicateGroup(sizeBytes = size, hashPrefix = hash.take(10), files = matches))
                        }
                    }
                }
            }

            groups.sortByDescending { it.reclaimableBytes }
            if (groups.size > maxGroups) groups.subList(0, maxGroups).toList() else groups
        }

    /**
     * Finds files >= [minBytes], sorted largest-first.
     */
    suspend fun findLargeFiles(
        rootPath: String,
        minBytes: Long = 10L * 1024L * 1024L,
        limit: Int = 80
    ): List<FileEntry> = withContext(Dispatchers.IO) {
        val root = try {
            Paths.get(rootPath)
        } catch (_: InvalidPathException) {
            return@withContext emptyList()
        }

        val results = ArrayList<FileEntry>(limit)
        val queue = ArrayDeque<Pair<Path, Int>>(64)
        queue.add(root to 0)
        var dirsVisited = 0

        while (queue.isNotEmpty() && dirsVisited < MAX_SCAN_DIRS) {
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
                        if (name.startsWith('.') || Files.isSymbolicLink(path)) continue

                        val attrs = try {
                            Files.readAttributes(path, BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
                        } catch (_: Exception) {
                            continue
                        }

                        if (attrs.isDirectory) {
                            if (depth < MAX_DEPTH && name != "Android") queue.add(path to (depth + 1))
                        } else if (attrs.isRegularFile && attrs.size() >= minBytes) {
                            results.add(
                                FileEntry(
                                    path = path.toString(),
                                    name = name,
                                    isDirectory = false,
                                    sizeBytes = attrs.size(),
                                    lastModifiedMs = attrs.lastModifiedTime().toMillis(),
                                    extension = extOf(name)
                                )
                            )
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

        results.sortByDescending { it.sizeBytes }
        if (results.size > limit) results.subList(0, limit).toList() else results
    }

    /**
     * Finds empty leftover folders (skipping root and Android/).
     */
    suspend fun findEmptyFolders(rootPath: String, limit: Int = 100): List<String> =
        withContext(Dispatchers.IO) {
            val root = try {
                Paths.get(rootPath)
            } catch (_: InvalidPathException) {
                return@withContext emptyList()
            }

            val empties = ArrayList<String>()
            val queue = ArrayDeque<Pair<Path, Int>>(64)
            queue.add(root to 0)
            var dirsVisited = 0

            while (queue.isNotEmpty() && dirsVisited < MAX_SCAN_DIRS && empties.size < limit) {
                currentCoroutineContext().ensureActive()
                val (dir, depth) = queue.removeFirst()
                dirsVisited++
                val dirName = dir.fileName?.toString() ?: ""
                if (depth > 0 && (dirName.startsWith('.') || dirName == "Android")) continue

                var count = 0
                try {
                    Files.newDirectoryStream(dir).use { ds ->
                        for (path in ds) {
                            currentCoroutineContext().ensureActive()
                            count++
                            val name = path.fileName?.toString() ?: continue
                            if (!name.startsWith('.') && name != "Android" &&
                                !Files.isSymbolicLink(path) &&
                                Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS) &&
                                depth < MAX_DEPTH
                            ) {
                                queue.add(path to (depth + 1))
                            }
                        }
                    }
                    if (depth > 0 && count == 0) {
                        empties.add(dir.toString())
                    }
                } catch (_: Exception) {
                    continue
                }
            }
            empties
        }

    fun previewBatchName(
        originalName: String,
        mode: BatchRenameMode,
        arg1: String,
        arg2: String,
        index: Int
    ): String {
        val dot = originalName.lastIndexOf('.')
        val stem = if (dot > 0) originalName.substring(0, dot) else originalName
        val ext = if (dot > 0) originalName.substring(dot) else ""

        return when (mode) {
            BatchRenameMode.PREFIX -> "$arg1$stem$ext"
            BatchRenameMode.SUFFIX -> "$stem$arg1$ext"
            BatchRenameMode.REPLACE -> {
                if (arg1.isEmpty()) originalName
                else "${stem.replace(arg1, arg2, ignoreCase = false)}$ext"
            }
            BatchRenameMode.NUMBER -> {
                val base = arg1.ifBlank { "file" }
                val num = String.format(Locale.US, "%03d", index + 1)
                "${base}_$num$ext"
            }
        }
    }

    suspend fun batchRename(
        paths: List<String>,
        mode: BatchRenameMode,
        arg1: String,
        arg2: String
    ): Pair<Int, Int> = withContext(Dispatchers.IO) {
        var ok = 0
        var failed = 0
        paths.forEachIndexed { idx, path ->
            currentCoroutineContext().ensureActive()
            val original = File(path).name
            val next = previewBatchName(original, mode, arg1, arg2, idx)
            if (next == original || FastTransferEngine.renameEntry(path, next)) ok++ else failed++
        }
        ok to failed
    }
}
