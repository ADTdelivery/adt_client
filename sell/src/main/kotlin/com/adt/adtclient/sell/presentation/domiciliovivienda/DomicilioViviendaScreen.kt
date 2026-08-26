package com.adt.adtclient.sell.presentation.domiciliovivienda

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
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
import com.adt.adtclient.sell.ui.components.SectionSyncBottomBar
import com.adt.adtclient.sell.ui.components.convertImageToBase64
import com.adt.adtclient.sell.ui.theme.AdtcorporationTheme

private val AdtPrimary = Color(0xFF1A237E)
private val AdtBackground = Color(0xFFF8F9FE)
private val TextSecondary = Color(0xFF49454F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DomicilioViviendaScreen(
    viewModel: DomicilioViviendaViewModel,
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.errorMessage != null || uiState.successMessage != null) {
        AlertDialog(
            onDismissRequest = viewModel::clearMessages,
            title = { Text(if (uiState.errorMessage != null) "Error" else "Éxito") },
            text = { Text(uiState.errorMessage ?: uiState.successMessage.orEmpty()) },
            confirmButton = {
                TextButton(onClick = viewModel::clearMessages) { Text("Aceptar") }
            }
        )
    }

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
        containerColor = AdtBackground,
        bottomBar = {
            SectionSyncBottomBar(
                isVisible = uiState.pendingFields.isNotEmpty(),
                isSaving = uiState.isSaving,
                onSync = viewModel::onSaveFields
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            DomicilioViviendaContent(
                uiState = uiState,
                onPhotoReady = { field, filePath ->
                    val base64 = convertImageToBase64(filePath)
                    if (base64 != null) viewModel.onUploadDocument(field, base64)
                },
                onFieldChanged = viewModel::onFieldChanged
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DomicilioViviendaContent(
    uiState: DomicilioViviendaUiState,
    onPhotoReady: (field: String, filePath: String) -> Unit,
    onFieldChanged: (field: String, value: Any) -> Unit
) {
    val isAlquilada = uiState.tipoVivienda?.lowercase() == "alquilada"
    val docsToShow = uiState.viviendaDocs.filter { doc ->
        if (doc.key == "foto_contrato_alquiler") isAlquilada else true
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "7. Domicilio y Vivienda",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = AdtPrimary
            )
            Text(
                text = "Complete la información y cargue los documentos de vivienda según el tipo seleccionado.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(docsToShow.size) { index ->
            val doc = docsToShow[index]
            DocumentUploadCard(
                title = doc.label,
                subtitle = "JPG, PNG (Máx. 5MB)",
                isUploaded = doc.present,
                statusState = doc.state,
                observation = doc.obs,
                onPhotoReady = { path -> onPhotoReady(doc.key, path) }
            )
        }

        item {
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = uiState.tipoViviendaLabel ?: when (uiState.tipoVivienda) {
                        "alquilada" -> "Alquilada"
                        "propia" -> "Propia"
                        "familiar" -> "Familiar"
                        else -> ""
                    },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de vivienda") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(text = { Text("Alquilada") }, onClick = {
                        onFieldChanged("tipo_vivienda", "alquilada")
                        expanded = false
                    })
                    DropdownMenuItem(text = { Text("Propia") }, onClick = {
                        onFieldChanged("tipo_vivienda", "propia")
                        expanded = false
                    })
                    DropdownMenuItem(text = { Text("Familiar") }, onClick = {
                        onFieldChanged("tipo_vivienda", "familiar")
                        expanded = false
                    })
                }
            }
        }

        item {
            OutlinedTextField(
                value = uiState.tiempoViviendo,
                onValueChange = { onFieldChanged("tiempo_viviendo", it) },
                label = { Text("¿Cuánto tiempo vive ahí?") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (isAlquilada) {
            item {
                OutlinedTextField(
                    value = uiState.propietarioContacto,
                    onValueChange = { onFieldChanged("propietario_contacto", it) },
                    label = { Text("Número del dueño / contacto") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item { Spacer(modifier = Modifier.height(64.dp)) }
    }
}

@Preview(showBackground = true)
@Composable
fun DomicilioViviendaScreenPreview() {
    AdtcorporationTheme {
        DomicilioViviendaContent(
            uiState = DomicilioViviendaUiState(
                tipoVivienda = "alquilada",
                tipoViviendaLabel = "Alquilada",
                viviendaDocs = listOf(
                    ViviendaDocumentState("foto_ubicacion_actual", "Foto Ubicación Actual", false, "pending", null),
                    ViviendaDocumentState("foto_fachada_domicilio", "Foto Fachada Domicilio", true, "accepted", null),
                    ViviendaDocumentState("foto_contrato_alquiler", "Contrato de Alquiler", false, "pending", null)
                )
            ),
            onPhotoReady = { _, _ -> },
            onFieldChanged = { _, _ -> }
        )
    }
}

