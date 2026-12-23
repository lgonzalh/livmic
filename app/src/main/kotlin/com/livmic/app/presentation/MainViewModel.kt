package com.livmic.app.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.livmic.app.domain.AudioUseCase
import com.livmic.app.domain.BluetoothUseCase
import com.livmic.app.domain.PermissionUseCase

class MainViewModel(
    application: Application,
    private val audioUseCase: AudioUseCase,
    private val bluetoothUseCase: BluetoothUseCase,
    private val permissionUseCase: PermissionUseCase
) : AndroidViewModel(application) {

    val isStreaming = MutableLiveData(false)
    val btDeviceName = MutableLiveData<String?>(null)
    val btConnected = MutableLiveData(false)
    val micLevel = MutableLiveData(0f)
    val gain = MutableLiveData(1.0f)
    val volume = MutableLiveData(1.0f)
    val permissionsGranted = MutableLiveData(false)

    init {
        checkPermissions()
        updateBtState()
        audioUseCase.setLevelCallback { level ->
            micLevel.postValue(level)
        }
    }

    fun checkPermissions() {
        permissionsGranted.value = permissionUseCase.arePermissionsGranted()
    }

    fun requestPermissions() {
        permissionUseCase.requestPermissions()
    }

    fun toggleStreaming() {
        if (permissionsGranted.value != true) {
            requestPermissions()
            return
        }
        if (!bluetoothUseCase.hasBluetoothConnected()) {
            return
        }
        if (isStreaming.value == true) {
            stopStreaming()
        } else {
            startStreaming()
        }
    }

    private fun startStreaming() {
        bluetoothUseCase.routeToBluetooth(true)
        audioUseCase.setGain(gain.value ?: 1.0f)
        audioUseCase.setVolume(volume.value ?: 1.0f)
        audioUseCase.start()
        isStreaming.value = true
    }

    private fun stopStreaming() {
        bluetoothUseCase.routeToBluetooth(false)
        audioUseCase.stop()
        isStreaming.value = false
        micLevel.value = 0f
    }

    fun setGain(value: Float) {
        gain.value = value
        if (isStreaming.value == true) {
            audioUseCase.setGain(value)
        }
    }

    fun setVolume(value: Float) {
        volume.value = value
        audioUseCase.setVolume(value)
    }

    fun updateBtState() {
        btConnected.value = bluetoothUseCase.hasBluetoothConnected()
        btDeviceName.value = bluetoothUseCase.getConnectedDeviceName()
    }

    fun openBtSettings() {
        bluetoothUseCase.openBluetoothSettings()
    }

    override fun onCleared() {
        super.onCleared()
        stopStreaming()
    }
}
