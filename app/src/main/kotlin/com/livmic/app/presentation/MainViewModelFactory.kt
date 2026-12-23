package com.livmic.app.presentation

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class MainViewModelFactory(
    private val application: Application,
    private val audioUseCase: com.livmic.app.domain.AudioUseCase,
    private val bluetoothUseCase: com.livmic.app.domain.BluetoothUseCase,
    private val permissionUseCase: com.livmic.app.domain.PermissionUseCase
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            return MainViewModel(application, audioUseCase, bluetoothUseCase, permissionUseCase) as T
        }
        if (modelClass.isAssignableFrom(AboutViewModel::class.java)) {
            return AboutViewModel(application, audioUseCase) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
