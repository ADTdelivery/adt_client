package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.AppImage
import com.adt.adtclient.domain.repository.AppImageRepository

class AppImageRepositoryImpl(
    private val apiService: ApiService
) : AppImageRepository {

    override suspend fun getAppImage(code: String): Result<AppImage> = runCatching {
        val response = apiService.getAppImage(code)
        if (response.success) {
            response.data?.toDomain()
                ?: throw ApiException(ApiErrorCodes.INTERNAL_ERROR, "Data vacía")
        } else {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido"
            )
        }
    }
}
