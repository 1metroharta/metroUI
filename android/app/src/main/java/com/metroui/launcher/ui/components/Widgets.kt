package com.metroui.launcher.ui.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.provider.Settings
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metroui.launcher.data.AppEntry
import com.metroui.launcher.data.LauncherSettings
import com.metroui.launcher.data.LockWidget
import com.metroui.launcher.data.PanelWidget
import com.metroui.launcher.data.QuickToggle
import com.metroui.launcher.ui.theme.LocalMetro
import com.metroui.launcher.util.MetroNotification
import com.metroui.launcher.util.SystemActions
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.min
import kotlin.random.Random

/* -------------------------------- Weather -------------------------------- */

@Composable
fun WeatherWidget(city: String, modifier: Modifier = Modifier, wide: Boolean = false) {
    val p = LocalMetro.current
    val hour = LocalTime.now().hour
    val temp = 17 + (hour % 7)
    GlassCard(modifier, corner = 22.dp, contentPadding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFFFDE68A), Color(0xFFF59E0B).copy(alpha = 0.2f)))),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.WbSunny, null, tint = Color(0xFFFDE68A), modifier = Modifier.size(22.dp)) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("$temp°", color = p.text, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                Text(city.ifBlank { "Погода" }, color = p.muted, fontSize = 11.sp, maxLines = 1)
            }
            if (wide) {
                Column(horizontalAlignment = Alignment.End) {
                    Text("Очистить", color = p.text, fontSize = 12.sp)
                    Text("Д 24° · Н 15°", color = p.muted, fontSize = 10.sp)
                }
            }
        }
        Text(
            "Демо-погода · источник в настройках",
            color = p.muted.copy(alpha = 0.7f),
            fontSize = 8.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

/* --------------------------------- Music --------------------------------- */

@Composable
fun MusicWidget(modifier: Modifier = Modifier, compact: Boolean = false) {
    val p = LocalMetro.current
    val context = LocalContext.current
    var playing by remember { mutableStateOf(false) }
    val transition = rememberInfiniteTransition(label = "eq")
    val bars = (0..4).map { i ->
        transition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(420 + i * 130),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bar$i"
        )
    }
    GlassCard(modifier, corner = 24.dp, contentPadding = 14.dp) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(if (compact) 34.dp else 46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(p.accent, p.accent.copy(alpha = 0.4f)))),
                    contentAlignment = Alignment.Center
                ) {
                    Row(Modifier.height(if (compact) 14.dp else 18.dp), verticalAlignment = Alignment.CenterVertically) {
                        bars.forEach { value ->
                            Box(
                                Modifier
                                    .padding(horizontal = 1.dp)
                                    .width(2.dp)
                                    .height((if (compact) 14.dp else 18.dp) * (if (playing) value.value else 0.4f))
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.9f))
                            )
                        }
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Управление медиа", color = p.text, fontSize = if (compact) 12.sp else 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Текущая сессия", color = p.muted, fontSize = 10.sp)
                }
                Icon(Icons.Rounded.VolumeUp, null, tint = p.muted, modifier = Modifier.size(16.dp))
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MusicButton(Icons.Rounded.SkipPrevious, compact) { SystemActions.mediaKey(context, android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS) }
                Spacer(Modifier.width(10.dp))
                Box(
                    Modifier.size(if (compact) 34.dp else 42.dp).clip(CircleShape).background(p.accent)
                        .clickable {
                            playing = !playing
                            SystemActions.mediaKey(context, android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        null, tint = p.onAccent, modifier = Modifier.size(if (compact) 18.dp else 22.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                MusicButton(Icons.Rounded.SkipNext, compact) { SystemActions.mediaKey(context, android.view.KeyEvent.KEYCODE_MEDIA_NEXT) }
            }
        }
    }
}

