package com.adt.adtclient.feature.preventivemaintenance.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.adt.adtclient.core.platform.MaintLog
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.components.EmptyStateView
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.MototaxiTheme
import com.adt.adtclient.core.ui.theme.NeutralBlack
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray700
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.SuccessLight
import com.adt.adtclient.core.ui.theme.WarningDark
import com.adt.adtclient.core.ui.theme.WhatsAppGreen
import com.adt.adtclient.domain.model.MaintenanceCampanaEstado
import com.adt.adtclient.domain.model.PendingMaintenanceItem
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PreventiveMaintenanceScreen(
    viewModel: PreventiveMaintenanceViewModel,
    highlightReglaId: Int?,
    onNavigateToLogin: () -> Unit,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val origenes by viewModel.origenes.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmittingAtencion.collectAsStateWithLifecycle()

    var selectedItem by remember { mutableStateOf<PendingMaintenanceItem?>(null) }
    var attentionError by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.navigateToLogin.collectLatest { onNavigateToLogin() }
    }

    // Auto-close once there's nothing left to show in the pager. Gated on
    // successMessage == null so it never yanks the screen away while the
    // "Listo" dialog from a just-confirmed "Ya lo hice" is still on screen.
    LaunchedEffect(uiState, successMessage) {
        val state = uiState
        if (state is UiState.Success && state.data.isEmpty() && successMessage == null) {
            MaintLog.d("Screen", "No hay mantenimientos pendientes, cerrando pantalla")
            onBack()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.attentionEvents.collectLatest { event ->
            when (event) {
                is AttentionUiEvent.Success -> {
                    MaintLog.d("Screen", "attentionEvents: Success reglaId=${event.reglaId}, closing sheet")
                    selectedItem = null
                    attentionError = null
                    successMessage = "El mantenimiento se registró correctamente."
                }
                is AttentionUiEvent.Error -> {
                    MaintLog.d("Screen", "attentionEvents: Error message=${event.message}, keeping sheet open")
                    attentionError = event.message
                }
            }
        }
    }

    PreventiveMaintenanceContent(
        uiState = uiState,
        highlightReglaId = highlightReglaId,
        onBack = onBack,
        onRetry = { viewModel.loadPendientes() },
        onMarkDone = { item ->
            MaintLog.d("Screen", "\"Ya lo hice\" tapped for reglaId=${item.reglaId} (${item.reglaNombre})")
            attentionError = null
            selectedItem = item
            viewModel.loadOrigenes()
        }
    )

    val itemForSheet = selectedItem
    if (itemForSheet != null) {
        AttentionBottomSheet(
            item = itemForSheet,
            origenes = origenes,
            isSubmitting = isSubmitting,
            errorMessage = attentionError,
            onDismiss = { if (!isSubmitting) { selectedItem = null; attentionError = null } },
            onConfirm = { origenId, observaciones, kmAtencion ->
                viewModel.registerAtencion(
                    reglaId = itemForSheet.reglaId,
                    origenId = origenId,
                    observaciones = observaciones,
                    kmAtencion = kmAtencion
                )
            }
        )
    }

    successMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { successMessage = null },
            confirmButton = {
                TextButton(onClick = { successMessage = null }) { Text("Aceptar") }
            },
            title = { Text("Listo") },
            text = { Text(message) }
        )
    }
}

@Composable
private fun PreventiveMaintenanceContent(
    uiState: UiState<List<PendingMaintenanceItem>>,
    highlightReglaId: Int?,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onMarkDone: (PendingMaintenanceItem) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(NeutralWhite)) {
        TopBar(onBack = onBack)

        when (val state = uiState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Brand700)
                }
            }

            is UiState.Error -> {
                ErrorFullScreen(
                    title = "Error al cargar",
                    message = state.message,
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize()
                )
            }

            is UiState.Success -> {
                if (state.data.isEmpty()) {
                    EmptyStateView(
                        icon = "🔧",
                        title = "Sin mantenimientos pendientes",
                        subtitle = "Tu vehículo está al día con el mantenimiento preventivo.",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    MaintenancePager(
                        items = state.data,
                        highlightReglaId = highlightReglaId,
                        onMarkDone = onMarkDone
                    )
                }
            }

            is UiState.Idle -> {}
        }
    }
}

