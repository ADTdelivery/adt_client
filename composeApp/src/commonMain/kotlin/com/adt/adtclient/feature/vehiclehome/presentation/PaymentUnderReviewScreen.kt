package com.adt.adtclient.feature.vehiclehome.presentation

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.WarningDark
import com.adt.adtclient.core.ui.theme.WarningLight

/**
 * Reporte del voucher enviado — para pasar de [AttachVoucherScreen] a
 * [PaymentUnderReviewScreen] (spec 3.7) sin serializar el objeto completo en
 * argumentos de navegación, mismo patrón que `selectedReporteDetalle`/
 * `evidenciaCapturada` en `App.kt` (estado compartido por fuera de la ruta).
 */
data class VoucherReportSummary(
    val montoReportado: Double,
    val currency: String,
    val numeroOperacion: String,
    val fechaHora: String,
    val cuotasReportadas: List<Int>,
    val voucherImagePath: String
)

private fun formatearMonto(monto: Double): String {
    val entero = monto.toLong()
    val decimales = ((monto - entero) * 100).toLong().let { if (it < 0) -it else it }
    val conMiles = buildString {
        val s = entero.toString()
        s.forEachIndexed { i, c ->
            if (i > 0 && (s.length - i) % 3 == 0) append(',')
            append(c)
        }
    }
    return "$conMiles.${decimales.toString().padStart(2, '0')}"
}

/**
 * Pantalla final "Voucher enviado / en revisión" (spec 3.7). Deliberadamente
 * NO usa un ícono de check verde — el pago todavía no está confirmado del
 * lado del equipo de cobranzas, solo reportado.
 */
@Composable
fun PaymentUnderReviewScreen(summary: VoucherReportSummary, onVolverInicio: () -> Unit) {
    val moneda = summary.currency.ifBlank { "S/" }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(48.dp))
        Box(
            modifier = Modifier.size(72.dp).clip(CircleShape).background(WarningLight),
            contentAlignment = Alignment.Center
        ) {
            Text("⏳", fontSize = 32.sp)
        }
        Spacer(Modifier.height(20.dp))
        Text("Voucher enviado", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            "Verificaremos tu pago en las próximas horas",
            style = MaterialTheme.typography.bodyMedium,
            color = NeutralGray600,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(28.dp))
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(NeutralWhite).padding(18.dp)
        ) {
            Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(WarningLight).padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text("En revisión", style = MaterialTheme.typography.labelSmall, color = WarningDark, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
            DetalleFila("Monto reportado", "$moneda ${formatearMonto(summary.montoReportado)}")
            DetalleFila("N° de operación", summary.numeroOperacion)
            DetalleFila("Fecha y hora", summary.fechaHora)
            DetalleFila("Cuotas reportadas", summary.cuotasReportadas.joinToString(", ") { "Cuota $it" })
            Spacer(Modifier.height(4.dp))
            Text(
                "Ver imagen del voucher",
                style = MaterialTheme.typography.bodySmall,
                color = PurpleAccent,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { /* TODO: abrir el voucher a pantalla completa cuando haya un visor de imágenes genérico */ }
            )
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "Te notificaremos apenas se confirme tu pago, o si hay algún problema con el voucher.",
            style = MaterialTheme.typography.labelSmall,
            color = NeutralGray600,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.weight(1f))
        Button(
            onClick = onVolverInicio,
            modifier = Modifier.fillMaxWidth().height(48.dp).padding(bottom = 24.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
        ) {
            Text("Volver al inicio", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DetalleFila(label: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
        Text(valor, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = NeutralGray900, textAlign = TextAlign.End)
    }
}
