package com.metroui.launcher.ui.components

import android.app.WallpaperManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun rememberSystemWallpaper(enabled: Boolean): ImageBitmap? {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(enabled) {
        bitmap = if (!enabled) null else withContext(Dispatchers.IO) {
            runCatching {
                WallpaperManager.getInstance(context).drawable
                    ?.toBitmap(1440, 2560, android.graphics.Bitmap.Config.ARGB_8888)
                    ?.asImageBitmap()
            }.getOrNull()
        }
    }
    return bitmap
}
