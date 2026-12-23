package com.livmic.app.di

import android.app.Application
import android.app.Activity
import com.livmic.app.data.AudioRepositoryImpl
import com.livmic.app.data.BluetoothRepositoryImpl
import com.livmic.app.data.PermissionRepositoryImpl
import com.livmic.app.domain.AudioUseCase
import com.livmic.app.domain.BluetoothUseCase
import com.livmic.app.domain.PermissionUseCase

class AppModule(private val application: Application) {
    val audioUseCase: AudioUseCase = AudioRepositoryImpl(application)
    val bluetoothUseCase: BluetoothUseCase = BluetoothRepositoryImpl(application)

    fun permissionUseCase(activity: Activity): PermissionUseCase {
        return PermissionRepositoryImpl(activity)
    }

    fun release() {
        bluetoothUseCase.release()
    }
}
