package com.adt.adtclient.domain.repository

interface InstallmentRepository {
    suspend fun registerPayment(request: RegisterPaymentInput): Result<String>
}

data class RegisterPaymentInput(
    val creditoId: String,
    val comprobante: List<RegisterPaymentComprobanteInput>,
    val montoTotal: Double,
    val comentario: String? = null,
    val cuotas: List<RegisterPaymentInstallmentInput>
)

data class RegisterPaymentComprobanteInput(
    val numeroOperacion: String,
    val image: String
)

data class RegisterPaymentInstallmentInput(
    val cuotaId: String,
    val montoCuota: Double,
    val montoMora: Double,
    val montoPagado: Double,
    val estadoPago: String,
    val numeroOperacionCuota: String
)

