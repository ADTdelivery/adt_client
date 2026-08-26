package com.adt.adtclient.sell.domain.usecase

import com.adt.adtclient.sell.data.model.SentinelReportData
import com.adt.adtclient.sell.data.model.SentinelReportRequest
import com.adt.adtclient.sell.data.remote.ApiService

class GetSentinelReportUseCase(
    private val apiService: ApiService
) {
    suspend operator fun invoke(documentNumber: String): Result<SentinelReportData?> {
        return try {
            val response = apiService.getSentinelReport(
                SentinelReportRequest(documentNumber)
            )

            if (response.result.success) {
                Result.success(response.result.data)
            } else {
                Result.failure(Exception("Failed to get sentinel report"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
