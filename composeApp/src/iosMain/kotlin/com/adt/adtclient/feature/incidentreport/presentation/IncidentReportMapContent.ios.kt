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
import com.adt.adtclient.domain.model.incidentreport.ReporteResumen

/**
 * Sin mapa real en iOS todavía — decisión explícita del usuario (ver
 * IncidentReportMapContent.kt), no un placeholder "por completar después"
 * silencioso: el proyecto no tiene CocoaPods/SPM configurado para meter el
 * SDK nativo de Google Maps, y el target iOS ya tiene bugs de compilación
 * preexistentes sin relación con esto (ver memoria del proyecto).
 */
@Composable
actual fun ReportesMapaContent(
    reportes: List<ReporteResumen>,
    categoriasPorId: Map<Int, String>,
    onReporteClick: (ReporteResumen, categoriaNombre: String?) -> Unit,
    modifier: Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
    ) {
        Text("🗺️", style = MaterialTheme.typography.displayMedium)
        Text(
            "La vista de mapa todavía no está disponible en iOS",
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center
        )
        Text(
            "Usá \"Todos\" o \"Cerca de mí\" mientras tanto",
            style = MaterialTheme.typography.bodySmall,
            color = NeutralGray500,
            textAlign = TextAlign.Center
        )
    }
}
