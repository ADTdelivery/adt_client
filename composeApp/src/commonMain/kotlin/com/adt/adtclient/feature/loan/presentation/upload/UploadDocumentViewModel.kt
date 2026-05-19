package com.adt.adtclient.feature.loan.presentation.upload

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adt.adtclient.domain.model.Installment
import com.adt.adtclient.domain.model.InstallmentStatus
import com.adt.adtclient.domain.model.LateFeeStatus
import com.adt.adtclient.domain.repository.InstallmentRepository
import com.adt.adtclient.domain.repository.RegisterPaymentComprobanteInput
import com.adt.adtclient.domain.repository.RegisterPaymentInput
import com.adt.adtclient.domain.repository.RegisterPaymentInstallmentInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UploadDocumentViewModel(
    private val installmentRepository: InstallmentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UploadDocumentUiState())
    val uiState: StateFlow<UploadDocumentUiState> = _uiState.asStateFlow()

    private var allInstallments: List<Installment> = emptyList()

    fun setInstallments(installments: List<Installment>) {
        allInstallments = installments
        val currentAmount = _uiState.value.montoIngresado.toDoubleOrNull()
        if (currentAmount != null && currentAmount > 0.0) {
            val distribucion = distribuir(currentAmount, allInstallments)
            val totalAplicado = distribucion.sumOf { it.montoPagado }
            val saldoRestante = currentAmount - totalAplicado
            _uiState.value = _uiState.value.copy(
                distribucion = distribucion,
                saldoRestante = saldoRestante,
                esMontoExacto = distribucion.isNotEmpty() && distribucion.last().estadoPago == EstadoPago.PAGADO && saldoRestante == 0.0,
                hayExcedente = distribucion.isNotEmpty() && distribucion.last().estadoPago == EstadoPago.PAGADO && saldoRestante > 0.0,
                excedente = if (saldoRestante > 0.0) saldoRestante else 0.0,
                puedeConfirmar = computePuedeConfirmar(
                    _uiState.value.copy(
                        distribucion = distribucion,
                        saldoRestante = saldoRestante,
                        esMontoExacto = distribucion.isNotEmpty() && distribucion.last().estadoPago == EstadoPago.PAGADO && saldoRestante == 0.0,
                        hayExcedente = distribucion.isNotEmpty() && distribucion.last().estadoPago == EstadoPago.PAGADO && saldoRestante > 0.0,
                        excedente = if (saldoRestante > 0.0) saldoRestante else 0.0
                    )
                )
            )
        }
    }

    fun onMontoChanged(value: String) {
        val regex = Regex("^\\d*\\.?\\d*$")
        if (!regex.matches(value)) return

        if (value.isBlank() || value == "0" || value == "0." || value == ".") {
            val next = _uiState.value.copy(
                montoIngresado = value,
                distribucion = emptyList(),
                saldoRestante = 0.0,
                esMontoExacto = false,
                hayExcedente = false,
                excedente = 0.0,
                errMontoIngresado = if (value.isBlank()) null else "El monto debe ser mayor a cero"
            )
            _uiState.value = next.copy(puedeConfirmar = computePuedeConfirmar(next))
            return
        }

        val monto = value.toDoubleOrNull()
        val errMonto = if (monto != null && monto > 0.0) null else "El monto debe ser mayor a cero"

        if (monto == null || monto <= 0.0) {
            val next = _uiState.value.copy(
                montoIngresado = value,
                distribucion = emptyList(),
                saldoRestante = 0.0,
                esMontoExacto = false,
                hayExcedente = false,
                excedente = 0.0,
                errMontoIngresado = errMonto
            )
            _uiState.value = next.copy(puedeConfirmar = computePuedeConfirmar(next))
            return
        }

        val distribucion = distribuir(monto, allInstallments)
        val totalAplicado = distribucion.sumOf { it.montoPagado }
        val saldoRestante = monto - totalAplicado
        val montoExacto = distribucion.isNotEmpty() && distribucion.last().estadoPago == EstadoPago.PAGADO && saldoRestante == 0.0
        val hayExcedente = distribucion.isNotEmpty() && distribucion.last().estadoPago == EstadoPago.PAGADO && saldoRestante > 0.0

        val next = _uiState.value.copy(
            montoIngresado = value,
            distribucion = distribucion,
            saldoRestante = saldoRestante,
            esMontoExacto = montoExacto,
            hayExcedente = hayExcedente,
            excedente = if (hayExcedente) saldoRestante else 0.0,
            errMontoIngresado = errMonto
        )
        _uiState.value = next.copy(puedeConfirmar = computePuedeConfirmar(next))
    }

    fun onComentarioChanged(value: String) {
        val next = _uiState.value.copy(comentario = value)
        _uiState.value = next.copy(puedeConfirmar = computePuedeConfirmar(next))
    }

    fun addOrUpdateComprobante(numeroOperacion: String, imagePath: String, index: Int? = null) {
        val current = _uiState.value.comprobantes.toMutableList()
        val item = ComprobanteItem(
            numeroOperacion = numeroOperacion.trim(),
            imagePath = imagePath
        )

        if (index != null && index in current.indices) {
            current[index] = item
        } else {
            current.add(item)
        }

        updateComprobantes(current)
    }

    fun removeComprobante(index: Int) {
        val current = _uiState.value.comprobantes.toMutableList()
        if (index !in current.indices) return
        current.removeAt(index)
        updateComprobantes(current)
    }

    private fun updateComprobantes(comprobantes: List<ComprobanteItem>) {
        val primary = comprobantes.firstOrNull()
        val next = _uiState.value.copy(
            comprobantes = comprobantes,
            numeroOperacion = primary?.numeroOperacion ?: "",
            comprobante = primary?.imagePath ?: "",
            errNumeroOperacion = if (primary == null) null else if (primary.numeroOperacion.isBlank()) "Ingresa el numero de operacion" else null
        )
        _uiState.value = next.copy(puedeConfirmar = computePuedeConfirmar(next))
    }

    fun confirmPayment(creditoId: String, comprobantesBase64: List<ComprobanteBase64Item>) {
        val state = _uiState.value
        val primaryNumeroOperacion = comprobantesBase64.firstOrNull()?.numeroOperacion ?: state.numeroOperacion
        val montoTotal = state.distribucion.sumOf { it.montoPagado }
        val cuotas = state.distribucion.map { item ->
            val mora = if (item.installment.lateFeeStatus == LateFeeStatus.PENDING) item.installment.lateFee else 0.0
            RegisterPaymentInstallmentInput(
                cuotaId = item.installment.number.toString(),
                montoCuota = item.installment.amount,
                montoMora = mora,
                montoPagado = item.montoPagado,
                estadoPago = item.estadoPago.name,
                numeroOperacionCuota = primaryNumeroOperacion
            )
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUploading = true, uploadError = null)
            installmentRepository.registerPayment(
                RegisterPaymentInput(
                    creditoId = creditoId,
                    comprobante = comprobantesBase64.map {
                        RegisterPaymentComprobanteInput(
                            numeroOperacion = it.numeroOperacion,
                            image = it.base64Image
                        )
                    },
                    montoTotal = montoTotal,
                    comentario = state.comentario.takeIf { it.isNotBlank() },
                    cuotas = cuotas
                )
            )
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isUploading = false, uploadSuccess = true)
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(
                        isUploading = false,
                        uploadError = err.message ?: "Error"
                    )
                }
        }
    }

    fun distribuir(monto: Double, installments: List<Installment>): List<InstallmentDistribuida> {
        val elegibles = installments
            .filter { it.status == InstallmentStatus.PENDING || it.status == InstallmentStatus.OVERDUE }
            .sortedBy { it.dueDate }

        val resultado = mutableListOf<InstallmentDistribuida>()
        var saldoRestante = monto

        for (cuota in elegibles) {
            if (saldoRestante <= 0.0) break
            val mora = if (cuota.lateFeeStatus == LateFeeStatus.PENDING) cuota.lateFee else 0.0
            val total = if (cuota.totalConMora > 0.0) cuota.totalConMora else cuota.amount + mora

            if (saldoRestante >= total) {
                resultado.add(InstallmentDistribuida(cuota, total, 0.0, EstadoPago.PAGADO))
                saldoRestante -= total
            } else {
                resultado.add(InstallmentDistribuida(cuota, saldoRestante, total - saldoRestante, EstadoPago.PARCIAL))
                saldoRestante = 0.0
            }
        }
        return resultado
    }

    private fun computePuedeConfirmar(state: UploadDocumentUiState): Boolean {
        val monto = state.montoIngresado.toDoubleOrNull()
        return monto != null &&
            monto > 0.0 &&
            state.numeroOperacion.isNotBlank() &&
            state.comprobante.isNotBlank() &&
            state.distribucion.isNotEmpty()
    }

    fun dismissError() {
        _uiState.value = _uiState.value.copy(uploadError = null)
    }
}

data class UploadDocumentUiState(
    val montoIngresado: String = "",
    val numeroOperacion: String = "",
    val comprobantes: List<ComprobanteItem> = emptyList(),
    val distribucion: List<InstallmentDistribuida> = emptyList(),
    val saldoRestante: Double = 0.0,
    val esMontoExacto: Boolean = false,
    val hayExcedente: Boolean = false,
    val excedente: Double = 0.0,
    val errMontoIngresado: String? = null,
    val errNumeroOperacion: String? = null,
    val puedeConfirmar: Boolean = false,
    val comprobante: String = "",
    val comentario: String = "",
    val isUploading: Boolean = false,
    val uploadSuccess: Boolean = false,
    val uploadError: String? = null
)

data class ComprobanteItem(
    val numeroOperacion: String,
    val imagePath: String
)

data class ComprobanteBase64Item(
    val numeroOperacion: String,
    val base64Image: String
)

