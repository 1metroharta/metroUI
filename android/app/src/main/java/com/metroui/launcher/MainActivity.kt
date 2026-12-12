package com.metroui.launcher

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.metroui.launcher.data.AppsRepository
import com.metroui.launcher.data.LauncherSettings
import com.metroui.launcher.data.SettingsStore
import com.metroui.launcher.ui.AppDrawer
import com.metroui.launcher.ui.ControlCenter
import com.metroui.launcher.ui.CrashScreen
import com.metroui.launcher.ui.ClockPickerDialog
import com.metroui.launcher.ui.HomeScreen
import com.metroui.launcher.ui.OnboardingCard
import com.metroui.launcher.ui.SettingsScreen
import com.metroui.launcher.ui.components.GlassCard
import com.metroui.launcher.ui.components.rememberSystemWallpaper
import com.metroui.launcher.ui.theme.MetroTheme
import com.metroui.launcher.util.CrashLog
import com.metroui.launcher.util.SystemActions

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SettingsStore.init(applicationContext)
        CrashLog.trace("MainActivity.onCreate")
        enableEdgeToEdge()

        val crash = CrashLog.lastCrash()
        if (crash != null) {
            setContent {
                CrashScreen(
                    report = crash,
                    onRetry = {
                        CrashLog.clear()
                        recreate()
                    },
                    onForget = {
                        CrashLog.clear()
                        recreate()
                    }
                )
            }
            return
        }

        setContent {
            LaunchedEffect(Unit) { CrashLog.trace("MainActivity.first frame") }
            val settings by SettingsStore.state.collectAsStateWithLifecycle()
            MetroTheme(settings) {
                LauncherRoot(this, settings)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        CrashLog.trace("MainActivity.onResume")
    }

    override fun onPause() {
        CrashLog.trace("MainActivity.onPause")
        super.onPause()
    }
}

fun openLock(context: Context, preview: Boolean = false) {
    context.startActivity(
        Intent(context, LockActivity::class.java)
            .putExtra("preview", preview)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    )
}

@Composable
fun LauncherRoot(activity: ComponentActivity, settings: LauncherSettings) {
    val context = LocalContext.current
    val apps by AppsRepository.apps.collectAsStateWithLifecycle()
    val systemWallpaper = rememberSystemWallpaper(settings.useSystemWallpaper)

    var panelOpen by remember { mutableStateOf(false) }
    var drawerOpen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var notesOpen by remember { mutableStateOf(false) }
    var onboarding by remember { mutableStateOf(!settings.onboarded) }
    var clockPickerOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        CrashLog.trace("loading apps")
        runCatching { AppsRepository.load(context) }
        CrashLog.trace("apps loaded: ${AppsRepository.apps.value.size}")
    }

    BackHandler(enabled = settingsOpen || drawerOpen || panelOpen) {
        when {
            settingsOpen -> settingsOpen = false
            drawerOpen -> drawerOpen = false
            panelOpen -> panelOpen = false
        }
    }

    Box(Modifier.fillMaxSize()) {
        HomeScreen(
            settings = settings,
            apps = apps,
            systemWallpaper = systemWallpaper,
            onOpenDrawer = { drawerOpen = true },
            onOpenPanel = { panelOpen = true },
            onOpenSettings = { settingsOpen = true },
            onOpenLock = { openLock(context) },
            onLaunch = { AppsRepository.launch(context, it) },
            onEditNotes = { notesOpen = true },
            onOpenClockPicker = { clockPickerOpen = true }
        )

        AnimatedVisibility(
            visible = panelOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            ControlCenter(
                activity = activity,
                settings = settings,
                onClose = { panelOpen = false },
                onOpenSettings = { panelOpen = false; settingsOpen = true },
                onOpenLock = { panelOpen = false; openLock(context) },
                onEditNotes = { notesOpen = true },
                onOpenClock = { clockPickerOpen = true }
            )
        }

        AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 3 })
        ) {
            AppDrawer(
                settings = settings,
                apps = apps,
                onClose = { drawerOpen = false },
                onLaunch = { AppsRepository.launch(context, it) },
                onOpenSettings = { drawerOpen = false; settingsOpen = true },
                systemWallpaper = systemWallpaper
            )
        }

        AnimatedVisibility(
            visible = settingsOpen,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 8 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 8 })
        ) {
            SettingsScreen(
                settings = settings,
                apps = apps,
                onClose = { settingsOpen = false },
                onEditNotes = { notesOpen = true },
                onPreviewClock = { clockPickerOpen = true }
            )
        }
    }

    if (notesOpen) {
        var text by remember { mutableStateOf(settings.notesText) }
        AlertDialog(
            onDismissRequest = { notesOpen = false },
            confirmButton = {
                TextButton(onClick = {
                    SettingsStore.update { it.copy(notesText = text) }
                    notesOpen = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { notesOpen = false }) { Text("Cancel") } },
            title = { Text("Quick note") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Write something…") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            containerColor = Color(0xFF171122)
        )
    }

    if (onboarding) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            OnboardingCard(
                onStart = {
                    SettingsStore.update { it.copy(onboarded = true) }
                    onboarding = false
                },
                onSetDefault = {
                    SystemActions.openDefaultLauncher(context)
                    SettingsStore.update { it.copy(onboarded = true) }
                    onboarding = false
                }
            )
        }
    }

    if (clockPickerOpen) {
        ClockPickerDialog(
            current = settings.lockClock,
            settings = settings,
            onSelect = {
                SettingsStore.update { s -> s.copy(lockClock = it) }
                clockPickerOpen = false
            },
            onClose = { clockPickerOpen = false }
        )
    }
}
