package com.livmic.app.domain

interface BluetoothUseCase {
    fun routeToBluetooth(enable: Boolean)
    fun getConnectedDeviceName(): String?
    fun hasBluetoothConnected(): Boolean
    fun openBluetoothSettings()
    fun release()
}
