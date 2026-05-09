package com.adt.adtclient.feature.loan.presentation.upload

import com.adt.adtclient.domain.model.Installment

data class InstallmentDistribuida(
    val installment: Installment,
    val montoPagado: Double,
    val saldoPendiente: Double,
    val estadoPago: EstadoPago
)

enum class EstadoPago { PAGADO, PARCIAL }

