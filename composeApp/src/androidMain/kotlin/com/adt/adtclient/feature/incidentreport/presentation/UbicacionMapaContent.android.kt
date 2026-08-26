package com.adt.adtclient.feature.incidentreport.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.location
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

private const val ZOOM_UBICACION = 16f

@Composable
actual fun UbicacionMapaEnVivo(
    latitud: Double,
    longitud: Double,
    precisionMetros: Double?,
    modifier: Modifier
) {
    val posicion = LatLng(latitud, longitud)
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(posicion, ZOOM_UBICACION)
    }
    val scope = rememberCoroutineScope()

    // Recentra solo cuando cambian las coordenadas reales (GPS actualizado o
    // ajuste manual) — no en cada recomposición, para no pelear con el zoom/pan
    // que el usuario haya hecho a mano sobre el mapa mientras tanto.
    LaunchedEffect(latitud, longitud) {
        cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(posicion, ZOOM_UBICACION))
    }

    Box(modifier = modifier) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            if (precisionMetros != null && precisionMetros > 0.0) {
                Circle(
                    center = posicion,
                    radius = precisionMetros,
                    fillColor = Brand700.copy(alpha = 0.15f),
                    strokeColor = Brand700,
                    strokeWidth = 2f
                )
            }
            Marker(state = MarkerState(position = posicion), title = "Tu ubicación")
        }
        FloatingActionButton(
            onClick = {
                scope.launch { cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(posicion, ZOOM_UBICACION)) }
            },
            modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp).size(40.dp),
            containerColor = NeutralWhite,
            contentColor = Brand700,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp)
        ) {
            Image(
                painter = painterResource(Res.drawable.location),
                contentDescription = "Recentrar mapa",
                colorFilter = ColorFilter.tint(Brand700),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
