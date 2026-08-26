package com.adt.adtclient.feature.incidentreport.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.camera
import adtclient.composeapp.generated.resources.gallery
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.platform.PlatformActions
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralBlack
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.WarningLight
import com.adt.adtclient.domain.model.incidentreport.TipoMultimedia
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource

/**
 * Punto de entrada del tab "Reportes" (ícono `secure`) — mockup
 * `context/screen_security2.png` (rediseño sobre `screen_security.png`,
 * ahora a pantalla completa sobre el feed de la cámara, sin header blanco).
 * Reemplaza a `IncidentReportListScreen` como raíz del tab; esa pantalla pasa
 * a ser secundaria, alcanzable solo desde el banner de historial de abajo.
 * Al capturar una única foto o video (viewfinder en vivo Android vía
 * `CamaraEnVivoContent`, o galería), navega directo al formulario
 * (`CreateIncidentReportScreen`) con esa evidencia precargada — sin pantalla
 * de categorías intermedia, la categoría se elige dentro del propio
 * formulario.
 *
 * Sin ViewModel propio — mismo patrón que `ReporteDetalleScreen`, recibe
 * `platformActions` inyectado desde `App.kt`.
 */
@Composable
fun CapturarEvidenciaScreen(
    platformActions: PlatformActions,
    onClose: () -> Unit,
    onVerHistorial: () -> Unit,
    onEvidenciaCapturada: (TipoMultimedia, String) -> Unit
) {
    var modoVideo by remember { mutableStateOf(false) }
    var flashOn by remember { mutableStateOf(false) }
    var triggerCapture by remember { mutableStateOf(0) }
    var isRecording by remember { mutableStateOf(false) }
    var grabacionSegundos by remember { mutableStateOf(0) }

    // Contador de duración mientras se graba un video — a pedido explícito
    // del usuario, para que quede visualmente claro que la grabación arrancó
    // y sigue en curso. Se reinicia y cancela solo al entrar/salir de
    // isRecording (LaunchedEffect keyed en ese booleano).
    LaunchedEffect(isRecording) {
        if (!isRecording) return@LaunchedEffect
        grabacionSegundos = 0
        while (true) {
            delay(1000)
            grabacionSegundos++
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(NeutralBlack)) {
        CamaraEnVivoContent(
            modoVideo = modoVideo,
            flashOn = flashOn,
            triggerCapture = triggerCapture,
            platformActions = platformActions,
            onFotoCapturada = { path -> onEvidenciaCapturada(TipoMultimedia.FOTO, path) },
            onVideoIniciado = { isRecording = true },
            onVideoCapturado = { path ->
                isRecording = false
                onEvidenciaCapturada(TipoMultimedia.VIDEO, path)
            },
            onError = { mensaje ->
                isRecording = false
                platformActions.showToast(mensaje)
            },
            modifier = Modifier.fillMaxSize()
        )

        // Scrim para que texto/controles se lean sobre el feed en vivo — más
        // marcado arriba (mensaje) y abajo (controles), más liviano al centro
        // donde solo hay viewfinder.
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.6f),
                    0.35f to Color.Black.copy(alpha = 0.15f),
                    0.65f to Color.Black.copy(alpha = 0.2f),
                    1f to Color.Black.copy(alpha = 0.65f)
                )
            )
        )

        Column(modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(top = 8.dp)) {
            // Manija decorativa (no interactiva) — el mockup la muestra como en
            // un bottom sheet, aunque esta pantalla es un destino de navegación
            // normal, no un ModalBottomSheet real.
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(NeutralWhite.copy(alpha = 0.5f))
            )
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                Spacer(Modifier.weight(1f))
                CierreButton(onClick = onClose)
            }
        }

        if (isRecording) {
            RecordingBadge(
                segundos = grabacionSegundos,
                modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 64.dp)
            )
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 64.dp, start = 32.dp, end = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Sin asset propio de escudo+corazón (no existe en composeResources) —
                // "🛡️" ya es el emoji que usa este mismo módulo para seguridad
                // (EmptyStateView de IncidentReportListScreen), reusado acá como el
                // ícono hero en vez de inventar uno nuevo fuera de marca.
                Text(
                    text = buildAnnotatedString {
                        append("Tu reporte\n")
                        append("hace ")
                        withStyle(SpanStyle(color = ErrorDark)) { append("la diferencia") }
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = NeutralWhite,
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier.align(Alignment.Center).padding(horizontal = 32.dp).height(0.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(Res.drawable.camera),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(NeutralWhite.copy(alpha = 0.9f)),
                    modifier = Modifier.size(56.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Apunta y captura",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NeutralWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "Asegúrate de enfocar bien la evidencia",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeutralWhite.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding().padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ModoSelector(
                modoVideo = modoVideo,
                enabled = !isRecording,
                onModoVideoChanged = { modoVideo = it }
            )
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(
                        painter = painterResource(Res.drawable.gallery),
                        contentDescription = "Galería",
                        colorFilter = ColorFilter.tint(NeutralWhite),
                        modifier = Modifier
                            .size(26.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = !isRecording,
                                onClick = {
                                    if (modoVideo) {
                                        platformActions.pickVideo { path -> path?.let { onEvidenciaCapturada(TipoMultimedia.VIDEO, it) } }
                                    } else {
                                        platformActions.pickImage { path -> path?.let { onEvidenciaCapturada(TipoMultimedia.FOTO, it) } }
                                    }
                                }
                            )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Galería", style = MaterialTheme.typography.labelSmall, color = NeutralWhite)
                }
                Spacer(Modifier.weight(1f))
                CaptureButton(isRecording = isRecording, onClick = { triggerCapture++ })
                Spacer(Modifier.weight(1f))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "⚡",
                        fontSize = 20.sp,
                        color = if (flashOn) WarningLight else NeutralWhite,
                        modifier = Modifier
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { flashOn = !flashOn }
                            )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Flash", style = MaterialTheme.typography.labelSmall, color = NeutralWhite)
                }
            }
            Spacer(Modifier.height(20.dp))
            HistorialBanner(onClick = onVerHistorial, modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

/** Punto rojo + "REC" + duración transcurrida (mm:ss) — visible mientras se graba un video. */
@Composable
private fun RecordingBadge(segundos: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(NeutralBlack.copy(alpha = 0.55f))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(ErrorDark))
        Spacer(Modifier.width(8.dp))
        Text("REC", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = NeutralWhite)
        Spacer(Modifier.width(8.dp))
        Text(
            formatDuracionGrabacion(segundos),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = NeutralWhite
        )
    }
}

