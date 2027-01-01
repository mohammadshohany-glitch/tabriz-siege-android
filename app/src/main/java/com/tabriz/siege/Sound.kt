package com.tabriz.siege

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.Handler
import android.os.Looper

enum class Sfx(val res: Int) {
    TAP(R.raw.sfx_tap), FLIP(R.raw.sfx_flip), GAVEL(R.raw.sfx_gavel), NIGHT(R.raw.sfx_night),
    DEATH(R.raw.sfx_death), VICTORY(R.raw.sfx_victory), TICK(R.raw.sfx_tick),
    COURT(R.raw.act_court), BAQER(R.raw.act_baqer), HAKIM(R.raw.act_hakim), INFORMANT(R.raw.act_informant),
    SATTAR(R.raw.act_sattar), BASKERVILLE(R.raw.act_baskerville), SEQAT(R.raw.act_seqat)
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

    private val handler = Handler(Looper.getMainLooper())
    private val restoreMusic = Runnable { music?.setVolume(musicVolume, musicVolume) }

    fun play(s: Sfx) {
        if (!effects) return
        buzz(s)
        // هنگام صدای عملیات، موزیک شب آرام می‌شود تا صدا شنیده شود
        if (s >= Sfx.COURT) {
            music?.setVolume(musicVolume * 0.55f, musicVolume * 0.55f)
            handler.removeCallbacks(restoreMusic)
            handler.postDelayed(restoreMusic, 4000)
        }
        ids[s]?.let { pool.play(it, effectsVolume, effectsVolume, 1, 0, 1f) }
    }

    @Suppress("DEPRECATION")
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator

    /** لرزش هماهنگ با صدا: گلوله، ضربان قلب و مهر. */
    @Suppress("DEPRECATION")
    private fun buzz(s: Sfx) {
        val pattern = when (s) {
            Sfx.COURT -> longArrayOf(900, 70, 230, 70, 150, 90)
            Sfx.BAQER -> longArrayOf(0, 220)
            Sfx.HAKIM -> longArrayOf(100, 45, 200, 80, 820, 45, 200, 80)
            Sfx.GAVEL, Sfx.DEATH, Sfx.VICTORY -> longArrayOf(0, 60)
            else -> return
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= 26) vibrator?.vibrate(VibrationEffect.createWaveform(pattern, -1))
            else vibrator?.vibrate(pattern, -1)
        }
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
            setVolume(effectsVolume * 0.4f, effectsVolume * 0.4f)
            start()
        }
    }

    fun release() {
        handler.removeCallbacksAndMessages(null)
        stopNight()
        rooster?.release()
        rooster = null
        pool.release()
    }
}
