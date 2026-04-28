package com.adt.adtclient.data.repository

import com.adt.adtclient.data.dto.UploadVoucherRequest
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.repository.InstallmentRepository

class InstallmentRepositoryImpl(
    private val apiService: ApiService
) : InstallmentRepository {
    override suspend fun uploadVoucher(cuotaId: String, cuentaId: String, base64Image: String): Result<String> = runCatching {
        val response = apiService.uploadVoucher(UploadVoucherRequest(cuota_id = cuotaId, cuenta_id = cuentaId, voucher_image = base64Image))
        if (response.success) {
            response.data?.toString() ?: "OK"
        } else {
            throw Exception(response.error?.message ?: "Upload failed")
        }
    }
}
