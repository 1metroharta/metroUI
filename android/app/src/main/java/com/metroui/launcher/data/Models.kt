package com.metroui.launcher.data

import androidx.compose.ui.graphics.Color

enum class ThemeMode(val label: String) { DARK("Тёмная"), AMOLED("AMOLED"), LIGHT("Светлая"), AUTO("Авто") }

enum class WallpaperStyle(val label: String) {
    AURORA("Аврора"), SUNSET("Закат"), MIDNIGHT("Полночь"), OCEAN("Океан"),
    MINT("Мята"), ROSE("Роза"), MONO("Моно"), BOKEH("Боке"), SYSTEM("Система")
}

enum class IconStyle(val label: String) {
    ORIGINAL("Оригинал"), GLASS("Glass"), GRADIENT("Градиент"), MONO("Моно"), NEON("Неон")
}

enum class IconShape(val label: String) {
    SQUIRCLE("Скругление"), CIRCLE("Круг"), ROUNDED("Закруглённые"), SQUARE("Квадрат")
}

enum class SortMode(val label: String) { A_Z("А → Я"), Z_A("Я → А"), RECENT("Недавние"), MOST_USED("Частые") }

enum class HomeWidget(val label: String) {
    CLOCK("Часы"), WEATHER("Погода"), MUSIC("Музыка"), BATTERY("Батарея"),
    CALENDAR("Календарь"), NOTES("Заметки"), TOGGLES("Плитки"), QUOTE("Цитата дня")
}

enum class LockWidget(val label: String) {
    MUSIC("Музыка"), WEATHER("Погода"), CALENDAR("Календарь"), BATTERY("Батарея"),
    NOTES("Заметки"), STEPS("Шаги"), TIMER("Таймер"), QUOTE("Цитата")
}

enum class PanelWidget(val label: String) {
    MUSIC("Музыка"), NOTES("Заметки"), TIMER("Таймер"), CALENDAR("Календарь"), BATTERY("Батарея")
}

enum class QuickToggle(val label: String) {
    WIFI("Wi-Fi"), BLUETOOTH("Bluetooth"), FLASHLIGHT("Фонарик"), DND("Тишина"),
    AIRPLANE("Авиарежим"), ROTATION("Поворот"), BATTERY_SAVER("Экономия"),
    LOCK("Блокировка"), HOTSPOT("Точка доступа"), NFC("NFC"), CAST("Трансляция"),
    SETTINGS("Настройки"), WALLPAPER("Обои"), THEME("Тема")
}

enum class ClockStyle(val label: String, val group: String) {
    DIGITS("Крупные цифры", "Классика"),
    GLASS("Стеклянная панель", "Glass"),
    NEON("Неон", "Яркие"),
    GRADIENT("Градиент", "Яркие"),
    OUTLINE("Контур", "Классика"),
    SERIF("С засечками", "Классика"),
    MONO("Моноширинный", "Классика"),
    STACKED("Стопка", "Раскладка"),
    SPLIT("Разный вес", "Раскладка"),
    VERTICAL("Вертикальные", "Раскладка"),
    DOTS("Точки", "Ретро"),
    MINIMAL_ANALOG("Минимальный аналог", "Аналог"),
    GLASS_ANALOG("Стеклянный аналог", "Аналог"),
    FLIP("Флип-карточки", "Ретро"),
    PILL("Пилюля", "Glass"),
    ACCENT_BAR("Полоса акцента", "Модерн"),
    SHADOW("Длинная тень", "Яркие"),
    DOTTED("Пунктир", "Модерн"),
    THIN("Тонкие", "Минимал"),
    WIDE("Широкий трекинг", "Минимал"),
    BRACKETS("[ Скобки ]", "Модерн"),
    SIDEBAR("Сбоку", "Раскладка"),
    RAINBOW("Радуга", "Яркие"),
    GLITCH("Глитч", "Яркие"),
    NEUMORPH("Неуморф", "Glass"),
    RETRO("Ретро LCD", "Ретро"),
    COMPACT("Компактные", "Минимал"),
    HERO("Герой", "Яркие"),
    TICKER("Бегущая строка", "Раскладка"),
    ORBIT("Орбита", "Аналог")
}

