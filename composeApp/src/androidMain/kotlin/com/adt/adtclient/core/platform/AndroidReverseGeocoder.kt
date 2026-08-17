package com.adt.adtclient.core.platform

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * `Geocoder.getFromLocation(lat, lng, 1)` (variante bloqueante, deprecada
 * desde API 33 a favor de la versión con callback) — se usa igual porque
 * minSdk de este proyecto es 24 y la variante bloqueante sigue funcionando
 * en todas las versiones; se corre en Dispatchers.IO para no bloquear el
 * hilo que la llama (es una consulta de red/servicio del sistema).
 */
class AndroidReverseGeocoder(
    private val context: Context
) : ReverseGeocoder {

    private val geocoder by lazy { Geocoder(context, Locale.getDefault()) }

    override suspend fun reverseGeocode(lat: Double, lng: Double): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lng, 1)
                    ?.firstOrNull()
                    ?.let { address ->
                        address.getAddressLine(0)
                            ?: listOfNotNull(address.thoroughfare, address.subLocality, address.locality)
                                .joinToString(", ")
                                .ifBlank { null }
                    }
            }.getOrNull()
        }
}
