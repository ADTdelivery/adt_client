package com.adt.adtclient.feature.vehiclehome.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.camera
import adtclient.composeapp.generated.resources.license_plate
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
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
import com.adt.adtclient.data.dto.RegisterPapeletaRequest
import com.adt.adtclient.domain.model.Papeleta
import org.jetbrains.compose.resources.painterResource

/**
 * Papeletas (spec 3.10) — pantallas NUEVAS (feature/vehiclehome), reusan
 * `PapeletasViewModel`/`Papeleta`/`RegisterPapeletaRequest` (capa de datos ya
 * existente, incluida la foto real vía base64 — a diferencia de
 * mantenimiento, este endpoint SÍ recibe la evidencia) — no reusan las
 * viejas `PapeletasScreen`/`CreatePapeletaScreen`.
 */
@Composable
fun TicketsListScreen(
    customerName: String,
    unreadCount: Int,
    uiState: UiState<List<Papeleta>>,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onCreateClick: () -> Unit,
    onRetry: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppHeader(customerName = customerName, onNotificationsClick = onNotificationsClick, onProfileClick = onProfileClick, isDark = true, unreadCount = unreadCount)

        when (uiState) {
            is UiState.Error -> ErrorFullScreen(message = uiState.message, onRetry = onRetry)
            is UiState.Loading, is UiState.Idle -> TicketsSkeleton()
            is UiState.Success -> {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(Modifier.height(4.dp))
                    Text("Papeletas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900)

                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(PurpleLight).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(painter = painterResource(Res.drawable.license_plate), contentDescription = null, modifier = Modifier.size(28.dp), colorFilter = ColorFilter.tint(PurpleAccent))
                        Spacer(Modifier.width(12.dp))
                        Text("Mantén tus papeletas al día", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
                    }

                    Button(
                        onClick = onCreateClick,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
                    ) {
                        Text("+ Registrar papeleta", fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(Modifier.height(4.dp))
                    Text("Historial (${uiState.data.size} registros)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)

                    if (uiState.data.isEmpty()) {
                        Text("Todavía no registraste ninguna papeleta.", style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
                    } else {
                        uiState.data.forEach { papeleta -> TicketRow(papeleta) }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun TicketRow(papeleta: Papeleta) {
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
            Text("N° ${papeleta.numero}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
            Text(papeleta.fecha, style = MaterialTheme.typography.labelSmall, color = NeutralGray600)
        }
        Text("S/ ${papeleta.monto}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
    }
}

@Composable
private fun TicketsSkeleton() {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Spacer(Modifier.height(20.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth(), height = 70.dp, shape = RoundedCornerShape(16.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth(), height = 48.dp, shape = RoundedCornerShape(14.dp))
        repeat(3) { ShimmerBox(modifier = Modifier.fillMaxWidth(), height = 60.dp, shape = RoundedCornerShape(14.dp)) }
    }
}

private sealed interface CreateTicketStep {
    data object Form : CreateTicketStep
    data class Success(val detalles: List<SubmissionDetailRow>) : CreateTicketStep
    data class Error(val mensaje: String) : CreateTicketStep
}

@Composable
fun CreateTicketScreen(
    vehicleId: Long,
    platformActions: PlatformActions,
    customerName: String,
    unreadCount: Int,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    registerPapeleta: (RegisterPapeletaRequest, onSuccess: () -> Unit, onError: (String) -> Unit) -> Unit,
    onVolverAlHistorial: () -> Unit
) {
    var numero by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf("") }
    var monto by remember { mutableStateOf("") }
    var evidencia by remember { mutableStateOf<String?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    var showPickerDialog by remember { mutableStateOf(false) }
    var step by remember { mutableStateOf<CreateTicketStep>(CreateTicketStep.Form) }

    fun enviar() {
        val evidenciaPath = evidencia ?: return
        val montoDouble = monto.replace(",", ".").toDoubleOrNull() ?: 0.0
        isUploading = true
        platformActions.readFileAsBase64(evidenciaPath) { base64 ->
            if (base64 == null) {
                isUploading = false
                step = CreateTicketStep.Error("No se pudo leer la imagen de evidencia")
                return@readFileAsBase64
            }
            val request = RegisterPapeletaRequest(
                numeroPapeleta = numero,
                fechaPapeleta = fecha,
                monto = montoDouble,
                idVehiculo = vehicleId,
                fotos = listOf(base64)
            )
            registerPapeleta(
                request,
                {
                    isUploading = false
                    step = CreateTicketStep.Success(
                        listOf(
                            SubmissionDetailRow("N° de papeleta", numero),
                            SubmissionDetailRow("Fecha", fecha),
                            SubmissionDetailRow("Monto", "S/ $montoDouble"),
                            SubmissionDetailRow("Evidencia", "1 foto adjunta")
                        )
                    )
                },
                { err ->
                    isUploading = false
                    step = CreateTicketStep.Error(err)
                }
            )
        }
    }

    when (val s = step) {
        is CreateTicketStep.Success -> SubmissionSuccessScreen(titulo = "Papeleta registrada", detalles = s.detalles, onVolver = onVolverAlHistorial)
        is CreateTicketStep.Error -> SubmissionErrorScreen(
            detalleTecnico = s.mensaje,
            onReintentar = { enviar() },
            onVolverAEditar = { step = CreateTicketStep.Form }
        )
        CreateTicketStep.Form -> {
            Column(modifier = Modifier.fillMaxSize()) {
                AppHeader(customerName = customerName, onNotificationsClick = onNotificationsClick, onProfileClick = onProfileClick, isDark = true, unreadCount = unreadCount)

                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(Modifier.height(4.dp))
                    Text("Registrar papeleta", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900)

                    OutlinedTextField(
                        value = numero,
                        onValueChange = { numero = it },
                        label = { Text("Número de papeleta") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurpleAccent)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = fecha,
                            onValueChange = { fecha = it },
                            label = { Text("Fecha") },
                            placeholder = { Text("AAAA-MM-DD") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurpleAccent)
                        )
                        OutlinedTextField(
                            value = monto,
                            onValueChange = { value -> if (value.matches(Regex("^\\d*\\.?\\d*$"))) monto = value },
                            label = { Text("Monto") },
                            leadingIcon = { Text("S/", color = NeutralGray600) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurpleAccent)
                        )
                    }

                    EvidenciaPickerTicket(imagePath = evidencia, onPickerClick = { showPickerDialog = true })

                    Button(
                        onClick = { enviar() },
                        enabled = numero.isNotBlank() && fecha.isNotBlank() && monto.isNotBlank() && evidencia != null && !isUploading,
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
                    ) {
                        Text(if (isUploading) "Subiendo…" else "Subir papeleta", fontWeight = FontWeight.SemiBold)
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
                        }) { Text("Cámara") }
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
private fun EvidenciaPickerTicket(imagePath: String?, onPickerClick: () -> Unit) {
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
                Text("Galería o cámara", style = MaterialTheme.typography.bodyMedium, color = NeutralGray600)
            }
        }
    }
}
