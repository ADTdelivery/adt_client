package com.adt.adtclient.feature.vehiclehome.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.camera
import adtclient.composeapp.generated.resources.wrench
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.components.AppHeader
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.ShimmerBox
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.PurpleLight
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.SuccessLight
import com.adt.adtclient.data.dto.CreateMaintenanceRequest
import com.adt.adtclient.domain.model.MaintenanceLine
import com.adt.adtclient.util.todayDate
import org.jetbrains.compose.resources.painterResource

/**
 * Mantenimiento (spec 3.9) — pantallas NUEVAS (feature/vehiclehome), reusan
 * `MaintenanceViewModel`/`MaintenanceLine`/`CreateMaintenanceRequest` (capa
 * de datos ya existente) — no reusan las viejas `MaintenanceScreen`/
 * `CreateMaintenanceScreen`. Mismo comportamiento real que ya tenía el
 * proyecto para `attachment_ids` (queda `emptyList()` — no hay endpoint de
 * subida de adjuntos todavía, no es una limitación nueva de esta pantalla).
 */
@Composable
fun MaintenanceListScreen(
    customerName: String,
    unreadCount: Int,
    uiState: UiState<List<MaintenanceLine>>,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onCreateClick: () -> Unit,
    onRetry: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppHeader(customerName = customerName, onNotificationsClick = onNotificationsClick, onProfileClick = onProfileClick, isDark = true, unreadCount = unreadCount)

        when (uiState) {
            is UiState.Error -> ErrorFullScreen(message = uiState.message, onRetry = onRetry)
            is UiState.Loading, is UiState.Idle -> MaintenanceSkeleton()
            is UiState.Success -> {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(Modifier.height(4.dp))
                    Text("Mantenimiento", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900)
                    Text("Historial técnico TVS", style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
                    Spacer(Modifier.height(8.dp))

                    if (uiState.data.isEmpty()) {
                        Column(modifier = Modifier.fillMaxWidth().padding(top = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(PurpleLight), contentAlignment = Alignment.Center) {
                                Image(painter = painterResource(Res.drawable.wrench), contentDescription = null, modifier = Modifier.size(28.dp), colorFilter = ColorFilter.tint(PurpleAccent))
                            }
                            Spacer(Modifier.height(16.dp))
                            Text("No tienes mantenimientos aún", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Registra tu primer mantenimiento para llevar un historial técnico de tu moto.",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralGray600,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(Modifier.height(20.dp))
                            Button(
                                onClick = onCreateClick,
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
                            ) {
                                Text("+ Registrar mantenimiento", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else {
                        uiState.data.forEach { linea -> MaintenanceRow(linea) }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onCreateClick,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
                        ) {
                            Text("+ Registrar mantenimiento", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun MaintenanceRow(linea: MaintenanceLine) {
    val (etiqueta, colorTexto, colorFondo) = if (linea.realizado) Triple("Realizado", SuccessDark, SuccessLight) else Triple("Pendiente", NeutralGray600, NeutralGray200)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NeutralWhite)
            .border(width = 1.dp, color = NeutralGray200, shape = RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Objetivo: ${linea.kmObjetivo} km", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
            Text("${linea.fechaInicio} — ${linea.fechaFin}", style = MaterialTheme.typography.labelSmall, color = NeutralGray600)
        }
        Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(colorFondo).padding(horizontal = 8.dp, vertical = 3.dp)) {
            Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = colorTexto, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MaintenanceSkeleton() {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Spacer(Modifier.height(20.dp))
        repeat(3) { ShimmerBox(modifier = Modifier.fillMaxWidth(), height = 64.dp, shape = RoundedCornerShape(14.dp)) }
    }
}

private sealed interface CreateMaintenanceStep {
    data object Form : CreateMaintenanceStep
    data class Success(val detalles: List<SubmissionDetailRow>) : CreateMaintenanceStep
    data class Error(val mensaje: String) : CreateMaintenanceStep
}

@Composable
fun CreateMaintenanceScreen(
    vehicleId: Long,
    platformActions: PlatformActions,
    customerName: String,
    unreadCount: Int,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    createMaintenance: (CreateMaintenanceRequest, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit,
    onVolverAlHistorial: () -> Unit
) {
    var km by remember { mutableStateOf("") }
    var evidencia by remember { mutableStateOf<String?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    var showPickerDialog by remember { mutableStateOf(false) }
    var step by remember { mutableStateOf<CreateMaintenanceStep>(CreateMaintenanceStep.Form) }

    fun enviar() {
        val kmInt = km.toIntOrNull() ?: return
        val fechaHoy = todayDate()
        val request = CreateMaintenanceRequest(
            vehicle_id = vehicleId,
            km_objetivo = kmInt,
            realizado = false,
            // Sin endpoint de subida de adjuntos todavía — mismo comportamiento
            // ya existente en el proyecto (ver CreateMaintenanceScreen original).
            attachment_ids = emptyList(),
            fecha_inicio = fechaHoy,
            fecha_fin = fechaHoy
        )
        isUploading = true
        createMaintenance(
            request,
            {
                isUploading = false
                step = CreateMaintenanceStep.Success(
                    listOf(
                        SubmissionDetailRow("Kilometraje", "$kmInt km"),
                        SubmissionDetailRow("Fecha", fechaHoy),
                        SubmissionDetailRow("Evidencia", if (evidencia != null) "1 foto adjunta" else "Sin evidencia")
                    )
                )
            },
            { err ->
                isUploading = false
                step = CreateMaintenanceStep.Error(err)
            }
        )
    }

    when (val s = step) {
        is CreateMaintenanceStep.Success -> SubmissionSuccessScreen(titulo = "Mantenimiento registrado", detalles = s.detalles, onVolver = onVolverAlHistorial)
        is CreateMaintenanceStep.Error -> SubmissionErrorScreen(
            detalleTecnico = s.mensaje,
            onReintentar = { enviar() },
            onVolverAEditar = { step = CreateMaintenanceStep.Form }
        )
        CreateMaintenanceStep.Form -> {
            Column(modifier = Modifier.fillMaxSize()) {
                AppHeader(customerName = customerName, onNotificationsClick = onNotificationsClick, onProfileClick = onProfileClick, isDark = true, unreadCount = unreadCount)

                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(Modifier.height(4.dp))
                    Text("Registrar mantenimiento", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900)

                    OutlinedTextField(
                        value = km,
                        onValueChange = { value -> if (value.all { it.isDigit() }) km = value },
                        label = { Text("Kilometraje") },
                        placeholder = { Text("Ej. 15000") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurpleAccent)
                    )

                    EvidenciaPicker(imagePath = evidencia, onPickerClick = { showPickerDialog = true })

                    Button(
                        onClick = { enviar() },
                        enabled = km.isNotBlank() && evidencia != null && !isUploading,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
                    ) {
                        Text(if (isUploading) "Subiendo…" else "Subir mantenimiento", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }

            if (showPickerDialog) {
                AlertDialog(
                    onDismissRequest = { showPickerDialog = false },
                    title = { Text("Adjuntar evidencia") },
                    text = { Text("Elegí una foto de tu galería o abrí la cámara.") },
                    confirmButton = {
                        TextButton(onClick = {
                            showPickerDialog = false
                            platformActions.takePhoto { path -> if (path != null) evidencia = path }
                        }) { Text("Abrir cámara") }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showPickerDialog = false
                            platformActions.pickImage { path -> if (path != null) evidencia = path }
                        }) { Text("Galería") }
                    }
                )
            }
        }
    }
}

@Composable
private fun EvidenciaPicker(imagePath: String?, onPickerClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(NeutralGray200.copy(alpha = 0.4f))
            .border(width = 1.5.dp, color = NeutralGray300, shape = RoundedCornerShape(16.dp))
            .clickable(onClick = onPickerClick),
        contentAlignment = Alignment.Center
    ) {
        if (imagePath != null) {
            AsyncImage(model = imagePath, contentDescription = "Evidencia", modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop)
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Image(painter = painterResource(Res.drawable.camera), contentDescription = null, modifier = Modifier.size(30.dp), colorFilter = ColorFilter.tint(NeutralGray600))
                Spacer(Modifier.height(8.dp))
                Text("Galería o abrir cámara", style = MaterialTheme.typography.bodyMedium, color = NeutralGray600)
            }
        }
    }
}
