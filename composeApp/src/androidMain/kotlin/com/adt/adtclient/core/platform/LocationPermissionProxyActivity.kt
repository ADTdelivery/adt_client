package com.adt.adtclient.core.platform

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

/**
 * Actividad invisible que solo existe para pedir el permiso de ubicación
 * (`ActivityCompat.requestPermissions` necesita una Activity) y devolver el
 * resultado por callback estático, igual patrón que [PickerProxyActivity]
 * usa para cámara/galería.
 */
class LocationPermissionProxyActivity : Activity() {
    companion object {
        var pendingCallback: ((Boolean) -> Unit)? = null
        const val REQ_PERMISSIONS = 3001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val alreadyGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (alreadyGranted) {
            finishWith(true)
            return
        }
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION),
            REQ_PERMISSIONS
        )
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQ_PERMISSIONS) {
            val granted = grantResults.isNotEmpty() && grantResults.any { it == PackageManager.PERMISSION_GRANTED }
            finishWith(granted)
        }
    }

    private fun finishWith(granted: Boolean) {
        pendingCallback?.invoke(granted)
        pendingCallback = null
        finish()
    }
}
