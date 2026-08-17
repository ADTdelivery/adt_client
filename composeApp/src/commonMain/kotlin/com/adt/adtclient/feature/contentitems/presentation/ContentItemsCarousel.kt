package com.adt.adtclient.feature.contentitems.presentation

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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleDark900
import com.adt.adtclient.domain.model.ContentItem
import com.adt.adtclient.domain.model.ContentItemType
import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.whatsapp
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

/**
 * Carrusel de items configurables desde Odoo (HU-014, ver
 * context/API-content-items.md) — pensado para reusarse en cualquier
 * pantalla (no solo "Mi Vehículo"). Recibe la lista ya resuelta (no el
 * `ContentItemsViewModel` directo) para que el composable siga siendo
 * preview-friendly y no dependa de Koin — el caller (ver App.kt) colecciona
 * `ContentItemsViewModel.uiState` y solo pasa items cuando hay `Success`.
 * `onDeepLink` deja que el caller decida cómo navegar internamente (mismo
 * patrón que `onNavigateDeepLink` en NotificationsScreen/PromotionsScreen).
 *
 * Una tarjeta grande por página, ancho completo del dispositivo (`HorizontalPager`,
 * sin `contentPadding` para que no se vea el borde de la página siguiente) con
 * puntos de paginación debajo. La tarjeta se estira para llenar el `modifier`
 * que le pase el caller — en "Mi Vehículo" eso es la altura completa de la
 * pantalla (ver MiVehiculoScreen/BoxWithConstraints), a pedido explícito del
 * usuario ("fullscreen... se debe mostrar todo el tiempo que ingrese").
 *
 * Sin loading/error visibles a propósito: es contenido secundario/decorativo
 * (mismo criterio que `MaintenanceBanner` en ProductListScreen, que también
 * se oculta entero si no hay nada) — si Odoo no tiene items cargados para la
 * sección, o falla la carga, el carrusel simplemente no aparece en vez de
 * mostrar un spinner o un error que no aporta nada al usuario acá.
 */
