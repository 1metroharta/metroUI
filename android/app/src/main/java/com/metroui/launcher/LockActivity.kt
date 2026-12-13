package com.metroui.launcher

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metroui.launcher.data.SettingsStore
import com.metroui.launcher.ui.LockScreen
import com.metroui.launcher.ui.components.rememberSystemWallpaper
import com.metroui.launcher.ui.theme.MetroTheme
import com.metroui.launcher.util.SystemActions

class LockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SettingsStore.init(applicationContext)
        enableEdgeToEdge()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        val preview = intent.getBooleanExtra("preview", false)
        setContent {
            val settings by SettingsStore.state.collectAsStateWithLifecycle()
            MetroTheme(settings) {
                val wallpaper = rememberSystemWallpaper(settings.useSystemWallpaper)
                var notesOpen by remember { mutableStateOf(false) }
                BackHandler(enabled = true) {
                    if (preview) finish()
                }
                LockScreen(
                    settings = settings,
                    systemWallpaper = wallpaper,
                    preview = preview,
                    onUnlock = { finish() },
                    onEditNotes = { notesOpen = true },
                    onOpenNotificationSettings = { SystemActions.openNotificationAccess(this) }
                )
                if (notesOpen) {
                    NotesDialog(settings.notesText) { text ->
                        SettingsStore.update { it.copy(notesText = text) }
                        notesOpen = false
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesDialog(initial: String, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = { onSave(text) },
        title = { Text("Заметка на экране блокировки") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = { TextButton(onClick = { onSave(text) }) { Text("Сохранить") } },
        dismissButton = { TextButton(onClick = { onSave(text) }) { Text("Закрыть") } }
    )
}
