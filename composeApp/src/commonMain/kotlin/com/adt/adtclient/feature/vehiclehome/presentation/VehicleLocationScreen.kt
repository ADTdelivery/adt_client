package com.adt.adtclient.feature.vehiclehome.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.tuk_tuk
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.ui.theme.ErrorBg
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.PurpleLight
import org.jetbrains.compose.resources.painterResource

/**
 * Ubicación del vehículo (spec 3.11) — pantalla NUEVA (feature/vehiclehome):
 * header simplificado (avatar del vehículo — ícono, no foto — + título) en
 * vez del bottom-sheet completo de `VehicleTrackingScreen`, pero reusa el
 * ViewModel/mapa real de esa feature (`VehicleTrackingViewModel`,
 * `VehicleTrackingMapContent` — WebSocket Traccar en vivo, `expect`/`actual`
 * Android real / iOS placeholder) en vez de reimplementar el tracking desde
 * cero — no se reusa la pantalla `VehicleTrackingScreen`, sí su lógica/mapa.
 */
@Composable
fun VehicleLocationScreen(
    viewModel: com.adt.adtclient.feature.tracking.presentation.VehicleTrackingViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(PurpleLight), contentAlignment = Alignment.Center) {
                Image(painter = painterResource(Res.drawable.tuk_tuk), contentDescription = null, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(12.dp))
            Text(
                state.vehicleName.ifBlank { "Ubicación del vehículo" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = NeutralGray900
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            com.adt.adtclient.feature.tracking.presentation.VehicleTrackingMapContent(
                hasPosition = state.hasPosition,
                latitude = state.latitude,
                longitude = state.longitude,
                accuracy = state.accuracy,
                routePoints = state.routePoints,
                routeVisible = true,
                recenterTick = 0,
                modifier = Modifier.fillMaxSize()
            )
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize().background(NeutralWhite.copy(alpha = 0.6f)), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PurpleAccent)
                }
            }
        }

        if (state.errorMessage != null) {
            Row(
                modifier = Modifier.fillMaxWidth().background(ErrorBg).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⚠️", modifier = Modifier.padding(end = 10.dp))
                Text(
                    "Este vehículo no tiene un dispositivo Traccar registrado.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorDark,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
