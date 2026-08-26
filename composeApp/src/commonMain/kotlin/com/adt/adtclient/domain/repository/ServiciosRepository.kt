package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.Servicio

interface ServiciosRepository {
    suspend fun getServicios(): Result<List<Servicio>>
}
