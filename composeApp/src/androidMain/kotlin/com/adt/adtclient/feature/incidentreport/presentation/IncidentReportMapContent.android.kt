package com.adt.adtclient.feature.incidentreport.presentation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.adt.adtclient.domain.model.incidentreport.EstadoReporte
import com.adt.adtclient.domain.model.incidentreport.ReporteResumen

// Lima, Perú — mismo criterio que el resto de la app (soles como moneda en
// CreatePapeletaScreen, etc.): centro razonable cuando todavía no hay pines
// que mirar (sin filtros aplicados, o mientras carga el primer lote).
private val CENTRO_POR_DEFECTO = LatLng(-12.0464, -77.0428)
private const val ZOOM_POR_DEFECTO = 11f

private fun EstadoReporte.aHueDeMarcador(): Float = when (this) {
    EstadoReporte.PENDIENTE -> BitmapDescriptorFactory.HUE_ORANGE
    EstadoReporte.ASIGNADO, EstadoReporte.EN_ATENCION, EstadoReporte.REASIGNADO -> BitmapDescriptorFactory.HUE_VIOLET
    EstadoReporte.RESUELTO -> BitmapDescriptorFactory.HUE_GREEN
    EstadoReporte.DESCARTADO, EstadoReporte.FALSO_REPORTE, EstadoReporte.DESCONOCIDO -> BitmapDescriptorFactory.HUE_RED
}

@Composable
actual fun ReportesMapaContent(
    reportes: List<ReporteResumen>,
    categoriasPorId: Map<Int, String>,
    onReporteClick: (ReporteResumen, categoriaNombre: String?) -> Unit,
    modifier: Modifier
) {
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(CENTRO_POR_DEFECTO, ZOOM_POR_DEFECTO)
    }
    var mapaListo by remember { mutableStateOf(false) }

    // Encuadra todos los pines apenas hay datos (o cambian por un filtro) —
    // solo una vez el mapa terminó de cargar, si no `newLatLngBounds` tira
    // "Map size can't be 0" porque todavía no tiene un tamaño de layout real.
    LaunchedEffect(reportes, mapaListo) {
        if (!mapaListo || reportes.isEmpty()) return@LaunchedEffect
        runCatching {
            if (reportes.size == 1) {
                val unico = reportes.first()
                cameraPositionState.animate(
                    CameraUpdateFactory.newLatLngZoom(LatLng(unico.latitud, unico.longitud), 15f)
                )
            } else {
                val bounds = LatLngBounds.Builder().apply {
                    reportes.forEach { include(LatLng(it.latitud, it.longitud)) }
                }.build()
                cameraPositionState.animate(CameraUpdateFactory.newLatLngBounds(bounds, 120))
            }
        }
    }

    GoogleMap(
        modifier = modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState,
        onMapLoaded = { mapaListo = true }
    ) {
        reportes.forEach { reporte ->
            val categoriaNombre = categoriasPorId[reporte.categoriaId]
            Marker(
                state = MarkerState(position = LatLng(reporte.latitud, reporte.longitud)),
                title = categoriaNombre ?: "Reporte",
                snippet = reporte.estado.label(),
                icon = BitmapDescriptorFactory.defaultMarker(reporte.estado.aHueDeMarcador()),
                onClick = {
                    onReporteClick(reporte, categoriaNombre)
                    true // consumido acá — no mostramos el info window por defecto, abrimos el bottom sheet
                }
            )
        }
    }
}
