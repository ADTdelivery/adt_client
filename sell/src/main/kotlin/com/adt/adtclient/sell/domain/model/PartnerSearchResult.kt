package com.adt.adtclient.sell.domain.model

data class PartnerSearchResult(
    val id: Int,
    val name: String,
    val documentNumber: String,
    val nationality: String?,
    val nationalityLabel: String?,
    val occupation: String?,
    val occupationLabel: String?,
    val phone: String?,
    val mobile: String?,
    val email: String?,
    val street: String?,
    val city: String?,
    val maritalStatus: String?,
    val childrenCount: String?,
    val countryId: String?,
    val countryName: String?,
    val stateId: String?,
    val stateName: String?
)
