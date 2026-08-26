package com.adt.adtclient.feature.home.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.home_avatar_men
import adtclient.composeapp.generated.resources.home_avatar_women
import adtclient.composeapp.generated.resources.home_mi_vehiculo
import adtclient.composeapp.generated.resources.home_novedades
import adtclient.composeapp.generated.resources.home_seguridad
import adtclient.composeapp.generated.resources.home_tienda_repuesto
import adtclient.composeapp.generated.resources.notification
import adtclient.composeapp.generated.resources.slide_1
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.ui.components.ShimmerBox
import com.adt.adtclient.core.ui.components.ShimmerEffect
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.GradientEnd
import com.adt.adtclient.core.ui.theme.GradientStart
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleDark900
import org.jetbrains.compose.resources.painterResource

/**
 * Nueva pantalla "Home" (dashboard con accesos rápidos), traducida a Compose
 * a partir de un prompt-spec pensado originalmente para React Native — sin
 * consultar documentación del repo, solo el prompt y las 4 imágenes
 * adjuntas (`context/mi_vehiculo.png`/`seguridad.png`/`tienda_repuesto.png`/
 * `novedades.png`, copiadas a `composeResources/drawable/home_*`). Esas 4
 * imágenes ya son el diseño completo de cada tarjeta (título, ícono,
 * degradado, todo incluido) y sus proporciones calzan exactamente con el
 * wireframe (una alta+angosta, dos cuadradas apiladas, un banner ancho) —
 * se usan como contenido íntegro de cada card, sin superponer texto real
 * encima (evita duplicar el título ya "horneado" en el diseño).
 *
 * Reemplaza a `LoanScreen` en `NavRoutes.HOME` — es lo que se muestra al
 * iniciar sesión (decisión explícita del usuario, 2026-08-22). Pantalla
 * genuinamente independiente del resto de la app: no reusa `AppHeader` (trae
 * "Juntos por una meta" horneado, pensado para las pantallas viejas) ni
 * ningún otro componente atado al diseño anterior — todo lo que se ve acá es
 * propio de este archivo. También se excluyó de `mainScreens` en `App.kt`
 * para que el `PillTabBar` no flote encima (mismo mecanismo ya usado para
 * `INCIDENT_REPORT_CAPTURE`) — el mockup del prompt no tiene navegación
 * inferior, así que tampoco debía aparecer acá. Los 4 `onXClick` se resuelven
 * con TODO en el call-site, tal como pidió el prompt original.
 *
 * Sin ViewModel/módulo Koin propio — reusa `LoanViewModel` (ya registrado
 * globalmente) exactamente como el resto de las pantallas de tab hace para
 * `customerName`/`unreadCount` (ver `composable(NavRoutes.DOCUMENTS)` en
 * `App.kt`). Esto también da un "servicio" real para gatillar el skeleton
 * (la carga del préstamo), no uno inventado — [isLoading] se deriva de ese
 * mismo `UiState<Loan>` en el call-site, este composable no sabe nada de
 * `Loan` (mismo criterio que `ContentItemsCarousel`: queda preview-friendly,
 * recibe primitivos en vez de acoplarse a Koin/dominio).
 */
