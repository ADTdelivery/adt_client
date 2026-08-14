package com.adt.adtclient.feature.incidentreport.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.NeutralWhite

/** Sin reproductor real en iOS todavía — ver la nota en IncidentReportVideoPlayer.kt (alcance, no una limitación técnica de la plataforma). */
@Composable
actual fun VideoPlayerContent(
    url: String,
    onAbrirExterno: () -> Unit,
    modifier: Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text("🎥", style = MaterialTheme.typography.displayMedium)
        Text(
            "La reproducción de video todavía no está disponible en iOS",
            style = MaterialTheme.typography.titleSmall,
            color = NeutralWhite,
            textAlign = TextAlign.Center
        )
        Button(onClick = onAbrirExterno, colors = ButtonDefaults.buttonColors(containerColor = Brand700)) {
            Text("Abrir en el navegador")
        }
    }
}
