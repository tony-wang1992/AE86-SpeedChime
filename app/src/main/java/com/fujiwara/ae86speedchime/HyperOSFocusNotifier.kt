package com.fujiwara.ae86speedchime

import android.os.Bundle
import org.json.JSONObject
import kotlin.math.roundToInt

/**
 * Builds Xiaomi HyperOS Focus Notification (焦点通知 / 澎湃超级岛 / 息屏AOD) metadata bundle
 * alongside Android 15/16 Live Updates extras.
 */
object HyperOSFocusNotifier {

    fun buildFocusExtras(state: SpeedUiState, carAudioConnected: Boolean): Bundle {
        val speedInt = state.displayedSpeedKmh.roundToInt()
        val thresholdInt = state.speedThresholdKmh.roundToInt()
        val progress = ((state.displayedSpeedKmh / 200.0) * 100.0).roundToInt().coerceIn(0, 100)

        val tickerText = if (state.isOverspeed) {
            "🔔 AE86 $speedInt km/h 超速!"
        } else {
            "AE86 $speedInt km/h"
        }

        val mainTitle = if (state.isOverspeed) {
            "キンコン！$speedInt KM/H"
        } else {
            "$speedInt KM/H"
        }

        val subContent = buildString {
            append("预警 $thresholdInt km/h")
            if (carAudioConnected) {
                append(" · 澎湃智联车载")
            } else {
                append(" · 后台 GPS 监测")
            }
        }

        val accentHex = if (state.isOverspeed) "#E61F2B" else "#FFC214"

        val baseInfo = JSONObject().apply {
            put("type", 1)
            put("title", mainTitle)
            put("content", subContent)
            put("colorTitle", if (state.isOverspeed) "#E61F2B" else "#F5F5F0")
            put("colorContent", "#B0B0B8")
        }

        val progressInfo = JSONObject().apply {
            put("progress", progress)
            put("colorProgress", accentHex)
            put("colorProgressEnd", "#E61F2B")
            put("isCCW", false)
        }

        val paramV2 = JSONObject().apply {
            put("protocol", 1)
            put("ticker", tickerText)
            put("enableFloat", state.isOverspeed)
            put("updatable", true)
            put("timeout", 0)
            put("aodTitle", "AE86 $speedInt KM/H")
            put("baseInfo", baseInfo)
            put("progressInfo", progressInfo)
        }

        val rootJson = JSONObject().apply {
            put("param_v2", paramV2)
        }

        return Bundle().apply {
            // Xiaomi HyperOS Focus Notification & Super Island protocol
            putString("miui.focus.param", rootJson.toString())
            putBoolean("miui.showAtTail", false)
            // Android 15/16 Live Updates capsule protocol
            putBoolean("android.requestPromotedOngoing", true)
            putString("android.shortCriticalText", "$speedInt km/h")
        }
    }
}
