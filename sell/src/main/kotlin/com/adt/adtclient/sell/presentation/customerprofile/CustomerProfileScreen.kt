package com.adt.adtclient.sell.presentation.customerprofile

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerProfileScreen(
    partnerId: Int,
    onBack: () -> Unit = {}
) {
    val viewModel = remember {
        com.adt.adtclient.sell.di.ServiceLocator.provideCustomerProfileViewModel(partnerId)
    }
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            scope.launch {
                snackbarHostState.showSnackbar("✅ Cambios guardados correctamente")
                viewModel.dismissSaveSuccess()
            }
        }
    }

    LaunchedEffect(uiState.saveError) {
        uiState.saveError?.let { error ->
            scope.launch { snackbarHostState.showSnackbar("❌ $error") }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil del Cliente", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            when {
                uiState.isLoading -> LoadingView()
                uiState.errorMessage != null -> ErrorView(
                    message = uiState.errorMessage ?: "Error desconocido",
                    onRetry = { viewModel.retry() }
                )
                uiState.customerProfile != null -> {
                    CustomerProfileContent(
                        uiState = uiState,
                        onOccupationChanged = { viewModel.onOccupationChanged(it) },
                        onNationalityChanged = { viewModel.onNationalityChanged(it) },
                        onPhoneChanged = { viewModel.onPhoneChanged(it) },
                        onMobileChanged = { viewModel.onMobileChanged(it) },
                        onEmailChanged = { viewModel.onEmailChanged(it) },
                        onStreetChanged = { viewModel.onStreetChanged(it) },
                        onCityChanged = { viewModel.onCityChanged(it) },
                        onSave = { viewModel.onSave() }
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Loading / Error
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun LoadingView() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = Color(0xFF643DF2), modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Cargando perfil...", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF6B7280))
        }
    }
}

@Composable
fun ErrorView(message: String, onRetry: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Error", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF6B7280), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF643DF2))) {
                Icon(Icons.Filled.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Reintentar")
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Main content
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerProfileContent(
    uiState: CustomerProfileUiState,
    onOccupationChanged: (String) -> Unit,
    onNationalityChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onMobileChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onStreetChanged: (String) -> Unit,
    onCityChanged: (String) -> Unit,
    onSave: () -> Unit
) {
    val profile = uiState.customerProfile!!
    val partner = profile.partner

    val nationalityOptions = mapOf(
        "peruana" to "Peruana", "argentina" to "Argentina", "bolivia" to "Bolivia",
        "brasil" to "Brasil", "chile" to "Chile", "colombia" to "Colombia",
        "costa_rica" to "Costa Rica", "cuba" to "Cuba",
        "republica_dominicana" to "República Dominicana", "ecuador" to "Ecuador",
        "el_salvador" to "El Salvador", "guatemala" to "Guatemala",
        "honduras" to "Honduras", "mexico" to "México", "nicaragua" to "Nicaragua",
        "panama" to "Panamá", "paraguay" to "Paraguay", "puerto_rico" to "Puerto Rico",
        "uruguay" to "Uruguay", "venezuela" to "Venezuela", "belice" to "Belice",
        "haiti" to "Haití", "guyana" to "Guyana", "suriname" to "Surinam",
        "guayana_francesa" to "Guayana Francesa", "otro" to "Otro"
    )

    val occupationOptions = mapOf(
        "mototaxista" to "Mototaxista",
        "mototaxista_empleado" to "Chofer de mototaxi (empleado)",
        "delivery" to "Repartidor / Delivery",
        "conductor_informal" to "Conductor de transporte informal (taxi, combi)",
        "comerciante_ambulante" to "Comerciante ambulante",
        "tiendecista" to "Pequeño comerciante / Tiendecista",
        "microempresario" to "Microempresario",
        "obrero_construccion" to "Trabajador de construcción",
        "obrero_general" to "Obrero general",
        "electricista" to "Electricista", "plomero" to "Plomero",
        "carpintero" to "Carpintero", "mecanico" to "Mecánico",
        "soldador" to "Soldador", "cerrajero" to "Cerrajero",
        "empleado_servicios" to "Empleado de servicios (hotel, retail, atención al cliente)",
        "jornalero" to "Trabajador por días / Jornalero",
        "agricultor" to "Agricultor / Campesino",
        "estudiante_trabajador" to "Estudiante con trabajo informal",
        "otro" to "Otro"
    )

    val cityOptions = mapOf(
        "Ancón" to "Ancón", "Ate" to "Ate", "Barranco" to "Barranco",
        "Breña" to "Breña", "Carabayllo" to "Carabayllo", "Chaclacayo" to "Chaclacayo",
        "Chorrillos" to "Chorrillos", "Cieneguilla" to "Cieneguilla", "Comas" to "Comas",
        "Callao" to "Callao", "El Agustino" to "El Agustino",
        "Independencia" to "Independencia", "Jesús María" to "Jesús María",
        "Lima (Cercado)" to "Lima (Cercado)", "Lurigancho" to "Lurigancho",
        "Lurín" to "Lurín", "Magdalena del Mar" to "Magdalena del Mar",
        "Miraflores" to "Miraflores", "La Molina" to "La Molina",
        "Los Olivos" to "Los Olivos", "Pueblo Libre" to "Pueblo Libre",
        "Pucusana" to "Pucusana", "Rímac" to "Rímac", "San Bartolo" to "San Bartolo",
        "San Borja" to "San Borja", "San Isidro" to "San Isidro",
        "San Juan de Lurigancho" to "San Juan de Lurigancho",
        "San Juan de Miraflores" to "San Juan de Miraflores",
        "San Martín de Porres" to "San Martín de Porres",
        "San Miguel" to "San Miguel", "Santa María del Mar" to "Santa María del Mar",
        "Santa Anita" to "Santa Anita", "Santiago de Surco" to "Santiago de Surco",
        "Surquillo" to "Surquillo", "Villa El Salvador" to "Villa El Salvador",
        "Villa María del Triunfo" to "Villa María del Triunfo",
        "Ventanilla" to "Ventanilla"
    )

    var expandedNationality by remember { mutableStateOf(false) }
    var expandedOccupation by remember { mutableStateOf(false) }
    var expandedCity by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // ── Header ──────────────────────────────────────────────────────
            item { ProfileHeader(partner = partner) }

            // ── Dirty banner ────────────────────────────────────────────────
            item {
                AnimatedVisibility(
                    visible = uiState.isDirty,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF643DF2).copy(alpha = 0.08f))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = null,
                            tint = Color(0xFF643DF2),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Tienes cambios sin guardar",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF643DF2),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // ── Section: Información Personal ───────────────────────────────
            item {
                Spacer(modifier = Modifier.height(20.dp))
                SectionTitle("INFORMACIÓN PERSONAL")
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                ProfileEditCard {
                    // Nationality dropdown
                    ProfileDropdownField(
                        label = "Nacionalidad",
                        icon = Icons.Filled.Flag,
                        selectedKey = uiState.selectedNationality,
                        options = nationalityOptions,
                        expanded = expandedNationality,
                        onExpandedChange = { expandedNationality = it },
                        onSelected = { onNationalityChanged(it); expandedNationality = false }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Occupation dropdown
                    ProfileDropdownField(
                        label = "Ocupación",
                        icon = Icons.Filled.Work,
                        selectedKey = uiState.selectedOccupation,
                        options = occupationOptions,
                        expanded = expandedOccupation,
                        onExpandedChange = { expandedOccupation = it },
                        onSelected = { onOccupationChanged(it); expandedOccupation = false }
                    )
                }
            }

            // ── Section: Contacto ────────────────────────────────────────────
            item {
                Spacer(modifier = Modifier.height(20.dp))
                SectionTitle("CONTACTO")
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                ProfileEditCard {
                    ProfileTextField(
                        label = "Teléfono fijo",
                        icon = Icons.Filled.Phone,
                        value = uiState.phone,
                        onValueChange = onPhoneChanged,
                        keyboardType = KeyboardType.Phone
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileTextField(
                        label = "Celular",
                        icon = Icons.Filled.PhoneAndroid,
                        value = uiState.mobile,
                        onValueChange = onMobileChanged,
                        keyboardType = KeyboardType.Phone
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileTextField(
                        label = "Correo electrónico",
                        icon = Icons.Filled.Email,
                        value = uiState.email,
                        onValueChange = onEmailChanged,
                        keyboardType = KeyboardType.Email
                    )
                }
            }

            // ── Section: Dirección ───────────────────────────────────────────
            item {
                Spacer(modifier = Modifier.height(20.dp))
                SectionTitle("DIRECCIÓN")
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                ProfileEditCard {
                    ProfileTextField(
                        label = "Dirección / Calle",
                        icon = Icons.Filled.Home,
                        value = uiState.street,
                        onValueChange = onStreetChanged
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileDropdownField(
                        label = "Distrito",
                        icon = Icons.Filled.LocationOn,
                        selectedKey = uiState.selectedCity,
                        options = cityOptions,
                        expanded = expandedCity,
                        onExpandedChange = { expandedCity = it },
                        onSelected = { onCityChanged(it); expandedCity = false }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        // ── Sticky save button (shown only when dirty) ───────────────────────
        AnimatedVisibility(
            visible = uiState.isDirty || uiState.isSaving,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Button(
                    onClick = onSave,
                    enabled = uiState.isDirty && !uiState.isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF643DF2),
                        disabledContainerColor = Color(0xFF643DF2).copy(alpha = 0.6f)
                    )
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Guardando cambios...", fontSize = 16.sp)
                    } else {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Guardar cambios", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Reusable card wrapper
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ProfileEditCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            content = content
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Reusable text field
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun ProfileTextField(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            Icon(icon, contentDescription = null, tint = Color(0xFF643DF2), modifier = Modifier.size(20.dp))
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Color(0xFFF9F9F9),
            focusedContainerColor = Color.White,
            focusedBorderColor = Color(0xFF643DF2),
            unfocusedBorderColor = Color(0xFFE0E0E0)
        )
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Reusable dropdown field
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileDropdownField(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selectedKey: String,
    options: Map<String, String>,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelected: (String) -> Unit
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = options[selectedKey] ?: selectedKey,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            leadingIcon = {
                Icon(icon, contentDescription = null, tint = Color(0xFF643DF2), modifier = Modifier.size(20.dp))
            },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color(0xFFF9F9F9),
                focusedContainerColor = Color.White,
                focusedBorderColor = Color(0xFF643DF2),
                unfocusedBorderColor = Color(0xFFE0E0E0)
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) }
        ) {
            options.forEach { (key, displayLabel) ->
                DropdownMenuItem(
                    text = { Text(displayLabel) },
                    onClick = { onSelected(key) }
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Profile header (unchanged visual)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun ProfileHeader(partner: com.adt.adtclient.sell.domain.model.PartnerDetail) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E3A5F)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(52.dp))
            }
            if (partner.isVerified) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF643DF2))
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = partner.name,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
        Spacer(modifier = Modifier.height(4.dp))
        if (partner.isVerified) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF643DF2), modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("CLIENTE VERIFICADO", style = MaterialTheme.typography.labelSmall, color = Color(0xFF643DF2), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Badge, contentDescription = null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                "DNI: ***${partner.documentNumber.takeLast(4)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF9CA3AF)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Section title
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = Color(0xFF9CA3AF),
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Preview
@Composable
private fun PreviewProfile() {}
