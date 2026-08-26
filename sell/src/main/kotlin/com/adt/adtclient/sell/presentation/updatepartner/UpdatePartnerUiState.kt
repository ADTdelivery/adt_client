package com.adt.adtclient.sell.presentation.updatepartner

import com.adt.adtclient.sell.domain.model.Partner
import com.adt.adtclient.sell.domain.model.PartnerSearchResult

data class UpdatePartnerUiState(
    val partnerId: Int = 0,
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
    val successMessage: String? = null,
    val updatedPartner: Partner? = null,
    val nameError: String? = null,
    val mobileError: String? = null,
    val phoneError: String? = null,
    val streetError: String? = null
) {
    companion object {
        fun fromPartnerSearchResult(partner: PartnerSearchResult): UpdatePartnerUiState {
            return UpdatePartnerUiState(
                partnerId = partner.id,
                name = partner.name ?: "",
                documentNumber = partner.documentNumber,
                nationality = partner.nationality ?: "",
                occupation = partner.occupation ?: "",
                mobile = partner.mobile ?: "",
                street = partner.street ?: "",
                city = partner.city ?: "",
                stateId = partner.stateId ?: "",
                countryId = partner.countryId ?: "PE",
                phone = partner.phone ?: "",
                email = partner.email ?: "",
                maritalStatus = partner.maritalStatus ?: "",
                childrenCount = partner.childrenCount ?: ""
            )
        }
    }
}
