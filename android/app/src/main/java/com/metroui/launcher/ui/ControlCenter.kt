package com.metroui.launcher.ui

import android.app.Activity
import android.content.Context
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metroui.launcher.data.LauncherSettings
import com.metroui.launcher.data.PanelWidget
import com.metroui.launcher.data.QuickToggle
import com.metroui.launcher.ui.components.GlassCard
import com.metroui.launcher.ui.components.GlassIconButton
import com.metroui.launcher.ui.components.GradientButton
import com.metroui.launcher.ui.components.PanelWidgetCard
import com.metroui.launcher.ui.components.ReactionGame
import com.metroui.launcher.ui.components.toggleVisual
import com.metroui.launcher.ui.theme.LocalMetro
import com.metroui.launcher.util.SystemActions
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun runQuickToggle(
    context: Context,
    toggle: QuickToggle,
    onLock: () -> Unit,
    onSettings: () -> Unit,
    onTheme: () -> Unit
) {
    when (toggle) {
        QuickToggle.WIFI -> SystemActions.openWifi(context)
        QuickToggle.BLUETOOTH -> SystemActions.openBluetooth(context)
        QuickToggle.FLASHLIGHT -> SystemActions.toggleTorch(context)
        QuickToggle.DND -> SystemActions.setSilent(context, !SystemActions.isSilent(context))
        QuickToggle.AIRPLANE -> SystemActions.openAirplane(context)
        QuickToggle.ROTATION -> SystemActions.setAutoRotate(context, !SystemActions.isAutoRotate(context))
        QuickToggle.BATTERY_SAVER -> SystemActions.openBatterySaver(context)
        QuickToggle.LOCK -> onLock()
        QuickToggle.HOTSPOT -> SystemActions.openHotspot(context)
        QuickToggle.NFC -> SystemActions.openNfc(context)
        QuickToggle.CAST -> SystemActions.openCast(context)
        QuickToggle.SETTINGS -> onSettings()
        QuickToggle.WALLPAPER -> SystemActions.openWallpaper(context)
        QuickToggle.THEME -> onTheme()
    }
}

