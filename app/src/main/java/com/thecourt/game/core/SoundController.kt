package com.thecourt.game.core

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.thecourt.game.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

enum class SoundEffect { Evidence, Door, Typing, Footstep, Radio }

@Singleton
class SoundController @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val soundMap = mapOf(
        SoundEffect.Evidence to pool.load(context, R.raw.evidence_pick, 1),
        SoundEffect.Door to pool.load(context, R.raw.door_knock, 1),
        SoundEffect.Typing to pool.load(context, R.raw.typing_key, 1),
        SoundEffect.Footstep to pool.load(context, R.raw.footstep, 1),
        SoundEffect.Radio to pool.load(context, R.raw.police_radio, 1)
    )
    private var mediaPlayer: MediaPlayer? = null

    fun play(effect: SoundEffect, enabled: Boolean) {
        if (!enabled) return
        soundMap[effect]?.let { pool.play(it, 0.45f, 0.45f, 1, 0, 1f) }
    }

    fun setMusic(enabled: Boolean) {
        if (enabled) {
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer.create(context, R.raw.suspense_theme).apply {
                    isLooping = true
                    setVolume(0.18f, 0.18f)
                    start()
                }
            } else if (mediaPlayer?.isPlaying == false) {
                mediaPlayer?.start()
            }
        } else {
            mediaPlayer?.pause()
        }
    }

    fun release() {
        mediaPlayer?.release()
        mediaPlayer = null
        pool.release()
    }
}
