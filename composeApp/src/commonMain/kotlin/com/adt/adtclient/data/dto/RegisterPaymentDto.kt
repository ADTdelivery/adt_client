package com.adt.adtclient.data.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.json.JsonElement

@Serializable
data class RegisterPaymentRequest(
    val creditoId: String,
    val comprobante: List<RegisterPaymentComprobanteRequest>,
    val montoTotal: Double,
    val comentario: String? = null,
    val cuotas: List<RegisterPaymentInstallmentRequest>
)

@Serializable
data class RegisterPaymentComprobanteRequest(
    @SerialName("numero_operacion")
    val numeroOperacion: String,
    val image: String
)

@Serializable
data class RegisterPaymentInstallmentRequest(
    val cuotaId: String,
    val montoCuota: Double,
    val montoMora: Double,
    val montoPagado: Double,
    val estadoPago: String,
    val numeroOperacionCuota: String
)

@Serializable
data class RegisterPaymentResponse(
    val success: Boolean = true,
    val message: String = "",
    val data: JsonElement? = null
)

