package com.metroui.launcher.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.metroui.launcher.data.AppEntry
import com.metroui.launcher.data.ClockStyle
import com.metroui.launcher.data.HomeWidget
import com.metroui.launcher.data.IconShape
import com.metroui.launcher.data.IconStyle
import com.metroui.launcher.data.LauncherSettings
import com.metroui.launcher.data.LockWidget
import com.metroui.launcher.data.PanelWidget
import com.metroui.launcher.data.QuickToggle
import com.metroui.launcher.data.SettingsStore
import com.metroui.launcher.data.SortMode
import com.metroui.launcher.data.ThemeMode
import com.metroui.launcher.data.WallpaperStyle
import com.metroui.launcher.data.accentPresets
import com.metroui.launcher.openLock
import com.metroui.launcher.service.ScreenLockService
import com.metroui.launcher.ui.components.AccentDotButton
import com.metroui.launcher.ui.components.Chip
import com.metroui.launcher.ui.components.ClockFace
import com.metroui.launcher.ui.components.GlassCard
import com.metroui.launcher.ui.components.GlassIconButton
import com.metroui.launcher.ui.components.MetroSwitch
import com.metroui.launcher.ui.components.SettingsRow
import com.metroui.launcher.ui.components.SliderRow
import com.metroui.launcher.ui.components.StyledAppIcon
import com.metroui.launcher.ui.components.SwitchRow
import com.metroui.launcher.ui.components.Wallpaper
import com.metroui.launcher.ui.components.WallpaperThumb
import com.metroui.launcher.ui.components.rememberSystemWallpaper
import com.metroui.launcher.ui.theme.LocalMetro
import com.metroui.launcher.util.SystemActions
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    apps: List<AppEntry>,
    onClose: () -> Unit,
    onEditNotes: () -> Unit,
    onPreviewClock: () -> Unit,
    onOpenSetup: () -> Unit
) {
    val p = LocalMetro.current
    val context = LocalContext.current
    val wallpaper = rememberSystemWallpaper(settings.useSystemWallpaper)
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Стиль", "Главный", "Локскрин", "Панель", "Система")

    var dockPicker by remember { mutableStateOf(false) }
    var hiddenPicker by remember { mutableStateOf(false) }
    var pinDialog by remember { mutableStateOf(false) }
    var cityDialog by remember { mutableStateOf(false) }
    var resetDialog by remember { mutableStateOf(false) }

    fun update(block: (LauncherSettings) -> LauncherSettings) = SettingsStore.update(block)

    Box(Modifier.fillMaxSize()) {
        Wallpaper(settings, wallpaper)
        Column(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp)
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                GlassIconButton(Icons.Rounded.ArrowBack, onClose, 38.dp)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Настройки", color = p.text, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text("Настройте MetroUI под себя", color = p.muted, fontSize = 10.sp)
                }
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(p.accentSoft)
                        .clickable { openLock(context, preview = true) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text("Просмотр локскрина", color = p.accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                tabs.forEachIndexed { index, label ->
                    Chip(label, tab == index) { tab = index }
                }
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp, bottom = 30.dp)
            ) {
                when (tab) {
                    0 -> StyleTab(settings, apps, ::update)
                    1 -> HomeTab(
                        settings = settings,
                        update = ::update,
                        onChooseDock = { dockPicker = true },
                        onHideApps = { hiddenPicker = true },
                        onEditNotes = onEditNotes
                    )
                    2 -> LockTab(
                        settings = settings,
                        update = ::update,
                        onClockPicker = onPreviewClock,
                        onPin = { pinDialog = true }
                    )
                    3 -> PanelTab(settings, ::update)
                    4 -> SystemTab(
                        settings = settings,
                        update = ::update,
                        onReset = { resetDialog = true },
                        onCity = { cityDialog = true },
                        onSetup = onOpenSetup
                    )
                }
            }
        }
    }

    if (dockPicker) {
        AppPickerDialog(
            title = "Приложения в доке",
            apps = apps,
            selected = settings.dockApps.ifEmpty {
                apps.take(4).map { it.packageName }
            },
            onDone = { list -> update { it.copy(dockApps = list) }; dockPicker = false },
            onClose = { dockPicker = false }
        )
    }

    if (hiddenPicker) {
        AppPickerDialog(
            title = "Скрытые приложения",
            apps = apps,
            selected = settings.hiddenApps.toList(),
            onDone = { list -> update { it.copy(hiddenApps = list.toSet()) }; hiddenPicker = false },
            onClose = { hiddenPicker = false }
        )
    }

    if (pinDialog) {
        TextInputDialog(
            title = "PIN из 4 цифр",
            initial = settings.lockPin,
            numeric = true,
            onSave = { value ->
                if (value.length == 4) update { it.copy(lockPin = value, lockPinEnabled = true) }
                pinDialog = false
            },
            onClose = { pinDialog = false }
        )
    }

    if (cityDialog) {
        TextInputDialog(
            title = "Город для погоды",
            initial = settings.weatherCity,
            numeric = false,
            onSave = { value -> update { it.copy(weatherCity = value) }; cityDialog = false },
            onClose = { cityDialog = false }
        )
    }

    if (resetDialog) {
        AlertDialog(
            onDismissRequest = { resetDialog = false },
            title = { Text("Сбросить MetroUI?") },
            text = { Text("Все настройки вида, главного экрана, локскрина и панели вернутся к исходным. Приложения не пострадают.") },
            confirmButton = {
                TextButton(onClick = {
                    SettingsStore.reset()
                    resetDialog = false
                }) { Text("Сбросить всё") }
            },
            dismissButton = { TextButton(onClick = { resetDialog = false }) { Text("Отмена") } }
        )
    }
}

