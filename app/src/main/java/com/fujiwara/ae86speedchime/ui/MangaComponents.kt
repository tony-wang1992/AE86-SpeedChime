package com.fujiwara.ae86speedchime.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

object MangaTheme {
    val InkBlack = Color(0xFF0D0D0F)
    val PanelDark = Color(0xFF1A1A1F)
    val PaperWhite = Color(0xFFF5F5F0)
    val TruenoRed = Color(0xFFE61F2B)
    val AmberGlow = Color(0xFFFFC214)
    val DimGray = Color(0xFF8C8C94)
    val ActiveGreen = Color(0xFF22C55E)
}

@Composable
fun MangaSpeedLines(
    intensity: Float,
    isDanger: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width * 0.5f, size.height * 0.44f)
        val maxRadius = hypot(size.width, size.height) * 0.72f
        val lineCount = 48
        val innerRadius = max(110f * density, (210f - intensity * 85f) * density)

        for (i in 0 until lineCount) {
            val angle = (i.toDouble() / lineCount.toDouble()) * 2.0 * PI
            val jitter = ((i * 17) % 11) * 6f * density
            val rStart = innerRadius + jitter

            val start = Offset(
                x = center.x + (cos(angle) * rStart).toFloat(),
                y = center.y + (sin(angle) * rStart).toFloat()
            )
            val end = Offset(
                x = center.x + (cos(angle) * maxRadius).toFloat(),
                y = center.y + (sin(angle) * maxRadius).toFloat()
            )

            val baseAlpha = (0.07f + intensity * 0.24f).coerceIn(0.05f, 0.55f)
            val color = if (isDanger) {
                MangaTheme.TruenoRed.copy(alpha = (baseAlpha + 0.12f).coerceAtMost(0.65f))
            } else {
                MangaTheme.PaperWhite.copy(alpha = baseAlpha)
            }
            val strokeWidth = if (i % 3 == 0) 2.2f * density else 1.0f * density
            drawLine(
                color = color,
                start = start,
                end = end,
                strokeWidth = strokeWidth
            )
        }
    }
}

@Composable
fun MangaPanel(
    modifier: Modifier = Modifier,
    borderColor: Color = MangaTheme.PaperWhite,
    fillColor: Color = MangaTheme.PanelDark,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .background(Color.Black)
        )
        Box(
            modifier = Modifier
                .background(fillColor)
                .border(width = 2.5.dp, color = borderColor),
            content = content
        )
    }
}

@Composable
fun AE86SpeedGauge(
    speedKmh: Double,
    thresholdKmh: Double,
    isOverspeed: Boolean,
    chimePulse: Boolean,
    modifier: Modifier = Modifier
) {
    val maxGaugeSpeed = 200.0
    val totalSegments = 36
    val bannerScale by animateFloatAsState(
        targetValue = if (chimePulse) 1.12f else 1.0f,
        animationSpec = tween(durationMillis = 140),
        label = "chime_banner_scale"
    )

    Box(
        modifier = modifier.size(width = 300.dp, height = 285.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = 122.dp.toPx()

            for (index in 0 until totalSegments) {
                val fraction = index.toDouble() / (totalSegments - 1).toDouble()
                val segmentSpeed = fraction * maxGaugeSpeed
                val isLit = speedKmh >= segmentSpeed && speedKmh > 0.5
                val isRedZone = segmentSpeed >= thresholdKmh
                val angleDeg = (-215.0 + fraction * 250.0).toFloat()

                val color = when {
                    !isLit -> if (isRedZone) {
                        MangaTheme.TruenoRed.copy(alpha = 0.22f)
                    } else {
                        Color.White.copy(alpha = 0.14f)
                    }
                    isRedZone -> if (chimePulse) MangaTheme.AmberGlow else MangaTheme.TruenoRed
                    else -> MangaTheme.PaperWhite
                }

                val segWidth = (if (isRedZone) 6.dp else 5.dp).toPx()
                val segHeight = (if (isLit) 23.dp else 15.dp).toPx()

                rotate(degrees = angleDeg + 90f, pivot = center) {
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(
                            x = center.x - segWidth / 2f,
                            y = center.y - radius - segHeight / 2f
                        ),
                        size = Size(segWidth, segHeight),
                        cornerRadius = CornerRadius(segWidth / 2f, segWidth / 2f)
                    )
                }
            }

            // Threshold marker triangle
            val thresholdFraction = (thresholdKmh / maxGaugeSpeed).coerceIn(0.0, 1.0)
            val thresholdAngle = (-215.0 + thresholdFraction * 250.0).toFloat()
            val markerRadius = 142.dp.toPx()
            val triHalf = 6.dp.toPx()
            val triHeight = 10.dp.toPx()

            rotate(degrees = thresholdAngle + 90f, pivot = center) {
                val path = Path().apply {
                    moveTo(center.x, center.y - markerRadius + triHeight)
                    lineTo(center.x - triHalf, center.y - markerRadius)
                    lineTo(center.x + triHalf, center.y - markerRadius)
                    close()
                }
                drawPath(path = path, color = MangaTheme.TruenoRed)
            }
        }

        // Center Digital Readout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "AE86 TRUENO",
                color = if (isOverspeed) MangaTheme.TruenoRed else MangaTheme.DimGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.5.sp
            )

            Box(contentAlignment = Alignment.Center) {
                val speedText = speedKmh.roundToInt().toString()
                Text(
                    text = speedText,
                    color = if (isOverspeed) MangaTheme.TruenoRed.copy(alpha = 0.65f) else Color.Black,
                    fontSize = 84.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.offset(x = 4.dp, y = 4.dp)
                )
                Text(
                    text = speedText,
                    color = if (isOverspeed) MangaTheme.TruenoRed else MangaTheme.PaperWhite,
                    fontSize = 84.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontFamily = FontFamily.SansSerif
                )
            }

            Text(
                text = "KM/H",
                color = if (isOverspeed) MangaTheme.AmberGlow else MangaTheme.PaperWhite.copy(alpha = 0.85f),
                fontSize = 17.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 3.sp
            )
        }

        // Overspeed Manga SFX Banner
        if (isOverspeed) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
                    .rotate(-4f)
                    .scale(bannerScale)
                    .background(MangaTheme.TruenoRed)
                    .border(2.dp, MangaTheme.PaperWhite)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = MangaTheme.PaperWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "キンコン！叮叮叮！",
                        color = MangaTheme.PaperWhite,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic
                    )
                }
            }
        }
    }
}
