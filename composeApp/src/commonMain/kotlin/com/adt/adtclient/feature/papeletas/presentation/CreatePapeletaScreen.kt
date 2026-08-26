package com.adt.adtclient.feature.papeletas.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.camera
import adtclient.composeapp.generated.resources.gallery
import adtclient.composeapp.generated.resources.left_arrow
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.MototaxiTheme
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleDark
import com.adt.adtclient.data.dto.RegisterPapeletaRequest
import com.adt.adtclient.util.todayDate
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

@Composable
fun CreatePapeletaScreen(
    onBack: () -> Unit,
    platformActions: PlatformActions,
    sessionManager: SessionManager? = null,
    registerPapeleta: (RegisterPapeletaRequest, () -> Unit, (String) -> Unit) -> Unit
) {
    var numero by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf(todayDate()) }
    var montoStr by remember { mutableStateOf("") }
    
    val photoState = remember { mutableStateOf<String?>(null) }
    val photo: String? = photoState.value
    
    val scope = rememberCoroutineScope()
    var isUploading by remember { mutableStateOf(false) }
    var showSuccess by remember { mutableStateOf(false) }
    var showError by remember { mutableStateOf<Pair<Boolean, String>>(false to "") }

    val actualSessionManager = sessionManager ?: koinInject<SessionManager>()
    val vehicleId = actualSessionManager.getVehicleId() ?: 0L

    if (showSuccess) {
        PapeletaSuccessScreen(
            numero = numero,
            fecha = fecha,
            monto = montoStr.toDoubleOrNull() ?: 0.0,
            onBack = onBack
        )
    } else {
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
                            .padding(4.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "Crear Papeleta", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = numero,
                    onValueChange = { numero = it },
                    label = { Text("Número de papeleta") },
                    placeholder = { Text("Ej: P-12345") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = fecha,
                    onValueChange = { fecha = it },
                    label = { Text("Fecha (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = montoStr,
                    onValueChange = { montoStr = it },
                    label = { Text("Monto") },
                    placeholder = { Text("0.00") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Image picker area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF5F5F5))
                        .clickable {
                            platformActions.pickImage { path ->
                                if (path != null) photoState.value = path
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (photo == null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Selecciona una imagen", color = Color.Gray)
                        }
                    } else {
                        AsyncImage(
                            model = photo,
                            contentDescription = "Selected",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            platformActions.pickImage { path ->
                                if (path != null) photoState.value = path
                            }
                        },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Image(painter = painterResource(Res.drawable.gallery), contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Galería", color = PurpleDark)
                    }

                    OutlinedButton(
                        onClick = {
                            platformActions.takePhoto { path ->
                                if (path != null) photoState.value = path
                            }
                        },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Image(painter = painterResource(Res.drawable.camera), contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Cámara", color = PurpleDark)
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        if (photo == null) return@Button
                        isUploading = true
                        scope.launch {
                            platformActions.readFileAsBase64(photo) { base64 ->
                                if (base64 != null) {
                                    val monto = montoStr.replace(",", ".").toDoubleOrNull() ?: 0.0
                                    val req = RegisterPapeletaRequest(
                                        numeroPapeleta = numero,
                                        fechaPapeleta = fecha,
                                        monto = monto,
                                        idVehiculo = vehicleId,
                                        fotos = listOf(base64)
                                    )
                                    registerPapeleta(req, {
                                        isUploading = false
                                        showSuccess = true
                                    }, { err ->
                                        isUploading = false
                                        showError = true to err
                                    })
                                } else {
                                    isUploading = false
                                    showError = true to "No se pudo leer la imagen"
                                }
                            }
                        }
                    },
                    enabled = photo != null && numero.isNotBlank() && fecha.isNotBlank() && !isUploading,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D3BD9))
                ) {
                    Text(text = "Subir Papeleta", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (isUploading) {
        LoadingOverlay(isVisible = true, message = "Registrando papeleta...")
    }

    if (showError.first) {
        AlertDialog(
            onDismissRequest = { showError = false to "" },
            confirmButton = {
                TextButton(onClick = { showError = false to "" }) { Text("Cerrar") }
            },
            title = { Text("Error") },
            text = { Text(showError.second) }
        )
    }
}

@Composable
fun PapeletaSuccessScreen(
    numero: String,
    fecha: String,
    monto: Double,
    onBack: () -> Unit
) {
    val purple = Color(0xFF6D3BD9)

    Scaffold(containerColor = Color.White) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon check circular
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(purple.copy(alpha = 0.10f))
                    .border(2.dp, purple.copy(alpha = 0.25f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = purple)
            }

            Spacer(Modifier.height(32.dp))

            Text(
                "¡Registro Exitoso!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF111827)
            )
            
            Spacer(Modifier.height(12.dp))
            
            Text(
                "La papeleta ha sido registrada correctamente en nuestro sistema.",
                fontSize = 15.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(48.dp))

            // Summary Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFF9FAFB),
                border = BorderStroke(1.dp, Color(0xFFE5E7EB))
            ) {
                Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SuccessDetailRow("N° Papeleta", numero)
                    SuccessDetailRow("Fecha", fecha)
                    SuccessDetailRow("Monto", "S/ $monto")
                }
            }

            Spacer(Modifier.height(48.dp))

            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(29.dp),
                colors = ButtonDefaults.buttonColors(containerColor = purple)
            ) {
                Text("Volver al Historial", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun SuccessDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.Bold, color = Color(0xFF111827), fontSize = 14.sp)
    }
}

@Preview(showBackground = true)
@Composable
private fun CreatePapeletaScreenPreview() {
    val mockPlatform = object : PlatformActions {
        override fun copyToClipboard(text: String, label: String) {}
        override fun openDialer(phone: String) {}
        override fun openWhatsApp(phone: String, message: String?, onNotInstalled: () -> Unit) {}
        override fun pickImage(onResult: (String?) -> Unit) {}
        override fun takePhoto(onResult: (String?) -> Unit) {}
        override fun pickVideo(onResult: (String?) -> Unit) {}
        override fun takeVideo(onResult: (String?) -> Unit) {}
        override fun recordAudio(onResult: (String?) -> Unit) {}
        override fun pickAudio(onResult: (String?) -> Unit) {}
        override fun getMediaDurationSeconds(pathOrUri: String, onResult: (Int?) -> Unit) { onResult(null) }
        override fun generateVideoThumbnail(pathOrUri: String, onResult: (String?) -> Unit) { onResult(null) }
        override fun downloadFile(url: String, fileName: String?) {}
        override fun showToast(message: String) {}
        override fun readFileAsBase64(pathOrUri: String, onResult: (String?) -> Unit) {}
        override fun getFcmToken(onResult: (String?) -> Unit) {}
        override fun openUrl(url: String) {}
    }
    MototaxiTheme {
        CreatePapeletaScreen(onBack = {}, platformActions = mockPlatform, registerPapeleta = { _, _, _ -> })
    }
}

@Preview(showBackground = true)
@Composable
private fun PapeletaSuccessScreenPreview() {
    MototaxiTheme {
        PapeletaSuccessScreen(
            numero = "P-123456",
            fecha = "2024-05-08",
            monto = 150.0,
            onBack = {}
        )
    }
}
