package com.adt.adtclient.sell.domain.usecase

import com.adt.adtclient.sell.data.remote.ApiService
import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryDataDto
import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryRequestDto

/**
 * UseCase para obtener el summary RAW (sin mapear a Expediente)
 * Útil para pantallas que necesitan acceder a todos los detalles de estado
 */
class GetExpedienteSummaryRawUseCase(
    private val apiService: ApiService
) {
    suspend operator fun invoke(asesoraId: Int): Result<List<ExpedienteSummaryDataDto>> {
        return try {
            val response = apiService.getExpedienteSummaryByAsesora(
                ExpedienteSummaryRequestDto(asesoraId)
            )

            if (response.result?.success == true && response.result.data != null) {
                Result.success(response.result.data)
            } else {
                Result.failure(Exception("Error al obtener expedientes"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
