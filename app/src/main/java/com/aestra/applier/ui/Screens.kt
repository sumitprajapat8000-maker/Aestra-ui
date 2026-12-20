package com.aestra.applier.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aestra.applier.MainViewModel
import com.aestra.applier.R
import com.aestra.applier.UiMsg
import com.aestra.applier.data.AestraTheme
import com.aestra.applier.data.ThemeType
import com.aestra.applier.widget.AnalogWidget
import com.aestra.applier.widget.BatteryWidget
import com.aestra.applier.widget.CalendarWidget
import com.aestra.applier.widget.ClockWidget
import com.aestra.applier.widget.pinWidget
import com.aestra.applier.wallpaper.FitMode
import com.aestra.applier.wallpaper.WallpaperTarget
import java.text.DateFormat
import java.util.Date

private val ScreenPad = 20.dp

@Composable
private fun Logo() {
    Row(Modifier.padding(horizontal = ScreenPad, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("AESTRA", style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp, letterSpacing = 3.sp))
        Text(" UI", style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp, letterSpacing = 3.sp), color = AxAccent)
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        title, style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(start = ScreenPad, end = ScreenPad, top = 22.dp, bottom = 10.dp),
    )
}

// ───────────────────────── HOME ─────────────────────────

@Composable
fun HomeScreen(vm: MainViewModel, onOpen: (String) -> Unit, onExplore: () -> Unit) {
    val themes = vm.catalog.themes
    val complete = themes.filter { it.type == ThemeType.COMPLETE }
    val sections = remember(themes) { listOf(
        R.string.sec_featured to complete.take(8),
        R.string.sec_popular to themes.filter { it.type == ThemeType.WALLPAPER },
        R.string.sec_trending to themes.filterIndexed { i, _ -> i % 5 == 2 }.take(6),
        R.string.sec_editors to complete.filterIndexed { i, _ -> i % 4 == 1 }.take(6),
        R.string.sec_new to themes.takeLast(6).reversed(),
    ) }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
        item { Logo() }
        item {
            Column(
                Modifier
                    .padding(horizontal = ScreenPad)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF2A2250), AxSurface)))
                    .padding(22.dp)
            ) {
                Text(stringResource(R.string.hero_title), style = MaterialTheme.typography.headlineMedium)
                Text(stringResource(R.string.hero_sub), color = AxDim, modifier = Modifier.padding(top = 10.dp, bottom = 16.dp))
                Button(onClick = onExplore) { Text(stringResource(R.string.browse_themes), fontWeight = FontWeight.Bold) }
            }
        }
        sections.forEach { (title, list) ->
            item(key = title) {
                Column {
                    SectionHeader(stringResource(title))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = ScreenPad),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(list, key = { it.id }) { t ->
                            ThemeCard(
                                t, t.id in vm.favorites, onClick = { onOpen(t.id) },
                                onFav = { vm.toggleFav(t.id) }, modifier = Modifier.width(140.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

// ───────────────────────── EXPLORE ─────────────────────────

@Composable
fun ExploreScreen(vm: MainViewModel, onOpen: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var cat by rememberSaveable { mutableStateOf("") }
    val q = query.trim()
    val list = vm.catalog.themes.filter {
        (cat.isEmpty() || it.collection == cat) &&
            (q.isEmpty() || it.name.contains(q, ignoreCase = true) || it.collection.contains(q, ignoreCase = true))
    }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = ScreenPad, end = ScreenPad, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Logo()
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(stringResource(R.string.search_hint), color = AxDim) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AxAccent, unfocusedBorderColor = Color.White.copy(alpha = 0.08f),
                        focusedContainerColor = AxSurface, unfocusedContainerColor = AxSurface,
                    ),
                )
                LazyRow(
                    modifier = Modifier.padding(top = 12.dp, bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item {
                        CategoryChip(stringResource(R.string.all), cat.isEmpty()) { cat = "" }
                    }
                    items(vm.catalog.collections) { c -> CategoryChip(c, cat == c) { cat = c } }
                }
            }
        }
        if (list.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState(stringResource(R.string.no_results), stringResource(R.string.no_results_sub))
            }
        }
        items(list, key = { it.id }) { t ->
            ThemeCard(t, t.id in vm.favorites, onClick = { onOpen(t.id) }, onFav = { vm.toggleFav(t.id) })
        }
    }
}

@Composable
private fun CategoryChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected, onClick = onClick, label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = AxSurface, labelColor = AxDim,
            selectedContainerColor = AxAccent, selectedLabelColor = AxOnAccent,
        ),
    )
}

