package com.ft_hangouts

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

object SoundManager {

    private var soundPool: SoundPool? = null
    private var soundClickId: Int = 0
    private var soundSmsSentId: Int = 0
    private var soundSmsReceivedId: Int = 0
    private var soundContactCreatedId: Int = 0
    private var isInitialized = false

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
        }

        isInitialized = true
    }

    fun playClick(context: Context) {
        init(context)
        soundPool?.play(soundClickId, 0.8f, 0.8f, 1, 0, 1.0f)
    }

    fun playSmsSent(context: Context) {
        init(context)
        soundPool?.play(soundSmsSentId, 0.9f, 0.9f, 1, 0, 1.0f)
    }

    fun playSmsReceived(context: Context) {
        init(context)
        soundPool?.play(soundSmsReceivedId, 1.0f, 1.0f, 1, 0, 1.0f)
    }

    fun playContactCreated(context: Context) {
        init(context)
        soundPool?.play(soundContactCreatedId, 1.0f, 1.0f, 1, 0, 1.0f)
    }
}
