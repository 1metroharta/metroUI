package com.metroui.launcher.util

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import kotlinx.coroutines.flow.MutableStateFlow

data class MetroNotification(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val postedAt: Long
)

object NotificationHub {
    val items = MutableStateFlow<List<MetroNotification>>(emptyList())
}

class MetroNotificationService : NotificationListenerService() {
    override fun onListenerConnected() = refresh()
    override fun onNotificationPosted(sbn: StatusBarNotification?) = refresh()
    override fun onNotificationRemoved(sbn: StatusBarNotification?) = refresh()

    private fun refresh() {
        val list = runCatching {
            activeNotifications
                ?.asSequence()
                ?.filter { it.packageName != packageName && it.notification != null }

                ?.mapNotNull { sbn ->
                    val extras = sbn.notification.extras ?: return@mapNotNull null
                    val title = extras.getCharSequence("android.title")?.toString().orEmpty()
                    val text = extras.getCharSequence("android.text")?.toString().orEmpty()
                    if (title.isBlank() && text.isBlank()) return@mapNotNull null
                    MetroNotification(
                        key = sbn.key,
                        packageName = sbn.packageName,
                        title = title,
                        text = text,
                        postedAt = sbn.postTime
                    )
                }
                ?.sortedByDescending { it.postedAt }
                ?.take(8)
                ?.toList()
        }.getOrNull() ?: emptyList()
        NotificationHub.items.value = list
    }
}
