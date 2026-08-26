package com.adt.adtclient.sell.domain.usecase

import com.adt.adtclient.sell.data.mapper.ExpedienteMapper
import com.adt.adtclient.sell.data.remote.ApiService
import com.adt.adtclient.sell.data.remote.dto.GetExpedientesRequestDto
import com.adt.adtclient.sell.domain.model.Expediente

/**
 * UseCase para obtener expedientes por asesora
 */
class GetExpedientesByAsesoraUseCase(
    private val apiService: ApiService
) {
    suspend operator fun invoke(asesoraId: Int): Result<List<Expediente>> {
        return try {
            val response = apiService.getExpedientesByAsesora(
                GetExpedientesRequestDto(asesoraId = asesoraId)
            )

            if (response.result?.success == true && response.result.data != null) {
                val expedientes = ExpedienteMapper.toExpedienteList(response.result.data)
                Result.success(expedientes)
            } else {
                Result.failure(Exception("Error al obtener expedientes"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
