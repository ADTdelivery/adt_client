package com.adt.adtclient.feature.vehiclehome.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.download
import adtclient.composeapp.generated.resources.icon_document
import adtclient.composeapp.generated.resources.icon_photo
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.UiState
import com.adt.adtclient.core.ui.components.AppHeader
import com.adt.adtclient.core.ui.components.ErrorFullScreen
import com.adt.adtclient.core.ui.components.ShimmerBox
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.PurpleLight
import com.adt.adtclient.domain.model.Document
import org.jetbrains.compose.resources.painterResource

/**
 * Documentos del vehículo (spec 3.8) — pantalla NUEVA (feature/vehiclehome),
 * reusa `DocumentsViewModel`/`Document` (capa de datos ya existente) y
 * `PlatformActions.downloadFile`/`openUrl` para "Descargar"/"Ver" — no reusa
 * la vieja `DocumentsScreen`.
 */
@Composable
fun VehicleDocumentsScreen(
    customerName: String,
    unreadCount: Int,
    uiState: UiState<List<Document>>,
    platformActions: PlatformActions,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onRetry: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppHeader(customerName = customerName, onNotificationsClick = onNotificationsClick, onProfileClick = onProfileClick, isDark = true, unreadCount = unreadCount)

        when (uiState) {
            is UiState.Error -> ErrorFullScreen(message = uiState.message, onRetry = onRetry)
            is UiState.Loading, is UiState.Idle -> DocumentsSkeleton()
            is UiState.Success -> {
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(Modifier.height(4.dp))
                    Text("Documentos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900)
                    Text("SOAT y tarjeta de propiedad", style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
                    Spacer(Modifier.height(4.dp))

                    if (uiState.data.isEmpty()) {
                        Text("Todavía no hay documentos disponibles.", style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
                    } else {
                        uiState.data.forEach { doc ->
                            DocumentCard(
                                documento = doc,
                                onVer = { platformActions.openUrl(doc.url) },
                                onDescargar = { platformActions.downloadFile(doc.url, doc.name) }
                            )
                        }
                    }

                    // Papeletas se sacó de acá (2026-08-23, pedido explícito del
                    // usuario) — ahora es su propio item en el grid "Mi vehículo",
                    // no una entrada dentro de Documentos (ver VehicleGrid).

                    // TODO: no existe endpoint de subida de documentos genéricos en
                    // el proyecto todavía — botón dejado como TODO explícito, mismo
                    // criterio que el resto de items marcados "fuera de alcance".
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(width = 1.5.dp, color = NeutralGray300, shape = RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text("+ Agregar documento", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray600)
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

/**
 * MimeTypes reales de Office (`vnd.openxmlformats-officedocument.
 * wordprocessingml.document`, etc.) son demasiado largos para una sola línea
 * — se ven cortados en 3+ líneas si se muestran tal cual (visto en vivo con
 * datos reales del backend). Se mapean los casos comunes a una etiqueta
 * corta; el resto cae al segmento después de la última `/` como antes.
 */
private fun formatoCorto(mimeType: String): String = when {
    mimeType.contains("wordprocessingml") || mimeType == "application/msword" -> "DOCX"
    mimeType.contains("spreadsheetml") || mimeType == "application/vnd.ms-excel" -> "XLSX"
    mimeType.contains("presentationml") || mimeType == "application/vnd.ms-powerpoint" -> "PPTX"
    mimeType == "application/pdf" -> "PDF"
    mimeType.startsWith("image/") -> mimeType.substringAfterLast('/').uppercase()
    else -> mimeType.substringAfterLast('/').take(12).uppercase()
}

@Composable
private fun DocumentCard(documento: Document, onVer: () -> Unit, onDescargar: () -> Unit) {
    val esImagen = documento.mimeType.startsWith("image/")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NeutralWhite)
            .border(width = 1.dp, color = NeutralGray200, shape = RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(PurpleLight), contentAlignment = Alignment.Center) {
            Image(
                painter = painterResource(if (esImagen) Res.drawable.icon_photo else Res.drawable.icon_document),
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(documento.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray900, maxLines = 2)
            Text(
                "${formatoCorto(documento.mimeType)} · ${documento.sizeKb} KB · ${documento.uploadedAt.substringBefore('T')}",
                style = MaterialTheme.typography.labelSmall,
                color = NeutralGray600
            )
        }
        Box(
            modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(NeutralGray200).clickable(onClick = onDescargar),
            contentAlignment = Alignment.Center
        ) {
            Image(painter = painterResource(Res.drawable.download), contentDescription = "Descargar", modifier = Modifier.size(16.dp), colorFilter = ColorFilter.tint(NeutralGray900))
        }
        Spacer(Modifier.width(8.dp))
        TextButton(onClick = onVer) { Text("Ver", color = PurpleAccent, fontWeight = FontWeight.SemiBold) }
    }
}

@Composable
private fun DocumentsSkeleton() {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Spacer(Modifier.height(20.dp))
        repeat(4) { ShimmerBox(modifier = Modifier.fillMaxWidth(), height = 72.dp, shape = RoundedCornerShape(14.dp)) }
    }
}
