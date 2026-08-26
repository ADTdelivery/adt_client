package com.adt.adtclient.feature.maintenance.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.speed
import adtclient.composeapp.generated.resources.left_arrow
import adtclient.composeapp.generated.resources.maintenance_tvs
import adtclient.composeapp.generated.resources.transport
import adtclient.composeapp.generated.resources.undraw_car_repair_wski
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.components.AppHeader
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.MototaxiTheme
import com.adt.adtclient.core.ui.theme.Brand400
import com.adt.adtclient.core.ui.theme.Brand800
import com.adt.adtclient.core.ui.theme.Brand50
import com.adt.adtclient.core.ui.theme.PurpleDark
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.data.dto.CreateMaintenanceRequest
import com.adt.adtclient.domain.model.MaintenanceLine
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import org.jetbrains.compose.resources.painterResource

@Composable
fun MaintenanceScreen(
    platformActions: PlatformActions,
    onNavigateToLogin: () -> Unit,
    customerName: String,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onBack: () -> Unit,
    onOpenCreateMaintenance: () -> Unit = {},
    unreadCount: Int = 0
) {
    val viewModel: MaintenanceViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.loadMaintenanceLines() }
    LaunchedEffect(Unit) { viewModel.navigateToLogin.collectLatest { onNavigateToLogin() } }

    // Always show header and action row regardless of service result
    Column(modifier = Modifier.fillMaxSize().background(NeutralWhite).padding(top = 48.dp)) {
        // App header (customer name, notifications/profile icons)
        // Title + 'Nuevo' button always visible
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(Res.drawable.left_arrow),
                contentDescription = "Regresar",
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
                    .padding(4.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Mantenimiento",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Brand800,
                modifier = Modifier.weight(1f)
            )

        }

        // Now show state-specific body below header
        when (val state = uiState) {
            is UiState.Loading -> LoadingOverlay(isVisible = true, message = "CARGANDO MANTENIMIENTOS")
            is UiState.Error -> ErrorFullScreen(
                title = "Error",
                message = state.message,
                onRetry = { viewModel.loadMaintenanceLines() }
            )
            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    MaintenanceEmptyState(onOpenCreateMaintenance = onOpenCreateMaintenance)
                } else {
                    MaintenanceList(
                        lines = state.data,
                        onOpenCreateMaintenance = onOpenCreateMaintenance
                    )
                }
            }
            is UiState.Idle -> {}
        }
    }
}

@Composable
private fun MaintenanceList(
    lines: List<MaintenanceLine>,
    onOpenCreateMaintenance: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Ilustración (puedes cambiar el recurso aquí)
                Image(
                    painter = painterResource(Res.drawable.maintenance_tvs),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(0.9f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onOpenCreateMaintenance,
                    modifier = Modifier
                        .fillMaxWidth()

                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D3BD9))
                ) {
                    Text(
                        text = "+ Registrar Mantenimiento",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Historial (${lines.size} registros)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Brand800,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        items(lines, key = { it.id }) { line -> MaintenanceCard(line) }
    }
}

@Composable
private fun MaintenanceCard(line: MaintenanceLine) {
    Card(
        modifier = Modifier.fillMaxWidth().background(color = Color.White),
        colors = CardDefaults.cardColors(containerColor = Color.White),
//        border = BorderStroke(1.dp, PurpleDark)
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp, pressedElevation = 8.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {


                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PurpleDark.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(Res.drawable.speed),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).padding(8.dp),
                        colorFilter = ColorFilter.tint(PurpleDark)
                    )
                }

                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "Recorrido: ${line.kmObjetivo} KM", fontWeight = FontWeight.Bold,)
                    Text(text = "${line.fechaFin}")
                }
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(SuccessDark.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SuccessDark
                )
            }
        }

    }
}

