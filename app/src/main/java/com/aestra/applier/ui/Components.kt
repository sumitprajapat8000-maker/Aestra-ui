package com.aestra.applier.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aestra.applier.R
import com.aestra.applier.data.Assets
import com.aestra.applier.data.AestraTheme
import com.aestra.applier.data.ThemeType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Loads a bundled image off the main thread, with an in-memory cache. */
@Composable
fun AssetImage(path: String, modifier: Modifier = Modifier, maxWidth: Int = 0, description: String? = null) {
    val ctx = LocalContext.current.applicationContext
    val bmp by produceState<Bitmap?>(null, path, maxWidth) {
        value = withContext(Dispatchers.IO) { Assets.cached(ctx, path, maxWidth) }
    }
    Box(modifier.background(AxSurface)) {
        bmp?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = description,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
fun ThemeCard(t: AestraTheme, fav: Boolean, onClick: () -> Unit, onFav: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.cd_theme, t.name, t.collection)
    val shape = RoundedCornerShape(22.dp)
    Box(modifier) {
        Column(
            Modifier
                .clip(shape)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics(mergeDescendants = true) { contentDescription = label }
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(9f / 19.5f)
                    .clip(shape)
                    .border(1.dp, Color.White.copy(alpha = 0.1f), shape)
            ) {
                AssetImage(t.thumb, Modifier.fillMaxSize(), maxWidth = 360)
                val preview = t.type == ThemeType.PREVIEW
                Text(
                    text = stringResource(if (preview) R.string.type_preview else R.string.free),
                    color = if (preview) AxOnAccent else AxText,
                    fontSize = 11.sp,
                    fontWeight = if (preview) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (preview) AxAccent else Color(0xAA000000))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                )
            }
            Text(
                t.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                stringResource(
                    when (t.type) {
                        ThemeType.COMPLETE -> R.string.type_complete
                        ThemeType.WALLPAPER -> R.string.type_wallpaper
                        ThemeType.PREVIEW -> R.string.type_preview
                    }
                ) + " · " + t.collection,
                color = AxDim, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onFav, modifier = Modifier.align(Alignment.TopEnd).size(44.dp)) {
            Icon(
                if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = stringResource(if (fav) R.string.cd_fav_remove else R.string.cd_fav_add),
                tint = AxAccent,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xAA000000)).padding(6.dp),
            )
        }
    }
}

@Composable
fun SectionCard(title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(AxSurface)
            .padding(PaddingValues(16.dp))
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Column(Modifier.padding(top = 8.dp)) { content() }
    }
}

@Composable
fun RadioRow(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text, modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp))
    }
}

@Composable
fun EmptyState(title: String, sub: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(sub, color = AxDim, modifier = Modifier.padding(top = 8.dp))
    }
}
