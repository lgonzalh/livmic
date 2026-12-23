package com.livmic.app.audio

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioDeviceCallback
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
        btReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val action = intent.action
                val device: BluetoothDevice? = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                if (action == BluetoothDevice.ACTION_ACL_CONNECTED) {
                    connectedDevice = device
                    Log.d(TAG, "BT connected: ${device?.name}")
                } else if (action == BluetoothDevice.ACTION_ACL_DISCONNECTED) {
                    if (connectedDevice?.address == device?.address) {
                        connectedDevice = null
                    }
                    Log.d(TAG, "BT disconnected: ${device?.name}")
                }
            }
        }
        val filter = IntentFilter(BluetoothDevice.ACTION_ACL_CONNECTED)
        filter.addAction(BluetoothDevice.ACTION_ACL_DISCONNECTED)
        context.registerReceiver(btReceiver, filter)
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
            .firstOrNull { isBluetoothType(it.type) }
        return btDevice?.productName?.toString()
    }

    fun hasBluetoothConnected(): Boolean {
        if (connectedDevice != null) return true
        return audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
            .any { isBluetoothType(it.type) }
    }

    private fun isBluetoothType(type: Int): Boolean =
        type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
            type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
            type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
            type == AudioDeviceInfo.TYPE_BLE_SPEAKER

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
        private const val TAG = "LivMicBT"
    }
}
