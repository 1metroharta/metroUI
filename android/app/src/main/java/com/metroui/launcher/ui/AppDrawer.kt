package com.metroui.launcher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metroui.launcher.data.AppEntry
import com.metroui.launcher.data.LauncherSettings
import com.metroui.launcher.data.SortMode
import com.metroui.launcher.ui.components.AppTile
import com.metroui.launcher.ui.components.GlassCard
import com.metroui.launcher.ui.components.GlassIconButton
import com.metroui.launcher.ui.components.Wallpaper
import com.metroui.launcher.ui.theme.LocalMetro

@Composable
fun AppDrawer(
    settings: LauncherSettings,
    apps: List<AppEntry>,
    systemWallpaper: ImageBitmap?,
    onClose: () -> Unit,
    onLaunch: (AppEntry) -> Unit,
    onOpenSettings: () -> Unit
) {
    val p = LocalMetro.current
    var query by remember { mutableStateOf("") }
    val context = LocalContext.current
    val visibleApps = remember(apps, query, settings.appSort, settings.hiddenApps) {
        val filtered = apps
            .filterNot { it.packageName in settings.hiddenApps }
            .filter { query.isBlank() || it.label.contains(query, ignoreCase = true) }
        when (settings.appSort) {
            SortMode.A_Z -> filtered.sortedBy { it.label.lowercase() }
            SortMode.Z_A -> filtered.sortedByDescending { it.label.lowercase() }
            SortMode.RECENT -> filtered.sortedByDescending { settings.recentApps.indexOf(it.packageName).takeIf { i -> i >= 0 } ?: 999 }
            SortMode.MOST_USED -> filtered.sortedByDescending { it.launchCount }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Wallpaper(settings, systemWallpaper)
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.18f)))
        Column(
            Modifier
                .fillMaxSize()
                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
                .padding(horizontal = 18.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Все приложения", color = p.text, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("${visibleApps.size} приложений", color = p.muted, fontSize = 11.sp)
                }
                GlassIconButton(Icons.Rounded.Settings, onOpenSettings, 38.dp)
                Spacer(Modifier.width(8.dp))
                GlassIconButton(Icons.Rounded.Close, onClose, 38.dp)
            }

            GlassCard(corner = 20.dp, contentPadding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Search, null, tint = p.muted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.weight(1f)) {
                        if (query.isEmpty()) {
                            Text("Поиск приложений", color = p.muted, fontSize = 14.sp)
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = { query = it },
                            textStyle = TextStyle(color = p.text, fontSize = 14.sp),
                            singleLine = true,
                            cursorBrush = SolidColor(p.accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (query.isNotEmpty()) {
                        Text(
                            "Очистить",
                            color = p.accent,
                            fontSize = 11.sp,
                            modifier = Modifier.clickable { query = "" }.padding(4.dp)
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(settings.appDrawerColumns),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(visibleApps, key = { it.packageName + it.activityName }) { app ->
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                        AppTile(
                            icon = app.icon,
                            label = app.label,
                            style = settings.iconStyle,
                            shape = settings.iconShape,
                            accent = p.accent,
                            iconSize = settings.iconSize.dp,
                            showLabel = true,
                            cornerRadius = settings.cornerRadius.dp,
                            modifier = Modifier.clickable { onLaunch(app) }
                        )
                    }
                }
            }
        }
    }
}
