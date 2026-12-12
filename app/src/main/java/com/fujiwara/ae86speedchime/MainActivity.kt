package com.fujiwara.ae86speedchime

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fujiwara.ae86speedchime.ui.CarLandscapeScreen
import com.fujiwara.ae86speedchime.ui.MainScreen
import com.fujiwara.ae86speedchime.ui.ProvideAdaptiveCarDensity
import com.fujiwara.ae86speedchime.ui.SettingsScreen

class MainActivity : ComponentActivity() {

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val fineGranted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted) {
            SpeedMonitorService.start(this)
        } else {
            SpeedMonitorRepository.setErrorMessage("定位权限未开启，请允许精确定位以监测实时车速。")
        }
    }

    private val audioPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            SpeedMonitorRepository.importCustomSound(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SpeedMonitorRepository.init(this)

        setContent {
            val uiState by SpeedMonitorRepository.uiState.collectAsStateWithLifecycle()
            var showSettings by remember { mutableStateOf(false) }

            LaunchedEffect(uiState.isMonitoring) {
                if (uiState.isMonitoring) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
            val useCarAdaptiveLayout = BuildConfig.IS_CAR_HEADUNIT || isLandscape

            if (useCarAdaptiveLayout) {
                ProvideAdaptiveCarDensity {
                    if (showSettings) {
                        SettingsScreen(
                            state = uiState,
                            hasOverlayPermission = Settings.canDrawOverlays(this),
                            isIgnoringBatteryOpt = HyperOSHelper.isIgnoringBatteryOptimizations(this),
                            onThresholdChange = { SpeedMonitorRepository.setSpeedThreshold(it) },
                            onVolumeChange = { SpeedMonitorRepository.setChimeVolume(it) },
                            onIntervalChange = { SpeedMonitorRepository.setChimeInterval(it) },
                            onIslandEnabledChange = { enabled ->
                                SpeedMonitorRepository.setIslandEnabled(enabled)
                                if (enabled && !Settings.canDrawOverlays(this)) {
                                    HyperOSHelper.openOverlayPermissionSettings(this)
                                }
                            },
                            onHapticEnabledChange = { SpeedMonitorRepository.setHapticEnabled(it) },
                            onRequestOverlayPermission = { HyperOSHelper.openOverlayPermissionSettings(this) },
                            onOpenAutoStart = { HyperOSHelper.openAutoStartSettings(this) },
                            onOpenBatteryOpt = { HyperOSHelper.openBatteryOptimizationSettings(this) },
                            onOpenHyperOSPermEditor = { HyperOSHelper.openHyperOSPermissionEditor(this) },
                            onPickCustomAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                            onPlayChimeOnce = { SpeedMonitorRepository.playChimeOnce() },
                            onResetDefaultSound = { SpeedMonitorRepository.resetToDefaultSound() },
                            onDismiss = { showSettings = false }
                        )
                    } else {
                        CarLandscapeScreen(
                            state = uiState,
                            onToggleMonitoring = { handleToggleMonitoring(uiState.isMonitoring) },
                            onPlayChimeOnce = { SpeedMonitorRepository.playChimeOnce() },
                            onToggleDemoMode = { SpeedMonitorRepository.toggleDemoMode() },
                            onDemoSpeedChange = { SpeedMonitorRepository.setDemoSpeed(it) },
                            onResetMaxSpeed = { SpeedMonitorRepository.resetMaxSpeed() },
                            onSelectChannel = { SpeedMonitorRepository.setAudioChannel(it) },
                            onVolumeChange = { SpeedMonitorRepository.setChimeVolume(it) },
                            onAdjustStreamVolume = { SpeedMonitorRepository.adjustSystemChannelVolume(it) },
                            onToggleDuckAudio = { SpeedMonitorRepository.setDuckBackgroundAudio(it) },
                            onOpenSettings = { showSettings = true }
                        )
                    }
                }
            } else if (showSettings) {
                SettingsScreen(
                    state = uiState,
                    hasOverlayPermission = Settings.canDrawOverlays(this),
                    isIgnoringBatteryOpt = HyperOSHelper.isIgnoringBatteryOptimizations(this),
                    onThresholdChange = { SpeedMonitorRepository.setSpeedThreshold(it) },
                    onVolumeChange = { SpeedMonitorRepository.setChimeVolume(it) },
                    onIntervalChange = { SpeedMonitorRepository.setChimeInterval(it) },
                    onIslandEnabledChange = { enabled ->
                        SpeedMonitorRepository.setIslandEnabled(enabled)
                        if (enabled && !Settings.canDrawOverlays(this)) {
                            HyperOSHelper.openOverlayPermissionSettings(this)
                        }
                    },
                    onHapticEnabledChange = { SpeedMonitorRepository.setHapticEnabled(it) },
                    onRequestOverlayPermission = { HyperOSHelper.openOverlayPermissionSettings(this) },
                    onOpenAutoStart = { HyperOSHelper.openAutoStartSettings(this) },
                    onOpenBatteryOpt = { HyperOSHelper.openBatteryOptimizationSettings(this) },
                    onOpenHyperOSPermEditor = { HyperOSHelper.openHyperOSPermissionEditor(this) },
                    onPickCustomAudio = { audioPickerLauncher.launch(arrayOf("audio/*")) },
                    onPlayChimeOnce = { SpeedMonitorRepository.playChimeOnce() },
                    onResetDefaultSound = { SpeedMonitorRepository.resetToDefaultSound() },
                    onDismiss = { showSettings = false }
                )
            } else {
                MainScreen(
                    state = uiState,
                    onToggleMonitoring = { handleToggleMonitoring(uiState.isMonitoring) },
                    onPlayChimeOnce = { SpeedMonitorRepository.playChimeOnce() },
                    onToggleDemoMode = { SpeedMonitorRepository.toggleDemoMode() },
                    onDemoSpeedChange = { SpeedMonitorRepository.setDemoSpeed(it) },
                    onResetMaxSpeed = { SpeedMonitorRepository.resetMaxSpeed() },
                    onOpenSettings = { showSettings = true }
                )
            }
        }
    }

    private fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }

    private fun handleToggleMonitoring(currentlyMonitoring: Boolean) {
        if (currentlyMonitoring) {
            SpeedMonitorService.stop(this)
            return
        }

        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.ACCESS_FINE_LOCATION)
            needed.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        if (needed.isEmpty()) {
            SpeedMonitorService.start(this)
        } else {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }
}
