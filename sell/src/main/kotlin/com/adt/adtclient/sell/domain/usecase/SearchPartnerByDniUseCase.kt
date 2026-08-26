package com.adt.adtclient.sell.domain.usecase

import com.adt.adtclient.sell.domain.model.PartnerSearchResult
import com.adt.adtclient.sell.domain.repository.SearchPartnerRepository

class SearchPartnerByDniUseCase(private val repository: SearchPartnerRepository) {
    suspend operator fun invoke(query: String): Result<List<PartnerSearchResult>> {
        // Validación: mínimo 5 dígitos
        if (query.length < 5) {
            return Result.failure(IllegalArgumentException("Debe ingresar al menos 5 dígitos"))
        }

        return repository.searchByDni(query)
    }
}
