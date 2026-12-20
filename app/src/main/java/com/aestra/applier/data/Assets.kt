package com.aestra.applier.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import java.io.File
import java.io.FileInputStream
import java.io.InputStream

object Assets {
    private val cache = object : LruCache<String, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 8).coerceAtMost(48L * 1024 * 1024).toInt()
    ) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.allocationByteCount
    }

    /** Bundled assets are relative ("wp/t-1.webp"). Files from downloaded packs are absolute paths. */
    private fun open(ctx: Context, path: String): InputStream =
        if (path.startsWith("/")) FileInputStream(File(path)) else ctx.assets.open(path)

    fun exists(ctx: Context, path: String): Boolean = try {
        open(ctx, path).close()
        true
    } catch (e: Exception) {
        false
    }

    /**
     * Decodes an image, sampling it down by powers of two while it stays at least minWidth x minHeight.
     * A value of 0 means "no limit" for that side; both 0 decodes full resolution.
     */
    fun decode(ctx: Context, path: String, minWidth: Int, minHeight: Int = 0): Bitmap? = try {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        open(ctx, path).use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        if (minWidth > 0 || minHeight > 0) {
            while ((minWidth <= 0 || bounds.outWidth / (sample * 2) >= minWidth) &&
                (minHeight <= 0 || bounds.outHeight / (sample * 2) >= minHeight)
            ) sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        open(ctx, path).use { BitmapFactory.decodeStream(it, null, opts) }
    } catch (e: Exception) {
        null
    } catch (e: OutOfMemoryError) {
        cache.evictAll()
        null
    }

    fun cached(ctx: Context, path: String, maxWidth: Int): Bitmap? {
        val key = "$path@$maxWidth"
        cache.get(key)?.let { return it }
        val bmp = decode(ctx, path, maxWidth) ?: return null
        cache.put(key, bmp)
        return bmp
    }
}
