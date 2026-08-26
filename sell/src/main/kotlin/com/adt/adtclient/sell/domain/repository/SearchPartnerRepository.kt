package com.adt.adtclient.sell.domain.repository

import com.adt.adtclient.sell.domain.model.PartnerSearchResult

interface SearchPartnerRepository {
    suspend fun searchByDni(query: String): Result<List<PartnerSearchResult>>
}
