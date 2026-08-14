package com.adt.adtclient.feature.incidentreport.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.adt.adtclient.core.network.NetworkConstants
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.NeutralGray100
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.domain.model.incidentreport.EvidenciaPublica
import com.adt.adtclient.domain.model.incidentreport.FlujoCategoria
import com.adt.adtclient.domain.model.incidentreport.ReporteResumen
import com.adt.adtclient.domain.model.incidentreport.TipoMultimedia

/**
 * Detalle de un reporte, en dos presentaciones que comparten el mismo cuerpo
 * ([ReporteDetalleBody]): pantalla completa ([ReporteDetalleScreen], desde la
 * tarjeta de la lista) y bottom sheet expandible ([ReporteDetalleBottomSheet],
 * desde un pin de la vista "Mapa"). Validado contra api-referencia-servicios.md
 * y app-logica-movil-kmp.md antes de construir nada:
 * - El punto de atención asignado **no existe en ningún endpoint de la API
 *   móvil** — decisión de diseño del backend, no un descuido ("el backend
 *   deliberadamente no expone... punto de atención asignado, ni ningún otro
 *   dato interno"), así que se queda afuera.
 * - La evidencia (`multimedia` con `urlDescarga`) **sí es pública** — el
 *   backend lo agregó explícitamente a `GET /reportes` y `/reportes/cercanos`
 *   después de que se planteara la duda de privacidad, como decisión
 *   consciente distinta de la de los datos personales. `EvidenciaTile`
 *   muestra miniatura real tanto para foto como para video (este último vía
 *   `addVideoFrameDecoder()`, Android únicamente — ver
 *   `core/media/VideoFrameDecoderRegistration.kt`). Fotos y videos se ven
 *   **dentro de la app** (a pedido explícito del usuario, 2026-08-11 — antes
 *   mandaban al navegador): [MediaViewerOverlay] a pantalla completa, con
 *   zoom/pan a mano para fotos y [VideoPlayerContent] (`expect`/`actual`,
 *   Android real vía `VideoView`, iOS todavía sin reproductor — ver esa
 *   nota) para video. Audio se queda con el comportamiento anterior (abre
 *   afuera) porque el usuario pidió esto específicamente para "imágenes y
 *   videos", no audio — mismo criterio ya establecido de "sin reproductor de
 *   audio, fuera de alcance".
 * - **Latitud/longitud numéricas ya no se muestran** (a pedido explícito del
 *   usuario, 2026-08-12) — el mapa estático de abajo ya comunica la
 *   ubicación visualmente, mostrar los números también era redundante.
 *
 * El mapa: el proyecto no tiene un SDK de mapas integrado para iOS (y la
 * vista "Mapa" con SDK real es Android-únicamente, ver
 * IncidentReportMapContent.kt), así que este detalle embebe la ubicación
 * como una imagen de Google Static Maps API con el pin ya dibujado (ver
 * [NetworkConstants.staticMapUrl]) en vez de un mapa interactivo — decisión
 * explícita del usuario. El botón "Abrir en mapas" (interactivo, app nativa
 * del teléfono) queda como complemento.
 */
@Composable
fun ReporteDetalleScreen(
    reporte: ReporteResumen,
    categoriaNombre: String?,
    platformActions: PlatformActions,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        IncidentTopBar(title = categoriaNombre ?: "Reporte", subtitle = reporte.codigoSeguimiento, onBack = onBack)
        ReporteDetalleBody(
            reporte = reporte,
            platformActions = platformActions,
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
        )
    }
}

