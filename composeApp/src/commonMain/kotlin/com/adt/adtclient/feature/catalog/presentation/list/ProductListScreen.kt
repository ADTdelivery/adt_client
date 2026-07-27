package com.adt.adtclient.feature.catalog.presentation.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.adt.adtclient.core.ui.components.AppHeader
import com.adt.adtclient.core.ui.components.EmptyStateView
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.theme.Brand100
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray700
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.WarningDark
import com.adt.adtclient.core.ui.theme.WhatsAppGreen
import com.adt.adtclient.domain.model.PendingMaintenanceItem
import com.adt.adtclient.domain.model.catalog.Product
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ProductListScreen(
    viewModel: ProductListViewModel,
    customerName: String,
    onNavigateToLogin: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    unreadCount: Int = 0,
    pendingMaintenanceItems: List<PendingMaintenanceItem> = emptyList()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.navigateToLogin.collectLatest { onNavigateToLogin() }
    }

    LaunchedEffect(Unit) {
        viewModel.retry()
    }

    ProductListContent(
        uiState = uiState,
        customerName = customerName,
        onNavigateToNotifications = onNavigateToNotifications,
        onNavigateToProfile = onNavigateToProfile,
        onNavigateToDetail = onNavigateToDetail,
        onQueryChange = viewModel::onQueryChange,
        onLoadNextPage = viewModel::loadNextPage,
        onRetry = viewModel::retry,
        onRefresh = viewModel::onPullRefresh,
        unreadCount = unreadCount,
        pendingMaintenanceItems = pendingMaintenanceItems
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListContent(
    uiState: ProductListUiState,
    customerName: String,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToDetail: (Int) -> Unit,
    onQueryChange: (String) -> Unit,
    onLoadNextPage: () -> Unit,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    unreadCount: Int = 0,
    pendingMaintenanceItems: List<PendingMaintenanceItem> = emptyList()
) {
    val pullState = rememberPullToRefreshState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NeutralGray100)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            AppHeader(
                customerName = customerName,
                onNotificationsClick = onNavigateToNotifications,
                onProfileClick = onNavigateToProfile,
                unreadCount = unreadCount,
                isDark = true
            )
        }

        SearchBar(
            query = uiState.query,
            onQueryChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .background(NeutralWhite)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (pendingMaintenanceItems.isNotEmpty()) {
            MaintenanceBanner(
                items = pendingMaintenanceItems,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NeutralWhite)
                    .padding(bottom = 12.dp)
            )
        }

        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            state = pullState,
            modifier = Modifier.fillMaxSize(),
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullState,
                    isRefreshing = uiState.isRefreshing,
                    color = Brand700,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        ) {
            when {
                uiState.loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Brand700)
                    }
                }

                uiState.error != null && uiState.items.isEmpty() -> {
                    ErrorFullScreen(
                        title = "Error al cargar",
                        message = uiState.error,
                        onRetry = onRetry,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                uiState.items.isEmpty() -> {
                    EmptyStateView(
                        icon = "🛍️",
                        title = "Sin productos",
                        subtitle = "No encontramos productos para tu búsqueda.",
                        modifier = Modifier.fillMaxSize()
                    )
                }

                else -> {
                    ProductGrid(
                        items = uiState.items,
                        isLoadingMore = uiState.isLoadingMore,
                        onItemClick = onNavigateToDetail,
                        onLoadNextPage = onLoadNextPage
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = {
            Text(
                text = "Buscar productos...",
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralGray500
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboardController?.hide() }),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Brand700,
            unfocusedBorderColor = NeutralGray200
        ),
        modifier = modifier.height(52.dp)
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// MaintenanceBanner — horizontal strip of pending preventive-maintenance
// campaigns, shown above the product grid. Tapping a card opens WhatsApp
// directly via oferta_wsp_link, same redirect used inside the full screen.
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun MaintenanceBanner(
    items: List<PendingMaintenanceItem>,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items, key = { it.vehicleRuleStateId }) { item ->
            MaintenanceBannerCard(
                item = item,
                onClick = {
                    item.ofertaWspLink?.takeIf { it.isNotBlank() }?.let {
                        try { uriHandler.openUri(it) } catch (_: Exception) {}
                    }
                }
            )
        }
    }
}

@Composable
private fun MaintenanceBannerCard(
    item: PendingMaintenanceItem,
    onClick: () -> Unit
) {
    val hasWsp = !item.ofertaWspLink.isNullOrBlank()

    Card(
        modifier = Modifier
            .width(220.dp)
            .clickable(enabled = hasWsp, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = NeutralWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(NeutralGray100)
            ) {
                val imageUrl = item.ofertaImagenesUrls.firstOrNull()
                if (imageUrl != null) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = item.reglaNombre,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "🔧", fontSize = 32.sp)
                    }
                }

                ProductBadge(
                    text = if (item.esOferta) "Oferta" else "Pendiente",
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                )
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = item.ofertaTitulo?.takeIf { it.isNotBlank() } ?: item.reglaNombre,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NeutralGray900,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = item.reglaNombre,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeutralGray500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (hasWsp) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Escribir por WhatsApp",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = WhatsAppGreen
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductGrid(
    items: List<Product>,
    isLoadingMore: Boolean,
    onItemClick: (Int) -> Unit,
    onLoadNextPage: () -> Unit
) {
    val gridState = rememberLazyGridState()

    val isNearEnd by remember {
        derivedStateOf {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = gridState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 4
        }
    }

    LaunchedEffect(isNearEnd) {
        if (isNearEnd) onLoadNextPage()
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items, key = { it.id }) { product ->
            ProductCard(product = product, onClick = { onItemClick(product.id) })
        }

        if (isLoadingMore) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Brand700)
                }
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: Product,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = NeutralWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(NeutralGray100)
            ) {
                if (product.hasImage && !product.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = product.imageUrl,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "📦", fontSize = 40.sp)
                    }
                }

                if (!product.badge.isNullOrBlank()) {
                    ProductBadge(
                        text = product.badge,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NeutralGray900,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${product.currency} ${formatPrice(product.price)}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Brand700
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = product.sku,
                    style = MaterialTheme.typography.labelSmall,
                    color = NeutralGray500
                )
                product.category?.let { cat ->
                    Text(
                        text = cat.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = NeutralGray700,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductBadge(text: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when (text.lowercase()) {
        "oferta", "descuento" -> WarningDark to NeutralWhite
        "nuevo" -> SuccessDark to NeutralWhite
        else -> Brand700 to NeutralWhite
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            fontSize = 10.sp
        )
    }
}

private fun formatPrice(price: Double): String {
    val intPart = price.toLong()
    val decPart = ((price - intPart) * 100).toLong()
    return if (decPart == 0L) "$intPart.00" else "$intPart.${decPart.toString().padStart(2, '0')}"
}

// ─── Previews ─────────────────────────────────────────────────────────────────

@Preview(showBackground = true)
@Composable
private fun PreviewProductListSuccess() {
    val sampleProducts = listOf(
        Product(
            id = 1, name = "Casco Certificado", sku = "CAS-001", barcode = null,
            price = 199.90, currency = "S/", shortDescription = "Casco integral color negro",
            badge = "Oferta", imageUrl = null, hasImage = false,
            category = com.adt.adtclient.domain.model.catalog.Category(8, "Accesorios"),
            vehicleModel = null
        ),
        Product(
            id = 2, name = "Guantes de Cuero", sku = "GUA-002", barcode = null,
            price = 85.00, currency = "S/", shortDescription = null,
            badge = "Nuevo", imageUrl = null, hasImage = false,
            category = com.adt.adtclient.domain.model.catalog.Category(8, "Accesorios"),
            vehicleModel = null
        )
    )
    MaterialTheme {
        ProductListContent(
            uiState = ProductListUiState(loading = false, items = sampleProducts),
            customerName = "Juan Pérez",
            onNavigateToNotifications = {},
            onNavigateToProfile = {},
            onNavigateToDetail = {},
            onQueryChange = {},
            onLoadNextPage = {},
            onRetry = {},
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewProductListLoading() {
    MaterialTheme {
        ProductListContent(
            uiState = ProductListUiState(loading = true),
            customerName = "Juan Pérez",
            onNavigateToNotifications = {},
            onNavigateToProfile = {},
            onNavigateToDetail = {},
            onQueryChange = {},
            onLoadNextPage = {},
            onRetry = {},
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewProductListEmpty() {
    MaterialTheme {
        ProductListContent(
            uiState = ProductListUiState(loading = false, items = emptyList()),
            customerName = "Juan Pérez",
            onNavigateToNotifications = {},
            onNavigateToProfile = {},
            onNavigateToDetail = {},
            onQueryChange = {},
            onLoadNextPage = {},
            onRetry = {},
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewProductListError() {
    MaterialTheme {
        ProductListContent(
            uiState = ProductListUiState(loading = false, error = "Sin conexión a internet."),
            customerName = "Juan Pérez",
            onNavigateToNotifications = {},
            onNavigateToProfile = {},
            onNavigateToDetail = {},
            onQueryChange = {},
            onLoadNextPage = {},
            onRetry = {},
            onRefresh = {}
        )
    }
}
