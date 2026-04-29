package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.CreateMaintenanceRequest
import com.adt.adtclient.data.dto.MaintenanceLineDto
import com.adt.adtclient.data.dto.MaintenanceLinesResponse
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.MaintenanceLine
import com.adt.adtclient.domain.repository.MaintenanceRepository

class MaintenanceRepositoryImpl(
    private val apiService: ApiService
) : MaintenanceRepository {

    override suspend fun getMaintenanceLines(vehicleId: Long): Result<List<MaintenanceLine>> = runCatching {
        val response = apiService.getMaintenanceLines(vehicleId)
        if (response.success) {
            response.data?.map { dto -> dto.toDomain() } ?: emptyList()
        } else {
            val codeStr = response.statusCode.takeIf { it != 0 }?.toString() ?: ApiErrorCodes.INTERNAL_ERROR
            throw ApiException(codeStr, response.message ?: "Error desconocido")
        }
    }

    override suspend fun createMaintenance(request: CreateMaintenanceRequest): Result<Unit> = runCatching {
        val response = apiService.createMaintenance(request)
        if (!response.success) {
            val codeStr = response.statusCode.takeIf { it != 0 }?.toString() ?: ApiErrorCodes.INTERNAL_ERROR
            throw ApiException(codeStr, response.message ?: "Error")
        }
        Unit
    }
}