/**
 * Misma información que [ReporteDetalleScreen], en un bottom sheet — usado
 * desde la vista "Mapa" al tocar un pin (a pedido explícito del usuario).
 * `ModalBottomSheet` sin `skipPartiallyExpanded` (el default de Material3):
 * arranca parcialmente expandido y se puede arrastrar hasta ocupar toda la
 * pantalla — es la forma estándar de lograr "bottom sheet con capacidad de
 * pantalla completa" sin reinventar nada, mismo componente que ya usa
 * `EvidenceBottomSheet` en `CreateIncidentReportScreen`.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReporteDetalleBottomSheet(
    reporte: ReporteResumen,
    categoriaNombre: String?,
    platformActions: PlatformActions,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = NeutralWhite
    ) {
        // Una sola columna con scroll para todo (título + cuerpo) — el sheet no
        // scrollea su contenido solo, y sin esto una tarjeta con mapa+evidencia+
        // detalle no entra ni parcialmente expandido ni a veces del todo
        // expandido tampoco (por eso "capacidad de pantalla completa" solo, sin
        // scroll interno, no hubiera alcanzado).
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
        ) {
            Text(
                text = categoriaNombre ?: "Reporte",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Brand900
            )
            Text(reporte.codigoSeguimiento, style = MaterialTheme.typography.bodySmall, color = NeutralGray500)
            Spacer(Modifier.height(12.dp))
            ReporteDetalleBody(reporte = reporte, platformActions = platformActions)
        }
    }
}

@Composable
private fun ReporteDetalleBody(
    reporte: ReporteResumen,
    platformActions: PlatformActions,
    modifier: Modifier = Modifier
) {
    var mediaEnVisor by remember { mutableStateOf<EvidenciaPublica?>(null) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row {
            val estadoColores = reporte.estado.colors()
            StatusPill(reporte.estado.label(), estadoColores.background, estadoColores.foreground)
            Spacer(Modifier.width(8.dp))
            val prioridadColores = reporte.prioridad.colors()
            StatusPill(reporte.prioridad.label(), prioridadColores.background, prioridadColores.foreground)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = NeutralWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionHeader(title = "Ubicación", subtitle = reporte.ubicacionLegible ?: "Todavía sin determinar administrativamente")
                Spacer(Modifier.height(10.dp))
                // Mapa estático (imagen), no un SDK embebido — ver el comentario
                // en NetworkConstants.staticMapUrl para el porqué. El fondo gris
                // de atrás cubre mientras carga o si la key todavía es el
                // placeholder (Coil no revienta la pantalla si la imagen falla).
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(NeutralGray100)
                ) {
                    AsyncImage(
                        model = NetworkConstants.staticMapUrl(reporte.latitud, reporte.longitud),
                        contentDescription = "Mapa con la ubicación del reporte",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                reporte.distanciaKm?.let {
                    Spacer(Modifier.height(10.dp))
                    DetailRow("Distancia desde tu posición", formatDistancia(it))
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        val url = "https://www.google.com/maps/search/?api=1&query=${reporte.latitud},${reporte.longitud}"
                        platformActions.openUrl(url)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Brand700),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Abrir en mapas", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Solo se muestra si el backend ya lo mandó — hoy eso pasa nada más
        // en el momento de crear el reporte (POST /reportes), no todavía acá
        // (GET /reportes) — ver el TODO en ReporteResumenDto. Pedido
        // explícito del usuario, 2026-08-12.
        reporte.puntoAtencionAsignado?.let { punto ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = NeutralWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionHeader(title = "Punto de atención asignado", subtitle = formatTipoPuntoAtencion(punto.tipo))
                    Spacer(Modifier.height(10.dp))
                    Text(punto.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Brand900)
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val url = "https://www.google.com/maps/search/?api=1&query=${punto.latitud},${punto.longitud}"
                            platformActions.openUrl(url)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Brand700),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Cómo llegar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = NeutralWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionHeader(
                    title = "Evidencia",
                    subtitle = if (reporte.multimedia.isEmpty()) "Sin evidencia confirmada todavía" else "${reporte.multimedia.size} archivo(s) — tocá para abrir"
                )
                if (reporte.multimedia.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(reporte.multimedia, key = { it.id }) { evidencia ->
                            EvidenciaTile(
                                evidencia = evidencia,
                                onClick = {
                                    // Foto/video se ven en la app (MediaViewerOverlay más
                                    // abajo); audio sigue abriendo afuera, no hay
                                    // reproductor de audio en el proyecto (fuera de
                                    // alcance de este pedido, que fue específicamente
                                    // "imágenes y videos").
                                    if (evidencia.tipo == TipoMultimedia.AUDIO) {
                                        platformActions.openUrl(evidencia.urlDescarga)
                                    } else {
                                        mediaEnVisor = evidencia
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = NeutralWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionHeader(title = "Detalle del reporte")
                Spacer(Modifier.height(10.dp))
                DetailRow("Código de seguimiento", reporte.codigoSeguimiento)
                DetailRow("Tipo de formulario", if (reporte.flujoOrigen == FlujoCategoria.RAPIDO) "Rápido" else "Completo")
                DetailRow("Evidencia confirmada", if (reporte.multimediaConfirmada) "Sí" else "No")
                if (reporte.requiereRevisionOperador) {
                    DetailRow("Revisión", "Pendiente de un operador")
                }
                DetailRow("Creado", formatFullDateTime(reporte.fechaCreacionIso))
                DetailRow("Última actualización", formatFullDateTime(reporte.fechaActualizacionIso))
            }
        }

        AlertBanner(
            text = "El comentario y los datos de quien reportó no son públicos, y tampoco a qué comisaría/serenazgo fue asignado — esos datos solo los ve el punto de atención asignado.",
            tone = AlertTone.Warning
        )

        TextButton(
            onClick = { platformActions.copyToClipboard(reporte.codigoSeguimiento, "Código de seguimiento") },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Copiar código de seguimiento") }

        Spacer(Modifier.height(24.dp))
    }

    mediaEnVisor?.let { evidencia ->
        MediaViewerOverlay(
            evidencia = evidencia,
            onAbrirExterno = { platformActions.openUrl(evidencia.urlDescarga) },
            onDismiss = { mediaEnVisor = null }
        )
    }
}

/** Visor a pantalla completa para foto (con zoom/pan) o video — `Dialog` con `usePlatformDefaultWidth = false` para que ocupe toda la pantalla, no el ancho recortado de un diálogo normal. */
@Composable
private fun MediaViewerOverlay(
    evidencia: EvidenciaPublica,
    onAbrirExterno: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            when (evidencia.tipo) {
                TipoMultimedia.FOTO -> ZoomableAsyncImage(url = evidencia.urlDescarga, modifier = Modifier.fillMaxSize())
                TipoMultimedia.VIDEO -> VideoPlayerContent(
                    url = evidencia.urlDescarga,
                    onAbrirExterno = onAbrirExterno,
                    modifier = Modifier.fillMaxSize()
                )
                TipoMultimedia.AUDIO -> {} // no llega acá — el tile de audio abre afuera directo, ver ReporteDetalleBody
            }
            Box(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(16.dp)
                    .align(Alignment.TopEnd)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Text("✕", color = NeutralWhite, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Pinch-to-zoom + pan a mano — no hay una librería de zoom de imágenes en el proyecto, y esto alcanza para ver el detalle de una foto de evidencia sin sumar una dependencia nueva. */
@Composable
private fun ZoomableAsyncImage(url: String, modifier: Modifier = Modifier) {
    var escala by remember { mutableStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    AsyncImage(
        model = url,
        contentDescription = "Evidencia",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val nuevaEscala = (escala * zoom).coerceIn(1f, 5f)
                    escala = nuevaEscala
                    offset = if (nuevaEscala <= 1f) Offset.Zero else offset + pan
                }
            }
            .graphicsLayer(
                scaleX = escala,
                scaleY = escala,
                translationX = offset.x,
                translationY = offset.y
            )
    )
}

/** `tipo` es un `String` crudo (ver `PuntoAtencionAsignado`) — solo tenemos confirmado "COMISARIA" contra una respuesta real, cualquier otro valor se muestra tal cual en vez de fallar. */
private fun formatTipoPuntoAtencion(tipo: String): String = when (tipo.uppercase()) {
    "COMISARIA" -> "Comisaría"
    "SERENAZGO" -> "Serenazgo"
    else -> tipo
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = NeutralGray500, modifier = Modifier.weight(1f))
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = NeutralGray900,
            modifier = Modifier.weight(1.2f),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}

/**
 * Foto y video muestran una miniatura real — para foto es `AsyncImage`
 * directo sobre la URL; para video, el mismo `AsyncImage` pero decodificando
 * un frame gracias a `addVideoFrameDecoder()` registrado en el `ImageLoader`
 * global (`App.kt` — ver `core/media/VideoFrameDecoderRegistration.kt`),
 * Android únicamente. Antes video solo mostraba un ícono fijo sin preview —
 * a pedido explícito del usuario, ahora tiene el mismo tratamiento visual
 * que foto, con un ▶ superpuesto para distinguirlo de un vistazo. Audio no
 * tiene frame que mostrar, se queda con el ícono fijo — fuera del alcance de
 * este pedido, que fue específicamente "imágenes y videos".
 */
@Composable
private fun EvidenciaTile(evidencia: EvidenciaPublica, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(96.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(NeutralGray100)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        when (evidencia.tipo) {
            TipoMultimedia.FOTO, TipoMultimedia.VIDEO -> {
                AsyncImage(
                    model = evidencia.urlDescarga,
                    contentDescription = if (evidencia.tipo == TipoMultimedia.FOTO) "Foto de evidencia" else "Video de evidencia",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                if (evidencia.tipo == TipoMultimedia.VIDEO) {
                    Box(
                        modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("▶", color = NeutralWhite, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
            TipoMultimedia.AUDIO -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎙️", fontSize = 22.sp)
                evidencia.duracionSegundos?.let {
                    Spacer(Modifier.height(2.dp))
                    Text("${it}s", style = MaterialTheme.typography.labelSmall, color = NeutralGray500)
                }
            }
        }
    }
}