@Composable
private fun MaintenanceEmptyState(onOpenCreateMaintenance: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Circular background with Illustration
        Image(
            painter = painterResource(Res.drawable.undraw_car_repair_wski),
            contentDescription = null,
            modifier = Modifier
                .size(200.dp)
                .alpha(0.8f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "No tienes mantenimientos aún",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Brand800,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Aquí aparecerá el historial de los servicios y revisiones que registres para tu moto.",
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onOpenCreateMaintenance,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp).padding(horizontal = 24.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D3BD9))
        ) {
            Text(
                text = "+ Registrar Mantenimiento",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        Spacer(modifier = Modifier.height(24.dp))

        // Tip Card
//        Surface(
//            modifier = Modifier.fillMaxWidth(),
//            shape = RoundedCornerShape(16.dp),
//            color = Brand50.copy(alpha = 0.4f),
//            border = BorderStroke(1.dp, Color(0xFFE5E7EB))
//        ) {
//            Row(
//                modifier = Modifier.padding(16.dp),
//                verticalAlignment = Alignment.CenterVertically,
//                horizontalArrangement = Arrangement.spacedBy(12.dp)
//            ) {
//                Box(
//                    modifier = Modifier
//                        .size(32.dp)
//                        .clip(CircleShape)
//                        .background(Color.White),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Text(text = "ℹ️", fontSize = 16.sp)
//                }
//                Column {
//                    Text(
//                        text = "DATO ÚTIL",
//                        fontSize = 11.sp,
//                        fontWeight = FontWeight.Bold,
//                        color = Color.Gray,
//                        letterSpacing = 0.08.em
//                    )
//                    Text(
//                        text = "Llevar un registro aumenta el valor de reventa de tu vehículo.",
//                        fontSize = 13.sp,
//                        color = Color.DarkGray
//                    )
//                }
//            }
//        }
    }
}

// Preview helpers
private object PreviewPlatformActions : PlatformActions {
    override fun copyToClipboard(text: String, label: String) {}
    override fun openDialer(phone: String) {}
    override fun openWhatsApp(phone: String, message: String?, onNotInstalled: () -> Unit) {}
    override fun pickImage(onResult: (String?) -> Unit) {
        onResult(null)
    }

    override fun takePhoto(onResult: (String?) -> Unit) {
        onResult(null)
    }

    override fun pickVideo(onResult: (String?) -> Unit) { onResult(null) }
    override fun takeVideo(onResult: (String?) -> Unit) { onResult(null) }
    override fun recordAudio(onResult: (String?) -> Unit) { onResult(null) }
    override fun pickAudio(onResult: (String?) -> Unit) { onResult(null) }
    override fun getMediaDurationSeconds(pathOrUri: String, onResult: (Int?) -> Unit) { onResult(null) }
    override fun generateVideoThumbnail(pathOrUri: String, onResult: (String?) -> Unit) { onResult(null) }

    override fun downloadFile(url: String, fileName: String?) {}
    override fun showToast(message: String) {}
    override fun readFileAsBase64(pathOrUri: String, onResult: (String?) -> Unit) {
        onResult(null)
    }

    override fun getFcmToken(onResult: (String?) -> Unit) {
        onResult(null)
    }

    override fun openUrl(url: String) {
        TODO("Not yet implemented")
    }
}

private fun sampleMaintenanceLines(): List<MaintenanceLine> = listOf(
    MaintenanceLine(
        id = 13L,
        kmObjetivo = 15000,
        realizado = false,
        attachmentIds = listOf(3L, 2L, 1L),
        fechaInicio = "2026-04-01",
        fechaFin = "2026-04-30"
    ),
    MaintenanceLine(
        id = 14L,
        kmObjetivo = 19000,
        realizado = false,
        attachmentIds = listOf(3L, 2L, 1L),
        fechaInicio = "",
        fechaFin = ""
    ),
    MaintenanceLine(
        id = 15L,
        kmObjetivo = 15000,
        realizado = false,
        attachmentIds = listOf(),
        fechaInicio = "2026-04-01",
        fechaFin = "2026-04-30"
    )
)

@Preview(showBackground = true)
@Composable
private fun MaintenanceScreenPreview() {
    MototaxiTheme {
        // Maintenance list (sample data)
        MaintenanceList(
            lines = sampleMaintenanceLines(),
            onOpenCreateMaintenance = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MaintenanceEmptyStatePreview() {
    MototaxiTheme {
        Column(modifier = Modifier.fillMaxSize().background(Color.White)) {
            // Title row for context
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(Res.drawable.left_arrow),
                    contentDescription = "Regresar",
                    modifier = Modifier
                        .size(24.dp)
                        .padding(4.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Mantenimiento",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Brand800
                )
            }

            MaintenanceEmptyState(onOpenCreateMaintenance = {})
        }
    }
}
