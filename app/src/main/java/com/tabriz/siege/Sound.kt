package com.tabriz.siege

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.net.Uri

enum class Sfx(val res: Int) {
    TAP(R.raw.sfx_tap), FLIP(R.raw.sfx_flip), GAVEL(R.raw.sfx_gavel), NIGHT(R.raw.sfx_night),
    DEATH(R.raw.sfx_death), VICTORY(R.raw.sfx_victory), TICK(R.raw.sfx_tick)
}

class SoundBox(private val context: Context) {
    private val attrs = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    private val pool = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(attrs).build()
    private val ids = Sfx.entries.associateWith { pool.load(context, it.res, 1) }
    private var music: MediaPlayer? = null
    private var musicKey: String? = null
    private var rooster: MediaPlayer? = null
    var effects = true
    var effectsVolume = 1f
    var musicVolume = 0.7f
        set(value) {
            field = value
            music?.setVolume(value, value)
        }

    fun play(s: Sfx) {
        if (effects) ids[s]?.let { pool.play(it, effectsVolume, effectsVolume, 1, 0, 1f) }
    }

    /** choice: default ، night2 ، night3 ، none یا URI فایل افزوده‌شده. */
    fun startNight(choice: String) {
        if (choice == musicKey && music != null) {
            music?.start()
            return
        }
        stopNight()
        if (choice == "none") return
        val builtIn = when (choice) {
            "night2" -> R.raw.night_2
            "night3" -> R.raw.night_3
            "default" -> R.raw.night_loop
            else -> null
        }
        val custom = if (builtIn != null) null else runCatching {
            MediaPlayer.create(context, Uri.parse(choice))
        }.getOrNull()
        // اگر فایل انتخابی در دسترس نبود، صدای پیش‌فرض پخش می‌شود
        music = (custom ?: MediaPlayer.create(context, builtIn ?: R.raw.night_loop))?.apply {
            isLooping = true
            setVolume(musicVolume, musicVolume)
            start()
        }
        musicKey = choice
    }

    fun stopNight() {
        music?.release()
        music = null
        musicKey = null
    }

    fun pauseAll() {
        music?.let { if (it.isPlaying) it.pause() }
        pool.autoPause()
    }

    fun resumeAll() {
        music?.start()
        pool.autoResume()
    }

    fun rooster() {
        if (!effects) return
        rooster?.release()
        rooster = MediaPlayer.create(context, R.raw.rooster_crow)?.apply {
            setVolume(effectsVolume, effectsVolume)
            start()
        }
    }

    fun release() {
        stopNight()
        rooster?.release()
        rooster = null
        pool.release()
    }
}
