package com.adt.adtclient.feature.tracking.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.ui.theme.NeutralGray500

/**
 * Sin mapa real en iOS todavía — mismo motivo y misma decisión explícita del
 * usuario que en ReportesMapaContent.ios.kt (sin SDK de mapas ni CocoaPods/
 * SPM configurado en este target).
 */
@Composable
actual fun VehicleTrackingMapContent(
    hasPosition: Boolean,
    latitude: Double,
    longitude: Double,
    accuracy: Double,
    routePoints: List<RoutePoint>,
    routeVisible: Boolean,
    recenterTick: Int,
    modifier: Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
    ) {
        Text("🗺️", style = MaterialTheme.typography.displayMedium)
        Text(
            "El mapa de rastreo todavía no está disponible en iOS",
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center
        )
        if (hasPosition) {
            Text(
                "Última posición: $latitude, $longitude",
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGray500,
                textAlign = TextAlign.Center
            )
        }
    }
}
