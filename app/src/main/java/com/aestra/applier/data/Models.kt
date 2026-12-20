package com.aestra.applier.data

import android.content.Context
import android.graphics.Color
import org.json.JSONObject

enum class ThemeType { COMPLETE, WALLPAPER, PREVIEW }

data class AestraTheme(
    val id: String,
    val name: String,
    val collection: String,
    val style: String,
    val palette: List<Int>,
    val type: ThemeType,
    val layout: String,
    val wallpaper: String,
    val thumb: String,
    val author: String,
    val license: String,
) {
    /** True when the wallpaper background is light, so overlays (clock, labels) must use dark ink. */
    val isLight: Boolean get() = palette.isNotEmpty() && Color.luminance(palette[0]) > 0.5f
}

data class CatalogData(val version: Int, val collections: List<String>, val themes: List<AestraTheme>)

object Catalog {
    /** Loads the bundled catalog and drops any theme whose image files are missing, so the UI never shows a broken card. */
    fun load(ctx: Context): CatalogData {
        val data = parse(ctx.assets.open("catalog.json").bufferedReader().use { it.readText() })
        val ok = data.themes.filter { Assets.exists(ctx, it.wallpaper) && Assets.exists(ctx, it.thumb) }
        if (ok.size == data.themes.size) return data
        return data.copy(themes = ok, collections = data.collections.filter { c -> ok.any { it.collection == c } })
    }

    fun parse(json: String): CatalogData {
        val o = JSONObject(json)
        val ca = o.getJSONArray("collections")
        val cols = List(ca.length()) { ca.getString(it) }
        val ta = o.getJSONArray("themes")
        // One malformed entry is skipped instead of crashing the whole app at startup.
        val themes = (0 until ta.length()).mapNotNull { i ->
            runCatching {
                val t = ta.getJSONObject(i)
                val pa = t.getJSONArray("palette")
                val palette = List(pa.length()) { Color.parseColor(pa.getString(it)) }
                require(palette.isNotEmpty())
                AestraTheme(
                    id = t.getString("id"),
                    name = t.getString("name"),
                    collection = t.getString("collection"),
                    style = t.getString("style"),
                    palette = palette,
                    type = when (t.getString("type")) {
                        "complete" -> ThemeType.COMPLETE
                        "wallpaper" -> ThemeType.WALLPAPER
                        else -> ThemeType.PREVIEW
                    },
                    layout = t.optString("layout", "nt"),
                    wallpaper = t.getString("wallpaper"),
                    thumb = t.getString("thumb"),
                    author = t.optString("author", "AESTRA"),
                    license = t.optString("license", ""),
                )
            }.getOrNull()
        }
        return CatalogData(o.optInt("version", 1), cols.distinct(), themes)
    }
}
