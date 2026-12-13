package com.metroui.launcher.util

import android.content.Context
import android.os.Build
import com.metroui.launcher.BuildConfig
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Keeps the last error and a short startup trace in the app files folder.
 * The next start shows the error on screen, so a crash is never silent.
 */
object CrashLog {
    private const val CRASH_FILE = "last_crash.txt"
    private const val TRACE_FILE = "launch_trace.txt"
    private lateinit var dir: File

    fun install(context: Context) {
        dir = context.filesDir
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { write(error) }
            if (previous != null) previous.uncaughtException(thread, error)
            else android.os.Process.killProcess(android.os.Process.myPid())
        }
    }

    fun trace(stage: String) {
        if (!::dir.isInitialized) return
        runCatching {
            val stamp = SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(Date())
            File(dir, TRACE_FILE).appendText("$stamp  $stage\n")
        }
    }

    fun write(error: Throwable) {
        if (!::dir.isInitialized) return
        val stack = StringWriter().also { error.printStackTrace(PrintWriter(it)) }.toString()
        val text = buildString {
            appendLine("Отчёт об ошибке MetroUI")
            appendLine("Time: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())}")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
            appendLine("App: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
            appendLine()
            appendLine(stack)
            appendLine()
            appendLine("Startup trace:")
            append(traceText())
        }
        runCatching { File(dir, CRASH_FILE).writeText(text) }
    }

    fun lastCrash(): String? =
        if (::dir.isInitialized) File(dir, CRASH_FILE).takeIf { it.exists() }?.readText()?.takeIf { it.isNotBlank() } else null

    fun traceText(): String =
        if (::dir.isInitialized) runCatching { File(dir, TRACE_FILE).readText() }.getOrDefault("") else ""

    fun clear() {
        if (!::dir.isInitialized) return
        runCatching { File(dir, CRASH_FILE).delete() }
        runCatching { File(dir, TRACE_FILE).delete() }
    }
}
