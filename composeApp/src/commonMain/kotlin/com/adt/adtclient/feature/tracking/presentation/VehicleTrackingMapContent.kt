package com.adt.adtclient.feature.tracking.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Mapa con la posición en vivo del vehículo (WebSocket de Traccar, ver
 * VehicleTrackingViewModel): marcador animado, círculo de precisión
 * (`accuracy`), polyline del recorrido reciente y barra de escala — mismo
 * patrón `expect`/`actual` que
 * [com.adt.adtclient.feature.incidentreport.presentation.ReportesMapaContent]
 * — ver ese archivo para el porqué (solo Android tiene Google Maps Compose
 * disponible en este proyecto; iOS no tiene SDK de mapas ni CocoaPods/SPM
 * configurado).
 *
 * @param recenterTick se incrementa cada vez que el usuario toca el botón
 *   "recentrar" (columna de íconos flotante) — la implementación Android lo
 *   observa con `LaunchedEffect` para animar la cámara de vuelta al
 *   vehículo. No es un booleano porque dos toques seguidos deben disparar la
 *   animación dos veces aunque el valor "lógico" (recentrar) sea el mismo.
 * @param routeVisible oculta la polyline del recorrido sin perder los puntos
 *   acumulados en el ViewModel — toggle del ícono "ojo".
 */
@Composable
expect fun VehicleTrackingMapContent(
    hasPosition: Boolean,
    latitude: Double,
    longitude: Double,
    accuracy: Double,
    routePoints: List<RoutePoint>,
    routeVisible: Boolean,
    recenterTick: Int,
    modifier: Modifier = Modifier
)
