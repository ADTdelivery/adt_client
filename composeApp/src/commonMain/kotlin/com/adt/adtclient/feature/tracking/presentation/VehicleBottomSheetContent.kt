package com.adt.adtclient.feature.tracking.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.call
import adtclient.composeapp.generated.resources.location
import adtclient.composeapp.generated.resources.tuk_tuk
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.PurpleDark900
import org.jetbrains.compose.resources.painterResource

/**
 * Contenido del `BottomSheetScaffold` inspirado en `gps.jpeg` (captura de
 * referencia del usuario): pills de estado, conductor, dirección, acciones,
 * resumen de viaje y detalle técnico. Todo lo que la referencia mostraba y
 * NO tenemos como dato real de Traccar se adaptó a algo equivalente que sí
 * tenemos, en vez de inventar:
 * - La referencia trae un conductor asignado (foto, chat, llamada) — Traccar
 *   no manda esa info por este flujo, así que la fila queda en estado "sin
 *   asignar" con las acciones deshabilitadas (mismo aspecto visual, sin
 *   fingir datos).
 * - La referencia trae un gráfico de horas Running/Stop/Idle/Inactive — eso
 *   sale de reportes históricos de Traccar (endpoint aparte, no del stream
 *   de posiciones en vivo que consume esta pantalla), así que NO se incluye;
 *   en su lugar el resumen de viaje muestra distancia total/del día y tiempo
 *   detenido, que sí son datos reales de la posición actual.
 * - "Find Near By"/"Add Geofence" no tienen backend en esta integración —
 *   se reemplazan por "Cómo llegar" y "Copiar ubicación" (ambos
 *   implementables con lo que ya expone PlatformActions).
 */
@Composable
fun VehicleBottomSheetContent(
    state: VehicleUiState,
    onOpenDirections: () -> Unit,
    onOpenStreetView: () -> Unit,
    onCopyLocation: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp)) {
        if (!state.hasPosition) {
            Text(
                text = "Esperando la primera posición del vehículo…",
                fontSize = 13.sp,
                color = NeutralGray500
            )
            Spacer(modifier = Modifier.height(24.dp))
            return@Column
        }

        StatusPillsRow(state)

        SectionDivider()
        DriverRow()

        SectionDivider()
        AddressRow(state.address)

        Spacer(modifier = Modifier.height(14.dp))
        ActionButtonsRow(
            onOpenDirections = onOpenDirections,
            onOpenStreetView = onOpenStreetView,
            onCopyLocation = onCopyLocation
        )

        SectionDivider()
        TripSummaryRow(state)

        val technicalRows = buildList {
            add("Latitud" to state.latitude.toCoordText())
            add("Longitud" to state.longitude.toCoordText())
            add("Hora de la posición" to formatFixTimeDisplay(state.fixTime))
            add(
                "Motor" to when (state.ignition) {
                    true -> "Encendido"
                    false -> "Apagado"
                    null -> "No disponible"
                }
            )
            state.stoppedDurationText?.let { add("Tiempo detenido" to it) }
            state.satellites?.let { add("Satélites GPS" to "$it") }
            formatEngineHours(state.engineHours)?.let { add("Horas del motor" to it) }
        }
        SectionDivider()
        SectionTitle("Detalle técnico")
        technicalRows.forEach { (label, value) -> InfoRow(label, value) }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

/** Señal / Corriente externa / Encendido / Batería — igual a los 4 chips de gps.jpeg. */
@Composable
private fun StatusPillsRow(state: VehicleUiState) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatusPill(emoji = "📶", label = if (state.isOnline) "Señal" else "Sin señal", active = state.isOnline)
        StatusPill(emoji = "🔌", label = state.power?.let { "${it} V" } ?: "—", active = state.power != null && state.power > 0)
        StatusPill(emoji = "🔑", label = if (state.ignition == true) "Encendido" else "Apagado", active = state.ignition == true)
        StatusPill(
            emoji = "🔋",
            label = state.battery?.let { "${it.toInt()}%" } ?: "—",
            active = state.battery != null && state.battery > 20,
            isWarning = state.battery != null && state.battery <= 20
        )
    }
}

