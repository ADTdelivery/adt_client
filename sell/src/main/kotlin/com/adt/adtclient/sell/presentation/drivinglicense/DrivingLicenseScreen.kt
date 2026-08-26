package com.adt.adtclient.sell.presentation.drivinglicense

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.adt.adtclient.sell.ui.components.DocumentUploadCard
import com.adt.adtclient.sell.ui.components.convertImageToBase64
import com.adt.adtclient.sell.ui.theme.AdtcorporationTheme

private val AdtPrimary = Color(0xFF1A237E)
private val AdtBackground = Color(0xFFF8F9FE)
private val TextSecondary = Color(0xFF49454F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrivingLicenseScreen(
    viewModel: DrivingLicenseViewModel,
    onBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Registro de Solicitud",
                        fontWeight = FontWeight.Bold,
                        color = AdtPrimary,
                        fontSize = 18.sp
                    )
                },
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
        containerColor = AdtBackground
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            DrivingLicenseContent(
                uiState = uiState,
                onPhotoReady = { filePath ->
                    val base64 = convertImageToBase64(filePath)
                    if (base64 != null) viewModel.onUploadImage("foto_licencia", base64)
                }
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

@Composable
fun DrivingLicenseContent(
    uiState: DrivingLicenseUiState,
    onPhotoReady: (filePath: String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp)
    ) {
        item {
            Text(
                text = "3. Licencia de Conducir",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = AdtPrimary
            )
            Text(
                text = "Cargue una imagen clara y legible de su licencia de conducir vigente.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )
        }

        item {
            DocumentUploadCard(
                title = "Licencia de Conducir",
                subtitle = "JPG, PNG (Máx. 5MB)",
                isUploaded = uiState.licensePhoto.present,
                statusState = uiState.licensePhoto.state,
                observation = uiState.licensePhoto.obs,
                onPhotoReady = onPhotoReady
            )
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

@Preview(showBackground = true)
@Composable
fun DrivingLicenseScreenPreview() {
    AdtcorporationTheme {
        DrivingLicenseContent(
            uiState = DrivingLicenseUiState(
                licensePhoto = DocumentStatus(present = false, state = "pending")
            ),
            onPhotoReady = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DrivingLicenseScreenUploadedPreview() {
    AdtcorporationTheme {
        DrivingLicenseContent(
            uiState = DrivingLicenseUiState(
                licensePhoto = DocumentStatus(
                    present = true,
                    state = "accepted"
                )
            ),
            onPhotoReady = {}
        )
    }
}

