package com.swiftfile.app.data

/**
 * Flat, primitive-only file entry model to keep heap allocation minimal
 * and let Compose Strong Skipping compare entries cheaply.
 */
data class FileEntry(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModifiedMs: Long,
    val extension: String
)

enum class SortOrder(val label: String) {
    NAME("Name"),
    SIZE("Size"),
    DATE("Date"),
    TYPE("Type")
}

enum class ViewMode(val label: String) {
    DETAILED("Detailed"),
    COMPACT("Compact"),
    GRID("Grid"),
    GALLERY("Gallery")
}

enum class FileCategory(val label: String) {
    ALL("All"),
    IMAGES("Images"),
    VIDEO("Video"),
    AUDIO("Audio"),
    DOCS("Docs"),
    ARCHIVES("Archives"),
    APKS("APKs");

    fun matches(entry: FileEntry): Boolean {
        if (this == ALL) return true
        if (entry.isDirectory) return false
        return when (this) {
            ALL -> true
            IMAGES -> entry.extension in IMAGE_EXTS
            VIDEO -> entry.extension in VIDEO_EXTS
            AUDIO -> entry.extension in AUDIO_EXTS
            DOCS -> entry.extension in DOC_EXTS
            ARCHIVES -> entry.extension in ARCHIVE_EXTS
            APKS -> entry.extension in APK_BUNDLE_EXTS
        }
    }

    companion object {
        internal val IMAGE_EXTS = setOf("jpg", "jpeg", "png", "webp", "gif", "heic", "heif", "bmp", "svg")
        internal val VIDEO_EXTS = setOf("mp4", "mkv", "mov", "avi", "webm", "m4v", "3gp")
        internal val AUDIO_EXTS = setOf("mp3", "m4a", "flac", "wav", "ogg", "aac", "opus")
        internal val DOC_EXTS = setOf("pdf", "txt", "md", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "csv", "json", "xml", "log", "ini", "cfg", "kt", "java", "py", "js", "ts", "html", "css", "yml", "yaml", "sh", "sql")
        internal val ARCHIVE_EXTS = setOf(
            "zip", "zipx", "jar", "war", "tar", "gz", "tgz", "bz2", "tbz", "tbz2", "xz", "txz",
            "7z", "rar", "rar5", "lz4", "zst", "zstd", "br", "bz3", "lizard", "lz5", "lzma", "lzip",
            "iso", "arj", "cab", "lzh", "lha", "xar", "z", "deb", "rpm", "mtz", "chm", "dmg",
            "cpio", "cramfs", "img", "wim", "ecm", "egg", "alz", "001", "z01"
        )
        internal val APK_BUNDLE_EXTS = setOf("apk", "apks", "xapk", "apkm", "obb")
    }
}

enum class ClipboardMode {
    COPY,
    MOVE
}

enum class ConflictAction {
    REPLACE,
    SKIP,
    KEEP_BOTH
}

data class ConflictInfo(
    val sourcePath: String,
    val sourceName: String,
    val sourceSize: Long,
    val sourceModMs: Long,
    val destPath: String,
    val destSize: Long,
    val destModMs: Long
)

data class StorageSnapshot(
    val totalBytes: Long = 0L,
    val freeBytes: Long = 0L
) {
    val usedBytes: Long
        get() = (totalBytes - freeBytes).coerceAtLeast(0L)

    val usedFraction: Float
        get() = if (totalBytes > 0L) (usedBytes.toDouble() / totalBytes.toDouble()).toFloat().coerceIn(0f, 1f) else 0f
}

data class EntryMeta(
    val readable: Boolean = false,
    val writable: Boolean = false,
    val hidden: Boolean = false,
    val childCount: Int = -1
)

data class TransferProgress(
    val active: Boolean = false,
    val fileName: String = "",
    val bytesCopied: Long = 0L,
    val totalBytes: Long = 0L,
    val bytesPerSecond: Long = 0L,
    val filesDone: Int = 0,
    val totalFiles: Int = 0,
    val isMove: Boolean = false,
    val failedCount: Int = 0,
    val lastError: String? = null
) {
    val fraction: Float
        get() = when {
            totalBytes > 0L -> (bytesCopied.toDouble() / totalBytes.toDouble()).toFloat().coerceIn(0f, 1f)
            totalFiles > 0 -> (filesDone.toDouble() / totalFiles.toDouble()).toFloat().coerceIn(0f, 1f)
            !active -> 1f
            else -> 0f
        }
}

enum class AppTab(val label: String) {
    RECENTS("Recents"),
    BROWSE("Browse"),
    TRASH("Trash"),
    STORAGE("Storage"),
    SETTINGS("Settings")
}

data class DuplicateGroup(
    val sizeBytes: Long,
    val hashPrefix: String,
    val files: List<FileEntry>
) {
    val reclaimableBytes: Long
        get() = if (files.size > 1) sizeBytes * (files.size - 1) else 0L
}

enum class BatchRenameMode(val label: String) {
    PREFIX("Prefix"),
    SUFFIX("Suffix"),
    REPLACE("Replace"),
    NUMBER("Number")
}

data class StorageBreakdown(
    val snapshot: StorageSnapshot = StorageSnapshot(),
    val imagesBytes: Long = 0L,
    val videoBytes: Long = 0L,
    val audioBytes: Long = 0L,
    val docsBytes: Long = 0L,
    val apksBytes: Long = 0L,
    val otherBytes: Long = 0L,
    val fileCount: Int = 0,
    val scanning: Boolean = false
)

data class TrashItem(
    val id: String,
    val originalPath: String,
    val originalName: String,
    val trashPath: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val deletedAtMs: Long
)

data class ArchiveEntryInfo(
    val name: String,
    val displayName: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val compressedSizeBytes: Long,
    val lastModifiedMs: Long,
    val extension: String
)

enum class ArchiveCreateFormat(val label: String, val extension: String) {
    ZIP("ZIP", "zip"),
    TAR("TAR", "tar"),
    TAR_GZ("TAR.GZ", "tar.gz"),
    GZIP("GZIP", "gz")
}

data class ApkInfo(
    val appLabel: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Long,
    val minSdk: Int
)

data class SavedPassword(
    val id: String,
    val label: String,
    val scope: String, // "Named" or archive path
    val secret: String
)
