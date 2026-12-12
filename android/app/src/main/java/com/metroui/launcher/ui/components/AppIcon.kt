package com.metroui.launcher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metroui.launcher.data.IconShape
import com.metroui.launcher.data.IconStyle
import com.metroui.launcher.ui.theme.LocalMetro

fun shapeFor(shape: IconShape, radius: Dp = 22.dp): Shape = when (shape) {
    IconShape.CIRCLE -> CircleShape
    IconShape.SQUIRCLE -> RoundedCornerShape(percent = 32)
    IconShape.ROUNDED -> RoundedCornerShape(radius)
    IconShape.SQUARE -> RoundedCornerShape(4.dp)
}

@Composable
fun StyledAppIcon(
    icon: ImageBitmap?,
    label: String,
    style: IconStyle,
    shape: IconShape,
    accent: Color,
    size: Dp = 54.dp,
    cornerRadius: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalMetro.current
    val clip = shapeFor(shape, cornerRadius)
    val secondary = lerp(accent, Color(0xFF22D3EE), 0.55f)

    val base = modifier
        .size(size)
        .clip(clip)
        .then(
            when (style) {
                IconStyle.ORIGINAL -> Modifier.background(Color.Transparent)
                IconStyle.GLASS -> Modifier
                    .background(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.08f))))
                    .border(1.dp, Color.White.copy(alpha = 0.35f), clip)
                IconStyle.GRADIENT -> Modifier.background(Brush.linearGradient(listOf(accent, secondary)))
                IconStyle.MONO -> Modifier.background(p.glass).border(1.dp, p.border, clip)
                IconStyle.NEON -> Modifier
                    .shadow(14.dp, clip, ambientColor = accent, spotColor = accent)
                    .background(Color(0xFF0A0714))
                    .border(1.dp, accent.copy(alpha = 0.7f), clip)
            }
        )

    Box(base, contentAlignment = Alignment.Center) {
        if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = label,
                contentScale = ContentScale.Fit,
                colorFilter = when (style) {
                    IconStyle.MONO, IconStyle.NEON -> ColorFilter.tint(if (style == IconStyle.NEON) accent else p.accent)
                    else -> null
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (style == IconStyle.ORIGINAL) 0.dp else size * 0.15f)
                    .clip(RoundedCornerShape(percent = 26))
            )
        } else {
            Text(
                text = label.take(1).uppercase(),
                color = if (style == IconStyle.GRADIENT) Color.White else p.accent,
                fontSize = (size.value / 2.4f).sp,
                fontWeight = FontWeight.Bold
            )
        }
        if (style == IconStyle.GLASS) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            0f to Color.White.copy(alpha = 0.32f),
                            0.55f to Color.Transparent,
                            1f to Color.White.copy(alpha = 0.06f)
                        )
                    )
            )
        }
    }
}

@Composable
fun AppTile(
    icon: ImageBitmap?,
    label: String,
    style: IconStyle,
    shape: IconShape,
    accent: Color,
    iconSize: Dp,
    showLabel: Boolean,
    cornerRadius: Dp = 22.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalMetro.current
    Box(modifier, contentAlignment = Alignment.TopCenter) {
        androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
            StyledAppIcon(icon, label, style, shape, accent, iconSize, cornerRadius = cornerRadius)
            if (showLabel) {
                Text(
                    text = label,
                    color = p.text,
                    fontSize = 11.sp,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 7.dp, start = 2.dp, end = 2.dp)
                )
            }
        }
    }
}
