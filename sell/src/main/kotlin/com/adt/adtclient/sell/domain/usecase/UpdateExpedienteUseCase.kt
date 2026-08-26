package com.adt.adtclient.sell.domain.usecase

import com.adt.adtclient.sell.data.remote.ApiService
import com.adt.adtclient.sell.data.remote.dto.UpdateExpedienteRequestDto

/**
 * UseCase para actualizar un expediente
 */
class UpdateExpedienteUseCase(
    private val apiService: ApiService
) {
    suspend operator fun invoke(
        expedienteId: Int,
        vals: Map<String, Any>
    ): Result<Int> {
        return try {
            val response = apiService.updateExpediente(
                UpdateExpedienteRequestDto(
                    expedienteId = expedienteId,
                    vals = vals
                )
            )

            if (response.result?.success == true && response.result.data != null) {
                Result.success(response.result.data.id)
            } else {
                Result.failure(Exception("Error al actualizar expediente"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
