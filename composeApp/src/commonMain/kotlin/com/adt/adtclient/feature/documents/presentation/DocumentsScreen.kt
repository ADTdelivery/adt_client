package com.adt.adtclient.feature.documents.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.down_arrow
import adtclient.composeapp.generated.resources.download
import adtclient.composeapp.generated.resources.icon_document
import adtclient.composeapp.generated.resources.icon_photo
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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

@Composable
fun DocumentsScreen(
    viewModel: DocumentsViewModel,
    platformActions: PlatformActions,
    onNavigateToLogin: () -> Unit,
    customerName: String,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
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

                    uriHandler.openUri(url.replace("localhost","192.168.100.47"))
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
        onNavigateToProfile = onNavigateToProfile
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
                Column(modifier = Modifier.fillMaxSize().background(NeutralWhite)) {
                    // Header over the documents
                    AppHeader(
                        customerName = customerName,
                        onNotificationsClick = onNavigateToNotifications,
                        onProfileClick = onNavigateToProfile,
                        isDark = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Documentos del vehiculo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Brand800,
                        modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp)
                    )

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
            doc.url.replace("localhost","192.168.100.47")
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
        Column (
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
                        border = BorderStroke(1.dp, Color.Transparent), // 👈 your custom border color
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
        onNavigateToProfile = {}
    )
}
