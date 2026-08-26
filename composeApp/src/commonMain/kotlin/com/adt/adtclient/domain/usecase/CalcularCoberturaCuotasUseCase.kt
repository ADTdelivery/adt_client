package com.adt.adtclient.domain.usecase

import com.adt.adtclient.domain.model.Installment
import com.adt.adtclient.domain.model.InstallmentStatus
import com.adt.adtclient.domain.model.LateFeeStatus
import com.adt.adtclient.feature.loan.presentation.upload.EstadoPago
import com.adt.adtclient.feature.loan.presentation.upload.InstallmentDistribuida

/**
 * Lógica pura de cobertura de cuotas para el flujo de pago de la nueva
 * pantalla "Mi Vehículo" (feature/vehiclehome, 2026-08-23) — funciones puras
 * sin Compose ni ViewModel, para poder testearlas con Kotlin Test/JUnit sin
 * depender de la UI, tal como pidió el prompt-spec (sección 6.7).
 *
 * Reutiliza los mismos tipos que ya existían para representar "cuota
 * completa vs pago parcial" en `UploadDocumentViewModel.distribuir()`
 * (`InstallmentDistribuida`/`EstadoPago`, feature/loan/presentation/upload)
 * en vez de duplicarlos — misma representación en toda la app. No se tocó ni
 * se reusa esa pantalla/ViewModel, solo sus tipos de datos y el algoritmo.
 */
object CalcularCoberturaCuotasUseCase {

    /** Cuotas elegibles para pago, ordenadas por vencimiento — mismo criterio en ambos modos. */
    private fun elegibles(installments: List<Installment>): List<Installment> =
        installments
            .filter { it.status == InstallmentStatus.PENDING || it.status == InstallmentStatus.OVERDUE }
            .sortedBy { it.dueDate }

    private fun totalConMora(cuota: Installment): Double {
        val mora = if (cuota.lateFeeStatus == LateFeeStatus.PENDING) cuota.lateFee else 0.0
        return if (cuota.totalConMora > 0.0) cuota.totalConMora else cuota.amount + mora
    }

    /**
     * Modo "Monto libre" (Adelantar): cubre cuotas completas primero, en
     * orden de vencimiento, y aplica el remanente como pago parcial de la
     * siguiente cuota — mismo algoritmo que
     * `UploadDocumentViewModel.distribuir()`, reimplementado acá como
     * función pura de dominio en vez de método de un ViewModel de Compose.
     */
    fun porMontoLibre(monto: Double, installments: List<Installment>): List<InstallmentDistribuida> {
        var saldoRestante = monto
        val resultado = mutableListOf<InstallmentDistribuida>()
        for (cuota in elegibles(installments)) {
            if (saldoRestante <= 0.0) break
            val total = totalConMora(cuota)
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

    /**
     * Modo "Cuotas exactas" (Adelantar): toma las primeras N cuotas
     * elegibles completas (sin parciales) — el usuario elige cuántas cuotas
     * adelantar con un stepper, no un monto.
     */
    fun porCantidadCuotas(cantidadCuotas: Int, installments: List<Installment>): List<InstallmentDistribuida> =
        elegibles(installments)
            .take(cantidadCuotas.coerceAtLeast(0))
            .map { cuota -> InstallmentDistribuida(cuota, totalConMora(cuota), 0.0, EstadoPago.PAGADO) }

    /** Cuotas en mora — para la pestaña "Atrasadas". */
    fun cuotasEnMora(installments: List<Installment>): List<Installment> =
        installments.filter { it.status == InstallmentStatus.OVERDUE }.sortedBy { it.dueDate }

    /** Próxima cuota pendiente (no vencida) — para combinar con mora en "Atrasadas". */
    fun proximaCuotaPendiente(installments: List<Installment>): Installment? =
        installments.filter { it.status == InstallmentStatus.PENDING }.minByOrNull { it.dueDate }

    /** Total a pagar por un conjunto de cuotas seleccionadas (mora incluida si aplica). */
    fun totalDeSeleccion(cuotas: List<Installment>): Double = cuotas.sumOf { totalConMora(it) }
}
