package com.adt.adtclient.core.network

class ApiException(
    val code: String,
    override val message: String
) : Exception(message)

object ApiErrorCodes {
    const val TOKEN_EXPIRED = "TOKEN_EXPIRED"
    const val TOKEN_INVALID = "TOKEN_INVALID"
    const val TOKEN_MISSING = "TOKEN_MISSING"
    const val PLATE_NOT_FOUND = "PLATE_NOT_FOUND"
    const val PLATE_INVALID_FORMAT = "PLATE_INVALID_FORMAT"
    const val VALIDATION_ERROR = "VALIDATION_ERROR"
    const val SESSION_ALREADY_CLOSED = "SESSION_ALREADY_CLOSED"
    const val RATE_LIMIT_EXCEEDED = "RATE_LIMIT_EXCEEDED"
    const val INTERNAL_ERROR = "INTERNAL_ERROR"
    const val SERVICE_UNAVAILABLE = "SERVICE_UNAVAILABLE"
    const val FORBIDDEN = "FORBIDDEN"
    const val BAD_REQUEST = "BAD_REQUEST"
    const val APP_IMAGE_NOT_FOUND = "APP_IMAGE_NOT_FOUND"
    const val CAPTURA_MODULE_NOT_AVAILABLE = "CAPTURA_MODULE_NOT_AVAILABLE"
    const val PLATE_REQUIRED = "PLATE_REQUIRED"
    const val REGLA_ID_REQUIRED = "REGLA_ID_REQUIRED"
    const val ORIGEN_ID_REQUIRED = "ORIGEN_ID_REQUIRED"
    const val REGLA_NOT_FOUND = "REGLA_NOT_FOUND"
    const val ORIGEN_NOT_FOUND = "ORIGEN_NOT_FOUND"
    const val KM_ATENCION_INVALID = "KM_ATENCION_INVALID"

    // GET v1/app/traccar-credentials (API-traccar-credentials.md, sección 5) —
    // códigos propios de ese endpoint que no existían en el resto de la app.
    const val UNAUTHORIZED = "UNAUTHORIZED"
    const val NO_VEHICLE = "NO_VEHICLE"
    const val PLATE_TOKEN_MISMATCH = "PLATE_TOKEN_MISMATCH"
    const val NOT_FOUND = "NOT_FOUND"

    // Registro de cliente / login por correo / login por placa con contraseña
    // (context/registrar-cliente-servicios-implementados.md).
    const val INVALID_CREDENTIALS = "INVALID_CREDENTIALS"
    const val EMAIL_DUPLICADO = "EMAIL_DUPLICADO"
    const val SELFIE_MUY_GRANDE = "SELFIE_MUY_GRANDE"
    const val SELFIE_INVALIDA = "SELFIE_INVALIDA"
    const val SOLICITUD_NOT_FOUND = "SOLICITUD_NOT_FOUND"
}
