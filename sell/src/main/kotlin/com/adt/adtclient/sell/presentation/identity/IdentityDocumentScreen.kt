package com.adt.adtclient.sell.presentation.identity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.sell.ui.components.DocumentUploadCard
import com.adt.adtclient.sell.ui.components.convertImageToBase64
import com.adt.adtclient.sell.ui.theme.AdtcorporationTheme

private val AdtPrimary = Color(0xFF1A237E)
private val AdtBackground = Color(0xFFF8F9FE)
private val TextSecondary = Color(0xFF49454F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IdentityDocumentScreen(
    viewModel: IdentityDocumentViewModel,
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro de Solicitud", fontWeight = FontWeight.Bold, color = AdtPrimary, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = AdtPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Opciones", tint = AdtPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = AdtBackground
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            IdentityDocumentContent(
                uiState = uiState,
                onPhotoReady = { field, filePath ->
                    val base64 = convertImageToBase64(filePath)
                    if (base64 != null) viewModel.onUploadImage(field, base64)
                }
            )

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AdtPrimary)
                }
            }
        }
    }
}

@Composable
fun IdentityDocumentContent(
    uiState: IdentityDocumentUiState,
    onPhotoReady: (field: String, filePath: String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp)
    ) {
        item {
            Text(
                text = if (uiState.isPeruvian) "2. Documento de Identidad" else "2. Documentos de Identidad",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = AdtPrimary
            )
            Text(
                text = if (uiState.isPeruvian)
                    "Cargue las imágenes legibles de su DNI físico."
                else
                    "Por favor, cargue imágenes claras de sus documentos vigentes para extranjeros.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )
        }

        if (uiState.isPeruvian) {
            item {
                DocumentUploadCard(
                    title = "DNI Anverso",
                    isUploaded = uiState.dniFrente.present,
                    statusState = uiState.dniFrente.state,
                    observation = uiState.dniFrente.obs,
                    onPhotoReady = { path -> onPhotoReady("foto_dni_frente", path) }
                )
                Spacer(modifier = Modifier.height(16.dp))
                DocumentUploadCard(
                    title = "DNI Reverso",
                    isUploaded = uiState.dniReverso.present,
                    statusState = uiState.dniReverso.state,
                    observation = uiState.dniReverso.obs,
                    onPhotoReady = { path -> onPhotoReady("foto_dni_reverso", path) }
                )
            }
        } else {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Badge, contentDescription = null, tint = AdtPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Carnet de Extranjería (CE)", fontWeight = FontWeight.Bold, color = AdtPrimary)
                }
                Spacer(modifier = Modifier.height(12.dp))
                DocumentUploadCard(
                    title = "Carnet de Extranjería (Anverso)",
                    subtitle = "JPG, PNG o PDF (Máx. 5MB)",
                    isUploaded = uiState.ceFrente.present,
                    statusState = uiState.ceFrente.state,
                    observation = uiState.ceFrente.obs,
                    onPhotoReady = { path -> onPhotoReady("foto_ce_frente", path) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                DocumentUploadCard(
                    title = "Carnet de Extranjería (Reverso)",
                    subtitle = "JPG, PNG o PDF (Máx. 5MB)",
                    isUploaded = uiState.ceReverso.present,
                    statusState = uiState.ceReverso.state,
                    observation = uiState.ceReverso.obs,
                    onPhotoReady = { path -> onPhotoReady("foto_ce_reverso", path) }
                )

                Spacer(modifier = Modifier.height(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MoreHoriz, contentDescription = null, tint = AdtPrimary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Pasaporte", fontWeight = FontWeight.Bold, color = AdtPrimary)
                }
                Spacer(modifier = Modifier.height(12.dp))
                DocumentUploadCard(
                    title = "Pasaporte (Anverso)",
                    subtitle = "Página principal de datos",
                    isUploaded = uiState.pasaporteFrente.present,
                    statusState = uiState.pasaporteFrente.state,
                    observation = uiState.pasaporteFrente.obs,
                    onPhotoReady = { path -> onPhotoReady("foto_pasaporte_frente", path) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                DocumentUploadCard(
                    title = "Pasaporte (Reverso)",
                    subtitle = "Cubierta o sellos adicionales",
                    isUploaded = uiState.pasaporteReverso.present,
                    statusState = uiState.pasaporteReverso.state,
                    observation = uiState.pasaporteReverso.obs,
                    onPhotoReady = { path -> onPhotoReady("foto_pasaporte_reverso", path) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

@Preview(showBackground = true)
@Composable
fun IdentityDocumentScreenPreview() {
    AdtcorporationTheme {
        IdentityDocumentContent(
            uiState = IdentityDocumentUiState(
                isPeruvian = true,
                dniFrente = DocumentStatus(present = true, state = "accepted"),
                dniReverso = DocumentStatus(
                    present = false,
                    state = "observed",
                    obs = "La imagen del reverso está borrosa en la zona de la firma. Por favor, vuelva a tomar la foto con mayor iluminación."
                )
            ),
            onPhotoReady = { _, _ -> }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun IdentityDocumentForeignerPreview() {
    AdtcorporationTheme {
        IdentityDocumentContent(
            uiState = IdentityDocumentUiState(
                isPeruvian = false,
                ceFrente = DocumentStatus(present = false, state = "pending"),
                ceReverso = DocumentStatus(present = false, state = "pending"),
                pasaporteFrente = DocumentStatus(present = false, state = "pending")
            ),
            onPhotoReady = { _, _ -> }
        )
    }
}
