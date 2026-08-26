package com.adt.adtclient.sell.presentation.updatepartner

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.sell.ui.theme.AdtcorporationTheme

private val AdtPrimary = Color(0xFF1A237E)
private val AdtBackground = Color(0xFFF8F9FE)
private val TextSecondary = Color(0xFF757575)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatePartnerScreen(
    viewModel: UpdatePartnerViewModel,
    onBack: () -> Unit = {},
    onPartnerUpdated: (Int, String, String?, String?) -> Unit = { _, _, _, _ -> }
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.updatedPartner) {
        if (uiState.updatedPartner != null) {
            onPartnerUpdated(
                uiState.updatedPartner!!.id,
                uiState.updatedPartner!!.name,
                uiState.nationality,
                uiState.occupation
            )
        }
    }

    UpdatePartnerContent(
        uiState = uiState,
        onBack = onBack,
        onNameChanged = { viewModel.onNameChanged(it) },
        onNationalityChanged = { viewModel.onNationalityChanged(it) },
        onOccupationChanged = { viewModel.onOccupationChanged(it) },
        onMobileChanged = { viewModel.onMobileChanged(it) },
        onPhoneChanged = { viewModel.onPhoneChanged(it) },
        onEmailChanged = { viewModel.onEmailChanged(it) },
        onStreetChanged = { viewModel.onStreetChanged(it) },
        onCityChanged = { viewModel.onCityChanged(it) },
        onStateIdChanged = { viewModel.onStateIdChanged(it) },
        onMaritalStatusChanged = { viewModel.onMaritalStatusChanged(it) },
        onChildrenCountChanged = { viewModel.onChildrenCountChanged(it) },
        onUpdatePartner = { viewModel.onUpdatePartner() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdatePartnerContent(
    uiState: UpdatePartnerUiState,
    onBack: () -> Unit,
    onNameChanged: (String) -> Unit,
    onNationalityChanged: (String) -> Unit,
    onOccupationChanged: (String) -> Unit,
    onMobileChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onStreetChanged: (String) -> Unit,
    onCityChanged: (String) -> Unit,
    onStateIdChanged: (String) -> Unit,
    onMaritalStatusChanged: (String) -> Unit,
    onChildrenCountChanged: (String) -> Unit,
    onUpdatePartner: () -> Unit
) {
    val pendingFields = remember(uiState) {
        mutableListOf<String>().apply {
            if (uiState.name.isBlank()) add("Nombre")
            if (uiState.nationality.isBlank()) add("Nacionalidad")
            if (uiState.occupation.isBlank()) add("Ocupación")
            if (uiState.mobile.isBlank()) add("Celular")
            if (uiState.phone.isBlank()) add("Teléfono")
            if (uiState.email.isBlank()) add("Email")
            if (uiState.street.isBlank()) add("Dirección")
            if (uiState.city.isBlank()) add("Ciudad/Distrito")
            if (uiState.stateId.isBlank()) add("Departamento")
            if (uiState.maritalStatus.isBlank()) add("Estado Civil")
            if (uiState.childrenCount.isBlank()) add("Número de Hijos")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Actualizar Información", fontWeight = FontWeight.Bold, color = AdtPrimary, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Atrás", tint = AdtPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Filled.AccountCircle, contentDescription = "Perfil", tint = AdtPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        bottomBar = {
            val isFormValid = uiState.name.isNotBlank() &&
                    uiState.nameError == null &&
                    uiState.mobileError == null &&
                    uiState.phoneError == null &&
                    uiState.streetError == null &&
                    uiState.nationality.isNotBlank() &&
                    uiState.occupation.isNotBlank() &&
                    uiState.mobile.isNotBlank() &&
                    uiState.phone.isNotBlank() &&
                    uiState.email.isNotBlank() &&
                    uiState.street.isNotBlank() &&
                    uiState.city.isNotBlank() &&
                    uiState.stateId.isNotBlank() &&
                    uiState.maritalStatus.isNotBlank() &&
                    uiState.childrenCount.isNotBlank()

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = onUpdatePartner,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AdtPrimary),
                    enabled = !uiState.isLoading && isFormValid
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Actualizar y Continuar", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        },
        containerColor = AdtBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Completar Datos del Cliente",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = AdtPrimary
                )
                
                if (pendingFields.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFF3E0),
                        border = BorderStroke(1.dp, Color(0xFFFFCC80))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFFF9800), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Campos Pendientes (${pendingFields.size})",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE65100)
                                )
                            }
                            Text(
                                text = "Faltan: ${pendingFields.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFBF360C),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }

            // --- SECCIÓN: INFORMACIÓN PERSONAL ---
            item {
                FormSection(title = "Información Personal", icon = Icons.Filled.PersonOutline) {
                    CustomLabeledTextField(
                        label = "Nombre Completo",
                        value = uiState.name,
                        onValueChange = onNameChanged,
                        placeholder = "Ej. Juan Alberto Pérez García",
                        required = true,
                        isError = uiState.nameError != null,
                        supportingText = uiState.nameError
                    )

                    CustomLabeledTextField(
                        label = "Número de Documento",
                        value = uiState.documentNumber,
                        onValueChange = {},
                        placeholder = "8 dígitos",
                        enabled = false,
                        required = true
                    )

                    val nationalityOptions = mapOf(
                        "peruana" to "Peruana", "argentina" to "Argentina", "bolivia" to "Bolivia",
                        "brasil" to "Brasil", "chile" to "Chile", "colombia" to "Colombia",
                        "mexico" to "México", "venezuela" to "Venezuela", "otro" to "Otro"
                    )
                    CustomDropdownField(
                        label = "Nacionalidad",
                        value = nationalityOptions[uiState.nationality] ?: "",
                        options = nationalityOptions,
                        onOptionSelected = onNationalityChanged,
                        required = true,
                        placeholder = "Seleccione nacionalidad"
                    )

                    val occupationOptions = mapOf(
                        "mototaxista" to "Mototaxista",
                        "delivery" to "Repartidor / Delivery",
                        "microempresario" to "Microempresario",
                        "obrero_general" to "Obrero general",
                        "empleado_servicios" to "Empleado de servicios",
                        "otro" to "Otro"
                    )
                    CustomDropdownField(
                        label = "Ocupación",
                        value = occupationOptions[uiState.occupation] ?: "",
                        options = occupationOptions,
                        onOptionSelected = onOccupationChanged,
                        required = true,
                        placeholder = "Seleccione ocupación"
                    )

                    val maritalStatusOptions = mapOf(
                        "soltero" to "Soltero", "casado" to "Casado", "conviviente" to "Conviviente",
                        "divorciado" to "Divorciado", "viudo" to "Viudo"
                    )
                    CustomDropdownField(
                        label = "Estado Civil",
                        value = maritalStatusOptions[uiState.maritalStatus] ?: "",
                        options = maritalStatusOptions,
                        onOptionSelected = onMaritalStatusChanged,
                        required = true,
                        placeholder = "Seleccione estado civil"
                    )

                    val childrenCountOptions = mapOf(
                        "0" to "0", "1" to "1", "2" to "2", "3" to "3", "4+" to "4 o más"
                    )
                    CustomDropdownField(
                        label = "Número de Hijos",
                        value = childrenCountOptions[uiState.childrenCount] ?: "",
                        options = childrenCountOptions,
                        onOptionSelected = onChildrenCountChanged,
                        required = true,
                        placeholder = "Seleccione cantidad"
                    )
                }
            }

            // --- SECCIÓN: INFORMACIÓN DE CONTACTO ---
            item {
                FormSection(title = "Información de Contacto", icon = Icons.Filled.ContactPage) {
                    CustomLabeledTextField(
                        label = "Celular",
                        value = uiState.mobile,
                        onValueChange = onMobileChanged,
                        placeholder = "+51 999 999 999",
                        required = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = uiState.mobileError != null,
                        supportingText = uiState.mobileError
                    )

                    CustomLabeledTextField(
                        label = "Teléfono Secundario",
                        value = uiState.phone,
                        onValueChange = onPhoneChanged,
                        placeholder = "966383406",
                        required = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = uiState.phoneError != null,
                        supportingText = uiState.phoneError
                    )

                    CustomLabeledTextField(
                        label = "Correo Electrónico",
                        value = uiState.email,
                        onValueChange = onEmailChanged,
                        placeholder = "usuario@ejemplo.com",
                        required = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )

                    CustomLabeledTextField(
                        label = "Dirección de Domicilio",
                        value = uiState.street,
                        onValueChange = onStreetChanged,
                        placeholder = "Av. Las Camelias 123, San Isidro, Lima",
                        required = true,
                        isError = uiState.streetError != null,
                        supportingText = uiState.streetError
                    )

                    val cityOptions = mapOf(
                        "ANC" to "Ancón", "ATE" to "Ate", "BAR" to "Barranco", "BRE" to "Breña", "CAR" to "Carabayllo",
                        "CHA" to "Chaclacayo", "CHL" to "Chorrillos", "CIE" to "Cieneguilla", "COM" to "Comas",
                        "CALL" to "Callao", "ELI" to "El Agustino", "IND" to "Independencia", "JES" to "Jesús María",
                        "LIM" to "Lima (Cercado)", "LUR" to "Lurigancho", "LUC" to "Lurín", "MAG" to "Magdalena del Mar",
                        "MIR" to "Miraflores", "MOL" to "La Molina", "OLI" to "Los Olivos", "PUE" to "Pueblo Libre",
                        "PUC" to "Pucusana", "RIM" to "Rímac", "SAB" to "San Bartolo", "SBN" to "San Borja",
                        "SIS" to "San Isidro", "SJL" to "San Juan de Lurigancho", "SJM" to "San Juan de Miraflores",
                        "SMA" to "San Martín de Porres", "SMD" to "San Miguel", "SMP" to "Santa María del Mar",
                        "STA" to "Santa Anita", "SUR" to "Santiago de Surco", "SUR2" to "Surquillo",
                        "VEC" to "Villa El Salvador", "VMA" to "Villa María del Triunfo", "VENT" to "Ventanilla"
                    )
                    CustomDropdownField(
                        label = "Ciudad / Distrito",
                        value = cityOptions.entries.find { it.value == uiState.city }?.value ?: uiState.city,
                        options = cityOptions,
                        onOptionSelected = onCityChanged,
                        required = true,
                        placeholder = "Seleccione ciudad",
                        useValueAsKey = true
                    )

                    val stateOptions = mapOf(
                        "CAL" to "Callao",
                        "LIM" to "Lima"
                    )
                    CustomDropdownField(
                        label = "Departamento/Provincia",
                        value = stateOptions[uiState.stateId] ?: "",
                        options = stateOptions,
                        onOptionSelected = onStateIdChanged,
                        required = true,
                        placeholder = "Seleccione departamento"
                    )
                }
            }

            if (uiState.errorMessage != null || uiState.successMessage != null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = if (uiState.successMessage != null) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (uiState.successMessage != null) Icons.Default.CheckCircle else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (uiState.successMessage != null) Color(0xFF2E7D32) else Color.Red
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = uiState.successMessage ?: uiState.errorMessage ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (uiState.successMessage != null) Color(0xFF2E7D32) else Color.Red
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun FormSection(
    title: String,
    icon: ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE0E0E0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = AdtPrimary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AdtPrimary
                )
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFEEEEEE))
            content()
        }
    }
}