@Composable
fun ContentItemsCarousel(
    items: List<ContentItem>,
    onDeepLink: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val platformActions = koinInject<PlatformActions>()
    val uriHandler = LocalUriHandler.current
    val pagerState = rememberPagerState(pageCount = { items.size })

    Column(modifier = modifier) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) { page ->
            val item = items[page]
            ContentItemCard(
                item = item,
                onClick = { handleContentItemClick(item, platformActions, uriHandler, onDeepLink) },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Puntos de paginación — solo tienen sentido con más de un item.
        if (items.size > 1) {
            Spacer(modifier = Modifier.height(10.dp))
            PagerDots(
                pageCount = items.size,
                currentPage = pagerState.currentPage,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun PagerDots(pageCount: Int, currentPage: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .size(if (selected) 8.dp else 6.dp)
                    .clip(CircleShape)
                    .background(if (selected) PurpleDark900 else NeutralGray500.copy(alpha = 0.35f))
            )
        }
    }
}

private fun handleContentItemClick(
    item: ContentItem,
    platformActions: PlatformActions,
    uriHandler: UriHandler,
    onDeepLink: (String) -> Unit
) {
    // El backend puede mandar un link ya armado y listo para abrir (ej.
    // WhatsApp con `phone` + `buttonLabel` codificados como mensaje
    // pre-cargado: "https://wa.me/<phone>?text=..."). Se prioriza sobre
    // reconstruirlo a mano a partir de phone/type acá abajo — así se
    // conserva el mensaje pre-cargado, que el fallback no puede replicar
    // (agregado 2026-08-16; `null` en items que Odoo no regeneró todavía).
    item.actionUrl?.takeIf { it.isNotBlank() }?.let { url ->
        runCatching { uriHandler.openUri(url) }
        return
    }

    when (item.type) {
        ContentItemType.PHONE -> item.phone?.takeIf { it.isNotBlank() }?.let(platformActions::openDialer)

        ContentItemType.WHATSAPP -> item.phone?.takeIf { it.isNotBlank() }?.let { phone ->
            platformActions.openWhatsApp(phone) {
                platformActions.showToast("WhatsApp no está instalado")
            }
        }

        ContentItemType.DEEP_LINK -> item.deepLink?.takeIf { it.isNotBlank() }?.let(onDeepLink)

        // BUTTON no tiene una acción propia fija en el modelo de Odoo — puede
        // traer link/deepLink/teléfono cargado igual que cualquier otro tipo
        // (ver API-content-items.md, sección 5), así que se prioriza en este
        // orden por ser el más específico primero.
        ContentItemType.LINK, ContentItemType.BUTTON -> when {
            !item.linkUrl.isNullOrBlank() -> runCatching { uriHandler.openUri(item.linkUrl) }
            !item.deepLink.isNullOrBlank() -> onDeepLink(item.deepLink)
            !item.phone.isNullOrBlank() -> platformActions.openDialer(item.phone)
        }

        ContentItemType.IMAGE, ContentItemType.TEXT -> {
            // Sin acción — el item es puramente informativo.
        }
    }
}

@Composable
private fun ContentItemCard(item: ContentItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val clickable = item.type != ContentItemType.IMAGE && item.type != ContentItemType.TEXT

    // Ancho completo del dispositivo, sin esquinas redondeadas ni margen
    // lateral — pedido explícito del usuario ("todo el ancho del
    // dispositivo"); un borde redondeado ahí se ve raro pegado contra el
    // borde recto de la pantalla.
    Card(
        modifier = modifier
            .then(if (clickable) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(0.dp),
        colors = CardDefaults.cardColors(containerColor = NeutralWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // weight(1f) en vez de una altura fija: la imagen se estira para
            // ocupar todo el alto disponible de la tarjeta menos el bloque de
            // texto de abajo (que mide lo que necesita) — así la tarjeta llena
            // de verdad el alto "fullscreen" que le da el caller.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(NeutralGray100),
                contentAlignment = Alignment.Center
            ) {
                when {
                    // Fit (no Crop): se ve la imagen COMPLETA, sin recortar
                    // bordes — pedido explícito del usuario. Con Fit puede
                    // quedar una franja gris arriba/abajo o a los costados si
                    // la imagen no matchea el aspect ratio de la tarjeta;
                    // preferible a perder contenido de la imagen.
                    !item.imageUrl.isNullOrBlank() -> AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                    !item.icon.isNullOrBlank() -> Text(text = item.icon, fontSize = 48.sp)
                    else -> Text(text = "ℹ️", fontSize = 48.sp)
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NeutralGray900,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val secondaryText = item.subtitle?.takeIf { it.isNotBlank() }
                    ?: item.description?.takeIf { it.isNotBlank() }
                if (secondaryText != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = secondaryText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeutralGray500,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!item.buttonLabel.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    val buttonColor = item.buttonColor?.let { parseHexColorOrNull(it) } ?: PurpleDark900
                    // Botón de verdad (relleno + texto blanco), no solo texto
                    // de color imitando un link — pedido explícito del
                    // usuario ("se debe mostrar el botón que no se está
                    // mostrando ahora"). Toca lo mismo que tocar la tarjeta
                    // entera (mismo onClick) — es un refuerzo visual del CTA,
                    // no una acción distinta.
                    Button(
                        onClick = onClick,
                        colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Mismo ícono blanco de WhatsApp que ya usa el botón
                        // "Comprar por WhatsApp" de ProductDetailScreen —
                        // solo para items WHATSAPP (o con actionUrl tipo
                        // wa.me), no tiene sentido en un botón "Ver en mapa".
                        if (item.type == ContentItemType.WHATSAPP || item.actionUrl?.contains("wa.me") == true) {
                            Image(
                                painter = painterResource(Res.drawable.whatsapp),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            text = item.buttonLabel,
                            fontWeight = FontWeight.SemiBold,
                            color = NeutralWhite
                        )
                    }
                }
            }
        }
    }
}

/** "#25D366" -> Color, o null si el admin de Odoo cargó algo que no es un hex válido. */
private fun parseHexColorOrNull(hex: String): Color? {
    val clean = hex.removePrefix("#")
    val value = clean.toLongOrNull(16) ?: return null
    return when (clean.length) {
        6 -> Color((0xFF000000 or value).toInt())
        8 -> Color(value.toInt())
        else -> null
    }
}
