package com.adt.adtclient.sell.presentation.referencias

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import com.adt.adtclient.sell.ui.components.SectionSyncBottomBar
import com.adt.adtclient.sell.ui.theme.AdtcorporationTheme

private val AdtPrimary = Color(0xFF1A237E)
private val AdtBackground = Color(0xFFF8F9FE)
private val PendingBg = Color(0xFFFFF4E5)
private val PendingText = Color(0xFFB26A00)
private val CompleteBg = Color(0xFFE8F5E9)
private val CompleteText = Color(0xFF2E7D32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferenciasScreen(
    viewModel: ReferenciasViewModel,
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
            ReferenciasContent(
                uiState = uiState,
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
fun ReferenciasContent(
    uiState: ReferenciasUiState,
    onFieldChanged: (field: String, value: Any) -> Unit
) {
    val completed = uiState.completedCount == uiState.references.size && uiState.references.isNotEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "8. Referencias",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AdtPrimary,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = if (completed) CompleteBg else PendingBg,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = if (completed) "Completo" else "Pendiente",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        color = if (completed) CompleteText else PendingText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        items(uiState.references.size) { index ->
            val reference = uiState.references[index]
            ReferenceAccordionCard(
                reference = reference,
                onFieldChanged = onFieldChanged,
                initiallyExpanded = index == 0
            )
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReferenceAccordionCard(
    reference: ReferenceFormState,
    onFieldChanged: (field: String, value: Any) -> Unit,
    initiallyExpanded: Boolean
) {
    var expanded by remember(reference.number) { mutableStateOf(initiallyExpanded) }
    var vinculoExpanded by remember(reference.number) { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color(0xFFF2F4FF),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = AdtPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Referencia ${reference.number}",
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF374151)
                )
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = Color(0xFF6B7280)
                    )
                }
            }

            if (expanded) {
                HorizontalDivider(color = Color(0xFFF0F0F0))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = reference.name,
                        onValueChange = { onFieldChanged("ref_${reference.number}_name", it) },
                        label = { Text("Nombre Completo") },
                        placeholder = { Text("Ej. Juan Pérez") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = reference.phone,
                            onValueChange = { onFieldChanged("ref_${reference.number}_phone", it) },
                            label = { Text("Teléfono") },
                            placeholder = { Text("999 999 999") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )

                        ExposedDropdownMenuBox(
                            expanded = vinculoExpanded,
                            onExpandedChange = { vinculoExpanded = !vinculoExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = reference.vinculoLabel ?: when (reference.vinculo) {
                                    "familiar" -> "Familiar"
                                    "amigo" -> "Amigo"
                                    "colega" -> "Colega"
                                    "otro" -> "Otro"
                                    else -> ""
                                },
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Vínculo") },
                                placeholder = { Text("Seleccionar") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = vinculoExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                singleLine = true
                            )

                            ExposedDropdownMenu(
                                expanded = vinculoExpanded,
                                onDismissRequest = { vinculoExpanded = false }
                            ) {
                                listOf(
                                    "familiar" to "Familiar",
                                    "amigo" to "Amigo",
                                    "colega" to "Colega",
                                    "otro" to "Otro"
                                ).forEach { (value, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            onFieldChanged("ref_${reference.number}_vinculo", value)
                                            vinculoExpanded = false
                                        },
                                        trailingIcon = {
                                            if (reference.vinculo == value) {
                                                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = AdtPrimary)
                                            }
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

@Preview(showBackground = true)
@Composable
fun ReferenciasScreenPreview() {
    AdtcorporationTheme {
        ReferenciasContent(
            uiState = ReferenciasUiState(
                references = listOf(
                    ReferenceFormState(1, "Juan Pérez", "999 999 999", "familiar", "Familiar"),
                    ReferenceFormState(2),
                    ReferenceFormState(3),
                    ReferenceFormState(4)
                )
            ),
            onFieldChanged = { _, _ -> }
        )
    }
}


