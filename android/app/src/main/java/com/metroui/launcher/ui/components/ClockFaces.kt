package com.metroui.launcher.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metroui.launcher.data.ClockStyle
import com.metroui.launcher.ui.theme.LocalMetro
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/* ------------------------------ Clock entry ------------------------------ */

@Composable
fun ClockFace(
    style: ClockStyle,
    accent: Color,
    use24h: Boolean = true,
    showSeconds: Boolean = false,
    preview: Boolean = false,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val p = LocalMetro.current
    val time by produceState(
        initialValue = if (preview) LocalTime.of(9, 41, 7) else LocalTime.now()
    ) {
        if (!preview) {
            while (true) {
                value = LocalTime.now()
                val period = if (showSeconds) 1_000L else 60_000L
                delay((period - System.currentTimeMillis() % period).coerceAtLeast(150L))
            }
        }
    }
    val hourValue = if (use24h) time.hour else ((time.hour + 11) % 12) + 1
    val hh = hourValue.toString().padStart(2, '0')
    val mm = time.minute.toString().padStart(2, '0')
    val ss = time.second.toString().padStart(2, '0')
    val ampm = if (time.hour < 12) "AM" else "PM"
    val showAmPm = !use24h
    val dateText = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
        .replaceFirstChar { it.uppercase() }
    val timeText = if (showSeconds) "$hh:$mm:$ss" else "$hh:$mm"

    val huge = if (compact) 30.sp else 74.sp
    val mega = if (compact) 38.sp else 104.sp
    val small = if (compact) 9.sp else 13.sp

    Box(modifier, contentAlignment = Alignment.Center) {
        when (style) {
            ClockStyle.DIGITS -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(timeText, style = timeStyle(p.text, huge, FontWeight.Black, letterSpacing = (-3).sp))
                BottomLine(dateText, ampm, showAmPm, small, accent, p.muted)
            }

            ClockStyle.GLASS -> GlassCard(corner = 28.dp, contentPadding = 18.dp, strong = true) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(timeText, style = timeStyle(p.text, huge, FontWeight.SemiBold, letterSpacing = (-2).sp))
                    BottomLine(dateText, ampm, showAmPm, small, accent, p.muted)
                }
            }

            ClockStyle.NEON -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    timeText,
                    style = timeStyle(
                        accent, huge, FontWeight.Bold,
                        shadow = Shadow(accent, Offset.Zero, if (compact) 10f else 28f),
                        letterSpacing = (-2).sp
                    )
                )
                Text(dateText, color = accent.copy(alpha = 0.7f), fontSize = small, letterSpacing = 2.sp)
            }

            ClockStyle.GRADIENT -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                GradientClockText(timeText, huge, FontWeight.Black, listOf(accent, Color.White, accent.copy(alpha = 0.7f)))
                Text(dateText, color = p.muted, fontSize = small, letterSpacing = 1.4.sp, modifier = Modifier.padding(top = 4.dp))
            }

            ClockStyle.OUTLINE -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                OutlineClockText(timeText, huge, accent, p.text)
                Text(dateText, color = p.muted, fontSize = small, letterSpacing = 2.sp, modifier = Modifier.padding(top = 6.dp))
            }

            ClockStyle.SERIF -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(timeText, style = timeStyle(p.text, huge, FontWeight.SemiBold, FontFamily.Serif, letterSpacing = (-1).sp))
                Text(dateText, color = accent, fontSize = small, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic)
            }

            ClockStyle.MONO -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(timeText, style = timeStyle(p.text, huge, FontWeight.Medium, FontFamily.Monospace, letterSpacing = 1.sp))
                Text("${dateText.uppercase()}  ${if (showAmPm) ampm else ""}", color = accent, fontSize = small, fontFamily = FontFamily.Monospace, letterSpacing = 2.sp)
            }

            ClockStyle.STACKED -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(hh, style = timeStyle(p.text, mega, FontWeight.Black, letterSpacing = (-4).sp))
                Text(mm, style = timeStyle(p.text.copy(alpha = 0.55f), mega, FontWeight.Light, letterSpacing = (-4).sp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (showAmPm) { Text(ampm, color = accent, fontSize = small, fontWeight = FontWeight.Bold); Spacer(Modifier.width(8.dp)) }
                    Text(dateText, color = p.muted, fontSize = small)
                }
            }

            ClockStyle.SPLIT -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(hh, style = timeStyle(p.text, huge, FontWeight.Black, letterSpacing = (-2).sp))
                    Text(":", style = timeStyle(accent.copy(alpha = 0.6f), huge, FontWeight.Thin))
                    Text(mm, style = timeStyle(p.text, huge, FontWeight.Thin, letterSpacing = (-2).sp))
                }
                Text(dateText + if (showAmPm) " · $ampm" else "", color = p.muted, fontSize = small)
            }

            ClockStyle.VERTICAL -> Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    "$hh:$mm".forEach { ch ->
                        Text(ch.toString(), style = timeStyle(p.text, if (compact) 15.sp else 26.sp, FontWeight.Bold), maxLines = 1)
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(dateText.uppercase(), color = p.muted, fontSize = small, letterSpacing = 2.sp)
                    if (showAmPm) Text(ampm, color = accent, fontSize = small, fontWeight = FontWeight.Bold)
                    if (showSeconds) Text(ss, color = accent, fontSize = small, fontFamily = FontFamily.Monospace)
                }
            }

            ClockStyle.DOTS -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                DotMatrixTime(hh, mm, accent, compact)
                Text(dateText, color = p.muted, fontSize = small, letterSpacing = 1.4.sp, modifier = Modifier.padding(top = 6.dp))
            }

            ClockStyle.MINIMAL_ANALOG -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnalogFace(time.hour, time.minute, time.second, accent, compact, AnalogVariant.MINIMAL)
                Text("$hh:$mm", color = p.muted, fontSize = small, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 6.dp))
            }

            ClockStyle.GLASS_ANALOG -> GlassCard(corner = 100.dp, contentPadding = 10.dp, strong = true) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(4.dp)) {
                    AnalogFace(time.hour, time.minute, time.second, accent, compact, AnalogVariant.GLASS)
                    if (!compact) Text(dateText, color = p.muted, fontSize = small, modifier = Modifier.padding(bottom = 6.dp))
                }
            }

            ClockStyle.FLIP -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FlipUnit(hh, p.text, huge)
                    Text(":", color = accent, fontSize = huge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                    FlipUnit(mm, p.text, huge)
                }
                Text(dateText + if (showAmPm) " · $ampm" else "", color = p.muted, fontSize = small, modifier = Modifier.padding(top = 6.dp))
            }

            ClockStyle.PILL -> GlassCard(corner = 60.dp, contentPadding = 0.dp, strong = true) {
                Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(horizontal = 26.dp, vertical = 10.dp)) {
                    Text(timeText, style = timeStyle(p.text, if (compact) 26.sp else 58.sp, FontWeight.Bold, letterSpacing = (-2).sp))
                    if (showAmPm) Text(ampm, color = accent, fontSize = small, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp, bottom = 10.dp))
                }
            }

            ClockStyle.ACCENT_BAR -> Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .width(if (compact) 4.dp else 6.dp)
                        .height(if (compact) 44.dp else 100.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Brush.verticalGradient(listOf(accent, accent.copy(alpha = 0.2f))))
                )
                Column(Modifier.padding(start = 14.dp)) {
                    Text(timeText, style = timeStyle(p.text, huge, FontWeight.Bold, letterSpacing = (-2).sp))
                    Text(dateText.uppercase(), color = accent, fontSize = small, letterSpacing = 2.sp)
                }
            }

            ClockStyle.SHADOW -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    repeat(6) { i ->
                        Text(
                            timeText,
                            style = timeStyle(accent.copy(alpha = 0.10f + i * 0.05f), huge, FontWeight.Black, letterSpacing = (-2).sp),
                            modifier = Modifier.offset((i * 2).dp, ((i + 1) * 3).dp)
                        )
                    }
                    Text(timeText, style = timeStyle(p.text, huge, FontWeight.Black, letterSpacing = (-2).sp))
                }
                Text(dateText, color = p.muted, fontSize = small, modifier = Modifier.padding(top = 6.dp))
            }

            ClockStyle.DOTTED -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(timeText, style = timeStyle(p.text, huge, FontWeight.Bold, letterSpacing = 1.sp))
                DottedLine(accent, Modifier.padding(vertical = 4.dp), if (compact) 90.dp else 190.dp)
                Text(dateText, color = p.muted, fontSize = small, letterSpacing = 1.4.sp)
            }

            ClockStyle.THIN -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(timeText, style = timeStyle(p.text, mega, FontWeight.Thin, letterSpacing = (-2).sp))
                Text(dateText, color = p.muted, fontSize = small, fontWeight = FontWeight.Light, letterSpacing = 3.sp)
            }

            ClockStyle.WIDE -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(hh, style = timeStyle(p.text, huge, FontWeight.Medium, letterSpacing = 10.sp))
                Text(mm, style = timeStyle(accent, huge, FontWeight.Light, letterSpacing = 10.sp))
                Text(dateText, color = p.muted, fontSize = small, modifier = Modifier.padding(top = 4.dp))
            }

            ClockStyle.BRACKETS -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text("[", style = timeStyle(accent, huge, FontWeight.Thin, letterSpacing = (-2).sp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(timeText, style = timeStyle(p.text, if (compact) 26.sp else 58.sp, FontWeight.SemiBold, letterSpacing = (-2).sp))
                    Text(dateText, color = p.muted, fontSize = small)
                }
                Text("]", style = timeStyle(accent, huge, FontWeight.Thin, letterSpacing = (-2).sp))
            }

            ClockStyle.SIDEBAR -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "МЕСТНОЕ ВРЕМЯ",
                    color = accent,
                    fontSize = small,
                    letterSpacing = 3.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.drawWithContent {
                        rotate(-90f) { this@drawWithContent.drawContent() }
                    }.width(if (compact) 30.dp else 48.dp)
                )
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(timeText, style = timeStyle(p.text, huge, FontWeight.Bold, letterSpacing = (-2).sp))
                    Text(dateText, color = p.muted, fontSize = small)
                }
            }

            ClockStyle.RAINBOW -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                GradientClockText(
                    timeText, huge, FontWeight.Black,
                    listOf(Color(0xFFFB7185), Color(0xFFFBBF24), Color(0xFFA3E635), Color(0xFF22D3EE), Color(0xFF8B5CF6)),
                    letterSpacing = (-2).sp
                )
                Text(dateText, color = p.muted, fontSize = small, letterSpacing = 1.4.sp, modifier = Modifier.padding(top = 4.dp))
            }

            ClockStyle.GLITCH -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(contentAlignment = Alignment.Center) {
                    Text(timeText, style = timeStyle(Color(0xFFFB7185).copy(alpha = 0.75f), huge, FontWeight.Black, letterSpacing = (-2).sp), modifier = Modifier.offset((-2).dp, 1.dp))
                    Text(timeText, style = timeStyle(Color(0xFF22D3EE).copy(alpha = 0.75f), huge, FontWeight.Black, letterSpacing = (-2).sp), modifier = Modifier.offset(2.dp, (-1).dp))
                    Text(timeText, style = timeStyle(p.text, huge, FontWeight.Black, letterSpacing = (-2).sp))
                }
                Text(dateText, color = accent, fontSize = small, fontFamily = FontFamily.Monospace)
            }

            ClockStyle.NEUMORPH -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 22.dp, vertical = 12.dp)
                ) {
                    Text(
                        timeText,
                        style = timeStyle(
                            p.text, huge, FontWeight.Bold,
                            shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(2f, 3f), 6f),
                            letterSpacing = (-2).sp
                        )
                    )
                }
                Text(dateText, color = p.muted, fontSize = small, modifier = Modifier.padding(top = 6.dp))
            }

            ClockStyle.RETRO -> Box(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF07130C))
                    .border(1.dp, Color(0xFF34D399).copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(timeText, style = timeStyle(Color(0xFF6EE7B7), if (compact) 26.sp else 52.sp, FontWeight.Normal, FontFamily.Monospace, letterSpacing = 2.sp))
                    Text("${dateText.uppercase()} ${if (showAmPm) ampm else ""}", color = Color(0xFF34D399).copy(alpha = 0.7f), fontSize = small, fontFamily = FontFamily.Monospace)
                }
                Canvas(Modifier.fillMaxSize()) {
                    var y = 0f
                    while (y < size.height) {
                        drawLine(Color.Black.copy(alpha = 0.20f), Offset(0f, y), Offset(size.width, y), 1f)
                        y += 4.dp.toPx()
                    }
                }
            }

            ClockStyle.COMPACT -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$hh:$mm", style = timeStyle(p.text, if (compact) 22.sp else 44.sp, FontWeight.SemiBold, letterSpacing = (-1).sp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(dateText, color = p.muted, fontSize = small)
                    Text(if (showAmPm) ampm else if (showSeconds) ss else "", color = accent, fontSize = small, fontWeight = FontWeight.Bold)
                }
            }

            ClockStyle.HERO -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(dateText.uppercase(), color = accent, fontSize = small, letterSpacing = 4.sp, fontWeight = FontWeight.SemiBold)
                Text(hh, style = timeStyle(p.text, mega, FontWeight.Black, letterSpacing = (-5).sp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(mm, style = timeStyle(p.text, mega, FontWeight.Black, letterSpacing = (-5).sp))
                    Column(Modifier.padding(start = 8.dp, bottom = if (compact) 4.dp else 14.dp)) {
                        if (showAmPm) Text(ampm, color = accent, fontSize = small, fontWeight = FontWeight.Bold)
                        if (showSeconds) Text(ss, color = accent, fontSize = small, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            ClockStyle.TICKER -> Column(horizontalAlignment = Alignment.Start) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(timeText, style = timeStyle(p.text, if (compact) 24.sp else 50.sp, FontWeight.Light, letterSpacing = (-1).sp))
                    Column(Modifier.padding(start = 10.dp, bottom = 6.dp)) {
                        Text(dateText, color = p.muted, fontSize = small)
                        if (showAmPm) Text(ampm, color = accent, fontSize = small, fontWeight = FontWeight.Bold)
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .padding(top = 2.dp)
                        .background(Brush.horizontalGradient(listOf(accent, Color.Transparent)))
                )
            }

            ClockStyle.ORBIT -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnalogFace(time.hour, time.minute, time.second, accent, compact, AnalogVariant.ORBIT)
                Text("$hh:$mm", color = p.muted, fontSize = small, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 6.dp))
            }
        }
    }
}

