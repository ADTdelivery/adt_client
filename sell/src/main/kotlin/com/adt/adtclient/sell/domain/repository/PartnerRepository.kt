package com.adt.adtclient.sell.domain.repository

import com.adt.adtclient.sell.domain.model.Partner

interface PartnerRepository {
    suspend fun createPartner(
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
    ): Result<Partner>
}
