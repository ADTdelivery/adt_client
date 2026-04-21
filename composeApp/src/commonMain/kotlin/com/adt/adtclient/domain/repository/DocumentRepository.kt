package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.Document

interface DocumentRepository {
    suspend fun getDocuments(plate: String): Result<List<Document>>
}