/* ------------------------------- Helpers -------------------------------- */

private fun timeStyle(
    color: Color,
    size: TextUnit,
    weight: FontWeight = FontWeight.Bold,
    family: FontFamily = FontFamily.SansSerif,
    letterSpacing: TextUnit = 0.sp,
    shadow: Shadow? = null,
    italic: Boolean = false
): TextStyle = TextStyle(
    color = color,
    fontSize = size,
    fontWeight = weight,
    fontFamily = family,
    letterSpacing = letterSpacing,
    fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
    shadow = shadow,
    textAlign = TextAlign.Center
)

@Composable
private fun BottomLine(date: String, ampm: String, showAmPm: Boolean, small: TextUnit, accent: Color, muted: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(date, color = muted, fontSize = small, letterSpacing = 1.2.sp)
        if (showAmPm) {
            Text("·", color = muted, fontSize = small, modifier = Modifier.padding(horizontal = 5.dp))
            Text(ampm, color = accent, fontSize = small, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun GradientClockText(
    text: String,
    size: TextUnit,
    weight: FontWeight,
    colors: List<Color>,
    letterSpacing: TextUnit = 0.sp
) {
    Text(
        text = text,
        style = TextStyle(fontSize = size, fontWeight = weight, letterSpacing = letterSpacing, textAlign = TextAlign.Center),
        color = Color.White,
        maxLines = 1,
        modifier = Modifier.drawWithContent {
            drawContent()
            drawRect(brush = Brush.linearGradient(colors), blendMode = BlendMode.SrcIn)
        }
    )
}

@Composable
private fun OutlineClockText(text: String, size: TextUnit, outline: Color, core: Color) {
    Box(contentAlignment = Alignment.Center) {
        val offsets = listOf(-2 to 0, 2 to 0, 0 to -2, 0 to 2, -2 to -2, 2 to 2, -2 to 2, 2 to -2)
        offsets.forEach { (x, y) ->
            Text(
                text,
                style = TextStyle(fontSize = size, fontWeight = FontWeight.Black, letterSpacing = (-2).sp, textAlign = TextAlign.Center),
                color = outline,
                maxLines = 1,
                modifier = Modifier.offset(x.dp, y.dp)
            )
        }
        Text(
            text,
            style = TextStyle(fontSize = size, fontWeight = FontWeight.Black, letterSpacing = (-2).sp, textAlign = TextAlign.Center),
            color = core,
            maxLines = 1
        )
    }
}

@Composable
private fun FlipUnit(text: String, color: Color, fontSize: TextUnit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = color, fontSize = fontSize, fontWeight = FontWeight.Bold, maxLines = 1)
        Canvas(Modifier.fillMaxSize()) {
            val y = size.height / 2f
            drawLine(Color.Black.copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), 2.dp.toPx())
            drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, y + 2.dp.toPx()), Offset(size.width, y + 2.dp.toPx()), 1.dp.toPx())
        }
    }
}

