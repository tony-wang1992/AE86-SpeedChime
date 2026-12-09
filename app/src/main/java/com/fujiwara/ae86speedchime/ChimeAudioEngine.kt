package com.fujiwara.ae86speedchime

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import java.io.File

class ChimeAudioEngine(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var currentVolume: Float = 1.0f

    private val audioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    @Synchronized
    fun load(customFile: File? = null, volume: Float = currentVolume): Result<Unit> {
        currentVolume = volume.coerceIn(0.05f, 1.0f)
        release()
        return runCatching {
            val player = MediaPlayer().apply {
                setAudioAttributes(audioAttributes)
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
                setVolume(currentVolume, currentVolume)
            }
            mediaPlayer = player
        }
    }

    @Synchronized
    fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0.05f, 1.0f)
        runCatching {
            mediaPlayer?.setVolume(currentVolume, currentVolume)
        }
    }

    @Synchronized
    fun playOnce(customFile: File? = null) {
        if (mediaPlayer == null) {
            load(customFile, currentVolume)
        }
        val player = mediaPlayer ?: return
        runCatching {
            if (player.isPlaying) {
                player.pause()
            }
            player.seekTo(0)
            player.setVolume(currentVolume, currentVolume)
            player.start()
        }.onFailure {
            // Attempt one reload if MediaPlayer entered a stale state
            if (load(customFile, currentVolume).isSuccess) {
                runCatching {
                    mediaPlayer?.seekTo(0)
                    mediaPlayer?.start()
                }
            }
        }
    }

    @Synchronized
    fun release() {
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
