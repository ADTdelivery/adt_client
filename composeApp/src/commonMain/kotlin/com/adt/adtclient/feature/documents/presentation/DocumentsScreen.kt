package com.adt.adtclient.feature.documents.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.document_vehicle
import adtclient.composeapp.generated.resources.down_arrow
import adtclient.composeapp.generated.resources.download
import adtclient.composeapp.generated.resources.folder
import adtclient.composeapp.generated.resources.icon_document
import adtclient.composeapp.generated.resources.icon_photo
import adtclient.composeapp.generated.resources.left_arrow
import adtclient.composeapp.generated.resources.location
import adtclient.composeapp.generated.resources.settings
import adtclient.composeapp.generated.resources.transport
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.LoadingOverlay
import com.adt.adtclient.core.ui.theme.Brand200
import com.adt.adtclient.core.ui.theme.Brand800
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.domain.model.Document
import com.adt.adtclient.domain.model.DocumentType
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.layout.ContentScale
import com.adt.adtclient.core.ui.components.AppHeader
import com.adt.adtclient.core.ui.theme.NeutralBlack
import com.adt.adtclient.core.ui.theme.PurpleDark900
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.PurpleDark
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun DocumentsScreen(
    viewModel: DocumentsViewModel,
    platformActions: PlatformActions,
    onNavigateToLogin: () -> Unit,
    customerName: String,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onBack: () -> Unit,
    unreadCount: Int = 0
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // coroutine scope and uri handler for opening/downloading documents
    val coroutineScope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    // Load documents every time this screen becomes visible
    LaunchedEffect(Unit) {
        viewModel.loadDocuments()
    }

    LaunchedEffect(Unit) {
        viewModel.navigateToLogin.collectLatest { onNavigateToLogin() }
    }

    // Implement open/download actions using ViewModel.getValidUrl()
    DocumentsContent(
        uiState = uiState,
        onRetry = { viewModel.loadDocuments() },
        onOpenDocument = { doc ->
            coroutineScope.launch {
                try {
                    val url = viewModel.getValidUrl(doc)

                    uriHandler.openUri(url)
                } catch (_: Throwable) {
                    // fallback: try original url, otherwise ignore
                    try {
                        uriHandler.openUri(doc.url)
                    } catch (_: Throwable) {
                        // no-op; in real app show snackbar/log
                    }
                }
            }
        },
        onDownload = { doc ->
            coroutineScope.launch {
                try {
                    val url = viewModel.getValidUrl(doc)
                    // Use platform native download
                    platformActions.downloadFile(url, doc.name)
                } catch (_: Throwable) {
                    try {
                        platformActions.downloadFile(doc.url, doc.name)
                    } catch (_: Throwable) {
                        platformActions.showToast("No se pudo descargar el documento")
                    }
                }
            }
        },
        customerName = customerName,
        onNavigateToNotifications = onNavigateToNotifications,
        onNavigateToProfile = onNavigateToProfile,
        onBack = onBack,
        unreadCount = unreadCount
    )
}

@Composable
fun DocumentsContent(
    uiState: UiState<List<Document>>,
    onRetry: () -> Unit,
    onOpenDocument: (Document) -> Unit,
    onDownload: (Document) -> Unit,
    customerName: String,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onBack: () -> Unit,
    unreadCount: Int = 0
) {
    when (val state = uiState) {
        is UiState.Loading -> LoadingOverlay(isVisible = true, message = "CARGANDO DOCUMENTOS")
        is UiState.Error -> ErrorFullScreen(
            title = "Error",
            message = state.message,
            onRetry = onRetry
        )

        is UiState.Success -> {
            if (state.data.isEmpty()) {
                DocumentsEmptyState()
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().background(NeutralWhite).padding(top = 48.dp)
                ) {

                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.left_arrow),
                            contentDescription = "Regresar",
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { onBack() }
                                .padding(4.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Documentos del vehiculo",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Brand800
                        )
                    }

                    DocumentsList(
                        modifier = Modifier.fillMaxSize(),
                        documents = state.data,
                        onOpenDocument = onOpenDocument,
                        onDownload = onDownload
                    )
                }
            }
        }

        is UiState.Idle -> {}
    }
}

