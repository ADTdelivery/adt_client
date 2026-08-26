package com.adt.adtclient.feature.incidentreport.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.camera
import adtclient.composeapp.generated.resources.gallery
import adtclient.composeapp.generated.resources.left_arrow
import adtclient.composeapp.generated.resources.location
import adtclient.composeapp.generated.resources.secure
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.Brand100
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.ErrorLight
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.domain.model.incidentreport.Perjudicado
import com.adt.adtclient.domain.model.incidentreport.TipoMultimedia
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject

/**
 * Pasos 1-2 del flujo (secc. 3): arma el borrador y confirma el envío.
 *
 * Rediseño 2026-08-20 siguiendo una spec funcional/visual dictada por el
 * usuario al pie de la letra (reemplaza el rediseño anterior basado en los
 * mockups `form_1.png`/`form_2.png` — decisión explícita del usuario de
 * reemplazar todo, no de fusionar con lo anterior):
 * - Header con degradado morado, esquinas inferiores redondeadas, ícono
 *   decorativo de escudo, botón volver semi-transparente.
 * - `UbicacionCard` con mapa en vivo embebido (`UbicacionMapaEnVivo`, Google
 *   Maps Compose real en Android — Android-only, ver ese archivo) en vez del
 *   mapa estático que usaba antes.
 * - `ComentarioCard` con límite de 500 caracteres (antes 250).
 * - `EvidenciaCard` con tiles en `LazyRow` (miniatura + peso + botón quitar) y
 *   un tile final "Agregar más" de borde punteado, en vez de la lista
 *   vertical + botón de ancho completo de antes.
 * - `EnviarReporteBar` como `bottomBar` fijo de un `Scaffold` (antes el botón
 *   estaba dentro del scroll).
 *
 * La categoría ya no llega como parámetro obligatorio de navegación ni se
 * elige en el formulario (decisión de producto, 2026-08-20): el ViewModel la
 * fija sola en "Robo" apenas carga el catálogo (ver
 * `CreateIncidentReportViewModel.loadCategorias`). El resto del formulario
 * queda oculto hasta que `state.categoria != null` (mismo gating que ya usan
 * `mostrarPerjudicado`/`mostrarComentarioDetallado`), mientras tanto se
 * muestra un loader — la espera es de red (catálogo de categorías), no de
 * interacción del usuario. Este cambio viene de unificar el punto de entrada
 * en `CapturarEvidenciaScreen` (cámara en vivo), que llega acá directo con
 * una evidencia ya capturada mediante [evidenciaInicial] — sin pasar por la
 * vieja pantalla de categorías.
 *
 * Los datos del reportante (nombre/apellido/documento/teléfono) tampoco se
 * piden acá — se prellenan solos desde `SessionManager` (sesión por placa) en
 * `CreateIncidentReportViewModel.prellenarReportanteDesdeSesion`, sin mostrar
 * ningún campo editable. La app no guarda un DNI real en ningún lado
 * (verificado: `SessionManager` solo tiene nombre completo, teléfono y
 * dirección) — por decisión explícita del usuario, `reportanteDocumentoIdentidad`
 * usa la placa del vehículo como valor, no es un documento de identidad real.
 */
