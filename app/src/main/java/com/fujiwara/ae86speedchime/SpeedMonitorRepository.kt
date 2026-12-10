package com.fujiwara.ae86speedchime

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.max

data class SpeedUiState(
    val currentSpeedKmh: Double = 0.0,
    val maxSpeedKmh: Double = 0.0,
    val gpsAccuracy: Float = -1f,
    val isMonitoring: Boolean = false,
    val isOverspeed: Boolean = false,
    val chimePulse: Boolean = false,
    val isDemoMode: Boolean = false,
    val demoSpeedKmh: Double = 0.0,
    val speedThresholdKmh: Double = 120.0,
    val chimeIntervalSeconds: Double = 1.20,
    val chimeVolume: Float = 1.0f,
    val audioChannel: CarAudioChannel = CarAudioChannel.MEDIA,
    val duckBackgroundAudio: Boolean = false,
    val streamVolumePercent: Int = 80,
    val islandEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val isCarAudioConnected: Boolean = false,
    val deviceOsLabel: String = "",
    val customSoundName: String? = null,
    val lastErrorMessage: String? = null
) {
    val displayedSpeedKmh: Double
        get() = if (isDemoMode) demoSpeedKmh else currentSpeedKmh
}

object SpeedMonitorRepository {

    private const val PREFS_NAME = "ae86_speed_chime_prefs"
    private const val KEY_THRESHOLD = "ae86_speed_threshold_kmh"
    private const val KEY_INTERVAL = "ae86_chime_interval_sec"
    private const val KEY_VOLUME = "ae86_chime_volume"
    private const val KEY_AUDIO_CHANNEL = "ae86_audio_channel"
    private const val KEY_DUCK_BG = "ae86_duck_bg_audio"
    private const val KEY_ISLAND_ENABLED = "ae86_island_enabled"
    private const val KEY_HAPTIC_ENABLED = "ae86_haptic_enabled"
    private const val KEY_CUSTOM_SOUND_NAME = "ae86_custom_sound_name"
    private const val KEY_CUSTOM_SOUND_FILE = "ae86_custom_sound_filename"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _uiState = MutableStateFlow(SpeedUiState())
    val uiState: StateFlow<SpeedUiState> = _uiState.asStateFlow()

    private var appContext: Context? = null
    private var prefs: SharedPreferences? = null
    private var audioEngine: ChimeAudioEngine? = null
    private var chimeLoopJob: Job? = null
    private var pulseJob: Job? = null
    private var smoothedSpeedKmh: Double = 0.0

    @Synchronized
    fun init(context: Context) {
        if (appContext != null) return
        val ctx = context.applicationContext
        appContext = ctx
        val sp = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp

        val savedThreshold = sp.getFloat(KEY_THRESHOLD, 120f).toDouble()
        val savedInterval = sp.getFloat(KEY_INTERVAL, 1.20f).toDouble()
        val savedVolume = sp.getFloat(KEY_VOLUME, if (BuildConfig.IS_CAR_HEADUNIT) 1.35f else 1.0f)
        val defaultChannel = if (BuildConfig.IS_CAR_HEADUNIT) CarAudioChannel.NAV_GUIDANCE else CarAudioChannel.MEDIA
        val savedChannel = CarAudioChannel.fromId(sp.getString(KEY_AUDIO_CHANNEL, defaultChannel.id))
        val savedDuck = sp.getBoolean(KEY_DUCK_BG, false)
        val savedIsland = sp.getBoolean(KEY_ISLAND_ENABLED, !BuildConfig.IS_CAR_HEADUNIT)
        val savedHaptic = sp.getBoolean(KEY_HAPTIC_ENABLED, !BuildConfig.IS_CAR_HEADUNIT)
        val savedCustomName = sp.getString(KEY_CUSTOM_SOUND_NAME, null)
        val deviceInfo = HyperOSHelper.detectDevice()
        val carConnected = HyperOSHelper.isCarAudioConnected(ctx)

        val engine = ChimeAudioEngine(ctx)
        engine.load(currentCustomFile(), savedVolume, savedChannel, savedDuck)
        audioEngine = engine
        val streamPct = engine.getChannelStreamVolumePercent(savedChannel)

        _uiState.update {
            it.copy(
                speedThresholdKmh = savedThreshold,
                chimeIntervalSeconds = savedInterval,
                chimeVolume = savedVolume,
                audioChannel = savedChannel,
                duckBackgroundAudio = savedDuck,
                streamVolumePercent = streamPct,
                islandEnabled = savedIsland,
                hapticEnabled = savedHaptic,
                isCarAudioConnected = carConnected,
                deviceOsLabel = if (BuildConfig.IS_CAR_HEADUNIT) "8155 QNX · Android 11 车机" else deviceInfo.osVersionLabel,
                customSoundName = savedCustomName
            )
        }
    }

