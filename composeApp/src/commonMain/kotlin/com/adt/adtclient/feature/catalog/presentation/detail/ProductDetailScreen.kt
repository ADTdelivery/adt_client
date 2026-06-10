package com.adt.adtclient.feature.catalog.presentation.detail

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.border
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.theme.Brand100
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralBlack
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray700
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.WarningDark
import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.whatsapp
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import com.adt.adtclient.domain.model.catalog.BuyCta
import com.adt.adtclient.domain.model.catalog.Category
import com.adt.adtclient.domain.model.catalog.ProductDetail
import com.adt.adtclient.domain.model.catalog.ProductImage
import com.adt.adtclient.domain.model.catalog.VehicleModel
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource

@Composable
fun ProductDetailScreen(
    viewModel: ProductDetailViewModel,
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.navigateToLogin.collectLatest { onNavigateToLogin() }
    }

    ProductDetailContent(
        uiState = uiState,
        onBack = onBack,
        onRetry = viewModel::retry
    )
}

@Composable
fun ProductDetailContent(
    uiState: UiState<ProductDetail>,
    onBack: () -> Unit,
    onRetry: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(NeutralWhite)) {
        DetailTopBar(onBack = onBack)

        when (val state = uiState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Brand700)
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (state.code == "PRODUCT_NOT_FOUND") "🔍" else "⚠️",
                            fontSize = 56.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = state.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = NeutralGray700
                        )
                        if (state.isRetryable) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = onRetry,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Brand700)
                            ) {
                                Text(
                                    text = "Reintentar",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onBack,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = NeutralGray200)
                        ) {
                            Text(
                                text = "Volver",
                                color = NeutralGray900,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            is UiState.Success -> {
                ProductDetailBody(product = state.data)
            }

            is UiState.Idle -> {}
        }
    }
}

@Composable
private fun DetailTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()

            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(NeutralWhite.copy(alpha = 0.15f))
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "←", color = NeutralBlack, fontSize = 20.sp)
        }
        Text(
            text = "Detalle del producto",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = NeutralBlack,
            modifier = Modifier
                .padding(start = 12.dp)
                .weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProductDetailBody(product: ProductDetail) {
    val uriHandler = LocalUriHandler.current
    val scrollState = rememberScrollState()

    val images = if (product.images.isNotEmpty()) {
        product.images.sortedByDescending { it.isMain }
    } else if (product.hasImage && !product.imageUrl.isNullOrBlank()) {
        listOf(ProductImage(id = "main", name = product.name, url = product.imageUrl, isMain = true))
    } else {
        emptyList()
    }

    val hasCta = product.buyCta?.enabled == true

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().verticalScroll(scrollState)) {
        ImageGallery(images = images, productName = product.name)

        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = NeutralGray900,
                    modifier = Modifier.weight(1f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                if (!product.badge.isNullOrBlank()) {
                    Spacer(modifier = Modifier.size(8.dp))
                    DetailBadge(text = product.badge)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${product.currency} ${formatDetailPrice(product.price)}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Brand700
            )

            if (!product.shortDescription.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = product.shortDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralGray700
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Divider(color = NeutralGray200)
            Spacer(modifier = Modifier.height(16.dp))

            StockRow(qtyAvailable = product.qtyAvailable, uom = product.uom)

            Spacer(modifier = Modifier.height(16.dp))

            product.category?.let { InfoRow(label = "Categoría", value = it.name) }
            product.vehicleModel?.let {
                InfoRow(label = "Modelo", value = "${it.brand} ${it.name}")
            }
            InfoRow(label = "SKU", value = product.sku)

            if (!product.saleDescription.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                SectionTitle("Descripción de venta")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = product.saleDescription,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralGray700
                )
            }

            if (!product.description.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                SectionTitle("Descripción completa")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeutralGray700
                )
            }

            // Extra space so content is not hidden behind the sticky CTA or nav bar
            Spacer(modifier = Modifier.height(if (hasCta) 96.dp else 24.dp))
        }
        } // end scrollable Column

        if (hasCta) {
            BuyCtaButton(
                buyCta = product.buyCta!!,
                modifier = Modifier.align(Alignment.BottomCenter),
                onTap = { url ->
                    try { uriHandler.openUri(url) } catch (_: Exception) {}
                }
            )
        }
    } // end Box
}

@Composable
private fun ImageGallery(images: List<ProductImage>, productName: String) {
    if (images.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(NeutralGray100),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "📦", fontSize = 72.sp)
        }
        return
    }

    var selectedIndex by remember { mutableIntStateOf(0) }
    val selectedImage = images[selectedIndex]

    Column(modifier = Modifier.fillMaxWidth().background(NeutralGray100)) {
        // Main image
        AsyncImage(
            model = selectedImage.url,
            contentDescription = selectedImage.name.ifBlank { productName },
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp),
            contentScale = ContentScale.Fit
        )

        // Thumbnail strip — only shown when there are multiple images
        if (images.size > 1) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(images) { index, image ->
                    ThumbnailItem(
                        imageUrl = image.url,
                        name = image.name.ifBlank { productName },
                        isSelected = index == selectedIndex,
                        onClick = { selectedIndex = index }
                    )
                }
            }
        }
    }
}

