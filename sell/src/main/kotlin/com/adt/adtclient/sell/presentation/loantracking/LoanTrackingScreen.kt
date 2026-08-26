package com.adt.adtclient.sell.presentation.loantracking

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.sell.domain.model.Asesor
import com.adt.adtclient.sell.domain.model.Cliente
import com.adt.adtclient.sell.domain.model.Expediente
import com.adt.adtclient.sell.domain.model.ExpedienteState
import com.google.accompanist.swiperefresh.SwipeRefresh
import com.google.accompanist.swiperefresh.rememberSwipeRefreshState

// Design System Colors
private val PrimaryBlue = Color(0xFF1A237E)
private val BackgroundColor = Color(0xFFF8F9FE)
private val TextPrimary = Color(0xFF1C1B1F)
private val TextSecondary = Color(0xFF49454F)
private val DividerColor = Color(0xFFE1E2EC)

@Composable
fun LoanTrackingScreen(
    asesoraId: Int,
    onExpedienteClick: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val viewModel = remember {
        com.adt.adtclient.sell.di.ServiceLocator.provideLoanTrackingViewModel(asesoraId)
    }
    val uiState by viewModel.uiState.collectAsState()
    
    // Obtener nombre del usuario para el header
    val userName = remember {
        com.adt.adtclient.sell.di.ServiceLocator.getTokenManager().getUserName() ?: "Asesor"
    }

    // Manejar navegación desde notificación
    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("adt_prefs", Context.MODE_PRIVATE)
        val showActiveTab = prefs.getBoolean("show_active_tab", true)

        // Seleccionar el tab correcto basado en la notificación
        val targetTab = if (showActiveTab) TrackingTab.ACTIVE else TrackingTab.HISTORY
        viewModel.onTabSelected(targetTab)

        // Limpiar el flag después de usarlo
        prefs.edit().remove("show_active_tab").apply()
    }

    LoanTrackingScreenContent(
        userName = userName,
        uiState = uiState,
        onExpedienteClick = onExpedienteClick,
        onQueryChange = { viewModel.onSearchQueryChanged(it) },
        onClearSearch = { viewModel.onClearSearch() },
        onTabSelected = { viewModel.onTabSelected(it) },
        onRefresh = { viewModel.refreshExpedientes() },
        onRetry = { viewModel.loadExpedientes() }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanTrackingScreenContent(
    userName: String,
    uiState: LoanTrackingUiState,
    onExpedienteClick: (Int) -> Unit = {},
    onQueryChange: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    onTabSelected: (TrackingTab) -> Unit = {},
    onRefresh: () -> Unit = {},
    onRetry: () -> Unit = {}
) {
    Scaffold(
        containerColor = BackgroundColor,
        topBar = {
            Column(
                modifier = Modifier
                    .background(Color.White)
                    .statusBarsPadding()
            ) {
                // Profile Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.align(Alignment.Center))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Buen día, ${userName.split(" ").firstOrNull() ?: userName}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        Icons.Default.NotificationsNone,
                        contentDescription = "Notifications",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                // Screen Title
//                Text(
//                    text = "Seguimiento de Expedientes",
//                    fontSize = 24.sp,
//                    fontWeight = FontWeight.Bold,
//                    color = PrimaryBlue,
//                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
//                )

                // Search Bar
                SearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = onQueryChange,
                    onClearClick = onClearSearch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                )

                // Tabs
                TrackingTabs(
                    selectedTab = uiState.selectedTab,
                    onTabSelected = onTabSelected
                )
            }
        }
    ) { paddingValues ->
        SwipeRefresh(
            state = rememberSwipeRefreshState(uiState.isRefreshing),
            onRefresh = onRefresh,
            modifier = Modifier.padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                // Result Count Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Expedientes Recientes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "${uiState.displayExpedientes.size} Resultados",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                // Content States
                when {
                    uiState.isLoading -> {
                        item { LoadingState() }
                    }
                    uiState.errorMessage != null -> {
                        item {
                            ErrorState(
                                message = uiState.errorMessage,
                                onRetry = onRetry
                            )
                        }
                    }
                    uiState.isEmpty -> {
                        item {
                            EmptyState(tab = uiState.selectedTab)
                        }
                    }
                    else -> {
                        items(uiState.displayExpedientes) { expediente ->
                            ExpedienteTrackingCard(
                                expediente = expediente,
                                onClick = { onExpedienteClick(expediente.id) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = {
            Text(
                "Buscar por nombre o ID de expediente...",
                color = Color(0xFF9CA3AF),
                fontSize = 14.sp
            )
        },
        leadingIcon = {
            Icon(
                Icons.Filled.Search,
                contentDescription = "Buscar",
                tint = Color(0xFF9CA3AF)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = onClearClick) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Clear",
                        tint = Color(0xFF9CA3AF)
                    )
                }
            }
        },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Color(0xFFF3F4F6),
            focusedContainerColor = Color.White,
            unfocusedBorderColor = Color(0xFFE5E7EB),
            focusedBorderColor = PrimaryBlue
        ),
        singleLine = true
    )
}

@Composable
fun TrackingTabs(
    selectedTab: TrackingTab,
    onTabSelected: (TrackingTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        TabItem(
            text = "Mis Expedientes",
            isSelected = selectedTab == TrackingTab.ACTIVE,
            onClick = { onTabSelected(TrackingTab.ACTIVE) },
            modifier = Modifier.weight(1f)
        )
        TabItem(
            text = "Historial",
            isSelected = selectedTab == TrackingTab.HISTORY,
            onClick = { onTabSelected(TrackingTab.HISTORY) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun TabItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) PrimaryBlue else TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        if (isSelected) {
            Box(
                modifier = Modifier
                    .width(100.dp)
                    .height(3.dp)
                    .background(PrimaryBlue, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
            )
        } else {
            Spacer(modifier = Modifier.height(3.dp))
        }
    }
}

@Composable
fun ExpedienteTrackingCard(
    expediente: Expediente,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header: Nombre + Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = expediente.clienteName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ID: ${expediente.odooId}",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
                
                StateBadge(state = expediente.state)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Section
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Análisis de Crédito",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                    Text(
                        text = "${expediente.completionPercentage}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { expediente.completionPercentage / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp),
                    color = PrimaryBlue,
                    trackColor = Color(0xFFE1E2EC),
                    strokeCap = StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = DividerColor)
            Spacer(modifier = Modifier.height(12.dp))

            // Footer: Fecha + Botón
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Actualizado: ${expediente.fechaFormatted}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                OutlinedButton(
                    onClick = onClick,
                    shape = RoundedCornerShape(8.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryBlue),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(
                        text = "Detalles",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue
                    )
                }
            }
        }
    }
}