@Composable
private fun DocumentsList(
    modifier: Modifier = Modifier,
    documents: List<Document>,
    onOpenDocument: (Document) -> Unit,
    onDownload: (Document) -> Unit,
) {
    LazyColumn(
        modifier = modifier
            .background(NeutralWhite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(documents, key = { it.id }) { doc ->
            DocumentCard(document = doc, onOpenDocument = onOpenDocument, onDownload = onDownload)
        }
    }
}

@Composable
private fun DocumentCard(
    document: Document,
    onOpenDocument: (Document) -> Unit,
    onDownload: (Document) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = NeutralWhite)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Thumbnail placeholder
            Image(
                painter = painterResource(
                    if (document.mimeType.equals("application/pdf", ignoreCase = true))
                        Res.drawable.icon_document
                    else
                        Res.drawable.icon_photo
                ),
                contentDescription = "document thumbnail",
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = document.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Brand800
                )
//                Text(
//                    text = "${document.sizeKb} KB · ${document.mimeType}",
//                    style = MaterialTheme.typography.labelSmall,
//                    color = NeutralGray500
//                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                    OutlinedButton(
                        onClick = { onDownload(document) },
                        shape = RoundedCornerShape(32.dp),
                        border = BorderStroke(
                            1.dp,
                            Color.Transparent
                        ), // 👈 your custom border color
                        modifier = Modifier.height(32.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeutralBlack
                        )
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.download),
                            contentDescription = "download icon",
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Button(
                        onClick = { onOpenDocument(document) },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PurpleDark900
                        ),
                        modifier = Modifier.height(32.dp).fillMaxWidth()
                    ) {
                        Text("Ver", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun DocumentsEmptyState() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "📄", style = MaterialTheme.typography.displayMedium)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Tus documentos aparecerán aquí",
                style = MaterialTheme.typography.bodyMedium,
                color = Brand200,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiVehiculoScreen(
    customerName: String,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onDocumentosClick: () -> Unit,
    onMantenimientoTVSClick: () -> Unit,
    onPapeletasClick: () -> Unit,
    onVehicleTrackingClick: () -> Unit,
    unreadCount: Int = 0,
    // Swipe-refresh: el caller (App.kt) decide qué recargar (hoy: el
    // carrusel de items de Odoo que se muestra como overlay fullscreen al
    // entrar a esta pestaña, ver ContentItemsFullScreenOverlay — no vive
    // embebido en esta pantalla, quedaba mal ahí a criterio del usuario).
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {}
) {
    val Purple = PurpleDark
    val pullState = rememberPullToRefreshState()

    Scaffold(
        containerColor = Color(0xFFF5F4F8),
        topBar = {
            AppHeader(
                customerName = customerName,
                onNotificationsClick = onNotificationsClick,
                onProfileClick = onProfileClick,
                isDark = true,
                unreadCount = unreadCount
            )
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            state = pullState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullState,
                    isRefreshing = isRefreshing,
                    color = Purple,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            // ── Header Card ──────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Purple)
                    .padding(24.dp)
            ) {
                // Moto decorativa difuminada al fondo
//                Text(
//                    text = "🏍",
//                    fontSize = 100.sp,
//                    modifier = Modifier
//                        .align(Alignment.CenterEnd)
//                        .offset(x = 24.dp)
//                        .alpha(0.15f)
//                )
                Image(
                    painter = painterResource(Res.drawable.transport),
                    contentDescription = null,
                    modifier = Modifier
                        .size(120.dp)
                        .align(Alignment.CenterEnd)
                        .offset(x = 54.dp)
                        .alpha(0.15f)
                )
                Column(
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    Text(
                        "Mi Vehículo",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Control total y seguimiento de tu\nmotocicleta TVS.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 20.sp
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Sección label ─────────────────────────────────────────
            Text(
                "ACCIONES PRINCIPALES",
                modifier = Modifier.padding(horizontal = 16.dp),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Gray,
                letterSpacing = 0.08.em
            )

            Spacer(Modifier.height(12.dp))

            // ── Items ─────────────────────────────────────────────────
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // 1. Documentos del Vehículo
                AccionItem(
                    drawable = Res.drawable.document_vehicle,
                    title = "Documentos del Vehículo",
                    subtitle = "SOAT, Tarjeta de Propiedad y más",
                    enabled = true,
                    onClick = onDocumentosClick
                )

                // 2. Registrar Mantenimiento TVS
                AccionItem(
                    drawable = Res.drawable.settings,
                    title = "Registrar Mantenimiento TVS",
                    subtitle = "Historial técnico oficial",
                    enabled = true,
                    onClick = onMantenimientoTVSClick
                )

                // 3. Registrar Papeletas
                AccionItem(
                    drawable = Res.drawable.folder,
                    title = "Registrar Papeletas",
                    subtitle = "Consulta de infracciones y multas",
                    enabled = true,
                    proximamente = false,
                    onClick = onPapeletasClick
                )

                // 4. Ubicación del Vehículo (rastreo GPS en vivo vía Traccar)
                AccionItem(
                    drawable = Res.drawable.location,
                    title = "Ubicación del Vehículo",
                    subtitle = "Rastreo GPS en tiempo real",
                    enabled = true,
                    proximamente = false,
                    onClick = onVehicleTrackingClick
                )

                // 5. Mantenimiento en Taller ADT (pendiente)
//                AccionItem(
//                    iconEmoji = "🧰",
//                    title = "Mantenimiento en Taller ADT",
//                    subtitle = "Servicios autorizados multimarca",
//                    enabled = false,
//                    proximamente = true,
//                    onClick = {}
//                )
            }

            Spacer(Modifier.height(24.dp))
        }
        }
    }
}

@Composable
fun AccionItem(
    drawable: DrawableResource,
    title: String,
    subtitle: String,
    enabled: Boolean,
    proximamente: Boolean = false,
    onClick: () -> Unit
) {
    val Purple = Color(0xFF6D3BD9)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.55f)
            .then(
                if (enabled) Modifier.clickable(onClick = onClick)
                else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(0.5.dp, Color(0xFF111827).copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Icono
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Purple.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(drawable),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Texto
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF111827)
                    )
                    if (proximamente) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Purple.copy(alpha = 0.10f)
                        ) {
                            Text(
                                "PRÓXIMAMENTE",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Purple,
                                letterSpacing = 0.04.em
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    lineHeight = 16.sp
                )
            }

            // Chevron
            Text(
                text = "›",
                fontSize = 20.sp,
                color = if (enabled) Color.Gray else Color.LightGray
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewMiVehiculo() {
    MiVehiculoScreen(
        customerName = "Juan Perez",
        onNotificationsClick = {},
        onProfileClick = {},
        onDocumentosClick = {},
        onMantenimientoTVSClick = {},
        onPapeletasClick = {},
        onVehicleTrackingClick = {}
    )
}

// --- Preview with hoisted state ---
@Preview(showBackground = true)
@Composable
fun PreviewDocumentsContent() {
    // hoisted state for preview
    var uiState by remember { mutableStateOf<UiState<List<Document>>>(UiState.Loading) }

    // sample documents
    val sample = listOf(
        Document(
            id = "d1",
            name = "Contrato de préstamo.pdf",
            type = DocumentType.CONTRACT,
            mimeType = "application/pdf",
            sizeKb = 256,
            url = "https://example.com/doc1.pdf",
            urlExpiresAt = "2026-04-16T17:00:00Z",
            uploadedAt = "2026-01-01T12:00:00Z"
        ),
        Document(
            id = "d2",
            name = "DNI.jpg",
            type = DocumentType.ID,
            mimeType = "image/jpeg",
            sizeKb = 120,
            url = "https://example.com/dni.jpg",
            urlExpiresAt = "2026-04-16T17:00:00Z",
            uploadedAt = "2026-02-01T12:00:00Z"
        )
    )

    // simulate loaded state after a short delay by toggling state when preview composes
    if (uiState is UiState.Loading) {
        // immediately set to success for preview
        uiState = UiState.Success(sample)
    }

    DocumentsContent(
        uiState = uiState,
        onRetry = {},
        onOpenDocument = { /* show toast in real app */ },
        onDownload = { /* show toast in real app */ },
        customerName = "Juan Pérez",
        onNavigateToNotifications = {},
        onNavigateToProfile = {},
        onBack = {}
    )
}
