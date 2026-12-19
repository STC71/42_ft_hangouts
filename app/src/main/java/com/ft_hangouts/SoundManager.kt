package com.ft_hangouts

/*
 * SONIDO Y PREFERENCIAS DE PRESENTACIÓN
 *
 * Centraliza recursos sonoros, tema, color principal y ajustes de sonido.
 * SoundPool es adecuado para efectos cortos; MediaPlayer se reserva para melodías
 * que necesitan controlar su finalización. Es parecido a tener un reproductor
 * ligero para los clics y otro para pistas más largas.
 */
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.media.MediaPlayer

object SoundManager {

    private const val PREFERENCES_NAME = "ft_hangouts_prefs"
    private const val KEY_SOUND_ENABLED = "sound_enabled"
    private const val KEY_VIBRATION_ENABLED = "vibration_enabled"
    const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_HEADER_COLOR = "header_color"
    private const val DEFAULT_HEADER_COLOR = 0xFF24364B.toInt()

    private var soundPool: SoundPool? = null
    private var soundClickId: Int = 0
    private var soundSmsSentId: Int = 0
    private var soundSmsReceivedId: Int = 0
    private var soundContactCreatedId: Int = 0
    private var soundSettingsId: Int = 0
    private var isInitialized = false

    fun isSoundEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_SOUND_ENABLED, true)
    }

    fun setSoundEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    fun isVibrationEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_VIBRATION_ENABLED, true)
    }

    fun setVibrationEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_VIBRATION_ENABLED, enabled).apply()
    }

    fun getThemeMode(context: Context): String {
        val prefs = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_THEME_MODE, "NORMAL") ?: "NORMAL"
    }

    fun setThemeMode(context: Context, mode: String) {
        val prefs = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME_MODE, mode).apply()
    }

    fun getHeaderColor(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_HEADER_COLOR, DEFAULT_HEADER_COLOR)
    }

    fun setHeaderColor(context: Context, color: Int) {
        val prefs = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_HEADER_COLOR, color).apply()
    }

    fun init(context: Context) {
        if (isInitialized) return
        val appContext = context.applicationContext

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()

        soundPool?.let { pool ->
            soundClickId = pool.load(appContext, R.raw.sound_click, 1)
            soundSmsSentId = pool.load(appContext, R.raw.sound_sms_sent, 1)
            soundSmsReceivedId = pool.load(appContext, R.raw.sound_sms_received, 1)
            soundContactCreatedId = pool.load(appContext, R.raw.sound_contact_created, 1)
            soundSettingsId = pool.load(appContext, R.raw.sound_settings, 1)
        }

        isInitialized = true
    }

    fun playClick(context: Context) {
        if (!isSoundEnabled(context)) return
        init(context)
        soundPool?.play(soundClickId, 0.8f, 0.8f, 1, 0, 1.0f)
    }

    fun playSmsSent(context: Context) {
        if (!isSoundEnabled(context)) return
        init(context)
        soundPool?.play(soundSmsSentId, 0.9f, 0.9f, 1, 0, 1.0f)
    }

    fun playSmsReceived(context: Context) {
        if (!isSoundEnabled(context)) return
        init(context)
        soundPool?.play(soundSmsReceivedId, 1.0f, 1.0f, 1, 0, 1.0f)
    }

    fun playContactCreated(context: Context) {
        if (!isSoundEnabled(context)) return
        init(context)
        soundPool?.play(soundContactCreatedId, 1.0f, 1.0f, 1, 0, 1.0f)
    }

    fun playSettings(context: Context) {
        if (!isSoundEnabled(context)) return
        init(context)
        soundPool?.play(soundSettingsId, 1.0f, 1.0f, 1, 0, 1.0f)
    }

    fun playAppStart(context: Context, onComplete: () -> Unit = {}) {
        playMelody(context, R.raw.sound_app_start, onComplete)
    }

    fun playWelcomeStart(context: Context, onComplete: () -> Unit) {
        playMelody(context, R.raw.sound_welcome_start, onComplete)
    }

    private fun playMelody(
        context: Context,
        resourceId: Int,
        onComplete: () -> Unit
    ) {
        if (!isSoundEnabled(context)) {
            onComplete()
            return
        }

        val player = try {
            MediaPlayer.create(context.applicationContext, resourceId)
        } catch (_: RuntimeException) {
            null
        }

        if (player == null) {
            onComplete()
            return
        }

        var completed = false

        fun finishPlayback() {
            // Finalización, error y fallo de start pueden competir; ejecutar la
            // limpieza y el callback una sola vez evita una doble liberación.
            if (completed) return
            completed = true

            try {
                player.release()
            } catch (_: RuntimeException) {
                // El reproductor puede haberse liberado previamente.
            }

            onComplete()
        }

        player.setVolume(1.0f, 1.0f)

        player.setOnCompletionListener {
            finishPlayback()
        }

        player.setOnErrorListener { _, _, _ ->
            finishPlayback()
            true
        }

        try {
            player.start()
        } catch (_: RuntimeException) {
            finishPlayback()
        }
    }
}
