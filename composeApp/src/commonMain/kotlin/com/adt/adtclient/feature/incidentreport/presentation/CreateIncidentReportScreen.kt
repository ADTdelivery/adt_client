package com.adt.adtclient.feature.incidentreport.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.camera
import adtclient.composeapp.generated.resources.gallery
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.adt.adtclient.core.network.NetworkConstants
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.Brand100
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.ErrorLight
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.SuccessLight
import com.adt.adtclient.core.ui.theme.WarningDark
import com.adt.adtclient.core.ui.theme.WarningLight
import com.adt.adtclient.domain.model.incidentreport.Categoria
import com.adt.adtclient.domain.model.incidentreport.Perjudicado
import com.adt.adtclient.domain.model.incidentreport.TipoMultimedia
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

/**
 * Pasos 1-2 del flujo (secc. 3): arma el borrador y confirma el envío. Apenas
 * hay coordenadas, `UbicacionSection` muestra un mapa estático (imagen, mismo
 * mecanismo que `ReporteDetalleScreen` — `NetworkConstants.staticMapUrl` +
 * `AsyncImage`, no un SDK embebido) con el pin en el punto capturado — a
 * pedido explícito del usuario, 2026-08-12. El ajuste manual del documento
 * ("arrastrar el pin") se sigue resolviendo con dos campos numéricos, no
 * arrastrando sobre el mapa (el proyecto no tiene un mapa interactivo
 * multiplataforma, solo Android vía `ReportesMapaContent`) — el comportamiento
 * funcional es el mismo: coordenadas finales + `ubicacionAjustadaManualmente = true`.
 */
