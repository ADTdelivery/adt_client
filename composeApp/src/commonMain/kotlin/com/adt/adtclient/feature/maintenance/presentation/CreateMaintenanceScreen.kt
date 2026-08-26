package com.adt.adtclient.feature.maintenance.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.camera
import adtclient.composeapp.generated.resources.gallery
import adtclient.composeapp.generated.resources.left_arrow
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.MototaxiTheme
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.theme.PurpleDark
import com.adt.adtclient.util.todayDate
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import com.adt.adtclient.data.dto.CreateMaintenanceRequest
import kotlinx.coroutines.launch

/**
 * A standalone screen for creating a maintenance record.
 * Mirrors the style/behavior of UploadDocumentScreen: hoisted state, previews, and platformActions.
 */
@Composable
fun CreateMaintenanceScreen(
    onBack: () -> Unit,
    platformActions: PlatformActions,
    sessionManager: SessionManager? = null, // optional for preview
    createMaintenance: (CreateMaintenanceRequest, () -> Unit, (String) -> Unit) -> Unit = { _, onSuccess, _ -> onSuccess() }
) {
    val isPreview = LocalInspectionMode.current
    val vehicleId = if (isPreview) 1L else (sessionManager?.getVehicleId() ?: koinInject<SessionManager>().getVehicleId() ?: 1L)
    var kmStr by remember { mutableStateOf("") }

    // photo state (internal); similar to UploadDocumentScreen
    val photoState = remember { mutableStateOf<String?>(null) }
    val photo: String? = photoState.value
    val setPhoto: (String?) -> Unit = { v ->
        photoState.value = v
    }

    val scope = rememberCoroutineScope()
    var isUploading by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf<Pair<Boolean, String>>(false to "") }

    // createMaintenance is provided by the caller; default is a no-op that calls onSuccess (preview-safe)

    // we will compute today's date on demand (used in success dialog)

    Surface(modifier = Modifier.fillMaxSize().background(NeutralWhite)) {
        Column(modifier = Modifier.fillMaxSize().padding(top = 48.dp, start = 24.dp, end = 24.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {

                Image(
                    painter = painterResource(Res.drawable.left_arrow),
                    contentDescription = "Back",
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onBack() }
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Crear Mantenimiento", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(value = kmStr, onValueChange = { kmStr = it }, label = { Text("1000 Km") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))

            // Image picker area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF5F5F5))
                    .clickable {
                        // Also offer picker via platform action
                        platformActions.pickImage { path ->
                            if (path != null) {
                                setPhoto(path)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (photo == null) {
                    Column(
                        modifier = Modifier.fillMaxWidth().height(220.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center

                    ) {
                        Text(text = "Selecciona una imagen", color = Color.Gray)
                    }
                } else {
                    // show the selected image using Coil AsyncImage (works with content:// and file:// URIs)
                    AsyncImage(
                        model = photo,
                        contentDescription = "Selected",
                        modifier = Modifier.fillMaxWidth().height(220.dp),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Explicit buttons for Gallery and Camera
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedButton(
                    onClick = {
                        platformActions.pickImage { path ->
                            if (path != null) {
                                setPhoto(path)
                                platformActions.showToast("Imagen cargada desde galería")
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.gallery),
                        contentDescription = "Galería",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )
                    Text(
                        text = "Galería",
                        style = MaterialTheme.typography.labelLarge,
                        color = PurpleDark
                    )
                }

                OutlinedButton(
                    onClick = {
                        platformActions.takePhoto { path ->
                            if (path != null) {
                                setPhoto(path)
                                platformActions.showToast("Foto tomada")
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Image(
                        painter = painterResource(Res.drawable.camera),
                        contentDescription = "Galería",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )
                    Text(
                        text = "Abrir cámara",
                        style = MaterialTheme.typography.labelLarge,
                        color = PurpleDark
                    )
                }
            }


            Button(
                onClick = {
                    // Perform upload: read base64 and call repository
                    val km = kmStr.toIntOrNull() ?: 0
                    // build request object (not used directly here as upload is separate)
                    // val request = CreateMaintenanceRequest(...)
                    if (photo == null) return@Button
                    isUploading = true
                    scope.launch {
                        try {
                            platformActions.readFileAsBase64(photo) { base64 ->
                                if (base64 != null) {
                                    // Build CreateMaintenanceRequest using today's date
                                    val req = CreateMaintenanceRequest(
                                        vehicle_id = vehicleId,
                                        km_objetivo = km,
                                        realizado = false,
                                        attachment_ids = emptyList(),
                                        fecha_inicio = todayDate(),
                                        fecha_fin = todayDate()
                                    )

                                    // Call createMaintenance (safe for preview); handle callbacks to update UI
                                    createMaintenance(req,
                                        {
                                            isUploading = false
                                            showSuccess = true
                                        },
                                        { err: String ->
                                            isUploading = false
                                            showError = true to err
                                        }
                                    )

                                } else {
                                    isUploading = false
                                    showError = true to "No se pudo leer la imagen seleccionada"
                                }
                            }
                        } catch (e: Exception) {
                            isUploading = false
                            showError = true to (e.message ?: "Error inesperado")
                        }
                    }
                },
                // Enable only when photo is selected and all text fields are filled
                enabled = photo != null && kmStr.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (photo != null) PurpleDark else PurpleDark.copy(alpha = 0.4f)
                ),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text(text = "Subir Mantenimiento")
            }
        }
    }

    if (isUploading) {
        LoadingOverlay(isVisible = true, message = "Subiendo mantenimiento...")
    }

    if (showSuccess) {
        // show the success dialog including today's date in YYYY-MM-DD format
        val fecha = todayDate()
        androidx.compose.material3.AlertDialog(
            onDismissRequest = {},
            confirmButton = {
                TextButton(onClick = {
                    showSuccess = false
                    onBack()
                }) { Text("Volver") }
            },
            title = { Text("Éxito") },
            text = { Text("El mantenimiento se registró correctamente. Fecha: $fecha") }
        )
    }

    if (showError.first) {
        val message = showError.second
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showError = false to "" },
            confirmButton = { TextButton(onClick = { showError = false to "" }) { Text("Cerrar") } },
            title = { Text("Error") },
            text = { Text(message) }
        )
    }
}

// --- Preview ---
private object PreviewActions : PlatformActions {
    override fun copyToClipboard(text: String, label: String) {}
    override fun openDialer(phone: String) {}
    override fun openWhatsApp(phone: String, message: String?, onNotInstalled: () -> Unit) {}
    override fun pickImage(onResult: (String?) -> Unit) { onResult(null) }
    override fun takePhoto(onResult: (String?) -> Unit) { onResult(null) }
    override fun pickVideo(onResult: (String?) -> Unit) { onResult(null) }
    override fun takeVideo(onResult: (String?) -> Unit) { onResult(null) }
    override fun recordAudio(onResult: (String?) -> Unit) { onResult(null) }
    override fun pickAudio(onResult: (String?) -> Unit) { onResult(null) }
    override fun getMediaDurationSeconds(pathOrUri: String, onResult: (Int?) -> Unit) { onResult(null) }
    override fun generateVideoThumbnail(pathOrUri: String, onResult: (String?) -> Unit) { onResult(null) }
    override fun downloadFile(url: String, fileName: String?) {}
    override fun showToast(message: String) {}
    override fun readFileAsBase64(pathOrUri: String, onResult: (String?) -> Unit) { onResult(null) }
    override fun getFcmToken(onResult: (String?) -> Unit) {
        TODO("Not yet implemented")
    }

    override fun openUrl(url: String) {
        TODO("Not yet implemented")
    }
}

@Preview(showBackground = true)
@Composable
private fun CreateMaintenanceScreenPreview() {
    MototaxiTheme {
        CreateMaintenanceScreen(onBack = {}, platformActions = PreviewActions, sessionManager = null)
    }
}