// ───────────────────────── SAVED ─────────────────────────

@Composable
fun SavedScreen(vm: MainViewModel, onOpen: (String) -> Unit) {
    val list = vm.catalog.themes.filter { it.id in vm.favorites }
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = ScreenPad, end = ScreenPad, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Logo()
                Text(stringResource(R.string.saved_title), style = MaterialTheme.typography.headlineMedium)
            }
        }
        if (list.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptyState(stringResource(R.string.saved_empty), stringResource(R.string.saved_empty_sub))
            }
        }
        items(list, key = { it.id }) { t ->
            ThemeCard(t, true, onClick = { onOpen(t.id) }, onFav = { vm.toggleFav(t.id) })
        }
    }
}

// ───────────────────────── DETAIL ─────────────────────────

@Composable
fun DetailScreen(vm: MainViewModel, id: String, onBack: () -> Unit) {
    val t = vm.themeById(id)
    if (t == null) {
        EmptyState(stringResource(R.string.no_results), stringResource(R.string.no_results_sub))
        return
    }
    var showDialog by remember { mutableStateOf(false) }
    val fav = t.id in vm.favorites

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = ScreenPad)) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
        }
        PhonePreview(t)
        Spacer(Modifier.height(18.dp))
        Text(t.name, style = MaterialTheme.typography.headlineMedium)
        Text(
            stringResource(
                when (t.type) {
                    ThemeType.COMPLETE -> R.string.type_complete
                    ThemeType.WALLPAPER -> R.string.type_wallpaper
                    ThemeType.PREVIEW -> R.string.type_preview
                }
            ) + " · " + t.collection,
            color = AxDim, modifier = Modifier.padding(top = 2.dp),
        )
        Text(stringResource(R.string.palette), color = AxDim, fontSize = 12.sp, modifier = Modifier.padding(top = 16.dp))
        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            t.palette.forEach { c ->
                Box(Modifier.size(34.dp).clip(CircleShape).background(Color(c)))
            }
        }
        if (vm.busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 16.dp))
        Row(Modifier.padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = { showDialog = true },
                enabled = t.type != ThemeType.PREVIEW && !vm.busy,
                modifier = Modifier.weight(1f).height(52.dp),
            ) { Text(stringResource(R.string.apply_wallpaper), fontWeight = FontWeight.Bold) }
            OutlinedButton(onClick = { vm.toggleFav(t.id) }, modifier = Modifier.height(52.dp)) {
                Icon(
                    if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = stringResource(if (fav) R.string.cd_fav_remove else R.string.cd_fav_add),
                    tint = AxAccent,
                )
            }
        }
        if (t.type == ThemeType.PREVIEW) {
            Text(stringResource(R.string.preview_only_note), color = AxDim, modifier = Modifier.padding(top = 10.dp))
        }
        Text(
            stringResource(R.string.credit, t.author, t.license),
            color = AxDim, fontSize = 11.sp, modifier = Modifier.padding(top = 16.dp, bottom = 28.dp),
        )
    }

    if (showDialog) ApplyDialog(vm, t) { showDialog = false }
}