@Composable
private fun MusicButton(icon: androidx.compose.ui.graphics.vector.ImageVector, compact: Boolean, onClick: () -> Unit) {
    val p = LocalMetro.current
    Box(
        Modifier.size(if (compact) 28.dp else 34.dp).clip(CircleShape).background(p.glass)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = p.text, modifier = Modifier.size(if (compact) 16.dp else 19.dp)) }
}

/* -------------------------------- Battery -------------------------------- */

data class BatteryInfo(val level: Int = 0, val charging: Boolean = false)

private fun readBattery(context: Context): BatteryInfo {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
    val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    return BatteryInfo((level * 100 / scale.coerceAtLeast(1)), charging)
}

@Composable
fun rememberBatteryInfo(): BatteryInfo {
    val context = LocalContext.current
    var info by remember { mutableStateOf(readBattery(context)) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context?, intent: Intent?) {
                info = readBattery(context)
            }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }
    return info
}

@Composable
fun BatteryWidget(settings: LauncherSettings, modifier: Modifier = Modifier) {
    val p = LocalMetro.current
    val battery = rememberBatteryInfo()
    GlassCard(modifier, corner = 22.dp, contentPadding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 4.dp.toPx()
                    drawArc(
                        color = Color.White.copy(alpha = 0.12f),
                        startAngle = -90f, sweepAngle = 360f, useCenter = false,
                        topLeft = Offset(stroke / 2, stroke / 2),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(p.accent, Color(0xFF22D3EE))),
                        startAngle = -90f,
                        sweepAngle = 360f * battery.level / 100f,
                        useCenter = false,
                        topLeft = Offset(stroke / 2, stroke / 2),
                        size = Size(size.width - stroke, size.height - stroke),
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Text("${battery.level}", color = p.text, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(if (battery.charging) "Зарядка" else "Батарея", color = p.muted, fontSize = 10.sp)
                Text(
                    if (settings.showBatteryPercent) "${battery.level}%" else if (battery.charging) "На зарядке" else "От батареи",
                    color = p.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold
                )
            }
            if (battery.charging) {
                Spacer(Modifier.weight(1f))
                Icon(Icons.Rounded.BatteryChargingFull, null, tint = p.accent, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/* -------------------------------- Calendar ------------------------------- */

@Composable
fun CalendarWidget(modifier: Modifier = Modifier, compact: Boolean = false) {
    val p = LocalMetro.current
    val today = remember { LocalDate.now() }
    val month = remember { YearMonth.from(today) }
    val days = remember { (1..month.lengthOfMonth()).toList() }
    val offset = remember { (month.atDay(1).dayOfWeek.value + 6) % 7 }
    GlassCard(modifier, corner = 22.dp, contentPadding = 12.dp) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    month.format(DateTimeFormatter.ofPattern("MMMM", Locale.getDefault()))
                        .replaceFirstChar { it.uppercase() },
                    color = p.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text("Сегодня ${today.dayOfMonth}", color = p.accent, fontSize = 10.sp)
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach {
                    Text(it, color = p.muted, fontSize = 8.sp, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            var day = 1
            val rows = ((offset + days.size + 6) / 7)
            repeat(rows) { week ->
                Row(Modifier.fillMaxWidth().padding(top = 2.dp)) {
                    repeat(7) { column ->
                        val index = week * 7 + column - offset
                        val active = index >= 0 && index < days.size
                        Box(Modifier.weight(1f).height(16.dp), contentAlignment = Alignment.Center) {
                            if (active) {
                                val isToday = day == today.dayOfMonth
                                Box(
                                    Modifier.size(15.dp).clip(CircleShape)
                                        .background(if (isToday) p.accent else Color.Transparent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "$day",
                                        color = if (isToday) p.onAccent else p.text.copy(alpha = 0.8f),
                                        fontSize = 8.sp
                                    )
                                }
                                day++
                            }
                        }
                    }
                }
            }
        }
    }
}

/* --------------------------------- Notes --------------------------------- */

@Composable
fun NotesWidget(
    text: String,
    modifier: Modifier = Modifier,
    onEdit: () -> Unit,
    expanded: Boolean = false
) {
    val p = LocalMetro.current
    GlassCard(modifier, corner = 22.dp, contentPadding = 14.dp, onClick = onEdit) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Заметки", color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.Edit, null, tint = p.accent, modifier = Modifier.size(15.dp))
            }
            Text(
                text.ifBlank { "Нажмите, чтобы записать заметку" },
                color = if (text.isBlank()) p.muted else p.text.copy(alpha = 0.85f),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                maxLines = if (expanded) 5 else 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
    }
}

/* --------------------------------- Quote --------------------------------- */

val quotes = listOf(
    "Простота — высшая изощрённость." to "Леонардо да Винчи",
    "Пусть работает, потом правильно, потом быстро." to "Kent Beck",
    "Детали — это и есть дизайн." to "Charles Eames",
    "Мы становимся тем, о чём думаем." to "Будда",
    "Дизайн — это видимый интеллект." to "Alina Wheeler",
    "Оставайтесь голодными, оставайтесь безрассудными." to "Steve Jobs"
)

@Composable
fun QuoteWidget(index: Int, modifier: Modifier = Modifier) {
    val p = LocalMetro.current
    val quote = quotes[index.coerceIn(0, quotes.lastIndex)]
    GlassCard(modifier, corner = 22.dp, contentPadding = 14.dp) {
        Column {
            Text("Цитата дня", color = p.accent, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Text("\u201C${quote.first}\u201D", color = p.text, fontSize = 12.sp, lineHeight = 16.sp, modifier = Modifier.padding(top = 6.dp))
            Text("— ${quote.second}", color = p.muted, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

/* ----------------------------- Quick toggles ---------------------------- */

@Composable
fun QuickTogglesWidget(
    toggles: List<QuickToggle>,
    modifier: Modifier = Modifier,
    onToggle: (QuickToggle) -> Unit
) {
    GlassCard(modifier, corner = 22.dp, contentPadding = 12.dp) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            toggles.take(4).forEach { toggle ->
                val info = toggleVisual(toggle)
                Box(
                    Modifier.size(38.dp).clip(RoundedCornerShape(14.dp)).background(LocalMetro.current.glass)
                        .clickable { onToggle(toggle) },
                    contentAlignment = Alignment.Center
                ) { Icon(info.first, null, tint = LocalMetro.current.accent, modifier = Modifier.size(18.dp)) }
            }
        }
    }
}

fun toggleVisual(toggle: QuickToggle): Pair<androidx.compose.ui.graphics.vector.ImageVector, String> = when (toggle) {
    QuickToggle.WIFI -> Icons.Rounded.Wifi to toggle.label
    QuickToggle.BLUETOOTH -> Icons.Rounded.Bluetooth to toggle.label
    QuickToggle.FLASHLIGHT -> Icons.Rounded.FlashlightOn to toggle.label
    QuickToggle.DND -> Icons.Rounded.DoNotDisturbOn to toggle.label
    QuickToggle.AIRPLANE -> Icons.Rounded.AirplanemodeActive to toggle.label
    QuickToggle.ROTATION -> Icons.Rounded.ScreenRotation to toggle.label
    QuickToggle.BATTERY_SAVER -> Icons.Rounded.BatterySaver to toggle.label
    QuickToggle.LOCK -> Icons.Rounded.Lock to toggle.label
    QuickToggle.HOTSPOT -> Icons.Rounded.WifiTethering to toggle.label
    QuickToggle.NFC -> Icons.Rounded.Nfc to toggle.label
    QuickToggle.CAST -> Icons.Rounded.Cast to toggle.label
    QuickToggle.SETTINGS -> Icons.Rounded.Settings to toggle.label
    QuickToggle.WALLPAPER -> Icons.Rounded.Wallpaper to toggle.label
    QuickToggle.THEME -> Icons.Rounded.Palette to toggle.label
}

/* --------------------------------- Timer --------------------------------- */

@Composable
fun TimerWidget(modifier: Modifier = Modifier, compact: Boolean = false) {
    val p = LocalMetro.current
    var total by remember { mutableIntStateOf(5 * 60) }
    var left by remember { mutableIntStateOf(5 * 60) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running && left > 0) {
            delay(1000)
            left -= 1
            if (left == 0) running = false
        }
    }
    GlassCard(modifier, corner = 22.dp, contentPadding = 14.dp) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Timer, null, tint = p.accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Таймер", color = p.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                if (!compact) Text("${total / 60} мин", color = p.muted, fontSize = 10.sp)
            }
            Text(
                "%02d:%02d".format(left / 60, left % 60),
                color = p.text,
                fontSize = if (compact) 22.sp else 30.sp,
                fontWeight = FontWeight.Light,
                fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                modifier = Modifier.padding(vertical = 6.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier.clip(CircleShape).background(p.accent).clickable {
                        if (left == 0) left = total
                        running = !running
                    }.padding(horizontal = 14.dp, vertical = 6.dp)
                ) { Text(if (running) "Пауза" else "Старт", color = p.onAccent, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
                Box(
                    Modifier.clip(CircleShape).background(p.glass).clickable {
                        running = false; total = (total + 300) % (30 * 60 + 1); if (total < 300) total = 300; left = total
                    }.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Refresh, null, tint = p.text, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("+5", color = p.text, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

/* -------------------------------- Notifications -------------------------- */

@Composable
fun NotificationRow(notification: MetroNotification, onDismiss: () -> Unit) {
    val p = LocalMetro.current
    val context = LocalContext.current
    val appLabel = remember(notification.packageName) {
        runCatching {
            val pm = context.packageManager
            pm.getApplicationLabel(pm.getApplicationInfo(notification.packageName, 0)).toString()
        }.getOrDefault(notification.packageName)
    }
    GlassCard(Modifier.fillMaxWidth(), corner = 18.dp, contentPadding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(p.accentSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(appLabel.take(1).uppercase(), color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(notification.title.ifBlank { appLabel }, color = p.text, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(notification.text, color = p.muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Box(Modifier.size(22.dp).clip(CircleShape).clickable { onDismiss() }, contentAlignment = Alignment.Center) {
                Text("×", color = p.muted, fontSize = 15.sp)
            }
        }
    }
}

fun hasNotificationAccess(context: Context): Boolean {
    val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: return false
    return enabled.split(":").any { it.contains(context.packageName) }
}

/* --------------------------------- Game ---------------------------------- */

@Composable
fun ReactionGame(
    highScore: Int,
    onHighScore: (Int) -> Unit,
    modifier: Modifier = Modifier,
    openSettings: () -> Unit
) {
    val p = LocalMetro.current
    var running by remember { mutableStateOf(false) }
    var startedAt by remember { mutableStateOf(0L) }
    var lastMs by remember { mutableStateOf<Long?>(null) }
    var targetX by remember { mutableStateOf(0.2f) }
    var targetY by remember { mutableStateOf(0.3f) }
    var best by remember { mutableIntStateOf(highScore) }
    LaunchedEffect(running) {
        if (running) {
            delay(3000)
            if (running) running = false
        }
    }
    GlassCard(modifier, corner = 24.dp, contentPadding = 14.dp) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Игра на реакцию", color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text("Лучший ${if (best == 0) "—" else "$best мс"}", color = p.muted, fontSize = 10.sp)
            }
            Box(
                Modifier.fillMaxWidth().height(150.dp).padding(top = 10.dp).clip(RoundedCornerShape(18.dp))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .clickable {
                        if (!running) {
                            if (startedAt == 0L) {
                                startedAt = System.currentTimeMillis()
                                targetX = Random.nextFloat() * 0.7f + 0.15f
                                targetY = Random.nextFloat() * 0.6f + 0.15f
                                running = true
                            }
                        } else {
                            val elapsed = System.currentTimeMillis() - startedAt
                            lastMs = elapsed
                            if (best == 0 || elapsed < best) {
                                best = elapsed.toInt()
                                onHighScore(best)
                            }
                            startedAt = 0L
                            running = false
                        }
                    },
                contentAlignment = Alignment.TopStart
            ) {
                if (running) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 18.dp, vertical = 18.dp),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(targetX)
                                .height(30.dp)
                        )
                    }
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier
                                .offsetFraction(targetX, targetY)
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(p.accent)
                        )
                    }
                    Text("Нажмите на точку", color = p.muted, fontSize = 10.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp))
                } else {
                    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(
                            lastMs?.let { "$it мс" } ?: "Нажмите, чтобы начать",
                            color = p.text, fontSize = 26.sp, fontWeight = FontWeight.Light
                        )
                        Text(
                            lastMs?.let { "Нажмите, чтобы повторить" } ?: "Проверьте реакцию",
                            color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }
            if (lastMs != null) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                    Icon(Icons.Rounded.Bolt, null, tint = p.accent, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Последний ${lastMs} мс · лучший $best мс", color = p.muted, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    Text("Сброс", color = p.accent, fontSize = 10.sp, modifier = Modifier.clickable { lastMs = null; best = 0; onHighScore(0) })
                }
            }
        }
    }
}

private fun Modifier.offsetFraction(x: Float, y: Float): Modifier = this.then(
    Modifier.layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        layout(placeable.width, placeable.height) {
            placeable.place((w * x).toInt() - placeable.width / 2, (h * y).toInt() - placeable.height / 2)
        }
    }
)

/* ------------------------------- Lock cards ------------------------------ */

@Composable
fun LockWidgetCard(widget: LockWidget, settings: LauncherSettings, onEditNotes: () -> Unit, modifier: Modifier = Modifier) {
    val p = LocalMetro.current
    when (widget) {
        LockWidget.MUSIC -> MusicWidget(modifier, compact = true)
        LockWidget.WEATHER -> WeatherWidget(settings.weatherCity, modifier)
        LockWidget.CALENDAR -> CalendarWidget(modifier, compact = true)
        LockWidget.BATTERY -> BatteryWidget(settings, modifier)
        LockWidget.NOTES -> NotesWidget(settings.notesText, modifier, onEditNotes)
        LockWidget.TIMER -> TimerWidget(modifier, compact = true)
        LockWidget.QUOTE -> QuoteWidget(settings.quoteIndex, modifier)
        LockWidget.STEPS -> GlassCard(modifier, corner = 22.dp, contentPadding = 14.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(p.accentSoft), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.ArrowForward, null, tint = p.accent, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Шаги", color = p.text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Демо · нужен датчик", color = p.muted, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
fun PanelWidgetCard(widget: PanelWidget, settings: LauncherSettings, onEditNotes: () -> Unit, modifier: Modifier = Modifier) {
    when (widget) {
        PanelWidget.MUSIC -> MusicWidget(modifier, compact = true)
        PanelWidget.NOTES -> NotesWidget(settings.notesText, modifier, onEditNotes)
        PanelWidget.TIMER -> TimerWidget(modifier, compact = true)
        PanelWidget.CALENDAR -> CalendarWidget(modifier, compact = true)
        PanelWidget.BATTERY -> BatteryWidget(settings, modifier)
    }
}

/* ------------------------------- App chip ------------------------------- */

@Composable
fun AppChip(app: AppEntry, onClick: () -> Unit, size: Dp = 42.dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable { onClick() }.padding(4.dp)) {
        StyledAppIcon(app.icon, app.label, com.metroui.launcher.data.IconStyle.GLASS, com.metroui.launcher.data.IconShape.SQUIRCLE, LocalMetro.current.accent, size)
    }
}
