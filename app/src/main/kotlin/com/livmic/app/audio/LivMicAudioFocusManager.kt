package com.livmic.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Build

class LivMicAudioFocusManager(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null
    private var mixWithBluetooth: Boolean = false

    fun setMixWithBluetooth(enabled: Boolean) {
        mixWithBluetooth = enabled
    }

    fun requestFocus(): Boolean {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

        val focusType = if (mixWithBluetooth) {
            AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
        } else {
            AudioManager.AUDIOFOCUS_GAIN
        }

        val builder = AudioFocusRequest.Builder(focusType)
            .setAudioAttributes(attributes)
            .setAcceptsDelayedFocusGain(true)

        if (mixWithBluetooth && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            builder.setWillPauseWhenDucked(false)
        }

        focusRequest = builder.build()
        val result = audioManager.requestAudioFocus(focusRequest!!)
        return result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
    }

    fun abandonFocus() {
        focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        focusRequest = null
    }

    fun updateFocus() {
        abandonFocus()
        requestFocus()
    }
}
