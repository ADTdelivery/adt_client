package com.adt.adtclient.sell.presentation.incomeoccupation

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
fun IncomeOccupationScreen(
    viewModel: IncomeOccupationViewModel,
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
            IncomeOccupationContent(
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
fun IncomeOccupationContent(
    uiState: IncomeOccupationUiState,
    onPhotoReady: (field: String, filePath: String) -> Unit,
    onFieldChanged: (field: String, value: Any) -> Unit
) {
    val isMototaxista = uiState.occupation?.lowercase()?.contains("mototaxi") == true

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "6. Ingresos y Ocupación",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = AdtPrimary
            )
            Text(
                text = if (isMototaxista) "Se muestran campos y documentos para perfil mototaxista." else "Se muestran campos y documentos para perfil no mototaxista.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        items(uiState.incomeDocs.size) { index ->
            val doc = uiState.incomeDocs[index]
            DocumentUploadCard(
                title = doc.label,
                subtitle = "JPG, PNG (Máx. 5MB)",
                isUploaded = doc.present,
                statusState = doc.state,
                observation = doc.obs,
                onPhotoReady = { path -> onPhotoReady(doc.key, path) }
            )
        }

        if (isMototaxista) {
            item {
                OutlinedTextField(
                    value = uiState.gananciaDiariaMensual,
                    onValueChange = { onFieldChanged("ganancia_diaria_mensual", it) },
                    label = { Text("Ganancia diaria / mensual") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = uiState.tiempoTrabajando,
                    onValueChange = { onFieldChanged("tiempo_trabajando", it) },
                    label = { Text("¿Cuánto tiempo tiene trabajando?") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = uiState.motoEmpresa,
                    onValueChange = { onFieldChanged("moto_empresa", it) },
                    label = { Text("Empresa asociada (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = uiState.motoPropiedadLabel ?: when (uiState.motoPropiedad) {
                            "propia" -> "Propia"
                            "alquilada" -> "Alquilada"
                            else -> ""
                        },
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Moto propia o alquilada") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text("Propia") }, onClick = {
                            onFieldChanged("moto_propiedad", "propia")
                            expanded = false
                        })
                        DropdownMenuItem(text = { Text("Alquilada") }, onClick = {
                            onFieldChanged("moto_propiedad", "alquilada")
                            expanded = false
                        })
                    }
                }
            }
        } else {
            item {
                OutlinedTextField(
                    value = uiState.gananciaDiariaMensualNo,
                    onValueChange = { onFieldChanged("ganancia_diaria_mensual_no", it) },
                    label = { Text("Ganancia diaria / mensual") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                OutlinedTextField(
                    value = uiState.tiempoTrabajandoNo,
                    onValueChange = { onFieldChanged("tiempo_trabajando_no", it) },
                    label = { Text("¿Cuánto tiempo tiene trabajando?") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item { Spacer(modifier = Modifier.height(64.dp)) }
    }
}

@Preview(showBackground = true)
@Composable
fun IncomeOccupationScreenPreview() {
    AdtcorporationTheme {
        IncomeOccupationContent(
            uiState = IncomeOccupationUiState(
                occupation = "mototaxista",
                incomeDocs = listOf(
                    IncomeDocumentState("foto_moto", "Foto Moto", false, "pending", null),
                    IncomeDocumentState("foto_soat", "Foto SOAT", true, "accepted", null)
                )
            ),
            onPhotoReady = { _, _ -> },
            onFieldChanged = { _, _ -> }
        )
    }
}

