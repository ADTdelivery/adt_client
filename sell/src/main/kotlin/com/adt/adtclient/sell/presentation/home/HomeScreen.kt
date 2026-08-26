package com.adt.adtclient.sell.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.adt.adtclient.sell.domain.model.LoginResult
import com.adt.adtclient.sell.domain.model.Expediente
import com.adt.adtclient.sell.domain.model.ExpedienteState
import com.adt.adtclient.sell.domain.model.Cliente
import com.adt.adtclient.sell.domain.model.Asesor

// Colors from the image
val PrimaryBlue = Color(0xFF1A237E)
val BackgroundColor = Color(0xFFF8F9FE)
val CardBackground = Color.White
val TextPrimary = Color(0xFF1C1B1F)
val TextSecondary = Color(0xFF49454F)
val StatusBlue = Color(0xFF7E86F3)
val StatusRedBg = Color(0xFFFFDAD6)
val StatusRedText = Color(0xFF410002)
val StatusGrayBg = Color(0xFFE1E2EC)
val StatusGrayText = Color(0xFF44474F)

@Composable
fun HomeScreen(
    user: LoginResult,
    onLogout: () -> Unit = {},
    onNewClientClick: () -> Unit = {},
    onNewFileClick: () -> Unit = {},
    onFilesClick: () -> Unit = {},
    onExpedienteClick: (Int) -> Unit = {},
    onCustomersClick: () -> Unit = {},
    onSentinelClick: () -> Unit = {}
) {
    val viewModel = remember {
        com.adt.adtclient.sell.di.ServiceLocator.provideHomeViewModel(user.uid)
    }
    val uiState by viewModel.uiState.collectAsState()

    HomeScreenContent(
        user = user,
        uiState = uiState,
        onLogout = onLogout,
        onNewClientClick = onNewClientClick,
        onNewFileClick = onNewFileClick,
        onFilesClick = onFilesClick,
        onExpedienteClick = onExpedienteClick,
        onCustomersClick = onCustomersClick,
        onSentinelClick = onSentinelClick
    )
}

@Composable
fun HomeScreenContent(
    user: LoginResult,
    uiState: HomeUiState,
    onLogout: () -> Unit = {},
    onNewClientClick: () -> Unit = {},
    onNewFileClick: () -> Unit = {},
    onFilesClick: () -> Unit = {},
    onExpedienteClick: (Int) -> Unit = {},
    onCustomersClick: () -> Unit = {},
    onSentinelClick: () -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .statusBarsPadding()
    ) {
        // 1. Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile Picture (Placeholder)
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Buen día, ${user.name.split(" ").firstOrNull() ?: user.name}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Sucursal Central Lima", // Placeholder branch
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                IconButton(onClick = { /* Notifications */ }) {
                    Icon(
                        Icons.Default.NotificationsNone,
                        contentDescription = "Notifications",
                        tint = TextPrimary
                    )
                }
            }
        }

        // 2. Stats Row
