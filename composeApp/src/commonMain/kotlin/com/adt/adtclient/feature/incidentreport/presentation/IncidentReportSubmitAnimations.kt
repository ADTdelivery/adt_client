package com.adt.adtclient.feature.incidentreport.presentation

import adtclient.composeapp.generated.resources.Res
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.ui.theme.Brand700
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.domain.model.incidentreport.PuntoAtencionAsignado
import io.github.alexzhirkevich.compottie.Compottie
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.animateLottieCompositionAsState
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Reproduce un Lottie bundleado en `composeResources/files/` en loop —
 * helper compartido para no repetir el trío
 * `rememberLottieComposition`/`animateLottieCompositionAsState`/`rememberLottiePainter`
 * en cada lugar que necesite una animación (pantalla de envío, tarjeta CTA de
 * "Reportar incidente", etc). Compottie es KMP real (Android + iOS), así que
 * a diferencia de Maps/Video no hace falta ningún recorte por plataforma acá.
 * No dibuja nada mientras el JSON todavía no terminó de leerse — el llamador
 * es responsable de reservar el espacio (ver usos) para que no salte el
 * layout cuando aparece.
 */
@OptIn(ExperimentalResourceApi::class)
@Composable
fun LottieAsset(
    fileName: String,
    modifier: Modifier = Modifier,
    iterations: Int = Compottie.IterateForever
) {
    var json by remember(fileName) { mutableStateOf<String?>(null) }
    LaunchedEffect(fileName) {
        json = Res.readBytes("files/$fileName").decodeToString()
    }
    val currentJson = json ?: return
    val composition by rememberLottieComposition { LottieCompositionSpec.JsonString(currentJson) }
    composition?.let { comp ->
        val progress by animateLottieCompositionAsState(composition = comp, iterations = iterations)
        Image(
            painter = rememberLottiePainter(composition = comp, progress = { progress }),
            contentDescription = null,
            modifier = modifier
        )
    }
}

/**
 * Pantalla completa que reemplaza al `LoadingOverlay` chico mientras se envía
 * un reporte (a pedido explícito del usuario, 2026-08-12) — reproduce
 * `dhobi_g_find.json` en loop vía [LottieAsset].
 */
@Composable
fun EnviandoReporteLottieScreen(mensaje: String = "Buscando el punto de atención más cercano…") {
    Box(modifier = Modifier.fillMaxSize().background(Brand900), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            // El Box reserva el espacio aunque el JSON todavía no cargó (es
            // casi instantáneo, pero evita que el texto salte un frame).
            Box(modifier = Modifier.size(240.dp), contentAlignment = Alignment.Center) {
                LottieAsset(fileName = "dhobi_g_find.json", modifier = Modifier.fillMaxSize())
            }
            Text(
                text = mensaje,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = NeutralWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 32.dp)
            )
        }
    }
}

/**
 * Pantalla completa de éxito, con el texto principal apareciendo letra por
 * letra (a pedido explícito del usuario: "que dé la impresión de que
 * encontramos la ubicación"). Con `puntoAtencionAsignado != null` (matching
 * inmediato, backend confirmado 2026-08-12: `POST /reportes` devuelve
 * `puntoAtencionAsignado.nombre` junto con `estado: "ASIGNADO"`), el texto
 * que se revela letra por letra es el **nombre real** de la comisaría/
 * serenazgo asignada — ya no un mensaje genérico. Sin ese campo (reporte
 * quedó `PENDIENTE`, sin matching automático) se mantiene el mensaje
 * genérico de antes, sin inventar ningún nombre.
 */
@Composable
fun ReporteEncontradoScreen(
    categoriaNombre: String,
    codigoSeguimiento: String,
    puntoAtencionAsignado: PuntoAtencionAsignado?,
    onContinuar: () -> Unit
) {
    var iconoVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { iconoVisible = true }
    val escalaIcono by animateFloatAsState(
        targetValue = if (iconoVisible) 1f else 0f,
        animationSpec = tween(durationMillis = 350)
    )

    Column(
        modifier = Modifier.fillMaxSize().background(Brand900).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .graphicsLayer(scaleX = escalaIcono, scaleY = escalaIcono)
                .background(NeutralWhite.copy(alpha = 0.12f), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("📍", style = MaterialTheme.typography.displayMedium)
        }

        Spacer(Modifier.height(28.dp))

        if (puntoAtencionAsignado != null) {
            Text(
                text = "¡Encontramos tu punto de atención!",
                style = MaterialTheme.typography.titleMedium,
                color = NeutralWhite.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            TypewriterText(
                text = puntoAtencionAsignado.nombre,
                style = MaterialTheme.typography.headlineSmall,
                color = NeutralWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                startDelayMs = 400
            )
        } else {
            TypewriterText(
                text = "¡Tu reporte fue registrado!",
                style = MaterialTheme.typography.headlineSmall,
                color = NeutralWhite,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                startDelayMs = 300
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Un operador lo va a revisar y asignar en breve.",
                style = MaterialTheme.typography.bodyMedium,
                color = NeutralWhite.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NeutralWhite.copy(alpha = 0.08f), shape = RoundedCornerShape(12.dp))
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(categoriaNombre, style = MaterialTheme.typography.labelMedium, color = NeutralWhite.copy(alpha = 0.7f))
                Text(codigoSeguimiento, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralWhite)
            }
        }

        Spacer(Modifier.height(32.dp))

        Button(
            onClick = onContinuar,
            colors = ButtonDefaults.buttonColors(containerColor = NeutralWhite),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text("Listo", color = Brand900, fontWeight = FontWeight.Bold)
        }
    }
}

/** Revela `text` de a un carácter por vez — el efecto "máquina de escribir" que da la sensación de ir encontrando la respuesta en vivo. */
@Composable
private fun TypewriterText(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: androidx.compose.ui.graphics.Color,
    fontWeight: FontWeight,
    textAlign: TextAlign,
    startDelayMs: Long = 0
) {
    var visibleChars by remember(text) { mutableFloatStateOf(0f) }
    LaunchedEffect(text) {
        visibleChars = 0f
        delay(startDelayMs)
        while (visibleChars < text.length) {
            delay(28)
            visibleChars += 1f
        }
    }
    Text(
        text = text.take(visibleChars.toInt()),
        style = style,
        color = color,
        fontWeight = fontWeight,
        textAlign = textAlign,
        modifier = Modifier.fillMaxWidth()
    )
}
