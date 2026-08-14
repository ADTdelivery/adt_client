@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.adt.adtclient.core.platform

import kotlinx.cinterop.useContents
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import platform.CoreLocation.CLAuthorizationStatus
import platform.CoreLocation.CLLocation
import platform.CoreLocation.CLLocationManager
import platform.CoreLocation.CLLocationManagerDelegateProtocol
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedAlways
import platform.CoreLocation.kCLAuthorizationStatusAuthorizedWhenInUse
import platform.CoreLocation.kCLAuthorizationStatusNotDetermined
import platform.CoreLocation.kCLLocationAccuracyBest
import platform.Foundation.NSError
import platform.Foundation.timeIntervalSince1970
import platform.darwin.NSObject
import kotlin.coroutines.resume

class IosLocationProvider : LocationProvider {

    private val manager = CLLocationManager()

    // Se retienen como propiedad de instancia: si quedaran como variables
    // locales, ARC podría liberar el delegate antes de que el callback llegue.
    private var permissionDelegate: CLLocationManagerDelegateProtocol? = null
    private var locationDelegate: CLLocationManagerDelegateProtocol? = null

    override fun hasPermission(): Boolean = isAuthorized(manager.authorizationStatus)

    override fun requestPermission(onResult: (Boolean) -> Unit) {
        if (hasPermission()) {
            onResult(true)
            return
        }
        val delegate = object : NSObject(), CLLocationManagerDelegateProtocol {
            override fun locationManagerDidChangeAuthorization(manager: CLLocationManager) {
                val status = manager.authorizationStatus
                if (status != kCLAuthorizationStatusNotDetermined) {
                    permissionDelegate = null
                    manager.delegate = null
                    onResult(isAuthorized(status))
                }
            }
        }
        permissionDelegate = delegate
        manager.delegate = delegate
        manager.requestWhenInUseAuthorization()
    }

    override fun isLocationServiceEnabled(): Boolean = CLLocationManager.locationServicesEnabled()

    override suspend fun getCurrentLocation(): GeoLocation? {
        if (!hasPermission()) return null
        return withTimeoutOrNull(25_000) {
            suspendCancellableCoroutine { cont ->
                val delegate = object : NSObject(), CLLocationManagerDelegateProtocol {
                    override fun locationManager(manager: CLLocationManager, didUpdateLocations: List<*>) {
                        val location = didUpdateLocations.lastOrNull() as? CLLocation
                        locationDelegate = null
                        if (cont.isActive) cont.resume(location?.toGeoLocation())
                    }

                    override fun locationManager(manager: CLLocationManager, didFailWithError: NSError) {
                        locationDelegate = null
                        if (cont.isActive) cont.resume(null)
                    }
                }
                locationDelegate = delegate
                manager.delegate = delegate
                manager.desiredAccuracy = kCLLocationAccuracyBest
                // API "un solo fix" (iOS 9+): entrega una posición y termina sola,
                // sin necesitar start/stopUpdatingLocation manual.
                manager.requestLocation()
                cont.invokeOnCancellation {
                    locationDelegate = null
                    manager.stopUpdatingLocation()
                }
            }
        }
    }

    private fun isAuthorized(status: CLAuthorizationStatus): Boolean =
        status == kCLAuthorizationStatusAuthorizedWhenInUse || status == kCLAuthorizationStatusAuthorizedAlways

    private fun CLLocation.toGeoLocation(): GeoLocation = coordinate.useContents {
        GeoLocation(
            latitud = latitude,
            longitud = longitude,
            precisionMetros = horizontalAccuracy.takeIf { it >= 0.0 },
            timestampEpochMs = (timestamp.timeIntervalSince1970 * 1000).toLong()
        )
    }
}
