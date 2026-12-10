package com.fujiwara.ae86speedchime.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

object MangaTheme {
    val InkBlack = Color(0xFF0D0D0F)
    val PanelDark = Color(0xFF1A1A1F)
    val PaperWhite = Color(0xFFF5F5F0)
    val TruenoRed = Color(0xFFE61F2B)
    val AmberGlow = Color(0xFFFFC214)
    val EngineOrange = Color(0xFFFF9F0A)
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
            drawLine(color = color, start = start, end = end, strokeWidth = strokeWidth)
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
    val maxGaugeSpeed = 180.0
    val startAngleDeg = 135.0
    val sweepAngleDeg = 270.0

    fun angleDeg(speed: Double): Float {
        val clamped = speed.coerceIn(0.0, maxGaugeSpeed)
        return (startAngleDeg + (clamped / maxGaugeSpeed) * sweepAngleDeg).toFloat()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "ae86_gauge_anim")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "smoke_phase"
    )
    val flashPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "engine_flash"
    )

    val speedAngle = angleDeg(speedKmh)
    val thresholdAngle = angleDeg(thresholdKmh)
    val engineFlashBright = isOverspeed && (flashPhase > 0.45f || chimePulse)

    Box(
        modifier = modifier.size(width = 312.dp, height = 296.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f + 8.dp.toPx())
            val dialRadius = min(size.width, size.height) * 0.365f
            val rimOuterRadius = dialRadius + 13.dp.toPx()

            // 1. Short tire skid mark + compact 3-circle white drift smoke behind kicked-out tail
            val smokeDensity = max(0.35f, min(1.0f, (speedKmh / 120.0).toFloat() + 0.30f))
            val skidR = rimOuterRadius + 8.dp.toPx()
            drawArc(
                color = Color.Black.copy(alpha = 0.42f * smokeDensity),
                startAngle = speedAngle - 30f,
                sweepAngle = 18f,
                useCenter = false,
                topLeft = Offset(center.x - skidR, center.y - skidR),
                size = Size(skidR * 2f, skidR * 2f),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )

            val puffCount = 3
            for (i in 0 until puffCount) {
                val p = (animPhase + i.toFloat() / puffCount.toFloat()) % 1f
                val trailDeg = speedAngle - 14f - p * 22f
                val trailRad = trailDeg * PI / 180.0
                val wobble = sin((animPhase * 2.0 * PI) + i * 2.1).toFloat() * 2.5f * density
                val smokeR = rimOuterRadius + (13f + p * 6.5f) * density + wobble
                val puffCenter = Offset(
                    x = center.x + (cos(trailRad) * smokeR).toFloat(),
                    y = center.y + (sin(trailRad) * smokeR).toFloat()
                )
                val puffRadius = (6.5f + p * (7.5f * smokeDensity)) * density
                val alpha = ((1f - p * 0.78f) * (0.68f + smokeDensity * 0.25f)).coerceIn(0f, 0.94f)

                drawCircle(
                    color = MangaTheme.PaperWhite.copy(alpha = alpha),
                    radius = puffRadius,
                    center = puffCenter
                )
                drawCircle(
                    color = Color.Black.copy(alpha = alpha * 0.32f),
                    radius = puffRadius,
                    center = puffCenter,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // 2. Metallic-manga outer bezel ring & dial background
            drawCircle(color = Color(0xFF28282E), radius = rimOuterRadius, center = center)
            drawCircle(
                color = MangaTheme.PaperWhite.copy(alpha = 0.78f),
                radius = rimOuterRadius,
                center = center,
                style = Stroke(width = 2.2.dp.toPx())
            )
            drawCircle(color = Color(0xFF121216), radius = dialRadius, center = center)
            drawCircle(
                color = MangaTheme.PaperWhite,
                radius = dialRadius,
                center = center,
                style = Stroke(width = 2.4.dp.toPx())
            )

            // 3. Red overspeed glow arc (threshold -> 180)
            val arcInset = 11.dp.toPx()
            val arcRadius = dialRadius - arcInset
            drawArc(
                color = MangaTheme.TruenoRed.copy(alpha = if (isOverspeed) 0.46f else 0.28f),
                startAngle = thresholdAngle,
                sweepAngle = (startAngleDeg + sweepAngleDeg).toFloat() - thresholdAngle,
                useCenter = false,
                topLeft = Offset(center.x - arcRadius, center.y - arcRadius),
                size = Size(arcRadius * 2f, arcRadius * 2f),
                style = Stroke(width = 19.dp.toPx())
            )

            // 4. Radial tick marks (0..180 every 2 km/h) & bold italic labels
            val labelPaint = Paint().apply {
                isAntiAlias = true
                color = android.graphics.Color.parseColor("#F5F5F0")
                textSize = 12.5.sp.toPx()
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
            }

            for (step in 0..180 step 2) {
                val aDeg = angleDeg(step.toDouble())
                val aRad = aDeg * PI / 180.0
                val isMajor = (step % 20 == 0)
                val isMid = (step % 10 == 0) && !isMajor
                val isRed = step.toDouble() >= thresholdKmh

                val rOuter = dialRadius - 4.dp.toPx()
                val rInner = dialRadius - (if (isMajor) 17.dp else if (isMid) 12.dp else 8.dp).toPx()
                val start = Offset(
                    center.x + (cos(aRad) * rInner).toFloat(),
                    center.y + (sin(aRad) * rInner).toFloat()
                )
                val end = Offset(
                    center.x + (cos(aRad) * rOuter).toFloat(),
                    center.y + (sin(aRad) * rOuter).toFloat()
                )
                val tickColor = when {
                    isRed -> MangaTheme.TruenoRed
                    isMajor -> MangaTheme.PaperWhite
                    else -> MangaTheme.PaperWhite.copy(alpha = 0.65f)
                }
                drawLine(
                    color = tickColor,
                    start = start,
                    end = end,
                    strokeWidth = (if (isMajor) 2.5.dp else if (isMid) 1.5.dp else 1.0.dp).toPx()
                )

                if (isMajor) {
                    val labelR = dialRadius - 30.dp.toPx()
                    val lx = center.x + (cos(aRad) * labelR).toFloat()
                    val ly = center.y + (sin(aRad) * labelR).toFloat() + 4.dp.toPx()
                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText(step.toString(), lx, ly, labelPaint)
                    }
                }
            }

            // 5. Sound wave arcs ((  0  )) on left and right of center digits
            val waveBaseColor = if (isOverspeed) {
                if (chimePulse) MangaTheme.AmberGlow else MangaTheme.TruenoRed
            } else {
                MangaTheme.PaperWhite
            }
            val waveCenter = Offset(center.x, center.y + 8.dp.toPx())
            for (ring in 0 until 3) {
                val rWave = (36 + ring * 9).dp.toPx()
                val alpha = if (isOverspeed) (0.95f - ring * 0.22f) else (0.34f - ring * 0.08f)
                val topLeft = Offset(waveCenter.x - rWave, waveCenter.y - rWave)
                val arcSize = Size(rWave * 2f, rWave * 2f)
                val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round)
                drawArc(waveBaseColor.copy(alpha = alpha), 145f, 70f, false, topLeft, arcSize, style = stroke)
                drawArc(waveBaseColor.copy(alpha = alpha), -35f, 70f, false, topLeft, arcSize, style = stroke)
            }

            // 6. Sharp white manga speedometer needle
            val speedRad = speedAngle * PI / 180.0
            val needleLen = dialRadius - 10.dp.toPx()
            val tip = Offset(
                center.x + (cos(speedRad) * needleLen).toFloat(),
                center.y + (sin(speedRad) * needleLen).toFloat()
            )
            val perpRad = speedRad + PI / 2.0
            val baseHalf = 4.8.dp.toPx()
            val b1 = Offset(
                center.x + (cos(perpRad) * baseHalf).toFloat(),
                center.y + (sin(perpRad) * baseHalf).toFloat()
            )
            val b2 = Offset(
                center.x - (cos(perpRad) * baseHalf).toFloat(),
                center.y - (sin(perpRad) * baseHalf).toFloat()
            )
            val needlePath = Path().apply {
                moveTo(b1.x, b1.y)
                lineTo(tip.x, tip.y)
                lineTo(b2.x, b2.y)
                close()
            }
            drawPath(
                path = needlePath,
                color = if (isOverspeed && chimePulse) MangaTheme.AmberGlow else MangaTheme.PaperWhite
            )
            drawPath(path = needlePath, color = Color.Black, style = Stroke(width = 1.4.dp.toPx()))

            // 7. Orbiting AE86 Trueno car in Initial D drift posture (nose tucked in, tail kicked out)
            val carOrbitR = dialRadius + 24.dp.toPx()
            val carCenter = Offset(
                center.x + (cos(speedRad) * carOrbitR).toFloat(),
                center.y + (sin(speedRad) * carOrbitR).toFloat()
            )
            val driftIntensity = (speedKmh / 140.0).toFloat().coerceIn(0f, 1f)
            val driftJitter = sin(animPhase * 2.0 * PI * 3.0).toFloat() * (if (isOverspeed) 2.2f else 0.8f)
            val driftSlipAngle = 22f + driftIntensity * 12f + driftJitter
            drawOrbitingAE86Car(
                carCenter = carCenter,
                rotationDeg = speedAngle + 90f + driftSlipAngle,
                isOverspeed = isOverspeed
            )
        }

        // 8. Center Check Engine Light + Big Italic Digital Readout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.offset(y = 4.dp)
        ) {
            CheckEngineLightIcon(
                isLit = isOverspeed,
                isFlashBright = engineFlashBright,
                modifier = Modifier.padding(bottom = 2.dp)
            )

            Box(contentAlignment = Alignment.Center) {
                val speedText = speedKmh.roundToInt().toString()
                Text(
                    text = speedText,
                    color = Color.Black,
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    modifier = Modifier.offset(x = 3.dp, y = 3.dp)
                )
                Text(
                    text = speedText,
                    color = if (isOverspeed) MangaTheme.TruenoRed else MangaTheme.PaperWhite,
                    fontSize = 62.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                )
            }

            Text(
                text = "KM/H",
                color = if (isOverspeed) MangaTheme.AmberGlow else MangaTheme.PaperWhite,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
private fun CheckEngineLightIcon(
    isLit: Boolean,
    isFlashBright: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(width = 42.dp, height = 28.dp)) {
        val w = size.width
        val h = size.height
        val color = when {
            !isLit -> MangaTheme.DimGray.copy(alpha = 0.24f)
            isFlashBright -> MangaTheme.AmberGlow
            else -> MangaTheme.EngineOrange
        }

        val enginePath = Path().apply {
            moveTo(w * 0.24f, h * 0.32f)
            lineTo(w * 0.68f, h * 0.32f)
            lineTo(w * 0.75f, h * 0.44f)
            lineTo(w * 0.86f, h * 0.44f)
            lineTo(w * 0.90f, h * 0.50f)
            lineTo(w * 0.90f, h * 0.74f)
            lineTo(w * 0.86f, h * 0.80f)
            lineTo(w * 0.74f, h * 0.80f)
            lineTo(w * 0.68f, h * 0.88f)
            lineTo(w * 0.32f, h * 0.88f)
            lineTo(w * 0.24f, h * 0.76f)
            close()
        }

        if (isLit) {
            drawCircle(
                color = MangaTheme.EngineOrange.copy(alpha = if (isFlashBright) 0.35f else 0.14f),
                radius = w * 0.52f,
                center = Offset(w * 0.52f, h * 0.56f)
            )
            drawPath(enginePath, color = color.copy(alpha = if (isFlashBright) 0.35f else 0.16f))
        }

        val stroke = Stroke(width = 2.3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(enginePath, color = color, style = stroke)
        // Top cap & neck
        drawLine(color, Offset(w * 0.34f, h * 0.16f), Offset(w * 0.62f, h * 0.16f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.48f, h * 0.16f), Offset(w * 0.48f, h * 0.32f), stroke.width, StrokeCap.Round)
        // Left intake pipe
        drawLine(color, Offset(w * 0.12f, h * 0.40f), Offset(w * 0.12f, h * 0.72f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.12f, h * 0.56f), Offset(w * 0.24f, h * 0.56f), stroke.width, StrokeCap.Round)
    }
}

private fun DrawScope.drawOrbitingAE86Car(
    carCenter: Offset,
    rotationDeg: Float,
    isOverspeed: Boolean
) {
    val l = 58.dp.toPx()
    val b = l * 0.48f

    fun makePoly(pts: List<Pair<Float, Float>>): Path {
        return Path().apply {
            moveTo(pts[0].first, pts[0].second)
            for (k in 1 until pts.size) {
                lineTo(pts[k].first, pts[k].second)
            }
            close()
        }
    }

    rotate(degrees = rotationDeg, pivot = carCenter) {
        translate(left = carCenter.x, top = carCenter.y) {
            // 1. Headlight beams (+X forward)
            val beamLen = l * (if (isOverspeed) 0.78f else 0.46f)
            for (side in listOf(-1f, 1f)) {
                val hy = side * b * 0.28f
                val beam = makePoly(
                    listOf(
                        l * 0.48f to (hy - b * 0.09f),
                        (l * 0.48f + beamLen) to (hy - b * 0.23f),
                        (l * 0.48f + beamLen) to (hy + b * 0.23f),
                        l * 0.48f to (hy + b * 0.09f)
                    )
                )
                drawPath(beam, color = MangaTheme.AmberGlow.copy(alpha = if (isOverspeed) 0.36f else 0.18f))
            }

            // 2. 4 Wheels (front counter-steered)
            val wLen = l * 0.20f
            val wWid = b * 0.14f
            val wheels = listOf(
                Triple(-l * 0.30f, -b * 0.47f, 0f),
                Triple(-l * 0.30f,  b * 0.47f, 0f),
                Triple( l * 0.28f, -b * 0.47f, -0.35f),
                Triple( l * 0.28f,  b * 0.47f, -0.35f)
            )
            for ((wx, wy, steer) in wheels) {
                val c = cos(steer.toDouble()).toFloat()
                val s = sin(steer.toDouble()).toFloat()
                val corners = listOf(
                    -wLen / 2f to -wWid / 2f,
                    wLen / 2f to -wWid / 2f,
                    wLen / 2f to wWid / 2f,
                    -wLen / 2f to wWid / 2f
                ).map { (x0, y0) -> (wx + x0 * c - y0 * s) to (wy + x0 * s + y0 * c) }
                val wp = makePoly(corners)
                drawPath(wp, color = Color(0xFF1A1A1E))
                drawPath(wp, color = Color(0xFF7A7A84), style = Stroke(width = 0.8.dp.toPx()))
            }

            // 3. Main Panda White Hatchback Chassis
            val body = makePoly(
                listOf(
                    -l * 0.48f to -b * 0.42f, -l * 0.44f to -b * 0.47f, l * 0.40f to -b * 0.47f, l * 0.49f to -b * 0.38f,
                    l * 0.50f to 0f,
                    l * 0.49f to b * 0.38f, l * 0.40f to b * 0.47f, -l * 0.44f to b * 0.47f, -l * 0.48f to b * 0.42f
                )
            )
            drawPath(body, color = MangaTheme.PaperWhite)
            drawPath(body, color = Color.Black, style = Stroke(width = 1.6.dp.toPx()))

            // 4. Black front & rear bumpers + side trim
            val frontBumper = makePoly(
                listOf(
                    l * 0.42f to -b * 0.44f, l * 0.49f to -b * 0.37f, l * 0.50f to 0f,
                    l * 0.49f to b * 0.37f, l * 0.42f to b * 0.44f
                )
            )
            drawPath(frontBumper, color = Color(0xFF1C1C20))
            val rearBumper = makePoly(
                listOf(
                    -l * 0.48f to -b * 0.41f, -l * 0.42f to -b * 0.45f,
                    -l * 0.42f to b * 0.45f, -l * 0.48f to b * 0.41f
                )
            )
            drawPath(rearBumper, color = Color(0xFF1C1C20))
            for (side in listOf(-1f, 1f)) {
                val trim = makePoly(
                    listOf(
                        -l * 0.38f to side * b * 0.41f, l * 0.36f to side * b * 0.41f,
                        l * 0.36f to side * b * 0.46f, -l * 0.38f to side * b * 0.46f
                    )
                )
                drawPath(trim, color = Color(0xFF202026))
            }

            // 5. Hood panel
            val hood = makePoly(
                listOf(
                    l * 0.16f to -b * 0.34f, l * 0.41f to -b * 0.31f,
                    l * 0.41f to b * 0.31f, l * 0.16f to b * 0.34f
                )
            )
            drawPath(hood, color = Color(0xFFE8E8E2))
            drawPath(hood, color = Color(0xFF383840), style = Stroke(width = 0.8.dp.toPx()))

            // 6. Pop-up yellow headlights
            for (side in listOf(-1f, 1f)) {
                val hy = side * b * 0.27f
                val hl = makePoly(
                    listOf(
                        l * 0.36f to (hy - b * 0.10f), l * 0.45f to (hy - b * 0.10f),
                        l * 0.45f to (hy + b * 0.10f), l * 0.36f to (hy + b * 0.10f)
                    )
                )
                drawPath(hl, color = MangaTheme.AmberGlow)
                drawPath(hl, color = Color.Black, style = Stroke(width = 0.8.dp.toPx()))
            }

            // 7. Front windshield + white roof + rear hatchback glass
            val fWin = makePoly(
                listOf(
                    l * 0.02f to -b * 0.35f, l * 0.17f to -b * 0.32f,
                    l * 0.17f to b * 0.32f, l * 0.02f to b * 0.35f
                )
            )
            drawPath(fWin, color = Color(0xFF20242E))
            drawPath(fWin, color = Color.Black, style = Stroke(width = 0.9.dp.toPx()))

            val roof = makePoly(
                listOf(
                    -l * 0.19f to -b * 0.33f, l * 0.02f to -b * 0.33f,
                    l * 0.02f to b * 0.33f, -l * 0.19f to b * 0.33f
                )
            )
            drawPath(roof, color = MangaTheme.PaperWhite)
            drawPath(roof, color = Color(0xFF2E2E36), style = Stroke(width = 0.8.dp.toPx()))

            val rWin = makePoly(
                listOf(
                    -l * 0.40f to -b * 0.33f, -l * 0.19f to -b * 0.33f,
                    -l * 0.19f to b * 0.33f, -l * 0.40f to b * 0.33f
                )
            )
            drawPath(rWin, color = Color(0xFF1C202A))
            drawPath(rWin, color = Color.Black, style = Stroke(width = 0.9.dp.toPx()))

            // 8. Red rear taillights
            val tlColor = if (isOverspeed) Color(0xFFFF2832) else MangaTheme.TruenoRed
            for (side in listOf(-1f, 1f)) {
                val ty = side * b * 0.25f
                val tl = makePoly(
                    listOf(
                        -l * 0.48f to (ty - b * 0.11f), -l * 0.44f to (ty - b * 0.11f),
                        -l * 0.44f to (ty + b * 0.11f), -l * 0.48f to (ty + b * 0.11f)
                    )
                )
                drawPath(tl, color = tlColor)
            }
        }
    }
}
