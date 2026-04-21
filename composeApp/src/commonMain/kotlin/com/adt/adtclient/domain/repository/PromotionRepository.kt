package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.Promotion

interface PromotionRepository {
    suspend fun getPromotions(page: Int = 1, pageSize: Int = 20): Result<List<Promotion>>
}
