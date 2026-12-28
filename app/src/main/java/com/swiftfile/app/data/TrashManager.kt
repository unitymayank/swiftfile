package com.swiftfile.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Real Trash / Recycle Bin stored in `<storage>/.swiftfile_trash`
 * with JSON metadata, undo, restore, configurable 7/14/30/90-day retention, and delete forever.
 */
object TrashManager {
    private const val TRASH_DIR = ".swiftfile_trash"
    private const val META_FILE = "index.json"

    private fun trashRoot(rootPath: String): File = File(rootPath, TRASH_DIR).apply { mkdirs() }
    private fun metaFile(rootPath: String): File = File(trashRoot(rootPath), META_FILE)

    private fun loadRaw(rootPath: String): MutableList<TrashItem> {
        val mf = metaFile(rootPath)
        if (!mf.exists()) return mutableListOf()
        return try {
            val arr = JSONArray(mf.readText())
            val out = mutableListOf<TrashItem>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val tp = o.getString("trashPath")
                if (File(tp).exists()) {
                    out.add(
                        TrashItem(
                            id = o.getString("id"),
                            originalPath = o.getString("originalPath"),
                            originalName = o.getString("originalName"),
                            trashPath = tp,
                            isDirectory = o.getBoolean("isDirectory"),
                            sizeBytes = o.getLong("sizeBytes"),
                            deletedAtMs = o.getLong("deletedAtMs")
                        )
                    )
                }
            }
            out
        } catch (_: Exception) {
            mutableListOf()
        }
    }

    private fun saveRaw(rootPath: String, items: List<TrashItem>) {
        val arr = JSONArray()
        for (item in items) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("originalPath", item.originalPath)
                    put("originalName", item.originalName)
                    put("trashPath", item.trashPath)
                    put("isDirectory", item.isDirectory)
                    put("sizeBytes", item.sizeBytes)
                    put("deletedAtMs", item.deletedAtMs)
                }
            )
        }
        metaFile(rootPath).writeText(arr.toString())
    }

    suspend fun listTrash(rootPath: String, retentionDays: Int): List<TrashItem> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val maxAgeMs = retentionDays * 86_400_000L
        val items = loadRaw(rootPath)
        val kept = mutableListOf<TrashItem>()
        var purged = false
        for (item in items) {
            if (now - item.deletedAtMs > maxAgeMs) {
                FastTransferEngine.deleteEntry(File(item.trashPath))
                purged = true
            } else {
                kept.add(item)
            }
        }
        if (purged) saveRaw(rootPath, kept)
        kept.sortedByDescending { it.deletedAtMs }
    }

    suspend fun moveToTrash(rootPath: String, sourcePath: String): TrashItem? = withContext(Dispatchers.IO) {
        val src = File(sourcePath)
        if (!src.exists()) return@withContext null
        val id = UUID.randomUUID().toString().take(8)
        val dst = File(trashRoot(rootPath), "${id}_${src.name}")
        val size = if (src.isDirectory) -1L else src.length()
        val moved = FastTransferEngine.moveFile(src, dst)
        if (!moved) return@withContext null

        val item = TrashItem(
            id = id,
            originalPath = sourcePath,
            originalName = src.name,
            trashPath = dst.absolutePath,
            isDirectory = dst.isDirectory,
            sizeBytes = size,
            deletedAtMs = System.currentTimeMillis()
        )
        val list = loadRaw(rootPath)
        list.add(item)
        saveRaw(rootPath, list)
        item
    }

    suspend fun restore(rootPath: String, item: TrashItem): Boolean = withContext(Dispatchers.IO) {
        val src = File(item.trashPath)
        if (!src.exists()) return@withContext false
        val orig = File(item.originalPath)
        orig.parentFile?.mkdirs()
        val dst = if (orig.exists()) FastTransferEngine.uniqueDestination(orig.parentFile ?: return@withContext false, orig.name) else orig
        val ok = FastTransferEngine.moveFile(src, dst)
        if (ok) {
            val remaining = loadRaw(rootPath).filter { it.id != item.id }
            saveRaw(rootPath, remaining)
        }
        ok
    }

    suspend fun deleteForever(rootPath: String, item: TrashItem): Boolean = withContext(Dispatchers.IO) {
        val ok = FastTransferEngine.deleteEntry(File(item.trashPath))
        val remaining = loadRaw(rootPath).filter { it.id != item.id }
        saveRaw(rootPath, remaining)
        ok
    }

    suspend fun emptyTrash(rootPath: String): Int = withContext(Dispatchers.IO) {
        val items = loadRaw(rootPath)
        var removed = 0
        for (item in items) {
            if (FastTransferEngine.deleteEntry(File(item.trashPath))) removed++
        }
        saveRaw(rootPath, emptyList())
        removed
    }
}
