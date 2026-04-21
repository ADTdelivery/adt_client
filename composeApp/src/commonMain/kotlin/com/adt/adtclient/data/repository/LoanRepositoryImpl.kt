package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.data.cache.LoanCache
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.Loan
import com.adt.adtclient.domain.repository.LoanRepository

class LoanRepositoryImpl(
    private val apiService: ApiService,
    private val cache: LoanCache,
    private val sessionManager: SessionManager
) : LoanRepository {

    override suspend fun getLoanByPlate(plate: String): Result<Loan> = runCatching {
        val token = sessionManager.getToken()
            ?: throw ApiException(ApiErrorCodes.TOKEN_MISSING, "No hay sesión activa")
        val response = apiService.getLoanByPlate(plate)
        if (response.success) {
            val loan = response.data?.toDomain()
                ?: throw ApiException(ApiErrorCodes.INTERNAL_ERROR, "Data vacía")
            cache.save(plate, loan)
            loan
        } else {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido"
            )
        }
    }

    override suspend fun getCachedLoan(plate: String): Loan? = cache.get(plate)
}
