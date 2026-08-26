package com.adt.adtclient.feature.vehiclehome.presentation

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.adt.adtclient.core.ui.components.AppHeader
import com.adt.adtclient.core.ui.theme.ErrorBg
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.SuccessDark
import com.adt.adtclient.core.ui.theme.SuccessLight
import com.adt.adtclient.core.ui.theme.WarningDark
import com.adt.adtclient.core.ui.theme.WarningLight
import com.adt.adtclient.domain.model.Installment
import com.adt.adtclient.domain.model.InstallmentStatus
import com.adt.adtclient.domain.model.LateFeeStatus
import com.adt.adtclient.domain.model.Loan

/**
 * Historial/cronograma completo de cuotas — destino de la fila "Pagos
 * realizados y próximos" del `CreditCard` (spec 3.1, quedaba en TODO tras el
 * resto del flujo de pago). Pantalla NUEVA (feature/vehiclehome), reusa solo
 * los datos ya presentes en `Loan.installments` — sin nuevo llamado a red.
 *
 * Originalmente las dos secciones (Próximos/Realizados) iban apiladas en un
 * solo scroll — con créditos de 100+ cuotas eso obligaba a un scroll enorme
 * para pasar de una a otra, así que se cambió a tabs (pedido explícito del
 * usuario, 2026-08-23).
 */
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

@Composable
fun PaymentHistoryScreen(
    loan: Loan,
    customerName: String,
    unreadCount: Int,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val realizados = loan.installments
        .filter { it.status == InstallmentStatus.PAID }
        .sortedByDescending { it.paidAt ?: it.dueDate }
    val proximos = loan.installments
        .filterNot { it.status == InstallmentStatus.PAID }
        .sortedBy { it.dueDate }

    // Próximos por defecto: es la lista accionable (incluye mora), la que el
    // usuario más necesita ver apenas entra.
    var tabProximos by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize()) {
        AppHeader(customerName = customerName, onNotificationsClick = onNotificationsClick, onProfileClick = onProfileClick, isDark = true, unreadCount = unreadCount)

        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(4.dp))
            Text("Pagos realizados y próximos", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900)
            Text(
                "Cronograma completo del crédito — ${loan.cuotasPagadas} de ${loan.cuotaTotal} cuotas pagadas",
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGray600
            )
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(NeutralGray200).padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HistoryTabButton("Próximos (${proximos.size})", seleccionado = tabProximos, modifier = Modifier.weight(1f)) { tabProximos = true }
                HistoryTabButton("Realizados (${realizados.size})", seleccionado = !tabProximos, modifier = Modifier.weight(1f)) { tabProximos = false }
            }
        }

        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            val cuotas = if (tabProximos) proximos else realizados
            val vacioTexto = if (tabProximos) "No hay cuotas pendientes." else "Todavía no hay pagos registrados."
            if (cuotas.isEmpty()) {
                Text(vacioTexto, style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
            } else {
                cuotas.forEach { cuota -> InstallmentRow(cuota = cuota, currency = loan.currency) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun HistoryTabButton(label: String, seleccionado: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (seleccionado) NeutralWhite else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (seleccionado) PurpleAccent else NeutralGray600
        )
    }
}

@Composable
private fun InstallmentRow(cuota: Installment, currency: String) {
    val moneda = currency.ifBlank { "S/" }
    val (etiqueta, colorTexto, colorFondo) = when (cuota.status) {
        InstallmentStatus.PAID -> Triple("Pagado", SuccessDark, SuccessLight)
        InstallmentStatus.PENDING -> Triple("Pendiente", NeutralGray600, NeutralGray200)
        InstallmentStatus.OVERDUE -> Triple("En mora", ErrorDark, ErrorBg)
        InstallmentStatus.DEFERRED -> Triple("Diferido", WarningDark, WarningLight)
    }
    val montoMostrado = if (cuota.status == InstallmentStatus.OVERDUE && cuota.totalConMora > 0.0) cuota.totalConMora else cuota.amount

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(NeutralWhite)
            .border(width = 1.dp, color = NeutralGray200, shape = RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Cuota ${cuota.number}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = NeutralGray900)
            Text(
                if (cuota.status == InstallmentStatus.PAID && cuota.paidAt != null) "Pagado el ${cuota.paidAt}" else "Vence ${cuota.dueDate}",
                style = MaterialTheme.typography.labelSmall,
                color = NeutralGray600
            )
            if (cuota.lateFeeStatus == LateFeeStatus.PENDING && cuota.lateFee > 0.0) {
                Text("Incluye mora $moneda ${formatearMonto(cuota.lateFee)}", style = MaterialTheme.typography.labelSmall, color = ErrorDark)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("$moneda ${formatearMonto(montoMostrado)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
            Spacer(Modifier.height(4.dp))
            Box(modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(colorFondo).padding(horizontal = 8.dp, vertical = 2.dp)) {
                Text(etiqueta, style = MaterialTheme.typography.labelSmall, color = colorTexto, fontWeight = FontWeight.Bold)
            }
        }
    }
}
