package com.adt.adtclient.feature.profile.presentation

import androidx.compose.foundation.BorderStroke
import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.call
import adtclient.composeapp.generated.resources.left_arrow
import adtclient.composeapp.generated.resources.location
import adtclient.composeapp.generated.resources.logout
import adtclient.composeapp.generated.resources.tuk_tuk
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.PurpleDark
import com.adt.adtclient.core.ui.theme.PurpleLight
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
import com.adt.adtclient.core.ui.theme.Brand600
import com.adt.adtclient.core.ui.theme.Brand800
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralWhite
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.adt.adtclient.core.ui.theme.MototaxiTheme
import org.jetbrains.compose.resources.DrawableResource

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
    val gradientBg = Brush.verticalGradient(
        colors = listOf(Color(0xFFFBF9FF), Color(0xFFF3F1F9))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(gradientBg)
    ) {

        // Header Spacer
        Spacer(modifier = Modifier.statusBarsPadding())

        // ── SCROLLABLE CONTENT ──
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Avatar circle with Gradient and Shadow
            val avatarGradient = Brush.linearGradient(
                colors = listOf(Brand600, Brand400)
            )
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .shadow(12.dp, CircleShape)
                    .clip(CircleShape)
                    .background(avatarGradient),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ProfileViewModel.getInitials(customerName),
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = NeutralWhite
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = customerName.uppercase().ifEmpty { "CLIENTE" },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Brand900,
                textAlign = TextAlign.Center,
                lineHeight = 30.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Spacer(modifier = Modifier.height(40.dp))

            // ── INFO CARDS ──
            ProfileInfoCard(
                icon = Res.drawable.call,
                iconEmoji = "",
                iconBg = Color(0xFFEEEBFF),
                iconTint = Brand600,
                label = "TELÉFONO",
                value = customerPhone.ifEmpty { "+51 —" }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ProfileInfoCard(
                icon = Res.drawable.tuk_tuk,
                iconEmoji = "🏍️",
                iconBg = Color(0xFFEEEBFF),
                iconTint = Brand600,
                label = "PLACA DEL VEHÍCULO",
                value = plate.ifEmpty { "—" }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ProfileInfoCard(
                icon = Res.drawable.location,
                iconEmoji = "📍",
                iconBg = Color(0xFFEEEBFF),
                iconTint = Brand600,
                label = "DIRECCIÓN",
                value = customerAddress.ifEmpty { "—" }
            )

            Spacer(modifier = Modifier.height(48.dp))

            // ── LOGOUT BUTTON ──
            Button(
                onClick = { onLogoutClicked() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(Res.drawable.logout),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(NeutralWhite)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "CERRAR SESIÓN",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = NeutralWhite,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))



            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}


@Composable
private fun ProfileInfoCard(
    icon: DrawableResource? = null,
    iconEmoji: String? = null,
    iconBg: Color,
    iconTint: Color,
    label: String,
    value: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        shadowElevation = 0.5.dp,
        border = BorderStroke(0.5.dp, Color.Black.copy(alpha = 0.05f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                if (icon != null) {
                    Image(
                        painter = painterResource(icon),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(iconTint)
                    )
                } else if (iconEmoji != null) {
                    Text(text = iconEmoji, fontSize = 20.sp)
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    letterSpacing = 0.05.em
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Brand900,
                    lineHeight = 22.sp
                )
            }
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