@Composable
fun StateBadge(state: ExpedienteState) {
    val (bgColor, textColor) = when (state) {
        ExpedienteState.POR_REVISAR -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        ExpedienteState.INCOMPLETO_EXPEDIENTE, ExpedienteState.INCOMPLETO_FASE_FINAL -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        ExpedienteState.RECHAZADO -> Color(0xFFFEE2E2) to Color(0xFFBA1A1A)
        else -> Color(0xFFF3F4F6) to Color(0xFF4B5563)
    }
    
    val text = when (state) {
        ExpedienteState.POR_REVISAR -> "EN REVISIÓN"
        ExpedienteState.INCOMPLETO_EXPEDIENTE, ExpedienteState.INCOMPLETO_FASE_FINAL -> "PENDIENTE DOCS"
        ExpedienteState.RECHAZADO -> "RECHAZADO"
        else -> state.displayName.uppercase()
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

@Composable
fun LoadingState() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = PrimaryBlue)
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.Warning, contentDescription = null, tint = Color.Red, modifier = Modifier.size(48.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(text = message, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
            Text("Reintentar")
        }
    }
}

@Composable
fun EmptyState(tab: TrackingTab) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Filled.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(64.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (tab == TrackingTab.ACTIVE) "No hay expedientes activos" else "No hay historial",
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoanTrackingScreenPreview() {
    val mockExpedientes = listOf(
        Expediente(
            id = 1,
            state = ExpedienteState.POR_REVISAR,
            clienteId = Cliente(1, "Roberto García Alva", "45829301", "peruana", "Peruana", "mototaxista", "Mototaxista", null, null, null, null, null, null, null, null, null),
            asesoraId = Asesor(1, "Asesor", null),
            fecha = "2023-10-12",
            fechaRechazo = null,
            motivoRechazo = null,
            vehiculo = "moto_honda_cb125f",
            clienteNationality = "Peruano",
            clienteOccupation = "Comerciante",
            missing = emptyList(),
            fotoDniFrentePresent = true, fotoDniReversoPresent = true,
            fotoCeFrentePresent = false, fotoCeReversoPresent = false,
            fotoPasaporteFrentePresent = false, fotoPasaporteReversoPresent = false,
            fotoLicenciaPresent = true, fotoViviendaPresent = true,
            fotoUbicacionActualPresent = true, fotoFachadaDomicilioPresent = true,
            fotoContratoAlquilerPresent = false, fotoIngresosPresent = true,
            fotoReciboPresent = true, fotoMotoPresent = false,
            fotoSoatPresent = false, fotoTarjetaPropiedadFrentePresent = false,
            fotoTarjetaPropiedadReversoPresent = false, fotoLugarTrabajoPresent = true,
            fotoLugarNegocioPresent = false, fotoBoletasPresent = false,
            fotoEstadoCuentaPresent = false, fotoSentinel1Present = true,
            fotoSentinel2Present = true, ref1Name = null, ref2Name = null,
            ref3Name = null, ref4Name = null
        ),
        Expediente(
            id = 2,
            state = ExpedienteState.INCOMPLETO_EXPEDIENTE,
            clienteId = Cliente(2, "Marta Vizcarra Solis", "70291844", "peruana", "Peruana", "delivery", "Repartidor", null, null, null, null, null, null, null, null, null),
            asesoraId = Asesor(1, "Asesor", null),
            fecha = "2023-10-13",
            fechaRechazo = null,
            motivoRechazo = null,
            vehiculo = "moto_pulsar_ns200",
            clienteNationality = "Peruana",
            clienteOccupation = "Independiente",
            missing = listOf("foto_recibo", "foto_licencia"),
            fotoDniFrentePresent = true, fotoDniReversoPresent = true,
            fotoCeFrentePresent = false, fotoCeReversoPresent = false,
            fotoPasaporteFrentePresent = false, fotoPasaporteReversoPresent = false,
            fotoLicenciaPresent = false, fotoViviendaPresent = true,
            fotoUbicacionActualPresent = true, fotoFachadaDomicilioPresent = true,
            fotoContratoAlquilerPresent = true, fotoIngresosPresent = false,
            fotoReciboPresent = false, fotoMotoPresent = false,
            fotoSoatPresent = false, fotoTarjetaPropiedadFrentePresent = false,
            fotoTarjetaPropiedadReversoPresent = false, fotoLugarTrabajoPresent = false,
            fotoLugarNegocioPresent = false, fotoBoletasPresent = false,
            fotoEstadoCuentaPresent = false, fotoSentinel1Present = true,
            fotoSentinel2Present = true, ref1Name = null, ref2Name = null,
            ref3Name = null, ref4Name = null
        )
    )

    val mockUiState = LoanTrackingUiState(
        allExpedientes = mockExpedientes,
        filteredExpedientes = mockExpedientes,
        isLoading = false,
        syncStatus = SyncStatus.SYNCED,
        lastUpdated = "10:45 AM"
    )

    MaterialTheme {
        LoanTrackingScreenContent(
            userName = "Administrator",
            uiState = mockUiState
        )
    }
}
