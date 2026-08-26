package com.adt.adtclient.feature.vehiclehome.presentation

import adtclient.composeapp.generated.resources.Res
import adtclient.composeapp.generated.resources.call
import adtclient.composeapp.generated.resources.google_docs
import adtclient.composeapp.generated.resources.license_plate
import adtclient.composeapp.generated.resources.limited_offer
import adtclient.composeapp.generated.resources.location
import adtclient.composeapp.generated.resources.money_bag
import adtclient.composeapp.generated.resources.secure
import adtclient.composeapp.generated.resources.wrench
import androidx.compose.animation.Crossfade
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.ui.components.ShimmerBox
import com.adt.adtclient.core.ui.components.ShimmerEffect
import com.adt.adtclient.core.ui.theme.ErrorBg
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.PurpleDark900
import com.adt.adtclient.core.ui.theme.PurpleLight
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.domain.model.Loan
import com.adt.adtclient.domain.model.overdueCount
import org.jetbrains.compose.resources.painterResource

/**
 * Nueva pantalla "Mi Vehículo" (2026-08-23) — reemplaza el destino del card
 * "Mi Vehículo" del dashboard (antes iba a `MiVehiculoScreen`/`DOCUMENTS`).
 * Pedido explícito del usuario, a partir de un prompt-spec ("GestiMoto —
 * Rediseño de Home y flujo de pago"): pantalla enteramente NUEVA, no se
 * reusa ninguna pantalla existente (ni `MiVehiculoScreen` ni `LoanScreen`) —
 * solo se reutiliza lógica/datos ya existentes donde tenía sentido:
 * `Loan`/`Installment` (domain), `InstallmentRepository.registerPayment` +
 * sus tipos (data), y `Shimmer*` (componentes compartidos, no pantallas).
 * Ver [[home_redesign_context]] para el resto del historial de este
 * dashboard.
 *
 * Header: `BackHeader` (solo flecha de volver, 2026-08-24, pedido explícito
 * — ya no `AppHeader`/avatar/nombre/notificaciones, esta pantalla se alcanza
 * desde el card "Mi Vehículo" del dashboard, no es un tab de nivel superior).
 *
 * Estructura (spec sección 1): header + [CreditCard] ("Mi crédito") +
 * [VehicleGrid] ("Mi vehículo") + [BenefitsBanner] ("Beneficios", nuevo).
 */
