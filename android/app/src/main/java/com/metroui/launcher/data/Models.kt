package com.metroui.launcher.data

import androidx.compose.ui.graphics.Color

enum class ThemeMode(val label: String) { DARK("Dark"), AMOLED("AMOLED"), LIGHT("Light"), AUTO("Auto") }

enum class WallpaperStyle(val label: String) {
    AURORA("Aurora"), SUNSET("Sunset"), MIDNIGHT("Midnight"), OCEAN("Ocean"),
    MINT("Mint"), ROSE("Rose"), MONO("Mono"), BOKEH("Bokeh"), SYSTEM("System")
}

enum class IconStyle(val label: String) {
    ORIGINAL("Original"), GLASS("Glass"), GRADIENT("Gradient"), MONO("Mono"), NEON("Neon")
}

enum class IconShape(val label: String) {
    SQUIRCLE("Squircle"), CIRCLE("Circle"), ROUNDED("Rounded"), SQUARE("Square")
}

enum class SortMode(val label: String) { A_Z("A → Z"), Z_A("Z → A"), RECENT("Recent"), MOST_USED("Most used") }

enum class HomeWidget(val label: String) {
    CLOCK("Clock"), WEATHER("Weather"), MUSIC("Music"), BATTERY("Battery"),
    CALENDAR("Calendar"), NOTES("Notes"), TOGGLES("Quick toggles"), QUOTE("Daily quote")
}

enum class LockWidget(val label: String) {
    MUSIC("Music"), WEATHER("Weather"), CALENDAR("Calendar"), BATTERY("Battery"),
    NOTES("Notes"), STEPS("Steps"), TIMER("Timer"), QUOTE("Quote")
}

enum class PanelWidget(val label: String) {
    MUSIC("Music"), NOTES("Notes"), TIMER("Timer"), CALENDAR("Calendar"), BATTERY("Battery")
}

enum class QuickToggle(val label: String) {
    WIFI("Wi-Fi"), BLUETOOTH("Bluetooth"), FLASHLIGHT("Torch"), DND("Do not disturb"),
    AIRPLANE("Airplane"), ROTATION("Rotation"), BATTERY_SAVER("Battery saver"),
    LOCK("Lock screen"), HOTSPOT("Hotspot"), NFC("NFC"), CAST("Cast"),
    SETTINGS("Settings"), WALLPAPER("Wallpaper"), THEME("Theme")
}

enum class ClockStyle(val label: String, val group: String) {
    DIGITS("Bold digits", "Classic"),
    GLASS("Glass panel", "Glass"),
    NEON("Neon glow", "Bold"),
    GRADIENT("Gradient", "Bold"),
    OUTLINE("Outline", "Classic"),
    SERIF("Serif", "Classic"),
    MONO("Monospace", "Classic"),
    STACKED("Stacked", "Layout"),
    SPLIT("Split weight", "Layout"),
    VERTICAL("Vertical", "Layout"),
    DOTS("Dot matrix", "Retro"),
    MINIMAL_ANALOG("Minimal analog", "Analog"),
    GLASS_ANALOG("Glass analog", "Analog"),
    FLIP("Flip cards", "Retro"),
    PILL("Pill", "Glass"),
    ACCENT_BAR("Accent bar", "Modern"),
    SHADOW("Long shadow", "Bold"),
    DOTTED("Dotted", "Modern"),
    THIN("Ultra thin", "Minimal"),
    WIDE("Wide tracking", "Minimal"),
    BRACKETS("[ Brackets ]", "Modern"),
    SIDEBAR("Side label", "Layout"),
    RAINBOW("Rainbow", "Bold"),
    GLITCH("Glitch", "Bold"),
    NEUMORPH("Neumorph", "Glass"),
    RETRO("Retro LCD", "Retro"),
    COMPACT("Compact", "Minimal"),
    HERO("Hero", "Bold"),
    TICKER("Ticker", "Layout"),
    ORBIT("Orbit analog", "Analog")
}

enum class StepSource { DEMO }

val accentPresets: List<Pair<String, Long>> = listOf(
    "Violet" to 0xFF8B5CF6,
    "Cyan" to 0xFF22D3EE,
    "Rose" to 0xFFFB7185,
    "Lime" to 0xFFA3E635,
    "Amber" to 0xFFFBBF24,
    "Blue" to 0xFF60A5FA,
    "Magenta" to 0xFFE879F9,
    "Mint" to 0xFF34D399
)

fun Long.toColor(): Color = Color(this)

data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accent: Long = 0xFF8B5CF6,
    val wallpaper: WallpaperStyle = WallpaperStyle.AURORA,
    val useSystemWallpaper: Boolean = false,
    val wallpaperDim: Float = 0.22f,
    val wallpaperBlur: Float = 0.30f,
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
    val weatherCity: String = "Moscow",
    val onboarded: Boolean = false
)

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.ImageBitmap?,
    val launchCount: Int = 0
)
