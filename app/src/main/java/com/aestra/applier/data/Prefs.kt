package com.aestra.applier.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class HistoryItem(val id: String, val name: String, val target: String, val ts: Long)

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("aestra", Context.MODE_PRIVATE)

    fun favorites(): Set<String> = (sp.getStringSet("fav", emptySet()) ?: emptySet()).toSet()
    fun setFavorites(s: Set<String>) { sp.edit().putStringSet("fav", HashSet(s)).apply() }

    /** A corrupted history entry must never crash the app, so parsing failures return what could be read. */
    fun history(): List<HistoryItem> = try {
        val a = JSONArray(sp.getString("hist", "[]"))
        (0 until a.length()).mapNotNull {
            runCatching {
                val o = a.getJSONObject(it)
                HistoryItem(o.getString("id"), o.getString("name"), o.getString("target"), o.getLong("ts"))
            }.getOrNull()
        }
    } catch (e: Exception) {
        emptyList()
    }

    fun addHistory(h: HistoryItem) {
        val list = (listOf(h) + history()).take(50)
        val a = JSONArray()
        list.forEach { a.put(JSONObject().put("id", it.id).put("name", it.name).put("target", it.target).put("ts", it.ts)) }
        sp.edit().putString("hist", a.toString()).apply()
    }

    fun clearHistory() { sp.edit().remove("hist").apply() }

    var fit: String
        get() = sp.getString("fit", "FILL") ?: "FILL"
        set(v) { sp.edit().putString("fit", v).apply() }

    // Undo bookkeeping, one level deep. key is "home" or "lock".
    fun cur(key: String): String = sp.getString("cur_$key", "") ?: ""
    fun setCur(key: String, v: String) { sp.edit().putString("cur_$key", v).apply() }
    fun prev(key: String): String = sp.getString("prev_$key", "") ?: ""
    fun setPrev(key: String, v: String) { sp.edit().putString("prev_$key", v).apply() }

    var lastTargets: String
        get() = sp.getString("last_targets", "") ?: ""
        set(v) { sp.edit().putString("last_targets", v).apply() }
}
