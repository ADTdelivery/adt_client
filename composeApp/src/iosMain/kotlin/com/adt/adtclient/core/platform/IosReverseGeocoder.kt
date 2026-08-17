package com.adt.adtclient.core.platform

/**
 * Sin geocodificación real en iOS todavía — mismo criterio que el mapa de
 * rastreo (VehicleTrackingMapContent.ios.kt): esta pantalla no tiene versión
 * real en ese target, solo un placeholder informativo. Implementar con
 * `CLGeocoder` si algún día se agrega el mapa real a iOS.
 */
class IosReverseGeocoder : ReverseGeocoder {
    override suspend fun reverseGeocode(lat: Double, lng: Double): String? = null
}
