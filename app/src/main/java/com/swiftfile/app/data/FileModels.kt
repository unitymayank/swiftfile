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
    DATE("Date")
}

enum class FileCategory(val label: String) {
    ALL("All"),
    IMAGES("Images"),
    VIDEO("Video"),
    AUDIO("Audio"),
    DOCS("Docs"),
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
            APKS -> entry.extension == "apk"
        }
    }

    companion object {
        internal val IMAGE_EXTS = setOf("jpg", "jpeg", "png", "webp", "gif", "heic", "heif", "bmp", "svg")
        internal val VIDEO_EXTS = setOf("mp4", "mkv", "mov", "avi", "webm", "m4v", "3gp")
        internal val AUDIO_EXTS = setOf("mp3", "m4a", "flac", "wav", "ogg", "aac", "opus")
        internal val DOC_EXTS = setOf("pdf", "txt", "md", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "csv", "json", "xml", "zip", "rar", "7z")
    }
}

enum class ClipboardMode {
    COPY,
    MOVE
}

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

