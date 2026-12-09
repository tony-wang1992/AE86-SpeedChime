package com.fujiwara.ae86speedchime

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings

data class HyperOSDeviceInfo(
    val isXiaomiDevice: Boolean,
    val isHyperOS: Boolean,
    val osVersionLabel: String
)

object HyperOSHelper {

    fun detectDevice(): HyperOSDeviceInfo {
        val brand = "${Build.MANUFACTURER} ${Build.BRAND}".lowercase()
        val isXiaomi = brand.contains("xiaomi") || brand.contains("redmi") || brand.contains("poco")
        val hyperOsName = getSystemProperty("ro.mi.os.version.name")
        val miuiName = getSystemProperty("ro.miui.ui.version.name")

        return when {
            hyperOsName.isNotBlank() -> HyperOSDeviceInfo(
                isXiaomiDevice = true,
                isHyperOS = true,
                osVersionLabel = "Xiaomi HyperOS $hyperOsName"
            )
            miuiName.isNotBlank() -> HyperOSDeviceInfo(
                isXiaomiDevice = true,
                isHyperOS = miuiName.startsWith("V816") || miuiName.startsWith("OS"),
                osVersionLabel = "Xiaomi $miuiName"
            )
            isXiaomi -> HyperOSDeviceInfo(
                isXiaomiDevice = true,
                isHyperOS = true,
                osVersionLabel = "Xiaomi HyperOS"
            )
            else -> HyperOSDeviceInfo(
                isXiaomiDevice = false,
                isHyperOS = false,
                osVersionLabel = "Android ${Build.VERSION.RELEASE}"
            )
        }
    }

    private fun getSystemProperty(key: String): String {
        return runCatching {
            val clazz = Class.forName("android.os.SystemProperties")
            val get = clazz.getMethod("get", String::class.java, String::class.java)
            (get.invoke(null, key, "") as? String).orEmpty().trim()
        }.getOrDefault("")
    }

    fun isCarAudioConnected(context: Context): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        val outputs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        return outputs.any { dev ->
            dev.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                dev.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                dev.type == AudioDeviceInfo.TYPE_USB_DEVICE ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && dev.type == AudioDeviceInfo.TYPE_BLE_HEADSET)
        }
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    /**
     * Triggers a crisp double-tap X-axis linear motor haptic matching the two-tone "Kin-Kon" chime.
     */
    fun triggerChimeHaptic(context: Context) {
        val vibrator: Vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (!vibrator.hasVibrator()) return

        runCatching {
            // Two crisp impulses separated by 290ms, mirroring the "Kin-Kon" metal bell rhythm
            val timings = longArrayOf(0L, 28L, 262L, 24L)
            val amplitudes = intArrayOf(0, 220, 0, 175)
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        }
    }

    fun openAutoStartSettings(context: Context) {
        val candidates = listOf(
            Intent().setComponent(
                ComponentName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.autostart.AutoStartManagementActivity"
                )
            ),
            Intent("miui.intent.action.OP_AUTO_START").addCategory(Intent.CATEGORY_DEFAULT)
        )
        launchFirstAvailable(context, candidates)
    }

    fun openBatteryOptimizationSettings(context: Context) {
        val candidates = listOf(
            Intent().apply {
                component = ComponentName(
                    "com.miui.powerkeeper",
                    "com.miui.powerkeeper.ui.HiddenAppsConfigActivity"
                )
                putExtra("package_name", context.packageName)
                putExtra("package_label", "AE86 极速叮叮")
            },
            Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                data = Uri.parse("package:${context.packageName}")
            },
            Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        )
        launchFirstAvailable(context, candidates)
    }

    fun openHyperOSPermissionEditor(context: Context) {
        val candidates = listOf(
            Intent("miui.intent.action.APP_PERM_EDITOR").apply {
                setClassName(
                    "com.miui.securitycenter",
                    "com.miui.permcenter.permissions.PermissionsEditorActivity"
                )
                putExtra("extra_pkgname", context.packageName)
            },
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        )
        launchFirstAvailable(context, candidates)
    }

    fun openOverlayPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    private fun launchFirstAvailable(context: Context, intents: List<Intent>) {
        for (intent in intents) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val launched = runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (launched) return
        }
        val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(fallback) }
    }
}
