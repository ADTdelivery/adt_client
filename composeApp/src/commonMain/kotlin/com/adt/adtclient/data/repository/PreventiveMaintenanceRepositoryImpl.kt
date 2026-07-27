package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.platform.MaintLog
import com.adt.adtclient.data.dto.MaintenanceAtencionRequest
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.MaintenanceAtencionResult
import com.adt.adtclient.domain.model.MaintenanceOrigin
import com.adt.adtclient.domain.model.PendingMaintenanceItem
import com.adt.adtclient.domain.repository.PreventiveMaintenanceRepository

class PreventiveMaintenanceRepositoryImpl(
    private val apiService: ApiService
) : PreventiveMaintenanceRepository {

    override suspend fun getPendientes(plate: String): Result<List<PendingMaintenanceItem>> = runCatching {
        val response = apiService.getMaintenancePendientes(plate)
        MaintLog.d("Repository", "getPendientes: response success=${response.success} statusCode=${response.statusCode}")
        if (response.success) {
            response.data?.map { it.toDomain() } ?: emptyList()
        } else {
            val code = response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR
            MaintLog.d("Repository", "getPendientes: API error code=$code message=${response.error?.message}")
            throw ApiException(code, response.error?.message ?: "Error desconocido")
        }
    }.onFailure { e ->
        if (e !is ApiException) MaintLog.e("Repository", "getPendientes: network/serialization exception", e)
    }

    override suspend fun getOrigenes(): Result<List<MaintenanceOrigin>> = runCatching {
        val response = apiService.getMaintenanceOrigenes()
        MaintLog.d("Repository", "getOrigenes: response success=${response.success} statusCode=${response.statusCode}")
        if (response.success) {
            response.data?.map { it.toDomain() } ?: emptyList()
        } else {
            val code = response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR
            MaintLog.d("Repository", "getOrigenes: API error code=$code message=${response.error?.message}")
            throw ApiException(code, response.error?.message ?: "Error desconocido")
        }
    }.onFailure { e ->
        if (e !is ApiException) MaintLog.e("Repository", "getOrigenes: network/serialization exception", e)
    }

    override suspend fun registerAtencion(
        plate: String,
        reglaId: Int,
        origenId: Int,
        observaciones: String?,
        kmAtencion: Double?
    ): Result<MaintenanceAtencionResult> = runCatching {
        val response = apiService.registerMaintenanceAtencion(
            MaintenanceAtencionRequest(
                plate = plate,
                reglaId = reglaId,
                origenId = origenId,
                observaciones = observaciones,
                kmAtencion = kmAtencion
            )
        )
        MaintLog.d("Repository", "registerAtencion: response success=${response.success} statusCode=${response.statusCode}")
        if (response.success) {
            response.data?.toDomain()
                ?: throw ApiException(ApiErrorCodes.INTERNAL_ERROR, "Respuesta vacía")
        } else {
            val code = response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR
            MaintLog.d("Repository", "registerAtencion: API error code=$code message=${response.error?.message}")
            throw ApiException(code, response.error?.message ?: "Error desconocido")
        }
    }.onFailure { e ->
        if (e !is ApiException) MaintLog.e("Repository", "registerAtencion: network/serialization exception", e)
    }
}