@Composable
fun CreateIncidentReportScreen(
    viewModel: CreateIncidentReportViewModel,
    categoria: Categoria,
    onBack: () -> Unit,
    onSubmitted: (codigoSeguimiento: String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showGuardadoLocalDialog by remember { mutableStateOf(false) }
    // null = no hay nada que mostrar todavía. La navegación (onSubmitted) recién
    // pasa cuando el usuario cierra esta pantalla, nunca automáticamente — antes
    // el evento Enviado navegaba directo sin mostrar nada, y quedaba la sensación
    // de "me mandó a otro lado sin avisar" sin confirmar si el envío salió bien.
    var reporteEnviado by remember { mutableStateOf<CreateReportEvent.Enviado?>(null) }

    LaunchedEffect(categoria.id) { viewModel.setCategoria(categoria) }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CreateReportEvent.Enviado -> reporteEnviado = event
                CreateReportEvent.GuardadoLocalPendiente -> showGuardadoLocalDialog = true
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        IncidentTopBar(title = "Nuevo reporte", subtitle = categoria.nombre, onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ReportanteSection(
                nombre = state.reportanteNombre,
                apellido = state.reportanteApellido,
                documentoIdentidad = state.reportanteDocumentoIdentidad,
                telefono = state.reportanteTelefono,
                onNombreChanged = viewModel::onReportanteNombreChanged,
                onApellidoChanged = viewModel::onReportanteApellidoChanged,
                onDocumentoChanged = viewModel::onReportanteDocumentoChanged,
                onTelefonoChanged = viewModel::onReportanteTelefonoChanged
            )

            UbicacionSection(
                isCapturing = state.isCapturingLocation,
                error = state.locationError,
                latitud = state.ubicacion?.latitud,
                longitud = state.ubicacion?.longitud,
                precisionMetros = state.ubicacion?.precisionMetros,
                ajustadaManualmente = state.ubicacion?.ajustadaManualmente ?: false,
                sugerirAjusteManual = state.sugerirAjusteManual,
                onActualizar = viewModel::captureLocation,
                onAjusteManual = viewModel::onUbicacionAjustadaManualmente
            )

            ComentarioSection(
                detallado = state.mostrarComentarioDetallado,
                comentario = state.comentario,
                onComentarioChanged = viewModel::onComentarioChanged
            )

            MultimediaSection(
                adjuntos = state.adjuntos,
                onTomarFoto = viewModel::addPhotoFromCamera,
                onFotoGaleria = viewModel::addPhotoFromGallery,
                onGrabarVideo = viewModel::addVideoFromCamera,
                onVideoGaleria = viewModel::addVideoFromGallery,
                onGrabarAudio = viewModel::addAudioRecording,
                onAudioArchivo = viewModel::addAudioFromFiles,
                onQuitar = viewModel::removeMedia
            )

            if (state.mostrarPerjudicado) {
                PerjudicadoSection(
                    perjudicados = state.perjudicados,
                    onAdd = viewModel::addPerjudicado,
                    onUpdate = viewModel::updatePerjudicado,
                    onRemove = viewModel::removePerjudicado
                )
            }

            state.submitError?.let {
                AlertBanner(text = it, tone = AlertTone.Error)
            }

            Button(
                onClick = viewModel::submit,
                enabled = viewModel.canSubmit(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Brand700),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("Enviar reporte", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(32.dp))
        }
    }

    if (state.isSubmitting) {
        EnviandoReporteLottieScreen()
    }

    if (showGuardadoLocalDialog) {
        // El detalle técnico (status + body crudo del backend, ver
        // IncidentReportApiService.toMobileResult) se muestra acá mismo con
        // botón de copiar — no depende de poder ver Logcat, que en algunos
        // setups de Android Studio no muestra nada para este proyecto.
        val platformActions = koinInject<PlatformActions>()
        val detalle = state.submitError
        AlertDialog(
            onDismissRequest = { showGuardadoLocalDialog = false; onBack() },
            icon = { EmojiBadge(if (detalle != null) "⚠️" else "💾", background = if (detalle != null) ErrorLight else Brand100) },
            title = { Text(if (detalle != null) "No se pudo enviar" else "Guardado en tu dispositivo") },
            text = {
                Column {
                    Text("No pudimos conectar ahora, pero tu reporte quedó guardado en el dispositivo. Se enviará automáticamente en cuanto tengas conexión.")
                    if (detalle != null) {
                        Spacer(Modifier.height(12.dp))
                        Text("Detalle técnico:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        SelectionContainer {
                            Text(detalle, style = MaterialTheme.typography.bodySmall, color = NeutralGray500)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showGuardadoLocalDialog = false; onBack() }) { Text("Entendido") }
            },
            dismissButton = if (detalle != null) {
                {
                    TextButton(onClick = { platformActions.copyToClipboard(detalle, "Detalle del error") }) {
                        Text("Copiar detalle")
                    }
                }
            } else null
        )
    }

    reporteEnviado?.let { evento ->
        // Pantalla completa (no diálogo) con el texto principal apareciendo
        // letra por letra — a pedido explícito del usuario, en vez del
        // AlertDialog de confirmación que había antes.
        ReporteEncontradoScreen(
            categoriaNombre = evento.categoriaNombre,
            codigoSeguimiento = evento.codigoSeguimiento,
            puntoAtencionAsignado = evento.puntoAtencionAsignado,
            onContinuar = { reporteEnviado = null; onSubmitted(evento.codigoSeguimiento) }
        )
    }
}

@Composable
private fun SectionCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NeutralWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) { content() }
    }
}

