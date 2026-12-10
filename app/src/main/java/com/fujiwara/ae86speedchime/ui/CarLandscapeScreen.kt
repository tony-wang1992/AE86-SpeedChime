package com.fujiwara.ae86speedchime.ui

import android.media.AudioManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fujiwara.ae86speedchime.CarAudioChannel
import com.fujiwara.ae86speedchime.SpeedUiState
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Wide-screen Landscape Cockpit UI designed for Qualcomm Snapdragon 8155 (QNX + Android 11)
 * automotive head units (fits 1920x720, 1280x720, 1920x1080, and ultra-wide displays).
 */
@Composable
fun CarLandscapeScreen(
    state: SpeedUiState,
    onToggleMonitoring: () -> Unit,
    onPlayChimeOnce: () -> Unit,
    onToggleDemoMode: () -> Unit,
    onDemoSpeedChange: (Double) -> Unit,
    onResetMaxSpeed: () -> Unit,
    onSelectChannel: (CarAudioChannel) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onAdjustStreamVolume: (Int) -> Unit,
    onToggleDuckAudio: (Boolean) -> Unit,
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

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // LEFT COCKPIT: Adaptive-scale Manga Speedometer + Top-Down Drift AE86
            MangaPanel(
                modifier = Modifier
                    .weight(0.45f)
                    .fillMaxHeight(),
                borderColor = if (state.isOverspeed) MangaTheme.TruenoRed else MangaTheme.PaperWhite,
                fillColor = MangaTheme.PanelDark.copy(alpha = 0.93f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "INITIAL D // 8155",
                            color = MangaTheme.DimGray,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "${state.audioChannel.busLabel} · ${state.audioChannel.shortLabel}",
                            color = MangaTheme.AmberGlow,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    BoxWithConstraints(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        val scaleW = (maxWidth.value / 316f).coerceIn(0.65f, 1.15f)
                        val scaleH = (maxHeight.value / 298f).coerceIn(0.65f, 1.15f)
                        val gaugeScale = min(scaleW, scaleH)
                        AE86SpeedGauge(
                            speedKmh = state.displayedSpeedKmh,
                            thresholdKmh = state.speedThresholdKmh,
                            isOverspeed = state.isOverspeed,
                            chimePulse = state.chimePulse,
                            modifier = Modifier.scale(gaugeScale)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (state.isOverspeed) MangaTheme.TruenoRed else MangaTheme.AmberGlow)
                            .border(2.dp, MangaTheme.InkBlack)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (state.isOverspeed) Icons.Default.NotificationsActive else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (state.isOverspeed) MangaTheme.PaperWhite else MangaTheme.InkBlack,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.isOverspeed) {
                                    "超速预警！キンコン！叮叮叮！"
                                } else {
                                    "车机后台就绪 · 超过${state.speedThresholdKmh.roundToInt()}km/h触发提示音"
                                },
                                color = if (state.isOverspeed) MangaTheme.PaperWhite else MangaTheme.InkBlack,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // RIGHT COCKPIT: Scrollable middle content + Pinned Bottom Controls (never clips on 1920x720!)
            Column(
                modifier = Modifier
                    .weight(0.55f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Pinned Top Fujiwara Header
                MangaPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = if (state.isOverspeed) MangaTheme.TruenoRed else MangaTheme.PaperWhite,
                    fillColor = MangaTheme.PaperWhite
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Text(
                                text = "藤原とうふ店（8155 车机版）",
                                color = MangaTheme.InkBlack,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .background(
                                            when {
                                                state.isDemoMode -> MangaTheme.AmberGlow
                                                state.isMonitoring -> MangaTheme.ActiveGreen
                                                else -> MangaTheme.DimGray
                                            },
                                            CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = when {
                                        state.isDemoMode -> "DEMO 模拟已开启 · 可切 CarPlay 测试后台响铃"
                                        state.isMonitoring -> "8155 后台 GPS 保活中 · CarPlay 混音就绪"
                                        else -> "骁龙 8155 QNX · Android 11 车机已就绪"
                                    },
                                    color = MangaTheme.InkBlack.copy(alpha = 0.8f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .background(MangaTheme.InkBlack)
                                .clickable { onOpenSettings() }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "设置",
                                    tint = MangaTheme.PaperWhite,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "调校设置",
                                    color = MangaTheme.PaperWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }

                // 2. Scrollable Middle Area (Demo Slider appears FIRST when active!)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Prominent Demo Speed Slider + Quick Jump Buttons right at the top when Demo Mode is ON!
                    if (state.isDemoMode) {
                        MangaPanel(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = MangaTheme.TruenoRed,
                            fillColor = Color(0xFF231618)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "模拟测速滑块：${state.demoSpeedKmh.roundToInt()} km/h",
                                        color = MangaTheme.AmberGlow,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(0, 80, 130, 160).forEach { preset ->
                                            val isHot = preset >= state.speedThresholdKmh.roundToInt()
                                            Box(
                                                modifier = Modifier
                                                    .background(if (isHot) MangaTheme.TruenoRed else MangaTheme.InkBlack)
                                                    .border(1.dp, MangaTheme.PaperWhite.copy(alpha = 0.7f))
                                                    .clickable { onDemoSpeedChange(preset.toDouble()) }
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = "$preset",
                                                    color = MangaTheme.PaperWhite,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Black,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                        }
                                    }
                                }
                                Slider(
                                    value = state.demoSpeedKmh.toFloat(),
                                    onValueChange = { onDemoSpeedChange(it.toDouble()) },
                                    valueRange = 0f..180f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MangaTheme.TruenoRed,
                                        activeTrackColor = MangaTheme.TruenoRed,
                                        inactiveTrackColor = MangaTheme.DimGray.copy(alpha = 0.5f)
                                    )
                                )
                            }
                        }
                    }

                    // Telemetry Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CarTelemetryCell(
                            title = "预警阈值",
                            value = state.speedThresholdKmh.roundToInt().toString(),
                            unit = "KM/H",
                            accent = MangaTheme.TruenoRed,
                            modifier = Modifier.weight(1f)
                        )
                        CarTelemetryCell(
                            title = "本次极速",
                            value = state.maxSpeedKmh.roundToInt().toString(),
                            unit = "KM/H",
                            accent = MangaTheme.AmberGlow,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onResetMaxSpeed() }
                        )
                        CarTelemetryCell(
                            title = "GPS 精度",
                            value = if (state.gpsAccuracy >= 0f) "±${state.gpsAccuracy.roundToInt()}" else "--",
                            unit = "M",
                            accent = MangaTheme.PaperWhite,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // 8155 Hardware Audio Bus & Dual-Layer Volume Panel
                    MangaPanel(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = MangaTheme.AmberGlow,
                        fillColor = MangaTheme.PanelDark
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "8155 独立声道（CarPlay 推荐导航/警示声道）",
                                    color = MangaTheme.AmberGlow,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = if (state.duckBackgroundAudio) "混音: 压低音乐" else "混音: 直接叠加",
                                    color = MangaTheme.PaperWhite,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .background(MangaTheme.InkBlack)
                                        .border(1.dp, MangaTheme.PaperWhite.copy(alpha = 0.5f))
                                        .clickable { onToggleDuckAudio(!state.duckBackgroundAudio) }
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                CarAudioChannel.entries.forEach { ch ->
                                    val selected = state.audioChannel == ch
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(if (selected) MangaTheme.PaperWhite else MangaTheme.InkBlack)
                                            .border(
                                                1.5.dp,
                                                if (selected) MangaTheme.AmberGlow else MangaTheme.PaperWhite.copy(alpha = 0.45f)
                                            )
                                            .clickable { onSelectChannel(ch) }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = ch.shortLabel,
                                                color = if (selected) MangaTheme.InkBlack else MangaTheme.PaperWhite,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Black
                                            )
                                            Text(
                                                text = ch.busLabel,
                                                color = if (selected) MangaTheme.TruenoRed else MangaTheme.DimGray,
                                                fontSize = 9.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "独立增益音量",
                                            color = MangaTheme.PaperWhite,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${(state.chimeVolume * 100f).roundToInt()}%",
                                            color = MangaTheme.AmberGlow,
                                            fontSize = 11.sp,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Black
                                        )
                                    }
                                    Slider(
                                        value = state.chimeVolume,
                                        onValueChange = { onVolumeChange(it) },
                                        valueRange = 0.10f..2.00f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = MangaTheme.AmberGlow,
                                            activeTrackColor = MangaTheme.AmberGlow,
                                            inactiveTrackColor = MangaTheme.DimGray.copy(alpha = 0.4f)
                                        )
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "声道音量 ${state.streamVolumePercent}%",
                                        color = MangaTheme.DimGray,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .background(MangaTheme.InkBlack)
                                                .border(1.5.dp, MangaTheme.PaperWhite)
                                                .clickable { onAdjustStreamVolume(AudioManager.ADJUST_LOWER) }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Remove,
                                                contentDescription = "减小声道音量",
                                                tint = MangaTheme.PaperWhite,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .background(MangaTheme.InkBlack)
                                                .border(1.5.dp, MangaTheme.PaperWhite)
                                                .clickable { onAdjustStreamVolume(AudioManager.ADJUST_RAISE) }
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "增大声道音量",
                                                tint = MangaTheme.PaperWhite,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Pinned Giant Bottom Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1.6f)
                            .height(48.dp)
                            .background(if (state.isMonitoring) MangaTheme.TruenoRed else MangaTheme.PaperWhite)
                            .border(2.5.dp, MangaTheme.PaperWhite)
                            .clickable { onToggleMonitoring() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (!state.isMonitoring) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                for (i in 0 until 7) {
                                    val y = size.height * (0.12f + i * 0.125f)
                                    drawLine(Color.Black.copy(alpha = 0.25f), Offset(0f, y), Offset(size.width * 0.18f, size.height * 0.5f), 1.2.dp.toPx())
                                    drawLine(Color.Black.copy(alpha = 0.25f), Offset(size.width, y), Offset(size.width * 0.82f, size.height * 0.5f), 1.2.dp.toPx())
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (state.isMonitoring) Icons.Default.Stop else Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (state.isMonitoring) MangaTheme.PaperWhite else MangaTheme.InkBlack,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.isMonitoring) "停止监测" else "开始监测车速",
                                color = if (state.isMonitoring) MangaTheme.PaperWhite else MangaTheme.InkBlack,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(0.75f)
                            .height(48.dp)
                            .background(MangaTheme.PanelDark)
                            .border(2.dp, MangaTheme.PaperWhite.copy(alpha = 0.8f))
                            .clickable { onPlayChimeOnce() },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VolumeUp,
                                contentDescription = null,
                                tint = MangaTheme.PaperWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "试听",
                                color = MangaTheme.PaperWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(0.95f)
                            .height(48.dp)
                            .background(if (state.isDemoMode) MangaTheme.AmberGlow else MangaTheme.PanelDark)
                            .border(2.dp, MangaTheme.AmberGlow)
                            .clickable { onToggleDemoMode() },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (state.isDemoMode) Icons.Default.Speed else Icons.Default.Tune,
                                contentDescription = null,
                                tint = if (state.isDemoMode) MangaTheme.InkBlack else MangaTheme.AmberGlow,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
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
private fun CarTelemetryCell(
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
                .padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                color = MangaTheme.DimGray,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    color = accent,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = unit,
                    color = MangaTheme.DimGray,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
        }
    }
}
