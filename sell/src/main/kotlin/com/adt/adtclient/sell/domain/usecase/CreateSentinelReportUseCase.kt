package com.adt.adtclient.sell.domain.usecase

import com.adt.adtclient.sell.data.model.CreateSentinelReportImage
import com.adt.adtclient.sell.data.model.CreateSentinelReportRequest
import com.adt.adtclient.sell.data.model.CreateSentinelReportResponse
import com.adt.adtclient.sell.data.remote.ApiService

class CreateSentinelReportUseCase(
    private val apiService: ApiService
) {
    suspend operator fun invoke(
        documentNumber: String,
        images: List<CreateSentinelReportImage>,
        queryUserId: Int,
        queryDate: String
    ): CreateSentinelReportResponse {
        return apiService.createSentinelReport(
            CreateSentinelReportRequest(
                documentNumber = documentNumber,
                images = images,
                queryUserId = queryUserId,
                queryDate = queryDate
            )
        )
    }
}
