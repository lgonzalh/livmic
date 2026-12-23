package com.livmic.app.domain

interface PermissionUseCase {
    fun arePermissionsGranted(): Boolean
    fun requestPermissions()
    fun shouldShowRationale(): Boolean
}
