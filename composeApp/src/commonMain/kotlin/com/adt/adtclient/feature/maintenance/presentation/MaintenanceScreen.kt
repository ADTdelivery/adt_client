package com.adt.adtclient.feature.maintenance.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.speed
import adtclient.composeapp.generated.resources.left_arrow
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.adt.adtclient.data.dto.CreateMaintenanceRequest
import com.adt.adtclient.domain.model.MaintenanceLine
import kotlinx.coroutines.flow.collectLatest
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.ui.theme.Brand400
import com.adt.adtclient.core.ui.theme.Brand800
import com.adt.adtclient.core.ui.theme.PurpleDark
import com.adt.adtclient.core.ui.theme.SuccessDark
import org.jetbrains.compose.resources.painterResource

@Composable
fun MaintenanceScreen(
    platformActions: PlatformActions,
    onNavigateToLogin: () -> Unit,
    customerName: String,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onBack: () -> Unit,
    onOpenCreateMaintenance: () -> Unit = {}
) {
    val viewModel: MaintenanceViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.loadMaintenanceLines() }
    LaunchedEffect(Unit) { viewModel.navigateToLogin.collectLatest { onNavigateToLogin() } }

    // Always show header and action row regardless of service result
    Column(modifier = Modifier.fillMaxSize().background(NeutralWhite)) {
        // App header (customer name, notifications/profile icons)
        AppHeader(
            customerName = customerName,
            onNotificationsClick = onNavigateToNotifications,
            onProfileClick = onNavigateToProfile,
            isDark = true
        )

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
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Brand800,
                modifier = Modifier.weight(1f)
            )

            // Gradient 'Nuevo' button (more prominent)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(PurpleDark, Brand400)
                        )
                    )
                    .clickable { onOpenCreateMaintenance() }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nuevo",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // Now show state-specific body below header
        when (val state = uiState) {
            is UiState.Loading -> LoadingOverlay(isVisible = true, message = "CARGANDO MANTENIMIENTOS")
            is UiState.Error -> ErrorFullScreen(
                title = "Error",
                message = state.message,
                onRetry = { viewModel.loadMaintenanceLines() }
            )
            is UiState.Success -> MaintenanceList(lines = state.data)
            is UiState.Idle -> {}
        }
    }
}

@Composable
private fun MaintenanceList(lines: List<MaintenanceLine>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(lines, key = { it.id }) { line -> MaintenanceCard(line) }
    }
}

@Composable
private fun MaintenanceCard(line: MaintenanceLine) {
    Card(
        modifier = Modifier.fillMaxWidth().background(color = Color.White),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, PurpleDark)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Image(
                    painter = painterResource(Res.drawable.speed),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp).padding(8.dp)
                )
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "Recorrido: ${line.kmObjetivo} KM")
                    Text(text = "${line.fechaFin}")
                }
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(SuccessDark.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SuccessDark
                )
            }
        }

    }
}

// Preview helpers
private object PreviewPlatformActions : PlatformActions {
    override fun copyToClipboard(text: String, label: String) {}
    override fun openDialer(phone: String) {}
    override fun openWhatsApp(phone: String, onNotInstalled: () -> Unit) {}
    override fun pickImage(onResult: (String?) -> Unit) {
        onResult(null)
    }

    override fun takePhoto(onResult: (String?) -> Unit) {
        onResult(null)
    }

    override fun downloadFile(url: String, fileName: String?) {}
    override fun showToast(message: String) {}
    override fun readFileAsBase64(pathOrUri: String, onResult: (String?) -> Unit) {
        onResult(null)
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
        // App header (customer name, notifications/profile icons)
        AppHeader(
            customerName = "Juan Perez",
            onNotificationsClick = {},
            onProfileClick = {},
            isDark = true
        )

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
                    .clickable { /* Back */ }
                    .padding(4.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Mantenimiento",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Brand800,
                modifier = Modifier.weight(1f)
            )

            // Gradient 'Nuevo' button (more prominent)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(PurpleDark, Brand400)
                        )
                    )
                    .clickable { /* TODO: Handle navigation to create maintenance */ }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Nuevo",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // Maintenance list (sample data)
        MaintenanceList(lines = sampleMaintenanceLines())
    }
}
