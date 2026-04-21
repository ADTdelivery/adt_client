package com.adt.adtclient.feature.profile.presentation

import androidx.compose.foundation.background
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

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateToLogin: () -> Unit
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeutralWhite)
    ) {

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
                    text = ProfileViewModel.getInitials(viewModel.customerName),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = NeutralWhite
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = viewModel.customerName.ifEmpty { "Cliente" },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Brand900
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── PHONE ──
            HorizontalDivider(color = Brand50, thickness = 1.dp)
            ProfileInfoRow(icon = "📞", label = "Teléfono", value = viewModel.customerPhone)

            // ── ADDRESS ──
            HorizontalDivider(color = Brand50, thickness = 1.dp)
            ProfileInfoRow(icon = "📍", label = "Dirección", value = viewModel.customerAddress)

            // ── PLATE ──
            HorizontalDivider(color = Brand50, thickness = 1.dp)
            ProfileInfoRow(icon = "🚗", label = "Placa", value = viewModel.plate)

            HorizontalDivider(color = Brand50, thickness = 1.dp)

            Spacer(modifier = Modifier.height(32.dp))

            // ── LOGOUT BUTTON ──
            Button(
                onClick = { viewModel.onLogoutClicked() },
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
