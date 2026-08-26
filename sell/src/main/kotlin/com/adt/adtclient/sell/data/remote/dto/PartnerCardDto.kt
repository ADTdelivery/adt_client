package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.Json

// Request
data class PartnerCardRequestDto(
    @Json(name = "partner_id")
    val partnerId: Int
)

// Response
data class PartnerCardResponseDto(
    val jsonrpc: String? = null,
    val id: Any? = null,
    val result: PartnerCardResultDto
)

data class PartnerCardResultDto(
    val success: Boolean,
    val data: PartnerCardDataDto? = null,
    val error: Any? = null,
    val message: String? = null
)

data class PartnerCardDataDto(
    val partner: PartnerDetailDto,
    val expedientes: List<ExpedienteSimpleDto>
)

data class PartnerDetailDto(
    val id: Int,
    val name: String,
    @Json(name = "document_number")
    val documentNumber: String,
    val nationality: String?,
    @Json(name = "nationality_label")
    val nationalityLabel: String?,
    val occupation: String?,
    @Json(name = "occupation_label")
    val occupationLabel: String?,
    val phone: String?,
    val mobile: String?,
    val email: String?,
    val street: String?,
    val city: String?,
    @Json(name = "country_id")
    val countryId: String?,
    @Json(name = "country_name")
    val countryName: String?,
    @Json(name = "state_id")
    val stateId: String?,
    @Json(name = "state_name")
    val stateName: String?
)

data class ExpedienteSimpleDto(
    val id: Int,
    val state: String,
    val fecha: String,
    val vehiculo: String,
    val placa: String?,
    val chasis: String?,
    val asesor: AsesorDto
)

data class AsesorDto(
    val id: Int,
    val name: String
)
