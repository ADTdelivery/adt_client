package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.Json

data class UpdatePartnerRequestDto(
    @Json(name = "created_by_user_id")
    val idAsesor: Int,
    @Json(name = "partner_id")
    val partnerId: Int,
    val vals: UpdatePartnerValsDto
)

data class UpdatePartnerValsDto(
    val name: String? = null,
    @Json(name = "document_number")
    val documentNumber: String? = null,
    val nationality: String? = null,
    val occupation: String? = null,
    val mobile: String? = null,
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
    val childrenCount: String? = null
)

data class UpdatePartnerResponseDto(
    val jsonrpc: String? = null,
    val id: Any? = null,
    val result: UpdatePartnerResultDto
)

data class UpdatePartnerResultDto(
    val success: Boolean,
    val data: UpdatePartnerDataDto? = null,
    val error: Any? = null,
    val message: String? = null
)

data class UpdatePartnerDataDto(
    val id: Int
)
