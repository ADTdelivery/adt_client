package com.adt.adtclient.sell.data.repository

import com.adt.adtclient.sell.data.remote.ApiService
import com.adt.adtclient.sell.data.remote.dto.UpdatePartnerRequestDto
import com.adt.adtclient.sell.data.remote.dto.UpdatePartnerValsDto
import com.adt.adtclient.sell.domain.model.Partner
import com.adt.adtclient.sell.domain.repository.UpdatePartnerRepository

class UpdatePartnerRepositoryImpl(private val apiService: ApiService) : UpdatePartnerRepository {
    override suspend fun updatePartner(
        idAsesor: Int,
        partnerId: Int,
        name: String?,
        documentNumber: String?,
        nationality: String?,
        occupation: String?,
        mobile: String?,
        street: String?,
        city: String?,
        stateId: String?,
        countryId: String?,
        phone: String?,
        email: String?,
        maritalStatus: String?,
        childrenCount: String?
    ): Result<Partner> {
        return try {
            val request = UpdatePartnerRequestDto(
                idAsesor = idAsesor,
                partnerId = partnerId,
                vals = UpdatePartnerValsDto(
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
            )
            val response = apiService.updatePartner(request)
            if (response.result.success && response.result.data != null) {
                Result.success(
                    Partner(
                        id = response.result.data.id,
                        name = name ?: "",
                        documentNumber = documentNumber ?: "",
                        nationality = nationality,
                        occupation = occupation,
                        mobile = mobile ?: ""
                    )
                )
            } else {
                val errorMessage = response.result.message
                    ?: response.result.error?.toString()
                    ?: "Failed to update partner"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
