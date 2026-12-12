package com.metroui.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metroui.launcher.data.AppEntry
import com.metroui.launcher.data.AppsRepository
import com.metroui.launcher.data.HomeWidget
import com.metroui.launcher.data.LauncherSettings
import com.metroui.launcher.data.QuickToggle
import com.metroui.launcher.ui.components.AppTile
import com.metroui.launcher.ui.components.BatteryWidget
import com.metroui.launcher.ui.components.CalendarWidget
import com.metroui.launcher.ui.components.GlassCard
import com.metroui.launcher.ui.components.GlassIconButton
import com.metroui.launcher.ui.components.GradientButton
import com.metroui.launcher.ui.components.MusicWidget
import com.metroui.launcher.ui.components.NotesWidget
import com.metroui.launcher.ui.components.QuoteWidget
import com.metroui.launcher.ui.components.StyledAppIcon
import com.metroui.launcher.ui.components.Wallpaper
import com.metroui.launcher.ui.components.WeatherWidget
import com.metroui.launcher.ui.components.rememberBatteryInfo
import com.metroui.launcher.ui.components.toggleVisual
import com.metroui.launcher.ui.theme.LocalMetro
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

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
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) { now = LocalTime.now(); delay(5000) }
    }

    val perPage = (settings.gridColumns * settings.gridRows).coerceAtLeast(1)
    val pages = remember(apps, perPage) {
        if (apps.isEmpty()) listOf(emptyList()) else apps.chunked(perPage)
    }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val dockApps = remember(settings.dockApps, apps) {
        if (settings.dockApps.isEmpty()) apps.take(4)
        else settings.dockApps.mapNotNull { name -> apps.firstOrNull { it.packageName == name } }.take(4)
    }
    val recents = remember(settings.recentApps, apps) {
        val recent = settings.recentApps.mapNotNull { name -> apps.firstOrNull { it.packageName == name } }.take(6)
        recent.ifEmpty { dockApps.take(4) }
    }
    val timeText = remember(now, settings.use24h, settings.showSeconds) {
        val base = DateTimeFormatter.ofPattern(if (settings.use24h) "HH:mm" else "h:mm", Locale.getDefault()).format(now)
        if (settings.showSeconds) base + ":" + now.second.toString().padStart(2, '0') else base
    }
    val dateText = remember(now) {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())).replaceFirstChar { it.uppercase() }
    }
    val greeting = when (now.hour) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        in 18..22 -> "Good evening"
        else -> "Good night"
    }
    val clockVisible = HomeWidget.CLOCK in settings.homeWidgets
    val stripWidgets = settings.homeWidgets.filter { it != HomeWidget.CLOCK }

    Box(modifier.fillMaxSize()) {
        Wallpaper(settings, systemWallpaper)

        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 18.dp)
                .pointerInput(settings.doubleTapLock) {
                    detectTapGestures(
                        onDoubleTap = { onOpenLock() }
                    )
                }
                .pointerInput(settings.swipeDownPanel, settings.swipeUpDrawer) {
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
        ) {
            if (settings.showStatusBar) {
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(greeting, color = p.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(dateText, color = p.muted, fontSize = 10.sp, maxLines = 1)
                }
                if (settings.showBatteryPercent) {
                    Text("${battery.level}%", color = p.muted, fontSize = 10.sp, modifier = Modifier.padding(end = 6.dp))
                }
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(p.glass)
                        .clickable { onOpenPanel() },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.KeyboardArrowDown, "Control center", tint = p.text, modifier = Modifier.size(19.dp)) }
                Spacer(Modifier.width(6.dp))
                GlassIconButton(Icons.Rounded.Apps, onOpenDrawer, 34.dp)
                Spacer(Modifier.width(6.dp))
                GlassIconButton(Icons.Rounded.Lock, onOpenLock, 34.dp)
                Spacer(Modifier.width(6.dp))
                GlassIconButton(Icons.Rounded.Settings, onOpenSettings, 34.dp)
            }

            }
            if (clockVisible) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        timeText,
                        color = p.text,
                        fontSize = 48.sp,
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
                            Text("${settings.weatherCity.ifBlank { "Weather" }} · 21°", color = p.muted, fontSize = 10.sp)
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
                        Text("Search apps", color = p.muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                        Text("All apps", color = p.accent, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) { pageIndex ->
                val pageApps = pages.getOrNull(pageIndex).orEmpty()
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(settings.gridRows) { row ->
                        Row(
                            Modifier.fillMaxWidth().weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            repeat(settings.gridColumns) { column ->
                                val app = pageApps.getOrNull(row * settings.gridColumns + column)
                                Box(
                                    Modifier.weight(1f).fillMaxSize(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    if (app != null) {
                                        AppTile(
                                            icon = app.icon,
                                            label = app.label,
                                            style = settings.iconStyle,
                                            shape = settings.iconShape,
                                            accent = p.accent,
                                            iconSize = settings.iconSize.dp,
                                            showLabel = settings.showLabels,
                                            cornerRadius = settings.cornerRadius.dp,
                                            modifier = Modifier.clickable { onLaunch(app) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (pages.size > 1) {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(pages.size) { index ->
                        Box(
                            Modifier
                                .padding(horizontal = 2.dp)
                                .size(width = if (index == pagerState.currentPage) 14.dp else 5.dp, height = 5.dp)
                                .clip(CircleShape)
                                .background(if (index == pagerState.currentPage) p.accent else p.muted.copy(alpha = 0.5f))
                        )
                    }
                }
            }

            if (settings.showQuickSwitch) {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("RECENT", color = p.muted, fontSize = 8.sp, letterSpacing = 1.4.sp, modifier = Modifier.padding(end = 8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.weight(1f)) {
                        recents.forEach { app ->
                            StyledAppIcon(
                                icon = app.icon,
                                label = app.label,
                                style = settings.iconStyle,
                                shape = settings.iconShape,
                                accent = p.accent,
                                size = 30.dp,
                                cornerRadius = 12.dp,
                                modifier = Modifier.clip(CircleShape).clickable { onLaunch(app) }
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clip(CircleShape).clickable { onOpenDrawer() }.padding(6.dp)
                    ) {
                        Text("All apps", color = p.accent, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            if (settings.showDock) {
                GlassCard(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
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
                            Icon(Icons.Rounded.Apps, "All apps", tint = p.accent, modifier = Modifier.size(23.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OnboardingCard(onStart: () -> Unit, onSetDefault: () -> Unit) {
    val p = LocalMetro.current
    GlassCard(corner = 30.dp, contentPadding = 22.dp, strong = true) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(54.dp).clip(RoundedCornerShape(18.dp))
                    .background(Brush.linearGradient(listOf(p.accent, Color(0xFF22D3EE)))),
                contentAlignment = Alignment.Center
            ) { Text("M", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black) }
            Text("Welcome to MetroUI", color = p.text, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
            Text(
                "Glass icons, 30 clock faces, lock screen widgets and a control center you can shape. Everything changes in settings.",
                color = p.muted,
                fontSize = 13.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(Modifier.height(16.dp))
            GradientButton("Set as default launcher", modifier = Modifier.fillMaxWidth(), onClick = onSetDefault)
            Spacer(Modifier.height(6.dp))
            androidx.compose.material3.TextButton(onClick = onStart) { Text("Explore first", color = p.accent) }
        }
    }
}
