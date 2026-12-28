package com.swiftfile.app.data

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.pdf.PdfRenderer
import android.media.MediaMetadataRetriever
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Memory-bounded thumbnail cache (~8 MB max heap) for:
 * - Images (inSampleSize + RGB_565)
 * - Videos (frame extraction via MediaMetadataRetriever)
 * - Audio covers (embeddedPicture)
 * - PDFs (first page via PdfRenderer)
 * - APKs (launcher icon via PackageManager)
 */
object ThumbnailCache {

    private const val MAX_CACHE_BYTES = 8 * 1024 * 1024
    private const val TARGET_PX = 160

    private val decodeSemaphore = Semaphore(permits = 4)

    private val cache = object : LruCache<String, Bitmap>(MAX_CACHE_BYTES) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    private val IMAGE_EXTS = setOf("jpg", "jpeg", "png", "webp", "bmp", "heic", "heif")
    private val VIDEO_EXTS = setOf("mp4", "mkv", "mov", "avi", "webm", "m4v", "3gp")
    private val AUDIO_EXTS = setOf("mp3", "m4a", "flac", "ogg", "wav", "aac")

    fun supports(extension: String): Boolean =
        extension in IMAGE_EXTS || extension in VIDEO_EXTS || extension in AUDIO_EXTS ||
            extension == "pdf" || extension == "apk"

    fun getCached(path: String, lastModifiedMs: Long): Bitmap? =
        cache.get("$path#$lastModifiedMs")

    suspend fun load(
        context: Context,
        path: String,
        extension: String,
        lastModifiedMs: Long
    ): Bitmap? {
        if (!supports(extension)) return null
        val key = "$path#$lastModifiedMs"
        cache.get(key)?.let { return it }

        return decodeSemaphore.withPermit {
            withContext(Dispatchers.IO) {
                cache.get(key)?.let { return@withContext it }
                val bmp = try {
                    when {
                        extension in IMAGE_EXTS -> decodeImage(path)
                        extension in VIDEO_EXTS -> decodeVideoFrame(path)
                        extension in AUDIO_EXTS -> decodeAudioCover(path)
                        extension == "pdf" -> decodePdfPage(path)
                        extension == "apk" -> decodeApkIcon(context, path)
                        else -> null
                    }
                } catch (_: OutOfMemoryError) {
                    cache.evictAll()
                    null
                } catch (_: Exception) {
                    null
                }
                if (bmp != null) cache.put(key, bmp)
                bmp
            }
        }
    }

    private fun decodeImage(path: String): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxDim / sample > TARGET_PX * 2) sample *= 2
        return BitmapFactory.decodeFile(
            path,
            BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565
            }
        )
    }

    private fun decodeVideoFrame(path: String): Bitmap? {
        val mmr = MediaMetadataRetriever()
        return try {
            mmr.setDataSource(path)
            mmr.getScaledFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, TARGET_PX, TARGET_PX)
                ?: mmr.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
        } finally {
            mmr.release()
        }
    }

    private fun decodeAudioCover(path: String): Bitmap? {
        val mmr = MediaMetadataRetriever()
        return try {
            mmr.setDataSource(path)
            val art = mmr.embeddedPicture ?: return null
            BitmapFactory.decodeByteArray(
                art, 0, art.size,
                BitmapFactory.Options().apply { inSampleSize = 2; inPreferredConfig = Bitmap.Config.RGB_565 }
            )
        } finally {
            mmr.release()
        }
    }

    private fun decodePdfPage(path: String): Bitmap? {
        val pfd = ParcelFileDescriptor.open(File(path), ParcelFileDescriptor.MODE_READ_ONLY)
        return pfd.use {
            PdfRenderer(it).use { renderer ->
                if (renderer.pageCount <= 0) return@use null
                renderer.openPage(0).use { page ->
                    val ratio = page.height.toFloat() / page.width.coerceAtLeast(1)
                    val w = TARGET_PX
                    val h = (w * ratio).toInt().coerceIn(TARGET_PX / 2, TARGET_PX * 2)
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bmp
                }
            }
        }
    }

    private fun decodeApkIcon(context: Context, path: String): Bitmap? {
        val pm = context.packageManager
        val info = pm.getPackageArchiveInfo(path, 0) ?: return null
        info.applicationInfo?.sourceDir = path
        info.applicationInfo?.publicSourceDir = path
        val drawable = info.applicationInfo?.loadIcon(pm) ?: return null
        val bmp = Bitmap.createBitmap(128, 128, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, 128, 128)
        drawable.draw(canvas)
        return bmp
    }

    suspend fun readApkInfo(context: Context, path: String): ApkInfo? = withContext(Dispatchers.IO) {
        try {
            val pm = context.packageManager
            val info = pm.getPackageArchiveInfo(path, 0) ?: return@withContext null
            info.applicationInfo?.sourceDir = path
            info.applicationInfo?.publicSourceDir = path
            val label = info.applicationInfo?.loadLabel(pm)?.toString() ?: info.packageName
            val vCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else @Suppress("DEPRECATION") info.versionCode.toLong()
            val minSdk = info.applicationInfo?.minSdkVersion ?: 0
            ApkInfo(
                appLabel = label,
                packageName = info.packageName,
                versionName = info.versionName ?: "—",
                versionCode = vCode,
                minSdk = minSdk
            )
        } catch (_: Exception) {
            null
        }
    }

    fun cacheSizeBytes(): Int = cache.size()

    fun clear() {
        cache.evictAll()
    }
}
