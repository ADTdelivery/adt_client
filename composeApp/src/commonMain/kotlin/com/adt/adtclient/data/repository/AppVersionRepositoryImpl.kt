package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.AppVersion
import com.adt.adtclient.domain.repository.AppVersionRepository

class AppVersionRepositoryImpl(
    private val apiService: ApiService
) : AppVersionRepository {

    override suspend fun checkVersion(): Result<AppVersion> = runCatching {
        val response = apiService.getAppVersion()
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