/** Phone frame with a Home / Lock mockup. The overlay ink flips to dark on light wallpapers so it stays readable. */
@Composable
private fun PhonePreview(t: AestraTheme) {
    var lock by rememberSaveable { mutableStateOf(false) }
    val ink = if (t.isLight) Color(0xFF14131A) else Color.White
    val time = remember { DateFormat.getTimeInstance(DateFormat.SHORT).format(Date()) }
    val date = remember { DateFormat.getDateInstance(DateFormat.FULL).format(Date()) }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth(0.62f)
                .aspectRatio(9f / 19.5f)
                .clip(RoundedCornerShape(38.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF8E8E96), Color(0xFF2B2B31), Color(0xFF55555C))))
                .padding(6.dp)
        ) {
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(32.dp))) {
                AssetImage(t.wallpaper, Modifier.fillMaxSize(), maxWidth = 900, description = t.name)
                if (lock) {
                    Column(
                        Modifier.align(Alignment.TopCenter).padding(top = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(time, color = ink, fontSize = 52.sp, fontFamily = Display, fontWeight = FontWeight.Bold)
                        Text(date, color = ink.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                } else {
                    Row(
                        Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        listOf(R.drawable.ic_phone, R.drawable.ic_msg, R.drawable.ic_chrome, R.drawable.ic_camera).forEach {
                            Image(painterResource(it), contentDescription = null, modifier = Modifier.size(34.dp))
                        }
                    }
                }
            }
        }
        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CategoryChip(stringResource(R.string.preview_tab_home), !lock) { lock = false }
            CategoryChip(stringResource(R.string.preview_tab_lock), lock) { lock = true }
        }
        Text(stringResource(R.string.preview_note), color = AxDim, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun ApplyDialog(vm: MainViewModel, t: AestraTheme, onDismiss: () -> Unit) {
    var target by remember { mutableStateOf(WallpaperTarget.HOME) }
    var fit by remember { mutableStateOf(vm.fit) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AxSurface,
        title = { Text(stringResource(R.string.where_apply)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                RadioRow(stringResource(R.string.target_home), target == WallpaperTarget.HOME) { target = WallpaperTarget.HOME }
                RadioRow(stringResource(R.string.target_lock), target == WallpaperTarget.LOCK) { target = WallpaperTarget.LOCK }
                RadioRow(stringResource(R.string.target_both), target == WallpaperTarget.BOTH) { target = WallpaperTarget.BOTH }
                Text(stringResource(R.string.fit_title), color = AxDim, modifier = Modifier.padding(top = 14.dp, bottom = 2.dp))
                RadioRow(stringResource(R.string.fit_fill), fit == FitMode.FILL) { fit = FitMode.FILL }
                RadioRow(stringResource(R.string.fit_fit), fit == FitMode.FIT) { fit = FitMode.FIT }
                RadioRow(stringResource(R.string.fit_center), fit == FitMode.CENTER) { fit = FitMode.CENTER }
            }
        },
        confirmButton = {
            TextButton(onClick = { vm.apply(t, target, fit); onDismiss() }) {
                Text(stringResource(R.string.apply), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

// ───────────────────────── APPLY ─────────────────────────

private data class Launcher(val pkg: String, val name: String)

// Only launchers whose icon-pack intent filters AESTRA declares in the manifest.
private val LAUNCHERS = listOf(
    Launcher("com.teslacoilsw.launcher", "Nova Launcher"),
    Launcher("app.lawnchair", "Lawnchair"),
    Launcher("ch.deletescape.lawnchair.plah", "Lawnchair"),
    Launcher("org.adw.launcher", "ADW Launcher"),
    Launcher("com.anddoes.launcher", "Apex Launcher"),
)

private fun openApp(ctx: Context, pkg: String) {
    try {
        ctx.packageManager.getLaunchIntentForPackage(pkg)?.let { ctx.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    } catch (e: Exception) {
    }
}

private fun isInstalled(ctx: Context, pkg: String): Boolean = try {
    ctx.packageManager.getPackageInfo(pkg, 0)
    true
} catch (e: Exception) {
    false
}

private fun openStore(ctx: Context, pkg: String) {
    try {
        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        try {
            ctx.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$pkg"))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (e2: Exception) {
        }
    }
}

@Composable
fun ApplyScreen(vm: MainViewModel) {
    val ctx = LocalContext.current
    val found = LAUNCHERS.filter { isInstalled(ctx, it.pkg) }
    val nova = found.any { it.pkg == "com.teslacoilsw.launcher" }
    val samsung = Build.MANUFACTURER.equals("samsung", ignoreCase = true)
    val none = stringResource(R.string.not_set_by_app)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = ScreenPad, end = ScreenPad, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Column { Logo(); Text(stringResource(R.string.apply_title), style = MaterialTheme.typography.headlineMedium) } }
        item {
            SectionCard(stringResource(R.string.wallpaper_section)) {
                Text(stringResource(R.string.current_home, vm.homeName ?: none), color = AxDim)
                Text(stringResource(R.string.current_lock, vm.lockName ?: none), color = AxDim)
                if (vm.busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 10.dp))
                OutlinedButton(
                    onClick = { vm.undo() }, enabled = vm.canUndo && !vm.busy,
                    modifier = Modifier.padding(top = 12.dp),
                ) { Text(stringResource(R.string.undo_last)) }
            }
        }
        item {
            SectionCard(stringResource(R.string.icons_title)) {
                Text(
                    if (found.isEmpty()) stringResource(R.string.launcher_none)
                    else stringResource(R.string.launcher_detected, found.map { it.name }.distinct().joinToString(", ")),
                    color = if (found.isEmpty()) AxDim else AxAccent, fontWeight = FontWeight.Bold,
                )
                Text(stringResource(R.string.icons_steps), color = AxDim, modifier = Modifier.padding(top = 8.dp))
                found.firstOrNull()?.let { l ->
                    OutlinedButton(onClick = { openApp(ctx, l.pkg) }, modifier = Modifier.padding(top = 12.dp)) {
                        Text(stringResource(R.string.open_launcher, l.name), fontWeight = FontWeight.Bold)
                    }
                }
                if (!nova) {
                    Button(onClick = { openStore(ctx, "com.teslacoilsw.launcher") }, modifier = Modifier.padding(top = 12.dp)) {
                        Text(stringResource(R.string.get_nova), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (samsung) {
            item {
                SectionCard(stringResource(R.string.samsung_title)) {
                    Text(stringResource(R.string.samsung_body), color = AxDim)
                }
            }
        }
        item {
            SectionCard(stringResource(R.string.widgets_title)) {
                val rows = listOf(
                    Triple(R.string.widget_clock, ClockWidget::class.java, 0),
                    Triple(R.string.widget_analog, AnalogWidget::class.java, 1),
                    Triple(R.string.widget_calendar, CalendarWidget::class.java, 2),
                    Triple(R.string.widget_battery, BatteryWidget::class.java, 3),
                )
                rows.forEach { (label, cls, _) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(label), modifier = Modifier.weight(1f))
                        TextButton(onClick = {
                            vm.post(
                                if (pinWidget(ctx, cls)) UiMsg(R.string.msg_widget_added) else UiMsg(R.string.msg_widget_manual)
                            )
                        }) { Text(stringResource(R.string.add), fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

// ───────────────────────── PROFILE ─────────────────────────

@Composable
fun ProfileScreen(vm: MainViewModel, onOpen: (String) -> Unit) {
    val ctx = LocalContext.current
    var showLicenses by remember { mutableStateOf(false) }
    val version = remember {
        try { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "" } catch (e: Exception) { "" }
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = ScreenPad, end = ScreenPad, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Column { Logo(); Text(stringResource(R.string.profile_title), style = MaterialTheme.typography.headlineMedium) } }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat(vm.history.size.toString(), stringResource(R.string.stat_applied), Modifier.weight(1f))
                Stat(vm.favorites.size.toString(), stringResource(R.string.stat_saved), Modifier.weight(1f))
            }
        }
        item {
            SectionCard(stringResource(R.string.language_title)) { Text(stringResource(R.string.language_body), color = AxDim) }
        }
        item {
            SectionCard(stringResource(R.string.privacy_title)) {
                Text(stringResource(R.string.privacy_body), color = AxDim)
                Text(stringResource(R.string.cloud_note), color = AxDim, modifier = Modifier.padding(top = 8.dp))
            }
        }
        item {
            SectionCard(stringResource(R.string.history_title)) {
                if (vm.history.isEmpty()) {
                    Text(stringResource(R.string.history_empty), color = AxDim)
                } else {
                    val df = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                    vm.history.take(10).forEach { h ->
                        val known = vm.themeById(h.id) != null
                        Row(
                            Modifier.fillMaxWidth().then(if (known) Modifier.clickable { onOpen(h.id) } else Modifier).padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(h.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val where = when (h.target) { "home" -> R.string.target_home; "lock" -> R.string.target_lock; else -> R.string.target_both }
                                Text(stringResource(where) + " · " + df.format(Date(h.ts)), color = AxDim, fontSize = 12.sp)
                            }
                        }
                    }
                    TextButton(onClick = { vm.clearHistory() }) { Text(stringResource(R.string.clear_history)) }
                }
            }
        }
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { showLicenses = true }.background(AxSurface).padding(16.dp)) {
                Text(stringResource(R.string.licenses_title), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.version, version), color = AxDim, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
    if (showLicenses) {
        val text = remember {
            try { ctx.assets.open("LICENSES.txt").bufferedReader().use { it.readText() } } catch (e: Exception) { "" }
        }
        AlertDialog(
            onDismissRequest = { showLicenses = false },
            containerColor = AxSurface,
            title = { Text(stringResource(R.string.licenses_title)) },
            text = { Text(text, fontSize = 12.sp, modifier = Modifier.verticalScroll(rememberScrollState())) },
            confirmButton = { TextButton(onClick = { showLicenses = false }) { Text(stringResource(R.string.close)) } },
        )
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(14.dp)).background(AxSurface).padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.headlineMedium)
        Text(label, color = AxDim, fontSize = 12.sp)
    }
}
