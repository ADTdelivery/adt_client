package com.adt.adtclient.feature.incidentreport.presentation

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
 * Sin mapa en vivo real en iOS todavía — mismo motivo/precedente que
 * `ReportesMapaContent` (ver `UbicacionMapaContent.kt`): el proyecto no tiene
 * CocoaPods/SPM configurado para meter el SDK nativo de Google Maps.
 */
@Composable
actual fun UbicacionMapaEnVivo(
    latitud: Double,
    longitud: Double,
    precisionMetros: Double?,
    modifier: Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
    ) {
        Text("🗺️", style = MaterialTheme.typography.displaySmall)
        Text(
            "Mapa en vivo no disponible en iOS todavía",
            style = MaterialTheme.typography.labelMedium,
            color = NeutralGray500,
            textAlign = TextAlign.Center
        )
    }
}
