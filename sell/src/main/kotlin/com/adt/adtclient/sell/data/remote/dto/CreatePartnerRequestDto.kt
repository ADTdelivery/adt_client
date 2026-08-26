package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.Json

data class CreatePartnerRequestDto(
    @Json(name = "created_by_user_id")
    val idAsesor: Int,
    val vals: PartnerValsDto
)

data class PartnerValsDto(
    val name: String,
    @Json(name = "document_number")
    val documentNumber: String,
    val nationality: String?,
    val occupation: String?,
    val mobile: String,
    val street: String? = null,
    val city: String? = null,
    @Json(name = "state_id")
    val stateId: String? = null,
    @Json(name = "country_id")
    val countryId: String? = null,
    val phone: String? = null,
    val email: String? = null,
    @Json(name = "marital_status")
    val maritalStatus: String? = null,
    @Json(name = "children_count")
    val childrenCount: String? = null,
    @Json(name = "nombre_completo")
    val nombre: String? = null,
    @Json(name = "apellido_paterno")
    val apellidoPaterno: String? = null,
    @Json(name = "apellido_materno")
    val apellidoMaterno: String? = null
)

data class CreatePartnerResponseDto(
    val jsonrpc: String? = null,
    val id: Any? = null,
    val result: PartnerResultDto
)

data class PartnerResultDto(
    val success: Boolean,
    val data: PartnerDataDto? = null,
    val error: Any? = null,
    val message: String? = null
)

data class PartnerDataDto(
    val id: Int
)
