package com.fujiwara.ae86speedchime

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import kotlin.math.roundToInt

/**
 * Xiaomi HyperOS / Android 4x2 Home Screen Manga Speedometer Widget.
 */
class AE86WidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_TOGGLE_MONITOR = "com.fujiwara.ae86speedchime.WIDGET_TOGGLE"

        fun updateAllWidgets(context: Context, state: SpeedUiState) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, AE86WidgetProvider::class.java))
            if (ids.isEmpty()) return
            val views = buildRemoteViews(context, state)
            for (id in ids) {
                mgr.updateAppWidget(id, views)
            }
        }

        private fun buildRemoteViews(context: Context, state: SpeedUiState): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_ae86_speed)
            val speedInt = state.displayedSpeedKmh.roundToInt()
            val thresholdInt = state.speedThresholdKmh.roundToInt()

            views.setTextViewText(R.id.widget_speed_value, speedInt.toString())
            views.setTextColor(
                R.id.widget_speed_value,
                if (state.isOverspeed) Color.parseColor("#E61F2B") else Color.parseColor("#F5F5F0")
            )

            val statusText = when {
                state.isOverspeed -> "🔔 キンコン！超速预警！"
                state.isMonitoring -> "澎湃后台测速中 · 预警 $thresholdInt km/h"
                else -> "待机中 · 预警 $thresholdInt km/h"
            }
            views.setTextViewText(R.id.widget_status_text, statusText)
            views.setTextColor(
                R.id.widget_status_text,
                when {
                    state.isOverspeed -> Color.parseColor("#E61F2B")
                    state.isMonitoring -> Color.parseColor("#22C55E")
                    else -> Color.parseColor("#8C8C94")
                }
            )

            views.setTextViewText(
                R.id.widget_toggle_btn,
                if (state.isMonitoring) "停止监测" else "开始测速"
            )

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                10,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openPending)

            val toggleIntent = Intent(context, AE86WidgetProvider::class.java).apply {
                action = ACTION_TOGGLE_MONITOR
            }
            val togglePending = PendingIntent.getBroadcast(
                context,
                11,
                toggleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_toggle_btn, togglePending)

            return views
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        SpeedMonitorRepository.init(context)
        val views = buildRemoteViews(context, SpeedMonitorRepository.uiState.value)
        for (id in appWidgetIds) {
            appWidgetManager.updateAppWidget(id, views)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE_MONITOR) {
            SpeedMonitorRepository.init(context)
            if (SpeedMonitorRepository.uiState.value.isMonitoring) {
                SpeedMonitorService.stop(context)
            } else {
                SpeedMonitorService.start(context)
            }
        }
    }
}
