package com.fujiwara.ae86speedchime.ui

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fujiwara.ae86speedchime.SpeedUiState
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun MainScreen(
    state: SpeedUiState,
    onToggleMonitoring: () -> Unit,
    onPlayChimeOnce: () -> Unit,
    onToggleDemoMode: () -> Unit,
    onDemoSpeedChange: (Double) -> Unit,
    onResetMaxSpeed: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val speedIntensity = (state.displayedSpeedKmh / max(1.0, state.speedThresholdKmh))
        .toFloat()
        .coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MangaTheme.InkBlack)
    ) {
        MangaSpeedLines(
            intensity = speedIntensity,
            isDanger = state.isOverspeed
        )

        if (state.isOverspeed) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .border(
                        width = 8.dp,
                        color = MangaTheme.TruenoRed.copy(
                            alpha = if (state.chimePulse) 0.95f else 0.45f
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Fujiwara Tofu Shop Manga Header
            HeaderBanner(
                state = state,
                onOpenSettings = onOpenSettings
            )

            Spacer(modifier = Modifier.height(6.dp))

            // 2. Center Gauge Panel
            MangaPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = if (state.isOverspeed) MangaTheme.TruenoRed else MangaTheme.PaperWhite,
                fillColor = MangaTheme.PanelDark.copy(alpha = 0.92f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "INITIAL D // SPEED CHIME",
                            color = MangaTheme.DimGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = state.customSoundName ?: "AE86 定制叮叮声",
                            color = MangaTheme.AmberGlow,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    AE86SpeedGauge(
                        speedKmh = state.displayedSpeedKmh,
                        thresholdKmh = state.speedThresholdKmh,
                        isOverspeed = state.isOverspeed,
                        chimePulse = state.chimePulse
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Telemetry Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TelemetryCell(
                    title = "预警车速",
                    value = state.speedThresholdKmh.roundToInt().toString(),
                    unit = "KM/H",
                    accent = MangaTheme.TruenoRed,
                    modifier = Modifier.weight(1f)
                )
                TelemetryCell(
                    title = "本次极速",
                    value = state.maxSpeedKmh.roundToInt().toString(),
                    unit = "KM/H",
                    accent = MangaTheme.AmberGlow,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onResetMaxSpeed() }
                )
                TelemetryCell(
                    title = "GPS 精度",
                    value = if (state.gpsAccuracy >= 0f) "±${state.gpsAccuracy.roundToInt()}" else "--",
                    unit = "M",
                    accent = MangaTheme.PaperWhite,
                    modifier = Modifier.weight(1f)
                )
            }

            // 3.5 Yellow Ready / Red Overspeed Banner (Image 2)
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (state.isOverspeed) MangaTheme.TruenoRed else MangaTheme.AmberGlow)
                    .border(2.dp, MangaTheme.InkBlack)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (state.isOverspeed) Icons.Default.NotificationsActive else Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (state.isOverspeed) MangaTheme.PaperWhite else MangaTheme.InkBlack,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (state.isOverspeed) {
                            "超速预警！キンコン！叮叮叮！"
                        } else {
                            "极速提示音已就绪 · 超过${state.speedThresholdKmh.roundToInt()}km/h触发叮叮声！"
                        },
                        color = if (state.isOverspeed) MangaTheme.PaperWhite else MangaTheme.InkBlack,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 4. Demo Slider Panel
            if (state.isDemoMode) {
                Spacer(modifier = Modifier.height(10.dp))
                MangaPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MangaTheme.AmberGlow,
                    fillColor = MangaTheme.PanelDark
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "模拟测速（室内测试用）",
                                color = MangaTheme.AmberGlow,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "${state.demoSpeedKmh.roundToInt()} km/h",
                                color = MangaTheme.PaperWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Slider(
                            value = state.demoSpeedKmh.toFloat(),
                            onValueChange = { onDemoSpeedChange(it.toDouble()) },
                            valueRange = 0f..180f,
                            colors = SliderDefaults.colors(
                                thumbColor = MangaTheme.TruenoRed,
                                activeTrackColor = MangaTheme.TruenoRed,
                                inactiveTrackColor = MangaTheme.DimGray.copy(alpha = 0.4f)
                            )
                        )
                    }
                }
            }

            // 5. Optional Error Message
            if (!state.lastErrorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = state.lastErrorMessage,
                    color = MangaTheme.AmberGlow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // 6. Bottom Controls
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(if (state.isMonitoring) MangaTheme.TruenoRed else MangaTheme.PaperWhite)
                        .border(2.5.dp, MangaTheme.PaperWhite)
                        .clickable { onToggleMonitoring() },
                    contentAlignment = Alignment.Center
                ) {
                    if (!state.isMonitoring) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            for (i in 0 until 7) {
                                val y = size.height * (0.12f + i * 0.125f)
                                drawLine(
                                    color = Color.Black.copy(alpha = 0.28f),
                                    start = Offset(0f, y),
                                    end = Offset(size.width * 0.20f, size.height * 0.5f),
                                    strokeWidth = 1.2.dp.toPx()
                                )
                                drawLine(
                                    color = Color.Black.copy(alpha = 0.28f),
                                    start = Offset(size.width, y),
                                    end = Offset(size.width * 0.80f, size.height * 0.5f),
                                    strokeWidth = 1.2.dp.toPx()
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (state.isMonitoring) Icons.Default.Stop else Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (state.isMonitoring) MangaTheme.PaperWhite else MangaTheme.InkBlack,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.isMonitoring) "停止监测（后台保活中）" else "开始监测车速",
                            color = if (state.isMonitoring) MangaTheme.PaperWhite else MangaTheme.InkBlack,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(MangaTheme.PanelDark)
                            .border(2.dp, MangaTheme.PaperWhite.copy(alpha = 0.75f))
                            .clickable { onPlayChimeOnce() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = null,
                                tint = MangaTheme.PaperWhite,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "试听提示音",
                                color = MangaTheme.PaperWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (state.isDemoMode) MangaTheme.AmberGlow else MangaTheme.PanelDark)
                            .border(2.dp, MangaTheme.AmberGlow)
                            .clickable { onToggleDemoMode() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (state.isDemoMode) Icons.Default.Speed else Icons.Default.Tune,
                                contentDescription = null,
                                tint = if (state.isDemoMode) MangaTheme.InkBlack else MangaTheme.AmberGlow,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.isDemoMode) "关闭模拟" else "模拟测速",
                                color = if (state.isDemoMode) MangaTheme.InkBlack else MangaTheme.AmberGlow,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderBanner(
    state: SpeedUiState,
    onOpenSettings: () -> Unit
) {
    val dotColor = when {
        state.isDemoMode -> MangaTheme.AmberGlow
        state.isMonitoring -> MangaTheme.ActiveGreen
        else -> MangaTheme.DimGray
    }
    val statusText = when {
        state.isDemoMode -> "DEMO 模拟 · ${state.deviceOsLabel.ifBlank { "灵动岛已就绪" }}"
        state.isMonitoring && state.isCarAudioConnected -> "澎湃智联车载 · 后台 GPS 保活中"
        state.isMonitoring -> "GPS 监测中 · 焦点通知 & 超级岛保活"
        state.deviceOsLabel.contains("HyperOS", ignoreCase = true) -> "${state.deviceOsLabel} · 点击开始监测"
        else -> "待机中 · 点击下方开始监测"
    }

    MangaPanel(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (state.isOverspeed) MangaTheme.TruenoRed else MangaTheme.PaperWhite,
        fillColor = MangaTheme.PaperWhite
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "藤原とうふ店（自家用）",
                    color = MangaTheme.InkBlack,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(dotColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = statusText,
                        color = MangaTheme.InkBlack.copy(alpha = 0.78f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Box(
                modifier = Modifier
                    .background(MangaTheme.InkBlack)
                    .clickable { onOpenSettings() }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "设置",
                        tint = MangaTheme.PaperWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "设置",
                        color = MangaTheme.PaperWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun TelemetryCell(
    title: String,
    value: String,
    unit: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    MangaPanel(
        modifier = modifier,
        borderColor = MangaTheme.PaperWhite.copy(alpha = 0.85f),
        fillColor = MangaTheme.PanelDark
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                color = MangaTheme.DimGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    color = accent,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = unit,
                    color = MangaTheme.DimGray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}
