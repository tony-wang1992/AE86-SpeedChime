package com.fujiwara.ae86speedchime

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class SpeedMonitorService : Service(), LocationListener {

    companion object {
        private const val CHANNEL_ID = "ae86_speed_monitor_channel"
        private const val NOTIFICATION_ID = 8686
        const val ACTION_START = "com.fujiwara.ae86speedchime.ACTION_START"
        const val ACTION_STOP = "com.fujiwara.ae86speedchime.ACTION_STOP"

        fun start(context: Context) {
            val intent = Intent(context, SpeedMonitorService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, SpeedMonitorService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private var locationManager: LocationManager? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var islandOverlay: DynamicIslandOverlay? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate() {
        super.onCreate()
        SpeedMonitorRepository.init(this)
        createNotificationChannel()
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        islandOverlay = DynamicIslandOverlay(this) {
            stop(this)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopTracking()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            else -> {
                startForegroundInternal()
                startTracking()
            }
        }
        return START_STICKY
    }

    private fun startForegroundInternal() {
        val notification = buildNotification(SpeedMonitorRepository.uiState.value)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        serviceScope.launch {
            SpeedMonitorRepository.uiState.collectLatest { state ->
                islandOverlay?.update(state)
                AE86WidgetProvider.updateAllWidgets(this@SpeedMonitorService, state)
                if (state.isMonitoring) {
                    val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    nm.notify(NOTIFICATION_ID, buildNotification(state))
                }
            }
        }
    }

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "AE86SpeedChime::SpeedMonitor").apply {
            setReferenceCounted(false)
            acquire(8 * 60 * 60 * 1000L)
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
        wakeLock = null
    }

    private fun startTracking() {
        val fineGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted) {
            SpeedMonitorRepository.setErrorMessage("未授予定位权限，请在系统设置中允许精确定位。")
            SpeedMonitorRepository.setMonitoring(false)
            stopSelf()
            return
        }

        val lm = locationManager ?: return
        acquireWakeLock()
        runCatching {
            lm.removeUpdates(this)
            if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                lm.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    500L,
                    0f,
                    this
                )
            } else {
                SpeedMonitorRepository.setErrorMessage("请开启手机 GPS 定位开关以获取实时车速。")
            }
            SpeedMonitorRepository.setMonitoring(true)
        }.onFailure { err ->
            SpeedMonitorRepository.setErrorMessage("GPS 启动失败: ${err.localizedMessage}")
            SpeedMonitorRepository.setMonitoring(false)
        }
    }

    private fun stopTracking() {
        runCatching {
            locationManager?.removeUpdates(this)
        }
        releaseWakeLock()
        islandOverlay?.hide()
        SpeedMonitorRepository.setMonitoring(false)
    }

    override fun onLocationChanged(location: Location) {
        val speed = if (location.hasSpeed()) location.speed else -1f
        val accuracy = if (location.hasAccuracy()) location.accuracy else -1f
        SpeedMonitorRepository.onLocationSpeed(speed, accuracy)
    }

    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}

    override fun onProviderEnabled(provider: String) {
        SpeedMonitorRepository.setErrorMessage(null)
    }

    override fun onProviderDisabled(provider: String) {
        if (provider == LocationManager.GPS_PROVIDER) {
            SpeedMonitorRepository.setErrorMessage("GPS 已关闭，请重新开启定位服务。")
        }
    }

    private fun buildNotification(state: SpeedUiState): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, SpeedMonitorService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val speedInt = state.displayedSpeedKmh.roundToInt()
        val thresholdInt = state.speedThresholdKmh.roundToInt()
        val title = if (state.isOverspeed) {
            "キンコン！超速预警：$speedInt km/h"
        } else {
            "AE86极速提示音 · $speedInt km/h"
        }
        val text = "后台 GPS 监测中 · 预警阈值 $thresholdInt km/h"

        val carConnected = HyperOSHelper.isCarAudioConnected(this)
        val liveExtras = HyperOSFocusNotifier.buildFocusExtras(state, carConnected)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setColor(if (state.isOverspeed) 0xFFE61F2B.toInt() else 0xFF0D0D0F.toInt())
            .setColorized(true)
            .setContentIntent(openPending)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .addExtras(liveExtras)
            .addAction(android.R.drawable.ic_media_pause, "停止监测", stopPending)
            .build()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "AE86 后台车速监测",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "保持锁屏或切换至导航 App 时持续进行 GPS 测速与超速提示"
            setSound(null, null)
        }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    override fun onDestroy() {
        stopTracking()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
