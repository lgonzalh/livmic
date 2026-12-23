package com.livmic.app.domain

interface AudioUseCase {
    fun start()
    fun stop()
    fun setGain(gain: Float)
    fun setVolume(volume: Float)
    fun isRunning(): Boolean
    fun setLevelCallback(callback: (Float) -> Unit)
}