@Composable
fun CreateIncidentReportScreen(
    viewModel: CreateIncidentReportViewModel,
    onBack: () -> Unit,
    onSubmitted: (codigoSeguimiento: String) -> Unit,
    evidenciaInicial: Pair<TipoMultimedia, String>? = null
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showGuardadoLocalDialog by remember { mutableStateOf(false) }
    // null = no hay nada que mostrar todavía. La navegación (onSubmitted) recién
    // pasa cuando el usuario cierra esta pantalla, nunca automáticamente — antes
    // el evento Enviado navegaba directo sin mostrar nada, y quedaba la sensación
    // de "me mandó a otro lado sin avisar" sin confirmar si el envío salió bien.
    var reporteEnviado by remember { mutableStateOf<CreateReportEvent.Enviado?>(null) }

    LaunchedEffect(Unit) {
        evidenciaInicial?.let { (tipo, path) -> viewModel.addEvidenciaPrecapturada(tipo, path) }
    }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CreateReportEvent.Enviado -> reporteEnviado = event
                CreateReportEvent.GuardadoLocalPendiente -> showGuardadoLocalDialog = true
            }
        }
    }

    Scaffold(
        containerColor = NeutralWhite,
        // Por defecto `Scaffold` reserva la status bar dentro de `innerPadding`
        // (contentWindowInsets = WindowInsets.safeDrawing) — eso empujaba todo
        // el contenido, header incluido, por debajo de la status bar antes de
        // que su propio fondo morado llegara a pintarse ahí. `.only(Bottom)`
        // deja el top en 0 (edge-to-edge real, lo maneja `HeaderReporte` con su
        // propio `.statusBarsPadding()` interno) pero conserva el inset
        // inferior para que `EnviarReporteBar` no quede tapado por la barra de
        // navegación del sistema.
        contentWindowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Bottom),
        bottomBar = {
            // Fijo, fuera del scroll — a pedido explícito de la spec. Solo se
            // muestra una vez hay categoría (siempre "Robo") para no ocupar
            // espacio bajo el loader inicial.
            if (state.categoria != null) {
                EnviarReporteBar(enabled = viewModel.canSubmit(), onClick = viewModel::submit)
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            HeaderReporte(categoriaNombre = state.categoria?.nombre, onBack = onBack)

            if (state.categoria == null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    androidx.compose.material3.CircularProgressIndicator(color = Brand700)
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Spacer(Modifier.height(4.dp))

                    UbicacionCard(
                        isCapturing = state.isCapturingLocation,
                        error = state.locationError,
                        latitud = state.ubicacion?.latitud,
                        longitud = state.ubicacion?.longitud,
                        precisionMetros = state.ubicacion?.precisionMetros,
                        sugerirAjusteManual = state.sugerirAjusteManual,
                        onActualizar = viewModel::captureLocation,
                        onAjusteManual = viewModel::onUbicacionAjustadaManualmente
                    )

                    ComentarioCard(
                        detallado = state.mostrarComentarioDetallado,
                        comentario = state.comentario,
                        onComentarioChanged = viewModel::onComentarioChanged
                    )

                    EvidenciaCard(
                        adjuntos = state.adjuntos,
                        onTomarFoto = viewModel::addPhotoFromCamera,
                        onFotoGaleria = viewModel::addPhotoFromGallery,
                        onGrabarVideo = viewModel::addVideoFromCamera,
                        onVideoGaleria = viewModel::addVideoFromGallery,
                        onGrabarAudio = viewModel::addAudioRecording,
                        onAudioArchivo = viewModel::addAudioFromFiles,
                        onQuitar = viewModel::removeMedia
                    )

                    // "Robo" (la categoría fija) es flujo RAPIDO, así que esto no
                    // renderiza hoy — se deja el gating intacto (no hardcodeado a
                    // "nunca mostrar") por si el flujo COMPLETO vuelve a ser
                    // necesario más adelante.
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

                    Spacer(Modifier.height(16.dp))
                }
            }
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

/**
 * Header pedido en la spec: degradado morado (#4A2FBD → #6B4EE6, colores
 * literales de la spec — no los tokens `Brand700`/`Brand900` del proyecto,
 * que son más oscuros; se priorizó seguir la spec al pie de la letra por
 * decisión explícita del usuario), esquinas inferiores redondeadas, botón
 * volver circular semi-transparente (con contraste real esta vez porque el
 * fondo ya no es blanco — a diferencia del rediseño anterior, acá no hace
 * falta `Card`/sombra), e ícono de escudo decorativo arriba a la derecha.
 * Sin asset de escudo+candado en el proyecto — se reusa `secure.png`
 * (escudo+check) tintado blanco, mismo criterio ya aplicado en el resto de
 * este módulo cuando falta un asset exacto.
 */
@Composable
private fun HeaderReporte(categoriaNombre: String?, onBack: () -> Unit) {
    val gradiente = Brush.linearGradient(colors = listOf(Color(0xFF4A2FBD), Color(0xFF6B4EE6)))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            // El fondo va ANTES de statusBarsPadding a propósito: así pinta
            // hasta el borde real de la pantalla (edge-to-edge, la Activity ya
            // llama enableEdgeToEdge() en MainActivity) y el inset de la
            // status bar solo empuja el contenido de adentro, no el color de
            // fondo. Además el `Scaffold` que envuelve esta pantalla ahora usa
            // `contentWindowInsets = ...only(Bottom)` — si volviera a
            // `safeDrawing` completo, el padding de arriba ya vendría
            // reservado desde afuera y este `statusBarsPadding()` terminaría
            // duplicando el espacio.
            .background(gradiente)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(NeutralWhite.copy(alpha = 0.2f))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.left_arrow),
                    contentDescription = "Volver",
                    colorFilter = ColorFilter.tint(NeutralWhite),
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            Image(
                painter = painterResource(Res.drawable.secure),
                contentDescription = null,
                colorFilter = ColorFilter.tint(NeutralWhite.copy(alpha = 0.85f)),
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text("Nuevo reporte", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = NeutralWhite)
        if (categoriaNombre != null) {
            Text(categoriaNombre, style = MaterialTheme.typography.bodySmall, color = NeutralWhite.copy(alpha = 0.7f))
        }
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

private const val COMENTARIO_MAX_LENGTH = 500

@Composable
private fun ComentarioCard(
    detallado: Boolean,
    comentario: String,
    onComentarioChanged: (String) -> Unit
) {
    SectionCard {
        SectionHeader(
            title = if (detallado) "Contanos qué pasó" else "Comentario (opcional)",
            subtitle = if (detallado) "Cuanto más detalle, más rápido se puede atender" else null,
            leading = { EmojiBadge(emoji = "💬", size = 36.dp, fontSize = 16.sp) }
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = comentario,
            onValueChange = { if (it.length <= COMENTARIO_MAX_LENGTH) onComentarioChanged(it) },
            modifier = Modifier.fillMaxWidth(),
            minLines = if (detallado) 4 else 2,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brand700, unfocusedBorderColor = NeutralGray100),
            placeholder = { Text("Describe brevemente lo ocurrido") }
        )
        Text(
            "${comentario.length}/$COMENTARIO_MAX_LENGTH",
            style = MaterialTheme.typography.labelSmall,
            color = NeutralGray500,
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun UbicacionCard(
    isCapturing: Boolean,
    error: String?,
    latitud: Double?,
    longitud: Double?,
    precisionMetros: Double?,
    sugerirAjusteManual: Boolean,
    onActualizar: () -> Unit,
    onAjusteManual: (Double, Double) -> Unit
) {
    SectionCard {
        SectionHeader(
            title = "Ubicación",
            leading = {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Brand100),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(Res.drawable.location),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(Brand700),
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            trailing = {
                TextButton(onClick = onActualizar) {
                    Text("🔄", fontSize = 14.sp)
                    Spacer(Modifier.width(4.dp))
                    Text(if (latitud == null) "Obtener" else "Actualizar")
                }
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
                // Mapa en vivo embebido (Google Maps Compose, Android-only —
                // ver `UbicacionMapaContent.kt`) con marcador + círculo de
                // precisión + FAB para recentrar, pedido explícito de la
                // spec. Reemplaza el mapa estático que este formulario usaba
                // antes.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(NeutralGray100)
                ) {
                    UbicacionMapaEnVivo(
                        latitud = latitud,
                        longitud = longitud,
                        precisionMetros = precisionMetros,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (precisionMetros != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Precisión: ±${precisionMetros.toInt()} m",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeutralGray500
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

private val EVIDENCIA_TILE_SIZE = 130.dp

@Composable
private fun EvidenciaCard(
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
        SectionHeader(
            title = "Evidencia",
            subtitle = "Obligatoria — al menos una foto, video o audio",
            leading = {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Brand100),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(Res.drawable.camera),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(Brand700),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        )
        Spacer(Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(adjuntos, key = { _, item -> item.input.localPath }) { index, item ->
                EvidenciaTile(item = item, onQuitar = { onQuitar(index) })
            }
            item { AgregarMasTile(onClick = { showSheet = true }) }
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

/** Tile de evidencia ya agregada: miniatura + badge de peso (esquina inferior izq.) + botón quitar (esquina superior der.) — mockup form_1.png. */
@Composable
private fun EvidenciaTile(item: AdjuntoUi, onQuitar: () -> Unit) {
    Box(
        modifier = Modifier
            .size(EVIDENCIA_TILE_SIZE)
            .clip(RoundedCornerShape(14.dp))
            .background(Brand100)
    ) {
        val thumb = item.thumbnailPath
        if (thumb != null) {
            coil3.compose.AsyncImage(
                model = thumb,
                contentDescription = item.input.nombreArchivoOriginal,
                modifier = Modifier.fillMaxSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop
            )
            if (item.input.tipo == TipoMultimedia.VIDEO) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("▶", color = NeutralWhite, style = MaterialTheme.typography.titleMedium)
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(item.input.tipo.emoji(), fontSize = 28.sp)
            }
        }

        // Badge de peso — esquina inferior izquierda, mockup form_1.png ("2.4 MB").
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(6.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(formatTamano(item.input.tamanoBytes), style = MaterialTheme.typography.labelSmall, color = NeutralWhite)
        }

        // Botón quitar — esquina superior derecha.
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(NeutralWhite)
                .clickable(onClick = onQuitar),
            contentAlignment = Alignment.Center
        ) {
            Text("✕", style = MaterialTheme.typography.labelSmall, color = NeutralGray900)
        }
    }
}

/** Tile "Agregar más" — fondo gris claro + borde punteado + "+" circular, mockup form_1.png. Abre el mismo bottom sheet de siempre. */
@Composable
private fun AgregarMasTile(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .size(EVIDENCIA_TILE_SIZE)
            .clip(RoundedCornerShape(14.dp))
            .background(NeutralGray100)
            .dashedBorder(color = Brand700.copy(alpha = 0.4f), cornerRadius = 14.dp)
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(28.dp).clip(CircleShape).background(Brand100),
            contentAlignment = Alignment.Center
        ) {
            Text("+", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Brand700)
        }
        Spacer(Modifier.height(6.dp))
        Text("Agregar más", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = NeutralGray900, textAlign = TextAlign.Center)
        Text("Fotos, videos o audios", style = MaterialTheme.typography.labelSmall, color = NeutralGray500, textAlign = TextAlign.Center)
    }
}

/**
 * Borde punteado — no existe como modifier nativo en Compose. `drawWithContent`
 * + `Stroke(pathEffect = dashPathEffect(...))` es la forma estándar de
 * dibujarlo, disponible en commonMain (Skia vía Compose Multiplatform).
 */
private fun Modifier.dashedBorder(color: Color, cornerRadius: Dp, strokeWidth: Dp = 1.5.dp): Modifier = this.drawWithContent {
    drawContent()
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx()),
        style = Stroke(width = strokeWidth.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f))
    )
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

private fun TipoMultimedia.emoji(): String = when (this) {
    TipoMultimedia.FOTO -> "📷"
    TipoMultimedia.VIDEO -> "🎥"
    TipoMultimedia.AUDIO -> "🎙️"
}

/**
 * `tamanoBytes` arranca en 0 y se completa en segundo plano después de
 * agregar el adjunto (ver `CreateIncidentReportViewModel.agregarDesdeRuta` —
 * evita bloquear el hilo principal leyendo el archivo entero antes de
 * mostrarlo). Mientras tanto se muestra "…" en vez de "0 KB", que sería
 * engañoso.
 */
private fun formatTamano(bytes: Long): String {
    if (bytes <= 0) return "…"
    val kb = bytes / 1024.0
    if (kb < 1024) return "${redondear1(kb)} KB"
    return "${redondear1(kb / 1024.0)} MB"
}

private fun redondear1(valor: Double): Double = kotlin.math.round(valor * 10) / 10.0

/**
 * Barra fija (`Scaffold.bottomBar`) con el botón de enviar + texto de
 * privacidad — mockup form_1.png. Sin ícono de avión de papel real (no hay
 * `Icons.Filled.Send` disponible: el proyecto no tiene la dependencia de
 * Material Icons, ver nota de `IncidentReportComponents.kt`) — un glifo de
 * flecha simple cumple la misma función visual sin agregar una librería
 * nueva solo por un ícono.
 */
@Composable
private fun EnviarReporteBar(enabled: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NeutralWhite)
            // `Scaffold` no le aplica insets a `bottomBar` por su cuenta (a
            // diferencia de `innerPadding`, que sí maneja) — sin esto el botón
            // quedaba pegado o tapado por la barra de navegación del sistema.
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Brand700),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("➤", fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(8.dp))
            Text("Enviar reporte", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(6.dp))
    }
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
