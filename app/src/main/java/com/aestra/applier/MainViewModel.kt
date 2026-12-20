package com.aestra.applier

import android.app.Application
import androidx.annotation.StringRes
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aestra.applier.data.AestraTheme
import com.aestra.applier.data.Catalog
import com.aestra.applier.data.CatalogData
import com.aestra.applier.data.HistoryItem
import com.aestra.applier.data.Prefs
import com.aestra.applier.data.ThemeType
import com.aestra.applier.wallpaper.ApplyResult
import com.aestra.applier.wallpaper.FitMode
import com.aestra.applier.wallpaper.UndoResult
import com.aestra.applier.wallpaper.WallpaperApplier
import com.aestra.applier.wallpaper.WallpaperTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class UiMsg(@StringRes val res: Int, val arg: String? = null, val undoable: Boolean = false, val id: Long = System.nanoTime())

class MainViewModel(app: Application) : AndroidViewModel(app) {
    val catalog: CatalogData = Catalog.load(app)
    val prefs = Prefs(app)
    private val byId = catalog.themes.associateBy { it.id }

    var favorites by mutableStateOf(prefs.favorites())
        private set
    var history by mutableStateOf(prefs.history())
        private set
    var canUndo by mutableStateOf(prefs.lastTargets.isNotEmpty())
        private set
    var homeName by mutableStateOf<String?>(null)
        private set
    var lockName by mutableStateOf<String?>(null)
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<UiMsg?>(null)
        private set

    init { refresh() }

    val fit: FitMode
        get() = runCatching { FitMode.valueOf(prefs.fit) }.getOrDefault(FitMode.FILL)

    fun themeById(id: String): AestraTheme? = byId[id]

    private fun refresh() {
        history = prefs.history()
        canUndo = prefs.lastTargets.isNotEmpty()
        homeName = byId[prefs.cur("home")]?.name
        lockName = byId[prefs.cur("lock")]?.name
    }

    fun toggleFav(id: String) {
        favorites = if (id in favorites) favorites - id else favorites + id
        prefs.setFavorites(favorites)
    }

    fun apply(t: AestraTheme, target: WallpaperTarget, fit: FitMode) {
        if (busy || t.type == ThemeType.PREVIEW) return
        busy = true
        prefs.fit = fit.name
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                WallpaperApplier.apply(getApplication<Application>(), t, target, fit, prefs)
            }
            busy = false
            message = when (result) {
                ApplyResult.OK -> {
                    prefs.addHistory(HistoryItem(t.id, t.name, target.key, System.currentTimeMillis()))
                    refresh()
                    UiMsg(R.string.msg_applied, undoable = true)
                }
                ApplyResult.NOT_ALLOWED -> UiMsg(R.string.msg_not_allowed)
                ApplyResult.FAILED -> UiMsg(R.string.msg_failed)
            }
        }
    }

    fun undo() {
        if (busy) return
        busy = true
        viewModelScope.launch {
            val r = withContext(Dispatchers.IO) {
                WallpaperApplier.undo(getApplication<Application>(), prefs, fit) { byId[it] }
            }
            busy = false
            refresh()
            message = UiMsg(
                when (r) {
                    UndoResult.RESTORED_APP -> R.string.msg_undo_app
                    UndoResult.RESTORED_BACKUP -> R.string.msg_undo_backup
                    UndoResult.RESET_DEFAULT -> R.string.msg_undo_default
                    UndoResult.NOTHING -> R.string.msg_undo_none
                    UndoResult.FAILED -> R.string.msg_undo_failed
                }
            )
        }
    }

    fun clearHistory() { prefs.clearHistory(); refresh() }
    fun post(m: UiMsg) { message = m }
    fun consumeMessage() { message = null }
}
