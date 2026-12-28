package com.swiftfile.app.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/**
 * Memory-bounded thumbnail cache (~6 MB max heap) for silky-smooth image previews.
 * Uses inSampleSize downsampling + RGB_565 (~32 KB per 128x128 thumbnail).
 */
object ThumbnailCache {

    private const val MAX_CACHE_BYTES = 6 * 1024 * 1024 // 6 MB cap
    private const val TARGET_PX = 144

    private val decodeSemaphore = Semaphore(permits = 4)

    private val cache = object : LruCache<String, Bitmap>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    private val SUPPORTED_EXTS = setOf("jpg", "jpeg", "png", "webp", "bmp", "heic", "heif")

    fun supports(extension: String): Boolean = extension in SUPPORTED_EXTS

    fun getCached(path: String, lastModifiedMs: Long): Bitmap? =
        cache.get("$path#$lastModifiedMs")

    suspend fun load(path: String, extension: String, lastModifiedMs: Long): Bitmap? {
        if (!supports(extension)) return null
        val key = "$path#$lastModifiedMs"
        cache.get(key)?.let { return it }

        return decodeSemaphore.withPermit {
            withContext(Dispatchers.IO) {
                cache.get(key)?.let { return@withContext it }
                try {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(path, bounds)
                    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

                    var sample = 1
                    val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
                    while (maxDim / sample > TARGET_PX * 2) {
                        sample *= 2
                    }

                    val opts = BitmapFactory.Options().apply {
                        inSampleSize = sample
                        inPreferredConfig = Bitmap.Config.RGB_565
                    }
                    val decoded = BitmapFactory.decodeFile(path, opts) ?: return@withContext null
                    cache.put(key, decoded)
                    decoded
                } catch (_: OutOfMemoryError) {
                    cache.evictAll()
                    null
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    fun cacheSizeBytes(): Int = cache.size()

    fun clear() {
        cache.evictAll()
    }
}
