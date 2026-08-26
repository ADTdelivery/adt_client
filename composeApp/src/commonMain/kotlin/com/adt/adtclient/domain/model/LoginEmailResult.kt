package com.adt.adtclient.domain.model

/**
 * Distingue un cliente real de Odoo (con vehículo) de un "invitado"
 * (registrado por `feature/registration`, con o sin solicitud aprobada) —
 * ver `context/registrar-cliente-servicios-implementados.md`. Mismo valor
 * que `SessionManager.isGuestUser()` en el cliente: `INVITADO` → `true`.
 */
enum class TipoUsuario { PLACA, INVITADO }

/** Resultado de `POST /v1/auth/login-email`. */
data class LoginEmailResult(
    val tipoUsuario: TipoUsuario,
    val token: String,
    val expiresAt: String,
    val vehicleId: Int? = null,
    val licensePlate: String? = null,
    val partnerId: Int? = null,
    val partnerName: String = "",
    val solicitudId: Long? = null,
    val estadoSolicitud: String? = null
)

/**
 * Resultado de `POST /v1/customers/register` — el registro ya deja al
 * invitado logueado (auto-login), a diferencia de la propuesta original.
 */
data class RegisterClienteResult(
    val solicitudId: Long,
    val partnerId: Long?,
    val estado: String,
    val email: String,
    val nombres: String,
    val apellidoPaterno: String,
    val apellidoMaterno: String,
    val tipoUsuario: TipoUsuario,
    val token: String,
    val expiresAt: String
)

/**
 * Resultado de `GET /v1/customers/register/{id}` — puramente informativo
 * (`estado`/`placaAsignada`/`motivoRechazo` nunca bloquean el login, ver
 * `POST /v1/auth/login-email`). No conectado a ninguna pantalla todavía.
 */
data class EstadoSolicitud(
    val solicitudId: Long,
    val partnerId: Long?,
    val estado: String,
    val email: String,
    val creadoEn: String,
    val actualizadoEn: String,
    val placaAsignada: String?,
    val motivoRechazo: String?
)
