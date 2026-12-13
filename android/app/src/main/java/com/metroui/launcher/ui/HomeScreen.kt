package com.metroui.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.metroui.launcher.data.AppEntry
import com.metroui.launcher.data.HomeWidget
import com.metroui.launcher.data.LauncherSettings
import com.metroui.launcher.data.SettingsStore
import com.metroui.launcher.data.WallpaperStyle
import com.metroui.launcher.ui.components.BatteryWidget
import com.metroui.launcher.ui.components.CalendarWidget
import com.metroui.launcher.ui.components.Chip
import com.metroui.launcher.ui.components.GlassCard
import com.metroui.launcher.ui.components.GlassIconButton
import com.metroui.launcher.ui.components.MusicWidget
import com.metroui.launcher.ui.components.NotesWidget
import com.metroui.launcher.ui.components.QuoteWidget
import com.metroui.launcher.ui.components.StyledAppIcon
import com.metroui.launcher.ui.components.Wallpaper
import com.metroui.launcher.ui.components.WallpaperThumb
import com.metroui.launcher.ui.components.WeatherWidget
import com.metroui.launcher.ui.components.rememberBatteryInfo
import com.metroui.launcher.ui.components.toggleVisual
import com.metroui.launcher.ui.theme.LocalMetro
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    settings: LauncherSettings,
    apps: List<AppEntry>,
    systemWallpaper: ImageBitmap?,
    onOpenDrawer: () -> Unit,
    onOpenPanel: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLock: () -> Unit,
    onLaunch: (AppEntry) -> Unit,
    onEditNotes: () -> Unit,
    onOpenClockPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalMetro.current
    val context = LocalContext.current
    val battery = rememberBatteryInfo()
    val lifecycle = LocalLifecycleOwner.current
    var styleOpen by remember { mutableStateOf(false) }
    var now by remember { mutableStateOf(LocalTime.now()) }

    // One wake-up per minute (or per second when seconds are on), and only while the screen is visible.
    LaunchedEffect(settings.showSeconds) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                now = LocalTime.now()
                val period = if (settings.showSeconds) 1_000L else 60_000L
                val wait = period - (System.currentTimeMillis() % period)
                delay(wait.coerceAtLeast(150L))
            }
        }
    }

    val dockApps = remember(settings.dockApps, apps) {
        if (settings.dockApps.isEmpty()) apps.take(4)
        else settings.dockApps.mapNotNull { name -> apps.firstOrNull { it.packageName == name } }.take(4)
    }
    val recents = remember(settings.recentApps, apps, dockApps) {
        val recent = settings.recentApps.mapNotNull { name -> apps.firstOrNull { it.packageName == name } }.take(6)
        recent.ifEmpty { dockApps.take(4) }
    }
    val timeText = remember(now, settings.use24h, settings.showSeconds) {
        val base = DateTimeFormatter.ofPattern(if (settings.use24h) "HH:mm" else "h:mm", Locale.getDefault()).format(now)
        if (settings.showSeconds) base + ":" + now.second.toString().padStart(2, '0') else base
    }
    val dateText = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
            .replaceFirstChar { it.uppercase() }
    }
    val greeting = when (now.hour) {
        in 5..11 -> "Доброе утро"
        in 12..17 -> "Добрый день"
        in 18..22 -> "Добрый вечер"
        else -> "Доброй ночи"
    }
    val clockVisible = HomeWidget.CLOCK in settings.homeWidgets
    val stripWidgets = settings.homeWidgets.filter { it != HomeWidget.CLOCK }

    Box(modifier.fillMaxSize()) {
        Wallpaper(settings, systemWallpaper)

        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp)
                .pointerInput(settings.doubleTapLock, settings.swipeDownPanel, settings.swipeUpDrawer) {
                    var total = 0f
                    detectVerticalDragGestures(
                        onVerticalDrag = { _, amount -> total += amount },
                        onDragEnd = {
                            if (total > 120f && settings.swipeDownPanel) onOpenPanel()
                            if (total < -120f && settings.swipeUpDrawer) onOpenDrawer()
                            total = 0f
                        },
                        onDragCancel = { total = 0f }
                    )
                }
                .pointerInput(settings.doubleTapLock) {
                    detectTapGestures(
                        onLongPress = { styleOpen = true },
                        onDoubleTap = { if (settings.doubleTapLock) onOpenLock() }
                    )
                }
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(greeting, color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(dateText, color = p.muted, fontSize = 10.sp, maxLines = 1)
                }
                if (settings.showBatteryPercent) {
                    Text("${battery.level}%", color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(end = 6.dp))
                }
                GlassIconButton(Icons.Rounded.KeyboardArrowDown, onOpenPanel, 34.dp)
                Spacer(Modifier.width(6.dp))
                GlassIconButton(Icons.Rounded.Tune, { styleOpen = true }, 34.dp)
                Spacer(Modifier.width(6.dp))
                GlassIconButton(Icons.Rounded.Settings, onOpenSettings, 34.dp)
            }

            if (clockVisible) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        timeText,
                        color = p.text,
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = (-2).sp
                    )
                    if (!settings.use24h) {
                        Text(
                            if (now.hour < 12) "AM" else "PM",
                            color = p.accent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 5.dp, bottom = 12.dp)
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.padding(bottom = 8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(p.accent))
                            Spacer(Modifier.width(5.dp))
                            Text("${settings.weatherCity.ifBlank { "Погода" }} · 21°", color = p.muted, fontSize = 10.sp)
                        }
                        Text("MetroUI", color = p.muted.copy(alpha = 0.7f), fontSize = 9.sp, letterSpacing = 1.4.sp)
                    }
                }
            }

            if (stripWidgets.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    items(stripWidgets) { widget ->
                        val width = when (widget) {
                            HomeWidget.MUSIC -> 228.dp
                            HomeWidget.QUOTE -> 220.dp
                            HomeWidget.CALENDAR -> 190.dp
                            HomeWidget.NOTES -> 190.dp
                            HomeWidget.TOGGLES -> 178.dp
                            else -> 172.dp
                        }
                        Box(Modifier.width(width)) {
                            when (widget) {
                                HomeWidget.WEATHER -> WeatherWidget(settings.weatherCity)
                                HomeWidget.MUSIC -> MusicWidget()
                                HomeWidget.BATTERY -> BatteryWidget(settings)
                                HomeWidget.CALENDAR -> CalendarWidget()
                                HomeWidget.NOTES -> NotesWidget(settings.notesText, onEdit = onEditNotes)
                                HomeWidget.QUOTE -> QuoteWidget(settings.quoteIndex)
                                HomeWidget.TOGGLES -> GlassCard(corner = 22.dp, contentPadding = 12.dp) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        settings.panelToggles.take(4).forEach { toggle ->
                                            val visual = toggleVisual(toggle)
                                            Box(
                                                Modifier.size(34.dp).clip(RoundedCornerShape(12.dp)).background(p.glass)
                                                    .clickable {
                                                        runQuickToggle(context, toggle, onOpenLock, onOpenSettings, onOpenClockPicker)
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) { Icon(visual.first, visual.second, tint = p.accent, modifier = Modifier.size(17.dp)) }
                                        }
                                    }
                                }
                                HomeWidget.CLOCK -> Unit
                            }
                        }
                    }
                }
            }

            if (settings.showSearchBar) {
                GlassCard(
                    Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    corner = 18.dp,
                    contentPadding = 10.dp,
                    onClick = onOpenDrawer
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Search, null, tint = p.muted, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Поиск приложений", color = p.muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text("Все приложения", color = p.accent, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            if (settings.showQuickSwitch) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(p.glass)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("НЕДАВНИЕ", color = p.muted, fontSize = 9.sp, letterSpacing = 1.4.sp, modifier = Modifier.weight(1f))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clip(CircleShape).clickable { onOpenDrawer() }.padding(4.dp)
                        ) {
                            Text("Все приложения", color = p.accent, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                            Icon(Icons.Rounded.ChevronRight, null, tint = p.accent, modifier = Modifier.size(14.dp))
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        recents.forEach { app ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(56.dp)) {
                                StyledAppIcon(
                                    icon = app.icon,
                                    label = app.label,
                                    style = settings.iconStyle,
                                    shape = settings.iconShape,
                                    accent = p.accent,
                                    size = 46.dp,
                                    cornerRadius = 18.dp,
                                    modifier = Modifier.clickable { onLaunch(app) }
                                )
                                Text(
                                    app.label,
                                    color = p.text,
                                    fontSize = 9.sp,
                                    maxLines = 1,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (settings.showDock) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 10.dp),
                    corner = 30.dp,
                    contentPadding = 10.dp,
                    strong = true
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dockApps.forEach { app ->
                            StyledAppIcon(
                                icon = app.icon,
                                label = app.label,
                                style = settings.iconStyle,
                                shape = settings.iconShape,
                                accent = p.accent,
                                size = 46.dp,
                                cornerRadius = 18.dp,
                                modifier = Modifier.clickable { onLaunch(app) }
                            )
                        }
                        Box(
                            Modifier.size(46.dp).clip(RoundedCornerShape(18.dp)).background(p.accentSoft)
                                .clickable { onOpenDrawer() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Apps, "Все приложения", tint = p.accent, modifier = Modifier.size(23.dp))
                        }
                    }
                }
            }
        }
    }

    if (styleOpen) {
        HomeStyleSheet(
            settings = settings,
            systemWallpaper = systemWallpaper,
            onClose = { styleOpen = false },
            onOpenSettings = { styleOpen = false; onOpenSettings() }
        )
    }
}

