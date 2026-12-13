package com.metroui.launcher.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import android.view.KeyEvent
import android.view.WindowManager

object SystemActions {

    /* -------------------------------- Torch -------------------------------- */

    private var torchOn = false
    private var torchCameraId: String? = null

    fun isTorchOn(): Boolean = torchOn

    fun toggleTorch(context: Context): Boolean {
        val manager = context.getSystemService(CameraManager::class.java) ?: return false
        return runCatching {
            if (torchCameraId == null) {
                torchCameraId = manager.cameraIdList.firstOrNull { id ->
                    manager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                }
            }
            val id = torchCameraId ?: return false
            val next = !torchOn
            manager.setTorchMode(id, next)
            torchOn = next
            next
        }.getOrDefault(false)
    }

    /* ----------------------------- Sound modes ----------------------------- */

    private fun audio(context: Context) = context.getSystemService(AudioManager::class.java)

    fun isSilent(context: Context): Boolean =
        runCatching { audio(context).ringerMode == AudioManager.RINGER_MODE_SILENT }.getOrDefault(false)

    fun setSilent(context: Context, silent: Boolean): Boolean = runCatching {
        audio(context).ringerMode =
            if (silent) AudioManager.RINGER_MODE_SILENT else AudioManager.RINGER_MODE_NORMAL
        true
    }.getOrDefault(false)

    fun volume(context: Context, stream: Int = AudioManager.STREAM_MUSIC): Float = runCatching {
        val am = audio(context)
        am.getStreamVolume(stream).toFloat() / am.getStreamMaxVolume(stream).coerceAtLeast(1)
    }.getOrDefault(0.5f)

    fun setVolume(context: Context, value: Float, stream: Int = AudioManager.STREAM_MUSIC) {
        runCatching {
            val am = audio(context)
            val max = am.getStreamMaxVolume(stream)
            am.setStreamVolume(stream, (value.coerceIn(0f, 1f) * max).toInt(), 0)
        }
    }

    fun mediaKey(context: Context, keyCode: Int) {
        runCatching {
            val am = audio(context)
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        }
    }

    /* ------------------------------ Brightness ----------------------------- */

    fun setWindowBrightness(activity: Activity, value: Float) {
        runCatching {
            val params = activity.window.attributes
            params.screenBrightness = value.coerceIn(0.02f, 1f)
            activity.window.attributes = params
        }
    }

    fun currentWindowBrightness(activity: Activity): Float {
        val value = activity.window.attributes.screenBrightness
        return if (value <= 0f) 0.6f else value
    }

    fun canWriteSystem(context: Context): Boolean =
        Settings.System.canWrite(context)

    /* ------------------------------- Rotation ------------------------------ */

    fun isAutoRotate(context: Context): Boolean = runCatching {
        Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION) == 1
    }.getOrDefault(true)

    fun setAutoRotate(context: Context, enabled: Boolean): Boolean {
        if (!Settings.System.canWrite(context)) {
            open(context, Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${context.packageName}"))
            return false
        }
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                if (enabled) 1 else 0
            )
            !enabled
        }.getOrDefault(false)
    }

    /* -------------------------------- Intents ------------------------------ */

    fun open(context: Context, action: String, data: Uri? = null) {
        runCatching {
            val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (data != null) intent.data = data
            context.startActivity(intent)
        }
    }

    fun openWifi(context: Context) =
        open(context, if (android.os.Build.VERSION.SDK_INT >= 29) Settings.Panel.ACTION_WIFI else Settings.ACTION_WIFI_SETTINGS)

    fun openBluetooth(context: Context) = open(context, Settings.ACTION_BLUETOOTH_SETTINGS)
    fun openAirplane(context: Context) = open(context, Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    fun openHotspot(context: Context) = open(context, Settings.ACTION_WIRELESS_SETTINGS)
    fun openNfc(context: Context) = open(context, Settings.ACTION_NFC_SETTINGS)
    fun openCast(context: Context) = open(context, Settings.ACTION_CAST_SETTINGS)
    fun openBatterySaver(context: Context) = open(context, Settings.ACTION_BATTERY_SAVER_SETTINGS)
    fun openSound(context: Context) = open(context, Settings.ACTION_SOUND_SETTINGS)
    fun openDisplay(context: Context) = open(context, Settings.ACTION_DISPLAY_SETTINGS)
    fun openWallpaper(context: Context) = open(context, Intent.ACTION_SET_WALLPAPER)
    fun openDefaultLauncher(context: Context) = open(context, Settings.ACTION_HOME_SETTINGS)
    fun openOverlay(context: Context) =
        open(context, Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
    fun openNotificationAccess(context: Context) =
        open(context, Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    fun openUsageAccess(context: Context) = open(context, Settings.ACTION_USAGE_ACCESS_SETTINGS)

    fun openWriteSettings(context: Context) =
        open(context, Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${context.packageName}"))

    fun openAppNotificationSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }.onFailure {
            open(context, Settings.ACTION_SETTINGS)
        }
    }

    fun openBatteryOptimization(context: Context) {
        val request = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
            .setData(Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(request) }.onFailure {
            open(context, Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        }
    }

    fun setSystemWallpaper(context: Context, uri: Uri) {
        runCatching {
            val manager = android.app.WallpaperManager.getInstance(context)
            context.contentResolver.openInputStream(uri)?.use { manager.setStream(it) }
        }
    }
}