/** Datos del reportante (api-referencia-servicios.md: nombre/apellido/documento obligatorios, teléfono opcional). Nunca se muestran en el feed público. */
@Composable
private fun ReportanteSection(
    nombre: String,
    apellido: String,
    documentoIdentidad: String,
    telefono: String,
    onNombreChanged: (String) -> Unit,
    onApellidoChanged: (String) -> Unit,
    onDocumentoChanged: (String) -> Unit,
    onTelefonoChanged: (String) -> Unit
) {
    SectionCard {
        SectionHeader(title = "Tus datos", subtitle = "Para que el punto de atención pueda contactarte")
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = nombre,
                onValueChange = onNombreChanged,
                label = { Text("Nombre") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand700, unfocusedBorderColor = NeutralGray100),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = apellido,
                onValueChange = onApellidoChanged,
                label = { Text("Apellido") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand700, unfocusedBorderColor = NeutralGray100),
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = documentoIdentidad,
            onValueChange = onDocumentoChanged,
            label = { Text("Documento de identidad") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand700, unfocusedBorderColor = NeutralGray100),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = telefono,
            onValueChange = onTelefonoChanged,
            label = { Text("Teléfono (opcional)") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand700, unfocusedBorderColor = NeutralGray100),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ComentarioSection(
    detallado: Boolean,
    comentario: String,
    onComentarioChanged: (String) -> Unit
) {
    SectionCard {
        SectionHeader(
            title = if (detallado) "Contanos qué pasó" else "Comentario (opcional)",
            subtitle = if (detallado) "Cuanto más detalle, más rápido se puede atender" else null
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = comentario,
            onValueChange = onComentarioChanged,
            modifier = Modifier.fillMaxWidth(),
            minLines = if (detallado) 4 else 2,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand700, unfocusedBorderColor = NeutralGray100),
            placeholder = { Text("Describe brevemente lo ocurrido") }
        )
    }
}

@Composable
private fun UbicacionSection(
    isCapturing: Boolean,
    error: String?,
    latitud: Double?,
    longitud: Double?,
    precisionMetros: Double?,
    ajustadaManualmente: Boolean,
    sugerirAjusteManual: Boolean,
    onActualizar: () -> Unit,
    onAjusteManual: (Double, Double) -> Unit
) {
    SectionCard {
        SectionHeader(
            title = "Ubicación",
            subtitle = "Capturada por GPS",
            trailing = {
                TextButton(onClick = onActualizar) { Text(if (latitud == null) "Obtener" else "Actualizar") }
            }
        )
        Spacer(Modifier.height(10.dp))
        when {
            isCapturing -> Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(8.dp))
                Text("Obteniendo tu ubicación…", color = NeutralGray500, style = MaterialTheme.typography.bodySmall)
            }
            latitud != null && longitud != null -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(NeutralGray100)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        // Sin números de lat/lng — el mapa de abajo ya
                        // comunica la ubicación visualmente, mostrarlos
                        // también era redundante (a pedido explícito del
                        // usuario, mismo criterio ya aplicado en
                        // ReporteDetalleScreen).
                        Text(
                            text = if (ajustadaManualmente) "Ajustada manualmente por vos" else "Ubicación capturada",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NeutralGray900
                        )
                    }
                    if (precisionMetros != null) {
                        val buena = precisionMetros <= 100.0
                        StatusPill(
                            text = "±${precisionMetros.toInt()} m",
                            background = if (buena) SuccessLight else WarningLight,
                            foreground = if (buena) SuccessDark else WarningDark
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                // Mapa estático (imagen, no un SDK embebido) apenas hay
                // coordenadas — mismo mecanismo ya probado en el detalle de
                // un reporte (NetworkConstants.staticMapUrl + AsyncImage), se
                // re-pide solo cuando lat/lng cambian porque el modelo de
                // Coil ya cachea por URL. Se actualiza solo si el usuario
                // toca "Actualizar" arriba o ajusta el pin a mano más abajo.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(NeutralGray100)
                ) {
                    AsyncImage(
                        model = NetworkConstants.staticMapUrl(latitud, longitud),
                        contentDescription = "Mapa con tu ubicación",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            else -> Text("Todavía no capturamos tu ubicación.", color = NeutralGray500, style = MaterialTheme.typography.bodySmall)
        }

        error?.let {
            Spacer(Modifier.height(8.dp))
            AlertBanner(text = it, tone = AlertTone.Error)
        }

        if (sugerirAjusteManual) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(10.dp))
            AlertBanner(
                text = "La precisión del GPS es baja. Ajustar la ubicación a mano agiliza la atención de tu reporte.",
                tone = AlertTone.Warning
            )
            Spacer(Modifier.height(10.dp))
            var latText by remember(latitud) { mutableStateOf(latitud?.toString() ?: "") }
            var lngText by remember(longitud) { mutableStateOf(longitud?.toString() ?: "") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = latText,
                    onValueChange = { latText = it },
                    label = { Text("Latitud") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = lngText,
                    onValueChange = { lngText = it },
                    label = { Text("Longitud") },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val lat = latText.toDoubleOrNull()
                    val lng = lngText.toDoubleOrNull()
                    if (lat != null && lng != null) onAjusteManual(lat, lng)
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Brand700)
            ) { Text("Usar estas coordenadas") }
        }
    }
}

