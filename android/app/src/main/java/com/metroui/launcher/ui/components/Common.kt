package com.metroui.launcher.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metroui.launcher.data.LauncherSettings
import com.metroui.launcher.data.WallpaperStyle
import com.metroui.launcher.ui.theme.LocalMetro

/* ------------------------------- Wallpaper ------------------------------- */

private data class WallpaperColors(val base: Color, val blobs: List<Color>)

private fun colorsFor(style: WallpaperStyle): WallpaperColors = when (style) {
    WallpaperStyle.AURORA -> WallpaperColors(
        Color(0xFF0D1114),
        listOf(Color(0xFF0F766E), Color(0xFF1E3A5F), Color(0xFF14B8A6), Color(0xFF20242A))
    )
    WallpaperStyle.SUNSET -> WallpaperColors(
        Color(0xFF151210),
        listOf(Color(0xFFEA8C55), Color(0xFFF2C078), Color(0xFF8C5E4A), Color(0xFF2A211C))
    )
    WallpaperStyle.MIDNIGHT -> WallpaperColors(
        Color(0xFF06090F),
        listOf(Color(0xFF1D4ED8), Color(0xFF0E7490), Color(0xFF1E293B), Color(0xFF020617))
    )
    WallpaperStyle.OCEAN -> WallpaperColors(
        Color(0xFF04141A),
        listOf(Color(0xFF0891B2), Color(0xFF2563EB), Color(0xFF0D9488), Color(0xFF083344))
    )
    WallpaperStyle.MINT -> WallpaperColors(
        Color(0xFF06140F),
        listOf(Color(0xFF10B981), Color(0xFF14B8A6), Color(0xFF65A30D), Color(0xFF064E3B))
    )
    WallpaperStyle.ROSE -> WallpaperColors(
        Color(0xFF150D10),
        listOf(Color(0xFFE07A8B), Color(0xFFD9A066), Color(0xFF9F6474), Color(0xFF3F2129))
    )
    WallpaperStyle.MONO -> WallpaperColors(
        Color(0xFF0A0B0C),
        listOf(Color(0xFF3F4247), Color(0xFF6B7075), Color(0xFF9AA0A6), Color(0xFF15171A))
    )
    WallpaperStyle.BOKEH -> WallpaperColors(
        Color(0xFF0B0F12),
        listOf(Color(0xFF0F766E), Color(0xFF2563EB), Color(0xFF94A3B8), Color(0xFF1F2937))
    )
    WallpaperStyle.SYSTEM -> WallpaperColors(Color(0xFF101315), emptyList())
}

@Composable
fun Wallpaper(
    settings: LauncherSettings,
    systemWallpaper: ImageBitmap? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalMetro.current
    val colors = colorsFor(settings.wallpaper)
    val blur = (settings.wallpaperBlur * 42f).dp
    val blurModifier = if (settings.wallpaperBlur > 0.01f) Modifier.blur(blur) else Modifier
    Box(modifier.fillMaxSize().background(colors.base)) {
        if (settings.wallpaper == WallpaperStyle.SYSTEM && systemWallpaper != null) {
            Image(
                bitmap = systemWallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().then(blurModifier)
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize().then(blurModifier)) {
                val w = size.width
                val h = size.height
                val r = maxOf(w, h)
                val blobs = colors.blobs.ifEmpty { listOf(Color(0xFF1E293B), Color(0xFF0E7490), Color(0xFF334155)) }
                blobs.forEachIndexed { i, color ->
                    val fraction = i / blobs.size.toFloat()
                    val center = when (i % 4) {
                        0 -> Offset(w * 0.12f, h * 0.10f)
                        1 -> Offset(w * 0.92f, h * 0.28f)
                        2 -> Offset(w * 0.28f, h * 0.86f)
                        else -> Offset(w * 0.85f, h * 0.92f)
                    }
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(color.copy(alpha = 0.70f - fraction * 0.08f), Color.Transparent),
                            center = center,
                            radius = r * (0.35f + fraction * 0.12f)
                        ),
                        radius = r * (0.35f + fraction * 0.12f),
                        center = center
                    )
                }
                if (settings.wallpaper == WallpaperStyle.BOKEH) {
                    blobs.forEachIndexed { i, color ->
                        repeat(6) { k ->
                            val x = w * ((i * 7 + k * 13) % 100) / 100f
                            val y = h * ((i * 11 + k * 17) % 100) / 100f
                            drawCircle(
                                color = color.copy(alpha = 0.18f),
                                radius = (10 + (k * 9 + i * 5) % 40).dp.toPx(),
                                center = Offset(x, y)
                            )
                        }
                    }
                }
                // soft top highlight
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.06f), Color.Transparent),
                        endY = h * 0.4f
                    )
                )
            }
        }
        if (palette.wallpaperVeil != Color.Transparent) {
            Box(Modifier.fillMaxSize().background(palette.wallpaperVeil))
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    listOf(
                        Color.Black.copy(alpha = settings.wallpaperDim * 0.7f),
                        Color.Black.copy(alpha = settings.wallpaperDim),
                        Color.Black.copy(alpha = (settings.wallpaperDim + 0.18f).coerceAtMost(0.8f))
                    )
                )
            )
        )
    }
}

/* ------------------------------- Surfaces ------------------------------- */

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = 24.dp,
    contentPadding: Dp = 16.dp,
    strong: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val p = LocalMetro.current
    val shape = RoundedCornerShape(corner)
    val topAlpha = if (strong) p.glassStrong else p.glass
    Box(
        modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        topAlpha.copy(alpha = (topAlpha.alpha + 0.10f).coerceAtMost(0.9f)),
                        topAlpha,
                        topAlpha.copy(alpha = topAlpha.alpha * 0.55f)
                    )
                )
            )
            .border(1.dp, p.border, shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .drawWithContent {
                drawContent()
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, Color.White.copy(alpha = 0.35f), Color.Transparent)
                    ),
                    start = Offset(size.width * 0.12f, 0.5f),
                    end = Offset(size.width * 0.88f, 0.5f),
                    strokeWidth = 1f
                )
            }
            .padding(contentPadding)
    ) { content() }
}