    private fun currentCustomFile(): File? {
        val ctx = appContext ?: return null
        val filename = prefs?.getString(KEY_CUSTOM_SOUND_FILE, null) ?: return null
        val file = File(ctx.filesDir, filename)
        return if (file.exists()) file else null
    }

    fun setMonitoring(monitoring: Boolean) {
        if (!monitoring) {
            smoothedSpeedKmh = 0.0
        }
        _uiState.update { state ->
            state.copy(
                isMonitoring = monitoring,
                currentSpeedKmh = if (monitoring) state.currentSpeedKmh else 0.0,
                gpsAccuracy = if (monitoring) state.gpsAccuracy else -1f,
                lastErrorMessage = if (monitoring) null else state.lastErrorMessage
            )
        }
        if (!monitoring && !_uiState.value.isDemoMode) {
            stopChimeLoop()
            _uiState.update { it.copy(isOverspeed = false) }
        }
    }

    fun onLocationSpeed(rawSpeedMs: Float, accuracyMeters: Float) {
        if (rawSpeedMs < 0f || accuracyMeters < 0f || accuracyMeters >= 65f) {
            _uiState.update { it.copy(gpsAccuracy = accuracyMeters) }
            return
        }
        val rawKmh = rawSpeedMs * 3.6
        smoothedSpeedKmh = if (smoothedSpeedKmh == 0.0) {
            rawKmh
        } else {
            smoothedSpeedKmh * 0.35 + rawKmh * 0.65
        }
        val cleanSpeed = if (smoothedSpeedKmh < 1.5) 0.0 else smoothedSpeedKmh

        _uiState.update { state ->
            val newMax = if (!state.isDemoMode && cleanSpeed > state.maxSpeedKmh) {
                cleanSpeed
            } else {
                state.maxSpeedKmh
            }
            state.copy(
                currentSpeedKmh = cleanSpeed,
                maxSpeedKmh = newMax,
                gpsAccuracy = accuracyMeters,
                lastErrorMessage = null
            )
        }

        if (!_uiState.value.isDemoMode) {
            evaluateOverspeed(cleanSpeed)
        }
    }

    fun setErrorMessage(message: String?) {
        _uiState.update { it.copy(lastErrorMessage = message) }
    }

    fun resetMaxSpeed() {
        _uiState.update { it.copy(maxSpeedKmh = it.displayedSpeedKmh) }
    }

    fun toggleDemoMode() {
        val nextDemo = !_uiState.value.isDemoMode
        _uiState.update { state ->
            state.copy(
                isDemoMode = nextDemo,
                demoSpeedKmh = if (nextDemo) state.demoSpeedKmh else 0.0
            )
        }
        val activeSpeed = _uiState.value.displayedSpeedKmh
        evaluateOverspeed(activeSpeed)
    }

    fun setDemoSpeed(speedKmh: Double) {
        val clamped = speedKmh.coerceIn(0.0, 200.0)
        _uiState.update { state ->
            val newMax = if (state.isDemoMode && clamped > state.maxSpeedKmh) {
                clamped
            } else {
                state.maxSpeedKmh
            }
            state.copy(demoSpeedKmh = clamped, maxSpeedKmh = newMax)
        }
        if (_uiState.value.isDemoMode) {
            evaluateOverspeed(clamped)
        }
    }

    fun setSpeedThreshold(thresholdKmh: Double) {
        val clamped = thresholdKmh.coerceIn(30.0, 200.0)
        prefs?.edit()?.putFloat(KEY_THRESHOLD, clamped.toFloat())?.apply()
        _uiState.update { it.copy(speedThresholdKmh = clamped) }
        evaluateOverspeed(_uiState.value.displayedSpeedKmh)
    }

    fun setChimeInterval(intervalSec: Double) {
        val clamped = intervalSec.coerceIn(0.40, 10.00)
        prefs?.edit()?.putFloat(KEY_INTERVAL, clamped.toFloat())?.apply()
        _uiState.update { it.copy(chimeIntervalSeconds = clamped) }
        if (_uiState.value.isOverspeed) {
            startChimeLoop()
        }
    }

    fun setChimeVolume(volume: Float) {
        val clamped = volume.coerceIn(0.10f, 2.00f)
        prefs?.edit()?.putFloat(KEY_VOLUME, clamped)?.apply()
        _uiState.update { it.copy(chimeVolume = clamped) }
        audioEngine?.setVolume(clamped)
    }

