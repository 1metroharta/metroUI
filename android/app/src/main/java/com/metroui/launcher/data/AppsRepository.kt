package com.metroui.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext

object AppsRepository {
    val apps = MutableStateFlow<List<AppEntry>>(emptyList())
    val loading = MutableStateFlow(true)

    suspend fun load(context: Context) {
        if (apps.value.isNotEmpty()) { loading.value = false; return }
        loading.value = true
        val loaded = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(intent, 0)
                .asSequence()
                .filter { it.activityInfo.packageName != context.packageName }
                .mapNotNull { ri ->
                    runCatching {
                        val icon = ri.loadIcon(pm)
                            .toBitmap(144, 144, android.graphics.Bitmap.Config.ARGB_8888)
                            .asImageBitmap()
                        AppEntry(
                            packageName = ri.activityInfo.packageName,
                            activityName = ri.activityInfo.name,
                            label = ri.loadLabel(pm).toString().ifBlank { ri.activityInfo.packageName },
                            icon = icon
                        )
                    }.getOrNull()
                }
                .distinctBy { it.packageName to it.activityName }
                .sortedBy { it.label.lowercase() }
                .toList()
        }
        apps.value = loaded
        loading.value = false
    }

    fun find(packageName: String): AppEntry? = apps.value.firstOrNull { it.packageName == packageName }

    fun launch(context: Context, app: AppEntry) {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(ComponentName(app.packageName, app.activityName))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        runCatching { context.startActivity(intent) }
            .onSuccess {
                SettingsStore.pushRecent(app.packageName)
                apps.value = apps.value.map {
                    if (it.packageName == app.packageName) it.copy(launchCount = it.launchCount + 1) else it
                }
            }
    }
}
