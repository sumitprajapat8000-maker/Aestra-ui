package com.aestra.applier.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.aestra.applier.data.AestraTheme
import com.aestra.applier.data.Assets
import com.aestra.applier.data.Prefs
import java.io.File

enum class WallpaperTarget(val keys: List<String>, val key: String) {
    HOME(listOf("home"), "home"),
    LOCK(listOf("lock"), "lock"),
    BOTH(listOf("home", "lock"), "both"),
}

enum class FitMode { FILL, FIT, CENTER }

enum class UndoResult { RESTORED_APP, RESTORED_BACKUP, RESET_DEFAULT, NOTHING, FAILED }

enum class ApplyResult { OK, FAILED, NOT_ALLOWED }

object WallpaperApplier {
    private const val MAX_SIDE = 3200f

    private fun flag(key: String) =
        if (key == "home") WallpaperManager.FLAG_SYSTEM else WallpaperManager.FLAG_LOCK

    private fun flags(keys: List<String>) = keys.fold(0) { acc, k -> acc or flag(k) }

    private fun canSet(wm: WallpaperManager) = wm.isWallpaperSupported && wm.isSetWallpaperAllowed

    private fun background(t: AestraTheme) = t.palette.firstOrNull() ?: Color.BLACK

    /** Portrait screen size from display metrics, capped so the output bitmap stays small enough for low-RAM phones. */
    private fun targetSize(ctx: Context): Pair<Int, Int> {
        val m = ctx.resources.displayMetrics
        var tw = minOf(m.widthPixels, m.heightPixels)
        var th = maxOf(m.widthPixels, m.heightPixels)
        val cap = MAX_SIDE / th
        if (cap < 1f) { tw = (tw * cap).toInt(); th = (th * cap).toInt() }
        return tw to th
    }

    /** Decodes the theme image only as large as the screen needs (the source files are 1440x3120). */
    private fun load(ctx: Context, theme: AestraTheme, fit: FitMode): Bitmap? {
        if (fit == FitMode.CENTER) return Assets.decode(ctx, theme.wallpaper, 0, 0)
        val (tw, th) = targetSize(ctx)
        return Assets.decode(ctx, theme.wallpaper, tw, th)
    }

    private fun compose(ctx: Context, src: Bitmap, fit: FitMode, bg: Int): Bitmap {
        val (tw, th) = targetSize(ctx)
        val out = Bitmap.createBitmap(tw, th, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        canvas.drawColor(bg)
        val sw = src.width.toFloat()
        val sh = src.height.toFloat()
        val s = when (fit) {
            FitMode.FILL -> maxOf(tw / sw, th / sh)
            FitMode.FIT -> minOf(tw / sw, th / sh)
            FitMode.CENTER -> 1f
        }
        val dw = sw * s
        val dh = sh * s
        val left = (tw - dw) / 2f
        val top = (th - dh) / 2f
        canvas.drawBitmap(src, null, RectF(left, top, left + dw, top + dh), Paint(Paint.FILTER_BITMAP_FLAG))
        return out
    }

    /**
     * Best effort only: most Android versions do not let third-party apps read the current wallpaper
     * without storage permission, which AESTRA deliberately does not request.
     */
    private fun backup(ctx: Context, wm: WallpaperManager, key: String) {
        val f = File(ctx.filesDir, "backup_$key.png")
        f.delete()
        try {
            wm.getWallpaperFile(flag(key))?.use { pfd ->
                val b = BitmapFactory.decodeFileDescriptor(pfd.fileDescriptor)
                b?.let { bm ->
                    f.outputStream().use { out -> bm.compress(Bitmap.CompressFormat.PNG, 100, out) }
                    bm.recycle()
                }
            }
        } catch (e: Throwable) {
            f.delete()
        }
    }

    /** Runs on a background thread. */
    fun apply(ctx: Context, theme: AestraTheme, target: WallpaperTarget, fit: FitMode, prefs: Prefs): ApplyResult {
        val wm = WallpaperManager.getInstance(ctx)
        if (!canSet(wm)) return ApplyResult.NOT_ALLOWED
        var src: Bitmap? = null
        var out: Bitmap? = null
        return try {
            val loaded = load(ctx, theme, fit) ?: return ApplyResult.FAILED
            src = loaded
            target.keys.forEach { k ->
                if (prefs.cur(k).isEmpty() && prefs.prev(k).isEmpty()) backup(ctx, wm, k)
            }
            val bmp = compose(ctx, loaded, fit, background(theme))
            out = bmp
            if (wm.setBitmap(bmp, null, true, flags(target.keys)) == 0) return ApplyResult.FAILED
            target.keys.forEach { k ->
                // Re-applying the same theme must not overwrite the one-step undo history with itself.
                if (prefs.cur(k) != theme.id) prefs.setPrev(k, prefs.cur(k))
                prefs.setCur(k, theme.id)
            }
            prefs.lastTargets = target.keys.joinToString(",")
            ApplyResult.OK
        } catch (e: Throwable) {
            ApplyResult.FAILED
        } finally {
            out?.recycle()
            src?.recycle()
        }
    }

    /**
     * Undo order per target: 1) the previous AESTRA wallpaper, 2) a system backup if one could be read,
     * 3) reset to the default wallpaper (lock screen then follows the home wallpaper again).
     */
    fun undo(ctx: Context, prefs: Prefs, fit: FitMode, lookup: (String) -> AestraTheme?): UndoResult {
        val keys = prefs.lastTargets.split(",").filter { it.isNotEmpty() }
        if (keys.isEmpty()) return UndoResult.NOTHING
        val wm = WallpaperManager.getInstance(ctx)
        if (!canSet(wm)) return UndoResult.FAILED
        val results = ArrayList<UndoResult>()
        try {
            for (k in keys) {
                val prevTheme = lookup(prefs.prev(k))
                if (prevTheme != null) {
                    val src = load(ctx, prevTheme, fit) ?: return UndoResult.FAILED
                    val out = compose(ctx, src, fit, background(prevTheme))
                    val id = try {
                        wm.setBitmap(out, null, true, flag(k))
                    } finally {
                        out.recycle()
                        src.recycle()
                    }
                    if (id == 0) return UndoResult.FAILED
                    prefs.setCur(k, prevTheme.id)
                    results.add(UndoResult.RESTORED_APP)
                } else {
                    val file = File(ctx.filesDir, "backup_$k.png")
                    val b = if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
                    if (b != null) {
                        val id = try {
                            wm.setBitmap(b, null, true, flag(k))
                        } finally {
                            b.recycle()
                        }
                        if (id == 0) return UndoResult.FAILED
                        results.add(UndoResult.RESTORED_BACKUP)
                    } else {
                        wm.clear(flag(k))
                        results.add(UndoResult.RESET_DEFAULT)
                    }
                    prefs.setCur(k, "")
                }
                prefs.setPrev(k, "")
            }
        } catch (e: Throwable) {
            return UndoResult.FAILED
        }
        prefs.lastTargets = ""
        return when {
            results.contains(UndoResult.RESET_DEFAULT) -> UndoResult.RESET_DEFAULT
            results.contains(UndoResult.RESTORED_BACKUP) -> UndoResult.RESTORED_BACKUP
            else -> UndoResult.RESTORED_APP
        }
    }
}
