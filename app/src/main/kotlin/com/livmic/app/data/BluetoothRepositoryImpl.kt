package com.livmic.app.data

import android.content.Context
import com.livmic.app.audio.BluetoothRouter
import com.livmic.app.domain.BluetoothUseCase

class BluetoothRepositoryImpl(private val context: Context) : BluetoothUseCase {
    private val router = BluetoothRouter(context)

    override fun routeToBluetooth(enable: Boolean) {
        router.routeToBluetooth(enable)
    }

    override fun getConnectedDeviceName(): String? {
        return router.getConnectedDeviceName()
    }

    override fun hasBluetoothConnected(): Boolean {
        return router.hasBluetoothConnected()
    }

    override fun openBluetoothSettings() {
        router.openBluetoothSettings()
    }

    override fun release() {
        router.release()
    }
}
