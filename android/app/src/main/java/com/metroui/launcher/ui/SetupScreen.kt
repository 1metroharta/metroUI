package com.metroui.launcher.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.metroui.launcher.data.LauncherSettings
import com.metroui.launcher.ui.components.GlassIconButton
import com.metroui.launcher.ui.components.Wallpaper
import com.metroui.launcher.ui.components.rememberSystemWallpaper
import com.metroui.launcher.ui.theme.LocalMetro
import com.metroui.launcher.util.SystemActions

/* ------------------------------ Permission state ----------------------------- */

data class SetupStatus(
    val defaultLauncher: Boolean = false,
    val notifications: Boolean = false,
    val notificationAccess: Boolean = false,
    val settingsAccess: Boolean = false,
    val batteryFree: Boolean = false
) {
    val grantedCount: Int
        get() = listOf(defaultLauncher, notifications, notificationAccess, settingsAccess, batteryFree).count { it }
    val allGranted: Boolean
        get() = defaultLauncher && notifications && notificationAccess && settingsAccess && batteryFree
}

fun readSetupStatus(context: Context): SetupStatus {
    val pkg = context.packageName
    val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
    val homePkg = context.packageManager
        .resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
        ?.activityInfo?.packageName
    val notifications = if (Build.VERSION.SDK_INT >= 33) {
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else {
        androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
    val listeners = androidx.core.app.NotificationManagerCompat.getEnabledListenerPackages(context)
    val battery = context.getSystemService(PowerManager::class.java)
        ?.isIgnoringBatteryOptimizations(pkg) == true
    return SetupStatus(
        defaultLauncher = homePkg == pkg,
        notifications = notifications,
        notificationAccess = listeners.contains(pkg),
        settingsAccess = Settings.System.canWrite(context),
        batteryFree = battery
    )
}

/* -------------------------------- Setup screen ------------------------------- */

@Composable
fun SetupScreen(
    settings: LauncherSettings,
    firstRun: Boolean,
    onClose: () -> Unit,
    onFinish: () -> Unit
) {
    val p = LocalMetro.current
    val context = LocalContext.current
    val wallpaper = rememberSystemWallpaper(settings.useSystemWallpaper)
    val lifecycle = LocalLifecycleOwner.current
    var status by remember { mutableStateOf(readSetupStatus(context)) }
    var refresh by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                status = readSetupStatus(context)
                refresh++
            }
        }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }

    Box(Modifier.fillMaxSize()) {
        Wallpaper(settings, wallpaper)
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))

        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp)
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (firstRun) "Настроим MetroUI" else "Разрешения",
                        color = p.text, fontSize = 22.sp, fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Выдайте доступ — и лаунчер заработает полностью",
                        color = p.muted, fontSize = 11.sp
                    )
                }
                if (!firstRun) GlassIconButton(Icons.Rounded.Check, onClose, 36.dp)
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth(status.grantedCount / 5f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(p.accent)
                    )
                }
                Text(
                    "Готово ${status.grantedCount} из 5",
                    color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp)
                )
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 12.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SetupStep(
                    number = 1,
                    icon = Icons.Rounded.Home,
                    title = "Главный экран",
                    subtitle = "Сделайте MetroUI лаунчером по умолчанию. Тогда кнопка «Домой» будет открывать этот экран.",
                    granted = status.defaultLauncher,
                    actionLabel = "Открыть настройки",
                    onClick = { SystemActions.openDefaultLauncher(context) }
                )
                SetupStep(
                    number = 2,
                    icon = Icons.Rounded.Settings,
                    title = "Доступ к настройкам",
                    subtitle = "Нужен для плитки поворота экрана. Откройте «Изменение системных настроек» и разрешите MetroUI.",
                    granted = status.settingsAccess,
                    actionLabel = "Разрешить",
                    onClick = { SystemActions.openWriteSettings(context) }
                )
                SetupStep(
                    number = 3,
                    icon = Icons.Rounded.Notifications,
                    title = "Уведомления",
                    subtitle = "Показывайте уведомления приложений на экране блокировки MetroUI.",
                    granted = status.notifications,
                    actionLabel = "Разрешить",
                    onClick = { SystemActions.openAppNotificationSettings(context) }
                )
                SetupStep(
                    number = 4,
                    icon = Icons.Rounded.Notifications,
                    title = "Доступ к уведомлениям",
                    subtitle = "Включите MetroUI в списке «Доступ к уведомлениям». Так лаунчер видит текст уведомлений.",
                    granted = status.notificationAccess,
                    actionLabel = "Включить",
                    onClick = { SystemActions.openNotificationAccess(context) }
                )
                SetupStep(
                    number = 5,
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = "Работа в фоне",
                    subtitle = "Разрешите работу без ограничений. Лаунчер не будет закрываться и тратить лишний заряд.",
                    granted = status.batteryFree,
                    actionLabel = "Разрешить",
                    onClick = { SystemActions.openBatteryOptimization(context) }
                )

                Text(
                    "Можно вернуться сюда позже: Настройки → Система → Разрешения.",
                    color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp)
                )
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(p.accent, p.accent.copy(alpha = 0.8f))))
                    .clickable {
                        if (status.defaultLauncher) {
                            onFinish()
                        } else {
                            SystemActions.openDefaultLauncher(context)
                        }
                    }
                    .padding(vertical = 14.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    if (status.defaultLauncher) "Начать пользоваться" else "Выбрать MetroUI лаунчером",
                    color = p.onAccent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                )
            }
            if (firstRun) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .clickable { onFinish() }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("Пропустить", color = p.muted, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun SetupStep(
    number: Int,
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onClick: () -> Unit
) {
    val p = LocalMetro.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White.copy(alpha = if (granted) 0.10f else 0.14f))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (granted) p.accent else Color.White.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            if (granted) {
                Icon(Icons.Rounded.Check, null, tint = p.onAccent, modifier = Modifier.size(20.dp))
            } else {
                Text("$number", color = p.text, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = p.muted, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(5.dp))
                Text(title, color = p.text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(subtitle, color = p.muted, fontSize = 11.sp, modifier = Modifier.padding(top = 3.dp))
            if (!granted) {
                Row(
                    Modifier
                        .padding(top = 9.dp)
                        .clip(CircleShape)
                        .background(p.accentSoft)
                        .clickable { onClick() }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(actionLabel, color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