@Composable
private fun DottedLine(color: Color, modifier: Modifier = Modifier, width: androidx.compose.ui.unit.Dp = 190.dp) {
    Canvas(modifier.width(width).height(3.dp)) {
        val step = 7.dp.toPx()
        var x = 0f
        while (x < size.width) {
            drawCircle(color, 1.4.dp.toPx(), Offset(x, size.height / 2f))
            x += step
        }
    }
}

@Composable
private fun DotMatrixTime(hh: String, mm: String, accent: Color, compact: Boolean) {
    val patterns = mapOf(
        '0' to listOf("111", "101", "101", "101", "111"),
        '1' to listOf("010", "110", "010", "010", "111"),
        '2' to listOf("111", "001", "111", "100", "111"),
        '3' to listOf("111", "001", "111", "001", "111"),
        '4' to listOf("101", "101", "111", "001", "001"),
        '5' to listOf("111", "100", "111", "001", "111"),
        '6' to listOf("111", "100", "111", "101", "111"),
        '7' to listOf("111", "001", "001", "010", "010"),
        '8' to listOf("111", "101", "111", "101", "111"),
        '9' to listOf("111", "101", "111", "001", "111")
    )
    Canvas(
        Modifier
            .width(if (compact) 120.dp else 250.dp)
            .height(if (compact) 34.dp else 78.dp)
    ) {
        val step = minOf(size.width / 19f, size.height / 6f)
        val startX = (size.width - 18 * step) / 2f + step / 2f
        val startY = (size.height - 5 * step) / 2f + step / 2f
        var col = 0
        fun digit(c: Char) {
            val rows = patterns[c] ?: return
            rows.forEachIndexed { row, line ->
                line.forEachIndexed { index, bit ->
                    if (bit == '1') {
                        drawCircle(accent, step * 0.33f, Offset(startX + (col + index) * step, startY + row * step))
                    }
                }
            }
            col += 4
        }
        digit(hh[0]); digit(hh[1])
        listOf(1, 3).forEach { row ->
            drawCircle(accent.copy(alpha = 0.7f), step * 0.28f, Offset(startX + col * step, startY + row * step))
        }
        col += 2
        digit(mm[0]); digit(mm[1])
    }
}

