package com.adt.adtclient.feature.incidentreport.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.left_arrow
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.ui.theme.Brand100
import com.adt.adtclient.core.ui.theme.Brand900
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.ErrorLight
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.SuccessLight
import com.adt.adtclient.core.ui.theme.WarningDark
import com.adt.adtclient.core.ui.theme.WarningLight
import org.jetbrains.compose.resources.painterResource

/**
 * Piezas visuales compartidas por las pantallas del flujo de reportes de
 * incidentes — evita repetir el mismo header/badge con distinto padding en
 * cada archivo. Sigue el lenguaje visual real del resto de la app (íconos de
 * línea en `Res.drawable`, no glifos de texto ni un emoji-círculo por cada
 * elemento — ver `left_arrow`/`camera`/`gallery` en `CreatePapeletaScreen`, o
 * el header con `Res.drawable.notification` de `AppHeader`) en vez del
 * lenguaje anterior de este módulo (círculos de color repetidos en cada
 * sección, glifos Unicode como "←"/"›"/"✕" a modo de ícono).
 */

/** Círculo de color con un emoji adentro. Reservado para momentos puntuales (diálogos, hero de pantalla) — no para decorar cada fila. */
@Composable
fun EmojiBadge(
    emoji: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    background: Color = Brand100,
    fontSize: TextUnit = 20.sp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = fontSize)
    }
}

/** Pastilla de estado (texto + fondo semántico) — mismo patrón que ProductBadge del catálogo. */
@Composable
fun StatusPill(text: String, background: Color, foreground: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = foreground
        )
    }
}

/** Encabezado consistente: flecha "volver" con el mismo asset que el resto de la app (opcional) + título + subtítulo opcional. */
@Composable
fun IncidentTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Image(
                painter = painterResource(Res.drawable.left_arrow),
                contentDescription = "Volver",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onBack
                    )
                    .padding(11.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Brand900)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = NeutralGray500)
            }
        }
        trailing?.invoke()
    }
}

/**
 * Encabezado de sección dentro de un formulario: título + subtítulo opcional.
 * [leading] es un slot opcional para un ícono/badge antes del título (p. ej.
 * un círculo de color con un ícono adentro) — sin ícono decorativo por
 * defecto, para no repetir el patrón en cada sección que no lo necesite.
 */
@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (leading != null) {
            leading()
            Spacer(Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NeutralGray900)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = NeutralGray500)
            }
        }
        trailing?.invoke()
    }
}

enum class AlertTone { Error, Warning, Success }

/** Caja de alerta (error/warning/success) con texto — reemplaza texto de color suelto. */
@Composable
fun AlertBanner(
    text: String,
    modifier: Modifier = Modifier,
    tone: AlertTone = AlertTone.Error,
    trailing: (@Composable () -> Unit)? = null
) {
    val (bg, fg) = when (tone) {
        AlertTone.Error -> ErrorLight to ErrorDark
        AlertTone.Warning -> WarningLight to WarningDark
        AlertTone.Success -> SuccessLight to SuccessDark
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = fg,
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}
