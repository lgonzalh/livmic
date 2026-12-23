package com.livmic.app.data

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.livmic.app.domain.PermissionUseCase

class PermissionRepositoryImpl(private val activity: Activity) : PermissionUseCase {
    private val permissions = arrayOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.BLUETOOTH_CONNECT,
        Manifest.permission.BLUETOOTH_SCAN,
        Manifest.permission.MODIFY_AUDIO_SETTINGS,
        Manifest.permission.POST_NOTIFICATIONS
    )

    override fun arePermissionsGranted(): Boolean {
        return permissions.all { ContextCompat.checkSelfPermission(activity, it) == PackageManager.PERMISSION_GRANTED }
    }

    override fun requestPermissions() {
        ActivityCompat.requestPermissions(activity, permissions, 1001)
    }

    override fun shouldShowRationale(): Boolean {
        return permissions.any { ActivityCompat.shouldShowRequestPermissionRationale(activity, it) }
    }
}
