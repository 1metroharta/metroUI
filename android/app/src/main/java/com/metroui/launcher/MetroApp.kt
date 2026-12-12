package com.metroui.launcher

import android.app.Application
import com.metroui.launcher.data.SettingsStore
import com.metroui.launcher.util.CrashLog

class MetroApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashLog.install(this)
        CrashLog.trace("Application.onCreate")
        SettingsStore.init(this)
    }
}
