package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.Promotion
import com.adt.adtclient.domain.repository.PromotionRepository

class PromotionRepositoryImpl(
    private val apiService: ApiService
) : PromotionRepository {

    override suspend fun getPromotions(page: Int, pageSize: Int): Result<List<Promotion>> = runCatching {
        val safePageSize = pageSize.coerceAtMost(50)
        val response = apiService.getPromotions(page, safePageSize)
        if (response.success) {
            response.data?.promotions?.map { it.toDomain() } ?: emptyList()
        } else {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido"
            )
        }
    }
}