@Composable
private fun MultimediaSection(
    adjuntos: List<AdjuntoUi>,
    onTomarFoto: () -> Unit,
    onFotoGaleria: () -> Unit,
    onGrabarVideo: () -> Unit,
    onVideoGaleria: () -> Unit,
    onGrabarAudio: () -> Unit,
    onAudioArchivo: () -> Unit,
    onQuitar: (Int) -> Unit
) {
    var showSheet by remember { mutableStateOf(false) }

    SectionCard {
        SectionHeader(title = "Evidencia", subtitle = "Obligatoria — al menos una foto, video o audio")
        Spacer(Modifier.height(12.dp))

        if (adjuntos.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                adjuntos.forEachIndexed { index, item ->
                    AdjuntoRow(item = item, onQuitar = { onQuitar(index) })
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        Card(
            modifier = Modifier.fillMaxWidth().clickable { showSheet = true },
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Brand100),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("+ ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Brand900)
                Text("Agregar evidencia", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = Brand900)
            }
        }
    }

    if (showSheet) {
        EvidenceBottomSheet(
            onDismiss = { showSheet = false },
            onTomarFoto = { showSheet = false; onTomarFoto() },
            onFotoGaleria = { showSheet = false; onFotoGaleria() },
            onGrabarVideo = { showSheet = false; onGrabarVideo() },
            onVideoGaleria = { showSheet = false; onVideoGaleria() },
            onGrabarAudio = { showSheet = false; onGrabarAudio() },
            onAudioArchivo = { showSheet = false; onAudioArchivo() }
        )
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun EvidenceBottomSheet(
    onDismiss: () -> Unit,
    onTomarFoto: () -> Unit,
    onFotoGaleria: () -> Unit,
    onGrabarVideo: () -> Unit,
    onVideoGaleria: () -> Unit,
    onGrabarAudio: () -> Unit,
    onAudioArchivo: () -> Unit
) {
    val sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
    androidx.compose.material3.ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = NeutralWhite
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text("Agregar evidencia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Brand900)
            Spacer(Modifier.height(16.dp))

            EvidenceGroupLabel("Foto")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MediaActionTile(icon = Res.drawable.camera, label = "Tomar foto", onClick = onTomarFoto, modifier = Modifier.weight(1f))
                MediaActionTile(icon = Res.drawable.gallery, label = "Galería", onClick = onFotoGaleria, modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))
            EvidenceGroupLabel("Video")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MediaActionTile(label = "Grabar video", onClick = onGrabarVideo, modifier = Modifier.weight(1f))
                MediaActionTile(label = "Elegir de galería", onClick = onVideoGaleria, modifier = Modifier.weight(1f))
            }

            Spacer(Modifier.height(16.dp))
            EvidenceGroupLabel("Audio")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MediaActionTile(label = "Grabar audio", onClick = onGrabarAudio, modifier = Modifier.weight(1f))
                MediaActionTile(label = "Elegir archivo", onClick = onAudioArchivo, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun EvidenceGroupLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray500)
    Spacer(Modifier.height(8.dp))
}

@Composable
private fun MediaActionTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: org.jetbrains.compose.resources.DrawableResource? = null
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = NeutralGray100),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (icon != null) {
                Image(painter = painterResource(icon), contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.height(4.dp))
            }
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
        }
    }
}

