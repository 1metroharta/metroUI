package com.metroui.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.metroui.launcher.data.LauncherSettings
import com.metroui.launcher.data.ThemeMode
import com.metroui.launcher.data.toColor

data class MetroPalette(
    val isDark: Boolean,
    val text: Color,
    val muted: Color,
    val glass: Color,
    val glassStrong: Color,
    val border: Color,
    val accent: Color,
    val accentSoft: Color,
    val onAccent: Color,
    val wallpaperVeil: Color
)

val LocalMetro = staticCompositionLocalOf {
    MetroPalette(
        isDark = true,
        text = Color.White,
        muted = Color.White.copy(alpha = 0.62f),
        glass = Color.White.copy(alpha = 0.12f),
        glassStrong = Color.White.copy(alpha = 0.22f),
        border = Color.White.copy(alpha = 0.18f),
        accent = Color(0xFF14B8A6),
        accentSoft = Color(0xFF14B8A6).copy(alpha = 0.22f),
        onAccent = Color.White,
        wallpaperVeil = Color.Transparent
    )
}

fun isDarkTheme(mode: ThemeMode, systemDark: Boolean): Boolean = when (mode) {
    ThemeMode.DARK, ThemeMode.AMOLED -> true
    ThemeMode.LIGHT -> false
    ThemeMode.AUTO -> systemDark
}

private fun TextViewScale(style: TextStyle, scale: Float) = style.copy(
    fontSize = style.fontSize * scale
)

@Composable
fun metroTypography(scale: Float): Typography {
    val base = Typography()
    return base.copy(
        displayLarge = TextViewScale(base.displayLarge, scale),
        displayMedium = TextViewScale(base.displayMedium, scale),
        displaySmall = TextViewScale(base.displaySmall, scale),
        headlineLarge = TextViewScale(base.headlineLarge, scale),
        headlineMedium = TextViewScale(base.headlineMedium, scale),
        headlineSmall = TextViewScale(base.headlineSmall, scale),
        titleLarge = TextViewScale(base.titleLarge, scale),
        titleMedium = TextViewScale(base.titleMedium, scale),
        titleSmall = TextViewScale(base.titleSmall, scale),
        bodyLarge = TextViewScale(base.bodyLarge, scale),
        bodyMedium = TextViewScale(base.bodyMedium, scale),
        bodySmall = TextViewScale(base.bodySmall, scale),
        labelLarge = TextViewScale(base.labelLarge, scale),
        labelMedium = TextViewScale(base.labelMedium, scale),
        labelSmall = TextViewScale(base.labelSmall, scale)
    ).let { typ ->
        typ.copy(
            headlineLarge = typ.headlineLarge.copy(fontWeight = FontWeight.SemiBold),
            titleLarge = typ.titleLarge.copy(fontWeight = FontWeight.SemiBold)
        )
    }
}

@Composable
fun MetroTheme(settings: LauncherSettings, content: @Composable () -> Unit) {
    val dark = isDarkTheme(settings.themeMode, isSystemInDarkTheme())
    val accent = settings.accent.toColor()
    val palette = if (dark) {
        MetroPalette(
            isDark = true,
            text = Color.White,
            muted = Color.White.copy(alpha = 0.60f),
            glass = Color.White.copy(alpha = settings.glassTint.coerceIn(0.04f, 0.4f)),
            glassStrong = Color.White.copy(alpha = (settings.glassTint + 0.10f).coerceAtMost(0.5f)),
            border = Color.White.copy(alpha = 0.16f),
            accent = accent,
            accentSoft = accent.copy(alpha = 0.22f),
            onAccent = if (accent.luminance() > 0.6f) Color(0xFF150F22) else Color.White,
            wallpaperVeil = Color.Transparent
        )
    } else {
        MetroPalette(
            isDark = false,
            text = Color(0xFF1A1C1F),
            muted = Color(0xFF5F6368),
            glass = Color.White.copy(alpha = (settings.glassTint + 0.45f).coerceAtMost(0.85f)),
            glassStrong = Color.White.copy(alpha = 0.82f),
            border = Color.Black.copy(alpha = 0.08f),
            accent = accent,
            accentSoft = accent.copy(alpha = 0.16f),
            onAccent = if (accent.luminance() > 0.6f) Color(0xFF14181C) else Color.White,
            wallpaperVeil = Color.White.copy(alpha = 0.52f)
        )
    }
    val scheme = if (dark) {
        darkColorScheme(
            primary = accent,
            onPrimary = palette.onAccent,
            secondary = accent,
            tertiary = accent,
            background = if (settings.themeMode == ThemeMode.AMOLED) Color.Black else Color(0xFF0F1113),
            onBackground = palette.text,
            surface = Color(0xFF17191C),
            onSurface = palette.text,
            surfaceVariant = Color(0xFF24272B),
            onSurfaceVariant = palette.muted,
            outline = palette.border
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = palette.onAccent,
            secondary = accent,
            background = Color(0xFFF4F5F6),
            onBackground = palette.text,
            surface = Color.White,
            onSurface = palette.text,
            surfaceVariant = Color(0xFFEBEDEF),
            onSurfaceVariant = palette.muted,
            outline = palette.border
        )
    }
    CompositionLocalProvider(LocalMetro provides palette) {
        MaterialTheme(colorScheme = scheme, typography = metroTypography(settings.fontScale), content = content)
    }
}

fun Color.luminance(): Float = 0.2126f * red + 0.7152f * green + 0.0722f * blue
