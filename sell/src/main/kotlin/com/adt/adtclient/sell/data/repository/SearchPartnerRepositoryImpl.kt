package com.adt.adtclient.sell.data.repository

import com.adt.adtclient.sell.data.remote.ApiService
import com.adt.adtclient.sell.data.remote.dto.SearchPartnerRequestDto
import com.adt.adtclient.sell.domain.model.PartnerSearchResult
import com.adt.adtclient.sell.domain.repository.SearchPartnerRepository

class SearchPartnerRepositoryImpl(private val apiService: ApiService) : SearchPartnerRepository {
    override suspend fun searchByDni(query: String): Result<List<PartnerSearchResult>> {
        return try {
            val request = SearchPartnerRequestDto(query = query)
            val response = apiService.searchPartnerByDni(request)

            if (response.result.success && response.result.data != null) {
                val partners = response.result.data.map { dto ->
                    PartnerSearchResult(
                        id = dto.id,
                        name = dto.name,
                        documentNumber = dto.documentNumber,
                        nationality = dto.nationality,
                        nationalityLabel = dto.nationalityLabel,
                        occupation = dto.occupation,
                        occupationLabel = dto.occupationLabel,
                        phone = dto.phone,
                        mobile = dto.mobile,
                        email = dto.email,
                        street = dto.street,
                        city = dto.city,
                        maritalStatus = dto.maritalStatus,
                        childrenCount = dto.childrenCount,
                        countryId = dto.countryId,
                        countryName = dto.countryName,
                        stateId = dto.stateId,
                        stateName = dto.stateName
                    )
                }
                Result.success(partners)
            } else {
                val errorMessage = response.result.message
                    ?: response.result.error?.toString()
                    ?: "No se encontraron resultados"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