@Composable
fun VehicleHomeScreen(
    loan: Loan?,
    isLoading: Boolean,
    onBack: () -> Unit,
    onPagarClick: () -> Unit,
    onVerPagosClick: () -> Unit,
    onDocumentosClick: () -> Unit,
    onPapeletasClick: () -> Unit,
    onMantenimientoClick: () -> Unit,
    onUbicacionClick: () -> Unit,
    onCuentaAutorizadaClick: () -> Unit,
    onAtencionClienteClick: () -> Unit,
    onBeneficiosClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Pedido explícito del usuario (2026-08-24): esta pantalla (la que
        // tiene el card de la deuda/crédito) tampoco debe mostrar avatar,
        // nombre ni notificaciones — solo un botón de volver. Mismo
        // `BackHeader` ya usado en Beneficios y en el resto de sub-pantallas
        // de "Mi Vehículo".
        BackHeader(onBack = onBack)

        Crossfade(targetState = isLoading || loan == null, label = "vehicle_home_loading") { loading ->
            if (loading || loan == null) {
                VehicleHomeSkeleton()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Spacer(Modifier.height(4.dp))
                    CreditCard(loan = loan, onPagarClick = onPagarClick, onVerPagosClick = onVerPagosClick)
                    // Beneficios antes de "Mi vehículo" — pedido explícito del
                    // usuario (2026-08-23), antes iba después del grid.
                    BenefitsBanner(onClick = onBeneficiosClick)
                    VehicleGrid(
                        onDocumentosClick = onDocumentosClick,
                        onPapeletasClick = onPapeletasClick,
                        onMantenimientoClick = onMantenimientoClick,
                        onUbicacionClick = onUbicacionClick,
                        onCuentaAutorizadaClick = onCuentaAutorizadaClick,
                        onAtencionClienteClick = onAtencionClienteClick
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

/** Formatea un monto en soles sin depender de NumberFormat (no disponible igual en todos los targets KMP). */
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
 * Card "Crédito disponible" (spec 3.1/3.2) — dos variantes según
 * `loan.cuotasRetrasadas > 0` (estado en mora). Reusa directamente los
 * campos ya expuestos por el dominio `Loan` (cuotaTotal, cuotasPagadas,
 * montoCuotaPendiente, montoCuotasRetrasadas, totalPendienteCobrar,
 * paidPercentage) — el backend ya calcula todo esto, no se duplica lógica.
 */
@Composable
fun CreditCard(loan: Loan, onPagarClick: () -> Unit, onVerPagosClick: () -> Unit, modifier: Modifier = Modifier) {
    val enMora = loan.cuotasRetrasadas > 0 || loan.overdueCount > 0
    val montoPrincipal = if (enMora) loan.totalPendienteCobrar.takeIf { it > 0.0 } ?: (loan.montoCuotasRetrasadas + loan.montoCuotaPendiente) else loan.montoCuotaPendiente
    val colorMonto = if (enMora) ErrorDark else NeutralGray900
    val colorBarra = if (enMora) ErrorDark else SuccessDark

    Card(
        // Toda la card navega al detalle de pagos (PaymentHistoryScreen) —
        // reemplaza a la fila "Pagos realizados y próximos" que tenía antes
        // (pedido explícito del usuario, 2026-08-23). El botón "Pagar" de
        // abajo sigue siendo su propio target de click independiente: un
        // `clickable` interno (el `Button`) intercepta el toque en sus
        // propios límites antes de que llegue al `clickable` de la Card.
        modifier = modifier.fillMaxWidth().clickable(onClick = onVerPagosClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = NeutralWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, NeutralGray200)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(Res.drawable.money_bag),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Crédito disponible", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = NeutralGray600, modifier = Modifier.weight(1f))
                if (enMora) {
                    Box(
                        modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(ErrorBg).padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text("Retrasado", style = MaterialTheme.typography.labelSmall, color = ErrorDark, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(8.dp))
                }
                // Chevron arriba a la derecha — indica que toda la card es
                // clickeable hacia el detalle de pagos (antes era una fila
                // aparte más abajo, "Pagos realizados y próximos").
                Text("›", style = MaterialTheme.typography.titleMedium, color = NeutralGray500)
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = "${loan.currency.ifBlank { "S/" }} ${formatearMonto(montoPrincipal)}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colorMonto
            )
            Text(
                text = if (enMora) "total a pagar" else "próximo pago",
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGray600
            )

            Spacer(Modifier.height(4.dp))
            Text(
                text = "Cuota ${(loan.cuotasPagadas + 1).coerceAtMost(loan.cuotaTotal.coerceAtLeast(1))} de ${loan.cuotaTotal}",
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGray600
            )

            if (enMora) {
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Cuotas retrasadas", style = MaterialTheme.typography.labelSmall, color = NeutralGray600)
                        Text("${loan.currency.ifBlank { "S/" }} ${formatearMonto(loan.montoCuotasRetrasadas)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = ErrorDark)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Cuota actual", style = MaterialTheme.typography.labelSmall, color = NeutralGray600)
                        Text("${loan.currency.ifBlank { "S/" }} ${formatearMonto(loan.montoCuotaPendiente)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { (loan.paidPercentage / 100.0).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = colorBarra,
                trackColor = NeutralGray200
            )

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onPagarClick,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (enMora) ErrorDark else PurpleAccent)
            ) {
                Text(
                    if (enMora) "Pagar ahora · ${loan.currency.ifBlank { "S/" }} ${formatearMonto(montoPrincipal)}" else "Pagar cuota",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

private data class VehicleGridEntry(val titulo: String, val subtitulo: String?, val icono: org.jetbrains.compose.resources.DrawableResource, val onClick: () -> Unit)

/** Grid "Mi vehículo" (spec 3.3) — cards 2×N de igual dimensión (ver [[vehiclehome_payment_flow]]). */
@Composable
fun VehicleGrid(
    onDocumentosClick: () -> Unit,
    onPapeletasClick: () -> Unit,
    onMantenimientoClick: () -> Unit,
    onUbicacionClick: () -> Unit,
    onCuentaAutorizadaClick: () -> Unit,
    onAtencionClienteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // "Papeletas" tenía una entrada dentro de Documentos ("Ver papeletas") —
    // se sacó de ahí (2026-08-23, pedido explícito del usuario) y pasó a ser
    // su propio ítem acá, junto a Documentos — 6 items ahora, grid 2×3 parejo
    // (ya no hace falta el Spacer de relleno que necesitaba la fila impar).
    val items = listOf(
        VehicleGridEntry("Documentos", "SOAT y tarjeta de propiedad", Res.drawable.google_docs, onDocumentosClick),
        VehicleGridEntry("Papeletas", "Historial de infracciones", Res.drawable.license_plate, onPapeletasClick),
        VehicleGridEntry("Mantenimiento", "Historial técnico TVS", Res.drawable.wrench, onMantenimientoClick),
        VehicleGridEntry("Ubicación GPS", "Rastreo en tiempo real", Res.drawable.location, onUbicacionClick),
        VehicleGridEntry("Cuenta autorizada", null, Res.drawable.secure, onCuentaAutorizadaClick),
        VehicleGridEntry("Atención al cliente", null, Res.drawable.call, onAtencionClienteClick)
    )

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Mi vehículo", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)

        items.chunked(2).forEach { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                fila.forEach { item -> VehicleGridCell(item, Modifier.weight(1f)) }
                // Fila impar (5 items): un Spacer con el mismo weight mantiene el
                // ancho de la última card idéntico al resto en vez de estirarse
                // a todo el ancho de la fila.
                if (fila.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun VehicleGridCell(item: VehicleGridEntry, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(NeutralWhite)
            .border(width = 1.dp, color = NeutralGray200, shape = RoundedCornerShape(16.dp))
            .clickable(onClick = item.onClick)
            .padding(14.dp)
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(PurpleLight),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(item.icono),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                colorFilter = ColorFilter.tint(PurpleAccent)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(item.titulo, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
        if (item.subtitulo != null) {
            Spacer(Modifier.height(2.dp))
            Text(item.subtitulo, style = MaterialTheme.typography.labelSmall, color = NeutralGray600)
        }
    }
}

/** Banner "Beneficios para tu moto" (spec 3.4, funcionalidad nueva) — borde punteado + badge "nuevo", sin usar color de alerta (es contenido informativo, no un estado). */
@Composable
fun BenefitsBanner(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(NeutralWhite)
            .dashedBorder(color = NeutralGray300, cornerRadius = 18.dp)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(PurpleLight),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.limited_offer),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    colorFilter = ColorFilter.tint(PurpleAccent)
                )
            }
            Spacer(Modifier.width(10.dp))
            Text("Beneficios para tu moto", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NeutralGray900, modifier = Modifier.weight(1f))
            Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(PurpleLight).padding(horizontal = 8.dp, vertical = 3.dp)) {
                Text("nuevo", style = MaterialTheme.typography.labelSmall, color = PurpleAccent, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Talleres aliados, asistencia vial y recompensas por buen pago.",
            style = MaterialTheme.typography.bodySmall,
            color = NeutralGray600
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Ver beneficios", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = PurpleAccent, modifier = Modifier.weight(1f))
            Text("›", style = MaterialTheme.typography.titleMedium, color = PurpleAccent)
        }
    }
}

/** Borde punteado simple — no hay un `Modifier.dashedBorder` en el proyecto, se construye acá con `drawWithContent`+`PathEffect` (spec 3.4: diferenciar el banner de beneficios sin usar color de alerta). */
private fun Modifier.dashedBorder(
    color: androidx.compose.ui.graphics.Color,
    cornerRadius: androidx.compose.ui.unit.Dp,
    strokeWidth: androidx.compose.ui.unit.Dp = 1.5.dp
): Modifier = this.then(
    Modifier.drawWithContent {
        drawContent()
        drawRoundRect(
            color = color,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = strokeWidth.toPx(),
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
        )
    }
)

/** Skeleton de carga — misma geometría aproximada del contenido real (card + grid + banner), reusa las primitivas ya existentes en `core/ui/components/Shimmer.kt`. */
@Composable
private fun VehicleHomeSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Spacer(Modifier.height(4.dp))
        // Misma geometría/orden que el contenido real: CreditCard (más alta
        // ahora, sin la fila "Pagos realizados"), Beneficios, luego el grid
        // 2×N de 5 celdas (2+2+1, ver VehicleGrid) — evita el salto visual
        // al pasar de skeleton a contenido real.
        ShimmerBox(modifier = Modifier.fillMaxWidth(), height = 230.dp, shape = RoundedCornerShape(20.dp))
        ShimmerBox(modifier = Modifier.fillMaxWidth(), height = 130.dp, shape = RoundedCornerShape(18.dp))
        ShimmerEffect { brush ->
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f).height(96.dp).clip(RoundedCornerShape(16.dp)).background(brush))
                    Box(modifier = Modifier.weight(1f).height(96.dp).clip(RoundedCornerShape(16.dp)).background(brush))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f).height(96.dp).clip(RoundedCornerShape(16.dp)).background(brush))
                    Box(modifier = Modifier.weight(1f).height(96.dp).clip(RoundedCornerShape(16.dp)).background(brush))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(modifier = Modifier.weight(1f).height(96.dp).clip(RoundedCornerShape(16.dp)).background(brush))
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