@Composable
private fun ThumbnailItem(
    imageUrl: String,
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(
                width = 2.dp,
                color = if (isSelected) Brand700 else NeutralGray200,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
    ) {
        AsyncImage(
            model = imageUrl,
            contentDescription = name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
private fun StockRow(qtyAvailable: Double, uom: String?) {
    val available = qtyAvailable > 0
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (available) Brand100 else NeutralGray200)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Stock disponible",
            style = MaterialTheme.typography.bodyMedium,
            color = NeutralGray700
        )
        val qtyText = buildString {
            val units = qtyAvailable.toLong()
            append(if (units == qtyAvailable.toLong()) units.toString() else qtyAvailable.toString())
            if (!uom.isNullOrBlank()) append(" $uom")
        }
        Text(
            text = qtyText,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (available) SuccessDark else NeutralGray500
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = NeutralGray500
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = NeutralGray900
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = NeutralGray900
    )
}

@Composable
private fun DetailBadge(text: String) {
    val (bg, fg) = when (text.lowercase()) {
        "oferta", "descuento" -> WarningDark to NeutralWhite
        "nuevo" -> SuccessDark to NeutralWhite
        else -> Brand700 to NeutralWhite
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

@Composable
private fun BuyCtaButton(
    buyCta: BuyCta,
    modifier: Modifier = Modifier,
    onTap: (String) -> Unit
) {
    val resolvedUrl = buildWhatsAppUrl(buyCta)
    val bgColor = parseHexColor(buyCta.buttonColor)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(NeutralWhite)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Button(
            onClick = { resolvedUrl?.let { onTap(it) } },
            enabled = resolvedUrl != null,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = bgColor,
                contentColor = Color.White,
                disabledContainerColor = bgColor.copy(alpha = 0.5f),
                disabledContentColor = Color.White.copy(alpha = 0.5f)
            )
        ) {
            Image(
                painter = painterResource(Res.drawable.whatsapp),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = buyCta.buttonText,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}

private fun buildWhatsAppUrl(cta: BuyCta): String? = when {
    !cta.whatsappUrl.isNullOrBlank() -> cta.whatsappUrl
    !cta.phone.isNullOrBlank() -> {
        val clean = cta.phone.replace("+", "").replace(" ", "").replace("-", "")
        "https://wa.me/$clean"
    }
    else -> null
}

private fun parseHexColor(hex: String): Color {
    val cleaned = hex.trim().removePrefix("#")
    return try {
        val r = cleaned.substring(0, 2).toInt(16) / 255f
        val g = cleaned.substring(2, 4).toInt(16) / 255f
        val b = cleaned.substring(4, 6).toInt(16) / 255f
        Color(red = r, green = g, blue = b)
    } catch (_: Exception) {
        Brand700
    }
}

private fun formatDetailPrice(price: Double): String {
    val intPart = price.toLong()
    val decPart = ((price - intPart) * 100).toLong()
    return if (decPart == 0L) "$intPart.00" else "$intPart.${decPart.toString().padStart(2, '0')}"
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
private fun PreviewProductDetailSuccess() {
    val product = ProductDetail(
        id = 15,
        name = "Casco Certificado",
        sku = "CAS-001",
        barcode = "7751234567890",
        price = 199.90,
        currency = "S/",
        shortDescription = "Casco integral color negro",
        badge = "Oferta",
        imageUrl = null,
        hasImage = false,
        category = Category(8, "Accesorios"),
        vehicleModel = VehicleModel(3, "Ntorq 125", "TVS"),
        saleDescription = "Ideal para uso urbano",
        description = "Casco integral con visor y certificación.",
        mobilePublished = true,
        sequence = 10,
        canSell = true,
        qtyAvailable = 8.0,
        uom = "Unidades",
        images = listOf(
            ProductImage(id = "main-15", name = "Casco Certificado", url = "", isMain = true),
            ProductImage(id = "4", name = "Vista lateral", url = "", isMain = false)
        ),
        buyCta = BuyCta(
            enabled = true,
            phone = "51999999999",
            buttonText = "Comprar por WhatsApp",
            buttonColor = "#25D366",
            buttonIcon = "whatsapp",
            whatsappUrl = null
        )
    )
    MaterialTheme {
        ProductDetailContent(
            uiState = UiState.Success(product),
            onBack = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewProductDetailLoading() {
    MaterialTheme {
        ProductDetailContent(
            uiState = UiState.Loading,
            onBack = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewProductDetailNotFound() {
    MaterialTheme {
        ProductDetailContent(
            uiState = UiState.Error(code = "PRODUCT_NOT_FOUND", message = "Producto no encontrado.", isRetryable = false),
            onBack = {},
            onRetry = {}
        )
    }
}
