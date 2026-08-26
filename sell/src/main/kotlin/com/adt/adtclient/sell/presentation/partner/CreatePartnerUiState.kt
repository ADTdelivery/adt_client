package com.adt.adtclient.sell.presentation.partner

import com.adt.adtclient.sell.domain.model.Partner

data class CreatePartnerUiState(
    val nombre: String = "",
    val apellidoPaterno: String = "",
    val apellidoMaterno: String = "",
    val name: String = "",
    val documentNumber: String = "",
    val nationality: String = "",
    val occupation: String = "",
    val mobile: String = "",
    val street: String = "",
    val city: String = "",
    val stateId: String = "",
    val countryId: String = "PE",
    val phone: String = "",
    val email: String = "",
    val maritalStatus: String = "",
    val childrenCount: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val createdPartner: Partner? = null,
    val documentNumberError: String? = null,
    val nombreError: String? = null,
    val apellidoPaternoError: String? = null,
    val apellidoMaternoError: String? = null,
    val nameError: String? = null,
    val mobileError: String? = null,
    val streetError: String? = null,
    val phoneError: String? = null
)
