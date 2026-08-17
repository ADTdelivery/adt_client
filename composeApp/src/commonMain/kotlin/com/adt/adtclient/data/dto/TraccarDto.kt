package com.adt.adtclient.data.dto

import kotlinx.serialization.Serializable

/**
 * Forma del mensaje JSON que manda el WebSocket de Traccar (URL dinámica,
 * ver `TraccarCredentials.traccarWsUrl` en API-traccar-credentials.md). El
 * servidor también manda mensajes sin "positions" (p. ej. `{}` de keep-alive,
 * o solo "devices") — de ahí el default null en vez de exigir el campo,
 * réplica de TraccarEventMapper.mapPositions en adt_capture pero con
 * kotlinx.serialization en vez de org.json (no disponible en iOS).
 */
@Serializable
data class TraccarSocketMessageDto(
    val positions: List<TraccarPositionDto>? = null
)

/**
 * Objeto `Position` real de Traccar (no solo lat/lng/course como antes) —
 * campos pedidos por el rediseño de la pantalla de Ubicación del Vehículo.
 * `speed` viaja en **nudos** (protocolo fijo de Traccar, no configurable) —
 * la conversión a km/h vive en TraccarRepositoryImpl, no acá.
 */
@Serializable
data class TraccarPositionDto(
    val deviceId: Long,
    val latitude: Double,
    val longitude: Double,
    val altitude: Double = 0.0,
    val speed: Double = 0.0,
    val course: Double = 0.0,
    val accuracy: Double = 0.0,
    val fixTime: String = "",
    val valid: Boolean = false,
    val outdated: Boolean = false,
    val attributes: TraccarAttributesDto = TraccarAttributesDto()
)

/**
 * `attributes` es el "cajón de sastre" de Traccar: cada dispositivo reporta
 * un subconjunto distinto según lo que soporte su protocolo/firmware, así
 * que TODO acá es opcional — nunca asumir que un campo va a venir.
 */
@Serializable
data class TraccarAttributesDto(
    val motion: Boolean? = null,
    val ignition: Boolean? = null,
    val sat: Int? = null,
    val odometer: Double? = null,
    val distance: Double? = null,
    val totalDistance: Double? = null,
    val hours: Double? = null,
    val battery: Double? = null,
    val power: Double? = null
)
