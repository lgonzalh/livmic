package com.livmic.app.audio

import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.util.Log

const val TAG = "LivMicAudio"

class AudioEngine private constructor() {
    private val sampleRate = 44100
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT
    private var audioRecord: AudioRecord? = null
    private var audioTrack: AudioTrack? = null
    private var thread: Thread? = null
    private var running = false
    private var gain: Float = 1.0f
    private var volume: Float = 1.0f
    private var levelCallback: ((Float) -> Unit)? = null
    private var bluetoothOutputDevice: AudioDeviceInfo? = null
    private var builtInMicDevice: AudioDeviceInfo? = null

    fun setGain(gain: Float) {
        this.gain = gain.coerceIn(0.1f, 3.0f)
    }

    fun setVolume(volume: Float) {
        this.volume = volume.coerceIn(0f, 1f)
        audioTrack?.setVolume(this.volume)
    }

    fun setLevelCallback(callback: (Float) -> Unit) {
        levelCallback = callback
    }

    fun start(): Boolean {
        if (running) return true
        val bufferSize = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_MONO, audioFormat)
            .coerceAtLeast(1024)
        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            audioFormat,
            bufferSize
        )
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()

        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(attributes)
            .setAudioFormat(AudioFormat.Builder()
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .setEncoding(audioFormat)
                .build())
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        audioRecord?.startRecording()
        if (bluetoothOutputDevice != null) {
            audioTrack?.setPreferredDevice(bluetoothOutputDevice)
        }
        if (builtInMicDevice != null) {
            audioRecord?.setPreferredDevice(builtInMicDevice)
        }
        audioTrack?.play()
        running = true
        thread = Thread { loop(bufferSize) }
        thread?.start()
        Log.d(TAG, "Audio engine started")
        return true
    }

    private fun loop(bufferSize: Int) {
        val buffer = ShortArray(bufferSize / 2)
        while (running) {
            val read = audioRecord?.read(buffer, 0, buffer.size) ?: 0
            if (read > 0) {
                val rms = computeRms(buffer, read)
                levelCallback?.invoke(rms)
                for (i in 0 until read) {
                    var sample = buffer[i].toFloat() * gain
                    sample = sample.coerceIn(-32767f, 32767f)
                    buffer[i] = (sample.toInt()).toShort()
                }
                audioTrack?.write(buffer, 0, read)
            }
        }
        audioRecord?.stop()
        audioRecord?.release()
        audioTrack?.stop()
        audioTrack?.release()
        audioRecord = null
        audioTrack = null
        Log.d(TAG, "Audio engine stopped")
    }

    private fun computeRms(buffer: ShortArray, len: Int): Float {
        var sum = 0L
        for (i in 0 until len) {
            val s = buffer[i].toInt()
            sum += s.toLong() * s.toLong()
        }
        val mean = sum / len
        return Math.sqrt(mean.toDouble()).toFloat() / 32767f
    }

    fun stop() {
        running = false
        thread?.join(1000)
        thread = null
    }

    fun isRunning(): Boolean = running

    fun abandonFocus() {
        focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        focusRequest = null
    }

    fun updateFocus() {
        abandonFocus()
        requestFocus()
    }

    fun setPreferredDevice(device: AudioDeviceInfo?) {
        audioTrack?.setPreferredDevice(device)
    }

    fun getBluetoothOutputDevice(): AudioDeviceInfo? {
        return bluetoothOutputDevice
    }

    fun getBuiltInMicDevice(): AudioDeviceInfo? {
        return builtInMicDevice
    }

    fun hasBluetoothConnected(): Boolean {
        return bluetoothOutputDevice != null
    }

    fun openBluetoothSettings() {
        val intent = Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun release() {
        audioManager.unregisterAudioDeviceCallback(deviceCallback)
        context.unregisterReceiver(btReceiver)
    }

    companion object {
        fun create(): AudioEngine = AudioEngine()
    }
}
