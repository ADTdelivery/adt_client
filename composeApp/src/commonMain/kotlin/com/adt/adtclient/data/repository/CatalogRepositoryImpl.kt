package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.catalog.ProductDetail
import com.adt.adtclient.domain.model.catalog.ProductPage
import com.adt.adtclient.domain.repository.CatalogRepository

class CatalogRepositoryImpl(
    private val apiService: ApiService
) : CatalogRepository {

    override suspend fun getProducts(
        query: String?,
        page: Int,
        pageSize: Int,
        categoryId: Int?,
        vehicleModelId: Int?
    ): Result<ProductPage> = runCatching {
        val response = apiService.getCatalogProducts(
            query = query,
            page = page,
            pageSize = pageSize,
            categoryId = categoryId,
            vehicleModelId = vehicleModelId
        )
        if (response.success) {
            val items = response.data?.items?.map { it.toDomain() } ?: emptyList()
            val pagination = response.meta?.pagination
            ProductPage(
                items = items,
                hasNext = pagination?.hasNext ?: false,
                page = pagination?.page ?: page,
                totalItems = pagination?.totalItems ?: items.size
            )
        } else {
            throw ApiException(
                code = response.error?.code ?: "UNKNOWN",
                message = response.error?.message ?: "Error al cargar productos"
            )
        }
    }

    override suspend fun getProductDetail(productId: Int): Result<ProductDetail> = runCatching {
        val response = apiService.getCatalogProductDetail(productId)
        if (response.success) {
            response.data?.product?.toDomain()
                ?: throw ApiException("PRODUCT_NOT_FOUND", "Producto no encontrado.")
        } else {
            throw ApiException(
                code = response.error?.code ?: "UNKNOWN",
                message = response.error?.message ?: "Error al cargar el producto"
            )
        }
    }
}
