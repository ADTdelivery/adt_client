package com.adt.adtclient.sell.domain.usecase

import com.adt.adtclient.sell.domain.model.Partner
import com.adt.adtclient.sell.domain.repository.UpdatePartnerRepository

class UpdatePartnerUseCase(private val repository: UpdatePartnerRepository) {
    suspend operator fun invoke(
        idAsesor: Int,
        partnerId: Int,
        name: String? = null,
        documentNumber: String? = null,
        nationality: String? = null,
        occupation: String? = null,
        mobile: String? = null,
        street: String? = null,
        city: String? = null,
        stateId: String? = null,
        countryId: String? = null,
        phone: String? = null,
        email: String? = null,
        maritalStatus: String? = null,
        childrenCount: String? = null
    ): Result<Partner> {
        return repository.updatePartner(
            idAsesor = idAsesor,
            partnerId = partnerId,
            name = name,
            documentNumber = documentNumber,
            nationality = nationality,
            occupation = occupation,
            mobile = mobile,
            street = street,
            city = city,
            stateId = stateId,
            countryId = countryId,
            phone = phone,
            email = email,
            maritalStatus = maritalStatus,
            childrenCount = childrenCount
        )
    }
}
