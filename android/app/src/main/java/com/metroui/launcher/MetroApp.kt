package com.metroui.launcher

import android.app.Application
import com.metroui.launcher.data.SettingsStore

class MetroApp : Application() {
    override fun onCreate() {
        super.onCreate()
        SettingsStore.init(this)
    }
}