/* ------------------------------- Analog --------------------------------- */

private enum class AnalogVariant { MINIMAL, GLASS, ORBIT }

@Composable
private fun AnalogFace(hour: Int, minute: Int, second: Int, accent: Color, compact: Boolean, variant: AnalogVariant) {
    val p = LocalMetro.current
    val size = if (compact) 78.dp else 210.dp
    Canvas(Modifier.size(size)) {
        val c = center
        val r = this.size.minDimension / 2f
        if (variant == AnalogVariant.GLASS) {
            drawCircle(Color.White.copy(alpha = 0.07f), r, c)
            drawCircle(Color.White.copy(alpha = 0.22f), r, c, style = Stroke(1.dp.toPx()))
            drawCircle(accent.copy(alpha = 0.18f), r * 0.72f, c, style = Stroke(1.dp.toPx()))
        }
        if (variant == AnalogVariant.ORBIT) {
            drawCircle(Color.White.copy(alpha = 0.10f), r * 0.9f, c, style = Stroke(1.dp.toPx()))
            drawCircle(accent.copy(alpha = 0.18f), r * 0.7f, c, style = Stroke(1.dp.toPx()))
        }
        val ticks = if (variant == AnalogVariant.MINIMAL) 12 else 60
        for (i in 0 until ticks) {
            val angle = Math.toRadians((i * 360.0 / ticks) - 90.0)
            val major = variant == AnalogVariant.MINIMAL || i % 5 == 0
            val outer = r * 0.94f
            val inner = if (major) r * 0.84f else r * 0.90f
            val start = Offset(c.x + (inner * cos(angle)).toFloat(), c.y + (inner * sin(angle)).toFloat())
            val end = Offset(c.x + (outer * cos(angle)).toFloat(), c.y + (outer * sin(angle)).toFloat())
            drawLine(
                color = if (major) p.text.copy(alpha = 0.85f) else p.muted.copy(alpha = 0.5f),
                start = start,
                end = end,
                strokeWidth = if (major) 2.dp.toPx() else 1.dp.toPx(),
                cap = StrokeCap.Round
            )
        }
        fun hand(angle: Float, length: Float, width: Float, color: Color) {
            rotate(degrees = angle, pivot = c) {
                drawLine(
                    color = color,
                    start = c,
                    end = Offset(c.x, c.y - r * length),
                    strokeWidth = width,
                    cap = StrokeCap.Round
                )
            }
        }
        hand((hour % 12 + minute / 60f) * 30f, 0.50f, if (compact) 3.dp.toPx() else 7.dp.toPx(), p.text)
        hand((minute + second / 60f) * 6f, 0.72f, if (compact) 2.dp.toPx() else 5.dp.toPx(), p.text)
        hand(second * 6f, 0.82f, if (compact) 1.dp.toPx() else 2.dp.toPx(), accent)
        drawCircle(accent, if (compact) 3.dp.toPx() else 6.dp.toPx(), c)
        if (variant == AnalogVariant.ORBIT) {
            val angle = Math.toRadians(second * 6.0 - 90.0)
            val orbit = Offset(c.x + (r * 0.78f * cos(angle)).toFloat(), c.y + (r * 0.78f * sin(angle)).toFloat())
            drawCircle(accent, if (compact) 4.dp.toPx() else 7.dp.toPx(), orbit)
            drawCircle(accent.copy(alpha = 0.25f), if (compact) 7.dp.toPx() else 12.dp.toPx(), orbit)
        }
    }
}
