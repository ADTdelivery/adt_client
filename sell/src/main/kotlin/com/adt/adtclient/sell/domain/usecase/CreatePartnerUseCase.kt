package com.adt.adtclient.sell.domain.usecase

import com.adt.adtclient.sell.domain.model.Partner
import com.adt.adtclient.sell.domain.repository.PartnerRepository

class CreatePartnerUseCase(private val repository: PartnerRepository) {
    suspend operator fun invoke(
        idAsesor: Int,
        nombre: String?,
        apellidoPaterno: String?,
        apellidoMaterno: String?,
        name: String,
        documentNumber: String,
        nationality: String?,
        occupation: String?,
        mobile: String,
        street: String? = null,
        city: String? = null,
        stateId: String? = null,
        countryId: String? = null,
        phone: String? = null,
        email: String? = null,
        maritalStatus: String? = null,
        childrenCount: String? = null
    ): Result<Partner> {
        // Validations for required fields
        if (name.isBlank()) return Result.failure(IllegalArgumentException("Name is required"))
        if (documentNumber.length < 8) return Result.failure(IllegalArgumentException("ID number must be at least 8 characters long"))
        if (mobile.isBlank()) return Result.failure(IllegalArgumentException("Mobile is required"))

        return repository.createPartner(
            idAsesor = idAsesor,
            nombre = nombre,
            apellidoPaterno = apellidoPaterno,
            apellidoMaterno = apellidoMaterno,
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
