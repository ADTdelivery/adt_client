package com.adt.adtclient.feature.vehiclehome.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.ui.theme.ErrorBg
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.SuccessLight

/**
 * Estados genéricos y reutilizables de "envío de formulario" (spec 3.12) —
 * usados tanto por `CreateMaintenanceScreen` como por `CreateTicketScreen`
 * (y cualquier form futuro). Se invocan como un simple cambio de contenido
 * DENTRO del composable del formulario (no como rutas propias del NavHost):
 * así "Reintentar" reenvía el mismo payload y "Volver y editar" vuelve al
 * formulario con los campos intactos, sin depender de cómo Navigation
 * Compose preserva (o no) el estado entre rutas — el estado nunca sale del
 * mismo composable.
 */
data class SubmissionDetailRow(val label: String, val value: String)

@Composable
fun SubmissionSuccessScreen(
    titulo: String,
    detalles: List<SubmissionDetailRow>,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier,
    subtitulo: String = "Se agregó a tu historial correctamente.",
    textoBoton: String = "Volver al historial"
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Box(
            modifier = Modifier.size(72.dp).clip(CircleShape).background(SuccessLight),
            contentAlignment = Alignment.Center
        ) {
            Text("✓", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = SuccessDark)
        }
        Spacer(Modifier.height(20.dp))
        Text(titulo, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = NeutralGray600, textAlign = TextAlign.Center)

        Spacer(Modifier.height(28.dp))
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(NeutralWhite).padding(18.dp)) {
            detalles.forEachIndexed { index, fila ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(fila.label, style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
                    Text(fila.value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = NeutralGray900, textAlign = TextAlign.End)
                }
            }
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth().height(48.dp).padding(bottom = 24.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
        ) {
            Text(textoBoton, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun SubmissionErrorScreen(
    detalleTecnico: String,
    onReintentar: () -> Unit,
    onVolverAEditar: () -> Unit,
    modifier: Modifier = Modifier,
    subtitulo: String = "Revisa tu conexión a internet e intenta nuevamente."
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Box(
            modifier = Modifier.size(72.dp).clip(CircleShape).background(ErrorBg),
            contentAlignment = Alignment.Center
        ) {
            Text("✕", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = ErrorDark)
        }
        Spacer(Modifier.height(20.dp))
        Text("No se pudo registrar", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = NeutralGray600, textAlign = TextAlign.Center)

        Spacer(Modifier.height(24.dp))
        // Detalle técnico del error — para soporte, no necesariamente para el
        // usuario final (spec 3.12).
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(ErrorBg).padding(14.dp)) {
            Text("Detalle técnico", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ErrorDark)
            Spacer(Modifier.height(4.dp))
            Text(detalleTecnico, style = MaterialTheme.typography.bodySmall, color = ErrorDark)
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = onReintentar,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
        ) {
            Text("Reintentar", fontWeight = FontWeight.SemiBold)
        }
        TextButton(onClick = onVolverAEditar, modifier = Modifier.padding(vertical = 8.dp, horizontal = 0.dp).padding(bottom = 16.dp)) {
            Text("Volver y editar", color = PurpleAccent)
        }
    }
}
