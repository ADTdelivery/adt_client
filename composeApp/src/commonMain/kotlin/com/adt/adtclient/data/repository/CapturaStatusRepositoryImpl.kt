package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.CapturaStatus
import com.adt.adtclient.domain.repository.CapturaStatusRepository

class CapturaStatusRepositoryImpl(
    private val apiService: ApiService
) : CapturaStatusRepository {

    override suspend fun getCapturaStatus(plate: String): Result<CapturaStatus> = runCatching {
        val response = apiService.getVehicleCapturaStatus(plate)
        if (response.success) {
            response.data?.toDomain()
                ?: throw ApiException(ApiErrorCodes.INTERNAL_ERROR, "Respuesta vacía")
        } else {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido"
            )
        }
    }
}
