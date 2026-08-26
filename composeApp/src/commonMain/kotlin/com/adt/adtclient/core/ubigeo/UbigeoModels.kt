package com.adt.adtclient.core.ubigeo

import kotlinx.serialization.Serializable

/**
 * Una provincia del Perú con su lista de distritos. Cargado desde el dataset
 * estático `composeResources/files/ubigeo_peru.json` (196 provincias, ~1867
 * distritos — INEI/ubigeo, vía [UbigeoProvider]). `departamento` se conserva
 * solo como dato de apoyo visual (subtítulo en el selector de provincia,
 * para distinguir provincias homónimas si las hubiera) — el formulario de
 * registro de cliente no pide departamento como campo propio, solo
 * provincia/distrito.
 */
@Serializable
data class ProvinciaUbigeo(
    val provincia: String,
    val departamento: String,
    val distritos: List<String>
)
