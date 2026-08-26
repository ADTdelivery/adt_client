package com.adt.adtclient.sell.domain.repository

import com.adt.adtclient.sell.domain.model.Partner

interface UpdatePartnerRepository {
    suspend fun updatePartner(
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
    ): Result<Partner>
}
