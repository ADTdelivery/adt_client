package com.adt.adtclient.domain.repository

import com.adt.adtclient.domain.model.EstadoSolicitud
import com.adt.adtclient.domain.model.RegisterClienteResult

interface RegisterClienteRepository {
    /**
     * `fechaNacimiento` en formato `YYYY-MM-DD`, `selfieBase64` sin prefijo
     * `data:image/jpeg;base64,` (el backend lo limpia solo si viene, pero no
     * hace falta mandarlo). Ver `context/registrar-cliente-servicios-implementados.md`.
     */
    suspend fun registrar(
        nombres: String,
        apellidoPaterno: String,
        apellidoMaterno: String,
        fechaNacimiento: String,
        email: String,
        password: String,
        provincia: String,
        distrito: String,
        selfieBase64: String
    ): Result<RegisterClienteResult>

    /** No conectada a ninguna pantalla todavía — ver doc comment de `EstadoSolicitud`. */
    suspend fun consultarEstado(solicitudId: Long): Result<EstadoSolicitud>
}
