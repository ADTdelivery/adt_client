package com.adt.adtclient.feature.promotions.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.Brand200
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleDark900
import com.adt.adtclient.core.ui.theme.WhatsAppGreen
import com.adt.adtclient.domain.model.LinkType
import com.adt.adtclient.domain.model.Promotion
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource
import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.whatsapp

@Composable
fun PromotionsScreen(
    viewModel: PromotionsViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateDeepLink: (String) -> Unit = {},
    customerName: String,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    unreadCount: Int = 0
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(Unit) {
        viewModel.loadPromotions()
    }

    LaunchedEffect(Unit) {
        viewModel.navigateToLogin.collectLatest { onNavigateToLogin() }
    }

    LaunchedEffect(Unit) {
        viewModel.navigateDeepLink.collectLatest { deepLink ->
            onNavigateDeepLink(deepLink)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.openWebView.collectLatest { url ->
            uriHandler.openUri(url)
        }
    }

    PromotionsContent(
        uiState = uiState,
        onRetry = { viewModel.loadPromotions() },
        onCtaClicked = { viewModel.onPromotionCtaClicked(it) },
        customerName = customerName,
        onNavigateToNotifications = onNavigateToNotifications,
        onNavigateToProfile = onNavigateToProfile,
        unreadCount = unreadCount
    )
}

@Composable
fun PromotionsContent(
    uiState: UiState<List<Promotion>>,
    onRetry: () -> Unit,
    onCtaClicked: (Promotion) -> Unit,
    customerName: String,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    unreadCount: Int = 0
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when (val state = uiState) {
            is UiState.Loading -> LoadingOverlay(isVisible = true, message = "CARGANDO PROMOCIONES")
            is UiState.Error -> ErrorFullScreen(
                title = "Error",
                message = state.message,
                onRetry = onRetry
            )
            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    PromotionsEmptyState()
                } else {
                    PromotionsPager(
                        promotions = state.data,
                        onCtaClicked = onCtaClicked,
                        customerName = customerName,
                        onNavigateToNotifications = onNavigateToNotifications,
                        onNavigateToProfile = onNavigateToProfile,
                        unreadCount = unreadCount
                    )
                }
            }
            is UiState.Idle -> {}
        }
    }
}

@Composable
private fun PromotionsPager(
    promotions: List<Promotion>,
    onCtaClicked: (Promotion) -> Unit,
    customerName: String,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    unreadCount: Int = 0
) {
    val pagerState = rememberPagerState(pageCount = { promotions.size })

    Box(modifier = Modifier.fillMaxSize()) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val promo = promotions[page]
            PromotionFullPage(
                promotion = promo,
                onCtaClicked = { onCtaClicked(promo) },
                customerName = customerName,
                onNavigateToNotifications = onNavigateToNotifications,
                onNavigateToProfile = onNavigateToProfile,
                unreadCount = unreadCount
            )
        }

        // Page indicator (right side, centered vertically)
        if (promotions.size > 1) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {



                repeat(promotions.size) { index ->
                    Box(
                        modifier = Modifier
                            .size(if (index == pagerState.currentPage) 10.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (index == pagerState.currentPage) Color.White
                                else Color.White.copy(alpha = 0.4f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun PromotionFullPage(
    promotion: Promotion,
    onCtaClicked: () -> Unit,
    customerName: String,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    unreadCount: Int = 0
) {
    Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(0.9f)) {
        // Full-screen image
        AsyncImage(
            model = promotion.imageUrl,
            contentDescription = promotion.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.FillBounds
        )

        // AppHeader superpuesto sobre la imagen
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
//                .background(Color.Black.copy(alpha = 0.35f))
        ) {
            com.adt.adtclient.core.ui.components.AppHeader(
                customerName = customerName,
                onNotificationsClick = onNavigateToNotifications,
                onProfileClick = onNavigateToProfile,
                unreadCount = unreadCount
            )
        }

        // Bottom gradient overlay (transparent → white)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.7f),
                            Color.Black.copy(alpha = 0.95f),
                            Color.Black
                        )
                    )
                )
        )

        // Bottom content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 32.dp)
        ) {
            Text(
                text = promotion.title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = Brand200
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = promotion.body,
                style = MaterialTheme.typography.bodyLarge,
                color = NeutralWhite,
                maxLines = 4
            )

            if (promotion.linkType != LinkType.NONE) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onCtaClicked,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (promotion.linkType == LinkType.WHATSAPP) WhatsAppGreen else PurpleDark900,
                        contentColor = Color.White
                    )
                ) {
                    if (promotion.linkType == LinkType.WHATSAPP) {
                        Image(
                            painter = painterResource(Res.drawable.whatsapp),
                            contentDescription = "WhatsApp",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = when (promotion.linkType) {
                            LinkType.DEEP_LINK -> "Ver más"
                            LinkType.EXTERNAL -> "Ir al sitio"
                            LinkType.NONE -> ""
                            LinkType.WHATSAPP -> "Contactar"
                        },
                        modifier = Modifier.padding(vertical = 4.dp),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PromotionsEmptyState() {
    Box(
        modifier = Modifier.fillMaxSize().background(NeutralWhite),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🏷️", style = MaterialTheme.typography.displayMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Sin promociones disponibles",
                style = MaterialTheme.typography.bodyMedium,
                color = Brand200,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview
@Composable
private fun PreviewPromotionsScreen() {
    val samplePromotions = listOf(
        Promotion(
            id = "1",
            title = "Promoción Especial",
            body = "Obtén un descuento del 20% en tu próxima cuota si pagas antes del vencimiento. Obtén un descuento del 20% en tu próxima cuota si pagas antes del vencimiento. Obtén un descuento del 20% en tu próxima cuota si pagas antes del vencimiento.Obtén un descuento del 20% en tu próxima cuota si pagas antes del vencimiento.",
            imageUrl = "",
            deepLink = null,
            externalUrl = "https://example.com",
            linkType = LinkType.EXTERNAL,
            activeFrom = "2026-01-01",
            activeTo = "2026-12-31",
            priority = 1
        ),
        Promotion(
            id = "2",
            title = "Refiere y Gana",
            body = "Invita a un amigo y ambos reciben beneficios exclusivos en sus préstamos.",
            imageUrl = "",
            deepLink = "app://promo/2",
            externalUrl = null,
            linkType = LinkType.DEEP_LINK,
            activeFrom = "2026-01-01",
            activeTo = "2026-12-31",
            priority = 2
        ),
        Promotion(
            id = "3",
            title = "Información Importante",
            body = "Recuerda mantener tus datos actualizados para recibir las mejores ofertas.",
            imageUrl = "",
            deepLink = null,
            externalUrl = null,
            linkType = LinkType.NONE,
            activeFrom = "2026-01-01",
            activeTo = "2026-12-31",
            priority = 3
        )
    )
    MaterialTheme {
        PromotionsContent(
            uiState = UiState.Success(samplePromotions),
            onRetry = {},
            onCtaClicked = {},
            customerName = "Juan Pérez",
            onNavigateToNotifications = {},
            onNavigateToProfile = {}
        )
    }
}

@Preview
@Composable
private fun PreviewPromotionsEmpty() {
    MaterialTheme {
        PromotionsContent(
            uiState = UiState.Success(emptyList()),
            onRetry = {},
            onCtaClicked = {},
            customerName = "Juan Pérez",
            onNavigateToNotifications = {},
            onNavigateToProfile = {}
        )
    }
}