@Composable
private fun TopBar(onBack: () -> Unit) {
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
                .background(NeutralGray200)
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "←", color = NeutralBlack, fontSize = 20.sp)
        }
        Text(
            text = "Mantenimientos pendientes",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = NeutralBlack,
            modifier = Modifier.padding(start = 12.dp).weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Pager: one page per pending maintenance, with dots at the bottom
// ─────────────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MaintenancePager(
    items: List<PendingMaintenanceItem>,
    highlightReglaId: Int?,
    onMarkDone: (PendingMaintenanceItem) -> Unit
) {
    val initialPage = remember(items, highlightReglaId) {
        highlightReglaId
            ?.let { id -> items.indexOfFirst { it.reglaId == id } }
            ?.takeIf { it >= 0 } ?: 0
    }
    val pagerState = rememberPagerState(initialPage = initialPage) { items.size }
    val currentItem = items[pagerState.currentPage]
    val uriHandler = LocalUriHandler.current
    val hasWsp = !currentItem.ofertaWspLink.isNullOrBlank()

    Column(modifier = Modifier.fillMaxSize()) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) { page ->
            MaintenanceDetailPage(item = items[page])
        }

        // Fixed footer: buttons for whichever page is currently visible, then
        // the dots below them. navigationBarsPadding() keeps it clear of the
        // system nav bar/gesture handle now that the activity draws edge-to-edge.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(NeutralWhite)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            if (hasWsp) {
                OutlinedButton(
                    onClick = {
                        try { uriHandler.openUri(currentItem.ofertaWspLink!!) } catch (_: Exception) {}
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = WhatsAppGreen)
                ) {
                    Text(text = "Ver oferta por WhatsApp", style = MaterialTheme.typography.labelMedium)
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Button(
                onClick = { onMarkDone(currentItem) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Brand700)
            ) {
                Text(text = "Ya lo hice", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(12.dp))

            DotsIndicator(
                pageCount = items.size,
                currentPage = pagerState.currentPage,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DotsIndicator(pageCount: Int, currentPage: Int, modifier: Modifier = Modifier) {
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
                    .height(7.dp)
                    .width(if (selected) 20.dp else 7.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) Brand700 else NeutralGray300)
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// One page: full-bleed hero image on top, details below (buttons live in the
// fixed footer outside the pager — see MaintenancePager)
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun MaintenanceDetailPage(item: PendingMaintenanceItem) {
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.42f)
        ) {
            if (item.ofertaImagenesUrls.isNotEmpty()) {
                HeroImage(imageUrls = item.ofertaImagenesUrls, modifier = Modifier.fillMaxSize())
            } else {
                Box(
                    modifier = Modifier.fillMaxSize().background(NeutralGray200),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "🔧", fontSize = 64.sp)
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = item.reglaNombre,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Brand900,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                EstadoBadge(estado = item.estado)
            }

            if (item.esOferta && (item.ofertaPrecio ?: 0.0) > 0.0) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = formatPrice(item.ofertaPrecio!!, item.ofertaMoneda),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Brand700
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                item.umbralKm?.let { InfoChip(label = "Umbral", value = "${formatKm(it)} km") }
                item.fechaDisparo?.let { InfoChip(label = "Detectado", value = formatFecha(it)) }
                if (item.esOferta) {
                    item.ofertaDiasDuracion?.let { InfoChip(label = "Vigencia", value = "$it días") }
                }
            }

            if (item.esOferta && (!item.ofertaTitulo.isNullOrBlank() || !item.ofertaDescripcion.isNullOrBlank())) {
                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = NeutralGray200)
                Spacer(modifier = Modifier.height(16.dp))
                item.ofertaTitulo?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = WarningDark
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                item.ofertaDescripcion?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NeutralGray700
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoChip(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = NeutralGray500)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = NeutralGray900
        )
    }
}

