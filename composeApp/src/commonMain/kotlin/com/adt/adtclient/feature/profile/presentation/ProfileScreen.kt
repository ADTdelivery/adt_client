package com.adt.adtclient.feature.profile.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.left_arrow
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.components.LogoutConfirmDialog
import com.adt.adtclient.core.ui.theme.Brand400
import com.adt.adtclient.core.ui.theme.Brand50
import com.adt.adtclient.core.ui.theme.Brand800
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralWhite
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.adt.adtclient.core.ui.theme.MototaxiTheme

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit = {}
) {
    val logoutState by viewModel.logoutState.collectAsStateWithLifecycle()

    // Navigate to login when Done
    LaunchedEffect(logoutState) {
        if (logoutState is ProfileViewModel.LogoutState.Done) {
            onNavigateToLogin()
        }
    }

    // Logout confirmation dialog
    if (logoutState is ProfileViewModel.LogoutState.ShowConfirmDialog) {
        LogoutConfirmDialog(
            onConfirm = { viewModel.onLogoutConfirmed() },
            onDismiss = { viewModel.onLogoutCancelled() }
        )
    }

    // Loading overlay during processing
    LoadingOverlay(
        isVisible = logoutState is ProfileViewModel.LogoutState.Processing,
        message = "CERRANDO SESIÓN"
    )

    ProfileContent(
        customerName = viewModel.customerName,
        customerPhone = viewModel.customerPhone,
        customerAddress = viewModel.customerAddress,
        plate = viewModel.plate,
        logoutState = logoutState,
        onLogoutClicked = { viewModel.onLogoutClicked() },
        onLogoutConfirmed = { viewModel.onLogoutConfirmed() },
        onLogoutCancelled = { viewModel.onLogoutCancelled() },
        onNavigateToLogin = onNavigateToLogin,
        onBack = onBack
    )
}


@Composable
fun ProfileContent(
    customerName: String,
    customerPhone: String,
    customerAddress: String,
    plate: String,
    logoutState: ProfileViewModel.LogoutState = ProfileViewModel.LogoutState.Idle,
    onLogoutClicked: () -> Unit = {},
    onLogoutConfirmed: () -> Unit = {},
    onLogoutCancelled: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp)
            .background(NeutralWhite)
    ) {

        // Back row at top like UploadDocumentScreen
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(Res.drawable.left_arrow),
                contentDescription = "Back",
                modifier = Modifier.size(18.dp).clickable { onBack() }
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = "Perfil", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        // ── SCROLLABLE CONTENT ──
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Avatar circle
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Brand400),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ProfileViewModel.getInitials(customerName),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = NeutralWhite
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = customerName.ifEmpty { "Cliente" },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Brand900,

            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── PHONE ──
            HorizontalDivider(color = Brand50, thickness = 1.dp)
            ProfileInfoRow(icon = "📞", label = "Teléfono", value = customerPhone)

            // ── ADDRESS ──
            HorizontalDivider(color = Brand50, thickness = 1.dp)
            ProfileInfoRow(icon = "📍", label = "Dirección", value = customerAddress)

            // ── PLATE ──
            HorizontalDivider(color = Brand50, thickness = 1.dp)
            ProfileInfoRow(icon = "🚗", label = "Placa", value = plate)

            HorizontalDivider(color = Brand50, thickness = 1.dp)

            Spacer(modifier = Modifier.height(32.dp))

            // ── LOGOUT BUTTON ──
            Button(
                onClick = { onLogoutClicked() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ErrorDark
                )
            ) {
                Text(
                    text = "🚪  CERRAR SESIÓN",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = NeutralWhite
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}


@Composable
private fun ProfileInfoRow(
    icon: String,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = icon,
            modifier = Modifier.width(28.dp)
        )
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = NeutralGray500
            )
            Text(
                text = value.ifEmpty { "—" },
                style = MaterialTheme.typography.bodyLarge,
                color = Brand800
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileContentPreview() {
    MototaxiTheme {
        ProfileContent(
            customerName = "Juan Pérez",
            customerPhone = "987654321",
            customerAddress = "Av. Siempre Viva 123",
            plate = "9699NC",
            logoutState = ProfileViewModel.LogoutState.Idle,
            onLogoutClicked = {},
            onLogoutConfirmed = {},
            onLogoutCancelled = {},
            onNavigateToLogin = {},
            onBack = {}
        )
    }
}