@Composable
fun CustomLabeledTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    required: Boolean = false,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    isError: Boolean = false,
    supportingText: String? = null
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = AdtPrimary
            )
            if (required) {
                Text(text = " *", color = Color.Red)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            placeholder = { Text(placeholder, color = Color.Gray, fontSize = 14.sp) },
            shape = RoundedCornerShape(8.dp),
            keyboardOptions = keyboardOptions,
            isError = isError,
            supportingText = if (supportingText != null) { { Text(supportingText) } } else null,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = if (enabled) Color.White else Color(0xFFF5F5F5),
                focusedContainerColor = if (enabled) Color.White else Color(0xFFF5F5F5),
                unfocusedBorderColor = Color(0xFFE0E0E0),
                focusedBorderColor = AdtPrimary,
                disabledTextColor = Color.Gray,
                disabledBorderColor = Color(0xFFEEEEEE)
            ),
            singleLine = true
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDropdownField(
    label: String,
    value: String,
    options: Map<String, String>,
    onOptionSelected: (String) -> Unit,
    placeholder: String,
    required: Boolean = false,
    useValueAsKey: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = AdtPrimary
            )
            if (required) {
                Text(text = " *", color = Color.Red)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                placeholder = { Text(placeholder, color = Color.Gray, fontSize = 14.sp) },
                shape = RoundedCornerShape(8.dp),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = Color(0xFFE0E0E0),
                    focusedBorderColor = AdtPrimary
                )
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                options.forEach { (key, labelText) ->
                    DropdownMenuItem(
                        text = { Text(labelText) },
                        onClick = {
                            onOptionSelected(if (useValueAsKey) labelText else key)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UpdatePartnerScreenPreview() {
    AdtcorporationTheme {
        UpdatePartnerContent(
            uiState = UpdatePartnerUiState(
                name = "Carlos Mendoza",
                documentNumber = "45829304",
                nationality = "peruana",
                occupation = "", // Missing
                mobile = "966383406",
                phone = "", // Missing
                email = "carlos@example.com",
                street = "", // Missing
                city = "Ate",
                stateId = "LIM",
                maritalStatus = "casado",
                childrenCount = "2"
            ),
            onBack = {},
            onNameChanged = {},
            onNationalityChanged = {},
            onOccupationChanged = {},
            onMobileChanged = {},
            onPhoneChanged = {},
            onEmailChanged = {},
            onStreetChanged = {},
            onCityChanged = {},
            onStateIdChanged = {},
            onMaritalStatusChanged = {},
            onChildrenCountChanged = {},
            onUpdatePartner = {}
        )
    }
}
