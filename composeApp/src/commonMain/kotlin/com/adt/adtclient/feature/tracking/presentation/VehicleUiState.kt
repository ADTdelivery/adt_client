package com.adt.adtclient.feature.tracking.presentation

/** Un punto del recorrido reciente (últimos 10 min) para dibujar la polyline. */
data class RoutePoint(val lat: Double, val lng: Double)

/**
 * Estado único expuesto por `VehicleTrackingViewModel.uiState`
 * (`StateFlow<VehicleUiState>`, sin envolver en `UiState<T>` como el resto
 * de la app) — pedido explícito del rediseño. Todos los campos de Traccar
 * salen de `VehiclePosition` (ver domain/model); `isOnline`/
 * `lastUpdateAgoText`/`stoppedDurationText` son derivados en el ViewModel a
 * partir de `fixTime`/`isMoving` con un ticker de 1s, no vienen directo del
 * dominio — se agregan acá porque la UI (badge, "Actualizado hace Xs",
 * "Detenido hace Xs") los necesita ya formateados.
 */
data class VehicleUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,

    val vehicleName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val speed: Double = 0.0, // km/h
    val course: Float = 0f,
    val accuracy: Double = 0.0,
    val fixTime: String = "",
    val isMoving: Boolean = false,
    val ignition: Boolean? = null,
    val satellites: Int? = null,
    val address: String? = null,
    val odometer: Double? = null, // metros
    val distance: Double? = null, // metros (del día)
    val totalDistance: Double? = null, // metros
    val engineHours: Double? = null, // ms acumulados, ver formatEngineHours
    val battery: Double? = null,
    val power: Double? = null,
    val routePoints: List<RoutePoint> = emptyList(),

    val hasPosition: Boolean = false,
    val isOnline: Boolean = false,
    // false cuando lo que se está mostrando es la última posición conocida
    // pero con `valid:false` de Traccar (GPS sin fix de calidad, a veces de
    // días de antigüedad) — ver VehiclePosition.isValid. La UI lo usa para
    // el badge "Señal débil" en vez de "En línea"/"Sin conexión".
    val isPositionValid: Boolean = true,
    val lastUpdateAgoText: String = "",
    val stoppedDurationText: String? = null
)
