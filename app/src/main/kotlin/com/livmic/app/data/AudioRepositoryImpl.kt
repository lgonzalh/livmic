package com.livmic.app.data

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.livmic.app.audio.AudioEngineHolder
import com.livmic.app.domain.AudioUseCase

class AudioRepositoryImpl(private val context: Context) : AudioUseCase {
    override fun start() {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        AudioEngineHolder.get().start(audioManager)
    }

    override fun stop() {
        AudioEngineHolder.release()
    }

    override fun setGain(gain: Float) {
        AudioEngineHolder.get().setGain(gain)
    }

    override fun setVolume(volume: Float) {
        AudioEngineHolder.get().setVolume(volume)
    }

    override fun isRunning(): Boolean {
        return AudioEngineHolder.get().isRunning()
    }

    override fun setLevelCallback(callback: (Float) -> Unit) {
        AudioEngineHolder.get().setLevelCallback(callback)
    }
}