@Composable
fun ControlCenter(
    activity: Activity,
    settings: LauncherSettings,
    onClose: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLock: () -> Unit,
    onEditNotes: () -> Unit,
    onOpenClock: () -> Unit
) {
    val p = LocalMetro.current
    val context = LocalContext.current
    var brightness by remember { mutableStateOf(SystemActions.currentWindowBrightness(activity)) }
    var volume by remember { mutableStateOf(SystemActions.volume(context)) }
    var torch by remember { mutableStateOf(SystemActions.isTorchOn()) }
    var silent by remember { mutableStateOf(SystemActions.isSilent(context)) }
    var rotate by remember { mutableStateOf(SystemActions.isAutoRotate(context)) }
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) { while (true) { now = LocalTime.now(); delay(10_000) } }

    fun active(toggle: QuickToggle): Boolean = when (toggle) {
        QuickToggle.FLASHLIGHT -> torch
        QuickToggle.DND -> silent
        QuickToggle.ROTATION -> rotate
        QuickToggle.LOCK -> false
        else -> false
    }

    Box(Modifier.fillMaxSize()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable { onClose() }
        )
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF171022).copy(alpha = 0.98f),
                            Color(0xFF0D0917).copy(alpha = 0.97f)
                        )
                    )
                )
                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        now.format(DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())),
                        color = p.text, fontSize = 28.sp, fontWeight = FontWeight.Light
                    )
                    Text(
                        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault())).replaceFirstChar { it.uppercase() },
                        color = p.muted, fontSize = 11.sp
                    )
                }
                GlassIconButton(Icons.Rounded.Settings, onOpenSettings, 36.dp)
                Spacer(Modifier.width(8.dp))
                GlassIconButton(Icons.Rounded.Lock, onOpenLock, 36.dp)
                Spacer(Modifier.width(8.dp))
                GlassIconButton(Icons.Rounded.Close, onClose, 36.dp)
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.07f))
                    .padding(14.dp)
            ) {
                Column {
                    if (settings.panelShowBrightness) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.LightMode, null, tint = p.accent, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Brightness", color = p.text, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Text("${(brightness * 100).toInt()}%", color = p.muted, fontSize = 10.sp)
                        }
                        Slider(
                            value = brightness,
                            onValueChange = {
                                brightness = it
                                SystemActions.setWindowBrightness(activity, it)
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = p.accent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                            )
                        )
                    }
                    if (settings.panelShowVolume) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.VolumeUp, null, tint = p.accent, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Media volume", color = p.text, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Text("${(volume * 100).toInt()}%", color = p.muted, fontSize = 10.sp)
                        }
                        Slider(
                            value = volume,
                            onValueChange = { volume = it; SystemActions.setVolume(context, it) },
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = p.accent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                            )
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 2.dp)) {
                            PanelPill("Silent", silent, Icons.Rounded.DarkMode) {
                                silent = SystemActions.setSilent(context, !silent)
                            }
                            PanelPill("Ring", !silent, Icons.Rounded.VolumeUp) {
                                silent = !SystemActions.setSilent(context, false)
                            }
                            PanelPill("Rotate", rotate, Icons.Rounded.LightMode) {
                                rotate = SystemActions.setAutoRotate(context, !rotate)
                                rotate = SystemActions.isAutoRotate(context)
                            }
                        }
                    }
                }
            }

            val columns = settings.panelColumns.coerceIn(2, 5)
            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                settings.panelToggles.chunked(columns).forEach { rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEach { toggle ->
                            val visual = toggleVisual(toggle)
                            val isActive = active(toggle)
                            Column(
                                Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (isActive) p.accent else Color.White.copy(alpha = 0.07f))
                                    .clickable {
                                        when (toggle) {
                                            QuickToggle.FLASHLIGHT -> torch = SystemActions.toggleTorch(context)
                                            QuickToggle.DND -> silent = SystemActions.setSilent(context, !silent)
                                            QuickToggle.ROTATION -> {
                                                SystemActions.setAutoRotate(context, !rotate)
                                                rotate = SystemActions.isAutoRotate(context)
                                            }
                                            else -> runQuickToggle(context, toggle, onOpenLock, onOpenSettings, onOpenClock)
                                        }
                                    }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    visual.first, visual.second,
                                    tint = if (isActive) p.onAccent else p.text,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    visual.second,
                                    color = if (isActive) p.onAccent else p.text.copy(alpha = 0.85f),
                                    fontSize = 9.sp,
                                    maxLines = 1
                                )
                            }
                        }
                        repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            if (settings.panelWidgets.isNotEmpty()) {
                Text(
                    "WIDGETS", color = p.muted, fontSize = 9.sp, letterSpacing = 1.6.sp,
                    modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(end = 8.dp)) {
                    items(settings.panelWidgets) { widget ->
                        Box(Modifier.width(if (widget == PanelWidget.MUSIC) 220.dp else 190.dp)) {
                            PanelWidgetCard(widget, settings, onEditNotes)
                        }
                    }
                }
            }

            if (settings.panelGame) {
                Text(
                    "BREAK TIME", color = p.muted, fontSize = 9.sp, letterSpacing = 1.6.sp,
                    modifier = Modifier.padding(top = 18.dp, bottom = 8.dp)
                )
                ReactionGame(
                    highScore = settings.panelGameHighScore,
                    onHighScore = { score -> com.metroui.launcher.data.SettingsStore.update { it.copy(panelGameHighScore = score) } },
                    openSettings = onOpenSettings
                )
            }

            Row(
                Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickLink(Icons.Rounded.Palette, "Design", Modifier.weight(1f)) { onOpenSettings() }
                QuickLink(Icons.Rounded.Wallpaper, "Wallpaper", Modifier.weight(1f)) { SystemActions.openWallpaper(context) }
                QuickLink(Icons.Rounded.Lock, "Lock", Modifier.weight(1f)) { onOpenLock() }
            }
            GradientButton("Customize control center", modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp), onClick = onOpenSettings)
        }
    }
}

@Composable
private fun PanelPill(label: String, selected: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    val p = LocalMetro.current
    Row(
        Modifier
            .clip(CircleShape)
            .background(if (selected) p.accent else Color.White.copy(alpha = 0.08f))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (selected) p.onAccent else p.muted, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, color = if (selected) p.onAccent else p.text, fontSize = 9.sp)
    }
}

@Composable
private fun QuickLink(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val p = LocalMetro.current
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = p.accent, modifier = Modifier.size(18.dp))
        Text(label, color = p.text, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
    }
}
