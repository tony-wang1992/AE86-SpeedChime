package com.fujiwara.ae86speedchime

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.audiofx.LoudnessEnhancer
import java.io.File

/**
 * Hardware audio bus channels mapped from Snapdragon 8155 QNX/AAOS
 * `/vendor/etc/car_audio_configuration.xml`.
 */
enum class CarAudioChannel(
    val id: String,
    val shortLabel: String,
    val busLabel: String,
    val usage: Int,
    val contentType: Int,
    val legacyStream: Int
) {
    NAV_GUIDANCE(
        id = "nav",
        shortLabel = "导航声道",
        busLabel = "BUS02_NAV",
        usage = AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE,
        contentType = AudioAttributes.CONTENT_TYPE_SONIFICATION,
        legacyStream = AudioManager.STREAM_MUSIC
    ),
    ALARM_SAFETY(
        id = "alarm",
        shortLabel = "警示声道",
        busLabel = "BUS01_ALARM",
        usage = AudioAttributes.USAGE_ALARM,
        contentType = AudioAttributes.CONTENT_TYPE_SONIFICATION,
        legacyStream = AudioManager.STREAM_ALARM
    ),
    SYSTEM_SOUND(
        id = "system",
        shortLabel = "系统提示",
        busLabel = "BUS01_SYS",
        usage = AudioAttributes.USAGE_ASSISTANCE_SONIFICATION,
        contentType = AudioAttributes.CONTENT_TYPE_SONIFICATION,
        legacyStream = AudioManager.STREAM_NOTIFICATION
    ),
    MEDIA(
        id = "media",
        shortLabel = "媒体声道",
        busLabel = "BUS00_MEDIA",
        usage = AudioAttributes.USAGE_MEDIA,
        contentType = AudioAttributes.CONTENT_TYPE_SONIFICATION,
        legacyStream = AudioManager.STREAM_MUSIC
    );

    companion object {
        fun fromId(id: String?): CarAudioChannel =
            entries.firstOrNull { it.id == id } ?: MEDIA
    }
}

class ChimeAudioEngine(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var mediaPlayer: MediaPlayer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var focusRequest: AudioFocusRequest? = null

    /** Effective volume range: 0.10f .. 2.00f (>1.0f uses LoudnessEnhancer digital boost) */
    private var currentVolume: Float = 1.0f
    private var currentChannel: CarAudioChannel = CarAudioChannel.MEDIA
    private var duckBackgroundAudio: Boolean = false

    private fun buildAudioAttributes(channel: CarAudioChannel): AudioAttributes {
        return AudioAttributes.Builder()
            .setUsage(channel.usage)
            .setContentType(channel.contentType)
            .build()
    }

    @Synchronized
    fun load(
        customFile: File? = null,
        volume: Float = currentVolume,
        channel: CarAudioChannel = currentChannel,
        duckBackground: Boolean = duckBackgroundAudio
    ): Result<Unit> {
        currentVolume = volume.coerceIn(0.10f, 2.00f)
        currentChannel = channel
        duckBackgroundAudio = duckBackground
        release()
        return runCatching {
            val attrs = buildAudioAttributes(channel)
            val player = MediaPlayer().apply {
                setAudioAttributes(attrs)
                if (customFile != null && customFile.exists()) {
                    setDataSource(customFile.absolutePath)
                } else {
                    val afd = context.resources.openRawResourceFd(R.raw.ae86_chime)
                        ?: error("内置提示音资源缺失")
                    afd.use {
                        setDataSource(it.fileDescriptor, it.startOffset, it.length)
                    }
                }
                prepare()
                val baseVol = currentVolume.coerceAtMost(1.0f)
                setVolume(baseVol, baseVol)
                setOnCompletionListener {
                    abandonTransientFocus()
                }
            }
            mediaPlayer = player
            applyGainBoost(player, currentVolume)
        }
    }

    private fun applyGainBoost(player: MediaPlayer, volume: Float) {
        val baseVol = volume.coerceIn(0.10f, 1.0f)
        runCatching { player.setVolume(baseVol, baseVol) }

        val extraRatio = (volume - 1.0f).coerceIn(0f, 1.0f)
        val gainMb = (extraRatio * 900f).toInt() // up to +9 dB clean digital boost
        runCatching {
            if (gainMb > 0) {
                if (loudnessEnhancer == null) {
                    loudnessEnhancer = LoudnessEnhancer(player.audioSessionId)
                }
                loudnessEnhancer?.setTargetGain(gainMb)
                loudnessEnhancer?.enabled = true
            } else {
                loudnessEnhancer?.enabled = false
            }
        }
    }

    @Synchronized
    fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0.10f, 2.00f)
        mediaPlayer?.let { applyGainBoost(it, currentVolume) }
    }

    @Synchronized
    fun setDuckBackground(duck: Boolean) {
        duckBackgroundAudio = duck
    }

    fun getChannelStreamVolumePercent(channel: CarAudioChannel): Int {
        val max = audioManager.getStreamMaxVolume(channel.legacyStream).coerceAtLeast(1)
        val cur = audioManager.getStreamVolume(channel.legacyStream)
        return ((cur.toFloat() / max.toFloat()) * 100f).toInt()
    }

    fun adjustChannelStreamVolume(channel: CarAudioChannel, direction: Int): Int {
        runCatching {
            audioManager.adjustStreamVolume(
                channel.legacyStream,
                direction,
                0
            )
        }
        return getChannelStreamVolumePercent(channel)
    }

    private fun requestTransientDuckIfNeeded() {
        if (!duckBackgroundAudio) return
        runCatching {
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(buildAudioAttributes(currentChannel))
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener { }
                .build()
            focusRequest = req
            audioManager.requestAudioFocus(req)
        }
    }

    private fun abandonTransientFocus() {
        focusRequest?.let { req ->
            runCatching { audioManager.abandonAudioFocusRequest(req) }
        }
        focusRequest = null
    }

    @Synchronized
    fun playOnce(customFile: File? = null) {
        if (mediaPlayer == null) {
            load(customFile, currentVolume, currentChannel, duckBackgroundAudio)
        }
        val player = mediaPlayer ?: return
        requestTransientDuckIfNeeded()
        runCatching {
            if (player.isPlaying) {
                player.pause()
            }
            player.seekTo(0)
            applyGainBoost(player, currentVolume)
            player.start()
        }.onFailure {
            if (load(customFile, currentVolume, currentChannel, duckBackgroundAudio).isSuccess) {
                runCatching {
                    mediaPlayer?.seekTo(0)
                    mediaPlayer?.start()
                }
            }
        }
    }

    @Synchronized
    fun release() {
        abandonTransientFocus()
        runCatching { loudnessEnhancer?.release() }
        loudnessEnhancer = null
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }
}
