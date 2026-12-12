package com.metroui.launcher.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Simple, synchronous settings store backed by SharedPreferences.
 * The UI observes [state]; every update is written immediately.
 */
object SettingsStore {
    private const val FILE = "metroui_settings"
    private lateinit var prefs: SharedPreferences
    val state = MutableStateFlow(LauncherSettings())

    fun init(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        state.value = read(prefs)
    }

    fun update(block: (LauncherSettings) -> LauncherSettings) {
        val next = block(state.value)
        state.value = next
        if (::prefs.isInitialized) write(prefs, next)
    }

    fun pushRecent(packageName: String) {
        update { s ->
            val next = (listOf(packageName) + s.recentApps.filter { it != packageName }).take(10)
            s.copy(recentApps = next)
        }
    }

    fun reset() {
        state.value = LauncherSettings()
        if (::prefs.isInitialized) prefs.edit().clear().apply()
    }

    private fun read(p: SharedPreferences): LauncherSettings {
        val d = LauncherSettings()
        fun str(key: String, def: String) = p.getString(key, def) ?: def
        fun bool(key: String, def: Boolean) = p.getBoolean(key, def)
        fun int(key: String, def: Int) = p.getInt(key, def)
        fun float(key: String, def: Float) = p.getFloat(key, def)
        fun <T : Enum<T>> en(key: String, def: T, values: Array<T>): T {
            val name = str(key, def.name)
            return values.firstOrNull { it.name == name } ?: def
        }

        return LauncherSettings(
            themeMode = en("themeMode", d.themeMode, ThemeMode.entries.toTypedArray()),
            accent = p.getLong("accent", d.accent),
            wallpaper = en("wallpaper", d.wallpaper, WallpaperStyle.entries.toTypedArray()),
            useSystemWallpaper = bool("useSystemWallpaper", d.useSystemWallpaper),
            wallpaperDim = float("wallpaperDim", d.wallpaperDim),
            wallpaperBlur = float("wallpaperBlur", d.wallpaperBlur),
            glassTint = float("glassTint", d.glassTint),
            iconStyle = en("iconStyle", d.iconStyle, IconStyle.entries.toTypedArray()),
            iconShape = en("iconShape", d.iconShape, IconShape.entries.toTypedArray()),
            iconSize = int("iconSize", d.iconSize),
            showLabels = bool("showLabels", d.showLabels),
            gridColumns = int("gridColumns", d.gridColumns),
            gridRows = int("gridRows", d.gridRows),
            cornerRadius = int("cornerRadius", d.cornerRadius),
            fontScale = float("fontScale", d.fontScale),
            use24h = bool("use24h", d.use24h),
            showSeconds = bool("showSeconds", d.showSeconds),
            showSearchBar = bool("showSearchBar", d.showSearchBar),
            showStatusBar = bool("showStatusBar", d.showStatusBar),
            showDock = bool("showDock", d.showDock),
            showQuickSwitch = bool("showQuickSwitch", d.showQuickSwitch),
            showBatteryPercent = bool("showBatteryPercent", d.showBatteryPercent),
            animateHome = bool("animateHome", d.animateHome),
            homeWidgets = readEnums(str("homeWidgets", d.homeWidgets.joinToString("|") { it.name }), HomeWidget.entries.toTypedArray()),
            dockApps = readList(str("dockApps", ""), d.dockApps),
            hiddenApps = p.getStringSet("hiddenApps", d.hiddenApps)?.toSet() ?: d.hiddenApps,
            appSort = en("appSort", d.appSort, SortMode.entries.toTypedArray()),
            appDrawerColumns = int("appDrawerColumns", d.appDrawerColumns),
            recentApps = readList(str("recentApps", ""), d.recentApps),
            lockEnabled = bool("lockEnabled", d.lockEnabled),
            lockOverlay = bool("lockOverlay", d.lockOverlay),
            lockClock = en("lockClock", d.lockClock, ClockStyle.entries.toTypedArray()),
            lockWidgets = readEnums(str("lockWidgets", d.lockWidgets.joinToString("|") { it.name }), LockWidget.entries.toTypedArray()),
            lockShowNotifications = bool("lockShowNotifications", d.lockShowNotifications),
            lockShowDate = bool("lockShowDate", d.lockShowDate),
            lockPinEnabled = bool("lockPinEnabled", d.lockPinEnabled),
            lockPin = str("lockPin", d.lockPin),
            lockHaptics = bool("lockHaptics", d.lockHaptics),
            panelShowBrightness = bool("panelShowBrightness", d.panelShowBrightness),
            panelShowVolume = bool("panelShowVolume", d.panelShowVolume),
            panelColumns = int("panelColumns", d.panelColumns),
            panelToggles = readEnums(str("panelToggles", d.panelToggles.joinToString("|") { it.name }), QuickToggle.entries.toTypedArray()),
            panelWidgets = readEnums(str("panelWidgets", d.panelWidgets.joinToString("|") { it.name }), PanelWidget.entries.toTypedArray()),
            panelGame = bool("panelGame", d.panelGame),
            panelGameHighScore = int("panelGameHighScore", d.panelGameHighScore),
            doubleTapLock = bool("doubleTapLock", d.doubleTapLock),
            swipeDownPanel = bool("swipeDownPanel", d.swipeDownPanel),
            swipeUpDrawer = bool("swipeUpDrawer", d.swipeUpDrawer),
            haptics = bool("haptics", d.haptics),
            notesText = str("notesText", d.notesText),
            quoteIndex = int("quoteIndex", d.quoteIndex),
            weatherCity = str("weatherCity", d.weatherCity),
            onboarded = bool("onboarded", d.onboarded)
        )
    }

