package com.adt.adtclient.feature.tracking.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.left_arrow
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleDark900
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

/**
 * Pantalla "Ubicación del Vehículo" — layout inspirado en `gps.jpeg` (captura
 * de referencia que pasó el usuario, típica de apps de flota estilo
 * Trackobit/Vamosys): header flotante con avatar+nombre+estado sobre el
 * mapa, columna de íconos flotante (ojo/compartir/recentrar), barra de
 * escala, y bottom sheet con pills de estado + dirección + acciones + resumen
 * de viaje (ver VehicleBottomSheetContent). Colores de marca (morado) en vez
 * del verde de la referencia — pedido explícito anterior del usuario de
 * mantener consistencia con el resto de la app.
 *
 * La referencia trae algunos widgets sin dato real disponible en nuestra
 * integración con Traccar (conductor asignado, gráfico Running/Stop/Idle/
 * Inactive por hora — eso requiere reportes históricos de Traccar, no el
 * stream de posiciones en vivo que tenemos) — se adaptaron a lo que si
 * tenemos (ver comentarios en VehicleBottomSheetContent) en vez de
 * inventar valores.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleTrackingScreen(
    viewModel: VehicleTrackingViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val platformActions = koinInject<PlatformActions>()

    LaunchedEffect(Unit) {
        viewModel.socketEvent.collectLatest { evento ->
            platformActions.showToast(evento)
        }
    }

    var routeVisible by remember { mutableStateOf(true) }
    var recenterTick by remember { mutableStateOf(0) }

    val scaffoldState = rememberBottomSheetScaffoldState()

    BottomSheetScaffold(
        scaffoldState = scaffoldState,
        // Sin posición todavía no hay nada útil que mostrar en el sheet —
        // se colapsa a 0 en vez de dejar una barra vacía flotando.
        sheetPeekHeight = if (state.hasPosition) 140.dp else 0.dp,
        sheetShadowElevation = 8.dp,
        sheetContent = {
            VehicleBottomSheetContent(
                state = state,
                onOpenDirections = {
                    platformActions.openUrl(
                        "https://www.google.com/maps/dir/?api=1&destination=${state.latitude},${state.longitude}"
                    )
                },
                onOpenStreetView = {
                    platformActions.openUrl(
                        "https://www.google.com/maps?layer=c&cbll=${state.latitude},${state.longitude}"
                    )
                },
                onCopyLocation = {
                    platformActions.copyToClipboard(
                        text = "${state.latitude}, ${state.longitude}",
                        label = "Ubicación del vehículo"
                    )
                    platformActions.showToast("Ubicación copiada")
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            VehicleTrackingMapContent(
                hasPosition = state.hasPosition,
                latitude = state.latitude,
                longitude = state.longitude,
                accuracy = state.accuracy,
                routePoints = state.routePoints,
                routeVisible = routeVisible,
                recenterTick = recenterTick,
                modifier = Modifier.fillMaxSize()
            )

            // Header flotante sobre el mapa (no reserva espacio propio, a
            // diferencia de un topBar normal) — por eso necesita su propio
            // statusBarsPadding(): el Scaffold raíz de App.kt es edge-to-edge
            // (contentWindowInsets = WindowInsets(0,0,0,0)), así que sin esto
            // el botón atrás queda debajo de la barra de estado del sistema
            // y no recibe el toque (mismo fix ya aplicado antes en esta pantalla).
            VehicleTrackingHeader(
                state = state,
                onBack = onBack,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            if (state.hasPosition) {
                MapSideControls(
                    routeVisible = routeVisible,
                    onToggleRoute = { routeVisible = !routeVisible },
                    onShare = {
                        platformActions.openUrl(
                            "https://www.google.com/maps?q=${state.latitude},${state.longitude}"
                        )
                    },
                    onRecenter = { recenterTick++ },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                )
            }

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PurpleDark900)
                }
            }

            state.errorMessage?.let { message ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Color(0xFFFDECEA))
                        .padding(16.dp)
                ) {
                    Text(text = message, color = Color(0xFFB3261E))
                }
            }
        }
    }
}

/**
 * Header en dos franjas (estilo `gps.jpeg`): franja principal (avatar +
 * nombre + fecha/hora + badge) y una franja más oscura debajo con
 * velocidad/dirección en vivo — mismo lugar visual que "00:08 hrs • 1.75 km"
 * en la referencia, pero con los datos que sí tenemos en tiempo real.
 */
@Composable
private fun VehicleTrackingHeader(
    state: VehicleUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(PurpleDark900)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(Res.drawable.left_arrow),
                contentDescription = "Regresar",
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(NeutralWhite),
                modifier = Modifier.size(22.dp).clickable(onClick = onBack)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(NeutralWhite),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.tuk_tuk),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.vehicleName.ifBlank { "Ubicación del Vehículo" },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = NeutralWhite
                )
                if (state.hasPosition) {
                    Text(
                        text = if (state.isPositionValid) {
                            "${formatFixTimeDisplay(state.fixTime)} · ${state.lastUpdateAgoText}"
                        } else {
                            // Señal débil: se aclara que es la última ubicación
                            // CONOCIDA (puede ser de días atrás), no una posición
                            // en vivo — ver VehicleUiState.isPositionValid.
                            "⚠️ Última ubicación conocida: ${formatFixTimeDisplay(state.fixTime)} · ${state.lastUpdateAgoText}"
                        },
                        fontSize = 11.sp,
                        color = NeutralWhite.copy(alpha = 0.85f)
                    )
                }
            }
            if (state.hasPosition) {
                StatusBadge(isOnline = state.isOnline, isPositionValid = state.isPositionValid)
            }
        }

        if (state.hasPosition) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PurpleDark900.copy(alpha = 0.85f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${state.speed.toInt()} km/h",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NeutralWhite
                )
                Text(
                    text = "${courseToCompass(state.course)} (${state.course.toInt()}°)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = NeutralWhite
                )
            }
        }
    }
}

@Composable
private fun StatusBadge(isOnline: Boolean, isPositionValid: Boolean = true) {
    // "Señal débil" (ámbar) tiene prioridad sobre En línea/Sin conexión: el
    // socket puede seguir conectado y mandando mensajes, pero si la última
    // posición no es un fix GPS válido no tiene sentido decir "En línea".
    val color = when {
        !isPositionValid -> Color(0xFFF9A825)
        isOnline -> Color(0xFF34A853)
        else -> Color(0xFFBDBDBD)
    }
    val label = when {
        !isPositionValid -> "Señal débil"
        isOnline -> "En línea"
        else -> "Sin conexión"
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(NeutralWhite.copy(alpha = 0.16f))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = NeutralWhite)
    }
}

/**
 * Columna de íconos flotante a la derecha del mapa (ver `gps.jpeg`): mostrar/
 * ocultar el recorrido, compartir ubicación (abre Google Maps) y recentrar
 * la cámara en el vehículo.
 */
@Composable
private fun MapSideControls(
    routeVisible: Boolean,
    onToggleRoute: () -> Unit,
    onShare: () -> Unit,
    onRecenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SideControlButton(emoji = if (routeVisible) "👁️" else "🙈", onClick = onToggleRoute)
        SideControlButton(emoji = "🔗", onClick = onShare)
        SideControlButton(emoji = "🎯", onClick = onRecenter)
    }
}

@Composable
private fun SideControlButton(emoji: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(NeutralWhite)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = 18.sp)
    }
}
