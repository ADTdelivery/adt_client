package com.adt.adtclient.data.dto

import com.adt.adtclient.domain.model.EstadoSolicitud
import com.adt.adtclient.domain.model.LoginEmailResult
import com.adt.adtclient.domain.model.RegisterClienteResult
import com.adt.adtclient.domain.model.TipoUsuario
import kotlinx.serialization.Serializable

/**
 * Registro de cliente "invitado" (feature/registration) + consulta de
 * estado + login por correo — contrato tal como quedó implementado, ver
 * `context/registrar-cliente-servicios-implementados.md`.
 */

@Serializable
data class RegisterClienteRequest(
    val nombres: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String,
    val fechaNacimiento: String,
    val email: String,
    val password: String,
    val provincia: String,
    val distrito: String,
    val selfie: String
)

/**
 * `data` de `POST /v1/customers/register` (201). A diferencia de la
 * propuesta original, el registro YA deja al usuario logueado: trae
 * `token`/`expiresAt`/`tipoUsuario` como si se hubiera llamado a
 * `login-email` justo después — no hace falta un segundo request.
 */
@Serializable
data class RegisterClienteDataDto(
    val solicitudId: Long = 0,
    val partnerId: Long? = null,
    val estado: String = "",
    val email: String = "",
    val nombres: String = "",
    val apellidoPaterno: String = "",
    val apellidoMaterno: String = "",
    val creadoEn: String = "",
    val tipoUsuario: String = "",
    val token: String = "",
    val expiresAt: String = ""
)

/** `data` de `GET /v1/customers/register/{solicitudId}` — puramente informativo, no afecta si se puede loguear. */
@Serializable
data class SolicitudEstadoDataDto(
    val solicitudId: Long = 0,
    val partnerId: Long? = null,
    val estado: String = "",
    val email: String = "",
    val creadoEn: String = "",
    val actualizadoEn: String = "",
    val placaAsignada: String? = null,
    val motivoRechazo: String? = null
)

@Serializable
data class LoginEmailRequest(
    val email: String,
    val password: String
)

/**
 * `data` de `POST /v1/auth/login-email`. `tipoUsuario` distingue `"PLACA"`
 * (cliente real de Odoo, vehicleId/licensePlate/partnerId presentes) de
 * `"INVITADO"` (solicitud de registro, con o sin aprobar — sin vehículo).
 */
@Serializable
data class LoginEmailDataDto(
    val tipoUsuario: String = "",
    val token: String = "",
    val expiresAt: String = "",
    val vehicleId: Int? = null,
    val licensePlate: String? = null,
    val partnerId: Int? = null,
    val partnerName: String = "",
    val solicitudId: Long? = null,
    val estadoSolicitud: String? = null
)

private fun String.toTipoUsuario() = if (this == "PLACA") TipoUsuario.PLACA else TipoUsuario.INVITADO

fun LoginEmailDataDto.toDomain() = LoginEmailResult(
    tipoUsuario = tipoUsuario.toTipoUsuario(),
    token = token,
    expiresAt = expiresAt,
    vehicleId = vehicleId,
    licensePlate = licensePlate,
    partnerId = partnerId,
    partnerName = partnerName,
    solicitudId = solicitudId,
    estadoSolicitud = estadoSolicitud
)

fun SolicitudEstadoDataDto.toDomain() = EstadoSolicitud(
    solicitudId = solicitudId,
    partnerId = partnerId,
    estado = estado,
    email = email,
    creadoEn = creadoEn,
    actualizadoEn = actualizadoEn,
    placaAsignada = placaAsignada,
    motivoRechazo = motivoRechazo
)

fun RegisterClienteDataDto.toDomain() = RegisterClienteResult(
    solicitudId = solicitudId,
    partnerId = partnerId,
    estado = estado,
    email = email,
    nombres = nombres,
    apellidoPaterno = apellidoPaterno,
    apellidoMaterno = apellidoMaterno,
    tipoUsuario = tipoUsuario.toTipoUsuario(),
    token = token,
    expiresAt = expiresAt
)