/* -------------------------------- Tab: Style ------------------------------ */

@Composable
private fun StyleTab(
    settings: LauncherSettings,
    apps: List<AppEntry>,
    update: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    val p = LocalMetro.current
    val context = LocalContext.current
    SettingsGroup("Тема") {
        SelectChips(
            items = ThemeMode.entries,
            isSelected = { it == settings.themeMode },
            label = { it.label }
        ) { update { s -> s.copy(themeMode = it) } }
        Row(
            Modifier.fillMaxWidth().padding(top = 12.dp).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            accentPresets.forEach { (_, argb) ->
                AccentDotButton(Color(argb), settings.accent == argb) {
                    update { s -> s.copy(accent = argb) }
                }
            }
        }
    }

    SettingsGroup("Обои") {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(vertical = 4.dp)) {
            items(WallpaperStyle.entries.toList()) { style ->
                WallpaperThumb(style, settings.wallpaper == style, onClick = {
                    update { s -> s.copy(wallpaper = style, useSystemWallpaper = style == WallpaperStyle.SYSTEM) }
                })
            }
        }
        SwitchRow(
            Icons.Rounded.Wallpaper, "Системные обои",
            "Показывать обои Android", settings.useSystemWallpaper
        ) { update { s -> s.copy(useSystemWallpaper = it, wallpaper = if (it) WallpaperStyle.SYSTEM else s.wallpaper) } }
        SliderRow(
            Icons.Rounded.Palette, "Dim", settings.wallpaperDim,
            "${(settings.wallpaperDim * 100).roundToInt()}%"
        ) { update { s -> s.copy(wallpaperDim = it) } }
        SliderRow(
            Icons.Rounded.Palette, "Blur", settings.wallpaperBlur,
            "${(settings.wallpaperBlur * 100).roundToInt()}%"
        ) { update { s -> s.copy(wallpaperBlur = it) } }
        SettingsRow(Icons.Rounded.Wallpaper, "Выбрать обои Android", "Сменить изображение", trailing = {
            Icon(Icons.Rounded.ChevronRight, null, tint = p.muted)
        }, onClick = { SystemActions.openWallpaper(context) })
    }

    SettingsGroup("Стекло и форма") {
        SliderRow(
            Icons.Rounded.Star, "Прозрачность стекла", settings.glassTint,
            "${(settings.glassTint * 100).roundToInt()}%"
        ) { update { s -> s.copy(glassTint = it) } }
        SliderRow(
            Icons.Rounded.GridView, "Скругление иконок", settings.cornerRadius / 40f,
            "${settings.cornerRadius} dp"
        ) { update { s -> s.copy(cornerRadius = (it * 40).roundToInt().coerceIn(8, 40)) } }
        SliderRow(
            Icons.Rounded.Settings, "Размер текста", (settings.fontScale - 0.8f) / 0.5f,
            "${(settings.fontScale * 100).roundToInt()}%"
        ) { update { s -> s.copy(fontScale = 0.8f + it * 0.5f) } }
    }

    SettingsGroup("Иконки") {
        SelectChips(
            items = IconStyle.entries,
            isSelected = { it == settings.iconStyle },
            label = { it.label }
        ) { update { s -> s.copy(iconStyle = it) } }
        SelectChips(
            items = IconShape.entries,
            isSelected = { it == settings.iconShape },
            label = { it.label }
        ) { update { s -> s.copy(iconShape = it) } }
        SliderRow(
            Icons.Rounded.Apps, "Размер иконок", (settings.iconSize - 40) / 36f,
            "${settings.iconSize} dp"
        ) { update { s -> s.copy(iconSize = (40 + it * 36).roundToInt().coerceIn(40, 76)) } }
        SwitchRow(
            Icons.Rounded.Apps, "Подписи приложений", "Названия под иконками", settings.showLabels
        ) { update { s -> s.copy(showLabels = it) } }
        if (apps.isNotEmpty()) {
            Text("ПРЕДПРОСМОТР", color = p.muted, fontSize = 9.sp, letterSpacing = 1.4.sp, modifier = Modifier.padding(top = 10.dp, start = 2.dp))
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                apps.take(4).forEach { app ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        StyledAppIcon(
                            app.icon, app.label, settings.iconStyle, settings.iconShape, p.accent,
                            settings.iconSize.dp, cornerRadius = settings.cornerRadius.dp
                        )
                        if (settings.showLabels) {
                            Text(
                                app.label, color = p.text, fontSize = 9.sp, maxLines = 1,
                                modifier = Modifier.padding(top = 4.dp).width(64.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

/* -------------------------------- Tab: Home ------------------------------- */

@Composable
private fun HomeTab(
    settings: LauncherSettings,
    update: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onChooseDock: () -> Unit,
    onHideApps: () -> Unit,
    onEditNotes: () -> Unit
) {
    val p = LocalMetro.current
    SettingsGroup("Сетка и вид") {
        SliderRow(
            Icons.Rounded.GridView, "Columns", (settings.gridColumns - 3) / 3f,
            "${settings.gridColumns}", range = 0f..1f
        ) { update { s -> s.copy(gridColumns = (3 + it * 3).roundToInt().coerceIn(3, 6)) } }
        SliderRow(
            Icons.Rounded.GridView, "Rows", (settings.gridRows - 3) / 3f,
            "${settings.gridRows}", range = 0f..1f
        ) { update { s -> s.copy(gridRows = (3 + it * 3).roundToInt().coerceIn(3, 6)) } }
        SliderRow(
            Icons.Rounded.Apps, "Столбцы в меню", (settings.appDrawerColumns - 3) / 3f,
            "${settings.appDrawerColumns}", range = 0f..1f
        ) { update { s -> s.copy(appDrawerColumns = (3 + it * 3).roundToInt().coerceIn(3, 6)) } }
        SwitchRow(Icons.Rounded.Search, "Строка поиска", "Поле поиска над сеткой", settings.showSearchBar) {
            update { s -> s.copy(showSearchBar = it) }
        }
        SwitchRow(Icons.Rounded.Settings, "Верхняя строка", "Приветствие, батарея и кнопки", settings.showStatusBar) {
            update { s -> s.copy(showStatusBar = it) }
        }
    }

    SettingsGroup("Часы и подписи") {
        SwitchRow(Icons.Rounded.Settings, "24-часовой формат", "Формат времени", settings.use24h) {
            update { s -> s.copy(use24h = it) }
        }
        SwitchRow(Icons.Rounded.Settings, "Seconds", "Секунды на главном экране", settings.showSeconds) {
            update { s -> s.copy(showSeconds = it) }
        }
        SwitchRow(Icons.Rounded.Settings, "Процент батареи", null, settings.showBatteryPercent) {
            update { s -> s.copy(showBatteryPercent = it) }
        }
    }

    SettingsGroup("Док и недавние") {
        SwitchRow(Icons.Rounded.Apps, "Нижний док", "Стеклянная панель с приложениями", settings.showDock) {
            update { s -> s.copy(showDock = it) }
        }
        SwitchRow(Icons.Rounded.Star, "Строка недавних", "Быстрое переключение", settings.showQuickSwitch) {
            update { s -> s.copy(showQuickSwitch = it) }
        }
        SettingsRow(
            Icons.Rounded.Apps, "Приложения в доке",
            if (settings.dockApps.isEmpty()) "По умолчанию: первые четыре" else "${settings.dockApps.size} выбрано",
            trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = p.muted) },
            onClick = onChooseDock
        )
    }

    SettingsGroup("Виджеты") {
        SelectChips(
            items = HomeWidget.entries,
            isSelected = { it in settings.homeWidgets },
            label = { it.label }
        ) { widget ->
            update { s ->
                s.copy(homeWidgets = if (widget in s.homeWidgets) s.homeWidgets - widget else s.homeWidgets + widget)
            }
        }
        SettingsRow(Icons.Rounded.Settings, "Быстрая заметка", "Текст виджета заметки", trailing = {
            Icon(Icons.Rounded.ChevronRight, null, tint = p.muted)
        }, onClick = onEditNotes)
    }

    SettingsGroup("Приложения") {
        SelectChips(
            items = SortMode.entries,
            isSelected = { it == settings.appSort },
            label = { it.label }
        ) { update { s -> s.copy(appSort = it) } }
        SettingsRow(
            Icons.Rounded.Apps, "Скрытые приложения",
            "${settings.hiddenApps.size} скрыто",
            trailing = { Icon(Icons.Rounded.ChevronRight, null, tint = p.muted) },
            onClick = onHideApps
        )
    }
}

/* -------------------------------- Tab: Lock ------------------------------- */

@Composable
private fun LockTab(
    settings: LauncherSettings,
    update: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onClockPicker: () -> Unit,
    onPin: () -> Unit
) {
    val p = LocalMetro.current
    val context = LocalContext.current
    SettingsGroup("Экран блокировки") {
        SwitchRow(Icons.Rounded.Lock, "Включить экран блокировки", "Свой экран блокировки MetroUI", settings.lockEnabled) {
            update { s -> s.copy(lockEnabled = it) }
        }
        SwitchRow(Icons.Rounded.Notifications, "Показывать уведомления", "Нужен доступ к уведомлениям", settings.lockShowNotifications) {
            update { s -> s.copy(lockShowNotifications = it) }
            if (it) SystemActions.openNotificationAccess(context)
        }
        SwitchRow(Icons.Rounded.Lock, "Показывать дату", null, settings.lockShowDate) {
            update { s -> s.copy(lockShowDate = it) }
        }
        SwitchRow(Icons.Rounded.Lock, "PIN-код", "Запрашивать PIN из 4 цифр", settings.lockPinEnabled) {
            update { s -> s.copy(lockPinEnabled = it) }
        }
        if (settings.lockPinEnabled) {
            SettingsRow(Icons.Rounded.Settings, "Сменить PIN", "••••", trailing = {
                Icon(Icons.Rounded.ChevronRight, null, tint = p.muted)
            }, onClick = onPin)
        }
        SwitchRow(
            Icons.Rounded.Lock, "Блокировка при выключении экрана",
            "Разрешение поверх приложений не нужно", settings.lockOverlay
        ) { enabled ->
            update { s -> s.copy(lockOverlay = enabled) }
            if (enabled) {
                SystemActions.openOverlay(context)
                ScreenLockService.start(context)
            } else {
                ScreenLockService.stop(context)
            }
        }
    }

    SettingsGroup("Циферблат") {
        Text(
            "30 стилей — ${settings.lockClock.label}",
            color = p.text, fontSize = 13.sp, fontWeight = FontWeight.Medium
        )
        Box(
            Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.18f))
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            ClockFace(
                style = settings.lockClock,
                accent = p.accent,
                use24h = settings.use24h,
                preview = true,
                compact = true
            )
        }
        TextButton(onClick = onClockPicker) { Text("Все 30 стилей часов", color = p.accent) }
    }

    SettingsGroup("Виджеты локскрина") {
        SelectChips(
            items = LockWidget.entries,
            isSelected = { it in settings.lockWidgets },
            label = { it.label }
        ) { widget ->
            update { s ->
                s.copy(lockWidgets = if (widget in s.lockWidgets) s.lockWidgets - widget else s.lockWidgets + widget)
            }
        }
        Text("Заметки и таймер работают прямо на локскрине. Музыка управляется системными клавишами.", color = p.muted, fontSize = 10.sp)
    }
}

/* -------------------------------- Tab: Panel ------------------------------ */

@Composable
private fun PanelTab(
    settings: LauncherSettings,
    update: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    val p = LocalMetro.current
    SettingsGroup("Ползунки") {
        SwitchRow(Icons.Rounded.Settings, "Ползунок яркости", "Меняет этот экран", settings.panelShowBrightness) {
            update { s -> s.copy(panelShowBrightness = it) }
        }
        SwitchRow(Icons.Rounded.Settings, "Ползунок громкости", "Громкость", settings.panelShowVolume) {
            update { s -> s.copy(panelShowVolume = it) }
        }
        SliderRow(
            Icons.Rounded.GridView, "Плиток в ряд", (settings.panelColumns - 2) / 3f,
            "${settings.panelColumns}", range = 0f..1f
        ) { update { s -> s.copy(panelColumns = (2 + it * 3).roundToInt().coerceIn(2, 5)) } }
    }

    SettingsGroup("Плитки") {
        SelectChips(
            items = QuickToggle.entries,
            isSelected = { it in settings.panelToggles },
            label = { it.label }
        ) { toggle ->
            update { s ->
                s.copy(panelToggles = if (toggle in s.panelToggles) s.panelToggles - toggle else s.panelToggles + toggle)
            }
        }
        Text("Wi-Fi, Bluetooth и другие защищённые функции открывают настройки Android. Фонарик, тишина и поворот работают сразу.", color = p.muted, fontSize = 10.sp)
    }

    SettingsGroup("Виджеты панели") {
        SelectChips(
            items = PanelWidget.entries,
            isSelected = { it in settings.panelWidgets },
            label = { it.label }
        ) { widget ->
            update { s ->
                s.copy(panelWidgets = if (widget in s.panelWidgets) s.panelWidgets - widget else s.panelWidgets + widget)
            }
        }
        SwitchRow(Icons.Rounded.Star, "Игра на реакцию", "Мини-игра на перерыве", settings.panelGame) {
            update { s -> s.copy(panelGame = it) }
        }
        if (settings.panelGame) {
            SettingsRow(
                Icons.Rounded.Star, "Лучшая реакция",
                if (settings.panelGameHighScore == 0) "Ещё не играли" else "${settings.panelGameHighScore} мс",
                trailing = {
                    if (settings.panelGameHighScore > 0) {
                        TextButton(onClick = { update { s -> s.copy(panelGameHighScore = 0) } }) { Text("Сброс") }
                    }
                }
            )
        }
    }
}

/* -------------------------------- Tab: System ----------------------------- */

@Composable
private fun SystemTab(
    settings: LauncherSettings,
    update: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onReset: () -> Unit,
    onCity: () -> Unit,
    onSetup: () -> Unit
) {
    val p = LocalMetro.current
    val context = LocalContext.current

    SettingsGroup("Жесты") {
        SwitchRow(Icons.Rounded.Lock, "Двойное касание — блокировка", "Двойное касание по пустому месту", settings.doubleTapLock) {
            update { s -> s.copy(doubleTapLock = it) }
        }
        SwitchRow(Icons.Rounded.Settings, "Свайп вниз", "Открыть панель управления", settings.swipeDownPanel) {
            update { s -> s.copy(swipeDownPanel = it) }
        }
        SwitchRow(Icons.Rounded.Apps, "Свайп вверх", "Открыть меню приложений", settings.swipeUpDrawer) {
            update { s -> s.copy(swipeUpDrawer = it) }
        }
    }

    SettingsGroup("Разрешения") {
        val setup = readSetupStatus(context)
        SettingsRow(
            Icons.Rounded.Settings, "Разрешения и доступ",
            "Выдано ${setup.grantedCount} из 5", trailing = {
                Icon(Icons.Rounded.ChevronRight, null, tint = p.muted)
            }, onClick = onSetup
        )
        SettingsRow(
            Icons.Rounded.Settings, "Главный экран", "Кнопка «Домой» и лаунчер по умолчанию", trailing = {
                Icon(Icons.Rounded.ChevronRight, null, tint = p.muted)
            }, onClick = { SystemActions.openDefaultLauncher(context) }
        )
        SettingsRow(
            Icons.Rounded.Notifications, "Доступ к уведомлениям", "Уведомления на экране блокировки", trailing = {
                Icon(Icons.Rounded.ChevronRight, null, tint = p.muted)
            }, onClick = { SystemActions.openNotificationAccess(context) }
        )
        SettingsRow(
            Icons.Rounded.Settings, "Изменение системных настроек", "Нужно для плитки поворота", trailing = {
                Icon(Icons.Rounded.ChevronRight, null, tint = p.muted)
            }, onClick = { SystemActions.openWriteSettings(context) }
        )
        SettingsRow(
            Icons.Rounded.GridView, "Доступ к использованию", "Для списка недавних приложений", trailing = {
                Icon(Icons.Rounded.ChevronRight, null, tint = p.muted)
            }, onClick = { SystemActions.openUsageAccess(context) }
        )
    }

    SettingsGroup("О приложении") {
        SettingsRow(Icons.Rounded.Star, "Город для погоды", settings.weatherCity, trailing = {
            Icon(Icons.Rounded.ChevronRight, null, tint = p.muted)
        }, onClick = onCity)
        SettingsRow(Icons.Rounded.Info, "Версия", "MetroUI 1.0.3", trailing = {
            Text("Сборка 4", color = p.muted, fontSize = 10.sp)
        })
        SettingsRow(
            Icons.Rounded.Apps, "Репозиторий GitHub", "1metroharta/metroUI", trailing = {
                Icon(Icons.Rounded.ChevronRight, null, tint = p.muted)
            }, onClick = {
                runCatching {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/1metroharta/metroUI"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
        )
    }

    SettingsGroup("Сброс") {
        SettingsRow(Icons.Rounded.Delete, "Сбросить настройки", "Вернуть стиль по умолчанию", trailing = {
            Icon(Icons.Rounded.Refresh, null, tint = p.muted)
        }, onClick = onReset)
        Text("Виджеты погоды и шагов — демонстрационные.", color = p.muted, fontSize = 10.sp)
    }
}

/* --------------------------------- Helpers -------------------------------- */

@Composable
private fun SettingsGroup(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 14.dp)) {
        Text(
            title.uppercase(),
            color = LocalMetro.current.muted,
            fontSize = 9.sp,
            letterSpacing = 1.5.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
        )
        GlassCard(Modifier.fillMaxWidth(), corner = 24.dp, contentPadding = 14.dp) {
            Column(content = content)
        }
    }
}

@Composable
private fun <T> SelectChips(
    items: List<T>,
    isSelected: (T) -> Boolean,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEach { item ->
            Chip(label(item), isSelected(item)) { onSelect(item) }
        }
    }
}

/* ------------------------------- Dialogs --------------------------------- */

@Composable
fun ClockPickerDialog(
    current: ClockStyle,
    settings: LauncherSettings,
    onSelect: (ClockStyle) -> Unit,
    onClose: () -> Unit
) {
    val p = LocalMetro.current
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color(0xFF080510))) {
            Wallpaper(settings)
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 18.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Часы", color = p.text, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("30 стилей для локскрина", color = p.muted, fontSize = 10.sp)
                    }
                    GlassIconButton(Icons.Rounded.Close, onClose, 38.dp)
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ClockStyle.entries) { style ->
                        Column(
                            Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(alpha = if (style == current) 0.18f else 0.08f))
                                .clickable { onSelect(style) }
                                .padding(10.dp)
                        ) {
                            Box(Modifier.fillMaxWidth().height(130.dp), contentAlignment = Alignment.Center) {
                                ClockFace(
                                    style = style,
                                    accent = p.accent,
                                    use24h = settings.use24h,
                                    preview = true,
                                    compact = true
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    style.label,
                                    color = p.text,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1
                                )
                                if (style == current) {
                                    Icon(Icons.Rounded.Check, null, tint = p.accent, modifier = Modifier.size(14.dp))
                                }
                            }
                            Text(style.group, color = p.muted, fontSize = 9.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppPickerDialog(
    title: String,
    apps: List<AppEntry>,
    selected: List<String>,
    onDone: (List<String>) -> Unit,
    onClose: () -> Unit
) {
    val p = LocalMetro.current
    var query by remember { mutableStateOf("") }
    var chosen by remember { mutableStateOf(selected) }
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)), contentAlignment = Alignment.Center) {
            GlassCard(
                Modifier.fillMaxWidth().fillMaxHeight(0.82f).padding(18.dp),
                corner = 28.dp,
                contentPadding = 16.dp,
                strong = true
            ) {
                Column(Modifier.fillMaxSize()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(title, color = p.text, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        GlassIconButton(Icons.Rounded.Close, onClose, 32.dp)
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Поиск приложений") },
                        leadingIcon = { Icon(Icons.Rounded.Search, null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                    )
                    val filtered = apps.filter { it.label.contains(query, ignoreCase = true) }
                    LazyColumn(Modifier.weight(1f).padding(top = 8.dp)) {
                        items(filtered) { app ->
                            val isChecked = app.packageName in chosen
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                                    chosen = if (isChecked) chosen - app.packageName
                                    else chosen + app.packageName
                                }.padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StyledAppIcon(app.icon, app.label, settingsIconStyle(), settingsIconShape(), p.accent, 34.dp)
                                Spacer(Modifier.width(10.dp))
                                Text(app.label, color = p.text, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Box(
                                    Modifier.size(22.dp).clip(CircleShape)
                                        .background(if (isChecked) p.accent else p.glass),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isChecked) Icon(Icons.Rounded.Check, null, tint = p.onAccent, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onClose) { Text("Отмена") }
                        TextButton(onClick = { onDone(chosen) }) { Text("Готово") }
                    }
                }
            }
        }
    }
}

private fun settingsIconStyle() = IconStyle.GLASS
private fun settingsIconShape() = IconShape.SQUIRCLE

@Composable
private fun TextInputDialog(
    title: String,
    initial: String,
    numeric: Boolean,
    onSave: (String) -> Unit,
    onClose: () -> Unit
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { if (!numeric || (it.length <= 4 && it.all { ch -> ch.isDigit() })) value = it },
                singleLine = true,
                keyboardOptions = if (numeric) KeyboardOptions(keyboardType = KeyboardType.NumberPassword) else KeyboardOptions.Default,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = { TextButton(onClick = { onSave(value) }) { Text("Сохранить") } },
        dismissButton = { TextButton(onClick = onClose) { Text("Отмена") } }
    )
}
