package com.metroui.launcher.ui

import android.content.Intent
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.North
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metroui.launcher.data.LauncherSettings
import com.metroui.launcher.data.LockWidget
import com.metroui.launcher.data.SettingsStore
import com.metroui.launcher.ui.components.ClockFace
import com.metroui.launcher.ui.components.GlassCard
import com.metroui.launcher.ui.components.LockWidgetCard
import com.metroui.launcher.ui.components.NotificationRow
import com.metroui.launcher.ui.components.Wallpaper
import com.metroui.launcher.ui.components.hasNotificationAccess
import com.metroui.launcher.ui.components.rememberBatteryInfo
import com.metroui.launcher.ui.theme.LocalMetro
import com.metroui.launcher.util.NotificationHub
import com.metroui.launcher.util.SystemActions
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun LockScreen(
    settings: LauncherSettings,
    systemWallpaper: ImageBitmap?,
    onUnlock: () -> Unit,
    onEditNotes: () -> Unit,
    preview: Boolean = false,
    onOpenNotificationSettings: () -> Unit
) {
    val p = LocalMetro.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val battery = rememberBatteryInfo()
    val notifications by NotificationHub.items.collectAsStateWithLifecycle()
    val dismissed = remember { mutableStateOf<Set<String>>(emptySet()) }
    var pin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var drag by remember { mutableFloatStateOf(0f) }
    var torchOn by remember { mutableStateOf(SystemActions.isTorchOn()) }
    val now = LocalTime.now()
    val timeText = remember(now) {
        DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault()).format(now)
    }

    Box(Modifier.fillMaxSize()) {
        Wallpaper(settings, systemWallpaper)

        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
                .padding(horizontal = 20.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(34.dp).clip(CircleShape).background(p.glass),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.Lock, null, tint = p.text, modifier = Modifier.size(16.dp)) }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text("Заблокировано", color = p.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Экран блокировки MetroUI", color = p.muted, fontSize = 9.sp)
                }
                Text("${battery.level}%", color = p.muted, fontSize = 11.sp)
            }

            Box(
                Modifier.fillMaxWidth().padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                ClockFace(
                    style = settings.lockClock,
                    accent = p.accent,
                    use24h = settings.use24h,
                    showSeconds = settings.showSeconds,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (settings.lockShowDate) {
                Text(
                    LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
                        .replaceFirstChar { it.uppercase() },
                    color = p.muted,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            if (settings.lockWidgets.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 14.dp)
                ) {
                    items(settings.lockWidgets) { widget ->
                        Box(Modifier.width(if (widget == LockWidget.WEATHER || widget == LockWidget.MUSIC) 200.dp else 172.dp)) {
                            LockWidgetCard(widget, settings, onEditNotes)
                        }
                    }
                }
            }

            if (settings.lockShowNotifications) {
                if (!hasNotificationAccess(context)) {
                    GlassCard(Modifier.fillMaxWidth(), corner = 18.dp, contentPadding = 12.dp, onClick = onOpenNotificationSettings) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Notifications, null, tint = p.accent, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Показывать уведомления", color = p.text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text("Нажмите, чтобы дать доступ к уведомлениям", color = p.muted, fontSize = 10.sp)
                            }
                        }
                    }
                } else {
                    val visible = notifications.filterNot { it.key in dismissed.value }.take(2)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        visible.forEach { notification ->
                            NotificationRow(notification, onDismiss = {
                                dismissed.value = dismissed.value + notification.key
                            })
                        }
                        if (visible.isEmpty()) {
                            Text("Нет уведомлений", color = p.muted, fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LockShortcut(Icons.Rounded.FlashlightOn, torchOn) {
                    torchOn = SystemActions.toggleTorch(context)
                    if (settings.lockHaptics) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                Spacer(Modifier.width(18.dp))
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(p.glass)
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.CameraAlt, null, tint = p.text, modifier = Modifier.size(19.dp)) }
            }

            Spacer(Modifier.height(14.dp))

            if (settings.lockPinEnabled) {
                Text("Введите PIN", color = p.text, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
                Row(
                    Modifier.padding(vertical = 10.dp).align(Alignment.CenterHorizontally),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    repeat(4) { index ->
                        Box(
                            Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(if (index < pin.length) p.accent else p.glass)
                        )
                    }
                }
                if (pinError) {
                    Text(
                        "Неверный PIN, попробуйте снова",
                        color = Color(0xFFFB7185),
                        fontSize = 10.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
                val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "", "0", "⌫")
                keys.chunked(3).forEach { rowKeys ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        rowKeys.forEach { key ->
                            if (key.isBlank()) {
                                Spacer(Modifier.size(58.dp))
                            } else {
                                Box(
                                    Modifier
                                        .size(58.dp)
                                        .clip(CircleShape)
                                        .background(p.glass)
                                        .clickable {
                                            if (key == "⌫") {
                                                pin = pin.dropLast(1)
                                                pinError = false
                                            } else if (pin.length < 4) {
                                                val next = pin + key
                                                pin = next
                                                if (next.length == 4) {
                                                    if (next == settings.lockPin) {
                                                        onUnlock()
                                                    } else {
                                                        pinError = true
                                                        pin = ""
                                                    }
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (key == "⌫") Icon(Icons.Rounded.Backspace, null, tint = p.text, modifier = Modifier.size(20.dp))
                                    else Text(key, color = p.text, fontSize = 20.sp, fontWeight = FontWeight.Light)
                                }
                            }
                        }
                    }
                }
            } else {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onVerticalDrag = { _, amount ->
                                    drag += amount
                                    if (drag < -100f) {
                                        drag = 0f
                                        onUnlock()
                                    }
                                },
                                onDragEnd = { drag = 0f },
                                onDragCancel = { drag = 0f }
                            )
                        }
                        .padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GlassCard(
                        Modifier.fillMaxWidth(),
                        corner = 26.dp,
                        contentPadding = 14.dp,
                        strong = true,
                        onClick = onUnlock
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) {
                                Text("Свайп вверх, чтобы разблокировать", color = p.text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(if (preview) "Просмотр экрана блокировки" else "Коснитесь или свайпните вверх", color = p.muted, fontSize = 10.sp)
                            }
                            Box(
                                Modifier.size(36.dp).clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(p.accent, p.accent.copy(alpha = 0.5f)))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.North, null, tint = p.onAccent, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun LockShortcut(icon: androidx.compose.ui.graphics.vector.ImageVector, active: Boolean, onClick: () -> Unit) {
    val p = LocalMetro.current
    Box(
        Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (active) p.accent else p.glass)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = if (active) p.onAccent else p.text, modifier = Modifier.size(19.dp))
    }
}
