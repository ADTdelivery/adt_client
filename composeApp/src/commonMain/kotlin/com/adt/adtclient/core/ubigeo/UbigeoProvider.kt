package com.adt.adtclient.core.ubigeo

import adtclient.composeapp.generated.resources.Res
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Lee y cachea en memoria el dataset de provincias/distritos del Perú
 * bundleado en `composeResources/files/ubigeo_peru.json` (mismo mecanismo
 * `Res.readBytes("files/...")` que `LottieAsset` en el módulo de reportes de
 * incidentes). Se parsea una sola vez por proceso — el dataset es estático,
 * no cambia en runtime.
 */
class UbigeoProvider {

    private val mutex = Mutex()
    private var cache: List<ProvinciaUbigeo>? = null

    @OptIn(ExperimentalResourceApi::class)
    suspend fun getProvincias(): List<ProvinciaUbigeo> {
        cache?.let { return it }
        return mutex.withLock {
            cache ?: run {
                val bytes = Res.readBytes("files/ubigeo_peru.json")
                val parsed = Json.decodeFromString<List<ProvinciaUbigeo>>(bytes.decodeToString())
                    .sortedBy { it.provincia }
                cache = parsed
                parsed
            }
        }
    }
}
