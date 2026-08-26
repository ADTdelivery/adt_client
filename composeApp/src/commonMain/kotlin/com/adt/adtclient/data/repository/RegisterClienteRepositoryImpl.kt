package com.adt.adtclient.data.repository

import com.adt.adtclient.core.network.ApiErrorCodes
import com.adt.adtclient.core.network.ApiException
import com.adt.adtclient.data.dto.RegisterClienteRequest
import com.adt.adtclient.data.dto.toDomain
import com.adt.adtclient.data.remote.ApiService
import com.adt.adtclient.domain.model.EstadoSolicitud
import com.adt.adtclient.domain.model.RegisterClienteResult
import com.adt.adtclient.domain.repository.RegisterClienteRepository

class RegisterClienteRepositoryImpl(
    private val apiService: ApiService
) : RegisterClienteRepository {

    override suspend fun registrar(
        nombres: String,
        apellidoPaterno: String,
        apellidoMaterno: String,
        fechaNacimiento: String,
        email: String,
        password: String,
        provincia: String,
        distrito: String,
        selfieBase64: String
    ): Result<RegisterClienteResult> = runCatching {
        val response = apiService.registerCliente(
            RegisterClienteRequest(
                nombres = nombres,
                apellidoPaterno = apellidoPaterno,
                apellidoMaterno = apellidoMaterno,
                fechaNacimiento = fechaNacimiento,
                email = email,
                password = password,
                provincia = provincia,
                distrito = distrito,
                selfie = selfieBase64
            )
        )
        if (response.success) {
            response.data?.toDomain()
                ?: throw ApiException(ApiErrorCodes.INTERNAL_ERROR, "Data de registro vacía")
        } else {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido al registrar"
            )
        }
    }

    override suspend fun consultarEstado(solicitudId: Long): Result<EstadoSolicitud> = runCatching {
        val response = apiService.getSolicitudEstado(solicitudId)
        if (response.success) {
            response.data?.toDomain()
                ?: throw ApiException(ApiErrorCodes.INTERNAL_ERROR, "Data de solicitud vacía")
        } else {
            throw ApiException(
                response.error?.code ?: ApiErrorCodes.INTERNAL_ERROR,
                response.error?.message ?: "Error desconocido al consultar la solicitud"
            )
        }
    }
}
