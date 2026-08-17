package com.adt.adtclient.feature.contentitems.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.domain.model.ContentItem

/**
 * Overlay a pantalla completa con el carrusel de items configurables (HU-014,
 * ver ContentItemsCarousel) — se muestra SOLO al entrar a "Mi Vehículo" (ver
 * wiring en App.kt: `NavRoutes.DOCUMENTS`), tapado sobre esa pantalla, y se
 * cierra con la X quedando la pantalla normal debajo. A propósito NO vive
 * embebido dentro de `MiVehiculoScreen` — decisión explícita del usuario tras
 * ver el resultado embebido ("se ve horrible").
 *
 * Mismo patrón visual de botón "✕" flotante que
 * `ReporteDetalleScreen`/`EvidenciaFullScreen` usan sobre una foto/video a
 * pantalla completa — círculo semi-transparente + `statusBarsPadding()` (el
 * Scaffold raíz de App.kt es edge-to-edge, sin esto la X queda debajo de la
 * barra de estado y no se puede tocar).
 */
@Composable
fun ContentItemsFullScreenOverlay(
    items: List<ContentItem>,
    onDeepLink: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(NeutralWhite)) {
        ContentItemsCarousel(
            items = items,
            onDeepLink = onDeepLink,
            // navigationBarsPadding() cubre el inset del sistema (barra de
            // gestos), pero el `PillTabBar` de la app es una barra propia
            // flotante ENCIMA de esta pantalla (no un inset del sistema, así
            // que no hay forma de leer su alto real desde acá) — se suma un
            // margen fijo aproximado a su altura visual para que el botón
            // del carrusel no quede tapado detrás. Si el PillTabBar cambia
            // de alto, este número hay que ajustarlo a mano.
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(bottom = 76.dp)
        )

        Box(
            modifier = Modifier
                .statusBarsPadding()
                .padding(16.dp)
                .align(Alignment.TopEnd)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.35f))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✕",
                color = NeutralWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}
