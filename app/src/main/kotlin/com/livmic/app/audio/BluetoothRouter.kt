package com.livmic.app.audio

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.util.Log

class BluetoothRouter(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
            Log.d(TAG, "Audio devices added")
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
            Log.d(TAG, "Audio devices removed")
        }
    }
    private lateinit var btReceiver: BroadcastReceiver
    private var connectedDevice: BluetoothDevice? = null

    init {
        audioManager.registerAudioDeviceCallback(deviceCallback, null)
        bluetoothOutputDevice = getBluetoothOutputDevice()
        builtInMicDevice = getBuiltInMicDevice()

        val filter = IntentFilter(BluetoothDevice.ACTION_ACL_CONNECTED)
        filter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        context.registerReceiver(btReceiver, filter)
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

    fun routeToBluetooth(enable: Boolean) {
        if (enable) {
            audioManager.isSpeakerphoneOn = false
            audioManager.mode = AudioManager.MODE_NORMAL
            audioManager.isMicrophoneMute = false
            Log.d(TAG, "Audio routed to Bluetooth output (A2DP via AudioAttributes)")
        } else {
            audioManager.mode = AudioManager.MODE_NORMAL
        }
    }

    fun getConnectedDeviceName(): String? {
        connectedDevice?.name?.let { return it }
        val btDevice = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .firstOrNull { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || it.type == AudioDeviceInfo.TYPE_BLE_SPEAKER || it.type == AudioDeviceInfo.TYPE_BLE_HEADSET }
        return btDevice?.productName?.toString()
    }

    fun hasBluetoothConnected(): Boolean {
        return bluetoothOutputDevice != null
    }

    fun openBluetoothSettings() {
        router.openBluetoothSettings()
    }

    fun release() {
        audioManager.unregisterAudioDeviceCallback(deviceCallback)
        context.unregisterReceiver(btReceiver)
    }

    companion object {
        private const val TAG = "LivMicBT"
    }
}