    private fun <T : Enum<T>> readEnums(value: String, values: Array<T>): List<T> =
        value.split("|").mapNotNull { name -> values.firstOrNull { it.name == name } }

    private fun readList(value: String, def: List<String>): List<String> =
        if (value.isBlank()) def else value.split("|").filter { it.isNotBlank() }

    private fun write(p: SharedPreferences, s: LauncherSettings) {
        p.edit()
            .putString("themeMode", s.themeMode.name)
            .putLong("accent", s.accent)
            .putString("wallpaper", s.wallpaper.name)
            .putBoolean("useSystemWallpaper", s.useSystemWallpaper)
            .putFloat("wallpaperDim", s.wallpaperDim)
            .putFloat("wallpaperBlur", s.wallpaperBlur)
            .putFloat("glassTint", s.glassTint)
            .putString("iconStyle", s.iconStyle.name)
            .putString("iconShape", s.iconShape.name)
            .putInt("iconSize", s.iconSize)
            .putBoolean("showLabels", s.showLabels)
            .putInt("gridColumns", s.gridColumns)
            .putInt("gridRows", s.gridRows)
            .putInt("cornerRadius", s.cornerRadius)
            .putFloat("fontScale", s.fontScale)
            .putBoolean("use24h", s.use24h)
            .putBoolean("showSeconds", s.showSeconds)
            .putBoolean("showSearchBar", s.showSearchBar)
            .putBoolean("showStatusBar", s.showStatusBar)
            .putBoolean("showDock", s.showDock)
            .putBoolean("showQuickSwitch", s.showQuickSwitch)
            .putBoolean("showBatteryPercent", s.showBatteryPercent)
            .putBoolean("animateHome", s.animateHome)
            .putString("homeWidgets", s.homeWidgets.joinToString("|") { it.name })
            .putString("dockApps", s.dockApps.joinToString("|"))
            .putStringSet("hiddenApps", s.hiddenApps)
            .putString("appSort", s.appSort.name)
            .putInt("appDrawerColumns", s.appDrawerColumns)
            .putString("recentApps", s.recentApps.joinToString("|"))
            .putBoolean("lockEnabled", s.lockEnabled)
            .putBoolean("lockOverlay", s.lockOverlay)
            .putString("lockClock", s.lockClock.name)
            .putString("lockWidgets", s.lockWidgets.joinToString("|") { it.name })
            .putBoolean("lockShowNotifications", s.lockShowNotifications)
            .putBoolean("lockShowDate", s.lockShowDate)
            .putBoolean("lockPinEnabled", s.lockPinEnabled)
            .putString("lockPin", s.lockPin)
            .putBoolean("lockHaptics", s.lockHaptics)
            .putBoolean("panelShowBrightness", s.panelShowBrightness)
            .putBoolean("panelShowVolume", s.panelShowVolume)
            .putInt("panelColumns", s.panelColumns)
            .putString("panelToggles", s.panelToggles.joinToString("|") { it.name })
            .putString("panelWidgets", s.panelWidgets.joinToString("|") { it.name })
            .putBoolean("panelGame", s.panelGame)
            .putInt("panelGameHighScore", s.panelGameHighScore)
            .putBoolean("doubleTapLock", s.doubleTapLock)
            .putBoolean("swipeDownPanel", s.swipeDownPanel)
            .putBoolean("swipeUpDrawer", s.swipeUpDrawer)
            .putBoolean("haptics", s.haptics)
            .putString("notesText", s.notesText)
            .putInt("quoteIndex", s.quoteIndex)
            .putString("weatherCity", s.weatherCity)
            .putBoolean("onboarded", s.onboarded)
            .apply()
    }
}