@Composable
private fun HomeStyleSheet(
    settings: LauncherSettings,
    systemWallpaper: ImageBitmap?,
    onClose: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val p = LocalMetro.current
    fun update(block: (LauncherSettings) -> LauncherSettings) = SettingsStore.update(block)

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)).clickable { onClose() }
        )
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF191C20), Color(0xFF101215))))
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Оформление", color = p.text, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Главный экран", color = p.muted, fontSize = 11.sp)
                }
                GlassIconButton(Icons.Rounded.Close, onClose, 36.dp)
            }

            Text(
                "ОБОИ",
                color = p.muted, fontSize = 10.sp, letterSpacing = 1.6.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WallpaperStyle.entries.forEach { style ->
                    WallpaperThumb(style, settings.wallpaper == style, onClick = {
                        update { s ->
                            s.copy(wallpaper = style, useSystemWallpaper = style == WallpaperStyle.SYSTEM)
                        }
                    })
                }
            }

            Text(
                "РАЗМЫТИЕ",
                color = p.muted, fontSize = 10.sp, letterSpacing = 1.6.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp)
            )
            Slider(
                value = settings.wallpaperBlur,
                onValueChange = { value -> update { s -> s.copy(wallpaperBlur = value) } },
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = p.accent,
                    inactiveTrackColor = p.glassStrong
                )
            )

            Text(
                "ЗАТЕМНЕНИЕ",
                color = p.muted, fontSize = 10.sp, letterSpacing = 1.6.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp)
            )
            Slider(
                value = settings.wallpaperDim,
                onValueChange = { value -> update { s -> s.copy(wallpaperDim = value) } },
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = p.accent,
                    inactiveTrackColor = p.glassStrong
                )
            )

            Text(
                "ВИДЖЕТЫ",
                color = p.muted, fontSize = 10.sp, letterSpacing = 1.6.sp,
                fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 10.dp, bottom = 8.dp)
            )
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HomeWidget.entries.forEach { widget ->
                    val on = widget in settings.homeWidgets
                    Chip(widget.label, on) {
                        update { s ->
                            s.copy(homeWidgets = if (on) s.homeWidgets - widget else s.homeWidgets + widget)
                        }
                    }
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(p.accent)
                    .clickable { onOpenSettings() }
                    .padding(vertical = 13.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text("Все настройки", color = p.onAccent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