@Composable
private fun HeroImage(imageUrls: List<String>, modifier: Modifier = Modifier) {
    var selectedIndex by remember(imageUrls) { mutableStateOf(0) }
    val selectedUrl = imageUrls.getOrNull(selectedIndex) ?: imageUrls.first()

    Box(modifier = modifier) {
        AsyncImage(
            model = selectedUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize().background(NeutralGray200),
            contentScale = ContentScale.Crop
        )

        if (imageUrls.size > 1) {
            LazyRow(
                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(imageUrls) { index, url ->
                    AsyncImage(
                        model = url,
                        contentDescription = null,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NeutralGray200)
                            .border(
                                width = if (index == selectedIndex) 2.dp else 0.dp,
                                color = NeutralWhite,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedIndex = index },
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}

@Composable
private fun EstadoBadge(estado: MaintenanceCampanaEstado) {
    val (bg, fg, text) = if (estado == MaintenanceCampanaEstado.CAMPANA_ACTIVA) {
        Triple(SuccessLight, SuccessDark, "Activa")
    } else {
        Triple(NeutralGray200, NeutralGray700, "Finalizada")
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = fg)
    }
}

private fun formatKm(km: Double): String {
    val units = km.toLong()
    return if (units.toDouble() == km) units.toString() else km.toString()
}

private fun formatPrice(precio: Double, moneda: String?): String {
    val intPart = precio.toLong()
    val decPart = ((precio - intPart) * 100).toLong().let { if (it < 0) -it else it }
    val amount = if (decPart == 0L) "$intPart.00" else "$intPart.${decPart.toString().padStart(2, '0')}"
    return if (!moneda.isNullOrBlank()) "$moneda $amount" else amount
}

/** "2026-07-20T04:00:00" → "20 jul 2026" */
private fun formatFecha(iso: String): String {
    if (iso.length < 10) return iso
    val months = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
    return try {
        val year = iso.substring(0, 4)
        val day = iso.substring(8, 10).trimStart('0')
        val monthIdx = iso.substring(5, 7).toInt() - 1
        "$day ${months.getOrElse(monthIdx) { "???" }} $year"
    } catch (_: Exception) {
        iso.take(10)
    }
}

// ─── Previews ─────────────────────────────────────────────────────────────────

private val previewItems = listOf(
    PendingMaintenanceItem(
        vehicleRuleStateId = 12, vehicleId = 7, placa = "9300AD", reglaId = 3,
        reglaNombre = "Cambio de aceite", umbralOrden = 2, umbralKm = 1000.0,
        fechaDisparo = "2026-07-20T04:00:00", estado = MaintenanceCampanaEstado.CAMPANA_ACTIVA,
        campanaId = 42, esOferta = true, ofertaTitulo = "Descuento 20% en cambio de aceite",
        ofertaDescripcion = "Válido presentando esta notificación en tienda.",
        ofertaPrecio = 45.0, ofertaMoneda = "PEN", ofertaDiasDuracion = 5,
        ofertaWspLink = "https://wa.me/51999111222",
        ofertaImagenesUrls = listOf(
            "https://picsum.photos/seed/aceite1/400/300",
            "https://picsum.photos/seed/aceite2/400/300"
        )
    ),
    PendingMaintenanceItem(
        vehicleRuleStateId = 15, vehicleId = 7, placa = "9300AD", reglaId = 4,
        reglaNombre = "Cambio de frenos", umbralOrden = 1, umbralKm = 1000.0,
        fechaDisparo = "2026-07-10T04:00:00", estado = MaintenanceCampanaEstado.CAMPANA_FINALIZADA,
        campanaId = null, esOferta = false, ofertaTitulo = null, ofertaWspLink = null
    )
)

@Preview(showBackground = true)
@Composable
private fun PreviewMaintenanceListSuccess() {
    MototaxiTheme {
        PreventiveMaintenanceContent(
            uiState = UiState.Success(previewItems),
            highlightReglaId = 3,
            onBack = {},
            onRetry = {},
            onMarkDone = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewMaintenanceListEmpty() {
    MototaxiTheme {
        PreventiveMaintenanceContent(
            uiState = UiState.Success(emptyList()),
            highlightReglaId = null,
            onBack = {},
            onRetry = {},
            onMarkDone = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PreviewMaintenanceListLoading() {
    MototaxiTheme {
        PreventiveMaintenanceContent(
            uiState = UiState.Loading,
            highlightReglaId = null,
            onBack = {},
            onRetry = {},
            onMarkDone = {}
        )
    }
}