private fun formatDuracionGrabacion(totalSegundos: Int): String {
    val minutos = totalSegundos / 60
    val segundos = totalSegundos % 60
    return "${minutos.toString().padStart(2, '0')}:${segundos.toString().padStart(2, '0')}"
}

@Composable
private fun HistorialBanner(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(ErrorDark)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🕓", fontSize = 18.sp)
        Spacer(Modifier.width(10.dp))
        Text(
            "Ver reportes cercanos o historial",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = NeutralWhite,
            modifier = Modifier.weight(1f)
        )
        Text("›", style = MaterialTheme.typography.headlineSmall, color = NeutralWhite)
    }
}

@Composable
private fun CierreButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text("✕", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = NeutralWhite)
    }
}

@Composable
private fun ModoSelector(modoVideo: Boolean, enabled: Boolean, onModoVideoChanged: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(NeutralWhite.copy(alpha = 0.15f))
            .padding(4.dp)
    ) {
        ModoSegmento("Foto", seleccionado = !modoVideo, enabled = enabled, onClick = { onModoVideoChanged(false) })
        ModoSegmento("Video", seleccionado = modoVideo, enabled = enabled, onClick = { onModoVideoChanged(true) })
    }
}

@Composable
private fun ModoSegmento(label: String, seleccionado: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (seleccionado) NeutralWhite else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 18.dp, vertical = 8.dp)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (seleccionado) ErrorDark else NeutralWhite
        )
    }
}

/** Círculo blanco (foto/idle) que pasa a cuadrado rojo mientras se está grabando un video. */
@Composable
private fun CaptureButton(isRecording: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .border(width = 4.dp, color = NeutralWhite, shape = CircleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isRecording) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(ErrorDark)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(NeutralWhite)
            )
        }
    }
}
