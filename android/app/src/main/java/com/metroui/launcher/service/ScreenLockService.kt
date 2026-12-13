package com.metroui.launcher.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import com.metroui.launcher.LockActivity
import com.metroui.launcher.data.SettingsStore

class ScreenLockService : Service() {
    private var receiver: BroadcastReceiver? = null

    override fun onCreate() {
        super.onCreate()
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Экран блокировки",
            NotificationManager.IMPORTANCE_MIN
        ).apply { description = "Держит экран блокировки MetroUI готовым." }
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        val notification: Notification = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("Экран блокировки MetroUI")
            .setContentText("Экран блокировки включён")
            .setOngoing(true)
            .build()
        startForeground(11, notification)

        receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action == Intent.ACTION_SCREEN_OFF && SettingsStore.state.value.lockOverlay) {
                    runCatching {
                        startActivity(
                            Intent(this@ScreenLockService, LockActivity::class.java)
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        )
                    }
                }
            }
        }
        registerReceiver(receiver, IntentFilter(Intent.ACTION_SCREEN_OFF))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY

    override fun onDestroy() {
        receiver?.let { runCatching { unregisterReceiver(it) } }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "metro_lock_screen"

        fun start(context: Context) {
            runCatching {
                context.startForegroundService(Intent(context, ScreenLockService::class.java))
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, ScreenLockService::class.java))
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            SettingsStore.init(context ?: return)
            if (SettingsStore.state.value.lockOverlay) ScreenLockService.start(context)
        }
    }
}
