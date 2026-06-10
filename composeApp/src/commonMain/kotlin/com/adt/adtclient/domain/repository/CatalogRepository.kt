package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.catalog.ProductDetail
import com.adt.adtclient.domain.model.catalog.ProductPage

interface CatalogRepository {
    suspend fun getProducts(
        query: String?,
        page: Int,
        pageSize: Int,
        categoryId: Int?,
        vehicleModelId: Int?
    ): Result<ProductPage>

    suspend fun getProductDetail(productId: Int): Result<ProductDetail>
}
