package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.RegisterPapeletaRequest
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.Papeleta
import com.adt.adtclient.domain.repository.PapeletasRepository

class PapeletasRepositoryImpl(
    private val apiService: ApiService
) : PapeletasRepository {

    override suspend fun getPapeletas(vehicleId: Long): Result<List<Papeleta>> = runCatching {
        val response = apiService.getPapeletas(vehicleId)
        if (response.success) {
            response.data?.papeletas?.map { dto -> dto.toDomain() } ?: emptyList()
        } else {
            val codeStr = response.statusCode.takeIf { it != 0 }?.toString() ?: ApiErrorCodes.INTERNAL_ERROR
            throw ApiException(codeStr, response.message ?: "Error desconocido")
        }
    }

    override suspend fun registerPapeleta(request: RegisterPapeletaRequest): Result<Unit> = runCatching {
        val response = apiService.registerPapeleta(request)
        if (!response.success) {
            val codeStr = response.statusCode.takeIf { it != 0 }?.toString() ?: ApiErrorCodes.INTERNAL_ERROR
            throw ApiException(codeStr, response.message ?: "Error")
        }
        Unit
    }
}


