package com.adt.adtclient.domain.model

/**
 * Posición en vivo de un vehículo rastreado por Traccar — reemplaza a
 * `VehicleLocation` (solo lat/lng/course) con el objeto `Position` completo
 * que pide el rediseño de la pantalla "Ubicación del Vehículo". Todos los
 * campos de `attributes` son nullable: cada dispositivo Traccar reporta un
 * subconjunto distinto según su protocolo (ver TraccarAttributesDto).
 *
 * `speedKmh` ya viene convertido desde nudos (unidad fija del protocolo
 * Traccar) — ver TraccarRepositoryImpl.
 */
data class VehiclePosition(
    val deviceId: Long,
    val lat: Double,
    val lng: Double,
    val altitude: Double,
    val speedKmh: Double,
    val course: Float,
    val accuracy: Double,
    /** ISO-8601 crudo tal como lo manda Traccar — se parsea/formatea en la capa de presentación. */
    val fixTime: String,
    val isMoving: Boolean?,
    val ignition: Boolean?,
    val satellites: Int?,
    val odometerMeters: Double?,
    val distanceMeters: Double?,
    val totalDistanceMeters: Double?,
    val engineHoursMs: Double?,
    val battery: Double?,
    val power: Double?,
    // `valid` de Traccar: false cuando el fix GPS que originó esta posición
    // no tenía suficiente calidad (pocos satélites, etc.) — puede seguir
    // siendo la ÚLTIMA posición conocida del dispositivo (ej. GPS apagado
    // hace días), así que ya no se descarta en TraccarRepositoryImpl: se
    // muestra igual pero la UI la marca como "señal débil" en vez de dejar
    // el mapa cargando para siempre sin nada que mostrar.
    val isValid: Boolean
)
