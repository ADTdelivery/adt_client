package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.Document
import com.adt.adtclient.domain.repository.DocumentRepository

class DocumentRepositoryImpl(
    private val apiService: ApiService
) : DocumentRepository {

    override suspend fun getDocuments(plate: String): Result<List<Document>> = runCatching {
        val response = apiService.getDocuments(plate)
        if (response.success) {
            response.data?.documents?.map { it.toDomain() } ?: emptyList()
        } else {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido"
            )
        }
    }
}
