package com.adt.adtclient.domain.model

/**
 * Credenciales del usuario Traccar de UN vehículo (ver
 * API-traccar-credentials.md) — obtenidas del backend Odoo con el Bearer
 * token de la sesión ya activa, no hardcodeadas. `traccarUrl`/`traccarWsUrl`
 * son dinámicas (dependen de la config del servidor Traccar en Odoo), por
 * eso el resto del flujo (login + conexión al socket) las recibe de acá en
 * vez de una constante fija.
 */
data class TraccarCredentials(
    val traccarUrl: String,
    val traccarWsUrl: String,
    val email: String,
    val password: String,
    val deviceId: Long,
    val uniqueId: String,
    val plate: String
)
