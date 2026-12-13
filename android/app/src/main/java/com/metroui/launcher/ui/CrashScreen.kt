package com.metroui.launcher.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CrashScreen(
    report: String,
    onRetry: () -> Unit,
    onForget: () -> Unit
) {
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Color(0xFF0B0814))) {
        Column(Modifier.fillMaxSize().padding(20.dp)) {
            Text("MetroUI остановлен", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(
                "Приложение закрылось из-за ошибки. Подробности ниже. Пришлите фото этого экрана или нажмите «Копировать».",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF171122), RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                SelectionContainer {
                    Text(
                        report,
                        color = Color(0xFFD8D3E8),
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CrashButton(
                    "Копировать",
                    Modifier.weight(1f),
                    Color(0xFF8B5CF6)
                ) {
                    copy(context, report)
                    copied = true
                }
                CrashButton("Попробовать снова", Modifier.weight(1f), Color(0xFF22D3EE)) {
                    onRetry()
                }
                CrashButton("Очистить", Modifier.weight(1f), Color.White.copy(alpha = 0.14f)) {
                    onForget()
                }
            }
            if (copied) {
                Text("Скопировано", color = Color(0xFF34D399), fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun CrashButton(text: String, modifier: Modifier, color: Color, onClick: () -> Unit) {
    Box(
        modifier
            .height(44.dp)
            .background(color, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        Text(text, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun copy(context: Context, text: String) {
    runCatching {
        val manager = context.getSystemService(ClipboardManager::class.java)
        manager.setPrimaryClip(ClipData.newPlainText("Ошибка MetroUI", text))
    }
}
