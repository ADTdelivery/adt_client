package com.adt.adtclient.data.repository

import com.adt.adtclient.data.dto.RegisterPaymentComprobanteRequest
import com.adt.adtclient.data.dto.RegisterPaymentInstallmentRequest
import com.adt.adtclient.data.dto.RegisterPaymentRequest
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.repository.InstallmentRepository
import com.adt.adtclient.domain.repository.RegisterPaymentInput

class InstallmentRepositoryImpl(
    private val apiService: ApiService
) : InstallmentRepository {
    override suspend fun registerPayment(request: RegisterPaymentInput): Result<String> = runCatching {
        val registerResponse = apiService.registerPayment(
            RegisterPaymentRequest(
                creditoId = request.creditoId,
                comprobante = request.comprobante.map {
                    RegisterPaymentComprobanteRequest(
                        numeroOperacion = it.numeroOperacion,
                        image = it.image
                    )
                },
                montoTotal = request.montoTotal,
                comentario = request.comentario,
                cuotas = request.cuotas.map {
                    RegisterPaymentInstallmentRequest(
                        cuotaId = it.cuotaId,
                        montoCuota = it.montoCuota,
                        montoMora = it.montoMora,
                        montoPagado = it.montoPagado,
                        estadoPago = it.estadoPago,
                        numeroOperacionCuota = it.numeroOperacionCuota
                    )
                }
            )
        )

        if (!registerResponse.success) {
            throw Exception(registerResponse.error?.message ?: registerResponse.message.ifBlank { "No se pudo registrar el pago" })
        }


        registerResponse.message.ifBlank { "Pago registrado correctamente" }
    }
}
