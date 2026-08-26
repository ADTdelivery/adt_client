package com.adt.adtclient.sell.domain.usecase

import com.adt.adtclient.sell.data.mapper.ExpedienteSummaryMapper
import com.adt.adtclient.sell.data.remote.ApiService
import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryRequestDto
import com.adt.adtclient.sell.domain.model.Expediente

/**
 * UseCase para obtener resumen de expedientes por asesora
 * Usa el endpoint /adt_expedientes/mobile/expediente/summary_by_asesora
 */
class GetExpedienteSummaryByAsesoraUseCase(
    private val apiService: ApiService
) {
    suspend operator fun invoke(asesoraId: Int): Result<List<Expediente>> {
        return try {
            val response = apiService.getExpedienteSummaryByAsesora(
                ExpedienteSummaryRequestDto(asesoraId)
            )

            if (response.result?.success == true && response.result.data != null) {
                val expedientes = ExpedienteSummaryMapper.toExpedienteList(response.result.data)
                Result.success(expedientes)
            } else {
                Result.failure(Exception("Error al obtener expedientes"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