@Composable
private fun AdjuntoRow(item: AdjuntoUi, onQuitar: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(NeutralGray100)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AdjuntoThumbnail(item)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.input.nombreArchivoOriginal, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, maxLines = 1)
            item.input.duracionSegundos?.let {
                Text("${it}s", style = MaterialTheme.typography.labelSmall, color = NeutralGray500)
            }
        }
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(NeutralWhite)
                .clickable(onClick = onQuitar),
            contentAlignment = Alignment.Center
        ) {
            Text("✕", style = MaterialTheme.typography.labelMedium, color = NeutralGray500)
        }
    }
}

/** Miniatura real para foto/video (Coil); el audio no tiene frame que mostrar, va con ícono fijo. */
@Composable
private fun AdjuntoThumbnail(item: AdjuntoUi) {
    val thumb = item.thumbnailPath
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Brand100),
        contentAlignment = Alignment.Center
    ) {
        if (thumb != null) {
            coil3.compose.AsyncImage(
                model = thumb,
                contentDescription = item.input.nombreArchivoOriginal,
                modifier = Modifier.fillMaxSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
            if (item.input.tipo == TipoMultimedia.VIDEO) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("▶", color = NeutralWhite, style = MaterialTheme.typography.labelMedium)
                }
            }
        } else {
            Text(item.input.tipo.emoji(), fontSize = 18.sp)
        }
    }
}

private fun TipoMultimedia.emoji(): String = when (this) {
    TipoMultimedia.FOTO -> "📷"
    TipoMultimedia.VIDEO -> "🎥"
    TipoMultimedia.AUDIO -> "🎙️"
}

@Composable
private fun PerjudicadoSection(
    perjudicados: List<Perjudicado>,
    onAdd: () -> Unit,
    onUpdate: (Int, Perjudicado) -> Unit,
    onRemove: (Int) -> Unit
) {
    SectionCard {
        SectionHeader(title = "¿Hay una persona afectada?", subtitle = "Opcional — es sobre otra persona, no sobre vos")
        Spacer(Modifier.height(12.dp))
        perjudicados.forEachIndexed { index, perjudicado ->
            PerjudicadoForm(
                perjudicado = perjudicado,
                onChange = { onUpdate(index, it) },
                onRemove = { onRemove(index) }
            )
            Spacer(Modifier.height(10.dp))
        }
        TextButton(onClick = onAdd) { Text("+ Agregar persona afectada") }
    }
}

@Composable
private fun PerjudicadoForm(
    perjudicado: Perjudicado,
    onChange: (Perjudicado) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = NeutralGray100),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            OutlinedTextField(
                value = perjudicado.nombre ?: "",
                onValueChange = { onChange(perjudicado.copy(nombre = it)) },
                label = { Text("Nombre") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = perjudicado.documentoIdentidad ?: "",
                onValueChange = { onChange(perjudicado.copy(documentoIdentidad = it)) },
                label = { Text("Documento de identidad") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = perjudicado.telefonoContacto ?: "",
                onValueChange = { onChange(perjudicado.copy(telefonoContacto = it)) },
                label = { Text("Teléfono de contacto") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = perjudicado.relacionConIncidente ?: "",
                onValueChange = { onChange(perjudicado.copy(relacionConIncidente = it)) },
                label = { Text("Relación con el incidente") },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                Checkbox(
                    checked = perjudicado.aceptaSerContactado,
                    onCheckedChange = { onChange(perjudicado.copy(aceptaSerContactado = it)) }
                )
                Text("Acepta ser contactado por el punto de atención", style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onRemove) { Text("Quitar persona") }
        }
    }
}