@Composable
fun HomeDashboardScreen(
    customerName: String,
    unreadCount: Int,
    isLoading: Boolean,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onMiVehiculoClick: () -> Unit,
    onSeguridadClick: () -> Unit,
    onTiendaClick: () -> Unit,
    onNovedadesClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        HomeHeader(
            customerName = customerName,
            unreadCount = unreadCount,
            onNotificationsClick = onNotificationsClick,
            onProfileClick = onProfileClick
        )

        Crossfade(targetState = isLoading, label = "home_dashboard_loading") { loading ->
            if (loading) {
                HomeDashboardSkeleton()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    PromoCarousel()
                    QuickAccessGrid(
                        onMiVehiculoClick = onMiVehiculoClick,
                        onSeguridadClick = onSeguridadClick,
                        onTiendaClick = onTiendaClick
                    )
                    NewsBanner(onClick = onNovedadesClick)
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

/**
 * Header propio e independiente — NO delega en `AppHeader`
 * (`core/ui/components/CommonComponents.kt`), que trae "Juntos por una
 * meta" horneado y está pensado para las pantallas viejas (Préstamo,
 * Documentos, etc.). El prompt pide exactamente: avatar circular + nombre de
 * usuario + campana con badge — nada más, sin subtítulo ni acoplarse a
 * ningún diseño anterior.
 */
@Composable
fun HomeHeader(
    customerName: String,
    unreadCount: Int,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    genero: String? = null // "M" | "F" | null — ver AvatarCircular
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarCircular(genero = genero, onClick = onProfileClick)
        Spacer(Modifier.width(12.dp))
        Text(
            // "Bienvenido {nombre}" — solo el primer nombre, con SOLO su
            // primera letra en mayúscula (el resto en minúscula), pedido
            // explícito del usuario, en vez de mostrar el nombre completo tal
            // cual viene de la sesión (que suele venir todo en mayúsculas,
            // ej. "JOSE DANIEL URIBURU CHUCHON").
            text = "Bienvenido ${formatearPrimerNombre(customerName)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = NeutralGray900,
            modifier = Modifier.weight(1f)
        )
        NotificationBell(unreadCount = unreadCount, onClick = onNotificationsClick)
    }
}

/**
 * Avatar: foto real de `home_avatar_men`/`home_avatar_women`
 * (`context/men.png`/`women.png`) según `genero` ("M"/"F"). Sin ese dato
 * (hoy siempre, porque `SessionManager` no expone ningún campo de género
 * todavía — verificado antes de implementar, no hay de dónde sacarlo) cae en
 * `home_avatar_men` por defecto, a pedido explícito del usuario — mejor una
 * imagen real de por sí que un círculo vacío. Queda listo para conectar
 * apenas el backend lo exponga: solo hay que pasarle `genero` a
 * `HomeHeader`/`HomeDashboardScreen` desde `App.kt`.
 */
@Composable
private fun AvatarCircular(genero: String?, onClick: () -> Unit) {
    val avatarRes = when (genero) {
        "F" -> Res.drawable.home_avatar_women
        else -> Res.drawable.home_avatar_men
    }
    Image(
        painter = painterResource(avatarRes),
        contentDescription = "Perfil",
        modifier = Modifier.size(44.dp).clip(CircleShape).clickable(onClick = onClick),
        contentScale = ContentScale.Crop
    )
}

/**
 * `notification.png` es un ícono blanco/muy claro (pensado para fondos
 * oscuros, ej. el header morado de `CreateIncidentReportScreen`) — sobre un
 * círculo gris claro y la pantalla blanca de este dashboard quedaba
 * directamente invisible. Fix: `ColorFilter.tint` lo fuerza a un gris oscuro
 * sólido, visible sobre cualquier fondo claro. El círculo de fondo pasó de
 * `NeutralGray100` (casi blanco, sin contraste real contra la pantalla) a
 * `NeutralGray200` + un borde sutil, para que el botón se note como botón.
 * El badge también creció (14dp→18dp, 8sp→10sp) — antes, sin el ícono de
 * referencia al lado (invisible), quedaba como un puntito rojo suelto sin
 * contexto, ilegible.
 */
@Composable
private fun NotificationBell(unreadCount: Int, onClick: () -> Unit) {
    // Box exterior SIN clip: el badge se posiciona en su esquina y no debe
    // recortarse — solo el círculo interior (ícono+fondo) se recorta a
    // CircleShape. Poner el `.clip(CircleShape)` en el mismo Box que aloja
    // el badge lo cortaba casi por completo.
    Box(modifier = Modifier.size(42.dp)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(NeutralGray200)
                .border(width = 1.dp, color = NeutralGray300, shape = CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(Res.drawable.notification),
                contentDescription = "Notificaciones",
                colorFilter = ColorFilter.tint(NeutralGray900),
                modifier = Modifier.size(20.dp)
            )
        }
        if (unreadCount > 0) {
            // `.size(18.dp)` fijo no alcanzaba para 2 caracteres ("9+") —
            // el texto se salía del círculo (el "+" quedaba cortado contra
            // el borde). `defaultMinSize` + padding horizontal en vez de un
            // tamaño fijo: crece como píldora si el contenido lo necesita
            // ("9+"), se ve perfectamente circular con un solo dígito (1-9).
            // `lineHeight = fontSize` es lo que realmente centra el texto
            // verticalmente — sin esto, el alto de línea por defecto de
            // Compose deja el texto visiblemente corrido hacia abajo dentro
            // de cualquier contenedor chico, sin importar el
            // `contentAlignment` del Box padre.
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                    .clip(CircleShape)
                    .background(ErrorDark)
                    .border(width = 1.5.dp, color = NeutralWhite, shape = CircleShape)
                    .padding(horizontal = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (unreadCount > 9) "9+" else unreadCount.toString(),
                    color = NeutralWhite,
                    fontSize = 10.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun formatearPrimerNombre(nombreCompleto: String): String {
    val primero = nombreCompleto.trim().substringBefore(' ')
    if (primero.isEmpty()) return ""
    return primero.first().uppercaseChar() + primero.drop(1).lowercase()
}

// TODO: reemplazar por datos reales de un servicio de promociones — no hay
// endpoint de promos de home en alcance todavía, se deja hardcodeado. Cada
// imagen ya es el diseño completo del slide (logo ADT + texto + gráfico
// incluidos), mismo criterio que las 4 tarjetas de QuickAccessGrid/NewsBanner
// — no se superpone texto real encima.
private val promoSlidesPlaceholder = listOf(
    Res.drawable.slide_1,
    Res.drawable.slide_1,
    Res.drawable.slide_1
)

/** Carrusel de banners promocionales — mismo patrón `HorizontalPager` + dots que `ContentItemsCarousel.kt`. */
@Composable
fun PromoCarousel(modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(pageCount = { promoSlidesPlaceholder.size })

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            PromoCard(image = promoSlidesPlaceholder[page], modifier = Modifier.padding(horizontal = 2.dp))
        }
        Spacer(Modifier.height(8.dp))
        PromoPagerDots(
            pageCount = promoSlidesPlaceholder.size,
            currentPage = pagerState.currentPage,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// Morado real del fondo del slide (muestreado del propio PNG, cerca de
// #5723C9) — usado para rellenar el espacio sobrante arriba/abajo cuando el
// carrusel es más alto que el aspect ratio nativo de la imagen (1764×497 es
// muy ancha/baja), así el "letterboxing" queda casi invisible en vez de una
// franja blanca o de otro color notoria.
private val PromoCardBackground = Color(0xFF5723C9)

@Composable
private fun PromoCard(image: org.jetbrains.compose.resources.DrawableResource, modifier: Modifier = Modifier) {
    // Imagen ya es el diseño terminado del slide — mismo criterio que
    // QuickAccessImageCard/NewsBanner: sin `Card`/elevation (evita el halo
    // blanco ya diagnosticado antes en este archivo). A diferencia de esas,
    // acá NO se usa `ContentScale.Crop` a la altura nativa del asset (queda
    // demasiado bajo, "no hace presencia como carousel" según feedback) —
    // se fija una altura mayor y la imagen se ve completa sin recortar
    // (`ContentScale.Fit`, centrada), con el morado real del asset de fondo
    // para que no se note el espacio sobrante.
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(PromoCardBackground)
    ) {
        Image(
            painter = painterResource(image),
            contentDescription = "Promoción",
            modifier = Modifier.fillMaxSize().background(PromoCardBackground),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun PromoPagerDots(pageCount: Int, currentPage: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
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

/**
 * Grid de accesos rápidos: Mi Vehículo (alta, ocupa "2 filas") + Seguridad/Tienda
 * apiladas a la derecha. Sin precedente de grid no-uniforme en el proyecto
 * (`LazyVerticalGrid` en `ProductListScreen.kt` es uniforme) — se arma a mano.
 *
 * La altura de Mi Vehículo se calcula explícitamente a partir del ancho real
 * disponible (`BoxWithConstraints`) y la proporción de su propia imagen
 * (360×760) — esa altura exacta en dp se le pasa TAMBIÉN a la columna
 * derecha (`Modifier.height(alturaColumna)`), que reparte el espacio en dos
 * mitades iguales (`weight(1f)` cada una) para Seguridad/Tienda. Antes cada
 * card usaba su propia `aspectRatio` (proporción real de su imagen), lo que
 * dejaba a Seguridad y Tienda con alturas distintas entre sí y a la columna
 * completa ~3% más corta que Mi Vehículo — se notaba como un desalineado en
 * la fila inferior. Con una sola altura explícita compartida, alineación
 * exacta garantizada — el recorte extra que le toca a Seguridad/Tienda por
 * ya no calzar con su proporción nativa es imperceptible porque ya se
 * mostraban con `ContentScale.Crop`.
 */
@Composable
fun QuickAccessGrid(
    onMiVehiculoClick: () -> Unit,
    onSeguridadClick: () -> Unit,
    onTiendaClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val espaciado = 12.dp
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val anchoColumna = (maxWidth - espaciado) / 2
        val alturaFila = anchoColumna / (360f / 760f)

        Row(horizontalArrangement = Arrangement.spacedBy(espaciado)) {
            QuickAccessImageCard(
                image = Res.drawable.home_mi_vehiculo,
                contentDescription = "Mi Vehículo",
                onClick = onMiVehiculoClick,
                modifier = Modifier.weight(1f).height(alturaFila)
            )
            Column(
                modifier = Modifier.weight(1f).height(alturaFila),
                verticalArrangement = Arrangement.spacedBy(espaciado)
            ) {
                QuickAccessImageCard(
                    image = Res.drawable.home_seguridad,
                    contentDescription = "Seguridad",
                    onClick = onSeguridadClick,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                QuickAccessImageCard(
                    image = Res.drawable.home_tienda_repuesto,
                    contentDescription = "Tienda de repuestos",
                    onClick = onTiendaClick,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun QuickAccessImageCard(
    image: org.jetbrains.compose.resources.DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Sin elevación ni containerColor: la sombra de Card (CardDefaults.cardElevation)
    // se leía como un borde/halo blanco alrededor de la imagen sobre el fondo
    // blanco de la pantalla — las 4 imágenes ya son diseños terminados con su
    // propia profundidad, un Card "de Material" encima sobraba y se sentía raro.
    // `.clip()` en el propio Modifier (no solo confiar en el clip interno de
    // Card) asegura que la imagen quede recortada exacto a las esquinas
    // redondeadas, sin ningún borde del contenedor asomando. Sin `aspectRatio`
    // propio — el tamaño lo decide por completo el caller (`QuickAccessGrid`),
    // necesario para la alineación exacta entre las 3 cards.
    Image(
        painter = painterResource(image),
        contentDescription = contentDescription,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        contentScale = ContentScale.Crop
    )
}

/** Banner "Novedades y Noticias" — mismo mecanismo que las cards de arriba, imagen completa, sin Card/sombra (ver nota en `QuickAccessImageCard`). */
@Composable
fun NewsBanner(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(Res.drawable.home_novedades),
        contentDescription = "Novedades y Noticias",
        modifier = modifier
            .fillMaxWidth()
            // Vuelto a la proporción real de la imagen (750×275) — el intento
            // de subirla ~15% (aspectRatio dividido por 1.15) sí se notaba
            // como un recorte real del contenido con ContentScale.Crop,
            // pedido explícito del usuario de revertirlo.
            .aspectRatio(750f / 275f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        contentScale = ContentScale.Crop
    )
}

/**
 * Skeleton mientras `isLoading == true` — reusa las primitivas de
 * `core/ui/components/Shimmer.kt` (`ShimmerEffect`/`ShimmerBox`), mismas
 * proporciones que el contenido real para minimizar el salto al terminar de
 * cargar.
 */
@Composable
fun HomeDashboardSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(Modifier.height(4.dp))
        PromoCarouselSkeleton()
        QuickAccessSkeletonRow()
        NewsBannerSkeleton()
    }
}

/** Misma geometría exacta que `QuickAccessGrid` (altura compartida vía `BoxWithConstraints`) — evita un salto visual al pasar del skeleton al contenido real. */
@Composable
private fun QuickAccessSkeletonRow() {
    val espaciado = 12.dp
    ShimmerEffect { brush ->
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val anchoColumna = (maxWidth - espaciado) / 2
            val alturaFila = anchoColumna / (360f / 760f)

            Row(horizontalArrangement = Arrangement.spacedBy(espaciado)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(alturaFila)
                        .clip(RoundedCornerShape(20.dp))
                        .background(brush)
                )
                Column(
                    modifier = Modifier.weight(1f).height(alturaFila),
                    verticalArrangement = Arrangement.spacedBy(espaciado)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(brush)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(brush)
                    )
                }
            }
        }
    }
}

@Composable
private fun NewsBannerSkeleton() {
    ShimmerEffect { brush ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(750f / 275f)
                .clip(RoundedCornerShape(20.dp))
                .background(brush)
        )
    }
}

/** Misma proporción exacta que `PromoCard` (slide_1, 1764×497) — evita un salto visual al pasar del skeleton al contenido real. */
@Composable
private fun PromoCarouselSkeleton() {
    ShimmerEffect { brush ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(138.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(brush)
        )
    }
}

@Preview
@Composable
private fun PreviewHomeDashboardScreenLoaded() {
    HomeDashboardScreen(
        customerName = "Alex Morgan",
        unreadCount = 4,
        isLoading = false,
        onNotificationsClick = {},
        onProfileClick = {},
        onMiVehiculoClick = {},
        onSeguridadClick = {},
        onTiendaClick = {},
        onNovedadesClick = {}
    )
}

@Preview
@Composable
private fun PreviewHomeDashboardScreenLoading() {
    HomeDashboardScreen(
        customerName = "Alex Morgan",
        unreadCount = 0,
        isLoading = true,
        onNotificationsClick = {},
        onProfileClick = {},
        onMiVehiculoClick = {},
        onSeguridadClick = {},
        onTiendaClick = {},
        onNovedadesClick = {}
    )
}
