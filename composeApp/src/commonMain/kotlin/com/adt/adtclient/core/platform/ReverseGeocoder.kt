package com.adt.adtclient.core.platform

/**
 * Geocodificación inversa (lat/lng → dirección legible) para la sección
 * "Ubicación" del bottom sheet de rastreo GPS (ver VehicleTrackingViewModel).
 * Mismo patrón interfaz+Koin por plataforma que [LocationProvider].
 */
interface ReverseGeocoder {
    /** Dirección legible, o null si no se pudo resolver (sin red, sin resultados, etc). */
    suspend fun reverseGeocode(lat: Double, lng: Double): String?
}
