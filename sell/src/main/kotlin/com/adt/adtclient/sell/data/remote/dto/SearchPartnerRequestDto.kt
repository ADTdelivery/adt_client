package com.adt.adtclient.sell.data.remote.dto

import com.squareup.moshi.Json

data class SearchPartnerRequestDto(
    val query: String
)

data class SearchPartnerResponseDto(
    val jsonrpc: String? = null,
    val id: Any? = null,
    val result: SearchPartnerResultDto
)

data class SearchPartnerResultDto(
    val success: Boolean,
    val data: List<PartnerDto>? = null,
    val error: Any? = null,
    val message: String? = null
)

data class PartnerDto(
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
    @Json(name = "marital_status")
    val maritalStatus: String?,
    @Json(name = "children_count")
    val childrenCount: String?,
    @Json(name = "country_id")
    val countryId: String?,
    @Json(name = "country_name")
    val countryName: String?,
    @Json(name = "state_id")
    val stateId: String?,
    @Json(name = "state_name")
    val stateName: String?
)
