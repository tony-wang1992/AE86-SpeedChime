package com.fujiwara.ae86speedchime.ui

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fujiwara.ae86speedchime.SpeedUiState
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    state: SpeedUiState,
    hasOverlayPermission: Boolean,
    isIgnoringBatteryOpt: Boolean,
    onThresholdChange: (Double) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onIntervalChange: (Double) -> Unit,
    onIslandEnabledChange: (Boolean) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onOpenAutoStart: () -> Unit,
    onOpenBatteryOpt: () -> Unit,
    onOpenHyperOSPermEditor: () -> Unit,
    onPickCustomAudio: () -> Unit,
    onPlayChimeOnce: () -> Unit,
    onResetDefaultSound: () -> Unit,
    onDismiss: () -> Unit
) {
    val presets = listOf(
        "80" to 80.0,
        "105 AE86" to 105.0,
        "120 高速" to 120.0,
        "140" to 140.0
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MangaTheme.InkBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MangaTheme.PanelDark)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AE86 调校设置",
                color = MangaTheme.PaperWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "完成",
                color = MangaTheme.AmberGlow,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier
                    .clickable { onDismiss() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 780.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // 1. Speed Threshold Section
            MangaPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = MangaTheme.PaperWhite,
                fillColor = MangaTheme.PanelDark
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "预警车速阈值",
                            color = MangaTheme.PaperWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "${state.speedThresholdKmh.roundToInt()} km/h",
                            color = MangaTheme.TruenoRed,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic
                        )
                    }

                    Slider(
                        value = state.speedThresholdKmh.toFloat(),
                        onValueChange = { onThresholdChange(it.roundToInt().toDouble()) },
                        valueRange = 30f..200f,
                        colors = SliderDefaults.colors(
                            thumbColor = MangaTheme.TruenoRed,
                            activeTrackColor = MangaTheme.TruenoRed,
                            inactiveTrackColor = MangaTheme.DimGray.copy(alpha = 0.4f)
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { (label, value) ->
                            val selected = state.speedThresholdKmh.roundToInt() == value.roundToInt()
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (selected) MangaTheme.PaperWhite else MangaTheme.InkBlack)
                                    .border(1.5.dp, MangaTheme.PaperWhite.copy(alpha = 0.6f))
                                    .clickable { onThresholdChange(value) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) MangaTheme.InkBlack else MangaTheme.PaperWhite,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }
            }

            // 2. Sound Settings Section
            MangaPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = MangaTheme.PaperWhite,
                fillColor = MangaTheme.PanelDark
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "提示音设置",
                        color = MangaTheme.PaperWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "当前音频：",
                            color = MangaTheme.DimGray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = state.customSoundName ?: "内置 AE86极速提示音声 (ae86_chime.wav)",
                            color = MangaTheme.AmberGlow,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(MangaTheme.PaperWhite)
                                .clickable { onPickCustomAudio() }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.FolderOpen,
                                    contentDescription = null,
                                    tint = MangaTheme.InkBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "导入自定义音频",
                                    color = MangaTheme.InkBlack,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .background(MangaTheme.TruenoRed)
                                .clickable { onPlayChimeOnce() }
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = MangaTheme.PaperWhite,
                                    modifier = Modifier.size(18.dp)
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
                    }

                    if (state.customSoundName != null) {
                        Text(
                            text = "恢复默认 AE86 叮叮声",
                            color = MangaTheme.DimGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable { onResetDefaultSound() }
                        )
                    }

                    HorizontalDivider(color = MangaTheme.DimGray.copy(alpha = 0.4f))

                    // Volume
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "提示音量",
                                color = MangaTheme.PaperWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${(state.chimeVolume * 100f).roundToInt()}%",
                                color = MangaTheme.AmberGlow,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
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

                    // Interval
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "叮叮间隔节奏",
                                color = MangaTheme.PaperWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = String.format(Locale.US, "%.2f 秒", state.chimeIntervalSeconds),
                                color = MangaTheme.AmberGlow,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Slider(
                            value = state.chimeIntervalSeconds.toFloat(),
                            onValueChange = {
                                val snapped = ((it * 10f).roundToInt() / 10.0)
                                onIntervalChange(snapped)
                            },
                            valueRange = 0.40f..10.00f,
                            colors = SliderDefaults.colors(
                                thumbColor = MangaTheme.AmberGlow,
                                activeTrackColor = MangaTheme.AmberGlow,
                                inactiveTrackColor = MangaTheme.DimGray.copy(alpha = 0.4f)
                            )
                        )
                    }
                }
            }

            // 3. Dynamic Island Capsule Section
            MangaPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = MangaTheme.AmberGlow,
                fillColor = MangaTheme.PanelDark
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "灵动岛悬浮胶囊（上岛）",
                                color = MangaTheme.PaperWhite,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "适配小米/华为/OPPO/vivo/车机全机型顶部挖孔胶囊，点击可展开",
                                color = MangaTheme.DimGray,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = state.islandEnabled,
                            onCheckedChange = onIslandEnabledChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MangaTheme.InkBlack,
                                checkedTrackColor = MangaTheme.AmberGlow
                            )
                        )
                    }

                    if (!hasOverlayPermission) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MangaTheme.AmberGlow)
                                .clickable { onRequestOverlayPermission() }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "前往开启「显示在其他应用上层」权限",
                                color = MangaTheme.InkBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    } else {
                        Text(
                            text = "✓ 已获得悬浮窗权限 · 开始监测后自动上岛",
                            color = MangaTheme.ActiveGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    HorizontalDivider(color = MangaTheme.DimGray.copy(alpha = 0.4f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "澎湃 X 轴马达同步振感",
                                color = MangaTheme.PaperWhite,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "超速响铃时同步触发双节拍金属电铃清脆震感",
                                color = MangaTheme.DimGray,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = state.hapticEnabled,
                            onCheckedChange = onHapticEnabledChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MangaTheme.InkBlack,
                                checkedTrackColor = MangaTheme.TruenoRed
                            )
                        )
                    }
                }
            }

            // 4. Xiaomi HyperOS Exclusive Cockpit
            MangaPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = MangaTheme.TruenoRed,
                fillColor = MangaTheme.PanelDark
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "小米澎湃OS 专属保活中心",
                            color = MangaTheme.PaperWhite,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = state.deviceOsLabel.ifBlank { "HyperOS" },
                            color = MangaTheme.AmberGlow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Text(
                        text = "已内置澎湃焦点通知协议 (miui.focus.param) 与 4×2 桌面仪表小组件；一键完成下方 3 项设置可彻底防止息屏杀后台：",
                        color = MangaTheme.DimGray,
                        fontSize = 11.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(MangaTheme.InkBlack)
                                .border(1.5.dp, MangaTheme.PaperWhite.copy(alpha = 0.7f))
                                .clickable { onOpenAutoStart() }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "1. 自启动管理",
                                color = MangaTheme.PaperWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (isIgnoringBatteryOpt) MangaTheme.InkBlack else MangaTheme.TruenoRed)
                                .border(1.5.dp, MangaTheme.PaperWhite.copy(alpha = 0.7f))
                                .clickable { onOpenBatteryOpt() }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isIgnoringBatteryOpt) "✓ 省电无限制" else "2. 省电无限制",
                                color = MangaTheme.PaperWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MangaTheme.InkBlack)
                            .border(1.5.dp, MangaTheme.AmberGlow)
                            .clickable { onOpenHyperOSPermEditor() }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "3. 澎湃权限页（开启“后台弹出界面”与“锁屏显示”）",
                            color = MangaTheme.AmberGlow,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // 5. Background Tips
            MangaPanel(
                modifier = Modifier.fillMaxWidth(),
                borderColor = MangaTheme.DimGray,
                fillColor = MangaTheme.PanelDark
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "安卓后台保活说明",
                        color = MangaTheme.PaperWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "1. 监测启动后会开启常驻通知栏的前台定位服务，锁屏或切换至高德/百度地图导航时仍可持续测速。",
                        color = MangaTheme.DimGray,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "2. 建议在系统「应用管理 → 电池优化」中将本应用设为“无限制”，并在定位权限中选择“始终允许”。",
                        color = MangaTheme.DimGray,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "3. 提示音采用混音播放，不抢占音频焦点，响铃时不会打断车载音乐或导航语音播报。",
                        color = MangaTheme.DimGray,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
