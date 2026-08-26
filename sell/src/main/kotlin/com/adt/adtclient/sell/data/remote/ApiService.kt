package com.adt.adtclient.sell.data.remote

import com.adt.adtclient.sell.data.remote.dto.LoginRequestDto
import com.adt.adtclient.sell.data.remote.dto.RpcResponseDto
import com.adt.adtclient.sell.data.remote.dto.LoginResponseDataDto
import com.adt.adtclient.sell.data.remote.dto.CreatePartnerRequestDto
import com.adt.adtclient.sell.data.remote.dto.CreatePartnerResponseDto
import com.adt.adtclient.sell.data.remote.dto.SearchPartnerRequestDto
import com.adt.adtclient.sell.data.remote.dto.SearchPartnerResponseDto
import com.adt.adtclient.sell.data.remote.dto.UpdatePartnerRequestDto
import com.adt.adtclient.sell.data.remote.dto.UpdatePartnerResponseDto
import com.adt.adtclient.sell.data.remote.dto.CreateExpedienteRequestDto
import com.adt.adtclient.sell.data.remote.dto.CreateExpedienteResponseDto
import com.adt.adtclient.sell.data.remote.dto.GetExpedientesRequestDto
import com.adt.adtclient.sell.data.remote.dto.GetExpedientesResponseDto
import com.adt.adtclient.sell.data.remote.dto.UpdateExpedienteRequestDto
import com.adt.adtclient.sell.data.remote.dto.UpdateExpedienteResponseDto
import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryRequestDto
import com.adt.adtclient.sell.data.remote.dto.ExpedienteSummaryResponseDto
import com.adt.adtclient.sell.data.remote.dto.DownloadExpedientePdfDataDto
import com.adt.adtclient.sell.data.remote.dto.DownloadExpedientePdfRequestDto
import com.adt.adtclient.sell.data.remote.dto.PartnerCardRequestDto
import com.adt.adtclient.sell.data.remote.dto.PartnerCardResponseDto
import com.adt.adtclient.sell.data.remote.dto.TokenCreateRequestDto
import com.adt.adtclient.sell.data.remote.dto.TokenCreateResponseDataDto
import com.adt.adtclient.sell.data.remote.dto.UpdateFcmTokenRequestDto
import com.adt.adtclient.sell.data.remote.dto.UpdateFcmTokenResponseDto
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Headers

interface ApiService {
    @Headers("Content-Type: application/json")
    @POST("/adt_expedientes/mobile/token/create")
    suspend fun createToken(@Body request: TokenCreateRequestDto): RpcResponseDto<TokenCreateResponseDataDto>

    @Headers("Content-Type: application/json")
    @POST("/adt/mobile/fcm/register")
    suspend fun updateFcmToken(@Body request: UpdateFcmTokenRequestDto): UpdateFcmTokenResponseDto

    @Deprecated("Use createToken instead")
    @Headers("Content-Type: application/json")
    @POST("/adt_expedientes/mobile/login")
    suspend fun login(@Body request: LoginRequestDto): RpcResponseDto<LoginResponseDataDto>

    @Headers("Content-Type: application/json")
    @POST("/adt_expedientes/mobile/partner/create")
    suspend fun createPartner(@Body request: CreatePartnerRequestDto): CreatePartnerResponseDto

    @Headers("Content-Type: application/json")
    @POST("/adt_expedientes/mobile/partner/search_by_dni")
    suspend fun searchPartnerByDni(@Body request: SearchPartnerRequestDto): SearchPartnerResponseDto

    @Headers("Content-Type: application/json")
    @POST("/adt_expedientes/mobile/partner/update")
    suspend fun updatePartner(@Body request: UpdatePartnerRequestDto): UpdatePartnerResponseDto

    @Headers("Content-Type: application/json")
    @POST("/adt_expedientes/mobile/partner/card")
    suspend fun getPartnerCard(@Body request: PartnerCardRequestDto): PartnerCardResponseDto

    @Headers("Content-Type: application/json")
    @POST("/adt_expedientes/mobile/expediente/create")
    suspend fun createExpediente(@Body request: CreateExpedienteRequestDto): CreateExpedienteResponseDto

    @Headers("Content-Type: application/json")
    @POST("/adt_expedientes/mobile/expedientes/by_asesora")
    suspend fun getExpedientesByAsesora(@Body request: GetExpedientesRequestDto): GetExpedientesResponseDto

    @Headers("Content-Type: application/json")
    @POST("/adt_expedientes/mobile/expediente/summary_by_asesora")
    suspend fun getExpedienteSummaryByAsesora(@Body request: ExpedienteSummaryRequestDto): ExpedienteSummaryResponseDto

    @Headers("Content-Type: application/json")
    @POST("/adt_expedientes/mobile/expediente/update")
    suspend fun updateExpediente(@Body request: UpdateExpedienteRequestDto): UpdateExpedienteResponseDto

     @Headers("Content-Type: application/json")
     @POST("/adt_expedientes/mobile/expediente/download_pdf")
     suspend fun downloadExpedientePdf(@Body request: DownloadExpedientePdfRequestDto): RpcResponseDto<DownloadExpedientePdfDataDto>

    @Headers("Content-Type: application/json")
    @POST("/api/sentinel/report/get")
    suspend fun getSentinelReport(@Body request: com.adt.adtclient.sell.data.model.SentinelReportRequest): com.adt.adtclient.sell.data.model.SentinelReportResponse

    @Headers("Content-Type: application/json")
    @POST("/api/sentinel/report/create")
    suspend fun createSentinelReport(@Body request: com.adt.adtclient.sell.data.model.CreateSentinelReportRequest): com.adt.adtclient.sell.data.model.CreateSentinelReportResponse
}
