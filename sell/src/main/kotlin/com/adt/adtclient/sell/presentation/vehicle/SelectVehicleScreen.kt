package com.adt.adtclient.sell.presentation.vehicle

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.sell.domain.model.Vehicle
import com.adt.adtclient.sell.domain.model.VehicleInventory
import java.text.NumberFormat
import java.util.*

// Design System Tokens
private val AdtPrimary = Color(0xFF1A237E)
private val AdtDarkBlue = Color(0xFF000051)
private val AdtBackground = Color(0xFFF8F9FE)
private val AdtAccent = Color(0xFF8B93FF)
private val TextPrimary = Color(0xFF1C1B1F)
private val TextSecondary = Color(0xFF49454F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectVehicleScreen(
    partnerId: Int,
    partnerName: String = "Customer",
    asesoraId: Int,
    onBack: () -> Unit = {},
    onExpedienteCreated: (Int) -> Unit = {}
) {
    val viewModel = remember(partnerId) {
        com.adt.adtclient.sell.di.ServiceLocator.provideSelectVehicleViewModel(partnerId, partnerName, asesoraId)
    }
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is SelectVehicleEvent.ExpedienteCreated -> {
                    onExpedienteCreated(event.expedienteId)
                }
                is SelectVehicleEvent.Error -> {
                    // Error is handled in the UI via state if needed
                }
            }
        }
    }

    SelectVehicleScreenContent(
        uiState = state,
        onBack = onBack,
        onVehicleClick = { viewModel.onVehicleSelected(it) },
        onConfirmSelection = { viewModel.createExpediente() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectVehicleScreenContent(
    uiState: SelectVehicleUiState,
    onBack: () -> Unit = {},
    onVehicleClick: (Int) -> Unit = {},
    onConfirmSelection: () -> Unit = {}
) {
    val selectedVehicle = uiState.vehicles.find { it.id == uiState.selectedVehicleId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text("Confirmar Datos", fontWeight = FontWeight.Bold, color = AdtPrimary, fontSize = 18.sp) 
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = AdtPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = AdtBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // 1. Resumen del Cliente
            item {
                ClientSummaryCard(
                    name = uiState.partnerName,
                    dni = uiState.clientId.replace("#", "")
                )
            }

            // 2. Selección de Motocicleta
            item {
                Text(
                    text = "Selección de Motocicleta",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = AdtPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
            }

            // 3. Vehicle List
            items(uiState.vehicles) { vehicle ->
                VehicleSelectionCard(
                    vehicle = vehicle,
                    isSelected = vehicle.id == uiState.selectedVehicleId,
                    onClick = { onVehicleClick(vehicle.id) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 4. Detalle de Solicitud & CTA
            item {
                Spacer(modifier = Modifier.height(16.dp))
                RequestDetailCard(
                    selectedVehicle = selectedVehicle,
                    isLoading = uiState.isLoading,
                    onConfirm = onConfirmSelection
                )
            }
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AdtPrimary)
            }
        }
    }
}

@Composable
fun ClientSummaryCard(name: String, dni: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Resumen del Cliente",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AdtPrimary
                )
                
                Surface(
                    color = AdtAccent.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = AdtAccent, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Verificado", color = AdtAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(text = "Nombre Completo", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(text = name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = TextPrimary)

            Spacer(modifier = Modifier.height(12.dp))

            Text(text = "DNI / Documento", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text(text = dni, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
    }
}

@Composable
fun VehicleSelectionCard(vehicle: Vehicle, isSelected: Boolean, onClick: () -> Unit) {
    val borderColor = if (isSelected) AdtDarkBlue else Color.Transparent
    val borderStroke = if (isSelected) 2.dp else 0.dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .border(borderStroke, borderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = vehicle.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${vehicle.condition} • ${vehicle.motor} • ABS", // infer: ABS and others from tags
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(AdtDarkBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color(0xFFE1E2EC))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Precio Sugerido", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(
                    text = formatCurrency(vehicle.price),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AdtDarkBlue
                )
            }
        }
    }
}

@Composable
fun RequestDetailCard(selectedVehicle: Vehicle?, isLoading: Boolean, onConfirm: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(modifier = Modifier.padding(0.dp)) {
            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AdtDarkBlue,
                    disabledContainerColor = Color.Gray
                ),
                shape = RoundedCornerShape(12.dp),
                enabled = selectedVehicle != null && !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Iniciar Expediente", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}

fun formatCurrency(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("es", "PE"))
    format.currency = Currency.getInstance("PEN")
    return format.format(amount).replace("PEN", "S/")
}

@Preview(showBackground = true)
@Composable
fun SelectVehicleScreenPreview() {
    val mockVehicles = listOf(
        VehicleInventory.vehicles[0].copy(fullName = "Pulsar NS 200 FI", price = 11490.0, motor = "199.5 cc", condition = "Deportiva"),
        VehicleInventory.vehicles[1].copy(fullName = "Honda Wave 110S", price = 5850.0, motor = "109 cc", condition = "Urbana"),
        VehicleInventory.vehicles[0].copy(id = 3, fullName = "Yamaha XTZ 150", price = 9990.0, motor = "149 cc", condition = "Todo Terreno")
    )
    
    val mockState = SelectVehicleUiState(
        partnerName = "Carlos Eduardo Mendoza Ruiz",
        clientId = "45829304",
        vehicles = mockVehicles,
        selectedVehicleId = mockVehicles[0].id
    )

    MaterialTheme {
        SelectVehicleScreenContent(uiState = mockState)
    }
}
