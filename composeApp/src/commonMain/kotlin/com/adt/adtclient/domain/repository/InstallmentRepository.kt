package com.adt.adtclient.domain.repository

interface InstallmentRepository {
    suspend fun uploadVoucher(cuotaId: String, cuentaId: String, base64Image: String): Result<String>
}
