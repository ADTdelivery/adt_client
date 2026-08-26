package com.adt.adtclient.feature.incidentreport.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Mapa en vivo de "Ubicación" en `CreateIncidentReportScreen` (spec pedida
 * explícitamente por el usuario, 2026-08-20: Google Maps Compose embebido con
 * marcador + círculo de precisión + FAB para recentrar — reemplaza al mapa
 * estático (`NetworkConstants.staticMapUrl` + `AsyncImage`) que este mismo
 * formulario usaba hasta ahora).
 *
 * `expect`/`actual` en vez del patrón de interfaz+Koin — mismo motivo y
 * mismo precedente que `ReportesMapaContent` (`IncidentReportMapContent.kt`)
 * y `CamaraEnVivoContent` (`IncidentReportCameraContent.kt`): alcanza con una
 * función `@Composable`, no hace falta un objeto inyectable.
 *
 * Solo Android tiene mapa real (Google Maps Compose, misma dependencia
 * `maps-compose` ya usada por `ReportesMapaContent`) — iOS no tiene
 * CocoaPods/SPM configurado para meter el SDK nativo de Google Maps, mismo
 * motivo documentado para `ReportesMapaContent`. La `actual` de iOS es un
 * placeholder informativo, no un mapa real.
 */
@Composable
expect fun UbicacionMapaEnVivo(
    latitud: Double,
    longitud: Double,
    precisionMetros: Double?,
    modifier: Modifier = Modifier
)