@Composable
fun WallpaperThumb(
    style: WallpaperStyle,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val p = LocalMetro.current
    val colors = colorsFor(style)
    Box(
        modifier
            .size(width = 62.dp, height = 88.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(colors.base)
            .border(if (selected) 2.dp else 1.dp, if (selected) p.accent else p.border, RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        Canvas(Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))) {
            val blobs = colors.blobs.ifEmpty { listOf(Color(0xFF1E293B), Color(0xFF0E7490), Color(0xFF334155)) }
            blobs.forEachIndexed { index, color ->
                val center = when (index % 4) {
                    0 -> Offset(size.width * 0.2f, size.height * 0.15f)
                    1 -> Offset(size.width * 0.9f, size.height * 0.35f)
                    2 -> Offset(size.width * 0.3f, size.height * 0.85f)
                    else -> Offset(size.width * 0.8f, size.height * 0.9f)
                }
                drawCircle(
                    brush = Brush.radialGradient(listOf(color.copy(alpha = 0.8f), Color.Transparent), center = center, radius = size.maxDimension * 0.5f),
                    radius = size.maxDimension * 0.5f,
                    center = center
                )
            }
        }
        if (style == WallpaperStyle.SYSTEM) {
            Text("СИС", color = Color.White, fontSize = 9.sp, modifier = Modifier.align(Alignment.Center))
        }
        if (selected) {
            Box(
                Modifier.align(Alignment.TopEnd).padding(4.dp).size(18.dp).clip(CircleShape).background(p.accent),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Check, null, tint = p.onAccent, modifier = Modifier.size(11.dp)) }
        }
        Text(
            style.label,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 8.sp,
            maxLines = 1,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.Black.copy(alpha = 0.28f)).padding(vertical = 2.dp)
        )
    }
}

@Composable
fun SectionHeader(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(start = 6.dp, top = 22.dp, bottom = 10.dp)) {
        Text(title.uppercase(), color = LocalMetro.current.muted, fontSize = 11.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.SemiBold)
        if (subtitle != null) {
            Text(subtitle, color = LocalMetro.current.muted.copy(alpha = 0.8f), fontSize = 12.sp, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

/* ------------------------------- Controls ------------------------------- */

@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val p = LocalMetro.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(p.accentSoft),
            contentAlignment = Alignment.Center
        ) { Icon(icon, null, tint = p.accent, modifier = Modifier.size(19.dp)) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = p.text, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            if (subtitle != null) Text(subtitle, color = p.muted, fontSize = 12.sp)
        }
        trailing?.invoke()
    }
}

@Composable
fun MetroSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val p = LocalMetro.current
    Switch(
        checked = checked,
        onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = p.accent,
            uncheckedThumbColor = p.muted,
            uncheckedTrackColor = p.glassStrong,
            uncheckedBorderColor = p.border
        )
    )
}

@Composable
fun SwitchRow(icon: ImageVector, title: String, subtitle: String? = null, checked: Boolean, onChange: (Boolean) -> Unit) {
    SettingsRow(icon, title, subtitle, trailing = { MetroSwitch(checked, onChange) })
}

@Composable
fun SliderRow(
    icon: ImageVector,
    title: String,
    value: Float,
    valueLabel: String,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onChange: (Float) -> Unit
) {
    val p = LocalMetro.current
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = p.accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(title, color = p.text, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Text(valueLabel, color = p.muted, fontSize = 12.sp)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = p.accent,
                inactiveTrackColor = p.glassStrong
            ),
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
fun Chip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalMetro.current
    Box(
        modifier
            .clip(CircleShape)
            .background(if (selected) p.accent else p.glass)
            .border(1.dp, if (selected) Color.Transparent else p.border, CircleShape)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text, color = if (selected) p.onAccent else p.text, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun ToggleChip(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val p = LocalMetro.current
    Column(
        Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) p.accent else p.glass)
            .border(1.dp, if (selected) Color.Transparent else p.border, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = if (selected) p.onAccent else p.text, modifier = Modifier.size(20.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, color = if (selected) p.onAccent else p.text, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
fun AccentDotButton(color: Color, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(if (selected) 42.dp else 36.dp)
            .clip(CircleShape)
            .background(color)
            .border(if (selected) 2.dp else 0.dp, Color.White, CircleShape)
            .clickable { onClick() }
    )
}

@Composable
fun GradientButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalMetro.current
    Box(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(listOf(p.accent, p.accent.copy(alpha = 0.65f))))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = p.onAccent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun GlassIconButton(icon: ImageVector, onClick: () -> Unit, size: Dp = 40.dp) {
    val p = LocalMetro.current
    Box(
        Modifier.size(size).clip(CircleShape).background(p.glass).border(1.dp, p.border, CircleShape).clickable { onClick() },
        contentAlignment = Alignment.Center
    ) { Icon(icon, null, tint = p.text, modifier = Modifier.size(size * 0.48f)) }
}

@Composable
fun EqualizerProgress(progress: Float, accent: Color, modifier: Modifier = Modifier) {
    val animated by animateFloatAsState(progress, label = "progress")
    Box(modifier.height(4.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.16f))) {
        Box(Modifier.fillMaxWidth(animated.coerceIn(0f, 1f)).height(4.dp).clip(CircleShape).background(accent))
    }
}
