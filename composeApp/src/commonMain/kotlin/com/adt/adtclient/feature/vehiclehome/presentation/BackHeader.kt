package com.adt.adtclient.feature.vehiclehome.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.left_arrow
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray900
import org.jetbrains.compose.resources.painterResource

/**
 * Header mínimo — solo un botón de volver (flecha izquierda) — para las
 * pantallas de detalle/sub-flujo dentro de "Mi Vehículo" (Documentos,
 * Papeletas, Mantenimiento, flujo de pago, Ubicación, etc.). Reemplaza al
 * `AppHeader` (avatar + nombre + "Juntos por una meta" + notificaciones) que
 * tenían antes esas pantallas — pedido explícito del usuario (2026-08-23):
 * esas son pantallas a las que se entra DESDE "Mi Vehículo" (que sí conserva
 * su propio `AppHeader` como pantalla principal), no destinos de nivel
 * superior, así que no necesitan repetir el header completo.
 */
@Composable
fun BackHeader(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(NeutralGray200)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.left_arrow),
                contentDescription = "Volver",
                modifier = Modifier.size(20.dp),
                colorFilter = ColorFilter.tint(NeutralGray900)
            )
        }
    }
}
