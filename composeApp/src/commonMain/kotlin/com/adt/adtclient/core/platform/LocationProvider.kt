package com.adt.adtclient.core.platform

/** Un solo fix de GPS — no hay tracking continuo en este flujo. */
data class GeoLocation(
    val latitud: Double,
    val longitud: Double,
    val precisionMetros: Double?,
    val timestampEpochMs: Long
)

/**
 * Captura de ubicación para el flujo de reportes de incidentes
 * (app-logica-movil-kmp.md, secc. 3 paso 1: latitud/longitud/precisionMetros/
 * fechaCapturaUbicacion, todos capturados "por GPS... en el momento de la
 * captura"). Implementado por plataforma: Android usa `LocationManager`
 * (sin dependencia de Play Services, que el proyecto no tiene agregada), iOS
 * usa `CLLocationManager`.
 */
interface LocationProvider {
    fun hasPermission(): Boolean

    /** Dispara el diálogo nativo del SO si hace falta; entrega el resultado por callback. */
    fun requestPermission(onResult: (granted: Boolean) -> Unit)

    /**
     * true si el servicio de ubicación del sistema (GPS o red) está prendido.
     * Con permiso concedido pero esto en false, [getCurrentLocation] siempre
     * devuelve null de inmediato — sirve para diferenciar ese caso ("andá a
     * Configuración y activá la ubicación") de un timeout esperando un fix
     * real (sin señal, típicamente en interiores).
     */
    fun isLocationServiceEnabled(): Boolean

    /** Un solo fix de ubicación; null si no hay permiso, el GPS está apagado, o hay timeout. */
    suspend fun getCurrentLocation(): GeoLocation?
}
