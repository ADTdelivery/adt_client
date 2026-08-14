package com.adt.adtclient.core.network

import com.adt.adtclient.data.dto.MobileErrorBodyDto

/**
 * Envoltorio de respuesta para las rutas api mobile (app-logica-movil-kmp.md, secc. 6).
 *
 * A diferencia de [ApiResponse]<T> (usado por el resto de la app, donde Odoo
 * responde siempre 200 con un flag `success`), esta API es REST clásica: usa
 * códigos HTTP reales (401/404/422/...) con un cuerpo de error separado.
 * `.body<T>()` no sirve directamente porque el shape de éxito y el de error
 * son distintos — este tipo obliga a manejar ambos casos explícitamente.
 */
sealed class MobileApiResult<out T> {
    data class Success<T>(val data: T) : MobileApiResult<T>()
    data class Failure(val httpStatus: Int, val error: MobileErrorBodyDto?) : MobileApiResult<Nothing>()
}

/** Excepción de [MobileApiResult.Failure] convertida a [Result.failure] para el resto de la capa de dominio. */
class IncidentReportApiException(val httpStatus: Int, override val message: String) : Exception(message)
