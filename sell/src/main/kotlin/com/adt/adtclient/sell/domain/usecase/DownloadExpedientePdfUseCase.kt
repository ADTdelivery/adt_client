package com.adt.adtclient.sell.domain.usecase

import android.util.Base64
import com.adt.adtclient.sell.data.remote.ApiService
import com.adt.adtclient.sell.data.remote.dto.DownloadExpedientePdfDataDto
import com.adt.adtclient.sell.data.remote.dto.DownloadExpedientePdfRequestDto

data class ExpedientePdfDownload(
    val expedienteId: Int,
    val pdfBytes: ByteArray,
    val filename: String,
    val mimetype: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ExpedientePdfDownload
        if (expedienteId != other.expedienteId) return false
        if (!pdfBytes.contentEquals(other.pdfBytes)) return false
        if (filename != other.filename) return false
        if (mimetype != other.mimetype) return false
        return true
    }

    override fun hashCode(): Int {
        var result = expedienteId
        result = 31 * result + pdfBytes.contentHashCode()
        result = 31 * result + filename.hashCode()
        result = 31 * result + mimetype.hashCode()
        return result
    }
}

class DownloadExpedientePdfUseCase(
    private val apiService: ApiService
) {
    suspend operator fun invoke(expedienteId: Int): Result<ExpedientePdfDownload> =
        try {
            val response = apiService.downloadExpedientePdf(
                DownloadExpedientePdfRequestDto(expedienteId = expedienteId)
            )

            // Estructura JSON-RPC: response.result.success + response.result.data(T)
            val resultDtoWrapper = response.result

            when {
                resultDtoWrapper == null -> {
                    Result.failure(Exception("Respuesta nula del servidor"))
                }
                !resultDtoWrapper.success -> {
                    Result.failure(Exception("Error en la respuesta del servidor: success = false"))
                }
                resultDtoWrapper.data == null -> {
                    Result.failure(Exception("Datos nulos en la respuesta del servidor"))
                }
                else -> {
                    val pdfDataDto: DownloadExpedientePdfDataDto = resultDtoWrapper.data
                    val base64String: String = pdfDataDto.contentBase64

                    val pdfBytes: ByteArray = try {
                        Base64.decode(base64String, Base64.DEFAULT)
                    } catch (ex: Exception) {
                        return Result.failure(Exception("Error decodificando PDF base64: ${ex.message}"))
                    }

                    if (pdfBytes.size > 0) {
                        Result.success(
                            ExpedientePdfDownload(
                                expedienteId = pdfDataDto.expedienteId,
                                pdfBytes = pdfBytes,
                                filename = pdfDataDto.filename,
                                mimetype = pdfDataDto.mimetype
                            )
                        )
                    } else {
                        Result.failure(Exception("El PDF decodificado está vacío"))
                    }
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
}