    fun setAudioChannel(channel: CarAudioChannel) {
        prefs?.edit()?.putString(KEY_AUDIO_CHANNEL, channel.id)?.apply()
        val st = _uiState.value
        audioEngine?.load(currentCustomFile(), st.chimeVolume, channel, st.duckBackgroundAudio)
        val pct = audioEngine?.getChannelStreamVolumePercent(channel) ?: st.streamVolumePercent
        _uiState.update { it.copy(audioChannel = channel, streamVolumePercent = pct) }
        playChimeOnce()
    }

    fun setDuckBackgroundAudio(duck: Boolean) {
        prefs?.edit()?.putBoolean(KEY_DUCK_BG, duck)?.apply()
        audioEngine?.setDuckBackground(duck)
        _uiState.update { it.copy(duckBackgroundAudio = duck) }
    }

    fun adjustSystemChannelVolume(direction: Int) {
        val ch = _uiState.value.audioChannel
        val pct = audioEngine?.adjustChannelStreamVolume(ch, direction) ?: return
        _uiState.update { it.copy(streamVolumePercent = pct) }
        playChimeOnce()
    }

    fun setIslandEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_ISLAND_ENABLED, enabled)?.apply()
        _uiState.update { it.copy(islandEnabled = enabled) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        prefs?.edit()?.putBoolean(KEY_HAPTIC_ENABLED, enabled)?.apply()
        _uiState.update { it.copy(hapticEnabled = enabled) }
    }

    fun refreshCarAudioState() {
        val ctx = appContext ?: return
        val connected = HyperOSHelper.isCarAudioConnected(ctx)
        _uiState.update { it.copy(isCarAudioConnected = connected) }
    }

    fun playChimeOnce() {
        audioEngine?.playOnce(currentCustomFile())
        if (_uiState.value.hapticEnabled) {
            appContext?.let { HyperOSHelper.triggerChimeHaptic(it) }
        }
        pulseJob?.cancel()
        _uiState.update { it.copy(chimePulse = true) }
        pulseJob = scope.launch {
            delay(180L)
            _uiState.update { it.copy(chimePulse = false) }
        }
    }

    fun importCustomSound(uri: Uri) {
        val ctx = appContext ?: return
        runCatching {
            val displayName = resolveDisplayName(ctx, uri) ?: "custom_chime.mp3"
            val ext = displayName.substringAfterLast('.', "mp3").lowercase()
            val destName = "custom_ae86_chime.$ext"
            val destFile = File(ctx.filesDir, destName)

            ctx.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: error("无法读取所选音频文件")

            val loadResult = audioEngine?.load(destFile, _uiState.value.chimeVolume)
                ?: Result.failure(IllegalStateException("音频引擎未初始化"))
            loadResult.getOrThrow()

            prefs?.edit()
                ?.putString(KEY_CUSTOM_SOUND_FILE, destName)
                ?.putString(KEY_CUSTOM_SOUND_NAME, displayName)
                ?.apply()

            _uiState.update {
                it.copy(customSoundName = displayName, lastErrorMessage = null)
            }
            playChimeOnce()
        }.onFailure { err ->
            _uiState.update {
                it.copy(lastErrorMessage = "导入自定义音频失败: ${err.localizedMessage ?: "格式不支持"}")
            }
        }
    }

    fun resetToDefaultSound() {
        currentCustomFile()?.delete()
        prefs?.edit()
            ?.remove(KEY_CUSTOM_SOUND_FILE)
            ?.remove(KEY_CUSTOM_SOUND_NAME)
            ?.apply()
        _uiState.update { it.copy(customSoundName = null, lastErrorMessage = null) }
        audioEngine?.load(null, _uiState.value.chimeVolume)
        playChimeOnce()
    }

    private fun evaluateOverspeed(speedKmh: Double) {
        val state = _uiState.value
        val hysteresis = 2.0
        if (!state.isOverspeed && speedKmh >= state.speedThresholdKmh) {
            _uiState.update { it.copy(isOverspeed = true) }
            startChimeLoop()
        } else if (state.isOverspeed && speedKmh < max(0.0, state.speedThresholdKmh - hysteresis)) {
            _uiState.update { it.copy(isOverspeed = false) }
            stopChimeLoop()
        }
    }

    private fun startChimeLoop() {
        stopChimeLoop()
        chimeLoopJob = scope.launch {
            while (isActive && _uiState.value.isOverspeed) {
                playChimeOnce()
                val intervalMs = (_uiState.value.chimeIntervalSeconds * 1000.0).toLong().coerceAtLeast(350L)
                delay(intervalMs)
            }
        }
    }

    private fun stopChimeLoop() {
        chimeLoopJob?.cancel()
        chimeLoopJob = null
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }
}
