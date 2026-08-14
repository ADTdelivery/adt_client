package com.adt.adtclient.core.platform

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Sin dependencia de Play Services (el proyecto no la tiene agregada): usa
 * `LocationManager` puro, con un intento de `getLastKnownLocation` reciente
 * antes de pedir un fix nuevo para no hacer esperar al usuario si ya hay una
 * posición fresca.
 */
class AndroidLocationProvider(private val context: Context) : LocationProvider {

    companion object {
        // GPS sin asistencia de red (sin Play Services) puede tardar bastante en
        // arrancar en frío, sobre todo en interiores — 15s se quedaba corto en la
        // práctica (reportado en Android 10: permiso concedido, GPS habilitado,
        // pero nunca llegaba un fix a tiempo).
        private const val FIX_TIMEOUT_MS = 25_000L
        private const val LAST_KNOWN_MAX_AGE_MS = 60_000L
    }

    override fun hasPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    override fun requestPermission(onResult: (Boolean) -> Unit) {
        try {
            LocationPermissionProxyActivity.pendingCallback = onResult
            val intent = Intent(context, LocationPermissionProxyActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            onResult(false)
        }
    }

    override fun isLocationServiceEnabled(): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return runCatching {
            manager.isProviderEnabled(LocationManager.GPS_PROVIDER) || manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission") // guarded by hasPermission() below
    override suspend fun getCurrentLocation(): GeoLocation? {
        if (!hasPermission()) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null

        // A diferencia de la versión anterior (que elegía UN solo provider,
        // prefiriendo GPS), acá se piden los dos a la vez: en interiores GPS
        // muchas veces no fija nunca pero la red sí, y esperar a que GPS
        // falle antes de intentar con red desperdiciaba todo el timeout.
        val availableProviders = listOfNotNull(
            LocationManager.GPS_PROVIDER.takeIf { manager.isProviderEnabled(it) },
            LocationManager.NETWORK_PROVIDER.takeIf { manager.isProviderEnabled(it) }
        )
        if (availableProviders.isEmpty()) return null

        val recentEnough = availableProviders
            .mapNotNull { manager.getLastKnownLocation(it) }
            .filter { System.currentTimeMillis() - it.time < LAST_KNOWN_MAX_AGE_MS }
            .maxByOrNull { it.time }
        if (recentEnough != null) return recentEnough.toGeoLocation()

        return withTimeoutOrNull(FIX_TIMEOUT_MS) {
            suspendCancellableCoroutine { cont ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        // removeUpdates(listener) da de baja este listener en TODOS los
                        // providers en los que se registró, no solo en el que disparó.
                        manager.removeUpdates(this)
                        if (cont.isActive) cont.resume(location.toGeoLocation())
                    }
                    @Deprecated("Deprecated in Java", ReplaceWith(""))
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }
                try {
                    availableProviders.forEach { manager.requestSingleUpdate(it, listener, Looper.getMainLooper()) }
                } catch (_: SecurityException) {
                    if (cont.isActive) cont.resume(null)
                }
                cont.invokeOnCancellation { manager.removeUpdates(listener) }
            }
        }
    }

    private fun Location.toGeoLocation() = GeoLocation(
        latitud = latitude,
        longitud = longitude,
        precisionMetros = if (hasAccuracy()) accuracy.toDouble() else null,
        timestampEpochMs = time
    )
}
