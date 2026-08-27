package com.adt.adtclient.feature.tracking.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.tuk_tuk
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.CameraMoveStartedReason
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.imageResource
import kotlin.math.cos
import kotlin.math.pow

// Lima, Perú — mismo criterio que ReportesMapaContent: centro razonable
// mientras no llegó ninguna posición todavía.
private val CENTRO_POR_DEFECTO = LatLng(-12.0464, -77.0428)
private const val ZOOM_POR_DEFECTO = 12f
private const val ZOOM_PRIMER_FIX = 17f

@Composable
actual fun VehicleTrackingMapContent(
    hasPosition: Boolean,
    latitude: Double,
    longitude: Double,
    accuracy: Double,
    routePoints: List<RoutePoint>,
    routeVisible: Boolean,
    recenterTick: Int,
    modifier: Modifier
) {
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(CENTRO_POR_DEFECTO, ZOOM_POR_DEFECTO)
    }
    val markerState = remember { MarkerState(position = CENTRO_POR_DEFECTO) }
    var previousPosition by remember { mutableStateOf<LatLng?>(null) }
    val hasInitializedCamera = remember { mutableStateOf(false) }

    // Si el usuario está arrastrando el mapa con el dedo, se deja de
    // re-centrar la cámara en cada posición nueva — sigue al vehículo, pero
    // sin pelearle al usuario que está mirando otra parte del mapa a propósito.
    val isUserInteracting by remember {
        derivedStateOf {
            cameraPositionState.isMoving &&
                cameraPositionState.cameraMoveStartedReason == CameraMoveStartedReason.GESTURE
        }
    }

    // Botón "recentrar" (columna de íconos flotante, ver VehicleTrackingScreen)
    // — se ignora el valor inicial (0, nadie tocó nada todavía) para no
    // disparar una animación de cámara redundante en la primera composición.
    LaunchedEffect(recenterTick) {
        if (recenterTick == 0 || !hasPosition) return@LaunchedEffect
        cameraPositionState.animate(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.Builder().target(LatLng(latitude, longitude)).zoom(ZOOM_PRIMER_FIX).build()
            )
        )
    }

    // Animación suave entre la posición anterior y la nueva — 24 pasos
    // ~16ms cada uno.
    LaunchedEffect(hasPosition, latitude, longitude) {
        if (!hasPosition) return@LaunchedEffect
        val newPosition = LatLng(latitude, longitude)

        if (!hasInitializedCamera.value) {
            markerState.position = newPosition
            cameraPositionState.move(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder().target(newPosition).zoom(ZOOM_PRIMER_FIX).build()
                )
            )
            previousPosition = newPosition
            hasInitializedCamera.value = true
            return@LaunchedEffect
        }

        val start = previousPosition ?: newPosition
        val steps = 24
        for (i in 1..steps) {
            if (isUserInteracting) break
            val fraction = i / steps.toFloat()
            val lat = lerp(start.latitude, newPosition.latitude, fraction)
            val lng = lerp(start.longitude, newPosition.longitude, fraction)
            val intermediate = LatLng(lat, lng)
            markerState.position = intermediate
            if (!isUserInteracting) {
                cameraPositionState.move(CameraUpdateFactory.newLatLng(intermediate))
            }
            delay(16L)
        }
        previousPosition = newPosition
    }

    Box(modifier = modifier) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            // Ícono propio del vehículo en vez del pin genérico de Google Maps —
            // ver memoria del proyecto (traccar_vehicle_tracking.md) para el
            // porqué de calcularlo ACÁ DENTRO (BitmapDescriptorFactory no está
            // inicializado antes de que exista un MapView) y por qué NO rota con
            // `course`: tuk_tuk.png es una ilustración en perspectiva 3/4 con
            // las ruedas fijas "abajo del lienzo", no un sprite de vista aérea —
            // rotarla la deja de costado o invertida. El rumbo real igual se
            // muestra como texto en la pantalla.
            val vehicleBitmap = imageResource(Res.drawable.tuk_tuk)
            val vehicleIcon: BitmapDescriptor = remember(vehicleBitmap) {
                val original = vehicleBitmap.asAndroidBitmap()
                val targetWidthPx = 260
                val targetHeightPx = (original.height.toFloat() / original.width * targetWidthPx).toInt()
                val scaled = Bitmap.createScaledBitmap(original, targetWidthPx, targetHeightPx, true)
                BitmapDescriptorFactory.fromBitmap(scaled)
            }

            if (routeVisible && routePoints.size >= 2) {
                Polyline(
                    points = routePoints.map { LatLng(it.lat, it.lng) },
                    color = Color(0xFF6D3BD9),
                    width = 8f
                )
            }

            if (hasPosition) {
                // Círculo de precisión — solo tiene sentido con un accuracy > 0
                // real (Traccar puede mandar 0 cuando el dispositivo no lo reporta).
                if (accuracy > 0.0) {
                    Circle(
                        center = LatLng(latitude, longitude),
                        radius = accuracy,
                        fillColor = Color(0xFF6D3BD9).copy(alpha = 0.15f),
                        strokeColor = Color(0xFF6D3BD9).copy(alpha = 0.6f),
                        strokeWidth = 2f
                    )
                }

                Marker(
                    state = markerState,
                    anchor = Offset(0.5f, 0.5f),
                    icon = vehicleIcon
                )
            }
        }

        // Barra de escala estilo apps de flota (ver gps.jpeg de referencia) —
        // Google Maps Android no trae un control nativo para esto, se calcula
        // a mano con la fórmula estándar de resolución de Web Mercator
        // (metros por píxel en función del zoom y la latitud).
        ScaleBar(
            zoom = cameraPositionState.position.zoom,
            latitude = if (hasPosition) latitude else CENTRO_POR_DEFECTO.latitude,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 12.dp, bottom = 12.dp)
        )
    }
}

@Composable
private fun ScaleBar(zoom: Float, latitude: Double, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val maxBarWidthPx = with(density) { 90.dp.toPx() }
    val metersPerPixel = 156_543.03392 * cos(latitude * Math.PI / 180) / 2.0.pow(zoom.toDouble())
    val maxMeters = metersPerPixel * maxBarWidthPx
    val niceMeters = niceScaleValue(maxMeters)
    val barWidthDp = with(density) { (niceMeters / metersPerPixel).toFloat().dp }
    val label = if (niceMeters >= 1000) "${roundTo1Decimal(niceMeters / 1000)} km" else "${niceMeters.toInt()} m"

    Column(modifier = modifier) {
        Text(text = label, fontSize = 11.sp, color = Color(0xFF424242))
        Box(
            modifier = Modifier
                .width(barWidthDp)
                .height(3.dp)
                .background(Color(0xFF424242))
        )
    }
}

private val NICE_SCALE_VALUES = doubleArrayOf(
    1.0, 2.0, 5.0, 10.0, 20.0, 50.0, 100.0, 200.0, 500.0,
    1_000.0, 2_000.0, 5_000.0, 10_000.0, 20_000.0, 50_000.0, 100_000.0
)

private fun niceScaleValue(maxMeters: Double): Double =
    NICE_SCALE_VALUES.lastOrNull { it <= maxMeters } ?: NICE_SCALE_VALUES.first()

private fun roundTo1Decimal(value: Double): Double = (value * 10).toInt() / 10.0

private fun lerp(start: Double, end: Double, fraction: Float): Double =
    start + (end - start) * fraction