@Composable
private fun StatusPill(emoji: String, label: String, active: Boolean, isWarning: Boolean = false) {
    val color = when {
        isWarning -> Color(0xFFD93025)
        active -> Color(0xFF34A853)
        else -> NeutralGray500
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, fontSize = 13.sp)
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = color)
    }
}

/** Sin dato real de conductor en este flujo de Traccar — estado "sin asignar", acciones apagadas. */
@Composable
private fun DriverRow() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(NeutralGray500.copy(alpha = 0.25f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "—", color = NeutralGray500, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "Sin conductor asignado",
            fontSize = 13.sp,
            color = NeutralGray500,
            modifier = Modifier.weight(1f)
        )
        Text(text = "💬", fontSize = 18.sp, modifier = Modifier.alpha(0.3f))
        Spacer(modifier = Modifier.width(14.dp))
        Image(
            painter = painterResource(Res.drawable.call),
            contentDescription = null,
            colorFilter = ColorFilter.tint(NeutralGray500),
            modifier = Modifier.size(18.dp).alpha(0.3f)
        )
    }
}

@Composable
private fun AddressRow(address: String?) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Image(
            painter = painterResource(Res.drawable.location),
            contentDescription = null,
            colorFilter = ColorFilter.tint(PurpleDark900),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = address ?: "Resolviendo dirección…",
            fontSize = 13.sp,
            color = PurpleDark900,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun ActionButtonsRow(
    onOpenDirections: () -> Unit,
    onOpenStreetView: () -> Unit,
    onCopyLocation: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ActionButton("🧭", "Cómo llegar", onOpenDirections, Modifier.weight(1f))
        ActionButton("🧍", "Street View", onOpenStreetView, Modifier.weight(1f))
        ActionButton("📋", "Copiar", onCopyLocation, Modifier.weight(1f))
    }
}

@Composable
private fun ActionButton(emoji: String, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(PurpleDark900.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = emoji, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = PurpleDark900)
    }
}

/** Bandera → recorrido punteado → vehículo + distancia total, más distancia del día. Réplica del panel inferior de gps.jpeg, sin el gráfico de horas que no tenemos. */
@Composable
private fun TripSummaryRow(state: VehicleUiState) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🏁", fontSize = 16.sp)
            Box(
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .width(1.dp)
                    .height(22.dp)
                    .background(NeutralGray500.copy(alpha = 0.4f))
            )
            Image(
                painter = painterResource(Res.drawable.tuk_tuk),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "Distancia total", fontSize = 11.sp, color = NeutralGray500)
            Text(
                text = formatDistanceMeters(state.totalDistance) ?: "—",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PurpleDark900
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            StatMini("Hoy", formatDistanceMeters(state.distance) ?: "—")
            Spacer(modifier = Modifier.height(6.dp))
            StatMini("Detenido", state.stoppedDurationText ?: "0s")
        }
    }
}

@Composable
private fun StatMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.End) {
        Text(text = label, fontSize = 10.sp, color = NeutralGray500)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PurpleDark900)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = PurpleDark900,
        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SectionDivider() {
    HorizontalDivider(modifier = Modifier.padding(top = 8.dp), color = NeutralGray500.copy(alpha = 0.15f))
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(text = label, fontSize = 14.sp, color = NeutralGray500, modifier = Modifier.weight(1f))
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = PurpleDark900)
    }
}

// 6 decimales alcanza y sobra de precisión para lat/lng — truncado por
// string (no redondeo) para no depender de String.format en commonMain.
private fun Double.toCoordText(): String {
    val text = toString()
    val dot = text.indexOf('.')
    return if (dot == -1) text else text.substring(0, minOf(text.length, dot + 7))
}
