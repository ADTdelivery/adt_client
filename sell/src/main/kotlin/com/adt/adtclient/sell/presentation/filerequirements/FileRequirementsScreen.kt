package com.adt.adtclient.sell.presentation.filerequirements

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
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.adt.adtclient.sell.domain.model.*
import com.adt.adtclient.sell.ui.components.createImageFile
import com.adt.adtclient.sell.ui.components.saveUriToFile
import com.adt.adtclient.sell.ui.components.convertImageToBase64
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileRequirementsScreen(
    partnerId: Int,
    partnerName: String,
    vehicleId: Int,
    nationality: String?,
    occupation: String?,
    asesoraId: Int,
    onBack: () -> Unit = {},
    onContinueToStep2: () -> Unit = {}
) {
    val viewModel = remember {
        com.adt.adtclient.sell.di.ServiceLocator.provideFileRequirementsViewModel(
            partnerId, partnerName, vehicleId, nationality, occupation, asesoraId
        )
    }
    val state = viewModel.uiState.collectAsState()
    val uiState = state.value

    // Navigate cuando se complete
    LaunchedEffect(uiState.expedienteId) {
        if (uiState.expedienteId != null) {
            onContinueToStep2()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Requisitos del Expediente") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            // Progress Bar
            item {
                ProgressIndicator(
                    progress = uiState.progressPercentage,
                    currentStep = 1,
                    totalSteps = 3
                )
            }

            // Client Info Card
            item {
                ClientInfoCard(
                    partnerName = uiState.partnerName,
                    odooId = uiState.odooId
                )
            }

            // Vehicle Info Card
            item {
                uiState.vehicle?.let { vehicle ->
                    VehicleInfoCard(vehicle = vehicle)
                }
            }

            // Step 1 Header
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Paso 1: Recopilación de Documentos",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Text(
                    text = "Por favor, suba los siguientes documentos requeridos para proceder con la solicitud de préstamo del vehículo.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            // 📂 1. DOCUMENTOS DE IDENTIDAD
            if (uiState.section1Documents.isNotEmpty()) {
                item {
                    SectionHeader(
                        number = "1",
                        title = "Documentos de Identidad",
                        icon = "🪪"
                    )
                }
                items(uiState.section1Documents) { document ->
                    DocumentCard(
                        document = document,
                        onUploadClick = { imagePath ->
                            viewModel.onDocumentUploaded(document.type, imagePath)
                        },
                        onChangeClick = { imagePath ->
                            viewModel.onDocumentUploaded(document.type, imagePath)
                        }
                    )
                }
            }

            // 📊 2. INFORMACIÓN SENTINEL
            if (uiState.section2Documents.isNotEmpty()) {
                item {
                    SectionHeader(
                        number = "2",
                        title = "Información Sentinel",
                        icon = "📊"
                    )
                }
                items(uiState.section2Documents) { document ->
                    DocumentCard(
                        document = document,
                        onUploadClick = { imagePath ->
                            viewModel.onDocumentUploaded(document.type, imagePath)
                        },
                        onChangeClick = { imagePath ->
                            viewModel.onDocumentUploaded(document.type, imagePath)
                        }
                    )
                }
            }

            // 🧑‍🔧 3. INGRESOS DE TRABAJO
            if (uiState.section3Documents.isNotEmpty()) {
                item {
                    SectionHeader(
                        number = "3",
                        title = "Ingresos de Trabajo",
                        icon = if (occupation?.lowercase()?.contains("mototaxi") == true) "🏍️" else "🏢"
                    )
                }
                items(uiState.section3Documents) { document ->
                    DocumentCard(
                        document = document,
                        onUploadClick = { imagePath ->
                            viewModel.onDocumentUploaded(document.type, imagePath)
                        },
                        onChangeClick = { imagePath ->
                            viewModel.onDocumentUploaded(document.type, imagePath)
                        }
                    )
                }

                // Campos de texto para MOTOTAXISTA
                if (occupation?.lowercase()?.contains("mototaxi") == true) {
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
                                    value = uiState.gananciaDiariaMensual,
                                    onValueChange = {
                                        viewModel.onTextFieldChanged("ganancia_diaria_mensual", it)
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
                                    value = uiState.tiempoTrabajando,
                                    onValueChange = {
                                        viewModel.onTextFieldChanged("tiempo_trabajando", it)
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
                                    value = uiState.motoEmpresa,
                                    onValueChange = {
                                        viewModel.onTextFieldChanged("moto_empresa", it)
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
                                        value = when (uiState.motoPropiedad) {
                                            MotoOwnership.PROPIA -> "Propia"
                                            MotoOwnership.ALQUILADA -> "Alquilada"
                                            null -> ""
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
                                                viewModel.onMotoOwnershipChanged(MotoOwnership.PROPIA)
                                                expandedMoto = false
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Alquilada") },
                                            onClick = {
                                                viewModel.onMotoOwnershipChanged(MotoOwnership.ALQUILADA)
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
                if (occupation?.lowercase()?.contains("mototaxi") == false) {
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
                                    value = uiState.gananciaDiariaMensualNo,
                                    onValueChange = {
                                        viewModel.onTextFieldChanged("ganancia_diaria_mensual_no", it)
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
                                    value = uiState.tiempoTrabajandoNo,
                                    onValueChange = {
                                        viewModel.onTextFieldChanged("tiempo_trabajando_no", it)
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

            // 🏠 4. UBICACIÓN Y VIVIENDA
            if (uiState.section4Documents.isNotEmpty()) {
                item {
                    SectionHeader(
                        number = "4",
                        title = "Ubicación y Vivienda",
                        icon = "🏠"
                    )
                }
                items(uiState.section4Documents) { document ->
                    DocumentCard(
                        document = document,
                        onUploadClick = { imagePath ->
                            viewModel.onDocumentUploaded(document.type, imagePath)
                        },
                        onChangeClick = { imagePath ->
                            viewModel.onDocumentUploaded(document.type, imagePath)
                        }
                    )
                }

                // Campos adicionales de vivienda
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
                            var expandedVivienda by remember { mutableStateOf(false) }

                            ExposedDropdownMenuBox(
                                expanded = expandedVivienda,
                                onExpandedChange = { expandedVivienda = !expandedVivienda },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = when (uiState.tipoVivienda) {
                                        HousingType.ALQUILADA -> "Alquilada"
                                        HousingType.PROPIA -> "Propia"
                                        HousingType.FAMILIAR -> "Familiar"
                                        null -> ""
                                    },
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Tipo de vivienda") },
                                    placeholder = { Text("Seleccione una opción") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVivienda)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor(),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                                )

                                ExposedDropdownMenu(
                                    expanded = expandedVivienda,
                                    onDismissRequest = { expandedVivienda = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Alquilada") },
                                        onClick = {
                                            viewModel.onHousingTypeChanged(HousingType.ALQUILADA)
                                            expandedVivienda = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Propia") },
                                        onClick = {
                                            viewModel.onHousingTypeChanged(HousingType.PROPIA)
                                            expandedVivienda = false
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Familiar") },
                                        onClick = {
                                            viewModel.onHousingTypeChanged(HousingType.FAMILIAR)
                                            expandedVivienda = false
                                        }
                                    )
                                }
                            }

                            // Campos condicionales según tipo de vivienda
                            if (uiState.tipoVivienda == HousingType.ALQUILADA) {
                                Spacer(modifier = Modifier.height(12.dp))

                                // Número del dueño / contacto
                                OutlinedTextField(
                                    value = uiState.propietarioContacto,
                                    onValueChange = {
                                        viewModel.onTextFieldChanged("propietario_contacto", it)
                                    },
                                    label = { Text("Número del dueño / contacto") },
                                    placeholder = { Text("Ej: 987654321") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Tiempo viviendo
                                OutlinedTextField(
                                    value = uiState.tiempoViviendo,
                                    onValueChange = {
                                        viewModel.onTextFieldChanged("tiempo_viviendo", it)
                                    },
                                    label = { Text("Tiempo viviendo") },
                                    placeholder = { Text("Ej: 6 meses") },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp)
                                )
                            } else if (uiState.tipoVivienda != null) {
                                // Para Propia o Familiar, solo mostrar tiempo viviendo
                                Spacer(modifier = Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = uiState.tiempoViviendo,
                                    onValueChange = {
                                        viewModel.onTextFieldChanged("tiempo_viviendo", it)
                                    },
                                    label = { Text("Tiempo viviendo") },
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

            // 👥 5. REFERENCIAS
            item {
                SectionHeader(
                    number = "5",
                    title = "Referencias",
                    icon = "👥"
                )
            }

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
                                viewModel.onTextFieldChanged("ref_1_name", it)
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
                                viewModel.onTextFieldChanged("ref_1_phone", it)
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
                                value = when (uiState.ref1Vinculo) {
                                    ReferenceRelation.FAMILIA -> "Familiar"
                                    ReferenceRelation.AMIGO -> "Amigo"
                                    ReferenceRelation.COLEGA -> "Colega"
                                    ReferenceRelation.OTRO -> "Otro"
                                    null -> ""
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
                                        viewModel.onRef1VinculoChanged(ReferenceRelation.FAMILIA)
                                        expandedVinculo = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Amigo") },
                                    onClick = {
                                        viewModel.onRef1VinculoChanged(ReferenceRelation.AMIGO)
                                        expandedVinculo = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Colega") },
                                    onClick = {
                                        viewModel.onRef1VinculoChanged(ReferenceRelation.COLEGA)
                                        expandedVinculo = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Otro") },
                                    onClick = {
                                        viewModel.onRef1VinculoChanged(ReferenceRelation.OTRO)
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

                        // Nombre
                        OutlinedTextField(
                            value = uiState.ref2Name,
                            onValueChange = {
                                viewModel.onTextFieldChanged("ref_2_name", it)
                            },
                            label = { Text("Nombre") },
                            placeholder = { Text("Ej: María García") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Teléfono
                        OutlinedTextField(
                            value = uiState.ref2Phone,
                            onValueChange = {
                                viewModel.onTextFieldChanged("ref_2_phone", it)
                            },
                            label = { Text("Teléfono") },
                            placeholder = { Text("Ej: 987654321") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Vínculo (Dropdown)
                        var expandedVinculo2 by remember { mutableStateOf(false) }

                        ExposedDropdownMenuBox(
                            expanded = expandedVinculo2,
                            onExpandedChange = { expandedVinculo2 = !expandedVinculo2 },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = when (uiState.ref2Vinculo) {
                                    ReferenceRelation.FAMILIA -> "Familiar"
                                    ReferenceRelation.AMIGO -> "Amigo"
                                    ReferenceRelation.COLEGA -> "Colega"
                                    ReferenceRelation.OTRO -> "Otro"
                                    null -> ""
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
                                        viewModel.onRef2VinculoChanged(ReferenceRelation.FAMILIA)
                                        expandedVinculo2 = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Amigo") },
                                    onClick = {
                                        viewModel.onRef2VinculoChanged(ReferenceRelation.AMIGO)
                                        expandedVinculo2 = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Colega") },
                                    onClick = {
                                        viewModel.onRef2VinculoChanged(ReferenceRelation.COLEGA)
                                        expandedVinculo2 = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Otro") },
                                    onClick = {
                                        viewModel.onRef2VinculoChanged(ReferenceRelation.OTRO)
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

                        // Nombre
                        OutlinedTextField(
                            value = uiState.ref3Name,
                            onValueChange = {
                                viewModel.onTextFieldChanged("ref_3_name", it)
                            },
                            label = { Text("Nombre") },
                            placeholder = { Text("Ej: Carlos López") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Teléfono
                        OutlinedTextField(
                            value = uiState.ref3Phone,
                            onValueChange = {
                                viewModel.onTextFieldChanged("ref_3_phone", it)
                            },
                            label = { Text("Teléfono") },
                            placeholder = { Text("Ej: 987654321") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Vínculo (Dropdown)
                        var expandedVinculo3 by remember { mutableStateOf(false) }

                        ExposedDropdownMenuBox(
                            expanded = expandedVinculo3,
                            onExpandedChange = { expandedVinculo3 = !expandedVinculo3 },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = when (uiState.ref3Vinculo) {
                                    ReferenceRelation.FAMILIA -> "Familiar"
                                    ReferenceRelation.AMIGO -> "Amigo"
                                    ReferenceRelation.COLEGA -> "Colega"
                                    ReferenceRelation.OTRO -> "Otro"
                                    null -> ""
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
                                        viewModel.onRef3VinculoChanged(ReferenceRelation.FAMILIA)
                                        expandedVinculo3 = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Amigo") },
                                    onClick = {
                                        viewModel.onRef3VinculoChanged(ReferenceRelation.AMIGO)
                                        expandedVinculo3 = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Colega") },
                                    onClick = {
                                        viewModel.onRef3VinculoChanged(ReferenceRelation.COLEGA)
                                        expandedVinculo3 = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Otro") },
                                    onClick = {
                                        viewModel.onRef3VinculoChanged(ReferenceRelation.OTRO)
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

                        // Nombre
                        OutlinedTextField(
                            value = uiState.ref4Name,
                            onValueChange = {
                                viewModel.onTextFieldChanged("ref_4_name", it)
                            },
                            label = { Text("Nombre") },
                            placeholder = { Text("Ej: Ana Rodríguez") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Teléfono
                        OutlinedTextField(
                            value = uiState.ref4Phone,
                            onValueChange = {
                                viewModel.onTextFieldChanged("ref_4_phone", it)
                            },
                            label = { Text("Teléfono") },
                            placeholder = { Text("Ej: 987654321") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Vínculo (Dropdown)
                        var expandedVinculo4 by remember { mutableStateOf(false) }

                        ExposedDropdownMenuBox(
                            expanded = expandedVinculo4,
                            onExpandedChange = { expandedVinculo4 = !expandedVinculo4 },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = when (uiState.ref4Vinculo) {
                                    ReferenceRelation.FAMILIA -> "Familiar"
                                    ReferenceRelation.AMIGO -> "Amigo"
                                    ReferenceRelation.COLEGA -> "Colega"
                                    ReferenceRelation.OTRO -> "Otro"
                                    null -> ""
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
                                        viewModel.onRef4VinculoChanged(ReferenceRelation.FAMILIA)
                                        expandedVinculo4 = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Amigo") },
                                    onClick = {
                                        viewModel.onRef4VinculoChanged(ReferenceRelation.AMIGO)
                                        expandedVinculo4 = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Colega") },
                                    onClick = {
                                        viewModel.onRef4VinculoChanged(ReferenceRelation.COLEGA)
                                        expandedVinculo4 = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Otro") },
                                    onClick = {
                                        viewModel.onRef4VinculoChanged(ReferenceRelation.OTRO)
                                        expandedVinculo4 = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Error message
            if (uiState.errorMessage != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            color = Color(0xFFD32F2F),
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            // Continue Button
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.onSaveAndContinue() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.canContinue) Color(0xFF00E676) else Color.Gray
                    ),
                    enabled = uiState.canContinue && !uiState.isSyncing
                ) {
                    if (uiState.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.Black,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sincronizando...",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "Guardar y Continuar al Paso 2",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }

                if (uiState.remainingFiles > 0) {
                    Text(
                        text = "${uiState.remainingFiles} ARCHIVOS REQUERIDOS PENDIENTES",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Footer spacing
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun SectionHeader(number: String, title: String, icon: String) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFE8F5E9)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = icon,
                fontSize = 24.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "$number. $title",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )
        }
    }
}

@Composable
fun ProgressIndicator(progress: Float, currentStep: Int, totalSteps: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            repeat(totalSteps) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .padding(horizontal = 2.dp)
                        .background(
                            color = if (index < currentStep) Color(0xFF00E676) else Color(0xFFE0E0E0),
                            shape = RoundedCornerShape(2.dp)
                        )
                )
            }
        }
    }
}

@Composable
fun ClientInfoCard(partnerName: String, odooId: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Person,
                    contentDescription = null,
                    tint = Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "INFORMACIÓN DEL CLIENTE",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.weight(1f))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFE8F5E9)
                ) {
                    Text(
                        text = "VERIFICADO EN ODOO",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = partnerName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "ID: $odooId",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun VehicleInfoCard(vehicle: Vehicle) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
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
            // Vehicle Icon
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF5F5F5),
                modifier = Modifier.size(60.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "🚗", fontSize = 32.sp)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = vehicle.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = vehicle.motor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCurrency(vehicle.price),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Precio Total",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun DocumentCard(
    document: DocumentRequirement,
    onUploadClick: (String) -> Unit,
    onChangeClick: (String) -> Unit
) {
    val context = LocalContext.current
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var currentPhotoPath by remember { mutableStateOf<String?>(null) }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && currentPhotoPath != null) {
            onUploadClick(currentPhotoPath!!)
        }
    }

    // Gallery launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val path = saveUriToFile(context, it)
            if (path != null) {
                onUploadClick(path)
            }
        }
    }

    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Permission granted, open camera
            val photoFile = createImageFile(context)
            currentPhotoPath = photoFile.absolutePath
            photoUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.sellprovider",
                photoFile
            )
            photoUri?.let { uri ->
                cameraLauncher.launch(uri)
            }
        } else {
            // Permission denied
            Toast.makeText(
                context,
                "Se requiere permiso de cámara para tomar fotos",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun openCamera() {
        // Check if permission is already granted
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            // Permission already granted, open camera
            val photoFile = createImageFile(context)
            currentPhotoPath = photoFile.absolutePath
            photoUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.sellprovider",
                photoFile
            )
            photoUri?.let { uri ->
                cameraLauncher.launch(uri)
            }
        } else {
            // Request permission
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun openGallery() {
        galleryLauncher.launch("image/*")
    }

    Card(
        // ...existing code...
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
                    Text(text = document.icon, fontSize = 24.sp)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = document.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = document.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )

                // Show uploaded image preview if exists
                if (document.status == DocumentStatus.UPLOADED) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            openCamera()
                        }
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
                            text = "✓ Cambiar",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Status/Action
            when (document.status) {
                DocumentStatus.UPLOADED -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFE8F5E9)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SUBIDO",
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
                DocumentStatus.REQUIRED -> {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFF3E0)
                    ) {
                        Text(
                            text = "REQUERIDO",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFF9800),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                else -> {}
            }
        }

        // Upload buttons
        if (document.status != DocumentStatus.UPLOADED) {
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
                    Text("Cámara")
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
                    Text("Galería")
                }
            }
        }
    }
}


fun formatCurrency(amount: Double): String {
    return "S/ ${String.format("%,.0f", amount)}"
}
