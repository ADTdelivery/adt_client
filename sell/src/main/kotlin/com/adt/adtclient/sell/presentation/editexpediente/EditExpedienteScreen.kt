package com.adt.adtclient.sell.presentation.editexpediente

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.adt.adtclient.sell.domain.model.ExpedienteState
import com.adt.adtclient.sell.ui.components.SectionSyncBottomBar
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditExpedienteScreen(
    expedienteId: Int,
    asesoraId: Int,
    onBack: () -> Unit = {}
) {
    val viewModel = remember {
        com.adt.adtclient.sell.di.ServiceLocator.provideEditExpedienteViewModel(
            expedienteId, asesoraId
        )
    }
    val uiState by viewModel.uiState.collectAsState()

    EditExpedienteScreenContent(
        uiState = uiState,
        onBack = onBack,
        onClearMessages = { viewModel.clearMessages() },
        onSaveChanges = { viewModel.onSaveChanges() },
        onFieldChanged = { field, value -> viewModel.onFieldChanged(field, value) },
        onDocumentUploaded = { key, base64 -> viewModel.onDocumentUploaded(key, base64) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditExpedienteScreenContent(
    uiState: EditExpedienteUiState,
    onBack: () -> Unit = {},
    onClearMessages: () -> Unit = {},
    onSaveChanges: () -> Unit = {},
    onFieldChanged: (String, Any) -> Unit = { _, _ -> },
    onDocumentUploaded: (String, String) -> Unit = { _, _ -> }
) {
    // Dialog para mensajes de éxito
    if (uiState.successMessage != null) {
        AlertDialog(
            onDismissRequest = onClearMessages,
            icon = {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF10B981),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "¡Éxito!",
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            },
            text = {
                Text(
                    text = uiState.successMessage ?: "",
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = onClearMessages,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF10B981)
                    )
                ) {
                    Text("Aceptar")
                }
            }
        )
    }

    // Dialog para mensajes de error
    if (uiState.errorMessage != null) {
        AlertDialog(
            onDismissRequest = onClearMessages,
            icon = {
                Icon(
                    Icons.Filled.Warning,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "Error",
                    fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            },
            text = {
                Text(
                    text = uiState.errorMessage ?: "",
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = onClearMessages,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFEF4444)
                    )
                ) {
                    Text("Cerrar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Completar Expediente", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            SectionSyncBottomBar(
                isVisible = uiState.updatedFields.isNotEmpty(),
                isSaving = uiState.isSaving,
                onSync = onSaveChanges,
                buttonLabel = "Sincronizar"
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = uiState.clienteName,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        item {
                            Text(
                                text = "${uiState.vehiculo} • ${uiState.nacionalidad}",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }

                        item {
                            Card {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "Progreso: ${uiState.progress}%",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { uiState.progress / 100f },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        if (uiState.identityDocs.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Documentos de Identidad",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            uiState.identityDocs.forEach { doc ->
                                item {
                                    DocumentItem(doc = doc, onDocumentUploaded = onDocumentUploaded)
                                }
                            }
                        }

                        if (uiState.ingresosDocs.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Documentos de Ingresos",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            uiState.ingresosDocs.forEach { doc ->
                                item {
                                    DocumentItem(doc = doc, onDocumentUploaded = onDocumentUploaded)
                                }
                            }

                            // Campos de texto para MOTOTAXISTA
                            if (uiState.ocupacion?.lowercase()?.contains("mototaxi") == true) {
                                item {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp)
                                        ) {
                                            Text(
                                                text = "Información Adicional",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF2E7D32)
                                            )

                                            Spacer(modifier = Modifier.height(16.dp))

                                            // Ganancia diaria/mensual
                                            OutlinedTextField(
                                                value = uiState.gananciaDiariaMensual ?: "",
                                                onValueChange = {
                                                    onFieldChanged("ganancia_diaria_mensual", it)
                                                },
                                                label = { Text("Ganancia diaria / mensual") },
                                                placeholder = { Text("Ej: 300 soles diarios") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                shape = RoundedCornerShape(8.dp)
                                            )

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Tiempo trabajando
                                            OutlinedTextField(
                                                value = uiState.tiempoTrabajando ?: "",
                                                onValueChange = {
                                                    onFieldChanged("tiempo_trabajando", it)
                                                },
                                                label = { Text("¿Cuánto tiempo tiene trabajando?") },
                                                placeholder = { Text("Ej: 3 años") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                shape = RoundedCornerShape(8.dp)
                                            )

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Empresa asociada (opcional)
                                            OutlinedTextField(
                                                value = uiState.motoEmpresa ?: "",
                                                onValueChange = {
                                                    onFieldChanged("moto_empresa", it)
                                                },
                                                label = { Text("Empresa asociada (opcional)") },
                                                placeholder = { Text("Ej: Taxi Express") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                shape = RoundedCornerShape(8.dp)
                                            )

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Moto propia o alquilada (Dropdown)
                                            var expandedMoto by remember { mutableStateOf(false) }

                                            ExposedDropdownMenuBox(
                                                expanded = expandedMoto,
                                                onExpandedChange = { expandedMoto = !expandedMoto },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                OutlinedTextField(
                                                    value = uiState.motoPropiedadLabel ?:
                                                           when(uiState.motoPropiedad?.lowercase()) {
                                                               "propia" -> "Propia"
                                                               "alquilada" -> "Alquilada"
                                                               else -> ""
                                                           },
                                                    onValueChange = {},
                                                    readOnly = true,
                                                    label = { Text("Moto propia o alquilada") },
                                                    placeholder = { Text("Seleccione una opción") },
                                                    trailingIcon = {
                                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedMoto)
                                                    },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .menuAnchor(),
                                                    shape = RoundedCornerShape(8.dp),
                                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                                )

                                                ExposedDropdownMenu(
                                                    expanded = expandedMoto,
                                                    onDismissRequest = { expandedMoto = false }
                                                ) {
                                                    DropdownMenuItem(
                                                        text = { Text("Propia") },
                                                        onClick = {
                                                            onFieldChanged("moto_propiedad", "propia")
                                                            expandedMoto = false
                                                        }
                                                    )
                                                    DropdownMenuItem(
                                                        text = { Text("Alquilada") },
                                                        onClick = {
                                                            onFieldChanged("moto_propiedad", "alquilada")
                                                            expandedMoto = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Campos de texto para NO MOTOTAXISTA
                            if (uiState.ocupacion?.lowercase()?.contains("mototaxi") == false) {
                                item {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 8.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp)
                                        ) {
                                            Text(
                                                text = "Información Adicional",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF2E7D32)
                                            )

                                            Spacer(modifier = Modifier.height(16.dp))

                                            // Ganancia diaria/mensual
                                            OutlinedTextField(
                                                value = uiState.gananciaDiariaMensualNo ?: "",
                                                onValueChange = {
                                                    onFieldChanged("ganancia_diaria_mensual_no", it)
                                                },
                                                label = { Text("Ganancia diaria / mensual") },
                                                placeholder = { Text("Ej: 1500 soles mensuales") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                shape = RoundedCornerShape(8.dp)
                                            )

                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Tiempo trabajando
                                            OutlinedTextField(
                                                value = uiState.tiempoTrabajandoNo ?: "",
                                                onValueChange = {
                                                    onFieldChanged("tiempo_trabajando_no", it)
                                                },
                                                label = { Text("¿Cuánto tiempo tiene trabajando?") },
                                                placeholder = { Text("Ej: 2 años") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (uiState.viviendaDocs.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Documentos de Vivienda",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Filtrar documentos según tipo de vivienda
                            val docsToShow = uiState.viviendaDocs.filter { doc ->
                                // Contrato de alquiler solo si es alquilada
                                if (doc.key.contains("contrato_alquiler")) {
                                    uiState.tipoVivienda?.lowercase() == "alquilada"
                                } else {
                                    true // Otros documentos siempre se muestran
                                }
                            }

                            docsToShow.forEach { doc ->
                                item {
                                    DocumentItem(doc = doc, onDocumentUploaded = onDocumentUploaded)
                                }
                            }

                            // Campos de texto de vivienda
                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                    ) {
                                        Text(
                                            text = "Información de Vivienda",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF2E7D32)
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        // Tipo de vivienda (Dropdown)
                                        var expandedTipoVivienda by remember { mutableStateOf(false) }

                                        ExposedDropdownMenuBox(
                                            expanded = expandedTipoVivienda,
                                            onExpandedChange = { expandedTipoVivienda = !expandedTipoVivienda },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            OutlinedTextField(
                                                value = uiState.tipoViviendaLabel ?:
                                                       when(uiState.tipoVivienda?.lowercase()) {
                                                           "alquilada" -> "Alquilada"
                                                           "propia" -> "Propia"
                                                           "familiar" -> "Familiar"
                                                           else -> ""
                                                       },
                                                onValueChange = {},
                                                readOnly = true,
                                                label = { Text("Tipo de vivienda") },
                                                placeholder = { Text("Seleccione una opción") },
                                                trailingIcon = {
                                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTipoVivienda)
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .menuAnchor(),
                                                shape = RoundedCornerShape(8.dp),
                                                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                            )

                                            ExposedDropdownMenu(
                                                expanded = expandedTipoVivienda,
                                                onDismissRequest = { expandedTipoVivienda = false }
                                            ) {
                                                DropdownMenuItem(
                                                    text = { Text("Alquilada") },
                                                    onClick = {
                                                        onFieldChanged("tipo_vivienda", "alquilada")
                                                        expandedTipoVivienda = false
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text("Propia") },
                                                    onClick = {
                                                        onFieldChanged("tipo_vivienda", "propia")
                                                        expandedTipoVivienda = false
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text("Familiar") },
                                                    onClick = {
                                                        onFieldChanged("tipo_vivienda", "familiar")
                                                        expandedTipoVivienda = false
                                                    }
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Tiempo viviendo (siempre visible)
                                        OutlinedTextField(
                                            value = uiState.tiempoViviendo ?: "",
                                            onValueChange = {
                                                onFieldChanged("tiempo_viviendo", it)
                                            },
                                            label = { Text("¿Cuánto tiempo vive ahí?") },
                                            placeholder = { Text("Ej: 2 años") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(8.dp)
                                        )

                                        // Campos solo si es ALQUILADA
                                        if (uiState.tipoVivienda?.lowercase() == "alquilada") {
                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Contacto propietario
                                            OutlinedTextField(
                                                value = uiState.propietarioContacto ?: "",
                                                onValueChange = {
                                                    onFieldChanged("propietario_contacto", it)
                                                },
                                                label = { Text("Número del dueño / contacto") },
                                                placeholder = { Text("Ej: 987654321") },
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 👥 5. REFERENCIAS
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "👥 Referencias",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Referencia 1
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Referencia 1",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Nombre
                                    OutlinedTextField(
                                        value = uiState.ref1Name,
                                        onValueChange = {
                                            onFieldChanged("ref_1_name", it)
                                        },
                                        label = { Text("Nombre") },
                                        placeholder = { Text("Ej: Juan Pérez") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Teléfono
                                    OutlinedTextField(
                                        value = uiState.ref1Phone,
                                        onValueChange = {
                                            onFieldChanged("ref_1_phone", it)
                                        },
                                        label = { Text("Teléfono") },
                                        placeholder = { Text("Ej: 987654321") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Vínculo (Dropdown)
                                    var expandedVinculo by remember { mutableStateOf(false) }

                                    ExposedDropdownMenuBox(
                                        expanded = expandedVinculo,
                                        onExpandedChange = { expandedVinculo = !expandedVinculo },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = uiState.ref1VinculoLabel ?:
                                                   when(uiState.ref1Vinculo?.lowercase()) {
                                                       "familiar" -> "Familiar"
                                                       "amigo" -> "Amigo"
                                                       "colega" -> "Colega"
                                                       "otro" -> "Otro"
                                                       else -> ""
                                                   },
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Vínculo") },
                                            placeholder = { Text("Seleccione una opción") },
                                            trailingIcon = {
                                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVinculo)
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                        )

                                        ExposedDropdownMenu(
                                            expanded = expandedVinculo,
                                            onDismissRequest = { expandedVinculo = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Familiar") },
                                                onClick = {
                                                    onFieldChanged("ref_1_vinculo", "familiar")
                                                    expandedVinculo = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Amigo") },
                                                onClick = {
                                                    onFieldChanged("ref_1_vinculo", "amigo")
                                                    expandedVinculo = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Colega") },
                                                onClick = {
                                                    onFieldChanged("ref_1_vinculo", "colega")
                                                    expandedVinculo = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Otro") },
                                                onClick = {
                                                    onFieldChanged("ref_1_vinculo", "otro")
                                                    expandedVinculo = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Referencia 2
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Referencia 2",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    OutlinedTextField(
                                        value = uiState.ref2Name,
                                        onValueChange = {
                                            onFieldChanged("ref_2_name", it)
                                        },
                                        label = { Text("Nombre") },
                                        placeholder = { Text("Ej: María García") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = uiState.ref2Phone,
                                        onValueChange = {
                                            onFieldChanged("ref_2_phone", it)
                                        },
                                        label = { Text("Teléfono") },
                                        placeholder = { Text("Ej: 987654321") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    var expandedVinculo2 by remember { mutableStateOf(false) }

                                    ExposedDropdownMenuBox(
                                        expanded = expandedVinculo2,
                                        onExpandedChange = { expandedVinculo2 = !expandedVinculo2 },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = uiState.ref2VinculoLabel ?:
                                                   when(uiState.ref2Vinculo?.lowercase()) {
                                                       "familiar" -> "Familiar"
                                                       "amigo" -> "Amigo"
                                                       "colega" -> "Colega"
                                                       "otro" -> "Otro"
                                                       else -> ""
                                                   },
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Vínculo") },
                                            placeholder = { Text("Seleccione una opción") },
                                            trailingIcon = {
                                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVinculo2)
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                        )

                                        ExposedDropdownMenu(
                                            expanded = expandedVinculo2,
                                            onDismissRequest = { expandedVinculo2 = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Familiar") },
                                                onClick = {
                                                    onFieldChanged("ref_2_vinculo", "familiar")
                                                    expandedVinculo2 = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Amigo") },
                                                onClick = {
                                                    onFieldChanged("ref_2_vinculo", "amigo")
                                                    expandedVinculo2 = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Colega") },
                                                onClick = {
                                                    onFieldChanged("ref_2_vinculo", "colega")
                                                    expandedVinculo2 = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Otro") },
                                                onClick = {
                                                    onFieldChanged("ref_2_vinculo", "otro")
                                                    expandedVinculo2 = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Referencia 3
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Referencia 3",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    OutlinedTextField(
                                        value = uiState.ref3Name,
                                        onValueChange = {
                                            onFieldChanged("ref_3_name", it)
                                        },
                                        label = { Text("Nombre") },
                                        placeholder = { Text("Ej: Carlos López") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = uiState.ref3Phone,
                                        onValueChange = {
                                            onFieldChanged("ref_3_phone", it)
                                        },
                                        label = { Text("Teléfono") },
                                        placeholder = { Text("Ej: 987654321") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    var expandedVinculo3 by remember { mutableStateOf(false) }

                                    ExposedDropdownMenuBox(
                                        expanded = expandedVinculo3,
                                        onExpandedChange = { expandedVinculo3 = !expandedVinculo3 },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = uiState.ref3VinculoLabel ?:
                                                   when(uiState.ref3Vinculo?.lowercase()) {
                                                       "familiar" -> "Familiar"
                                                       "amigo" -> "Amigo"
                                                       "colega" -> "Colega"
                                                       "otro" -> "Otro"
                                                       else -> ""
                                                   },
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Vínculo") },
                                            placeholder = { Text("Seleccione una opción") },
                                            trailingIcon = {
                                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVinculo3)
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                        )

                                        ExposedDropdownMenu(
                                            expanded = expandedVinculo3,
                                            onDismissRequest = { expandedVinculo3 = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Familiar") },
                                                onClick = {
                                                    onFieldChanged("ref_3_vinculo", "familiar")
                                                    expandedVinculo3 = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Amigo") },
                                                onClick = {
                                                    onFieldChanged("ref_3_vinculo", "amigo")
                                                    expandedVinculo3 = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Colega") },
                                                onClick = {
                                                    onFieldChanged("ref_3_vinculo", "colega")
                                                    expandedVinculo3 = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Otro") },
                                                onClick = {
                                                    onFieldChanged("ref_3_vinculo", "otro")
                                                    expandedVinculo3 = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Referencia 4
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Referencia 4",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    OutlinedTextField(
                                        value = uiState.ref4Name,
                                        onValueChange = {
                                            onFieldChanged("ref_4_name", it)
                                        },
                                        label = { Text("Nombre") },
                                        placeholder = { Text("Ej: Ana Rodríguez") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    OutlinedTextField(
                                        value = uiState.ref4Phone,
                                        onValueChange = {
                                            onFieldChanged("ref_4_phone", it)
                                        },
                                        label = { Text("Teléfono") },
                                        placeholder = { Text("Ej: 987654321") },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        shape = RoundedCornerShape(8.dp)
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    var expandedVinculo4 by remember { mutableStateOf(false) }

                                    ExposedDropdownMenuBox(
                                        expanded = expandedVinculo4,
                                        onExpandedChange = { expandedVinculo4 = !expandedVinculo4 },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = uiState.ref4VinculoLabel ?:
                                                   when(uiState.ref4Vinculo?.lowercase()) {
                                                       "familiar" -> "Familiar"
                                                       "amigo" -> "Amigo"
                                                       "colega" -> "Colega"
                                                       "otro" -> "Otro"
                                                       else -> ""
                                                   },
                                            onValueChange = {},
                                            readOnly = true,
                                            label = { Text("Vínculo") },
                                            placeholder = { Text("Seleccione una opción") },
                                            trailingIcon = {
                                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVinculo4)
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .menuAnchor(),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                        )

                                        ExposedDropdownMenu(
                                            expanded = expandedVinculo4,
                                            onDismissRequest = { expandedVinculo4 = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("Familiar") },
                                                onClick = {
                                                    onFieldChanged("ref_4_vinculo", "familiar")
                                                    expandedVinculo4 = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Amigo") },
                                                onClick = {
                                                    onFieldChanged("ref_4_vinculo", "amigo")
                                                    expandedVinculo4 = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Colega") },
                                                onClick = {
                                                    onFieldChanged("ref_4_vinculo", "colega")
                                                    expandedVinculo4 = false
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Otro") },
                                                onClick = {
                                                    onFieldChanged("ref_4_vinculo", "otro")
                                                    expandedVinculo4 = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DocumentItem(doc: DocumentState, onDocumentUploaded: (String, String) -> Unit) {
    val context = LocalContext.current
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var currentPhotoPath by remember { mutableStateOf<String?>(null) }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoPath != null) {
            val base64 = convertImageToBase64(currentPhotoPath!!)
            if (base64 != null) {
                onDocumentUploaded(doc.key, base64)
            }
        }
    }

    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val path = saveUriToFile(context, it)
            if (path != null) {
                val base64 = convertImageToBase64(path)
                if (base64 != null) {
                    onDocumentUploaded(doc.key, base64)
                }
            }
        }
    }

    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val photoFile = createImageFile(context)
            currentPhotoPath = photoFile.absolutePath
            photoUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            photoUri?.let { uri ->
                cameraLauncher.launch(uri)
            }
        } else {
            Toast.makeText(
                context,
                "Camera permission is required to take photos",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun openCamera() {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            val photoFile = createImageFile(context)
            currentPhotoPath = photoFile.absolutePath
            photoUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            photoUri?.let { uri ->
                cameraLauncher.launch(uri)
            }
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun openGallery() {
        galleryLauncher.launch("image/*")
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF5F5F5),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = getDocumentIcon(doc.key), fontSize = 24.sp)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = doc.label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                val description = when {
                    doc.state == "rechazado" && !doc.observation.isNullOrEmpty() ->
                        "Obs: ${doc.observation}"
                    doc.state == "observado" -> "Necesita corrección"
                    doc.isPresent -> "Documento subido"
                    else -> "Requerido"
                }

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = when {
                        doc.state == "rechazado" -> Color(0xFFEF4444)
                        doc.state == "observado" -> Color(0xFFF59E0B)
                        else -> Color.Gray
                    }
                )

                // Show change option if uploaded
                if (doc.isPresent) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { openCamera() }
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFE0E0E0),
                            modifier = Modifier.size(48.dp, 36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "✓ Change",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Status badge
            when {
                doc.isPresent && doc.state == "aceptado" -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFE8F5E9)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Subido",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF4CAF50),
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
                doc.state == "rechazado" -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFEE2E2)
                    ) {
                        Text(
                            text = "Rechazado",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFEF4444),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                doc.state == "observado" -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFF3E0)
                    ) {
                        Text(
                            text = "Observado",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF59E0B),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                else -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFF3E0)
                    ) {
                        Text(
                            text = "Requerido",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFF9800),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Upload buttons (if not uploaded or rejected/observed)
        if (!doc.isPresent || doc.state == "rechazado" || doc.state == "observado") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { openCamera() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        Icons.Filled.AddCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Camera")
                }

                OutlinedButton(
                    onClick = { openGallery() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Gallery")
                }
            }
        }
    }
}


// Helper functions
private fun getDocumentIcon(key: String): String {
    return when {
        key.contains("dni") || key.contains("ce") || key.contains("pasaporte") -> "🪪"
        key.contains("licencia") -> "🚗"
        key.contains("recibo") -> "📄"
        key.contains("sentinel") -> "📸"
        key.contains("moto") -> "🏍️"
        key.contains("soat") -> "📋"
        key.contains("tarjeta") -> "💳"
        key.contains("vivienda") || key.contains("fachada") || key.contains("ubicacion") -> "🏠"
        key.contains("contrato") -> "📝"
        else -> "📄"
    }
}

private fun createImageFile(context: Context): File {
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val storageDir = context.getExternalFilesDir(null)
    return File.createTempFile(
        "JPEG_${timeStamp}_",
        ".jpg",
        storageDir
    )
}

private fun saveUriToFile(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)
        val file = createImageFile(context)
        val outputStream = file.outputStream()
        inputStream?.copyTo(outputStream)
        inputStream?.close()
        outputStream.close()
        file.absolutePath
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private fun convertImageToBase64(filePath: String): String? {
    return try {
        val file = File(filePath)
        if (!file.exists()) {
            return null
        }
        val bytes = file.readBytes()
        android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Preview(showBackground = true)
@Composable
fun EditExpedienteScreenPreview() {
    val mockUiState = EditExpedienteUiState(
        clienteName = "Carlos Alberto Mendoza",
        vehiculo = "Honda CB125F",
        nacionalidad = "Peruano",
        ocupacion = "Mototaxista",
        progress = 65,
        identityDocs = listOf(
            DocumentState("dni_frente", "DNI Frente", true, "aceptado", null),
            DocumentState("dni_reverso", "DNI Reverso", true, "aceptado", null)
        ),
        ingresosDocs = listOf(
            DocumentState("foto_moto", "Foto Moto", true, "aceptado", null),
            DocumentState("foto_soat", "Foto SOAT", false, "requerido", null)
        ),
        viviendaDocs = listOf(
            DocumentState("foto_fachada_domicilio", "Fachada Domicilio", true, "observado", "Imagen borrosa")
        ),
        updatedFields = mutableMapOf("ref_1_name" to "Juan")
    )

    MaterialTheme {
        EditExpedienteScreenContent(
            uiState = mockUiState
        )
    }
}