//        item {
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 20.dp),
//                horizontalArrangement = Arrangement.spacedBy(12.dp)
//            ) {
//                StatCard(
//                    title = "Hoy",
//                    value = "12",
//                    subtitle = "Expedientes",
//                    modifier = Modifier.weight(1f)
//                )
//                StatCard(
//                    title = "Aprobados",
//                    value = "08",
//                    subtitle = "92% Efect.",
//                    modifier = Modifier.weight(1f)
//                )
//                StatCard(
//                    title = "Sync",
//                    value = "03",
//                    subtitle = "Pendientes",
//                    modifier = Modifier.weight(1f),
//                    valueColor = Color(0xFFBA1A1A)
//                )
//            }
//        }

        item { Spacer(modifier = Modifier.height(24.dp)) }

        // 3. Sentinel Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clickable { onSentinelClick() },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryBlue)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Consulta Sentinel",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Verifique el historial crediticio y el nivel de riesgo de su prospecto de forma instantánea.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f),
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = onSentinelClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Iniciar Consulta",
                                color = PrimaryBlue,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = PrimaryBlue,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }

        // 4. Quick Actions Section
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "Operaciones Rápidas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OperationCard(
                        title = "Nuevo Cliente",
                        subtitle = "Alta de prospecto",
                        icon = Icons.Default.PersonAdd,
                        modifier = Modifier.weight(1f),
                        onClick = onNewClientClick
                    )
                    OperationCard(
                        title = "Nuevo Expediente",
                        subtitle = "Solicitud de crédito",
                        icon = Icons.Default.PostAdd,
                        modifier = Modifier.weight(1f),
                        onClick = onNewFileClick
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }

        // 5. Recent Files Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Expedientes Activos Recientes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Ver todos",
                    style = MaterialTheme.typography.bodySmall,
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onFilesClick() }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (uiState.isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryBlue)
                }
            }
        } else if (uiState.recentActiveFiles.isEmpty()) {
            item {
                EmptyFilesCard()
            }
        } else {
            uiState.recentActiveFiles.forEach { expediente ->
                item {
                    ExpedienteItem(
                        expediente = expediente,
                        onClick = { onExpedienteClick(expediente.id) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    valueColor: Color = PrimaryBlue
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun OperationCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F0F7)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE1E2EC))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun ExpedienteItem(
    expediente: Expediente,
    onClick: () -> Unit
) {
    val (statusText, statusBg, statusColor) = when (expediente.state) {
        ExpedienteState.POR_REVISAR -> Triple("EN REVISIÓN", StatusBlue.copy(alpha = 0.2f), StatusBlue)
        ExpedienteState.INCOMPLETO_EXPEDIENTE, ExpedienteState.INCOMPLETO_FASE_FINAL -> Triple("OBSERVADO", StatusRedBg, StatusRedText)
        ExpedienteState.RECHAZADO -> Triple("RECHAZADO", StatusRedBg, StatusRedText)
        else -> Triple("PENDIENTE", StatusGrayBg, StatusGrayText)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = expediente.clienteName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "DNI: ${expediente.clienteId.documentNumber ?: "---"} • ${expediente.vehiculoFormatted}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusBg
                ) {
                    Text(
                        text = statusText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold
                    )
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val syncIcon = if (expediente.state == ExpedienteState.POR_REVISAR) Icons.Default.AccessTime else Icons.Default.CloudQueue
                    val syncText = if (expediente.state == ExpedienteState.POR_REVISAR) "Sincronizado: hace 5 min" else "Falta Sincronizar"
                    val syncColor = if (expediente.state == ExpedienteState.POR_REVISAR) TextSecondary else StatusRedText

                    Icon(
                        syncIcon,
                        contentDescription = null,
                        tint = syncColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = syncText,
                        style = MaterialTheme.typography.bodySmall,
                        color = syncColor
                    )
                }

//                Text(
//                    text = "S/ 4,500.00", // Placeholder amount
//                    style = MaterialTheme.typography.titleMedium,
//                    fontWeight = FontWeight.Bold,
//                    color = PrimaryBlue
//                )
            }
        }
    }
}

@Composable
fun EmptyFilesCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "No Hay Expedientes Activos", fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    val mockUser = LoginResult(
        uid = 1,
        name = "Administrator",
        token = "",
        expiry = "",
        login = "admin"
    )

    val mockExpedientes = listOf(
        Expediente(
            id = 1,
            state = ExpedienteState.POR_REVISAR,
            clienteId = Cliente(1, "Carlos Alberto Mendoza", "45829301", "peruana", "Peruana", "mototaxista", "Mototaxista", null, null, null, null, null, null, null, null, null),
            asesoraId = Asesor(1, "Asesor", null),
            fecha = "2023-11-15",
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
            clienteId = Cliente(2, "Diana Sofía Valdivia", "70291844", "peruana", "Peruana", "microempresario", "Microempresario", null, null, null, null, null, null, null, null, null),
            asesoraId = Asesor(1, "Asesor", null),
            fecha = "2023-11-14",
            fechaRechazo = null,
            motivoRechazo = null,
            vehiculo = "moto_pulsar_ns200",
            clienteNationality = "Peruana",
            clienteOccupation = "Independiente",
            missing = listOf("foto_recibo"),
            fotoDniFrentePresent = true, fotoDniReversoPresent = true,
            fotoCeFrentePresent = false, fotoCeReversoPresent = false,
            fotoPasaporteFrentePresent = false, fotoPasaporteReversoPresent = false,
            fotoLicenciaPresent = true, fotoViviendaPresent = true,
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

    MaterialTheme {
        HomeScreenContent(
            user = mockUser,
            uiState = HomeUiState(recentActiveFiles = mockExpedientes)
        )
    }
}
