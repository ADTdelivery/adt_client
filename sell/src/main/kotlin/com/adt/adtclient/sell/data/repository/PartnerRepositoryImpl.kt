package com.adt.adtclient.sell.data.repository

import com.adt.adtclient.sell.data.remote.ApiService
import com.adt.adtclient.sell.data.remote.dto.CreatePartnerRequestDto
import com.adt.adtclient.sell.data.remote.dto.PartnerValsDto
import com.adt.adtclient.sell.domain.model.Partner
import com.adt.adtclient.sell.domain.repository.PartnerRepository

class PartnerRepositoryImpl(private val apiService: ApiService) : PartnerRepository {
    override suspend fun createPartner(
        idAsesor: Int,
        nombre: String?,
        apellidoPaterno: String?,
        apellidoMaterno: String?,
        name: String,
        documentNumber: String,
        nationality: String?,
        occupation: String?,
        mobile: String,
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
            val request = CreatePartnerRequestDto(
                idAsesor = idAsesor,
                vals = PartnerValsDto(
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
            )
            val response = apiService.createPartner(request)
            if (response.result.success && response.result.data != null) {
                Result.success(
                    Partner(
                        id = response.result.data.id,
                        name = name,
                        documentNumber = documentNumber,
                        nationality = nationality,
                        occupation = occupation,
                        mobile = mobile
                    )
                )
            } else {
                val errorMessage = response.result.message
                    ?: response.result.error?.toString()
                    ?: "Failed to create partner"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
