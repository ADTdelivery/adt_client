package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.Beneficio

interface BeneficiosRepository {
    suspend fun getBeneficios(): Result<List<Beneficio>>
}
