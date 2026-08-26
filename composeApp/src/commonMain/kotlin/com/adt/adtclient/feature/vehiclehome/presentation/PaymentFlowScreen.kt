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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adt.adtclient.core.ui.components.AppHeader
import com.adt.adtclient.core.ui.theme.ErrorBg
import com.adt.adtclient.core.ui.theme.ErrorDark
import com.adt.adtclient.core.ui.theme.NeutralGray200
import com.adt.adtclient.core.ui.theme.NeutralGray300
import com.adt.adtclient.core.ui.theme.NeutralGray500
import com.adt.adtclient.core.ui.theme.NeutralGray600
import com.adt.adtclient.core.ui.theme.NeutralGray900
import com.adt.adtclient.core.ui.theme.NeutralWhite
import com.adt.adtclient.core.ui.theme.PurpleAccent
import com.adt.adtclient.core.ui.theme.PurpleLight
import com.adt.adtclient.domain.model.Installment
import com.adt.adtclient.domain.model.InstallmentStatus
import com.adt.adtclient.domain.model.Loan
import com.adt.adtclient.domain.usecase.CalcularCoberturaCuotasUseCase
import com.adt.adtclient.feature.loan.presentation.upload.EstadoPago
import com.adt.adtclient.feature.loan.presentation.upload.InstallmentDistribuida
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Pantalla de pago (spec 3.5) — selector de 3 pestañas: Cuota actual /
 * Adelantar / Atrasadas. Pantalla NUEVA (feature/vehiclehome), no reusa
 * `UploadDocumentScreen` — solo reutiliza sus TIPOS de datos
 * (`InstallmentDistribuida`/`EstadoPago`) vía [[CalcularCoberturaCuotasUseCase]]
 * (función pura de dominio, no la pantalla ni el ViewModel viejo).
 */

enum class PaymentTab(val label: String) {
    CUOTA_ACTUAL("Cuota actual"),
    ADELANTAR("Adelantar"),
    ATRASADAS("Atrasadas")
}

enum class ModoAdelanto { CUOTAS_EXACTAS, MONTO_LIBRE }

data class PaymentFlowUiState(
    val loan: Loan? = null,
    val tabSeleccionado: PaymentTab = PaymentTab.CUOTA_ACTUAL,
    val modoAdelanto: ModoAdelanto = ModoAdelanto.CUOTAS_EXACTAS,
    val cantidadCuotasExactas: Int = 1,
    val montoLibreTexto: String = "",
    val cuotasSeleccionadasIds: Set<Int> = emptySet()
) {
    val cuotaActual: Installment?
        get() = loan?.installments?.filter { it.status == InstallmentStatus.PENDING }?.minByOrNull { it.dueDate }

    val cuotasElegiblesCount: Int
        get() = loan?.installments?.count { it.status == InstallmentStatus.PENDING || it.status == InstallmentStatus.OVERDUE } ?: 0

    val distribucionAdelanto: List<InstallmentDistribuida>
        get() {
            val installments = loan?.installments ?: return emptyList()
            return when (modoAdelanto) {
                ModoAdelanto.CUOTAS_EXACTAS -> CalcularCoberturaCuotasUseCase.porCantidadCuotas(cantidadCuotasExactas, installments)
                ModoAdelanto.MONTO_LIBRE -> {
                    val monto = montoLibreTexto.toDoubleOrNull() ?: return emptyList()
                    CalcularCoberturaCuotasUseCase.porMontoLibre(monto, installments)
                }
            }
        }

    val cuotasEnMora: List<Installment> get() = loan?.let { CalcularCoberturaCuotasUseCase.cuotasEnMora(it.installments) } ?: emptyList()
    val proximaCuotaOpcional: Installment? get() = loan?.let { CalcularCoberturaCuotasUseCase.proximaCuotaPendiente(it.installments) }
    val filasAtrasadas: List<Installment> get() = cuotasEnMora + listOfNotNull(proximaCuotaOpcional)

    val totalAtrasadas: Double
        get() = CalcularCoberturaCuotasUseCase.totalDeSeleccion(filasAtrasadas.filter { it.number in cuotasSeleccionadasIds })

    // Regla de validación (spec 3.5/4): sin selección, no se puede pagar — pendiente de implementar según el mockup, ahora sí implementada acá.
    val puedeConfirmarAtrasadas: Boolean get() = cuotasSeleccionadasIds.isNotEmpty()
}

class PaymentFlowViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(PaymentFlowUiState())
    val uiState: StateFlow<PaymentFlowUiState> = _uiState.asStateFlow()

    fun setLoan(loan: Loan) {
        if (_uiState.value.loan?.id == loan.id) return
        val moraIds = CalcularCoberturaCuotasUseCase.cuotasEnMora(loan.installments).map { it.number }.toSet()
        _uiState.value = _uiState.value.copy(loan = loan, cuotasSeleccionadasIds = moraIds)
    }

    fun onTabSelected(tab: PaymentTab) {
        _uiState.value = _uiState.value.copy(tabSeleccionado = tab)
    }

    fun onModoAdelantoChanged(modo: ModoAdelanto) {
        _uiState.value = _uiState.value.copy(modoAdelanto = modo)
    }

    fun onCantidadCuotasChanged(delta: Int) {
        val max = _uiState.value.cuotasElegiblesCount.coerceAtLeast(1)
        val nueva = (_uiState.value.cantidadCuotasExactas + delta).coerceIn(1, max)
        _uiState.value = _uiState.value.copy(cantidadCuotasExactas = nueva)
    }

    fun onMontoLibreChanged(texto: String) {
        val regex = Regex("^\\d*\\.?\\d*$")
        if (regex.matches(texto)) _uiState.value = _uiState.value.copy(montoLibreTexto = texto)
    }

    fun onToggleCuotaSeleccionada(number: Int) {
        val actuales = _uiState.value.cuotasSeleccionadasIds.toMutableSet()
        if (!actuales.add(number)) actuales.remove(number)
        _uiState.value = _uiState.value.copy(cuotasSeleccionadasIds = actuales)
    }
}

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
fun PaymentFlowScreen(
    loan: Loan,
    viewModel: PaymentFlowViewModel,
    customerName: String,
    unreadCount: Int,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onContinuar: (cuotas: List<InstallmentDistribuida>, total: Double) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(loan.id) { viewModel.setLoan(loan) }

    Column(modifier = Modifier.fillMaxSize()) {
        AppHeader(customerName = customerName, onNotificationsClick = onNotificationsClick, onProfileClick = onProfileClick, isDark = true, unreadCount = unreadCount)

        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            Text("Pagar cuota", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = NeutralGray900)
            Spacer(Modifier.height(16.dp))

            PaymentTabSelector(
                seleccionado = state.tabSeleccionado,
                hayMora = state.cuotasEnMora.isNotEmpty(),
                onSelected = viewModel::onTabSelected
            )
            Spacer(Modifier.height(20.dp))

            when (state.tabSeleccionado) {
                PaymentTab.CUOTA_ACTUAL -> CurrentInstallmentPanel(
                    cuota = state.cuotaActual,
                    currency = loan.currency,
                    onPagar = { cuota ->
                        val distribucion = InstallmentDistribuida(cuota, cuota.amount, 0.0, EstadoPago.PAGADO)
                        onContinuar(listOf(distribucion), cuota.amount)
                    }
                )
                PaymentTab.ADELANTAR -> AdvancePaymentPanel(
                    state = state,
                    currency = loan.currency,
                    onModoChanged = viewModel::onModoAdelantoChanged,
                    onCantidadDelta = viewModel::onCantidadCuotasChanged,
                    onMontoChanged = viewModel::onMontoLibreChanged,
                    onContinuar = {
                        val distribucion = state.distribucionAdelanto
                        onContinuar(distribucion, distribucion.sumOf { it.montoPagado })
                    }
                )
                PaymentTab.ATRASADAS -> OverdueInstallmentsPanel(
                    filas = state.filasAtrasadas,
                    seleccionadas = state.cuotasSeleccionadasIds,
                    total = state.totalAtrasadas,
                    currency = loan.currency,
                    puedeConfirmar = state.puedeConfirmarAtrasadas,
                    onToggle = viewModel::onToggleCuotaSeleccionada,
                    onPagar = {
                        val seleccion = state.filasAtrasadas.filter { it.number in state.cuotasSeleccionadasIds }
                        val distribucion = seleccion.map { cuota ->
                            val mora = if (cuota.lateFeeStatus == com.adt.adtclient.domain.model.LateFeeStatus.PENDING) cuota.lateFee else 0.0
                            val total = if (cuota.totalConMora > 0.0) cuota.totalConMora else cuota.amount + mora
                            InstallmentDistribuida(cuota, total, 0.0, EstadoPago.PAGADO)
                        }
                        onContinuar(distribucion, state.totalAtrasadas)
                    }
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PaymentTabSelector(seleccionado: PaymentTab, hayMora: Boolean, onSelected: (PaymentTab) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(NeutralGray200).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PaymentTab.entries.forEach { tab ->
            val activo = tab == seleccionado
            val esAtrasadasConMora = tab == PaymentTab.ATRASADAS && hayMora
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        when {
                            activo && esAtrasadasConMora -> ErrorDark
                            activo -> NeutralWhite
                            else -> androidx.compose.ui.graphics.Color.Transparent
                        }
                    )
                    .clickable { onSelected(tab) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    tab.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = when {
                        activo && esAtrasadasConMora -> NeutralWhite
                        activo -> NeutralGray900
                        esAtrasadasConMora -> ErrorDark
                        else -> NeutralGray600
                    }
                )
            }
        }
    }
}

@Composable
private fun CurrentInstallmentPanel(cuota: Installment?, currency: String, onPagar: (Installment) -> Unit) {
    if (cuota == null) {
        Text("No hay cuotas pendientes por pagar.", style = MaterialTheme.typography.bodyMedium, color = NeutralGray600)
        return
    }
    val moneda = currency.ifBlank { "S/" }
    Column(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(NeutralWhite).border(1.dp, NeutralGray200, RoundedCornerShape(18.dp)).padding(20.dp)
    ) {
        Text("Cuota ${cuota.number} · vence ${cuota.dueDate}", style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
        Spacer(Modifier.height(6.dp))
        Text("$moneda ${formatearMonto(cuota.amount)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = NeutralGray900)
        Spacer(Modifier.height(14.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Capital + interés", style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
            Text("$moneda ${formatearMonto(cuota.amount)}", style = MaterialTheme.typography.bodySmall, color = NeutralGray900)
        }
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { onPagar(cuota) },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
        ) {
            Text("Pagar $moneda ${formatearMonto(cuota.amount)}", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun AdvancePaymentPanel(
    state: PaymentFlowUiState,
    currency: String,
    onModoChanged: (ModoAdelanto) -> Unit,
    onCantidadDelta: (Int) -> Unit,
    onMontoChanged: (String) -> Unit,
    onContinuar: () -> Unit
) {
    val moneda = currency.ifBlank { "S/" }
    Column {
        // Toggle interno: Cuotas exactas / Monto libre
        Row(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(NeutralGray200).padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(ModoAdelanto.CUOTAS_EXACTAS to "Cuotas exactas", ModoAdelanto.MONTO_LIBRE to "Monto libre").forEach { (modo, label) ->
                val activo = modo == state.modoAdelanto
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (activo) NeutralWhite else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable { onModoChanged(modo) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (activo) NeutralGray900 else NeutralGray600)
                }
            }
        }
        Spacer(Modifier.height(16.dp))

        val distribucion = state.distribucionAdelanto
        val total = distribucion.sumOf { it.montoPagado }

        if (state.modoAdelanto == ModoAdelanto.CUOTAS_EXACTAS) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                StepperButton("–") { onCantidadDelta(-1) }
                Text(
                    "${state.cantidadCuotasExactas}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = NeutralGray900,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                StepperButton("+") { onCantidadDelta(1) }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "cuota" + if (state.cantidadCuotasExactas != 1) "s" else "",
                style = MaterialTheme.typography.bodySmall,
                color = NeutralGray600,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            if (distribucion.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    "Cubre las cuotas ${distribucion.joinToString(", ") { it.installment.number.toString() }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NeutralGray600,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        } else {
            OutlinedTextField(
                value = state.montoLibreTexto,
                onValueChange = onMontoChanged,
                label = { Text("Monto a pagar") },
                leadingIcon = { Text(moneda, color = NeutralGray600) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PurpleAccent)
            )
            if (distribucion.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(PurpleLight).padding(14.dp)) {
                    distribucion.forEach { item ->
                        Text(
                            "Cuota ${item.installment.number} (${if (item.estadoPago == EstadoPago.PAGADO) "completa" else "parcial"}) — $moneda ${formatearMonto(item.montoPagado)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralGray900
                        )
                    }
                    val ultima = distribucion.lastOrNull()
                    if (ultima != null && ultima.estadoPago == EstadoPago.PARCIAL) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "El saldo restante de la cuota ${ultima.installment.number} se ajusta al siguiente pago.",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeutralGray600
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Total", style = MaterialTheme.typography.bodyMedium, color = NeutralGray600)
            Text("$moneda ${formatearMonto(total)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onContinuar,
            enabled = distribucion.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent)
        ) {
            Text("Continuar", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun StepperButton(symbol: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(PurpleLight)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = PurpleAccent)
    }
}

@Composable
private fun OverdueInstallmentsPanel(
    filas: List<Installment>,
    seleccionadas: Set<Int>,
    total: Double,
    currency: String,
    puedeConfirmar: Boolean,
    onToggle: (Int) -> Unit,
    onPagar: () -> Unit
) {
    val moneda = currency.ifBlank { "S/" }
    val cantidadMora = filas.count { it.status == InstallmentStatus.OVERDUE }

    Column {
        if (cantidadMora > 0) {
            Row(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(ErrorBg).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⚠️", fontSize = 16.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "$cantidadMora cuota${if (cantidadMora != 1) "s" else ""} en mora · selecciona cuáles pagar",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = ErrorDark
                )
            }
            Spacer(Modifier.height(14.dp))
        }

        filas.forEach { cuota ->
            val enMora = cuota.status == InstallmentStatus.OVERDUE
            val mora = if (cuota.lateFeeStatus == com.adt.adtclient.domain.model.LateFeeStatus.PENDING) cuota.lateFee else 0.0
            val totalFila = if (cuota.totalConMora > 0.0) cuota.totalConMora else cuota.amount + mora
            val marcada = cuota.number in seleccionadas

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(NeutralWhite)
                    .border(1.dp, if (marcada) PurpleAccent else NeutralGray200, RoundedCornerShape(14.dp))
                    .clickable { onToggle(cuota.number) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = marcada,
                    onCheckedChange = { onToggle(cuota.number) },
                    colors = CheckboxDefaults.colors(checkedColor = PurpleAccent)
                )
                Spacer(Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Cuota ${cuota.number} | ${if (enMora) "En mora" else "Pendiente"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (enMora) ErrorDark else NeutralGray900
                    )
                    Text(cuota.dueDate, style = MaterialTheme.typography.labelSmall, color = NeutralGray600)
                    if (mora > 0.0) {
                        Text(
                            "Cuota $moneda ${formatearMonto(cuota.amount)}  +  Mora $moneda ${formatearMonto(mora)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ErrorDark
                        )
                    }
                }
                Text(
                    "$moneda ${formatearMonto(totalFila)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (enMora) ErrorDark else NeutralGray900
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.height(8.dp))
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(NeutralGray200.copy(alpha = 0.5f)).padding(16.dp)) {
            Text("${seleccionadas.size} cuota${if (seleccionadas.size != 1) "s" else ""} seleccionada${if (seleccionadas.size != 1) "s" else ""}", style = MaterialTheme.typography.bodySmall, color = NeutralGray600)
            Spacer(Modifier.height(4.dp))
            Text("Total a pagar: $moneda ${formatearMonto(total)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = NeutralGray900)
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onPagar,
            enabled = puedeConfirmar,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ErrorDark, disabledContainerColor = NeutralGray300)
        ) {
            Text("Pagar $moneda ${formatearMonto(total)}", fontWeight = FontWeight.SemiBold, color = NeutralWhite)
        }
    }
}