enum class StepSource { DEMO }

val accentPresets: List<Pair<String, Long>> = listOf(
    "Бирюзовый" to 0xFF14B8A6,
    "Синий" to 0xFF3B82F6,
    "Графит" to 0xFF64748B,
    "Зелёный" to 0xFF22C55E,
    "Янтарный" to 0xFFF59E0B,
    "Коралловый" to 0xFFF97362,
    "Розовый" to 0xFFEC4899,
    "Лавандовый" to 0xFF8B5CF6
)

fun Long.toColor(): Color = Color(this)

data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accent: Long = 0xFF14B8A6,
    val wallpaper: WallpaperStyle = WallpaperStyle.AURORA,
    val useSystemWallpaper: Boolean = false,
    val wallpaperDim: Float = 0.28f,
    val wallpaperBlur: Float = 0.22f,
    val glassTint: Float = 0.14f,
    val iconStyle: IconStyle = IconStyle.GLASS,
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val iconSize: Int = 54,
    val showLabels: Boolean = true,
    val gridColumns: Int = 4,
    val gridRows: Int = 4,
    val cornerRadius: Int = 26,
    val fontScale: Float = 1f,
    val use24h: Boolean = true,
    val showSeconds: Boolean = false,
    val showSearchBar: Boolean = true,
    val showStatusBar: Boolean = true,
    val showDock: Boolean = true,
    val showQuickSwitch: Boolean = true,
    val showBatteryPercent: Boolean = true,
    val animateHome: Boolean = true,
    val homeWidgets: List<HomeWidget> = listOf(
        HomeWidget.CLOCK, HomeWidget.WEATHER, HomeWidget.MUSIC, HomeWidget.BATTERY,
        HomeWidget.CALENDAR, HomeWidget.NOTES
    ),
    val dockApps: List<String> = emptyList(),
    val hiddenApps: Set<String> = emptySet(),
    val appSort: SortMode = SortMode.A_Z,
    val appDrawerColumns: Int = 4,
    val recentApps: List<String> = emptyList(),

    val lockEnabled: Boolean = true,
    val lockOverlay: Boolean = false,
    val lockClock: ClockStyle = ClockStyle.GLASS,
    val lockWidgets: List<LockWidget> = listOf(LockWidget.MUSIC, LockWidget.WEATHER, LockWidget.CALENDAR),
    val lockShowNotifications: Boolean = true,
    val lockShowDate: Boolean = true,
    val lockPinEnabled: Boolean = false,
    val lockPin: String = "1234",
    val lockHaptics: Boolean = true,

    val panelShowBrightness: Boolean = true,
    val panelShowVolume: Boolean = true,
    val panelColumns: Int = 4,
    val panelToggles: List<QuickToggle> = listOf(
        QuickToggle.WIFI, QuickToggle.BLUETOOTH, QuickToggle.FLASHLIGHT, QuickToggle.DND,
        QuickToggle.AIRPLANE, QuickToggle.ROTATION, QuickToggle.LOCK, QuickToggle.SETTINGS
    ),
    val panelWidgets: List<PanelWidget> = listOf(PanelWidget.MUSIC, PanelWidget.NOTES, PanelWidget.TIMER),
    val panelGame: Boolean = true,
    val panelGameHighScore: Int = 0,

    val doubleTapLock: Boolean = true,
    val swipeDownPanel: Boolean = true,
    val swipeUpDrawer: Boolean = true,
    val haptics: Boolean = true,

    val notesText: String = "",
    val quoteIndex: Int = 0,
    val weatherCity: String = "Москва",
    val onboarded: Boolean = false
)

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.ImageBitmap?,
    val launchCount: Int = 0
)
